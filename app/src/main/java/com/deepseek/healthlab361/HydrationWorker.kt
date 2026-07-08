package com.deepseek.healthlab361

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.deepseek.healthlab361.ui.theme.HealthLab361Theme
import java.util.concurrent.TimeUnit

class HydrationWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): ListenableWorker.Result {
        val title = inputData.getString("title") ?: "Time to Hydrate!"
        val message = inputData.getString("message") ?: "Keep your energy up with some water."
        
        showNotification(title, message)
        return ListenableWorker.Result.success()
    }

    private fun showNotification(title: String, message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "hydration_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Hydration Reminders", NotificationManager.IMPORTANCE_HIGH)
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }

    companion object {
        fun scheduleReminders(context: Context) {
            val workManager = WorkManager.getInstance(context)
            
            val reminderTimes = listOf(
                "Morning Refresh" to "Start your day in Nairobi with a glass of water!",
                "Midday Boost" to "The sun is high. Stay hydrated!",
                "Afternoon Hydration" to "Keep going strong. Have some water."
            )

            reminderTimes.forEachIndexed { index, pair ->
                val data = workDataOf(
                    "title" to pair.first,
                    "message" to pair.second
                )

                val request = PeriodicWorkRequestBuilder<HydrationWorker>(8, TimeUnit.HOURS)
                    .setInitialDelay(index * 4L, TimeUnit.HOURS)
                    .setInputData(data)
                    .build()

                workManager.enqueueUniquePeriodicWork(
                    "HydrationReminder_$index",
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            }
        }
    }
}

@Composable
fun NotificationPreviewCard(title: String, message: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.padding(8.dp).fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = androidx.compose.foundation.shape.CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {}
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HydrationNotificationPreview() {
    HealthLab361Theme {
        NotificationPreviewCard(
            title = "Time to Hydrate!",
            message = "Keep your energy up with some water."
        )
    }
}
