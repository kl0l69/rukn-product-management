INSERT OR IGNORE INTO categories(name, description) VALUES
    ('إلكترونيات', 'الأجهزة والملحقات الإلكترونية'),
    ('قرطاسية', 'الأدوات المكتبية والمدرسية'),
    ('أثاث', 'الأثاث المكتبي والمنزلي');
INSERT OR IGNORE INTO products(name, sku, category_id, price, quantity, description, added_date)
SELECT 'لوحة مفاتيح لاسلكية', 'PMS-1001', id, 650, 14, 'لوحة مفاتيح للاستخدام المكتبي', date('now')
FROM categories WHERE name = 'إلكترونيات';
INSERT OR IGNORE INTO products(name, sku, category_id, price, quantity, description, added_date)
SELECT 'دفتر ملاحظات', 'PMS-2001', id, 45, 4, 'دفتر ملاحظات 100 ورقة', date('now')
FROM categories WHERE name = 'قرطاسية';
INSERT OR IGNORE INTO products(name, sku, category_id, price, quantity, description, added_date)
SELECT 'كرسي مكتب', 'PMS-3001', id, 2250, 7, 'كرسي مريح قابل للتعديل', date('now')
FROM categories WHERE name = 'أثاث';
