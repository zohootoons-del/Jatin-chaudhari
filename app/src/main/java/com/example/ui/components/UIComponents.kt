package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.FileItem
import com.example.viewmodel.FileType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PremiumGradientBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    // Elegant floating animation for ambient background glow spheres
    val infiniteTransition = rememberInfiniteTransition(label = "BackgroundGlow")
    
    val pulseAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse1"
    )

    val pulseAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse2"
    )

    val orbitalOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Orbital"
    )

    val baseBg = if (isDark) PremiumDarkBackground else PremiumLightBackground
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBg)
            .drawBehind {
                // Background radial glow spots to simulate premium lighting
                val width = size.width
                val height = size.height

                if (isDark) {
                    // Spot 1: Neon Cyan Top-Right Glow
                    val x1 = width * 0.75f + (cos(orbitalOffset) * 120.dp.toPx())
                    val y1 = height * 0.2f + (sin(orbitalOffset) * 120.dp.toPx())
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PremiumDarkPrimary.copy(alpha = 0.22f * pulseAlpha1),
                                Color.Transparent
                            ),
                            center = Offset(x1, y1),
                            radius = width * 0.65f
                        )
                    )

                    // Spot 2: Electric Violet Bottom-Left Glow
                    val x2 = width * 0.25f + (sin(orbitalOffset) * 100.dp.toPx())
                    val y2 = height * 0.8f + (cos(orbitalOffset) * 100.dp.toPx())
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PremiumDarkSecondary.copy(alpha = 0.18f * pulseAlpha2),
                                Color.Transparent
                            ),
                            center = Offset(x2, y2),
                            radius = width * 0.75f
                        )
                    )

                    // Spot 3: Neon Pink Center Left Glow
                    val x3 = width * 0.1f
                    val y3 = height * 0.45f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PremiumDarkTertiary.copy(alpha = 0.08f * pulseAlpha1),
                                Color.Transparent
                            ),
                            center = Offset(x3, y3),
                            radius = width * 0.45f
                        )
                    )
                } else {
                    // Light mode premium soft dynamic gradient
                    val x1 = width * 0.8f
                    val y1 = height * 0.15f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PremiumLightPrimary.copy(alpha = 0.15f * pulseAlpha1),
                                Color.Transparent
                            ),
                            center = Offset(x1, y1),
                            radius = width * 0.5f
                        )
                    )

                    val x2 = width * 0.2f
                    val y2 = height * 0.85f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PremiumLightSecondary.copy(alpha = 0.12f * pulseAlpha2),
                                Color.Transparent
                            ),
                            center = Offset(x2, y2),
                            radius = width * 0.6f
                        )
                    )
                }
            }
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(32.dp),
    borderWidth: Dp = 1.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (isDark) GlassBorderDark else GlassBorderLight

    Card(
        modifier = modifier
            .clip(shape)
            .border(width = borderWidth, color = borderColor, shape = shape),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = shape,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isDark) {
                        Brush.linearGradient(
                            colors = listOf(
                                PremiumDarkPrimary.copy(alpha = 0.2f),
                                PremiumDarkSecondary.copy(alpha = 0.1f)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                PremiumLightPrimary.copy(alpha = 0.1f),
                                PremiumLightSecondary.copy(alpha = 0.05f)
                            )
                        )
                    }
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun BentoLargeCategoryCard(
    isDark: Boolean,
    name: String,
    count: Int,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = if (isDark) PremiumDarkSurface else PremiumLightSurface
    val borderColor = if (isDark) GlassBorderDark else GlassBorderLight

    Card(
        modifier = modifier
            .testTag("category_card_${name.lowercase()}")
            .clip(RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(color.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$count items",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                )
            }
        }
    }
}

@Composable
fun BentoCategoryCard(
    isDark: Boolean,
    name: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = if (isDark) PremiumDarkSurface else PremiumLightSurface
    val borderColor = if (isDark) GlassBorderDark else GlassBorderLight

    Card(
        modifier = modifier
            .testTag("category_card_${name.lowercase()}")
            .clip(RoundedCornerShape(24.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = name,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FileItemRow(
    isDark: Boolean,
    file: FileItem,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val itemBg = if (isDark) Color.White.copy(alpha = 0.03f) else Color.Black.copy(alpha = 0.03f)
    val borderColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.05f)

    val iconInfo = getFileIconAndColor(file.type)

    Card(
        modifier = modifier
            .testTag("file_item_${file.id}")
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = itemBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Icon Indicator
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(iconInfo.second.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconInfo.first,
                    contentDescription = file.type.name,
                    tint = iconInfo.second,
                    modifier = Modifier.size(24.dp)
                )
            }

            // File Details
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = file.size,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                    )
                    Text(
                        text = file.dateModified,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Favorite Toggle
            IconButton(
                onClick = onFavoriteToggle,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (file.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (file.isFavorite) ColorFavorites else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ShimmerItem(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "Shimmer")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ShimmerAlpha"
    )

    val baseColor = if (isDark) PremiumDarkSurfaceVariant else PremiumLightSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(baseColor.copy(alpha = alphaAnim), RoundedCornerShape(12.dp))
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(14.dp)
                    .background(baseColor.copy(alpha = alphaAnim), RoundedCornerShape(4.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.35f)
                    .height(10.dp)
                    .background(baseColor.copy(alpha = alphaAnim), RoundedCornerShape(4.dp))
            )
        }
    }
}

// Utility mapper function
fun getFileIconAndColor(type: FileType): Pair<ImageVector, Color> {
    return when (type) {
        FileType.IMAGE -> Icons.Default.Image to ColorImages
        FileType.VIDEO -> Icons.Default.Videocam to ColorVideos
        FileType.AUDIO -> Icons.Default.MusicNote to ColorMusic
        FileType.DOCUMENT -> Icons.Default.Description to ColorDocuments
        FileType.DOWNLOAD -> Icons.Default.FileDownload to ColorDownloads
        FileType.APK -> Icons.Default.Android to ColorApks
        FileType.ZIP -> Icons.Default.Archive to ColorZips
        FileType.OTHER -> Icons.Default.Folder to PremiumDarkPrimary
    }
}

// Clean dial for Cleaner screen
@Composable
fun AnimatedJunkDial(
    isDark: Boolean,
    junkSizeGb: Float,
    maxSizeGb: Float,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val displayedProgress = if (progress > 0f) progress else (junkSizeGb / maxSizeGb).coerceIn(0f, 1f)
    
    val pulseTransition = rememberInfiniteTransition(label = "DialPulse")
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "GlowPulse"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Outer pulsing ring
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ColorCleaner.copy(alpha = 0.08f * glowPulse),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
        )

        Canvas(
            modifier = Modifier.size(190.dp)
        ) {
            val sweepAngle = 270f
            val startAngle = 135f
            
            // Background arc
            drawArc(
                color = if (isDark) PremiumDarkSurfaceVariant else PremiumLightSurfaceVariant,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 14.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )

            // Value arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        ColorCleaner.copy(alpha = 0.4f),
                        ColorCleaner,
                        ColorCleaner.copy(alpha = 0.4f)
                    )
                ),
                startAngle = startAngle,
                sweepAngle = sweepAngle * displayedProgress,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 14.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }

        // Inside text values
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (junkSizeGb > 0f) {
                Text(
                    text = String.format("%.2f", junkSizeGb),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    color = ColorCleaner
                )
                Text(
                    text = "GB",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Junk Files Found",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Clean",
                    tint = ColorCleaner,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "System is Cleaned",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ColorCleaner
                )
                Text(
                    text = "Excellent condition",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}
