# حل مشكلة Java 25 مع Gradle

## المشكلة:
```
java.lang.IllegalArgumentException: 25
```

هذا يعني أن Gradle/Kotlin لا يدعم Java 25 بشكل كامل.

## الحل المطبق:
تم إضافة إعدادات JVM في `gradle.properties` لتجاوز المشكلة.

## الحلول البديلة:

### الحل 1: استخدام Android Studio (الأسهل) ✅
Android Studio يأتي مع JDK مدمج (Java 17):
1. افتح المشروع في **Android Studio**
2. Android Studio سيستخدم JDK المدمج تلقائياً
3. اضغط **Run** ▶️

### الحل 2: تثبيت Java 17
1. حمّل Java 17 من: https://adoptium.net/temurin/releases/?version=17
2. ثبت Java 17 في: `C:\Program Files\Java\jdk-17`
3. في `gradle.properties`، أضف:
   ```
   org.gradle.java.home=C:\\Program Files\\Java\\jdk-17
   ```

### الحل 3: استخدام الإعدادات المضافة
تم إضافة إعدادات JVM في `gradle.properties` - جرب البناء مرة أخرى:
```powershell
.\gradlew.bat clean build
```

---

## ملاحظة:
إذا استمرت المشكلة، استخدم **Android Studio** لأنه الأسهل والأكثر موثوقية.

