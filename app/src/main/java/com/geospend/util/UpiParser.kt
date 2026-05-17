package com.geospend.util

/**
 * Parses UPI payment notifications from Google Pay, PhonePe, Paytm, BHIM, etc.
 * Returns null if the notification is NOT a payment notification.
 */
object UpiParser {

    data class ParsedPayment(
        val amount: String,
        val merchant: String,
        val sourceApp: String
    )

    // Package names of known UPI apps
    val UPI_PACKAGES = setOf(
        "com.google.android.apps.nbu.paisa.user",   // Google Pay
        "net.one97.paytm",                           // Paytm
        "com.phonepe.app",                           // PhonePe
        "in.org.npci.upiapp",                        // BHIM
        "com.amazon.mShop.android.shopping",         // Amazon Pay
        "com.whatsapp",                              // WhatsApp Pay
        "com.freecharge.android",                    // Freecharge
        "com.mobikwik_new",                          // MobiKwik
        "com.axis.mobile",                           // Axis Bank
        "com.sbi.lotusintouch",                      // SBI YONO
        "com.csam.icici.bank.imobile",               // ICICI iMobile
        "com.dreamplug.androidapp",                  // CRED
        "in.juspay.hyperpay",                        // JusPay
        "com.myairtelapp",                           // Airtel Thanks
        "com.muthootfincorp.gold",                   // Muthoot
        "com.snapwork.hdfc",                         // HDFC
        "com.kotak.mahindra.kotak811",               // Kotak
        "org.telegram.messenger",                    // Just in case
    )

    // Friendly app names
    private val APP_NAMES = mapOf(
        "com.google.android.apps.nbu.paisa.user" to "Google Pay",
        "net.one97.paytm" to "Paytm",
        "com.phonepe.app" to "PhonePe",
        "in.org.npci.upiapp" to "BHIM",
        "com.amazon.mShop.android.shopping" to "Amazon Pay",
        "com.whatsapp" to "WhatsApp Pay",
        "com.freecharge.android" to "Freecharge",
        "com.mobikwik_new" to "MobiKwik",
        "com.dreamplug.androidapp" to "CRED",
        "com.myairtelapp" to "Airtel Pay"
    )

    // Regex patterns for amount extraction — ordered by specificity
    private val AMOUNT_PATTERNS = listOf(
        // ₹1,234.56 or ₹1234
        Regex("""₹\s*([0-9,]+(?:\.[0-9]{1,2})?)"""),
        // Rs. 1234 or Rs 1234
        Regex("""[Rr][Ss]\.?\s*([0-9,]+(?:\.[0-9]{1,2})?)"""),
        // INR 1234
        Regex("""INR\s*([0-9,]+(?:\.[0-9]{1,2})?)"""),
        // "amount of 1234"
        Regex("""amount\s+of\s+([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE),
        // plain number after "paid" / "sent" / "debited"
        Regex("""(?:paid|sent|debited|payment of)\s+([0-9,]+(?:\.[0-9]{1,2})?)""", RegexOption.IGNORE_CASE)
    )

    // Keywords that confirm a PAYMENT (not just any notification)
    private val PAYMENT_KEYWORDS = listOf(
        "paid", "payment successful", "payment of", "sent", "debited",
        "transferred", "transaction successful", "money sent", "paid to",
        "upi payment", "payment done", "amount debited", "₹", "rs.", "inr"
    )

    // Keywords that indicate INCOMING money — we skip these
    private val CREDIT_KEYWORDS = listOf(
        "received", "credited", "money received", "you got", "refund",
        "cashback", "added to wallet", "reward"
    )

    /**
     * Try to parse a payment from notification title + body.
     * Returns null if this isn't a payment notification we should capture.
     */
    fun parse(packageName: String, title: String?, body: String?, ticker: String?): ParsedPayment? {
        val combined = listOf(title, body, ticker)
            .filterNotNull()
            .joinToString(" ")
            .lowercase()

        // Must be from a UPI app OR contain clear UPI payment language
        val isFromUpiApp = packageName in UPI_PACKAGES
        val hasPaymentKeyword = PAYMENT_KEYWORDS.any { combined.contains(it) }

        if (!isFromUpiApp && !hasPaymentKeyword) return null

        // Skip incoming credit notifications
        if (CREDIT_KEYWORDS.any { combined.contains(it) }) return null

        // Extract amount
        val fullText = listOf(title, body, ticker).filterNotNull().joinToString(" ")
        val amount = extractAmount(fullText) ?: return null // no amount = not a payment we care about

        // Extract merchant
        val merchant = extractMerchant(fullText)

        val appName = APP_NAMES[packageName] ?: inferAppName(packageName)

        return ParsedPayment(
            amount = amount,
            merchant = merchant,
            sourceApp = appName
        )
    }

    private fun extractAmount(text: String): String? {
        for (pattern in AMOUNT_PATTERNS) {
            val match = pattern.find(text)
            if (match != null) {
                val raw = match.groupValues[1].replace(",", "")
                val num = raw.toDoubleOrNull() ?: continue
                if (num <= 0) continue
                // Format nicely
                return if (num == num.toLong().toDouble()) {
                    "₹${num.toLong()}"
                } else {
                    "₹${"%.2f".format(num)}"
                }
            }
        }
        return null
    }

    private fun extractMerchant(text: String): String {
        // Try "paid to X", "sent to X", "payment to X"
        val toPattern = Regex(
            """(?:paid|sent|payment|transferred)\s+(?:to|at)\s+([A-Za-z0-9 &'._-]{2,40})""",
            RegexOption.IGNORE_CASE
        )
        toPattern.find(text)?.groupValues?.get(1)?.trim()?.let {
            if (it.isNotBlank() && !it.first().isDigit()) return it.capitalizeWords()
        }

        // Try "to X" after amount
        val afterAmountPattern = Regex(
            """₹[0-9,.]+ (?:to|at) ([A-Za-z0-9 &'._-]{2,40})""",
            RegexOption.IGNORE_CASE
        )
        afterAmountPattern.find(text)?.groupValues?.get(1)?.trim()?.let {
            if (it.isNotBlank()) return it.capitalizeWords()
        }

        return "UPI Payment"
    }

    private fun inferAppName(packageName: String): String {
        // Best-effort from package name e.g. "com.hdfc.bank" → "Hdfc Bank"
        return packageName.split(".").lastOrNull()
            ?.replace(Regex("[^a-zA-Z ]"), " ")
            ?.trim()
            ?.capitalizeWords()
            ?: "UPI App"
    }

    private fun String.capitalizeWords(): String =
        split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        }
}
