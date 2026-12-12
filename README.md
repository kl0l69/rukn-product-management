# نظام رُكن لإدارة المنتجات | Rukn Product Management

تطبيق مكتبي عربي لإدارة المنتجات والتصنيفات والمخزون محليًا. مبني بـ Java 17، JavaFX، وSQLite.

## لقطات من التطبيق

### تسجيل الدخول
![تسجيل الدخول](docs/screenshots/01-login.png)

### لوحة المعلومات
![لوحة المعلومات](docs/screenshots/02-dashboard.png)

### المنتجات
![المنتجات](docs/screenshots/03-products.png)

### التصنيفات
![التصنيفات](docs/screenshots/04-categories.png)

### الموردون
![الموردون](docs/screenshots/05-suppliers.png)

> قاعدة بيانات العرض لا تحتوي على موردين.

### التقارير
![التقارير](docs/screenshots/06-reports.png)

### عن المشروع
![عن المشروع](docs/screenshots/07-about.png)

> تتضمن صفحة «عن المشروع» أسماء أعضاء الفريق وأرقامهم الجامعية كما تظهر داخل التطبيق.

## البدء السريع

### تشغيل نسخة Windows الجاهزة
نزّل `Rukn-Product-Management-Windows.zip` من صفحة [الإصدارات](https://github.com/kl0l69/rukn-product-management/releases)، وفك الضغط ثم شغّل `run.bat`. النسخة تتضمن Java 17 runtime، فلا تحتاج تثبيت Java.

### البناء من المصدر
1. ثبّت JDK 17 أو أحدث وMaven 3.9 أو أحدث.
2. شغّل `build.bat` أو نفّذ `mvn clean package`.
3. شغّل `run.bat` أو `java -jar target\\ProductManagementSystem.jar`.

بيانات الدخول الأولية: `arsinek` / `arsinek123`. غيّر كلمة المرور قبل استخدام النظام فعليًا.

## الوظائف

- إدارة المنتجات والتصنيفات والموردين، مع البحث والتصفية والفرز.
- تتبع حركات المخزون والتنبيه عند انخفاض الكمية.
- لوحة معلومات بمؤشرات ومخططات، وتصدير CSV وPDF.
- واجهة عربية، وضع داكن، وقاعدة SQLite محلية تُنشأ تلقائيًا.

## التقنيات وهيكل الملفات

Java 17، JavaFX 17، Maven، SQLite JDBC، OpenPDF، Ikonli، JUnit 5.

- `src/main/java`: التطبيق، المتحكمات، الخدمات، DAO والنماذج.
- `src/main/resources`: FXML وCSS والخطوط وSQL.
- `src/test`: الاختبارات الآلية.
- `database`: مخطط SQL وبيانات نموذجية.
- `docs`: دليل المشروع والمخططات ولقطات الشاشة.

## الاختبارات والتشغيل الذي تم التحقق منه

`mvn clean test` نجح تحت Xvfb على Linux باستخدام Temurin JDK 21 وMaven 3.9.9: 7 اختبارات ناجحة. التطبيق فُتح على Linux والتُقطت الصور بدقة 1280×800. لم يتم تشغيل EXE على Windows.

## ملاحظة JavaFX

الـPOM يحدد classifier `win` لـJavaFX. عند البناء على Linux، Maven ينتهي باختيار JavaFX Linux عبر POM الاعتمادي، وقد تحققت من فتح التطبيق واختباراته هناك. أما بناء Windows فيختار حزم Windows native المناسبة، وحزمة الإصدار المرفقة بُنيت بهذه الحزم. يظل ضبط المنصة صراحةً عبر `javafx.platform` أو ملف Maven profile أوضح وأكثر قابلية للنقل من classifier ثابت.

---

Made by arsinek
