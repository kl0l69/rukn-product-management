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

## معمارية النظام وتدفق العمل

![معمارية النظام وتدفق العمل](docs/diagrams/architecture-and-flow.png)

يوضح المخطط بناء النظام في ثلاث طبقات مترابطة، ويعرض مسار العملية الواحدة من واجهة المستخدم إلى قاعدة البيانات ثم عودتها إلى الواجهة. النمط المتبع هو MVC مع فصل طبقة الوصول إلى البيانات (DAO)، وقاعدة بيانات محلية لا تحتاج خادمًا.

### طبقة العرض: JavaFX 17
واجهة المستخدم مبنية بـJavaFX، وتتكون من تسعة ملفات FXML في `src/main/resources/fxml`: تسجيل الدخول، والتسجيل، والنافذة الرئيسية التي تحتضن بقية الشاشات، ولوحة المعلومات، والمنتجات، والتصنيفات، والموردون، والتقارير، وعن المشروع. وتجمعها جميعًا ورقة تنسيق واحدة هي `css/style.css`، وتظهر كلها بخط Cairo العربي المحمّل من موارد التطبيق، وتُعرض باتجاه من اليمين إلى اليسار.

- `Main`: نقطة البداية، يحمّل خطي Cairo، ثم يهيّئ قاعدة البيانات، ثم يفتح شاشة تسجيل الدخول.
- `SceneManager`: يحمّل ملف FXML، ويضيف ورقة التنسيق، ويضبط اتجاه الواجهة، ويطبّق الوضع الحالي فاتحًا كان أو داكنًا.
- `MainWindowController`: النافذة الرئيسية وقائمتها الجانبية، ويبدّل بين الشاشات بتحميل ملف FXML داخل نفس النافذة.

### طبقة المنطق: Controllers وServices
تستقبل المتحكمات أحداث الواجهة، وتتحقق من المدخلات، ثم تنادي DAO أو خدمة. وتجمع الخدمات الخطوات التي تحتاج أكثر من استعلام أو تحتاج تحققًا قبل الحفظ.

- المتحكمات: `LoginController`، `RegisterController`، `MainWindowController`، `DashboardController`، `ProductController`، `CategoryController`، `SupplierController`، `ReportController`، `AboutController`.
- الخدمات: `AuthService` لتسجيل الدخول والتسجيل، و`ReportService` لتصدير التقارير، و`InvoiceService` لإنشاء الفواتير وتصديرها، و`SettingsService` لقراءة إعدادات النظام وحفظها.
- النماذج: `Product` و`Category` و`Supplier` و`User`.

### طبقة البيانات: DAO وSQLite
كل وصول إلى قاعدة البيانات يمر عبر فئات DAO، ولا يُكتب SQL داخل المتحكمات. والاستعلامات تُنفّذ بـ`PreparedStatement` عبر JDBC، وملف قاعدة البيانات `products.db` يُنشأ تلقائيًا في مجلد المستخدم `~/.product-management-system/` عند أول تشغيل، ثم يُنفَّذ فيه مخطط `schema.sql` ويُزرع فيه `sample-data.sql`، ويُضاف حساب المدير إن لم يكن موجودًا.

الجداول التسعة: `users` و`categories` و`products` و`suppliers` و`stock_movements` و`invoices` و`invoice_items` و`activity_logs` و`app_settings`، وتربط بينها مفاتيح أجنبية، منها ربط `products.category_id` و`products.supplier_id` بجدولي التصنيفات والموردين مع `ON DELETE SET NULL`، وربط بنود الفاتورة بالفاتورة وبالمنتج.

فئات DAO: `ProductDAO` و`CategoryDAO` و`SupplierDAO` و`UserDAO` و`StockMovementDAO` و`ActivityLogDAO` و`DashboardDAO`.

### أدوات مشتركة
- `DBConnection`: يفتح الاتصال بقاعدة البيانات، ويشغّل `PRAGMA foreign_keys = ON` في كل اتصال، وينشئ الملف والجداول والبيانات الأولية.
- `Validator`: التحقق من صيغة البريد الإلكتروني ومن قيم السعر والكمية.
- `PasswordUtil`: تجزئة كلمة المرور بـSHA-256 مع ملح عشوائي، والتحقق منها عند الدخول.
- `AlertUtil`: رسائل المعلومات والخطأ والتنبيه وطلب التأكيد.
- `ThemeManager`: تبديل الوضع الداكن وتطبيقه على الشاشة.

### تدفق عملية واحدة داخل النظام
مسار إضافة منتج مثالًا، وهو المسار المرسوم أسفل المخطط:

1. المستخدم: يفتح شاشة المنتجات من القائمة الجانبية، فيطلب `MainWindowController` ملف `products.fxml` ويحمّله داخل النافذة الرئيسية.
2. واجهة FXML: تعرض الجدول وأدوات البحث والتصفية، ويستدعي زر الإضافة الدالة `ProductController.addProduct`.
3. المتحكم: يفتح نافذة الإدخال، ويتحقق من الاسم والسعر والكمية، ثم ينادي `ProductDAO.create`.
4. الخدمة أو DAO: ينفّذ `ProductDAO` العملية داخل معاملة واحدة، وهي الإدراج في جدول `products`، ثم قراءة المعرّف الجديد، ثم تسجيل حركة في `stock_movements` إذا تغيّر الرصيد، ثم سطر في `activity_logs` باسم المستخدم ونوع العملية، وينهي المعاملة بالحفظ أو بالتراجع عند حدوث خطأ.
5. SQLite: تُنفَّذ الاستعلامات على `products.db` عبر `DBConnection.getConnection` و`PreparedStatement`.
6. تحديث الواجهة: تعيد `ProductController.refresh` قراءة البيانات بـ`ProductDAO.findAll`، وهو استعلام يجمع المنتجات مع أسماء التصنيفات والموردين، ثم يعرض الناتج في الجدول فتظهر الإضافة للمستخدم.

والمسار نفسه يتكرر في بقية الوظائف: الدخول يمر من `LoginController` إلى `AuthService` ثم `UserDAO` و`PasswordUtil`، والتقارير تمر من `ReportController` إلى `ReportService` ثم `ProductDAO` قبل تصديرها ملف CSV أو PDF، وإدارة التصنيفات والموردين تمر عبر `CategoryDAO` و`SupplierDAO`، ولوحة المعلومات تقرأ مؤشراتها عبر `DashboardDAO`.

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
