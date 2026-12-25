# Study Tracker

اپلیکیشن اندرویدی سبک و کاملاً آفلاین برای پیگیری مطالعه روزانه سه درس دانشگاهی:

- ترمودینامیک ۱
- موازنه مواد و انرژی
- شیمی تجزیه

## ویژگی‌های اصلی

- **ویجت واقعی صفحه اصلی** با چک‌باکس تعاملی (Glance)
- ذخیره دائمی پیشرفت هر روز با Room
- تاریخچه و مشاهده روزهای گذشته
- تم روشن/تاریک (Material You)
- کاملاً آفلاین، بدون اینترنت و حساب کاربری

## ساختار مراحل

| درس | مراحل |
|-----|--------|
| ترمودینامیک ۱ | Trailer → Main Line → Recap |
| موازنه مواد و انرژی | Trailer → Main Line → Recap → Short Story |
| شیمی تجزیه | Trailer → Main Line → Recap |

## ساخت APK

### روش ۱: با Android Studio
1. پروژه را در Android Studio باز کنید.
2. Gradle Sync را اجرا کنید.
3. Build > Build Bundle(s) / APK(s) > Build APK(s)

### روش ۲: با GitHub Actions
1. این مخزن را روی GitHub آپلود کنید.
2. به تب Actions بروید و workflow را اجرا کنید.
3. فایل APK را از Artifacts دانلود کنید.

### روش ۳: خط فرمان
```bash
./gradlew assembleDebug
```
فایل در مسیر زیر ساخته می‌شود:
`app/build/outputs/apk/debug/app-debug.apk`

## افزودن ویجت

1. روی صفحه اصلی گوشی فشار طولانی دهید.
2. Widgets را انتخاب کنید.
3. Study Tracker را پیدا کرده و اضافه کنید.
4. اندازه را تنظیم کنید.
5. با لمس چک‌باکس‌ها، مراحل را ثبت کنید (بدون باز کردن اپ).

## تکنولوژی‌ها

- Kotlin
- Jetpack Compose
- Glance App Widget
- Room Database
- Material 3

## حداقل نسخه اندروید

Android 10 (API 29)
