# 06 — دليل التثبيت والبناء

## تشغيل من المصدر
1. ثبّت JDK 17+ وMaven 3.9+ على Windows x64.
2. افتح المجلد `ProductManagementSystem` في IntelliJ IDEA كـ Maven project وانتظر تنزيل الاعتماديات.
3. اضبط Project SDK وLanguage level على 17.
4. شغل `com.pms.Launcher`، أو شغّل مهمة Maven `clean package`.
5. الناتج الشامل: `target\ProductManagementSystem.jar`. شغّله بـ `java -jar target\ProductManagementSystem.jar` أو شغّل `run.bat`. يفضّل `run.bat` الـJAR عند توفر Java، ويستخدم EXE المرفق كخيار احتياطي.

## من موجه الأوامر
```bat
cd /d "C:\path\to\ProductManagementSystem"
mvn clean test
mvn clean package
java -jar target\ProductManagementSystem.jar
```

ملف `build.bat` يشغّل `mvn clean package`. هذا JAR شامل للمكتبات، لكن يتطلب Java 17 عند تشغيله. التطبيق مخصص حاليًا لـ Windows x64 لأن Maven يسحب ملفات JavaFX native الخاصة بـ Windows.

تُحمّل الواجهة الخطين `Cairo-Regular.ttf` و`Cairo-Bold.ttf` من `src\main\resources\fonts\` قبل إنشاء أي Scene. اشتُقا من ملف Cairo المتغير المرفق، وتوجد رخصة الخط في `src\main\resources\fonts\OFL.txt`. رابط المصدر: [Google Fonts — Cairo](https://fonts.google.com/specimen/Cairo). أيقونات Font Awesome 5 تُحمّل من اعتماد Ikonli عند البناء.

## app-image بملف EXE دون JDK للمستخدم
بعد البناء على Windows، يتوفر `jpackage` ضمن JDK. يتضمن `package.bat` هذه الخطوات: تجهيز مجلد يحوي الـJAR فقط، ثم تشغيل:

```bat
jpackage --type app-image --input "dist\input" --dest "dist\app-image" --name ProductManagementSystem --app-version 1.0.0 --vendor "Borg El Arab Technological University" --main-jar ProductManagementSystem.jar --main-class com.pms.Launcher --icon "assets\pms.ico"
```

الملف الناتج: `dist\app-image\ProductManagementSystem\ProductManagementSystem.exe`. يضم app-image بيئة Java Runtime مناسبة، ولذلك لا يحتاج المستخدم إلى JDK. يلزم وجود `assets\pms.ico` الذي يرفق مع المشروع.

## إنشاء مُثبّت EXE
يتطلب بناء Windows installer تثبيت WiX Toolset 3.x المتوافق مع JDK 17 وإتاحة أدوات WiX في PATH. بعد توفر app-image، شغّل:

```bat
jpackage --type exe --input "dist\input" --dest "dist\installer" --name ProductManagementSystem --app-version 1.0.0 --vendor "Borg El Arab Technological University" --main-jar ProductManagementSystem.jar --main-class com.pms.Launcher --icon "assets\pms.ico" --win-menu --win-shortcut --win-dir-chooser --win-per-user-install
```

إذا ظهر خطأ عدم العثور على WiX، فنسخة app-image تظل قابلة للتشغيل؛ ثبّت WiX ثم أعد أمر installer. ينبغي بناء كل نوع حزمة على نظامه المستهدف. لا تنقل EXE من Windows لتشغيله على أنظمة أخرى.

## بيانات قاعدة البيانات
لا يحتاج التشغيل إلى اتصال إنترنت بعد البناء ولا إلى إعداد قاعدة بيانات. الملف ينشأ لكل مستخدم في `%USERPROFILE%\.product-management-system\products.db`. استخدم نسخة احتياطية قبل تحديث التطبيق أو نقل الجهاز.
