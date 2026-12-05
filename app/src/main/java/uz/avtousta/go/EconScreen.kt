package uz.avtousta.go

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun EconScreen(vm: AppViewModel) {
    val e = vm.econ
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Unit-ekonomika kalkulyatori", fontWeight = FontWeight.Bold, fontSize = 18.sp)

        // Natijalar
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Kpi("CAC", "${fmt(e.cac)} so'm", "1 mijoz narxi", Modifier.weight(1f))
            Kpi("LTV", "${fmt(e.ltv)} so'm", "${fmt(e.perOrder)} × ${e.ordersPerYear}", Modifier.weight(1f))
        }
        val healthy = e.ratio >= 3
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Kpi(
                "LTV / CAC",
                String.format(Locale.US, "%.1f", e.ratio).replace('.', ',') + "x",
                if (healthy) "Sog'lom (≥3x)" else "3x dan past",
                Modifier.weight(1f),
                if (healthy) C.Green else C.Red,
            )
            Kpi("1-oy tushum", "${fmt(e.revenue)} so'm", "buyurtma + obuna", Modifier.weight(1f))
        }
        Kpi(
            "ROI (1-oy)",
            pct(e.roi),
            if (e.roi >= 0) "Qoplanadi" else "Zarar",
            Modifier.fillMaxWidth(),
            if (e.roi >= 0) C.Green else C.Red,
        )

        // Taxminlar
        Panel {
            Text("Taxminlarni o'zgartiring", fontWeight = FontWeight.Bold)
            EconSlider("Reklama byudjeti (so'm)", e.ad, 500_000, 6_000_000, 100_000) { vm.econ = e.copy(ad = it) }
            EconSlider("Jalb qilingan haydovchilar", e.clients, 20, 300, 5) { vm.econ = e.copy(clients = it) }
            EconSlider("Yiliga murojaatlar", e.ordersPerYear, 1, 8, 1) { vm.econ = e.copy(ordersPerYear = it) }
            EconSlider("O'rtacha chek (so'm)", e.avg, 100_000, 500_000, 10_000) { vm.econ = e.copy(avg = it) }
            EconSlider("TOP ustalar soni", e.subs, 0, 20, 1) { vm.econ = e.copy(subs = it) }
            EconSlider("Dastlabki investitsiya (so'm)", e.investment, 1_000_000, 8_000_000, 100_000) {
                vm.econ = e.copy(investment = it)
            }
            OutlinedButton(onClick = { vm.econ = Econ() }, modifier = Modifier.padding(top = 8.dp)) {
                Text("Hujjat qiymatlariga qaytarish")
            }
        }

        Panel {
            Text("Formulalar", fontWeight = FontWeight.Bold)
            Text(
                "CAC = reklama / mijozlar\n" +
                    "Buyurtmadan daromad = chek × 10% + 15 000\n" +
                    "LTV = buyurtmadan daromad × yiliga murojaatlar\n" +
                    "1-oy tushum = mijozlar × buyurtmadan daromad + ustalar × 250 000\n" +
                    "ROI = (tushum − investitsiya) / investitsiya",
                color = C.Muted,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

@Composable
private fun EconSlider(label: String, value: Int, min: Int, max: Int, step: Int, onChange: (Int) -> Unit) {
    Column(Modifier.padding(top = 8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 13.sp, color = C.Muted)
            Text(fmt(value), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange((Math.round(it / step) * step).coerceIn(min, max)) },
            valueRange = min.toFloat()..max.toFloat(),
            steps = ((max - min) / step - 1).coerceAtLeast(0),
        )
    }
}
