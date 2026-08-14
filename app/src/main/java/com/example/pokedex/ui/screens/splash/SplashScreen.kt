package com.example.pokedex.ui.screens.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate as rotateCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Comic-style splash/welcome screen. Uses a StarburstBackground drawn
 * with Canvas to ensure stability and high performance on all devices.
 */
@Composable
fun SplashScreen(
    featuredArtworkUrl: String,
    onTap: () -> Unit,
) {
    LaunchedEffect(Unit) {
        delay(2000) // Auto-advance after 2 seconds
        onTap()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onTap)
    ) {
        // Starburst background - programmatic and crash-free
        StarburstBackground(modifier = Modifier.fillMaxSize())

        // Featured silhouette silhouette
        AsyncImage(
            model = featuredArtworkUrl,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(Color.Black),
            modifier = Modifier
                .align(Alignment.Center)
                .size(220.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .rotate(-4f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ComicText("Tap to find")
            ComicText("your pokémon")
        }
    }
}

@Composable
private fun ComicText(text: String) {
    val outlineOffsets = listOf(
        -2 to -2, 2 to -2, -2 to 2, 2 to 2,
        0 to -3, 0 to 3, -3 to 0, 3 to 0
    )
    Box(contentAlignment = Alignment.Center) {
        outlineOffsets.forEach { (dx, dy) ->
            Text(
                text = text,
                color = Color.Black,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(x = dx.dp, y = dy.dp)
            )
        }
        Text(
            text = text,
            color = Color(0xFFFFEB3B),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 30.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StarburstBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.width.coerceAtLeast(size.height) * 1.2f

        // Base red radial fill
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF6659), Color(0xFFD32F2F), Color(0xFFB71C1C)),
                center = center,
                radius = maxRadius
            )
        )

        // Red/orange sunburst triangles
        val spikeCount = 24
        for (i in 0 until spikeCount) {
            val angle = (360f / spikeCount) * i
            rotateCanvas(angle, pivot = center) {
                val spikeColor = if (i % 2 == 0) Color(0xFFFF8A65) else Color(0xFFE64A19)
                val tipX = center.x
                val tipY = center.y - maxRadius
                val baseSpread = maxRadius * 0.12f
                val path = Path().apply {
                    moveTo(center.x - baseSpread, center.y - maxRadius * 0.15f)
                    lineTo(tipX, tipY)
                    lineTo(center.x + baseSpread, center.y - maxRadius * 0.15f)
                    close()
                }
                drawPath(path, color = spikeColor)
            }
        }

        // Blue lightning-style radiating lines
        val lineCount = 16
        for (i in 0 until lineCount) {
            val angleRad = Math.toRadians((360.0 / lineCount) * i)
            val innerRadius = maxRadius * 0.18f
            val outerRadius = maxRadius * 0.55f
            val start = Offset(
                center.x + (innerRadius * cos(angleRad)).toFloat(),
                center.y + (innerRadius * sin(angleRad)).toFloat()
            )
            val end = Offset(
                center.x + (outerRadius * cos(angleRad)).toFloat(),
                center.y + (outerRadius * sin(angleRad)).toFloat()
            )
            drawLine(
                color = Color(0xFF29B6F6),
                start = start,
                end = end,
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = start,
                end = end,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
        }
    }
}
