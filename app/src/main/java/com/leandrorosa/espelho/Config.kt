package com.leandrorosa.espelho

import android.content.Context

class Config(context: Context) {
    private val prefs = context.getSharedPreferences("espelho", Context.MODE_PRIVATE)

    init {
        if (!prefs.contains("topic")) newPairing()
    }

    fun newPairing() {
        prefs.edit()
            .putString("topic", "esp_" + Crypto.randomToken(18))
            .putString("key", Crypto.randomToken(32))
            .apply()
    }

    val topic: String get() = prefs.getString("topic", "")!!
    val key: String get() = prefs.getString("key", "")!!
    val code: String get() = "$topic.$key"

    var enabled: Boolean
        get() = prefs.getBoolean("enabled", true)
        set(v) = prefs.edit().putBoolean("enabled", v).apply()

    /** Só os apps marcados são encaminhados. */
    var apps: Set<String>
        get() = prefs.getStringSet("apps", emptySet())!!.toSet()
        set(v) = prefs.edit().putStringSet("apps", v).apply()
}
