package uz.kmax.pixora.data.manager

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.widget.Toast
import uz.kmax.pixora.R
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability

class UpdateManager(private val activity: Activity) {

    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(activity)
    private val MY_UPDATE_REQUEST_CODE = 123

    fun checkForUpdates() {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                // Faqat MAJBURIY yangilanishni boshlaymiz
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    activity,
                    com.google.android.play.core.appupdate.AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                    MY_UPDATE_REQUEST_CODE
                )
            }
        }.addOnFailureListener { e ->
            Log.e("UpdateManager", "Update check failed: ${e.message}")
        }
    }

    // Ilova resume bo'lganda majburiy yangilanish jarayonini tekshirib qo'yish
    fun resumeUpdate() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                // Agar majburiy yangilanish allaqachon boshlangan bo'lsa, uni davom ettiramiz
                appUpdateManager.startUpdateFlowForResult(
                    appUpdateInfo,
                    activity,
                    com.google.android.play.core.appupdate.AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
                    MY_UPDATE_REQUEST_CODE
                )
            }
        }
    }

    fun unregisterListener() {
        // Immediate update'da listener shart emas, lekin metod struktura uchun qoldirildi
    }
}
