# 3D Mechanical Keyboard — Android TV

[![Android CI](https://github.com/beghabokhosh/Key/actions/workflows/android-ci.yml/badge.svg)](https://github.com/beghabokhosh/Key/actions/workflows/android-ci.yml)

کیبورد مکانیکی سه‌بعدی برای **Android TV** — پورت دقیق وب‌اپ مرجع
(`3d-mechanical-keyboard-android-tv`) به **Kotlin خالص** با Viewهای سفارشی،
بدون هیچ وابستگی UI خارجی.

وب‌اپ مرجع به‌صورت آرشیو در `google_drive/` و استخراج‌شده در `extracted/`
نگه داشته شده و کپی مرجع برای پورت در `web/` است (`web/src/App.tsx`،
`web/src/layouts.ts`، `web/src/index.css`).

## امکانات

- **دکمهٔ ۳بعدی واقعی**: کلیدها با اسپرایت‌های وب (۹ نوع عمق/رنگ)،
  سایهٔ کاذب لایه‌ای، هالهٔ نوری، حلقهٔ فوکوس بنفش/فیروزه‌ای با پالس،
  LED وضعیت Shift، صدای کلیک مکانیکی با صدای وب (`click.mp3`)
- **ناوبری D-Pad تلویزیون**: حرکت فضایی با `Enter`، تکرار نگه‌داشتن
  کلید (۴۲۰→۷۰ میلی‌ثانیه)، بازگشت از ردیف اول به چیپ‌ها
- **۱۲ زبان** (چرخهٔ کلید `lang`): انگلیسی، فارسی، عربی، اردو، هندی،
  روسی، ترکی، آلمانی، فرانسوی، اسپانیایی، ایتالیایی، پرتغالی —
  با لایهٔ حروف + لایهٔ نماد مختص هر زبان
- **نوار جستجوی ۱۰-فوت** با متن دوزبانه (bidi اولین-قوی)، مکان‌نماچشمک‌زن،
  placeholder و toast محلی‌سازی‌شده
- **چیپ‌های سریع** مانند وب (جستجوهای پیشنهادی هر زبان)
- **سرویس IME واقعی** (`KeyTvImeService`) برای تایپ در هر اپ تلویزیون —
  در Settings → Languages & input → On-screen keyboard فعال می‌شود
- **صفحهٔ کامل با وضعیت لینک‌بک**: نوار وضعیت (ساعت، badge زبان، وای‌فای/بلوتوث)،
  تم تاریک، تماس‌گیرندهٔ لینک‌بک + launcher معمولی

## کلیدهای ریموت

| کلید | عمل |
|---|---|
| D-Pad | حرکت روی کیبورد/چیپ‌ها |
| Enter / OK | انتخاب کلید (نگه‌داشتن = تکرار) |
| Back | حذف آخرین حرف؛ اگر متن خالی بود، خروج |
| Tab | تغییر زبان |
| کیبورد فیزیکی | تایپ مستقیم (byCode + byChar، مثل وب) |

## ساخت

گردش کار CI روی GitHub Actions اجرا می‌شود
(`.github/workflows/android-ci.yml`):

```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

- JDK 17 + Gradle 8.9 + AGP 8.7.3 + Kotlin 2.0.21
- خروجی: `app/build/outputs/apk/debug/app-debug.apk`
- آرتیفکت APK در هر اجرای موفق CI آپلود می‌شود

## تست‌ها

`LayoutValidationTest` همان اعتبارسنجی وب را اجرا می‌کند:

- جمع عرض هر ردیفِ هر ۲۴ چیدمان باید با مرجع برابر باشد
  (۱۳٫۰ / ۱۴٫۰ / ۱۴٫۵u — بر اساس کامنت‌های `web/src/layouts.ts`)
- یکتایی id کلیدها، چیپ‌های تک‌کلمه‌ای، و رفتار ماشین حالت
  (Shift تک/قفل، چرخهٔ ۱۲ زبان، جستجو/پاک‌سازی)

## ساختار مخزن

```
app/src/main/java/com/beghabokhosh/keytv/
  layout/   KeySpec، چیدمان EN/FA وب + ۱۰ زبان جدید
  engine/   KeyboardEngine (ماشین حالت وب)، ClickSound
  ui/       KeyboardDeckView (رندر دکمه)، SearchBarView، TvKeyboardActivity
  ime/      KeyTvImeService (سرویس InputMethod)
web/        کپی مرجع وب‌اپ (Vite + React) برای تطبیق دقیق
```
