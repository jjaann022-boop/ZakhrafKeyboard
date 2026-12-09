package com.zakhraf.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {

    private val bg = Color.parseColor("#14141A")
    private val card = Color.parseColor("#1E1E26")
    private val accent = Color.parseColor("#B794F6")
    private val muted = Color.parseColor("#A0A0B0")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(44), dp(20), dp(28))
        }

        // ---- الترويسة ----
        root.addView(text("✦", 44f, accent, Gravity.CENTER))
        root.addView(text("كيبورد الزخارف", 26f, Color.WHITE, Gravity.CENTER, bold = true))
        root.addView(
            text("رموز وخطوط زخرفية بتظهر عند الكل", 14f, muted, Gravity.CENTER)
                .apply { setPadding(0, dp(4), 0, dp(24)) }
        )

        // ---- الخطوات ----
        root.addView(
            stepCard("1", "فعّل الكيبورد", "اضغط الزر وشغّل «كيبورد الزخارف» من القائمة.", "تفعيل الكيبورد") {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        )
        root.addView(
            stepCard("2", "اختاره للكتابة", "اضغط الزر واختار كيبورد الزخارف.", "اختيار الكيبورد") {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .showInputMethodPicker()
            }
        )

        // ---- خانة التجربة ----
        val testCard = card().apply {
            addView(text("3  جرّبه هون", 16f, Color.WHITE, Gravity.START, bold = true))
            addView(EditText(this@MainActivity).apply {
                hint = "اكتب هون للتجربة"
                setHintTextColor(muted)
                setTextColor(Color.WHITE)
                textSize = 20f
                setPadding(dp(12), dp(12), dp(12), dp(12))
                background = rounded(Color.parseColor("#2A2A35"), 10)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = dp(10) }
            })
        }
        root.addView(testCard)

        // ---- ملاحظات ----
        val tips = card().apply {
            addView(text("ملاحظات", 16f, Color.WHITE, Gravity.START, bold = true))
            addView(
                text(
                    "• الزخارف بتنكتب بخانة «الاسم (Name)» بانستقرام، مو اسم المستخدم.\n" +
                        "• الخطوط الزخرفية بتشتغل على الحروف الإنجليزية بس.\n" +
                        "• قسم «قوالب» فيه صيغ مكتوب فيها «زينة» عشان ما حدا يفكرها توثيق.",
                    14f, muted, Gravity.START
                ).apply { setPadding(0, dp(8), 0, 0); setLineSpacing(dp(3).toFloat(), 1f) }
            )
        }
        root.addView(tips)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(bg)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            addView(root)
        }
        setContentView(scroll)
    }

    // ---------- مكونات ----------

    private fun stepCard(
        num: String, title: String, body: String, button: String, onClick: () -> Unit
    ): LinearLayout = card().apply {
        addView(text("$num  $title", 16f, Color.WHITE, Gravity.START, bold = true))
        addView(text(body, 14f, muted, Gravity.START).apply { setPadding(0, dp(4), 0, dp(12)) })
        addView(Button(this@MainActivity).apply {
            text = button
            isAllCaps = false
            textSize = 15f
            setTextColor(Color.parseColor("#1A1030"))
            background = rounded(accent, 12)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(46)
            )
            setOnClickListener { onClick() }
        })
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(16), dp(16), dp(16), dp(16))
        background = rounded(card, 16)
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = dp(12) }
    }

    private fun text(
        s: String, size: Float, color: Int, gravity: Int, bold: Boolean = false
    ): TextView = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        this.gravity = gravity
        if (bold) typeface = Typeface.DEFAULT_BOLD
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
    }

    private fun rounded(color: Int, radiusDp: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radiusDp).toFloat()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
