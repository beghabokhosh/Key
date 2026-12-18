package com.beghabokhosh.keyphone.ui

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.beghabokhosh.keyphone.PhonePrefs
import com.beghabokhosh.keyphone.R
import com.beghabokhosh.keyphone.ime.PhoneImeService

/**
 * First-run setup wizard — the onboarding flow of the reference APKs
 * (FontsType SetupWizardActivity / Hacker's Keyboard first-run): enable
 * the IME in system settings, pick it, then start typing.
 */
class WizardActivity : Activity() {

    private var step = 0
    private lateinit var title: TextView
    private lateinit var body: TextView
    private lateinit var action: Button
    private lateinit var next: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(32), dp(32), dp(32), dp(32))
            setBackgroundColor(Color.rgb(0x0B, 0x0B, 0x0E))
        }

        title = TextView(this).apply {
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        body = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.rgb(0xAA, 0xAA, 0xAA))
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(24))
        }
        action = Button(this)
        next = Button(this).apply {
            text = getString(R.string.wizard_next)
            setOnClickListener {
                if (step >= 2) finishWizard() else showStep(step + 1)
            }
        }
        val skip = Button(this).apply {
            text = getString(R.string.wizard_skip)
            setOnClickListener { finishWizard() }
        }

        root.addView(title)
        root.addView(body)
        root.addView(action, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        root.addView(next, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(12)
        })
        root.addView(skip, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(8)
        })
        setContentView(root)
        showStep(0)
    }

    override fun onResume() {
        super.onResume()
        // Auto-advance once the keyboard has actually been enabled+chosen.
        if (step == 1 && isImeEnabled()) showStep(2)
    }

    private fun showStep(s: Int) {
        step = s
        when (s) {
            0 -> {
                title.text = getString(R.string.wizard_step1_title)
                body.text = getString(R.string.wizard_step1_body)
                action.text = getString(R.string.wizard_step1_btn)
                action.setOnClickListener {
                    startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                }
                next.visibility = android.view.View.VISIBLE
            }
            1 -> {
                title.text = getString(R.string.wizard_step2_title)
                body.text = getString(R.string.wizard_step2_body)
                action.text = getString(R.string.wizard_step2_btn)
                action.setOnClickListener {
                    // No Settings.ACTION_* picker constant exists — use the
                    // IMM picker dialog, falling back to the IME settings page.
                    val imm = getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                        as? android.view.inputmethod.InputMethodManager
                    val pickerShown = try {
                        imm?.showInputMethodPicker()
                        true
                    } catch (_: Exception) {
                        false
                    }
                    if (!pickerShown) {
                        startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                    }
                }
                next.visibility = android.view.View.VISIBLE
            }
            else -> {
                title.text = getString(R.string.wizard_step3_title)
                body.text = getString(R.string.wizard_step3_body)
                action.visibility = android.view.View.GONE
                next.text = getString(R.string.wizard_finish)
            }
        }
    }

    private fun isImeEnabled(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_INPUT_METHODS) ?: return false
        val component = ComponentName(this, PhoneImeService::class.java).flattenToString()
        val alt = ComponentName(this, PhoneImeService::class.java).packageName + "/" +
            PhoneImeService::class.java.name
        return enabled.contains(component) || enabled.contains(alt)
    }

    private fun finishWizard() {
        PhonePrefs.get(this).edit().putBoolean(PhonePrefs.WIZARD_DONE, true).apply()
        finish()
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
