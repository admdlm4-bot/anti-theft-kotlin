package com.example.antitheft

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

class SecurityAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Toast.makeText(context, "تم تفعيل حماية الجهاز", Toast.LENGTH_SHORT).show()
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Toast.makeText(context, "تم إيقاف حماية الجهاز", Toast.LENGTH_SHORT).show()
    }

    override fun onPasswordFailed(context: Context, intent: Intent) {
        super.onPasswordFailed(context, intent)
        val prefs = context.getSharedPreferences("anti_theft_prefs", Context.MODE_PRIVATE)
        val failedCount = prefs.getInt("failed_attempts", 0) + 1
        prefs.edit().putInt("failed_attempts", failedCount).apply()

        Log.w("AntiTheft", "محاولة فك قفل فاشلة رقم: $failedCount")

        if (failedCount >= 3) {
            Log.e("AntiTheft", "تم تجاوز الحد الأقصى (3 محاولات فاشلة)!")
            // هنا يتم استدعاء منطق التقاط الصورة / الموقع / الإرسال لاحقاً
            prefs.edit().putInt("failed_attempts", 0).apply()
        }
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent) {
        super.onPasswordSucceeded(context, intent)
        val prefs = context.getSharedPreferences("anti_theft_prefs", Context.MODE_PRIVATE)
        prefs.edit().putInt("failed_attempts", 0).apply()
    }
}
