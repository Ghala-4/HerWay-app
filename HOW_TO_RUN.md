# كيفية تشغيل مشروع HerWay3

## المتطلبات الأساسية:
1. **Android Studio** (Hedgehog أو أحدث)
2. **JDK 17** (موجود في Android Studio)
3. **Android SDK** (يتم تثبيته تلقائياً مع Android Studio)
4. **جهاز Android أو Emulator**

---

## خطوات التشغيل:

### 1. فتح المشروع في Android Studio:
   - افتح Android Studio
   - اختر **File → Open**
   - اذهب إلى مجلد المشروع: `HerWay ghala1-1`
   - اضغط **OK**

### 2. انتظار Gradle Sync:
   - Android Studio سيقوم تلقائياً بتحميل المكتبات المطلوبة
   - انتظر حتى ينتهي **Gradle Sync** (في الأسفل)

### 3. إعداد Emulator (إذا لم يكن لديك جهاز):
   - **Tools → Device Manager**
   - اضغط **Create Device**
   - اختر أي جهاز (مثلاً Pixel 5)
   - اختر **API 34** (Android 14) أو أي إصدار ≥ 24
   - اضغط **Finish**

### 4. تشغيل التطبيق:
   - اضغط على زر **Run** (▶️) في الأعلى
   - أو اضغط **Shift + F10**
   - اختر الجهاز/Emulator
   - التطبيق سيتم بناؤه وتشغيله تلقائياً

---

## الطريقة 2: من Terminal/Command Line:

### على Windows (PowerShell):
```powershell
# الانتقال لمجلد المشروع
cd "E:\Flutter Works(freelancer)\Haga Flutter Works\New Java Project + Database\HerWay ghala1-1"

# بناء التطبيق
.\gradlew.bat assembleDebug

# تثبيت التطبيق على جهاز متصل
.\gradlew.bat installDebug

# أو تشغيل مباشرة
.\gradlew.bat installDebug && adb shell am start -n com.example.herway3/.SplashActivity
```

---

## ملاحظات مهمة:

### ✅ Firebase جاهز:
- ملف `google-services.json` موجود ومضبوط
- Firebase Authentication و Database جاهزين

### ⚠️ إذا واجهت مشاكل:

1. **Gradle Sync Failed:**
   - **File → Invalidate Caches → Invalidate and Restart**

2. **SDK Not Found:**
   - تأكد من وجود Android SDK في المسار:
     `C:\Users\galaa\AppData\Local\Android\Sdk`

3. **Build Failed:**
   - تأكد من اتصال الإنترنت (لتحميل المكتبات)
   - **Build → Clean Project**
   - ثم **Build → Rebuild Project**

4. **Firebase Error:**
   - تأكد من أن `google-services.json` موجود في `app/`
   - تأكد من اتصال الإنترنت

---

## معلومات المشروع:
- **Package Name:** `com.example.herway3`
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Language:** Java
- **Build Tool:** Gradle (Kotlin DSL)

---

## أول شاشة ستظهر:
- **SplashActivity** (شاشة البداية)
- ثم يمكنك اختيار تسجيل الدخول أو إنشاء حساب

---

## للاختبار:
1. أنشئ حساب مستخدم جديد
2. أو سجل دخول كسائق
3. أو سجل دخول كأدمن

**ملاحظة:** تأكد من أن Firebase Database قيد التشغيل في Firebase Console!

