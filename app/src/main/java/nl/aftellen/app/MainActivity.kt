package nl.aftellen.app

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var items: MutableList<Countdown>
    private val cardIds = intArrayOf(R.id.card0, R.id.card1, R.id.card2)
    private val dateFormat = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale("nl", "NL"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        items = CountdownStore.load(this).toMutableList()

        cardIds.forEachIndexed { i, id ->
            val card = findViewById<View>(id)
            card.findViewById<TextView>(R.id.card_title).text = "Aftelmoment ${i + 1}"

            val name = card.findViewById<EditText>(R.id.card_name)
            name.setText(items[i].name)
            name.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    items[i] = items[i].copy(name = s?.toString()?.trim() ?: "")
                    persist()
                }
            })

            card.findViewById<Button>(R.id.card_date).setOnClickListener { pickDate(i) }
            card.findViewById<Button>(R.id.card_clear).setOnClickListener {
                items[i] = Countdown("", null, null)
                name.setText("")
                persist()
                refresh()
            }
        }
        refresh()
    }

    override fun onResume() {
        super.onResume()
        // Accentkleur kan veranderd zijn (nieuwe achtergrond); ververs ook de widget.
        refresh()
        CountdownWidget.updateAll(this)
    }

    private fun pickDate(i: Int) {
        val current = items[i].target ?: LocalDate.now().plusDays(30)
        DatePickerDialog(this, { _, y, m, d ->
            val chosen = LocalDate.of(y, m + 1, d)
            // Nieuwe datum: de ring begint vanaf vandaag te vullen.
            val start = if (chosen == items[i].target) items[i].start else LocalDate.now()
            items[i] = items[i].copy(target = chosen, start = start)
            persist()
            refresh()
        }, current.year, current.monthValue - 1, current.dayOfMonth).show()
    }

    private fun persist() {
        CountdownStore.save(this, items)
        CountdownWidget.updateAll(this)
    }

    private fun refresh() {
        val colors = RingPainter.ringColors(this)
        val size = (resources.displayMetrics.density * 56).toInt()
        val today = LocalDate.now()
        cardIds.forEachIndexed { i, id ->
            val card = findViewById<View>(id)
            val item = items[i]
            card.findViewById<ImageView>(R.id.card_ring)
                .setImageBitmap(RingPainter.draw(size, colors[i], item.progress(today), item.isSet))
            val days = item.daysLeft(today)
            card.findViewById<TextView>(R.id.card_days).text = when {
                days == null -> "–"
                days < 0 -> "✓"
                else -> days.toString()
            }
            card.findViewById<Button>(R.id.card_date).text =
                item.target?.format(dateFormat) ?: "Kies een datum"
            card.findViewById<TextView>(R.id.card_status).text = when {
                days == null -> "Nog niet ingesteld"
                days < 0 -> "Voorbij"
                days == 0L -> "Vandaag!"
                days == 1L -> "Nog 1 dag"
                else -> "Nog $days dagen"
            }
        }
    }
}
