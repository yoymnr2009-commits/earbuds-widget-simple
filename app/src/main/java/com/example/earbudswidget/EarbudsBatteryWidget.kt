package com.example.earbudswidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.ColorStateList
import android.os.Build
import android.provider.Settings
import android.widget.RemoteViews

class EarbudsBatteryWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            left: UnitBatteryState = UnitBatteryState(80, false),
            right: UnitBatteryState = UnitBatteryState(28, false),
            caseBox: UnitBatteryState = UnitBatteryState(12, true),
            deviceName: String = "Soundcore"
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_earbuds_three_parts)
            views.setTextViewText(R.id.tv_widget_title, deviceName)

            bindUnit(views, left, R.id.tv_pct_left, R.id.pb_left, R.id.iv_state_left)
            bindUnit(views, right, R.id.tv_pct_right, R.id.pb_right, R.id.iv_state_right)
            bindUnit(views, caseBox, R.id.tv_pct_case, R.id.pb_case, R.id.iv_state_case)

            val clickIntent = buildDeviceDetailsIntent(context)
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                clickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun bindUnit(
            views: RemoteViews,
            state: UnitBatteryState,
            tvPctId: Int,
            pbId: Int,
            ivStateId: Int
        ) {
            val clamped = state.percentage.coerceIn(0, 100)
            val color = resolveBatteryColor(clamped)

            views.setTextViewText(tvPctId, "$clamped%")
            views.setTextColor(tvPctId, color)

            views.setProgressBar(pbId, 100, clamped, false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                views.setColorStateList(pbId, "setProgressTintList", ColorStateList.valueOf(color))
            }

            if (state.isCharging) {
                views.setImageViewResource(ivStateId, R.drawable.ic_bolt_charging)
                views.setInt(ivStateId, "setColorFilter", Color.parseColor("#FFD54F"))
            } else {
                views.setImageViewResource(ivStateId, R.drawable.ic_battery_indicator)
                views.setInt(ivStateId, "setColorFilter", color)
            }
        }

        private fun resolveBatteryColor(pct: Int): Int {
            return when {
                pct > 20 -> Color.parseColor("#4CAF50")
                pct > 5 -> {
                    val ratio = ((20 - pct) / 15f).coerceIn(0f, 1f)
                    lerpColor(Color.parseColor("#FFD54F"), Color.parseColor("#FF1744"), ratio)
                }
                else -> Color.parseColor("#FF1744")
            }
        }

        private fun lerpColor(startColor: Int, endColor: Int, fraction: Float): Int {
            val f = fraction.coerceIn(0f, 1f)
            val a = (Color.alpha(startColor) + f * (Color.alpha(endColor) - Color.alpha(startColor))).toInt()
            val r = (Color.red(startColor) + f * (Color.red(endColor) - Color.red(startColor))).toInt()
            val g = (Color.green(startColor) + f * (Color.green(endColor) - Color.green(startColor))).toInt()
            val b = (Color.blue(startColor) + f * (Color.blue(endColor) - Color.blue(startColor))).toInt()
            return Color.argb(a, r, g, b)
        }

        private fun buildDeviceDetailsIntent(context: Context): Intent {
            val candidates = listOf(
                Intent("android.settings.BLUETOOTH_DEVICE_DETAILS").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
                Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            for (intent in candidates) {
                if (intent.resolveActivity(context.packageManager) != null) {
                    return intent
                }
            }
            return Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}
