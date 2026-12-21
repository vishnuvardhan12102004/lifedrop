package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlin.coroutines.resume
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.suspendCancellableCoroutine

object LocationHelper {
  fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a =
      sin(dLat / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
    return earthRadiusKm * c
  }

  fun formatDistance(km: Double): String {
    return when {
      km < 1.0 -> "${(km * 1000).toInt().coerceAtLeast(100)} m away"
      km < 10.0 -> String.format(java.util.Locale.US, "%.1f km away", km)
      else -> "${km.toInt()} km away"
    }
  }

  @SuppressLint("MissingPermission")
  suspend fun fetchCurrentLocation(context: Context): Location? {
    return suspendCancellableCoroutine { cont ->
      val client = LocationServices.getFusedLocationProviderClient(context)
      val cts = CancellationTokenSource()
      cont.invokeOnCancellation { cts.cancel() }

      client
        .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
        .addOnSuccessListener { fresh ->
          if (fresh != null) {
            cont.resume(fresh)
          } else {
            client.lastLocation
              .addOnSuccessListener { last -> cont.resume(last) }
              .addOnFailureListener { cont.resume(null) }
          }
        }
        .addOnFailureListener {
          client.lastLocation
            .addOnSuccessListener { last -> cont.resume(last) }
            .addOnFailureListener { cont.resume(null) }
        }
    }
  }
}
