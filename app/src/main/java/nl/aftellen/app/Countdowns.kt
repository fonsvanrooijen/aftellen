package nl.aftellen.app

import android.content.Context
import java.time.LocalDate

/** Eén aftelmoment. Datums worden opgeslagen als "epoch day". */
data class Countdown(
    val name: String,
    val target: LocalDate?,
    /** Dag waarop het moment is ingesteld: het beginpunt van de ring. */
    val start: LocalDate?,
) {
    val isSet: Boolean get() = target != null

    fun daysLeft(today: LocalDate = LocalDate.now()): Long? =
        target?.let { it.toEpochDay() - today.toEpochDay() }

    /** 0.0 = net ingesteld, 1.0 = de dag is bereikt. */
    fun progress(today: LocalDate = LocalDate.now()): Float {
        val t = target ?: return 0f
        val s = start ?: today
        val total = t.toEpochDay() - s.toEpochDay()
        if (total <= 0) return 1f
        val done = today.toEpochDay() - s.toEpochDay()
        return (done.toFloat() / total).coerceIn(0f, 1f)
    }
}

object CountdownStore {
    const val COUNT = 3
    private const val PREFS = "countdowns"

    fun load(context: Context): List<Countdown> {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return (0 until COUNT).map { i ->
            Countdown(
                name = p.getString("name_$i", "") ?: "",
                target = p.getLong("target_$i", Long.MIN_VALUE)
                    .takeIf { it != Long.MIN_VALUE }?.let(LocalDate::ofEpochDay),
                start = p.getLong("start_$i", Long.MIN_VALUE)
                    .takeIf { it != Long.MIN_VALUE }?.let(LocalDate::ofEpochDay),
            )
        }
    }

    fun save(context: Context, items: List<Countdown>) {
        val e = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        items.forEachIndexed { i, c ->
            e.putString("name_$i", c.name)
            if (c.target != null) e.putLong("target_$i", c.target.toEpochDay()) else e.remove("target_$i")
            if (c.start != null) e.putLong("start_$i", c.start.toEpochDay()) else e.remove("start_$i")
        }
        e.apply()
    }
}
