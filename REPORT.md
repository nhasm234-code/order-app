# REPORT — order-app

- **الرقم الجامعي:** 20231047
- **المستودع:** https://github.com/nhasm234-code/order-app
- **التقنيات:** Java 25، Spring Boot 3.5.0، JUnit 5 وMockito، Playwright، GitHub Actions

## 1. نظرة عامة

يحتوي المشروع على خدمة طلبات (`OrderService`) تتحقق من الكمية، وتطبّق خصمًا، وتستدعي بوابة دفع (`gateway.charge`). كتبتُ 10 اختبارات وحدة بـ Mockito تعزل البوابة، واختبارين للواجهة بـ Playwright، وضبطتُ GitHub Actions لتشغيلها عند كل push.

## 2. الخطأ الأول: قبول الكمية صفر

- **الموضع:** `OrderService.java`، شرط التحقق من الكمية.
- **الكود الخاطئ:** `if (quantity < 0) {`
- **الكود الصحيح:** `if (quantity <= 0) {`
- **الأثر:** كان الطلب بكمية 0 يُقبل مع أنه يجب رفضه بـ `IllegalArgumentException`.
- **الاختبار الذي كشفه:** `zeroQuantityIsRejected` عند السطر 61.
- **رسالة الفشل:** `Expected IllegalArgumentException to be thrown, but nothing was thrown.`
- **نتيجة التشغيل:** `Tests run: 10, Failures: 1`
- **الإصلاح:** إعادة الشرط إلى `quantity <= 0`، فعادت النتيجة إلى `Tests run: 10, Failures: 0` و`BUILD SUCCESS`.

## 3. الخطأ الثاني: الخصم عند المبلغ 100 بالضبط

- **الموضع:** `OrderService.java`، الدالة `applyDiscount`.
- **الكود الخاطئ:** `if (subtotal >= 100) {`
- **الكود الصحيح:** `if (subtotal > 100) {`
- **الأثر:** المبلغ 100 بالضبط كان يُخصم عليه 10%، فيُحاسَب العميل بـ 90 بدل 100.
- **الاختبار الذي كشفه:** `subtotalOfExactlyOneHundredGetsNoDiscount` عند السطر 87.
- **رسالة الفشل:** `PotentialStubbingProblem`، إذ استدعى الكود `gateway.charge("...", 90.0)` بينما توقّع الاختبار `gateway.charge("...", 100.0)`.
- **نتيجة التشغيل:** `Tests run: 10, Failures: 0, Errors: 1` ثم `BUILD FAILURE`.
- **الإصلاح:** إعادة الشرط إلى `subtotal > 100`، فعادت النتيجة إلى `Tests run: 10, Failures: 0, Errors: 0` و`BUILD SUCCESS`.

## 4. اختبارات الوحدة (Mockito)

عدد الاختبارات 10، وهي تغطي: نجاح الدفع، وفشل الدفع، ورفض الكمية الصفرية والسالبة، ورفض السعر الصفري والسالب، وعدم الخصم عند 100، وتطبيق الخصم عند 100.01، وإنشاء الطلب. تُستبدل بوابة الدفع بـ mock، فلا يعتمد الاختبار على خدمة خارجية.

**النتيجة النهائية:** `Tests run: 10, Failures: 0, Errors: 0` و`BUILD SUCCESS`.

## 5. اختبارات الواجهة (Playwright)

اختباران يعملان على Chromium، ويحمل اسم كل منهما الرقم الجامعي:

1. `20231047 places a valid order and sees PAID`
2. `20231047 enters an invalid quantity and sees the error`

**النتيجة:** `2 passed`.

## 6. التكامل المستمر (GitHub Actions)

الملف `.github/workflows/ci.yml` فيه job للوحدة (`unit-tests`) ثم job للواجهة (`ui-tests`).

| التشغيل | الـ commit | النتيجة |
|---|---|---|
| CI #1 | `c2085fe` | فشل |
| CI #2 | `d36392f` | نجح |
| CI #3 | `ac5e5d4` | نجح |

**سبب فشل CI #1:** خطوة تشغيل الباك-إند كانت تنتظر دقيقتين فقط، وكان `mvn spring-boot:run` لا يزال يُنزّل مكوّنات من Maven Central حين انتهت المهلة، فانتهت الخطوة بـ `exit code 1` ولم تبدأ اختبارات الواجهة.

**الإصلاح:** أضفتُ خطوة `Build backend jar` (`mvn -B -DskipTests package`) قبل التشغيل، وصارت الخطوة تشغّل الملف مباشرة بـ `java -jar`، فيبدأ التطبيق خلال ثوانٍ. نجح التشغيلان التاليان.

**لقطة الدليل:** `ci-success.png`

## 7. سجل الـ commits

| الـ commit | الرسالة |
|---|---|
| `5e8ba7b` | Add order-app backend and project setup |
| `68aa000` | Add Mockito unit tests for OrderService |
| `c2085fe` | Add Playwright UI tests and GitHub Actions workflow |
| `d36392f` | Fix CI: build jar before starting backend |
| `ac5e5d4` | Use correct student ID in unit tests |

## 8. ملاحظة

واجهتُ أثناء العمل أخطاء اتصال متقطعة في Windows (`Cannot assign requested address`) أثّرت على Maven وGit، وحللتها بإعادة المحاولة وتشغيل Maven بالخيار `-Djava.net.preferIPv4Stack=true`. وهي مشكلة في بيئة الجهاز ولا علاقة لها بكود المشروع.
