package nl.aftellen.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.TypedValue
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.ZoneId

class CountdownWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, buildViews(context)) }
        scheduleMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_MIDNIGHT,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED -> updateAll(context)
        }
    }

    override fun onDisabled(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(midnightIntent(context))
    }

    companion object {
        const val ACTION_MIDNIGHT = "nl.aftellen.app.MIDNIGHT"
        private val ROW_RING = intArrayOf(R.id.ring0, R.id.ring1, R.id.ring2)
        private val ROW_NUM = intArrayOf(R.id.num0, R.id.num1, R.id.num2)
        private val ROW_NAME = intArrayOf(R.id.name0, R.id.name1, R.id.name2)

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CountdownWidget::class.java))
            if (ids.isNotEmpty()) {
                ids.forEach { manager.updateAppWidget(it, buildViews(context)) }
                scheduleMidnight(context)
            }
        }

        private fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_countdown)
            val items = CountdownStore.load(context)
            val colors = RingPainter.ringColors(context)
            val today = LocalDate.now()
            val sizePx = (context.resources.displayMetrics.density * 96).toInt()

            items.forEachIndexed { i, item ->
                val days = item.daysLeft(today)
                val bmp = RingPainter.draw(sizePx, colors[i], item.progress(today), item.isSet)
                views.setImageViewBitmap(ROW_RING[i], bmp)

                val (text, sp) = when {
                    days == null -> "–" to 18f
                    days < 0 -> "Voorbij" to 9f
                    days == 0L -> "Vandaag!" to 9f
                    days < 100 -> days.toString() to 20f
                    days < 1000 -> days.toString() to 16f
                    else -> days.toString() to 12f
                }
                views.setTextViewText(ROW_NUM[i], text)
                views.setTextViewTextSize(ROW_NUM[i], TypedValue.COMPLEX_UNIT_SP, sp)
                views.setTextViewText(
                    ROW_NAME[i],
                    item.name.ifBlank { if (item.isSet) "Moment ${i + 1}" else "Niet ingesteld" },
                )
            }

            val open = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }

        private fun midnightIntent(context: Context): PendingIntent =
            PendingIntent.getBroadcast(
                context, 1,
                Intent(context, CountdownWidget::class.java).setAction(ACTION_MIDNIGHT),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )

        /** Plant een (niet-exacte, batterijzuinige) update vlak na middernacht. */
        private fun scheduleMidnight(context: Context) {
            val next = LocalDate.now().plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant().toEpochMilli() + 60_000L
            context.getSystemService(AlarmManager::class.java)
                .set(AlarmManager.RTC, next, midnightIntent(context))
        }
    }
}
