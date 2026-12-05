package uz.avtousta.go

import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Loyiha ranglari (Figma maketidagi palitraga mos). */
object C {
    val Blue = Color(0xFF2563EB)
    val BlueDark = Color(0xFF1D4ED8)
    val BlueSoft = Color(0xFFEFF6FF)
    val Green = Color(0xFF16A34A)
    val GreenSoft = Color(0xFFDCFCE7)
    val Red = Color(0xFFDC2626)
    val Amber = Color(0xFFD97706)
    val AmberSoft = Color(0xFFFEF3C7)
    val Bg = Color(0xFFF4F6FA)
    val Line = Color(0xFFE2E8F0)
    val Ink = Color(0xFF0F172A)
    val Muted = Color(0xFF64748B)
}

@Composable
fun AvtoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = C.Blue,
            secondary = C.Green,
            background = C.Bg,
            surface = Color.White,
            onSurface = C.Ink,
        ),
        content = content,
    )
}

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(14.dp))
            .border(1.dp, C.Line, RoundedCornerShape(14.dp))
            .padding(14.dp),
        content = content,
    )
}

@Composable
fun SectionLabel(text: String) {
    Text(text.uppercase(), color = C.Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun Pill(text: String, bg: Color, fg: Color) {
    Text(
        text,
        color = fg,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(bg, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
fun OptionRow(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) C.BlueSoft else Color.White)
            .border(if (selected) 2.dp else 1.dp, if (selected) C.Blue else C.Line, shape)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        content = content,
    )
}

@Composable
fun Kpi(label: String, value: String, sub: String, modifier: Modifier = Modifier, valueColor: Color = C.Ink) {
    Column(
        modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, C.Line, RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        Text(label, color = C.Muted, fontSize = 11.sp)
        Text(value, color = valueColor, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(sub, color = C.Muted, fontSize = 11.sp)
    }
}

/** Xarita maketi: usta ("U") qizil nuqta (haydovchi) tomon harakatlanadi. */
@Composable
fun RouteMap(progress: Float, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(240f / 150f)
            .clip(RoundedCornerShape(12.dp))
            .background(C.Bg),
    ) {
        val s = size.width / 240f
        val pts = listOf(
            Offset(30f, 30f), Offset(30f, 100f), Offset(120f, 100f),
            Offset(120f, 60f), Offset(200f, 60f), Offset(200f, 125f),
        )
        val path = Path().apply {
            moveTo(pts[0].x * s, pts[0].y * s)
            for (i in 1 until pts.size) lineTo(pts[i].x * s, pts[i].y * s)
        }
        drawLine(C.Line, Offset(0f, 140f * s), Offset(size.width, 140f * s), strokeWidth = 10f * s, cap = StrokeCap.Round)
        drawLine(C.Line, Offset(160f * s, 0f), Offset(160f * s, size.height), strokeWidth = 10f * s, cap = StrokeCap.Round)
        drawPath(path, C.Line, style = Stroke(width = 10f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(
            path, C.Blue,
            style = Stroke(
                width = 3f * s,
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * s, 5f * s)),
            ),
        )

        // Manzil (qizil nuqta)
        val dest = pts.last()
        drawCircle(C.Red, 9f * s, Offset(dest.x * s, dest.y * s))
        drawCircle(Color.White, 3.5f * s, Offset(dest.x * s, dest.y * s))

        // Usta joylashuvi
        val seg = (1 until pts.size).map { (pts[it] - pts[it - 1]).getDistance() }
        val total = seg.sum()
        var d = progress.coerceIn(0f, 1f) * total
        var i = 0
        while (i < seg.size - 1 && d > seg[i]) {
            d -= seg[i]
            i++
        }
        val t = (d / seg[i]).coerceIn(0f, 1f)
        val pos = pts[i] + (pts[i + 1] - pts[i]) * t
        val px = pos.x * s
        val py = pos.y * s
        drawCircle(Color.White, 11f * s, Offset(px, py))
        drawCircle(C.Blue, 9f * s, Offset(px, py))
        val paint = AndroidPaint().apply {
            color = android.graphics.Color.WHITE
            textSize = 9f * s
            isFakeBoldText = true
            isAntiAlias = true
            textAlign = AndroidPaint.Align.CENTER
        }
        drawContext.canvas.nativeCanvas.drawText("U", px, py + 3.5f * s, paint)
    }
}

private fun qrCells(): BooleanArray {
    var s = 7L
    return BooleanArray(81) { i ->
        s = (s * 9301 + 49297) % 233280
        val r = i % 9
        val c = i / 9
        val finder = (r < 3 && c < 3) || (r > 5 && c < 3) || (r < 3 && c > 5)
        finder || s % 100 < 48
    }
}

/** 14 kunlik kafolat cheki uchun QR-uslubidagi belgi (demo). */
@Composable
fun QrCode(size: Dp = 108.dp) {
    val cells = remember { qrCells() }
    Canvas(Modifier.size(size).background(Color.White)) {
        val cs = this.size.width / 9f
        for (i in 0 until 81) {
            if (cells[i]) drawRect(C.Ink, Offset((i / 9) * cs, (i % 9) * cs), Size(cs, cs))
        }
    }
}
