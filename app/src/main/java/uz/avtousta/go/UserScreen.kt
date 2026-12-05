package uz.avtousta.go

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val STEP_TITLES = listOf(
    "GPS manzilni tasdiqlash",
    "Avtomobil va muammoni tanlash",
    "Qat'iy narxni ko'rish",
    "Ustani kuzatish",
    "To'lov va QR-kafolat",
)

@Composable
fun UserScreen(vm: AppViewModel) {
    Column(Modifier.fillMaxSize()) {
        // Sarlavha
        Column(
            Modifier
                .fillMaxWidth()
                .background(C.Blue)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("USER PANEL (Haydovchi)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(
                "${vm.step + 1}/5 · ${STEP_TITLES[vm.step]}",
                color = Color(0xFFDBEAFE),
                fontSize = 12.sp,
            )
        }
        StepDots(vm.step)

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (vm.step) {
                0 -> StepLogin(vm)
                1 -> StepIssue(vm)
                2 -> StepPrice(vm)
                3 -> StepTracking(vm)
                else -> StepPayment(vm)
            }
        }

        // Pastki panel: taymer va asosiy tugma
        Surface(color = Color.White, shadowElevation = 8.dp) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    "Buyurtma vaqti: ${vm.elapsedSec} soniya  (maqsad: 60 soniya, 3 ta bosish)",
                    color = C.Muted,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.height(8.dp))
                val label = when (vm.step) {
                    0 -> "Manzilni tasdiqlash"
                    1 -> "Narxni ko'rish"
                    2 -> "Ustani chaqirish →"
                    3 -> "Ish yakunlandi → To'lov"
                    else -> if (vm.paid) "Qayta boshlash" else "To'lash va chek olish"
                }
                Button(
                    onClick = { vm.onPrimary() },
                    enabled = vm.step != 3 || vm.progress >= 1f,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = C.Green),
                ) {
                    Text(label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}

@Composable
private fun StepDots(step: Int) {
    Row(
        Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (i in 0 until 5) {
            Box(
                Modifier
                    .weight(1f)
                    .height(5.dp)
                    .background(if (i <= step) C.Blue else C.Line, RoundedCornerShape(50)),
            )
        }
    }
}

@Composable
private fun StepLogin(vm: AppViewModel) {
    SectionLabel("Kirish")
    OutlinedTextField(
        value = vm.phone,
        onValueChange = { vm.phone = it },
        label = { Text("Telefon raqami") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
    )
    Panel {
        Text("GPS manzil (avtomatik aniqlandi)", color = C.Muted, fontSize = 12.sp)
        Text("Toshkent, Yunusobod 4-kvartal", fontWeight = FontWeight.Bold)
    }
    RouteMap(progress = 0f)
    Text("SMS-kod demo rejimida talab qilinmaydi.", color = C.Muted, fontSize = 12.sp)
}

@Composable
private fun StepIssue(vm: AppViewModel) {
    SectionLabel("Avtomobil")
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { open = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text(vm.car, Modifier.weight(1f), color = C.Ink)
            Text("▾", color = C.Muted)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            CARS.forEach { c ->
                DropdownMenuItem(
                    text = { Text(c) },
                    onClick = {
                        vm.car = c
                        open = false
                    },
                )
            }
        }
    }
    SectionLabel("Nosozlik turini tanlang")
    vm.tariffs.forEach { t ->
        OptionRow(selected = vm.issueId == t.id, onClick = { vm.issueId = t.id }) {
            Text(t.name, Modifier.weight(1f), fontSize = 14.sp)
            Text("${fmt(t.price)} so'm", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun StepPrice(vm: AppViewModel) {
    val t = vm.currentTariff()
    SectionLabel("Qat'iy narx smetasi")
    Panel {
        PriceLine("Usta xizmati", fmt(t.price))
        PriceLine("Servis yig'imi", fmt(SERVICE_FEE))
        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = C.Line)
        Text("JAMI: ${fmt(vm.total())} so'm", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = C.Blue)
        Spacer(Modifier.height(4.dp))
        Text(
            "Kelish: ${t.eta} daq · Kafolat: 14 kun QR-chek",
            color = C.Green,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
    }
    Panel {
        Text("Muammo", color = C.Muted, fontSize = 12.sp)
        Text(t.name, fontWeight = FontWeight.Bold)
        Text(vm.car, color = C.Muted, fontSize = 13.sp)
    }
    Text(
        "Usta kelgach narx o'zgarmaydi. 5 km radiusdagi 3 ta tasdiqlangan usta topildi.",
        color = C.Muted,
        fontSize = 12.sp,
    )
}

@Composable
private fun PriceLine(name: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, color = C.Muted)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StepTracking(vm: AppViewModel) {
    val t = vm.currentTariff()
    val arrived = vm.progress >= 1f
    val left = kotlin.math.ceil(t.eta * (1 - vm.progress)).toInt()
    SectionLabel(if (arrived) "Usta yetib keldi" else "Usta yo'lda")
    RouteMap(progress = vm.progress)
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).background(C.Blue, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text("O", color = Color.White, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Olimjon Rahimov", fontWeight = FontWeight.Bold)
                Text("Avtoelektrik · ★ 4,9 · +998 90 555 12 34", color = C.Muted, fontSize = 12.sp)
            }
            if (arrived) Pill("Keldi", C.GreenSoft, C.Green) else Pill("$left daq", C.BlueSoft, C.Blue)
        }
    }
    Text("Demo: vaqt tezlashtirilgan (22 daqiqa ≈ 8 soniya).", color = C.Muted, fontSize = 12.sp)
}

@Composable
private fun StepPayment(vm: AppViewModel) {
    SectionLabel("To'lov")
    Panel {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Jami", color = C.Muted)
            Text("${fmt(vm.total())} so'm", fontWeight = FontWeight.ExtraBold)
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Click", "Payme", "Naqd").forEach { p ->
            OptionRow(
                selected = vm.payMethod == p,
                onClick = { if (!vm.paid) vm.payMethod = p },
                modifier = Modifier.weight(1f),
            ) {
                Text(p, Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            }
        }
    }
    val valid = remember {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 14) }
        SimpleDateFormat("dd.MM.yyyy", Locale.US).format(cal.time)
    }
    val year = remember { Calendar.getInstance().get(Calendar.YEAR) }
    Panel {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            SectionLabel("14 kunlik QR-kafolat cheki")
            Spacer(Modifier.height(8.dp))
            QrCode()
            Spacer(Modifier.height(8.dp))
            Text("Chek №AU-$MY_ORDER_ID-$year · amal qiladi: $valid", color = C.Muted, fontSize = 12.sp)
            if (vm.paid) {
                Spacer(Modifier.height(8.dp))
                Pill("To'landi · ${vm.payMethod}", C.GreenSoft, C.Green)
            }
        }
    }
}
