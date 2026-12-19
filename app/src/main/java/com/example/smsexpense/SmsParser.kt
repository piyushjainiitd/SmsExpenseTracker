package com.example.smsexpense

data class Tx(val amount: Double, val debit: Boolean, val merchant: String, val date: Long, val body: String)

object SmsParser {
    private val amountRe = Regex("""(?i)(?:rs\.?|inr|₹|usd|\$|€|£)\s?([\d,]+(?:\.\d{1,2})?)""")
    private val debitRe = Regex("""(?i)\b(debited|spent|paid|purchase|withdrawn|sent|payment of|charged)\b""")
    private val creditRe = Regex("""(?i)\b(credited|received|deposited|refund)\b""")
    private val otpRe = Regex("""(?i)\b(otp|one[- ]time|verification code)\b""")
    private val merchantRe = Regex(
        """(?i)\b(?:at|to|towards|info[:\-])\s+([A-Za-z0-9&.\-@ ]{2,30}?)(?=\s+(?:on|via|using|ref|avl|bal|upi|from)\b|[.,;]|$)"""
    )

    fun parse(body: String, date: Long): Tx? {
        if (otpRe.containsMatchIn(body)) return null
        val amt = amountRe.find(body)?.groupValues?.get(1)?.replace(",", "")?.toDoubleOrNull() ?: return null
        val isDebit = debitRe.containsMatchIn(body)
        val isCredit = creditRe.containsMatchIn(body)
        if (!isDebit && !isCredit) return null
        val merchant = merchantRe.find(body)?.groupValues?.get(1)?.trim() ?: "Unknown"
        return Tx(amt, isDebit && !(isCredit && !isDebit), merchant, date, body)
    }
}
