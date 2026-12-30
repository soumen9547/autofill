package com.example.smartautofill

import android.app.Activity
import android.app.AutofillManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var list: LinearLayout
    private val rows = mutableListOf<Pair<EditText, EditText>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
        }
        root.addView(TextView(this).apply {
            text = "Smart Autofill"
            textSize = 26f
        })
        root.addView(TextView(this).apply {
            text = "Save field-name → value pairs. Android may show these as Autofill suggestions."
            textSize = 14f
            setPadding(0, 8, 0, 16)
        })

        val enable = Button(this).apply {
            text = "Open Android Autofill settings"
            setOnClickListener {
                try {
                    startActivity(Intent(Settings.ACTION_SETTINGS))
                    Toast.makeText(this@MainActivity,
                        "In Settings, search for Autofill service and select Smart Autofill.",
                        Toast.LENGTH_LONG).show()
                } catch (_: Exception) {
                    Toast.makeText(this@MainActivity, "Open Settings and search Autofill.", Toast.LENGTH_LONG).show()
                }
            }
        }
        root.addView(enable)

        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(list, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val add = Button(this).apply {
            text = "Add field"
            setOnClickListener { addRow("", "") }
        }
        root.addView(add)

        val save = Button(this).apply {
            text = "Save values"
            setOnClickListener { saveValues() }
        }
        root.addView(save)

        setContentView(root)

        val existing = Store.read(this)
        if (existing.isEmpty()) {
            addRow("name", "Soumen")
            addRow("email", "")
        } else {
            existing.forEach { (k, v) -> addRow(k, v) }
        }
    }

    private fun addRow(key: String, value: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 8, 0, 8)
        }
        val keyInput = EditText(this).apply {
            hint = "Field name (e.g. name)"
            setSingleLine(true)
            setText(key)
        }
        val valueInput = EditText(this).apply {
            hint = "Value (e.g. Soumen)"
            setSingleLine(true)
            setText(value)
        }
        val params = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        row.addView(keyInput, params)
        row.addView(valueInput, params)
        val remove = Button(this).apply {
            text = "×"
            setOnClickListener {
                list.removeView(row)
                rows.removeAll { it.first == keyInput }
            }
        }
        row.addView(remove)
        list.addView(row)
        rows.add(keyInput to valueInput)
    }

    private fun saveValues() {
        val values = linkedMapOf<String, String>()
        rows.forEach { (key, value) ->
            val k = key.text.toString().trim().lowercase()
            val v = value.text.toString()
            if (k.isNotBlank() && v.isNotBlank()) values[k] = v
        }
        Store.write(this, values)
        Toast.makeText(this, "Saved ${values.size} entries", Toast.LENGTH_SHORT).show()
    }
}
