package com.zakhraf.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (20 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 2, pad, pad)
            setBackgroundColor(Color.WHITE)
            layoutDirection = LinearLayout.LAYOUT_DIRECTION_RTL
        }

        val title = TextView(this).apply {
            text = "كيبورد الزخارف ✦"
            textSize = 26f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        val steps = TextView(this).apply {
            text = "1) اضغط «تفعيل الكيبورد» وشغّله من القائمة.\n" +
                "2) اضغط «اختيار الكيبورد» واختار كيبورد الزخارف.\n" +
                "3) اكتب بالخانة تحت للتجربة، وبعدها استعمله بأي تطبيق."
            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(0, pad, 0, pad)
        }

        val enable = Button(this).apply {
            text = "تفعيل الكيبورد"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }

        val pick = Button(this).apply {
            text = "اختيار الكيبورد"
            setOnClickListener {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                    .showInputMethodPicker()
            }
        }

        val test = EditText(this).apply {
            hint = "جرّب هون"
            textSize = 20f
        }

        root.addView(title)
        root.addView(steps)
        root.addView(enable)
        root.addView(pick)
        root.addView(test)
        setContentView(root)
    }
}
