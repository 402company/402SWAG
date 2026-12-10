package com.swagxrat402

import android.content.Context
import java.io.File

object Buffer {
    private val lock = Any()

    fun append(ctx: Context, name: String, line: String) {
        synchronized(lock) {
            try {
                File(ctx.filesDir, "$name.log").appendText("${System.currentTimeMillis()} $line\n")
            } catch (_: Exception) {
            }
        }
    }

    fun dump(ctx: Context, name: String): String {
        synchronized(lock) {
            val f = File(ctx.filesDir, "$name.log")
            if (!f.exists()) return "(kosong)"
            val s = try {
                f.readText()
            } catch (_: Exception) {
                ""
            }
            f.delete()
            return if (s.isEmpty()) "(kosong)" else s
        }
    }
}
