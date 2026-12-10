package com.example.antitheft

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var devicePolicyManager: DevicePolicyManager
    private lateinit var adminComponent: ComponentName
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        devicePolicyManager = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminComponent = ComponentName(this, SecurityAdminReceiver::class.java)

        statusText = TextView(this).apply {
            textSize = 18f
            setPadding(48, 80, 48, 32)
        }

        val activateButton = Button(this).apply {
            text = "تفعيل صلاحية إدارة الجهاز"
            setOnClickListener {
                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                    putExtra(
                        DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        "مطلوب لمراقبة محاولات فك القفل الفاشلة وحماية الجهاز."
                    )
                }
                startActivity(intent)
            }
        }

        val permissionsButton = Button(this).apply {
            text = "طلب أذونات الكاميرا والموقع"
            setOnClickListener {
                requestNeededPermissions()
            }
        }

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(statusText)
            addView(activateButton)
            addView(permissionsButton)
        }

        setContentView(layout)
        updateStatus()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val isActive = devicePolicyManager.isAdminActive(adminComponent)
        statusText.text = if (isActive) {
            "حالة الحماية: مفعّلة وجاهزة لمراقبة محاولات الدخول."
        } else {
            "حالة الحماية: غير مفعّلة بعد. اضغط على الزر بالأسفل للتفعيل."
        }
    }

    private fun requestNeededPermissions() {
        val needed = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ).filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needed.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 100)
        }
    }
}
