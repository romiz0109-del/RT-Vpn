package com.rt.vpn

import android.app.Activity
import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

private val NIGHT = Color.parseColor("#0D1B36")
private val CARD = Color.parseColor("#152850")
private val AMBER = Color.parseColor("#FFC857")
private val TEXT = Color.parseColor("#EEF4FF")
private val MUTED = Color.parseColor("#9DB4DE")

class PowerButton(context: Context) : View(context) {
    var active = false
        set(value) { field = value; invalidate() }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        val c = width / 2f
        paint.style = Paint.Style.FILL
        if (active) {
            paint.color = 0x33FFC857
            canvas.drawCircle(c, c, c, paint)
        }
        paint.color = if (active) AMBER else CARD
        canvas.drawCircle(c, c, c * 0.86f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = c * 0.07f
        paint.color = if (active) NIGHT else MUTED
        val r = c * 0.3f
        canvas.drawArc(c - r, c - r, c + r, c + r, -55f, 290f, false, paint)
        canvas.drawLine(c, c - r * 1.25f, c, c - r * 0.15f, paint)
    }
}

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun label(text: String, size: Float, color: Int) = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        gravity = Gravity.CENTER
    }

    private fun rounded(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(18).toFloat()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("rt", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            fitsSystemWindows = true
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.parseColor("#1D3A73"), NIGHT, NIGHT))
        }
        val button = PowerButton(this)
        val state = label("Не подключено", 26f, TEXT)
        val info = label("Вставьте ключ и нажмите на кнопку", 15f, MUTED)
        val key = EditText(this).apply {
            hint = "vless://..."
            setHintTextColor(MUTED)
            setTextColor(TEXT)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(prefs.getString("key", ""))
        }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(CARD)
            setPadding(dp(18), dp(16), dp(18), dp(12))
            addView(label("Ваш ключ", 14f, MUTED).apply { gravity = Gravity.START })
            addView(key)
        }
        button.contentDescription = "Подключить"
        button.setOnClickListener {
            val value = key.text.toString().trim()
            val uri = Uri.parse(value)
            if (uri.scheme == "vless" && uri.host != null && uri.port > 0) {
                prefs.edit().putString("key", value).apply()
                state.text = "Ключ принят"
                info.text = "${uri.host}:${uri.port}\nПодключение появится на этапе 2"
            } else {
                state.text = "Ключ не подходит"
                info.text = "Скопируйте ссылку vless:// целиком"
            }
        }
        fun wide(top: Int) = LinearLayout.LayoutParams(-1, -2).apply {
            setMargins(dp(24), dp(top), dp(24), 0)
        }
        root.addView(label("RT-Vpn", 22f, TEXT), wide(24))
        root.addView(button, LinearLayout.LayoutParams(dp(220), dp(220)).apply { topMargin = dp(56) })
        root.addView(state, wide(28))
        root.addView(info, wide(8))
        root.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        root.addView(card, wide(16).apply { bottomMargin = dp(24) })
        setContentView(root)
    }
}
