package com.nandakishore.fitnessledger

import com.nandakishore.fitnessledger.data.LedgerStorage
import com.nandakishore.fitnessledger.data.LedgerWrite

class InMemoryLedgerStorage : LedgerStorage {
    private val values = mutableMapOf<String, Any>()

    override fun string(key: String): String? = values[key] as? String

    override fun int(key: String, default: Int): Int = values[key] as? Int ?: default

    override fun long(key: String, default: Long): Long = values[key] as? Long ?: default

    @Suppress("UNCHECKED_CAST")
    override fun stringSet(key: String): Set<String> = values[key] as? Set<String> ?: emptySet()

    override fun write(block: LedgerWrite.() -> Unit) {
        block(object : LedgerWrite {
            override fun putString(key: String, value: String?) {
                if (value == null) values.remove(key) else values[key] = value
            }

            override fun putInt(key: String, value: Int) {
                values[key] = value
            }

            override fun putLong(key: String, value: Long) {
                values[key] = value
            }

            override fun putStringSet(key: String, value: Set<String>) {
                values[key] = value
            }

            override fun remove(key: String) {
                values.remove(key)
            }
        })
    }
}
