package com.natam.producthunt.data

import android.content.Context

/**
 * Preferências de exibição do app, sem segredos.
 *
 * Guarda o modo "Um por vez" (um produto por vez na tela), para ele
 * continuar ligado depois de fechar e reabrir o app.
 */
class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isOneAtATime(): Boolean = prefs.getBoolean(KEY_ONE_AT_A_TIME, false)

    fun setOneAtATime(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ONE_AT_A_TIME, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "product_hunt_settings"
        private const val KEY_ONE_AT_A_TIME = "one_at_a_time"
    }
}
