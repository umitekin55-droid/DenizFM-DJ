
package com.denizfm.dj

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var ip: EditText
    private lateinit var port: EditText
    private lateinit var password: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 24)
            setBackgroundColor(Color.rgb(8, 13, 28))
        }

        fun addText(text: String, size: Float) {
            root.addView(TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(8, 12, 8, 12)
            })
        }

        fun addInput(hint: String, type: Int): EditText {
            val edit = EditText(this).apply {
                this.hint = hint
                inputType = type
                setSingleLine(true)
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                setPadding(16, 12, 16, 12)
                setBackgroundColor(Color.rgb(28, 38, 58))
            }

            root.addView(edit, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 58
            ))

            return edit
        }

        fun addButton(text: String, action: () -> Unit) {
            root.addView(Button(this).apply {
                this.text = text
                setOnClickListener { action() }
            }, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 60
            ))
        }

        addText("DENİZFM DJ", 30f)
        addText("PROFESYONEL RADYO YAYIN PANELİ", 13f)

        addText("SUNUCU AYARLARI", 18f)

        ip = addInput("Sunucu IP / Adres",
            android.text.InputType.TYPE_CLASS_TEXT)

        port = addInput("Yayın Portu",
            android.text.InputType.TYPE_CLASS_NUMBER)

        password = addInput("Yayın Şifresi",
            android.text.InputType.TYPE_CLASS_TEXT or
            android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD)

        status = TextView(this).apply {
            text = "● YAYINA BAĞLI DEĞİL"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.YELLOW)
            setPadding(8, 25, 8, 25)
        }

        root.addView(status)

        addButton("YAYINA BAĞLAN") {
            val server = ip.text.toString().trim()
            val serverPort = port.text.toString().trim()
            val pass = password.text.toString()

            if (server.isEmpty() || serverPort.isEmpty() || pass.isEmpty()) {
                status.text = "Sunucu bilgilerini doldurun."
            } else {
                status.text = "Bilgiler hazır. Yayın bağlantı modülü henüz eklenmedi."
            }
        }

        addButton("YAYINI KES") {
            status.text = "● YAYINA BAĞLI DEĞİL"
        }

        addText("CANLI YAYIN KONTROLÜ", 18f)

        addButton("MİKROFON") {
            status.text = "Mikrofon modülü sonraki aşamada eklenecek."
        }

        addButton("YAPAY ZEKÂ ANONS") {
            status.text = "Yapay zekâ anons modülü sonraki aşamada eklenecek."
        }

        addButton("DİNLEYİCİ İSTEKLERİ") {
            status.text = "İstek sistemi sonraki aşamada eklenecek."
        }

        addText("DENİZFM DJ © 2026", 12f)

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }
}
