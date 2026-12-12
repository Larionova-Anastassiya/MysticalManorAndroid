package com.anastassiya.mysticalmanor
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.anastassiya.mysticalmanor.data.local.ManorDatabase
import com.anastassiya.mysticalmanor.data.repository.BestiaryRepository
import kotlinx.coroutines.CancellationException
object ManorNotifications {
    private const val CHANNEL = "adventures"
    fun channel(context: Context) { context.getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(CHANNEL,"Manor adventures",NotificationManager.IMPORTANCE_DEFAULT)) }
    fun send(context: Context, message: String) {
        val manager = context.getSystemService(NotificationManager::class.java)
        if(!manager.areNotificationsEnabled()) return
        if(android.os.Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) return
        channel(context)
        manager.notify(message.hashCode(),NotificationCompat.Builder(context,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Mystical Manor").setContentText(message).setAutoCancel(true).build())
    }
}
class BestiaryWorker(context: Context, params: WorkerParameters): CoroutineWorker(context,params) {
    override suspend fun doWork(): Result = try {
        val repository = BestiaryRepository(ManorDatabase.getDatabase(applicationContext))
        repository.getMonsters(true)
        for(index in listOf("ghost","owlbear","wight")) repository.getMonsterDetails(index,true)
        ManorNotifications.send(applicationContext,"The three painted worlds are ready for offline exploration.")
        Result.success()
    } catch(e: CancellationException) { throw e } catch(e: Exception) { if(runAttemptCount < 3) Result.retry() else Result.failure() }
}
