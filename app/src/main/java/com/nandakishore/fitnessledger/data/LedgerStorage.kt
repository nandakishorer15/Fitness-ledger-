package com.nandakishore.fitnessledger.data

/** Small key/value contract so the repository can be tested without Android. */
interface LedgerStorage {
    fun string(key: String): String?
    fun int(key: String, default: Int = 0): Int
    fun long(key: String, default: Long = 0L): Long
    fun stringSet(key: String): Set<String>
    fun write(block: LedgerWrite.() -> Unit)
}

interface LedgerWrite {
    fun putString(key: String, value: String?)
    fun putInt(key: String, value: Int)
    fun putLong(key: String, value: Long)
    fun putStringSet(key: String, value: Set<String>)
    fun remove(key: String)
}
