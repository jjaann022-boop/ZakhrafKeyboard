package com.zakhraf.keyboard

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView

/**
 * كيبورد زخارف: رموز Unicode حقيقية + خطوط زخرفية + قوالب أسماء.
 * كل شي بينكتب كنص عادي، فبيظهر عند كل الناس وبكل التطبيقات.
 */
class ZakhrafService : InputMethodService() {

    private enum class Mode { SYMBOLS, FONTS, TEMPLATES }

    private var mode = Mode.SYMBOLS
    private var fontIndex = 1
    private var upper = false

    private lateinit var content: LinearLayout

    // ---------- بيانات ----------

    private val symbols = listOf(
        "✦", "✧", "⟡", "❖", "⋆", "⊹", "⚝", "✺",
        "☾", "☽", "ꨄ", "ᯓ", "♱", "♛", "♕", "☬",
        "𓂀", "❀", "✿", "❁", "❃", "☘", "✾", "❋",
        "『", "』", "【", "】", "《", "》", "〖", "〗",
        "♡", "❥", "❣", "♥", "☆", "★", "✪", "✯",
        "⚡", "🔥", "💎", "🔷", "💠", "🌀", "✨", "👑",
        "🖤", "🤍", "💜", "🦋", "🌙", "🕊️", "🌹", "🖇️",
        "—", "•", "·", "_", ".", "|", "~", "°"
    )

    // قوالب فيها توضيح صريح إنها زينة، مو توثيق
    private val templates = listOf(
        "✦ ", " ✦", "✦  ✦", "⟡  ⟡",
        "❖  ❖", "☾ ", "💎 ", "👑 ",
        "✔️ زينة", "☑️ (ديكور)", "✔ مو موثّق 😄", "🔵✔ fake",
        "🔵✔ (مزيف)", "✔️ (مزيف)", "🔷✔ (مزيف)", "💠 (مزيف)"
    )

    private val fontNames = listOf("عادي", "Script", "Fraktur", "Bold Italic", "Mono", "Circled")

    private val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

    // ---------- تحويل الخطوط ----------

    private fun styled(c: Char, f: Int): String {
        val isUpper = c in 'A'..'Z'
        val isLower = c in 'a'..'z'
        if (!isUpper && !isLower) return c.toString()
        val (u, l) = when (f) {
            1 -> 0x1D4D0 to 0x1D4EA   // Script Bold
            2 -> 0x1D56C to 0x1D586   // Fraktur Bold
            3 -> 0x1D63C to 0x1D656   // Sans Bold Italic
            4 -> 0x1D670 to 0x1D68A   // Monospace
            5 -> 0x24B6 to 0x24D0     // Circled
            else -> return c.toString()
        }
        val cp = if (isUpper) u + (c - 'A') else l + (c - 'a')
        return String(Character.toChars(cp))
    }

    // ---------- واجهة ----------

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1E1E24"))
            setPadding(dp(6), dp(6), dp(6), dp(6))
        }

        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        tabs.addView(tab("رموز", Mode.SYMBOLS))
        tabs.addView(tab("خطوط", Mode.FONTS))
        tabs.addView(tab("قوالب", Mode.TEMPLATES))
        tabs.addView(key("🌐", 0.6f) {
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                .showInputMethodPicker()
        })

        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

        root.addView(tabs)
        root.addView(content)
        render()
        return root
    }

    private fun render() {
        content.removeAllViews()
        when (mode) {
            Mode.SYMBOLS -> renderGrid(symbols, 8)
            Mode.TEMPLATES -> renderGrid(templates, 4)
            Mode.FONTS -> renderFonts()
        }
    }

    private fun renderGrid(items: List<String>, perRow: Int) {
        val scroll = ScrollView(this)
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        items.chunked(perRow).forEach { chunk ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            chunk.forEach { s ->
                row.addView(key(s, 1f) { currentInputConnection?.commitText(s, 1) })
            }
            // تعبئة الصف الأخير
            repeat(perRow - chunk.size) { row.addView(spacer()) }
            box.addView(row)
        }
        scroll.addView(box)
        content.addView(
            scroll,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(200))
        )
        content.addView(bottomRow())
    }

    private fun renderFonts() {
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        top.addView(key("الخط: ${fontNames[fontIndex]}  ⟳", 3f) {
            fontIndex = (fontIndex + 1) % fontNames.size
            render()
        })
        content.addView(top)

        val digits = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        "1234567890".forEach { d ->
            digits.addView(key(d.toString(), 1f) { currentInputConnection?.commitText(d.toString(), 1) })
        }
        content.addView(digits)

        rows.forEach { letters ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            letters.forEach { ch ->
                val shown = styled(if (upper) ch.uppercaseChar() else ch, fontIndex)
                row.addView(key(shown, 1f) {
                    currentInputConnection?.commitText(shown, 1)
                    if (upper) { upper = false; render() }
                })
            }
            content.addView(row)
        }

        val mix = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        mix.addView(key(if (upper) "⬆" else "⇧", 1.4f) { upper = !upper; render() })
        listOf("_", ".", "-", "@").forEach { s ->
            mix.addView(key(s, 1f) { currentInputConnection?.commitText(s, 1) })
        }
        content.addView(mix)
        content.addView(bottomRow())
    }

    private fun bottomRow(): LinearLayout {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(key("⌫", 1.2f) { deleteOne() })
        row.addView(key("مسافة", 4f) { currentInputConnection?.commitText(" ", 1) })
        row.addView(key("↵", 1.2f) { sendDefaultEditorAction(true) })
        return row
    }

    private fun deleteOne() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            // يحذف حرف Unicode كامل (حتى لو مكوّن من جزئين)
            ic.deleteSurroundingTextInCodePoints(1, 0)
        }
    }

    // ---------- أدوات صغيرة ----------

    private fun tab(label: String, m: Mode): Button =
        key(label, 1f) { mode = m; render() }

    private fun key(label: String, weight: Float, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 17f
            setTextColor(Color.WHITE)
            minWidth = 0
            minHeight = 0
            setPadding(0, 0, 0, 0)
            background = GradientDrawable().apply {
                cornerRadius = dp(8).toFloat()
                setColor(Color.parseColor("#34343F"))
            }
            layoutParams = LinearLayout.LayoutParams(0, dp(46), weight).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun spacer(): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
