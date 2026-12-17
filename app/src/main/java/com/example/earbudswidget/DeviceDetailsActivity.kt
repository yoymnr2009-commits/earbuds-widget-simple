package com.example.earbudswidget

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings

class DeviceDetailsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val intents = listOf(
            Intent("android.settings.BLUETOOTH_DEVICE_DETAILS"),
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        ).map { it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); it }

        for (intent in intents) {
            try {
                if (packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null) {
                    startActivity(intent)
                    finish()
                    return
                }
            } catch (e: Exception) {
            }
        }

        try {
            startActivity(intents.last())
        } catch (e: Exception) {
        }
        finish()
    }
}
