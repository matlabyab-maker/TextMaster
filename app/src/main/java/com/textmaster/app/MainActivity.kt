package com.textmaster.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.widget.*

/**
 * TextMaster v1.0 starter.
 * No Unicode normalization or removal of ZWJ / variation selectors is performed.
 */
class MainActivity : Activity() {
    private lateinit var editor: EditText
    private lateinit var status: TextView

    companion object {
        private const val REQUEST_OPEN = 1001
        private const val REQUEST_SAVE = 1002
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        editor.setText(sampleText())
        status.text = "آماده | متن یونیکد بدون پاک‌سازی خودکار"
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            setBackgroundColor(0xFF202124.toInt())
        }

        page.addView(TextView(this).apply {
            text = "TextMaster"
            textSize = 21f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(8), dp(10))
        }, LinearLayout.LayoutParams(-1, dp(44)))

        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        toolbar.addView(button("بازکردن") { openFile() }, weightParams())
        toolbar.addView(button("ذخیره") { saveFile() }, weightParams())
        toolbar.addView(button("نمونه ایموجی") {
            editor.setText(sampleText())
        }, weightParams())

        page.addView(toolbar)

        status = TextView(this).apply {
            textSize = 12f
            setTextColor(0xFFBDBDBD.toInt())
            setPadding(dp(8), dp(7), dp(8), dp(7))
        }

        page.addView(status)

        editor = EditText(this).apply {
            setTextColor(0xFFF1F1F1.toInt())
            setHintTextColor(0xFF9E9E9E.toInt())
            hint = "متن را اینجا باز یا وارد کنید…"
            textSize = 15f
            typeface = Typeface.MONOSPACE
            gravity = Gravity.TOP or Gravity.START
            setPadding(dp(10), dp(10), dp(10), dp(10))
            setBackgroundColor(0xFF171717.toInt())
            setHorizontallyScrolling(false)
            isSingleLine = false
            includeFontPadding = true
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(editor, FrameLayout.LayoutParams(-1, -2))
        }

        page.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(page)
    }

    private fun button(label: String, action: () -> Unit) =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 12f
            setOnClickListener { action() }
        }

    private fun weightParams() =
        LinearLayout.LayoutParams(0, dp(48), 1f)

    private fun openFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        startActivityForResult(intent, REQUEST_OPEN)
    }

    private fun saveFile() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/plain"
            putExtra(Intent.EXTRA_TITLE, "TextMaster.txt")
        }

        startActivityForResult(intent, REQUEST_SAVE)
    }

    @Deprecated("Starter uses this callback for broad Android compatibility.")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return

        val uri: Uri = data?.data ?: return

        try {
            when (requestCode) {
                REQUEST_OPEN -> {
                    contentResolver.openInputStream(uri)?.use { input ->
                        editor.setText(
                            input.bufferedReader(Charsets.UTF_8).readText()
                        )
                    }

                    status.text = "فایل باز شد"
                }

                REQUEST_SAVE -> {
                    contentResolver.openOutputStream(uri, "wt")?.use {
                        it.write(
                            editor.text.toString().toByteArray(Charsets.UTF_8)
                        )
                    }

                    status.text = "ذخیره شد: UTF-8"

                    Toast.makeText(
                        this,
                        "فایل ذخیره شد",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } catch (e: Exception) {
            status.text =
                "خطا: ${e.localizedMessage ?: "عملیات ناموفق"}"

            Toast.makeText(
                this,
                status.text,
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun sampleText() = """
TextMaster — Unicode / Emoji test

val supplementalEmoji = listOf(
    "🫠","🫢","🫣","🫡","🫥","🫤","🥹","🫶","🫰","🤌",
    "🤏","🫳","🫴","🫱","🫲","🫸","🫷","🫵","🫦","🧏",
    "🧑","👨","👩","🧒","👶","👵","👴","🧔","👮","👷",
    "🧑‍⚕️","🧑‍🍳","🧑‍🎓","🧑‍🏫","🧑‍💻","🧑‍🔧","🧑‍🚀","🧑‍🎨","🧑‍🚒","🧑‍✈️",
    "🐈‍⬛","🦬","🦣","🦫","🦥","🦦","🦨","🦡","🦤","🪿",
    "🪼","🪸","🪷","🪻","🪴","🪹","🪺","🪵","🪨","🪬",
    "🫧","🪩","🪅","🪆","🪇","🪈","🪉","🪏","🪙","🪪"
)

فارسی + English + mixed text:
سلام دنیا! Hello world! 🫶 🧑‍💻 🐈‍⬛

Flags: 🇮🇷 🇺🇸 🇬🇧 🇯🇵 🇺🇳
Skin tones: 👍 👍🏻 👍🏼 👍🏽 👍🏾 👍🏿
""".trimIndent()

    private fun dp(value: Int) =
        (value * resources.displayMetrics.density).toInt()
}
