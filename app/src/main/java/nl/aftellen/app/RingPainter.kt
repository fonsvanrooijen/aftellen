package nl.aftellen.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF

/** Tekent de voortgangsring met een iets donkerder gevuld midden. */
object RingPainter {

    /**
     * Drie duidelijk verschillende kleuren die passen bij de telefoon:
     * de accentkleur van het systeem (Material You) als basis, en die
     * kleur 120° en 240° gedraaid op de kleurencirkel.
     */
    fun ringColors(context: Context): List<Int> {
        val base = context.getColor(android.R.color.system_accent1_400)
        val hsv = FloatArray(3)
        Color.colorToHSV(base, hsv)
        // Zorg dat de kleuren ook bij een grijzig achtergrondthema herkenbaar blijven.
        hsv[1] = hsv[1].coerceAtLeast(0.45f)
        hsv[2] = hsv[2].coerceAtLeast(0.75f)
        return listOf(0f, 120f, 240f).map { shift ->
            Color.HSVToColor(floatArrayOf((hsv[0] + shift) % 360f, hsv[1], hsv[2]))
        }
    }

    fun darker(color: Int, factor: Float = 0.55f): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(color, hsv)
        hsv[2] *= factor
        return Color.HSVToColor(hsv)
    }

    fun draw(sizePx: Int, color: Int, progress: Float, active: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val stroke = sizePx * 0.11f
        val inset = stroke / 2f + 1f
        val oval = RectF(inset, inset, sizePx - inset, sizePx - inset)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Gevuld midden, iets donkerder dan de ring.
        paint.style = Paint.Style.FILL
        paint.color = if (active) darker(color) else Color.argb(60, 128, 128, 128)
        val r = sizePx / 2f - stroke - sizePx * 0.03f
        c.drawCircle(sizePx / 2f, sizePx / 2f, r, paint)

        // Achtergrond van de ring.
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = stroke
        paint.color = Color.argb(70, Color.red(color), Color.green(color), Color.blue(color))
        c.drawArc(oval, 0f, 360f, false, paint)

        // Voortgang, vanaf boven met de klok mee.
        if (active && progress > 0f) {
            paint.color = color
            paint.strokeCap = Paint.Cap.ROUND
            c.drawArc(oval, -90f, 360f * progress, false, paint)
        }
        return bmp
    }
}
