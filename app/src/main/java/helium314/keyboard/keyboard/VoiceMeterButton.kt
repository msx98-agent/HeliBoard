// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.keyboard

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.widget.ImageButton
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.settings.Settings

/** Draw a level fill inside our existing mic icon without changing its touch bounds. */
class VoiceMeterButton @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = android.R.attr.imageButtonStyle
) : ImageButton(context, attrs, defStyleAttr) {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val head = Path()
    private var recording = false
    private var level = 0f
    private var processing = false

    fun setMeter(active: Boolean, progress: Boolean, rms: Float) {
        val starting = active && !recording
        recording = active
        processing = progress
        // Smooth the actual reported signal (no simulated volume).
        level = if (!active || progress) 0f else if (starting) rms else level * 0.3f + rms * 0.7f
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!recording && !processing) return
        val icon = drawable ?: return
        val bounds = icon.bounds
        if (bounds.isEmpty) return
        canvas.save()
        canvas.translate(paddingLeft.toFloat(), paddingTop.toFloat())
        canvas.concat(imageMatrix)
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
        canvas.scale(bounds.width() / 960f, bounds.height() / 960f)
        // The geometry here corresponds to the cavity of the existing material microphone.
        val cavity = RectF(432f, 154f, 528f, 486f)
        head.reset()
        head.addRoundRect(cavity, 48f, 48f, Path.Direction.CW)
        canvas.clipPath(head)
        fill.color = Settings.getValues().mColors.get(ColorType.KEY_ICON)
        fill.alpha = if (processing) 170 else 50
        canvas.drawRect(cavity, fill)
        if (!processing) {
            fill.color = Settings.getValues().mColors.get(ColorType.ACTION_KEY_BACKGROUND)
            fill.alpha = 255
            val height = cavity.height() * level.coerceIn(0f, 1f)
            canvas.drawRect(cavity.left, cavity.bottom - height, cavity.right, cavity.bottom, fill)
        }
        canvas.restore()
    }
}
