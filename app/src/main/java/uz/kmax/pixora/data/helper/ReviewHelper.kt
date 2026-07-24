package uz.kmax.pixora.data.helper

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.play.core.review.ReviewManagerFactory

object ReviewHelper {

    fun showReviewDialog(activity: Activity) {
        val manager = ReviewManagerFactory.create(activity)
        val request = manager.requestReviewFlow()
        
        request.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val reviewInfo = task.result
                val flow = manager.launchReviewFlow(activity, reviewInfo)
                flow.addOnCompleteListener { _ ->
                    // Review oqimi tugadi (foydalanuvchi baho berdimi yoki yo'qmi, bilib bo'lmaydi)
                    Log.d("ReviewHelper", "Review flow completed")
                }
            } else {
                Log.e("ReviewHelper", "Review request failed: ${task.exception?.message}")
            }
        }
    }
}
