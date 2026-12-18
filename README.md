# 3D Mechanical Keyboard — Android (TV + Phone)

[![Android CI](https://github.com/beghabokhosh/Key/actions/workflows/android-ci.yml/badge.svg)](https://github.com/beghabokhosh/Key/actions/workflows/android-ci.yml)

دو اپ جداگانه در یک مخزن:

1. **`:app` — تلویزیون** (`com.beghabokhosh.keytv`): پورت دقیق وب‌اپ مرجع
   (`3d-mechanical-keyboard-android-tv`) به **Kotlin خالص** با Viewهای سفارشی،
   بدون هیچ وابستگی UI خارجی. دکمهٔ کیبورد داخل برنامه کوچک‌تر شده
   (`DECK_SCALE = 0.78`).
2. **`:phone` — موبایل** (`com.beghabokhosh.keyphone`): اپ جدا با launcher
   و applicationId خود، استایل دکمه‌ها از زیپ `3d-mechanical-keyboard-android.zip`
   (کلاهک‌های سه‌بعدی + بدنهٔ فلزی بیرون‌زده) و **کارکرد و امکانات از
   `Fonts-Type.apk` و `Hackers-Keyboard.apk`** (جزئیات در بخش موبایل).

وب‌اپ مرجع تی‌وی به‌صورت آرشیو در `google_drive/` و استخراج‌شده در `extracted/`
نگه داشته شده و کپی مرجع برای پورت در `web/` است (`web/src/App.tsx`،
`web/src/layouts.ts`، `web/src/index.css`). زیپ موبایل در `extracted_phone/`
و خودِ APKهای مرجع در `google_drive/` هستند.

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

## امکانات اپ موبایل (`:phone`)

- **استایل دکمه‌ها = زیپ مرجع**: کلاهک‌های اسپرایتی ۹ عرضی (۱ تا ۶٫۲۵u)،
  بدنهٔ CNC بیرون‌زده با پله‌های فلزی، سوکت‌های مشکی هر کلید، فشردن
  `۰٫۱۴۵em`، LED سفید/سبز Shift و Caps، گوی زبان SVG
- **کارکرد از `Hackers-Keyboard.apk`**: چیدمان کامل PC در حالت افقی
  (esc/tab/caps/ctrl/alt/fn/arrow/home/end/del)، مسیر فیزیکی/بلوتوث
  (`byPhysCode` + charOverride انگلیسی)، صفحه‌های زبان و تنظیمات
  (زبان ورودی، بازخورد صدا/لرزش، چیدمان)
- **کارکرد از `Fonts-Type.apk`**: ۱۲ فونت فانس یونیکدی (بولد، ایتالیک،
  مونواسپیس، دوخطی، دست‌نویس، فرکتور، تمام‌عرض، اسمال‌کپس، وارونه، دایره‌ای)،
  پس‌زمینه سفارشی کیبورد (انتخاب تصویر + کراپ مرکزی)، ویزارد راه‌اندازی
  سه‌مرحله‌ای (فعال‌سازی → انتخاب → شروع)
- **UI موبایل از زیپ**: صفحهٔ ترمینال سبز با مکان‌نماچشمک‌زن و placeholder
  دوزبانه، چیپ‌های زبان/چرخش/کپی/پاک‌کردن، چرخش عمودی/افقی، تکرار نگه‌داشتن
  کلید (۳۸۰→۶۸ میلی‌ثانیه)، صدای کلیک + لرزش (قابل تنظیم)،
  سقف ۵۰۰ کاراکتر در دمو
- **سرویس IME واقعی** (`PhoneImeService`) با زیرنوع‌های en/fa

## ساخت

گردش کار CI روی GitHub Actions اجرا می‌شود
(`.github/workflows/android-ci.yml`):

```bash
./gradlew :app:testDebugUnitTest :phone:testDebugUnitTest \
          :app:assembleDebug :phone:assembleDebug
```

- JDK 17 + Gradle 8.9 + AGP 8.7.3 + Kotlin 2.0.21
- خروجی: `app/build/outputs/apk/debug/app-debug.apk` و
  `phone/build/outputs/apk/debug/phone-debug.apk`
- هر دو آرتیفکت APK در هر اجرای موفق CI آپلود می‌شوند
  (`keytv-debug-apk` و `keyphone-debug-apk`)

## تست‌ها

`LayoutValidationTest` (تی‌وی) همان اعتبارسنجی وب را اجرا می‌کند:

- جمع عرض هر ردیفِ هر ۲۴ چیدمان باید با مرجع برابر باشد
  (۱۳٫۰ / ۱۴٫۰ / ۱۴٫۵u — بر اساس کامنت‌های `web/src/layouts.ts`)
- یکتایی id کلیدها، چیپ‌های تک‌کلمه‌ای، و رفتار ماشین حالت
  (Shift تک/قفل، چرخهٔ ۱۲ زبان، جستجو/پاک‌سازی)

`PhoneLayoutsTest` (موبایل):

- جمع عرض هر ردیفِ هر ۱۰ چیدمان = ستون‌ها (۱۰/۱۲/۱۶u)، پوشش اسپرایت
  برای هر عرض، یکتایی id، حروف کامل فارسی + ZWNJ
- رفتار engine: Shift تک/قفل (دو ضربه < 400ms)، XOR شیفت فیزیکی،
  چرخه زبان با ریست لایه، تکرار ۳۸۰→۶۸، چندلمسی، charOverride
  انگلیسی، Alt+Shift، سقف ۵۰۰ کاراکتر دمو، حرکت مکان‌ناوپا، فونت‌ها

## ساختار مخزن

```
app/src/main/java/com/beghabokhosh/keytv/
  layout/   KeySpec، چیدمان EN/FA وب + ۱۰ زبان جدید
  engine/   KeyboardEngine (ماشین حالت وب)، ClickSound
  ui/       KeyboardDeckView (رندر دکمه)، SearchBarView، TvKeyboardActivity
  ime/      KeyTvImeService (سرویس InputMethod)
phone/src/main/java/com/beghabokhosh/keyphone/
  layout/   PhoneLayouts (۱۰ چیدمان زیپ موبایل)، PhoneBoard (محاسبه جایگذاری)
  engine/   PhoneEngine (ماشین حالت زیپ)، DemoOutput، FontStyles، ClickSound
  ui/       PhoneBoardView (پلیت فلزی + کلاهک)، TerminalView،
            DemoActivity، SettingsActivity، WizardActivity
  ime/      PhoneImeService (سرویس InputMethod موبایل)
web/        کپی مرجع وب‌اپ تی‌وی (Vite + React) برای تطبیق دقیق
extracted_phone/  زیپ مرجع موبایل (App.tsx / layouts.ts / index.css)
```
