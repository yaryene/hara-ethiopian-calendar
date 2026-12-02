package com.haracalendar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.haracalendar.model.CalendarSystem
import com.haracalendar.theme.HaraRadius
import com.haracalendar.theme.HaraSpacing
import com.haracalendar.theme.HaraTheme

/**
 * Subtle geometric Ethiopian Tilet (woven diamond & chevron) accent bar.
 * Designed as a restrained cultural signature rather than heavy decoration.
 */
@Composable
fun TiletMotifStrip(
    modifier: Modifier = Modifier,
    height: Dp = 5.dp
) {
    val tokens = HaraTheme.tokens
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val h = size.height
        val step = h * 2.4f
        val count = (size.width / step).toInt() + 2
        val colors = listOf(tokens.highlandGreen, tokens.warmGold, tokens.lakeTana, tokens.abbayBlue)

        for (i in 0 until count) {
            val x = i * step
            val cx = x + step / 2f
            val cy = h / 2f
            val path = Path().apply {
                moveTo(cx, 0f)
                lineTo(x + step * 0.9f, cy)
                lineTo(cx, h)
                lineTo(x + step * 0.1f, cy)
                close()
            }
            drawPath(path = path, color = colors[i % colors.size].copy(alpha = 0.85f))
            drawCircle(
                color = tokens.warmGold.copy(alpha = 0.6f),
                radius = h * 0.16f,
                center = Offset(x, cy)
            )
        }
    }
}

@Composable
fun HaraTopBar(
    title: String,
    subtitle: String? = null,
    onOpenDrawer: () -> Unit,
    menuContentDescription: String = "Menu",
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val tokens = HaraTheme.tokens
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(tokens.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HaraSpacing.sm, vertical = HaraSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = menuContentDescription,
                    tint = tokens.textPrimary
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = HaraSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = tokens.warmGoldText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = tokens.textMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = trailingContent
                )
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }
        TiletMotifStrip(height = 3.dp)
    }
}

@Composable
fun HaraCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = HaraSpacing.lg,
    content: @Composable ColumnScope.() -> Unit
) {
    val tokens = HaraTheme.tokens
    val bg = if (elevated) tokens.surfaceElevated else tokens.surface
    val borderColor = accentBorder ?: tokens.border
    val shape = RoundedCornerShape(HaraRadius.lg)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        color = bg,
        shape = shape,
        tonalElevation = if (tokens.isDark) 0.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun HaraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val tokens = HaraTheme.tokens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = HaraSpacing.xxs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = tokens.textMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
        trailing?.invoke()
    }
}

@Composable
fun HaraCalendarSystemPill(
    activeSystem: CalendarSystem,
    ethiopianLabel: String,
    gregorianLabel: String,
    onSelect: (CalendarSystem) -> Unit,
    modifier: Modifier = Modifier,
    onHeroOverlay: Boolean = false
) {
    val tokens = HaraTheme.tokens
    val containerBg = if (onHeroOverlay) Color(0xCC07111E) else tokens.surfaceElevated
    val borderColor = if (onHeroOverlay) tokens.warmGold.copy(alpha = 0.45f) else tokens.border

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.pill))
            .background(containerBg)
            .border(1.dp, borderColor, RoundedCornerShape(HaraRadius.pill))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CalendarPillOption(
            label = ethiopianLabel,
            selected = activeSystem == CalendarSystem.ETHIOPIAN,
            selectedBg = tokens.warmGold,
            selectedText = tokens.onWarmGold,
            unselectedText = if (onHeroOverlay) Color.White else tokens.textSecondary,
            onClick = { onSelect(CalendarSystem.ETHIOPIAN) }
        )
        CalendarPillOption(
            label = gregorianLabel,
            selected = activeSystem == CalendarSystem.GREGORIAN,
            selectedBg = tokens.lakeTana,
            selectedText = Color.White,
            unselectedText = if (onHeroOverlay) Color.White else tokens.textSecondary,
            onClick = { onSelect(CalendarSystem.GREGORIAN) }
        )
    }
}

@Composable
private fun CalendarPillOption(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedText: Color,
    unselectedText: Color,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(if (selected) selectedBg else Color.Transparent)
    val fg by animateColorAsState(if (selected) selectedText else unselectedText)
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(HaraRadius.pill))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun <T> HaraSegmentedToggle(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = HaraTheme.tokens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HaraRadius.md))
            .background(tokens.surfaceVariant)
            .border(1.dp, tokens.border, RoundedCornerShape(HaraRadius.md))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bg by animateColorAsState(if (isSelected) tokens.abbayBlue else Color.Transparent)
            val fg by animateColorAsState(if (isSelected) tokens.onAbbayBlue else tokens.textSecondary)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(HaraRadius.sm))
                    .background(bg)
                    .clickable { onSelect(value) }
                    .padding(vertical = 10.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = fg,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun HaraFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = HaraTheme.tokens
    val bg by animateColorAsState(if (selected) tokens.abbayBlue else tokens.surfaceVariant)
    val fg by animateColorAsState(if (selected) tokens.onAbbayBlue else tokens.textSecondary)
    val border = if (selected) tokens.warmGold.copy(alpha = 0.7f) else tokens.border
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.pill))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(HaraRadius.pill))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun HaraStatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(HaraRadius.pill))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HaraEmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val tokens = HaraTheme.tokens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(HaraSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(tokens.lakeTanaContainer)
                .border(1.dp, tokens.lakeTana.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tokens.lakeTana,
                modifier = Modifier.size(30.dp)
            )
        }
        Spacer(Modifier.height(HaraSpacing.md))
        Text(
            text = title,
            color = tokens.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(HaraSpacing.xs))
        Text(
            text = subtitle,
            color = tokens.textMuted,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(HaraSpacing.lg))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.abbayBlue,
                    contentColor = tokens.onAbbayBlue
                ),
                shape = RoundedCornerShape(HaraRadius.md)
            ) {
                Text(text = actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
