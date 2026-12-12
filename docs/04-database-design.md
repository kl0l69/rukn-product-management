# 04 — تصميم قاعدة البيانات

## مكان التخزين
على Windows: `%USERPROFILE%\.product-management-system\products.db`. يُنشأ الملف والمجلد تلقائيًا. يمكن تغيير المسار وقت التشغيل بتمرير خاصية النظام `-Dpms.db.path=C:\path\products.db`.

## الجداول والعلاقات
| الجدول | الحقول الأساسية | ملاحظات |
|---|---|---|
| `users` | `id`, `full_name`, `username`, `email`, `password_hash`, `role`, `created_at` | username وemail فريدان دون حساسية حالة الأحرف. |
| `categories` | `id`, `name`, `description` | الاسم فريد. |
| `products` | `id`, `name`, `sku`, `category_id`, `supplier_id`, `price`, `quantity`, `description`, `added_date`, `barcode`, `image_path` | SKU فريد؛ التصنيف والمورد اختياريان. |
| `suppliers` | `id`, `name`, `contact_name`, `phone`, `email`, `address`, `notes` | بيانات الموردين؛ الاسم فريد. |
| `stock_movements` | `id`, `product_id`, `type`, `quantity`, `note`, `created_at`, `user_id` | سجل وارد/صادر؛ الكمية موجبة والنوع `IN` أو `OUT`. |
| `invoices` | `id`, `invoice_number`, `total`, `created_at`, `user_id` | جدول الفواتير؛ لا توجد شاشة لإنشاء الفواتير في الواجهة الحالية. |
| `invoice_items` | `id`, `invoice_id`, `product_id`, `product_name`, `quantity`, `unit_price` | تفاصيل الفواتير وعناصرها. |
| `activity_logs` | `id`, `user_id`, `username`, `action`, `details`, `created_at` | يسجل بعض عمليات الدخول والمنتجات والفواتير؛ لا توجد شاشة لعرض السجل. |
| `app_settings` | `setting_key`, `setting_value` | إعدادات الحد المنخفض والعملة واللغة؛ لا توجد شاشة إعدادات. |

العلاقات: التصنيف والمورد يرتبط كل منهما بعدة منتجات (1:N)، وعند حذفهما يصبح FK المقابل NULL. المنتج يرتبط بحركات مخزون وعناصر فواتير متعددة. المستخدم يرتبط بسجلات الحركة والفواتير والنشاط؛ حذف المستخدم يترك سجلاته مع `user_id` فارغًا.

## سلامة البيانات
تطبق SQLite قيود التفرد على اسم المستخدم والبريد وSKU والتصنيف، وقيودًا للسعر والكمية غير السالبة. الواجهة تشترط كمية موجبة، بينما يظل المخطط متسامحًا مع صفر لتسهيل تمثيل منتج نفد مخزونه مستقبلًا. المفتاح الأجنبي مفعّل لكل اتصال.

## تهيئة وبيانات أولية
ينفذ التطبيق `schema.sql` و`sample-data.sql` عند البدء. أوامر الإنشاء وINSERT التجريبية تستخدم `IF NOT EXISTS` و`INSERT OR IGNORE`، لذا إعادة التشغيل لا تكرر السجلات. يتم إدخال الحساب الافتراضي بمعاملة JDBC عادية بعد فحص وجوده.

## ERD
راجع [مخطط ERD](diagrams/erd.mmd).
