# أوامر إعادة تشغيل التطبيق (Restart)

## 1. إيقاف التطبيق ثم تشغيله:
```powershell
adb shell am force-stop com.example.herway3
adb shell am start -n com.example.herway3/.SplashActivity
```

## 2. إعادة بناء وتثبيت التطبيق (Full Restart):
```powershell
.\gradlew.bat clean assembleDebug
.\gradlew.bat installDebug
adb shell am start -n com.example.herway3/.SplashActivity
```

## 3. إعادة تشغيل سريع (بدون rebuild):
```powershell
.\gradlew.bat installDebug
adb shell am start -n com.example.herway3/.SplashActivity
```

## 4. إيقاف التطبيق فقط:
```powershell
adb shell am force-stop com.example.herway3
```

## 5. تشغيل التطبيق فقط:
```powershell
adb shell am start -n com.example.herway3/.SplashActivity
```

## 6. إعادة تشغيل مع مسح البيانات (Clear Data):
```powershell
adb shell pm clear com.example.herway3
adb shell am start -n com.example.herway3/.SplashActivity
```

---

## ملاحظات:
- `force-stop` = إيقاف قسري للتطبيق
- `am start` = تشغيل Activity معينة
- `pm clear` = مسح جميع بيانات التطبيق (يحتاج إعادة تثبيت)

