# BANDICAM for Android — نسخهٔ اندرویدی مشابه Bandicam

این پروژه یک اپلیکیشن بومی اندروید (Kotlin + Jetpack Compose) است که ظاهر، تم و
رنگ‌بندی آن **مستقیماً از فایل اسکین رسمی Bandicam** (`C:\Program Files\Bandicam\data\skin.dat`)
استخراج شده است تا عیناً شبیه نسخهٔ ویندوز باشد.

## چه چیزی از Bandicam برداشته شد

| مورد | مقدار دقیق |
|---|---|
| پس‌زمینهٔ پنجره | `#3E4C5F` |
| نوار وضعیت ضبط | `#262C34` |
| دکمه‌های حالت | `#5692EC` |
| قرمز ضبط | `#D93535` |
| قرمز لوگو | `#EF3A3A` |
| کرنومتر | `#74ACFF` (فونت مونو) |
| FPS | `#4CE04C` |

آیکن لوگوی BANDICAM هم از همان اسکین بیرون کشیده و در `res/drawable-nodpi/bandi_logo.png` گذاشته شده است.

## امکانات

- **ضبط ویدیو (Screen Recording Mode)**: MediaProjection + H.264/MP4، انتخاب کیفیت ۱۰۸۰p/۷۲۰p/۴۸۰p،
  نرخ فریم ۲۴/۳۰/۶۰، بی‌تریت ۲ تا ۴۰ مگابیت
- **ضبط صدا (Audio only mode)**: میکروفن و/یا صدای داخلی گوشی (اندروید ۱۰+)، خروجی M4A یا WAV،
  بلندی مستقل برای هر منبع
- **عکس صفحه (Image capture)**: PNG یا JPG
- **واترمارک BANDICAM + کرنومتر + شمارندهٔ FPS** روی ویدیو، دقیقاً مثل نسخهٔ رایانه
- سرویس پیش‌زمینه با نوتیفیکیشن و دکمهٔ توقف (ضبط با خاموش شدن صفحه هم ادامه می‌یابد)
- ذخیره در `Movies/Bandicam` و `Music/Bandicam` بدون نیاز به اجازهٔ حافظه (اندروید ۱۰+)
- پنج صفحهٔ تنظیمات به سبک Bandicam: Home / Video / Audio / Logo / General

## ساخت

```
./gradlew assembleDebug
```

خروجی: `app/build/outputs/apk/debug/app-debug.apk`

یا پروژه را در Android Studio باز کنید و Run بزنید. حداقل اندروید: ۷٫۰ (API 24)، هدف: ۱۵.
