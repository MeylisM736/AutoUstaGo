# AvtoUsta Go — Android ilova (MVP prototip)

TATU, Tadbirkorlik fani, 2-amaliy loyiha. Kotlin + Jetpack Compose (Material 3).

## Ochish va ishga tushirish
1. Android Studio (Ladybug 2024.2 yoki yangiroq) → **Open** → `AvtoUstaGo` papkasi.
2. Gradle sync tugashini kuting (internet kerak, birinchi marta bir necha daqiqa).
3. Emulyator yoki telefon (Android 8.0+, API 26) tanlab **Run ▶** bosing.
4. APK kerak bo'lsa: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

## Ekranlar (hisobotning 4-bandiga mos)
| Tab | Mazmuni |
|---|---|
| Haydovchi | 5 bosqichli buyurtma: GPS → avto + muammo → qat'iy narx → usta kuzatuvi → to'lov + QR-kafolat. 60 soniyalik taymer |
| Admin | Dashboard (buyurtma, tushum), jonli buyurtmalar, ustalar verifikatsiyasi, tariflar konstruktori |
| Ekonomika | CAC, LTV, LTV/CAC, 1-oy tushum, ROI kalkulyatori (slayderlar) |
| Video | Promo-video (`res/raw/promo.mp4`) |

Admin panelda tarifni o'zgartirsangiz, Haydovchi ekranidagi narx darhol yangilanadi.
Haydovchi buyurtma bersa, u Admin panelda "Jonli buyurtmalar"da paydo bo'ladi.

## Demo cheklovlari
GPS, SMS-kod, Click/Payme va ustalar bazasi simulyatsiya qilingan (backend yo'q).
