package com.example.smsexpense

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class Db(ctx: Context) : SQLiteOpenHelper(ctx, "expenses.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE tx(id INTEGER PRIMARY KEY, key TEXT UNIQUE, amount REAL, debit INTEGER, merchant TEXT, date INTEGER, body TEXT)")
    }
    override fun onUpgrade(db: SQLiteDatabase, o: Int, n: Int) {}

    fun insert(t: Tx) {
        val v = ContentValues().apply {
            put("key", "${t.date}_${t.body.hashCode()}")
            put("amount", t.amount); put("debit", if (t.debit) 1 else 0)
            put("merchant", t.merchant); put("date", t.date); put("body", t.body)
        }
        writableDatabase.insertWithOnConflict("tx", null, v, SQLiteDatabase.CONFLICT_IGNORE)
    }

    fun since(from: Long): List<Tx> {
        val out = ArrayList<Tx>()
        readableDatabase.rawQuery(
            "SELECT amount,debit,merchant,date,body FROM tx WHERE date>=? ORDER BY date DESC", arrayOf(from.toString())
        ).use { c ->
            while (c.moveToNext()) out.add(Tx(c.getDouble(0), c.getInt(1) == 1, c.getString(2), c.getLong(3), c.getString(4)))
        }
        return out
    }
}
