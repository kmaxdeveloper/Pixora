package uz.kmax.pixora.data.firebase

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import uz.kmax.pixora.data.helper.NotificationHelper

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        Log.d("FCM", "From: ${remoteMessage.from}")

        // Xabar tarkibini tekshirish
        remoteMessage.notification?.let {
            Log.d("FCM", "Message Notification Body: ${it.body}")
            
            // NotificationHelper orqali bildirishnomani ko'rsatish
            val helper = NotificationHelper(applicationContext)
            helper.showLocalNotification(
                it.title ?: "Pixora",
                it.body ?: "Yangi xabar bor!"
            )
        }

        // Agar ma'lumotlar (data payload) bo'lsa
        if (remoteMessage.data.isNotEmpty()) {
            Log.d("FCM", "Message data payload: ${remoteMessage.data}")
            // Bu yerda qo'shimcha mantiq yozish mumkin (masalan, ma'lum bir sahifani ochish)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Refreshed token: $token")
        // Tokenni serverga (Firebase RTDB yoki Firestore) yuborish mantiqi shu yerda bo'ladi
    }
}