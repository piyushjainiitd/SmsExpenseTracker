package com.example.smsexpense

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {
    private lateinit var db: Db
    private lateinit var summary: TextView
    private lateinit var list: ListView
    private val fmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        db = Db(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 32, 32, 32) }
        summary = TextView(this).apply { textSize = 18f; setTypeface(null, Typeface.BOLD) }
        val btn = Button(this).apply { text = "Scan SMS inbox"; setOnClickListener { ensurePermsThenScan() } }
        list = ListView(this)
        root.addView(summary); root.addView(btn); root.addView(list)
        setContentView(root)
        refresh()
        if (hasPerms()) scan()
    }

    private fun hasPerms() = checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED

    private fun ensurePermsThenScan() {
        if (hasPerms()) scan()
        else requestPermissions(arrayOf(Manifest.permission.READ_SMS, Manifest.permission.RECEIVE_SMS), 1)
    }

    override fun onRequestPermissionsResult(rc: Int, p: Array<out String>, r: IntArray) {
        if (r.isNotEmpty() && r[0] == PackageManager.PERMISSION_GRANTED) scan()
        else Toast.makeText(this, "SMS permission is needed to track expenses", Toast.LENGTH_LONG).show()
    }

    private fun monthStart(): Long = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun scan() {
        var n = 0
        contentResolver.query(Uri.parse("content://sms/inbox"), arrayOf("body", "date"), "date>=?",
            arrayOf(monthStart().toString()), "date DESC")?.use { c ->
            while (c.moveToNext()) {
                SmsParser.parse(c.getString(0) ?: "", c.getLong(1))?.let { db.insert(it); n++ }
            }
        }
        Toast.makeText(this, "Scanned: $n transactions found", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun refresh() {
        val txs = db.since(monthStart())
        val spent = txs.filter { it.debit }.sumOf { it.amount }
        val income = txs.filter { !it.debit }.sumOf { it.amount }
        summary.text = "This month\nSpent: %.2f   Received: %.2f".format(spent, income)
        val rows = txs.map {
            "${if (it.debit) "−" else "+"} %.2f  ${it.merchant}\n${fmt.format(Date(it.date))}".format(it.amount)
        }
        list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
    }
}
