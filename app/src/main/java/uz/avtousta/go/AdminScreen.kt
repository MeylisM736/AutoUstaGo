package uz.avtousta.go

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AdminScreen(vm: AppViewModel) {
    val uriHandler = LocalUriHandler.current
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(C.Ink)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("ADMIN PANEL", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Dispetcher, verifikatsiya va analitika", color = Color(0xFFCBD5E1), fontSize = 12.sp)
        }
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 1-modul: analitik dashboard
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kpi("Bugungi buyurtmalar", "${vm.ordersToday} ta", "+24%", Modifier.weight(1f))
                Kpi("O'rtacha kelish", "21 daq", "Norma < 30 daq", Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Kpi("Platforma tushumi", "${fmt(vm.revenueToday)} so'm", "10% komissiya + 15 000 yig'im", Modifier.weight(1.4f))
                Kpi("Ochiq nizolar", "0 ta", "14 kunlik kafolat", Modifier.weight(1f))
            }

            // 4-modul: jonli buyurtmalar
            Panel {
                Text("Jonli buyurtmalar", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OrderHeader()
                HorizontalDivider(color = C.Line)
                vm.orders.forEach { o -> OrderRow(o) }
                Spacer(Modifier.height(10.dp))
                RouteMap(progress = 0.55f)
            }

            // 2-modul: ustalar verifikatsiyasi
            val pending = vm.masters.count { !it.verified }
            Panel {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ustalar verifikatsiyasi", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (pending > 0) Pill("$pending ta kutmoqda", C.AmberSoft, C.Amber)
                }
                Spacer(Modifier.height(6.dp))
                vm.masters.forEachIndexed { i, m ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(m.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(m.role, color = C.Muted, fontSize = 12.sp)
                        }
                        if (m.verified) {
                            Pill("Tasdiqlangan", C.GreenSoft, C.Green)
                        } else {
                            Button(
                                onClick = { vm.verifyMaster(i) },
                                colors = ButtonDefaults.buttonColors(containerColor = C.Green),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            ) { Text("Tasdiqlash", fontSize = 12.sp) }
                        }
                    }
                    HorizontalDivider(color = C.Line)
                }
                Text(
                    "Tekshiriladi: pasport, haydovchilik guvohnomasi, malaka sertifikati.",
                    color = C.Muted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            // 3-modul: tariflar konstruktori
            Panel {
                Text("Qat'iy tariflar", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                vm.tariffs.forEach { t ->
                    TariffRow(t) { price -> vm.setTariffPrice(t.id, price) }
                }
                Text(
                    "O'zgargan narx haydovchi ilovasida darhol ko'rinadi.",
                    color = C.Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Button(
                onClick = { uriHandler.openUri("https://t.me/AvtoUstaGo_bot") },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Telegram bot: @AvtoUstaGo_bot") }
        }
    }
}

@Composable
private fun OrderHeader() {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("ID", Modifier.width(48.dp), color = C.Muted, fontSize = 11.sp)
        Text("Mijoz / muammo", Modifier.weight(1f), color = C.Muted, fontSize = 11.sp)
        Text("Holat", Modifier.width(112.dp), color = C.Muted, fontSize = 11.sp)
    }
}

@Composable
private fun OrderRow(o: Order) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (o.fresh) C.BlueSoft else Color.Transparent)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("#${o.id}", Modifier.width(48.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Column(Modifier.weight(1f)) {
            Text(o.client, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("${o.issue} · ${o.master}", color = C.Muted, fontSize = 11.sp)
        }
        Column(Modifier.width(112.dp)) {
            when (o.state) {
                OrderState.ON_WAY -> Pill(o.statusText, C.GreenSoft, C.Green)
                OrderState.WORKING -> Pill(o.statusText, C.BlueSoft, C.Blue)
                OrderState.DONE -> Pill(o.statusText, C.Line, C.Muted)
            }
        }
    }
}

@Composable
private fun TariffRow(t: Tariff, onPrice: (Int) -> Unit) {
    var text by remember(t.id) { mutableStateOf(t.price.toString()) }
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(t.name, Modifier.weight(1f), fontSize = 13.sp)
        OutlinedTextField(
            value = text,
            onValueChange = { s ->
                val digits = s.filter { it.isDigit() }.take(7)
                text = digits
                val v = digits.toIntOrNull()
                if (v != null && v >= 10_000) onPrice(v)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = TextStyle(fontSize = 13.sp),
            modifier = Modifier.width(112.dp),
        )
        Text(" so'm", color = C.Muted, fontSize = 12.sp)
    }
}
