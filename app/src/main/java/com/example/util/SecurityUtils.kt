package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object SecurityUtils {
  fun generateSalt(): String {
    val bytes = ByteArray(16)
    SecureRandom().nextBytes(bytes)
    return Base64.encodeToString(bytes, Base64.NO_WRAP)
  }

  fun hashPin(pin: String, salt: String): String {
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest("$salt:$pin".toByteArray(Charsets.UTF_8))
    return Base64.encodeToString(digest, Base64.NO_WRAP)
  }

  fun verifyPin(pin: String, salt: String, expectedHash: String): Boolean {
    if (salt.isBlank() || expectedHash.isBlank()) return false
    return hashPin(pin, salt) == expectedHash
  }

  fun maskPhone(phone: String): String {
    val digits = phone.filter { it.isDigit() }
    if (digits.length < 4) return "••••"
    return "••••••${digits.takeLast(4)}"
  }

  fun normalizePhone(phone: String): String {
    return phone.filter { it.isDigit() || it == '+' }.take(15)
  }

  fun openDialer(context: Context, phoneNumber: String) {
    val cleaned = normalizePhone(phoneNumber)
    if (cleaned.isBlank()) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
  }

  fun openMapsLocation(context: Context, lat: Double, lon: Double, label: String) {
    val encoded = Uri.encode(label)
    val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($encoded)")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
  }

  fun openEmail(context: Context, email: String, subject: String) {
    val intent =
      Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:$email")
        putExtra(Intent.EXTRA_SUBJECT, subject)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
  }

  fun daysSinceDonation(isoDate: String): Long? {
    if (isoDate.isBlank()) return null
    return runCatching {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val parsed = sdf.parse(isoDate.trim()) ?: return null
        val diffMillis = Date().time - parsed.time
        TimeUnit.MILLISECONDS.toDays(diffMillis)
      }
      .getOrNull()
  }

  fun eligibilityMessage(isoDate: String): String {
    if (isoDate.isBlank()) return "First-time donor — confirm eligibility at clinic"
    val days = daysSinceDonation(isoDate) ?: return "Confirm 90-day gap with doctor"
    return when {
      days < 0 -> "Invalid date — please update"
      days >= 90 -> "$days days since last donation (meets 90-day gap; confirm medically)"
      else -> "${90 - days} days remaining until typical 90-day gap"
    }
  }
}
