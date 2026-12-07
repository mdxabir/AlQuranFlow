package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranNumberFormatter
import com.example.data.content.SurahEntity
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.NotoSerifBengaliFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MushafPageFrame(
    showFrame: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalMushafColors.current
    Box(modifier = modifier) {
        if (showFrame) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val outerInset = 4.dp.toPx()
                val innerInset = 9.dp.toPx()
                val cornerRadius = 6.dp.toPx()

                drawRoundRect(
                    color = colors.emeraldAccent.copy(alpha = 0.55f),
                    topLeft = Offset(outerInset, outerInset),
                    size = Size(size.width - outerInset * 2, size.height - outerInset * 2),
                    cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawRoundRect(
                    color = colors.goldAccent.copy(alpha = 0.72f),
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(size.width - innerInset * 2, size.height - innerInset * 2),
                    cornerRadius = CornerRadius(cornerRadius * 0.6f, cornerRadius * 0.6f),
                    style = Stroke(width = 0.9.dp.toPx())
                )
                val corners = listOf(
                    Offset(innerInset + 3.dp.toPx(), innerInset + 3.dp.toPx()),
                    Offset(size.width - innerInset - 3.dp.toPx(), innerInset + 3.dp.toPx()),
                    Offset(innerInset + 3.dp.toPx(), size.height - innerInset - 3.dp.toPx()),
                    Offset(size.width - innerInset - 3.dp.toPx(), size.height - innerInset - 3.dp.toPx())
                )
                corners.forEach { center ->
                    drawCornerRosette(center, 4.5.dp.toPx(), colors.goldAccent.copy(alpha = 0.85f), colors.emeraldAccent.copy(alpha = 0.16f))
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (showFrame) 15.dp else 6.dp)
        ) {
            content()
        }
    }
}

private fun DrawScope.drawCornerRosette(center: Offset, radius: Float, strokeColor: Color, fillColor: Color) {
    val path = Path()
    for (i in 0 until 16) {
        val r = if (i % 2 == 0) radius else radius * 0.52f
        val angle = (i * PI / 8.0).toFloat()
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = fillColor)
    drawPath(path = path, color = strokeColor, style = Stroke(width = 0.8.dp.toPx()))
}

@Composable
fun TraditionalSurahHeaderBanner(surah: SurahEntity, modifier: Modifier = Modifier) {
    val colors = LocalMushafColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padY = 4.dp.toPx()
            val padX = 2.dp.toPx()

            drawRoundRect(
                color = colors.emeraldAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                topLeft = Offset(padX, padY),
                size = Size(w - padX * 2, h - padY * 2),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
            )
            drawRoundRect(
                color = colors.emeraldAccent.copy(alpha = 0.65f),
                topLeft = Offset(padX, padY),
                size = Size(w - padX * 2, h - padY * 2),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(width = 1.3.dp.toPx())
            )
            val inset = 4.dp.toPx()
            drawRoundRect(
                color = colors.goldAccent.copy(alpha = 0.85f),
                topLeft = Offset(padX + inset, padY + inset),
                size = Size(w - (padX + inset) * 2, h - (padY + inset) * 2),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                style = Stroke(width = 0.9.dp.toPx())
            )
            val midY = h / 2f
            listOf(w * 0.23f, w * 0.77f).forEach { dx ->
                drawLine(
                    color = colors.goldAccent.copy(alpha = 0.6f),
                    start = Offset(dx, padY + inset + 3.dp.toPx()),
                    end = Offset(dx, h - padY - inset - 3.dp.toPx()),
                    strokeWidth = 0.9.dp.toPx()
                )
                drawCornerRosette(Offset(dx, midY), 5.5.dp.toPx(), colors.goldAccent, colors.paperBackground)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(0.22f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (surah.isMakki) "مكية" else "مدنية", fontFamily = AmiriFontFamily, fontSize = 13.sp, color = colors.emeraldAccent, textAlign = TextAlign.Center)
                Text(surah.revelationLabelBengali, fontFamily = NotoSerifBengaliFontFamily, fontSize = 9.5.sp, color = colors.mutedInk, textAlign = TextAlign.Center)
            }
            Column(modifier = Modifier.weight(0.56f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(surah.nameArabic, fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 26.sp, color = colors.emeraldAccent, textAlign = TextAlign.Center, maxLines = 1)
                Text("${surah.nameBengali} · ${surah.nameEnglish}", fontFamily = NotoSerifBengaliFontFamily, fontSize = 10.5.sp, color = colors.mutedInk, textAlign = TextAlign.Center, maxLines = 1)
            }
            Column(modifier = Modifier.weight(0.22f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("آياتها ${QuranNumberFormatter.toArabicIndic(surah.ayahCount)}", fontFamily = AmiriFontFamily, fontSize = 12.5.sp, color = colors.emeraldAccent, textAlign = TextAlign.Center)
                Text("${QuranNumberFormatter.toBengaliDigits(surah.ayahCount)} আয়াত", fontFamily = NotoSerifBengaliFontFamily, fontSize = 9.5.sp, color = colors.mutedInk, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun TraditionalBismillahBanner(modifier: Modifier = Modifier) {
    val colors = LocalMushafColors.current
    Text(
        text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
        fontFamily = AmiriQuranFontFamily,
        fontSize = 24.sp,
        lineHeight = 40.sp,
        color = colors.arabicInk,
        textAlign = TextAlign.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 8.dp)
    )
}

@Composable
fun IslamicStarBadge(label: String, modifier: Modifier = Modifier, accentColor: Color = LocalMushafColors.current.emeraldAccent) {
    val colors = LocalMushafColors.current
    Box(modifier = modifier.size(40.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.45f
            val path = Path()
            for (i in 0 until 16) {
                val rad = if (i % 2 == 0) r else r * 0.74f
                val angle = (i * PI / 8.0).toFloat()
                val x = c.x + rad * cos(angle)
                val y = c.y + rad * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = accentColor.copy(alpha = 0.12f))
            drawPath(path = path, color = colors.goldAccent.copy(alpha = 0.85f), style = Stroke(width = 1.2.dp.toPx()))
        }
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = accentColor, textAlign = TextAlign.Center)
    }
}

@Composable
fun MushafGoldDivider(modifier: Modifier = Modifier) {
    val colors = LocalMushafColors.current
    Canvas(modifier = modifier.fillMaxWidth().height(10.dp)) {
        val midY = size.height / 2f
        val midX = size.width / 2f
        val gap = 10.dp.toPx()
        drawLine(colors.goldAccent.copy(alpha = 0.45f), Offset(0f, midY), Offset((midX - gap).coerceAtLeast(0f), midY), 0.8.dp.toPx())
        drawLine(colors.goldAccent.copy(alpha = 0.45f), Offset((midX + gap).coerceAtMost(size.width), midY), Offset(size.width, midY), 0.8.dp.toPx())
        val d = 3.5.dp.toPx()
        val diamond = Path().apply {
            moveTo(midX, midY - d); lineTo(midX + d, midY); lineTo(midX, midY + d); lineTo(midX - d, midY); close()
        }
        drawPath(diamond, color = colors.goldAccent.copy(alpha = 0.75f))
    }
}
