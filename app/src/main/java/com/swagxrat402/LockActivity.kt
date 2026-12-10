package com.swagxrat402

import android.app.Activity
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class LockActivity : Activity() {

    companion object {
        @Volatile
        var instance: LockActivity? = null
    }

    private lateinit var pinBox: EditText
    private lateinit var info: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this

        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )
        if (Build.VERSION.SDK_INT >= 27) {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON)
        }

        val pad = (24 * resources.displayMetrics.density).toInt()
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad, pad, pad)
            setBackgroundColor(Color.parseColor("#111318"))
        }

        val msg = Prefs.lockMsg(this)
        info = TextView(this).apply {
            text = if (msg.isNotEmpty()) msg else "Device terkunci"
            textSize = 20f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, pad)
        }
        box.addView(info)

        pinBox = EditText(this).apply {
            hint = "PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }
        box.addView(pinBox)

        box.addView(Button(this).apply {
            text = "Buka kunci"
            setOnClickListener { tryUnlock() }
        })

        val status = TextView(this).apply {
            text = "percobaan salah: ${Prefs.lockAttempts(this@LockActivity)}"
            textSize = 13f
            setTextColor(Color.GRAY)
            setPadding(0, pad, 0, 0)
        }
        info.tag = status
        box.addView(status)

        setContentView(box)
    }

    private fun tryUnlock() {
        val pin = pinBox.text.toString()
        if (Prefs.checkPin(this, pin)) {
            Prefs.setLockAttempts(this, 0)
            finish()
        } else {
            val n = Prefs.lockAttempts(this) + 1
            Prefs.setLockAttempts(this, n)
            (info.tag as? TextView)?.text = "percobaan salah: $n"
            Toast.makeText(this, "PIN salah", Toast.LENGTH_SHORT).show()
            pinBox.text.clear()
        }
    }

    // back diblokir selama overlay aktif; keluar hanya lewat PIN benar atau !unlockscreen
    @Deprecated("x")
    override fun onBackPressed() {
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }
}
