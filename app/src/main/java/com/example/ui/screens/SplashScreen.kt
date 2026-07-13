package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PremiumDarkBackground
import com.example.ui.theme.PremiumDarkPrimary
import com.example.ui.theme.PremiumDarkSecondary
import com.example.ui.theme.PremiumDarkTertiary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onSplashComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animation states
    var startAnim by remember { mutableStateOf(false) }
    
    val scale = animateFloatAsState(
        targetValue = if (startAnim) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LogoScale"
    )

    val alpha = animateFloatAsState(
        targetValue = if (startAnim) 1.0f else 0.0f,
        animationSpec = tween(1200, easing = EaseInOutQuad),
        label = "TextAlpha"
    )

    val rotateValue = animateFloatAsState(
        targetValue = if (startAnim) 360f else 0f,
        animationSpec = tween(1600, easing = EaseOutCubic),
        label = "LogoRotate"
    )

    LaunchedEffect(key1 = true) {
        startAnim = true
        // Stay for 2.5 seconds then proceed
        delay(2600)
        onSplashComplete()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PremiumDarkBackground,
                        Color(0xFF030508)
                    )
                )
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Premium Floating App Logo
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scale.value)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PremiumDarkPrimary.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Outer specular border ring
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .border(
                            width = 2.dp,
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    PremiumDarkPrimary,
                                    PremiumDarkSecondary,
                                    PremiumDarkTertiary,
                                    PremiumDarkPrimary
                                )
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .background(Color(0xFF10131F), RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Shield + Folder visual icon
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.FolderCopy,
                            contentDescription = "App Logo Folder",
                            tint = PremiumDarkPrimary,
                            modifier = Modifier.size(44.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Security Shield",
                            tint = PremiumDarkTertiary.copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(20.dp)
                                .offset(x = 10.dp, y = 10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Name
            Text(
                text = "JATIN FILE MANAGER",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp,
                    fontFamily = FontFamily.SansSerif
                ),
                color = Color.White,
                modifier = Modifier
                    .alpha(alpha.value)
                    .testTag("splash_title")
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Pro Tag
            Box(
                modifier = Modifier
                    .alpha(alpha.value)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(PremiumDarkPrimary, PremiumDarkSecondary)
                        ),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "PRO EDITION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(180.dp))
        }

        // Developer Credit at the bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .alpha(alpha.value),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "DEVELOPER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 3.sp,
                    color = Color.White.copy(alpha = 0.4f)
                )
            )
            
            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "JATIN",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = PremiumDarkPrimary
                ),
                modifier = Modifier.testTag("developer_credit")
            )
        }
    }
}
