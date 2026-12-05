package uz.avtousta.go

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.ceil

/** Loyiha hujjatidagi (3-band) qiymatlar. */
const val SERVICE_FEE = 15_000          // haydovchidan servis yig'imi
const val COMMISSION = 0.10             // ustadan 10% komissiya
const val TOP_SUBSCRIPTION = 250_000    // "TOP usta" oylik obunasi
const val MY_ORDER_ID = 1043
const val TRACKING_MILLIS = 8_000L      // demo: 22 daqiqa ~ 8 soniya

val CARS = listOf(
    "Chevrolet Gentra (2022, Avtomat)",
    "Chevrolet Cobalt",
    "Kia K5",
    "Chevrolet Tracker",
    "Nexia 3",
    "BYD Chazor",
)

data class Tariff(val id: String, val name: String, val price: Int, val eta: Int)

data class Master(val name: String, val role: String, val verified: Boolean)

enum class OrderState { ON_WAY, WORKING, DONE }

data class Order(
    val id: Int,
    val client: String,
    val issue: String,
    val master: String,
    val state: OrderState,
    val etaLeft: Int,
    val price: Int,
    val fresh: Boolean = false,
) {
    val statusText: String
        get() = when (state) {
            OrderState.ON_WAY -> "Yo'lda ($etaLeft daq)"
            OrderState.WORKING -> "Bajarilmoqda"
            OrderState.DONE -> "Yakunlandi (QR)"
        }
}

data class Econ(
    val ad: Int = 2_520_000,
    val clients: Int = 90,
    val ordersPerYear: Int = 3,
    val avg: Int = 280_000,
    val subs: Int = 5,
    val investment: Int = 3_600_000,
) {
    val perOrder: Double get() = avg * COMMISSION + SERVICE_FEE
    val cac: Double get() = ad.toDouble() / clients
    val ltv: Double get() = perOrder * ordersPerYear
    val ratio: Double get() = ltv / cac
    val revenue: Double get() = clients * perOrder + subs * TOP_SUBSCRIPTION.toDouble()
    val roi: Double get() = (revenue - investment) / investment * 100
}

fun fmt(n: Number): String =
    String.format(Locale.US, "%,d", Math.round(n.toDouble())).replace(',', ' ')

fun pct(v: Double): String =
    (if (v >= 0) "+" else "") + String.format(Locale.US, "%.1f", v).replace('.', ',') + "%"

class AppViewModel : ViewModel() {

    // ---- Admin boshqaradigan umumiy ma'lumotlar ----
    val tariffs = mutableStateListOf(
        Tariff("acc", "Akkumulyator o'tirdi (prikurka)", 90_000, 22),
        Tariff("tire", "Shina teshildi / almashtirish", 110_000, 25),
        Tariff("diag", "Kompyuter diagnostikasi", 130_000, 28),
        Tariff("start", "Starter / generator tekshiruvi", 150_000, 30),
    )

    val masters = mutableStateListOf(
        Master("Olimjon Rahimov", "Avtoelektrik, 8 yil", true),
        Master("Rustam Karimov", "Diagnost, 5 yil", true),
        Master("Bekzod Tursunov", "Mobil shina ustasi", false),
        Master("Jamshid Toshev", "Shina montaj, 6 yil", true),
    )

    val orders = mutableStateListOf(
        Order(1042, "Sardor (Gentra)", "Akkumulyator", "Olimjon R.", OrderState.ON_WAY, 8, 90_000),
        Order(1041, "Madina (Tracker)", "Diagnostika", "Rustam K.", OrderState.WORKING, 0, 130_000),
        Order(1040, "Dilshod (Kia K5)", "Shina montaj", "Jamshid T.", OrderState.DONE, 0, 110_000),
    )

    // ---- Haydovchi (User) paneli holati ----
    var step by mutableIntStateOf(0)
        private set
    var phone by mutableStateOf("+998 90 123 45 67")
    var car by mutableStateOf(CARS.first())
    var issueId by mutableStateOf("acc")
    var payMethod by mutableStateOf("Click")
    var progress by mutableFloatStateOf(0f)
        private set
    var paid by mutableStateOf(false)
        private set
    var elapsedSec by mutableIntStateOf(0)
        private set

    // ---- Unit-ekonomika ----
    var econ by mutableStateOf(Econ())

    // ---- Xabar (Snackbar) ----
    var toast by mutableStateOf<String?>(null)

    private var clockJob: Job? = null
    private var trackJob: Job? = null
    private var startMillis = 0L

    fun currentTariff(): Tariff = tariffs.first { it.id == issueId }

    fun total(): Int = currentTariff().price + SERVICE_FEE

    /** Admin panel statistikasi: demo bazaviy qiymatlari + shu ilovada yaratilgan buyurtma. */
    val ordersToday: Int get() = 18 + orders.count { it.fresh }
    val revenueToday: Double
        get() = 774_000.0 + orders.filter { it.fresh }.sumOf { it.price * COMMISSION + SERVICE_FEE }

    fun onPrimary() {
        when (step) {
            0 -> {
                startMillis = System.currentTimeMillis()
                elapsedSec = 0
                step = 1
                startClock()
            }
            1 -> step = 2
            2 -> {
                step = 3
                startTracking()
            }
            3 -> {
                step = 4
                clockJob?.cancel()
            }
            4 -> if (!paid) pay() else reset()
        }
    }

    private fun startClock() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                delay(500)
                elapsedSec = ((System.currentTimeMillis() - startMillis) / 1000).toInt()
            }
        }
    }

    private fun startTracking() {
        val t = currentTariff()
        progress = 0f
        orders.removeAll { it.id == MY_ORDER_ID }
        orders.add(
            0,
            Order(
                id = MY_ORDER_ID,
                client = "Siz (demo)",
                issue = t.name.substringBefore(' '),
                master = "Olimjon R.",
                state = OrderState.ON_WAY,
                etaLeft = t.eta,
                price = t.price,
                fresh = true,
            ),
        )
        trackJob?.cancel()
        trackJob = viewModelScope.launch {
            val t0 = System.currentTimeMillis()
            while (progress < 1f) {
                delay(100)
                progress = ((System.currentTimeMillis() - t0) / TRACKING_MILLIS.toFloat()).coerceAtMost(1f)
                val p = progress
                updateMyOrder {
                    it.copy(
                        state = if (p >= 1f) OrderState.WORKING else OrderState.ON_WAY,
                        etaLeft = ceil(t.eta * (1 - p)).toInt(),
                    )
                }
            }
        }
    }

    private fun pay() {
        paid = true
        updateMyOrder { it.copy(state = OrderState.DONE, etaLeft = 0) }
        toast = "To'lov qabul qilindi. Kafolat cheki saqlandi."
    }

    fun reset() {
        clockJob?.cancel()
        trackJob?.cancel()
        orders.removeAll { it.id == MY_ORDER_ID }
        step = 0
        progress = 0f
        paid = false
        elapsedSec = 0
    }

    private fun updateMyOrder(f: (Order) -> Order) {
        val i = orders.indexOfFirst { it.id == MY_ORDER_ID }
        if (i >= 0) orders[i] = f(orders[i])
    }

    // ---- Admin amallari ----
    fun verifyMaster(index: Int) {
        masters[index] = masters[index].copy(verified = true)
        toast = "${masters[index].name} tasdiqlandi"
    }

    fun setTariffPrice(id: String, price: Int) {
        val i = tariffs.indexOfFirst { it.id == id }
        if (i >= 0) tariffs[i] = tariffs[i].copy(price = price)
    }
}
