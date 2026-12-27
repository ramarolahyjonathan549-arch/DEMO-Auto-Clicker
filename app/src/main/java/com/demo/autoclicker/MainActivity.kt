package com.demo.autoclicker

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val appField = EditText(this).apply {
            hint = "App component, oh: com.demo/.Main"
            setText(prefs.getString("app_component", "com.demo/.Main"))
        }
        val textField = EditText(this).apply {
            hint = "Bouton hotadiavina"
            setText(prefs.getString("button_text", "Accepter et continuer"))
        }
        val delayField = EditText(this).apply {
            hint = "Délai en secondes"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(prefs.getInt("delay_seconds", 2).toString())
        }
        val status = TextView(this).apply {
            text = "1) Enable Accessibility service. 2) Enter app and button text. 3) Start."
            textSize = 16f
        }
        val enable = Button(this).apply {
            text = "OPEN ACCESSIBILITY SETTINGS"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val start = Button(this).apply {
            text = "START"
            setOnClickListener {
                val component = appField.text.toString().trim()
                val target = textField.text.toString().trim()
                val delay = delayField.text.toString().toIntOrNull() ?: 2
                if (component.isBlank() || target.isBlank()) {
                    Toast.makeText(this@MainActivity, "Fenoy ny champs rehetra", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                prefs.edit()
                    .putString("app_component", component)
                    .putString("button_text", target)
                    .putInt("delay_seconds", delay.coerceIn(0, 60))
                    .putBoolean("armed", true)
                    .apply()

                try {
                    val cn = ComponentName.unflattenFromString(component)
                        ?: throw IllegalArgumentException("Format component tsy mety")
                    val launch = Intent().setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launch)
                    status.text = "Mitady: $target"
                } catch (e: Exception) {
                    prefs.edit().putBoolean("armed", false).apply()
                    Toast.makeText(this@MainActivity, "Tsy afaka manokatra app: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
        val stop = Button(this).apply {
            text = "STOP"
            setOnClickListener {
                prefs.edit().putBoolean("armed", false).apply()
                status.text = "Automation stopped."
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            addView(TextView(this@MainActivity).apply {
                text = "DEMO AUTO CLICKER"
                textSize = 22f
            })
            addView(appField)
            addView(textField)
            addView(delayField)
            addView(enable)
            addView(start)
            addView(stop)
            addView(status)
        }
        setContentView(layout)
    }
}
