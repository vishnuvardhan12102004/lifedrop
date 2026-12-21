package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AvailabilityStatus
import com.example.model.DonorWithDistance
import com.example.model.UserLocation
import com.example.ui.theme.AvailableGreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.TempAmber
import com.example.ui.theme.UnavailableSlate
import com.example.util.SecurityUtils
import kotlin.math.cos

/**
 * Clean offline-capable proximity radar map rendered with Compose Canvas.
 * Displays the requester's center pin, distance radius rings (5/10/20/50 km),
 * and color-coded donor pins proportional to their real latitude/longitude bearing.
 */
@Composable
fun NearbyRadarMapCard(
  userLocation: UserLocation,
  donors: List<DonorWithDistance>,
  activeRadiusKm: Int?,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val maxRangeKm = (activeRadiusKm ?: 50).toFloat().coerceAtLeast(10f)
  val primaryColor = MaterialTheme.colorScheme.primary
  val outlineColor = MaterialTheme.colorScheme.outline

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = null,
            tint = primaryColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Proximity Map (${activeRadiusKm?.let { "${it} km" } ?: "All India"})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
        TextButton(
          onClick = {
            SecurityUtils.openMapsLocation(
              context,
              userLocation.latitude,
              userLocation.longitude,
              userLocation.label,
            )
          }
        ) {
          Text("Google Maps", style = MaterialTheme.typography.labelMedium)
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.Outlined.OpenInNew,
            contentDescription = "Open Google Maps",
            modifier = Modifier.size(14.dp),
          )
        }
      }

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF9FAFC)),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val center = Offset(size.width / 2f, size.height / 2f)
          val maxDrawRadius = (size.minDimension / 2f) * 0.88f

          // Subtle radar grid crosshairs
          drawLine(
            color = outlineColor.copy(alpha = 0.5f),
            start = Offset(0f, center.y),
            end = Offset(size.width, center.y),
            strokeWidth = 1.2f,
          )
          drawLine(
            color = outlineColor.copy(alpha = 0.5f),
            start = Offset(center.x, 0f),
            end = Offset(center.x, size.height),
            strokeWidth = 1.2f,
          )

          // Concentric distance rings
          val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
          listOf(0.33f, 0.66f, 1.0f).forEachIndexed { idx, fraction ->
            drawCircle(
              color = if (idx == 2) primaryColor.copy(alpha = 0.35f) else outlineColor.copy(alpha = 0.7f),
              radius = maxDrawRadius * fraction,
              center = center,
              style = Stroke(width = if (idx == 2) 2.2f else 1.5f, pathEffect = dash),
            )
          }

          // Center fill pulse
          drawCircle(
            color = primaryColor.copy(alpha = 0.08f),
            radius = maxDrawRadius,
            center = center,
          )

          // Plot matching donors using approximate equirectangular projection from center
          val latScaleKm = 111.0
          val lonScaleKm = 111.0 * cos(Math.toRadians(userLocation.latitude)).coerceAtLeast(0.2)

          donors.take(40).forEach { item ->
            val dxKm = (item.donor.longitude - userLocation.longitude) * lonScaleKm
            val dyKm = -(item.donor.latitude - userLocation.latitude) * latScaleKm
            val normX = (dxKm / maxRangeKm).toFloat()
            val normY = (dyKm / maxRangeKm).toFloat()
            val distNorm = kotlin.math.sqrt(normX * normX + normY * normY)
            val clampedFactor = if (distNorm > 0.96f) 0.96f / distNorm else 1f
            val pinOffset =
              Offset(
                x = center.x + normX * clampedFactor * maxDrawRadius,
                y = center.y + normY * clampedFactor * maxDrawRadius,
              )

            val pinColor =
              when (AvailabilityStatus.fromKey(item.donor.availabilityStatus)) {
                AvailabilityStatus.AVAILABLE -> AvailableGreen
                AvailabilityStatus.TEMP_UNAVAILABLE -> TempAmber
                AvailabilityStatus.NOT_AVAILABLE -> UnavailableSlate
              }

            drawCircle(color = Color.White, radius = 10f, center = pinOffset)
            drawCircle(color = pinColor, radius = 7.5f, center = pinOffset)
          }

          // User center pin
          drawCircle(color = Color.White, radius = 13f, center = center)
          drawCircle(color = CrimsonPrimary, radius = 9f, center = center)
        }

        // Compass badge top-right
        Text(
          text = "${donors.size} plotted",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier =
            Modifier.align(Alignment.TopEnd)
              .padding(8.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(Color.White.copy(alpha = 0.9f))
              .padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }

      Spacer(modifier = Modifier.height(10.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MapLegendDot(color = CrimsonPrimary, label = "You")
        MapLegendDot(color = AvailableGreen, label = "Available")
        MapLegendDot(color = TempAmber, label = "Temp. Away")
        MapLegendDot(color = UnavailableSlate, label = "Unavailable")
      }
    }
  }
}

@Composable
private fun MapLegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
