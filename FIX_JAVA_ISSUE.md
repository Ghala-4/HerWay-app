# حل مشكلة Java 25 مع Gradle

## المشكلة:
المشروع لا يعمل لأن Gradle/Kotlin لا يدعم Java 25 بعد.

## الحلول الموصى بها:

### الحل 1: استخدام Android Studio (الأسهل) ✅
Android Studio يأتي مع JDK مدمج (عادة Java 17):
1. افتح المشروع في **Android Studio**
2. Android Studio سيستخدم JDK المدمج تلقائياً
3. اضغط **Run** ▶️

### الحل 2: تثبيت Java 17
1. حمّل Java 17 من: https://adoptium.net/temurin/releases/?version=17
2. ثبت Java 17 في: `C:\Program Files\Java\jdk-17`
3. في `gradle.properties`، أزل السطر:
   ```
   org.gradle.java.home=
   ```
4. أضف بدلاً منه:
   ```
   org.gradle.java.home=C:\\Program Files\\Java\\jdk-17
   ```

### الحل 3: تحديث Gradle (تم التحديث)
تم تحديث Gradle إلى 8.11 الذي يدعم Java 25 بشكل أفضل.

---

## ملاحظة:
إذا استمرت المشكلة، استخدم **Android Studio** لأنه الأسهل والأكثر موثوقية.

