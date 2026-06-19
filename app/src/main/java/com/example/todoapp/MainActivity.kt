package com.example.todoapp

import android.Manifest
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.*
import com.example.todoapp.databinding.ActivityMainBinding
import com.example.todoapp.receiver.NetworkReceiver
import com.example.todoapp.util.NotificationHelper
import com.example.todoapp.worker.SyncTasksWorker
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: TaskViewModel by viewModels()
    private val adapter = TaskAdapter()

    // Динамическая регистрация Broadcast Receiver
    private val networkReceiver = NetworkReceiver()

    // Запрос разрешения на уведомления (Android 13+)
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, "Уведомления отключены", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupObservers()
        requestNotificationPermission()
        NotificationHelper.createNotificationChannel(this)
        schedulePeriodicSync()
    }

    private fun setupUI() {
        binding.rvTasks.adapter = adapter

        binding.btnSync.setOnClickListener {
            viewModel.syncTasks()
        }

        binding.btnAddTask.setOnClickListener {
            showAddTaskDialog()
        }

        binding.tvLastSync.text = "Последняя синхронизация: ${viewModel.getLastSyncFormatted()}"
    }

    private fun setupObservers() {
        viewModel.tasks.observe(this) { tasks ->
            adapter.submitList(tasks)
            binding.tvTaskCount.text = "Задач: ${tasks.size}"
        }

        viewModel.syncStatus.observe(this) { status ->
            binding.tvSyncStatus.text = status
            binding.tvLastSync.text = "Последняя синхронизация: ${viewModel.getLastSyncFormatted()}"
        }
    }

    private fun showAddTaskDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "Название задачи"
            setPadding(48, 24, 48, 24)
        }
        AlertDialog.Builder(this)
            .setTitle("Новая задача")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                val title = input.text.toString().trim()
                if (title.isNotEmpty()) viewModel.addTask(title)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // Периодическая синхронизация через WorkManager каждые 15 минут
    private fun schedulePeriodicSync() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        val syncWork = PeriodicWorkRequestBuilder<SyncTasksWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            SyncTasksWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            syncWork
        )
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Динамическая регистрация Broadcast Receiver
    override fun onStart() {
        super.onStart()
        @Suppress("DEPRECATION")
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        // Для Android 14+ ОБЯЗАТЕЛЬНО указывать флаг RECEIVER_EXPORTED или RECEIVER_NOT_EXPORTED
        ContextCompat.registerReceiver(
            this,
            networkReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        unregisterReceiver(networkReceiver)
    }
}
