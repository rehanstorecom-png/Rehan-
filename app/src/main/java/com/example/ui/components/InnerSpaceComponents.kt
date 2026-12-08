package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage

@Composable
fun SpaceCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val colors = MaterialTheme.colorScheme
  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = colors.surface,
      tonalElevation = 2.dp,
      border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.45f)),
    ) {
      Column(modifier = Modifier.padding(16.dp), content = content)
    }
  } else {
    Surface(
      modifier = modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = colors.surface,
      tonalElevation = 2.dp,
      border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.45f)),
    ) {
      Column(modifier = Modifier.padding(16.dp), content = content)
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  subtitle: String? = null,
  actionLabel: String? = null,
  actionTag: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Spacer(Modifier.width(12.dp))
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    if (actionLabel != null && onAction != null) {
      TextButton(
        onClick = onAction,
        modifier =
          Modifier.minimumInteractiveComponentSize().let {
            if (actionTag != null) it.testTag(actionTag) else it
          },
      ) {
        Text(actionLabel)
      }
    }
  }
}

@Composable
fun ProgressRing(
  progress: Float,
  centerText: String,
  modifier: Modifier = Modifier,
  size: Dp = 76.dp,
  strokeWidth: Dp = 7.dp,
) {
  val trackColor = MaterialTheme.colorScheme.surfaceVariant
  val activeColor = MaterialTheme.colorScheme.primary
  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val stroke = strokeWidth.toPx()
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
      )
      drawArc(
        color = activeColor,
        startAngle = -90f,
        sweepAngle = (progress.coerceIn(0f, 1f) * 360f),
        useCenter = false,
        style = Stroke(width = stroke, cap = StrokeCap.Round),
      )
    }
    Text(
      text = centerText,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
fun EmptyStateBanner(
  icon: ImageVector,
  title: String,
  hint: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  actionTag: String? = null,
  onAction: (() -> Unit)? = null,
) {
  SpaceCard(modifier = modifier) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(56.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(28.dp),
          )
        }
      }
      Spacer(Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(Modifier.height(12.dp))
        FilledTonalButton(
          onClick = onAction,
          modifier =
            Modifier.minimumInteractiveComponentSize().let {
              if (actionTag != null) it.testTag(actionTag) else it
            },
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}

@Composable
fun <T> HubSubTabRow(
  items: List<T>,
  selected: T,
  labelOf: (T) -> String,
  tagPrefix: String,
  onSelect: (T) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items.forEach { item ->
      val isSelected = item == selected
      FilterChip(
        selected = isSelected,
        onClick = { onSelect(item) },
        label = { Text(labelOf(item)) },
        modifier = Modifier.minimumInteractiveComponentSize().testTag("${tagPrefix}_${labelOf(item).lowercase().replace(" ", "_")}"),
      )
    }
  }
}

fun localizedGreeting(language: AppLanguage): String =
  when (language) {
    AppLanguage.ENGLISH -> "Welcome to your sanctuary"
    AppLanguage.URDU -> "خوش آمدید — آپ کی ذاتی دنیا"
    AppLanguage.HINDI -> "आपकी निजी दुनिया में स्वागत है"
    AppLanguage.ROMAN_URDU -> "Khush Amdeed — Aapka Personal Space"
  }

fun dayOfWeekShort(day: Int): String =
  when (day) {
    1 -> "Mon"
    2 -> "Tue"
    3 -> "Wed"
    4 -> "Thu"
    5 -> "Fri"
    6 -> "Sat"
    else -> "Sun"
  }
