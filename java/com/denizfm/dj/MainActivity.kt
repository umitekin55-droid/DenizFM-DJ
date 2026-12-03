
package com.denizfm.dj

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {

    private lateinit var ip: EditText
    private lateinit var port: EditText
    private lateinit var password: EditText
    private lateinit var mount: EditText
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 30, 24, 30)
            setBackgroundColor(Color.rgb(10, 15, 30))
        }

        fun field(hint: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText {
            return EditText(this).apply {
                this.hint = hint
                inputType = type
                setSingleLine(true)
                setTextColor(Color.WHITE)
                setHintTextColor(Color.LTGRAY)
                setPadding(15, 12, 15, 12)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 58
                ).apply { bottomMargin = 12 }
                setBackgroundColor(Color.rgb(35, 45, 65))
            }
        }

        val title = TextView(this).apply {
            text = "DENIZFM DJ"
            textSize = 30f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "INTERNET RADIO BROADCAST"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        ip = field("Sunucu IP / Host")
        port = field("Port", InputType.TYPE_CLASS_NUMBER)
        password = field("Yayın şifresi", InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        mount = field("Mount point (Icecast: /live)")

        status = TextView(this).apply {
            text = "Bağlantı bekleniyor"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.YELLOW)
        }

        val connect = Button(this).apply {
            text = "CONNECT"
            setOnClickListener {
                if (ip.text.isBlank() ||
                    port.text.isBlank() ||
                    password.text.isBlank()
                ) {
                    status.text = "IP, port ve şifre gerekli!"
                } else {
                    status.text = "Bağlantı motoru henüz eklenmedi."
                }
            }
        }

        val disconnect = Button(this).apply {
            text = "DISCONNECT"
            setOnClickListener {
                status.text = "Yayın durduruldu."
            }
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(Space(this), LinearLayout.LayoutParams(1, 25))
        layout.addView(ip)
        layout.addView(port)
        layout.addView(password)
        layout.addView(mount)
        layout.addView(connect)
        layout.addView(disconnect)
        layout.addView(status)

        setContentView(layout)
    }
}
