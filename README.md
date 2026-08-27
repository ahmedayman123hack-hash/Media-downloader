# MediaGrab

أداة أندرويد (Kotlin + Jetpack Compose) لتحميل فيديو/صوت/صور من رابط، باستخدام
[youtubedl-android](https://github.com/yausername/youtubedl-android) (نسخة
مبنية من yt-dlp لأندرويد، تدعم أكثر من 1000 موقع: يوتيوب، تيك توك، انستغرام،
تويتر/X، ساوند كلاود، روابط مباشرة، إلخ).

## المزايا
- إدخال أي رابط والتحميل مباشرة (`bestvideo+bestaudio/best`).
- كل ملف يُحفظ باسم عشوائي من 5 أحرف بدل اسم الفيديو الطويل.
- دعم "Share" من تطبيقات أخرى مباشرة إلى الأداة.
- بناء تلقائي عبر GitHub Actions — أي push على `main` ينتج APK جاهز
  (Artifacts → `MediaGrab-debug`).

## البناء عبر GitHub Actions
1. ارفع هذا المجلد كـ repo جديد على GitHub.
2. أي push على فرع `main` يشغّل `.github/workflows/build.yml` تلقائيًا.
3. بعد انتهاء الـ workflow، حمّل الـ APK من تبويب **Actions → (آخر تشغيل) → Artifacts**.
4. أو شغّله يدويًا من تبويب **Actions → Build APK → Run workflow**.

## ملاحظة مهمة
بعض المنصات (تيك توك، انستغرام، يوتيوب...) عندها شروط استخدام تمنع تحميل
المحتوى مباشرة، وإزالة العلامة المائية أحيانًا تُعتبر مخالفة لحقوق الناشر.
استخدم الأداة لمحتوى تملكه أو مسموح لك بتحميله فقط.

## هيكل المشروع
```
media-downloader/
├── .github/workflows/build.yml   # CI: يبني APK ويرفعه كـ artifact
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/ahmed/mediadownloader/
│           ├── GrabApp.kt            # تهيئة yt-dlp/ffmpeg عند الإقلاع
│           ├── Downloader.kt         # منطق التحميل (استعلام + تنفيذ)
│           ├── DownloadViewModel.kt  # حالة الواجهة
│           ├── RandomName.kt         # مولّد الاسم العشوائي (5 أحرف)
│           └── MainActivity.kt       # واجهة Compose
├── build.gradle.kts
└── settings.gradle.kts
```

## تشغيل محلي (اختياري)
إذا حبيت تبني محليًا بدل GitHub Actions، افتح المشروع في Android Studio
مباشرة (فيه Gradle wrapper properties جاهزة) وشغّل `assembleDebug`.
