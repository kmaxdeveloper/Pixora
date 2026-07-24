package uz.kmax.pixora.data.manager

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import uz.kmax.pixora.data.helper.NotificationHelper

class NotificationWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val helper = NotificationHelper(applicationContext)
        
        // Psixologik tortuvchi xabarlar ro'yxati
        val titles = listOf(
            "Pixora: Kunning eng qiziq vaqti!", 
            "Sizni kutishmoqda!", 
            "Miyani charxlaymiz!"
        )
        val messages = listOf(
            "Kechki dam olishni bir oz miya mashqi bilan boyiting! 🧠",
            "Bugungi darajani hali tugatmadingiz-ku? Davom etamiz! 🔥",
            "Yangi tangalar yig'ish vaqti keldi, o'yinga kiring! 💰"
        )
        
        val randomIndex = (titles.indices).random()
        helper.showLocalNotification(titles[randomIndex], messages[randomIndex])
        
        return Result.success()
    }
}