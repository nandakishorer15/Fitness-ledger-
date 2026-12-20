package com.nandakishore.fitnessledger.data

import android.content.Context
import android.content.SharedPreferences

class AndroidLedgerStorage(context: Context) : LedgerStorage {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("fitness-ledger", Context.MODE_PRIVATE)

    override fun string(key: String): String? = prefs.getString(key, null)

    override fun int(key: String, default: Int): Int = prefs.getInt(key, default)

    override fun long(key: String, default: Long): Long = prefs.getLong(key, default)

    override fun stringSet(key: String): Set<String> =
        prefs.getStringSet(key, emptySet()) ?: emptySet()

    override fun write(block: LedgerWrite.() -> Unit) {
        val editor = prefs.edit()
        AndroidLedgerWrite(editor).apply(block)
        editor.apply()
    }
}

private class AndroidLedgerWrite(private val editor: SharedPreferences.Editor) : LedgerWrite {
    override fun putString(key: String, value: String?) {
        editor.putString(key, value)
    }

    override fun putInt(key: String, value: Int) {
        editor.putInt(key, value)
    }

    override fun putLong(key: String, value: Long) {
        editor.putLong(key, value)
    }

    override fun putStringSet(key: String, value: Set<String>) {
        editor.putStringSet(key, value)
    }

    override fun remove(key: String) {
        editor.remove(key)
    }
}
