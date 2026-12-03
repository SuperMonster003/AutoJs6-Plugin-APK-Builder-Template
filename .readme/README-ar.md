<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-apk-builder-template-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>مكون القالب الذي تعتمد عليه ميزة "تغليف التطبيق" في AutoJs6</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=534BAE&label=License"/></a>
  </p>
</div>

******

### اللغات

******

يدعم README.md الحالي اللغات التالية:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ru.md)
- العربية [ar] # الحالية

******

### مقدمة

******

تحول ميزة "تغليف التطبيق" في AutoJs6 السكربت أو المشروع إلى APK مستقل. ولإبقاء التطبيق الرئيسي خفيفا, يوجد القالب الكبير وكل جوهر التغليف داخل هذا المكون.

ليس للمكون أيقونة أو واجهة. يكتشفه AutoJs6 ويتحقق منه, ويجهز طلبا محدودا ويعرض التقدم. يفك المكون قالبه الخاص, ويكتب المشروع والموارد, ويعدل Manifest/resources, ويختار ABI, ويدير مفاتيح التوقيع, ثم يعيد APK مرشحا. ويتحقق AutoJs6 من الناتج بشكل مستقل قبل نشره.

تجري العملية كلها على جهاز Android نفسه عبر Binder وواصفات الملفات. لا يرفع هذا البروتوكول مصدر المشروع إلى الشبكة أو خدمة بناء سحابية.

******

### كيف يعمل

******

تسير عملية التغليف كما يلي:

1. القبول: يتحقق AutoJs6 من التوقيع الرسمي, وحالة التفعيل, ونطاق المضيف, وABI, والقدرة الرسمية, والبروتوكول, ونمط التنفيذ على الجهاز
2. الإعداد: ينشئ مدخلات محدودة للمشروع/المكتبات/مخزن المفاتيح ويثبت هوية الحزمة والموقع المتوقعين
3. بناء المكون: يعيد فحص الطلب, ويفك قالب Runtime Kit, ويكتب المشروع, ويعدل Manifest/resources, ويقتطع ABI, ويوقع
4. النتيجة: يعيد APK المرشح عبر واصف للقراءة فقط وينظف مساحة العمل الخاصة
5. النشر: يعيد AutoJs6 التحقق من الحجم وSHA-256 والبنية والتوقيع والموقع والحزمة والإصدار, ثم يستبدل الهدف ذريًا فقط بعد نجاح الجميع

******

### الميزات

******

- يمتلك جوهر التغليف على الجهاز بالكامل: القالب, والمشروع/الموارد, وManifest وresources.arsc, وABI, ومخازن المفاتيح, والتوقيع.
- يبقي AutoJs6 خفيفا: يتولى المضيف الواجهة والثقة/التوافق والإعداد والإلغاء/التقدم والتحقق المستقل, لا بانيًا ثانيا.
- يعمل بالكامل على الجهاز نفسه عبر Binder/AIDL وParcelFileDescriptor; ولا يرسل المشروع إلى الإنترنت أو السحابة.
- يربط كل بنية للمكون بـ AutoJs6 Runtime Kit متحقق منه ويدعم نطاقات تصحيح مغلقة متحقق منها.
- يوفر universal وarm64-v8a وarmeabi-v7a وx86_64 وx86 مع اختيار ABI الدقيق والرجوع إلى universal.
- يتضمن مخزن مفاتيح افتراضيا وينشئ/يتحقق من BKS/JKS داخل المكون مع دعم المخازن المخصصة.
- تغطي البيانات والتعليمات وREADME وCHANGELOG عشر لغات.

******

### البدء السريع

******

- **كيف تثبته**: يفضل التثبيت من مركز مكونات AutoJs6: تقرأ بنى المضيف المدعومة مصفوفة التوافق وتختار تلقائيا إصدار المكون المقترن وملف ABI المطابق للجهاز, مع الرجوع إلى universal عند غيابه. للتثبيت اليدوي, نزل ملف APK من صفحة [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases) وحدد المضيف المقترن من وسم الإصدار الذي يحمل اسم AutoJs6 أو من اللاحقة autojs6- في إصدار المكون (مثلا: المكون v1.0.0+autojs6-6.8.0-alpha5 يقترن بـ AutoJs6 v6.8.0 Alpha5). إذا اختار مركز المكونات إصدارا أقل من المثبت, فاتبع إرشادات إلغاء التثبيت ثم إعادة التثبيت لأن Android لا يسمح بالكتابة فوق التطبيق بإصدار أقدم.
- **كيف تستخدمه**: لا خطوات إضافية. استخدم ميزة "تغليف التطبيق" في AutoJs6 كالمعتاد; وسيكتشف مسار التغليف المكون ويستخدم قالبه المدمج تلقائيا.
- **كيف تتأكد أنه يعمل**: بدون المكون (أو مع إصدار غير مطابق) يطلب منك مدخل التغليف في AutoJs6 تثبيته أو تفعيله; وبعد تثبيت الإصدار المطابق يختفي التنبيه, مما يعني أن المكون معروف. ليس للمكون أيقونة ولا واجهة, لذا فعدم ظهوره على الشاشة الرئيسية أمر طبيعي.
- **أين تنظر عند الفشل**: عند ظهور تحذير توافق, استخدم البنية التي اختارها مركز المكونات وفق مصفوفة التوافق أو تحقق من أن المضيف الحالي داخل النطاق الذي يعلنه المكون; وإذا أدى عدم التوافق إلى منع التغليف فثبت البنية المطابقة للمصفوفة; وعند خطأ في التحقق أو تلف القالب, أعد تثبيت المكون من مصدر رسمي; ولأي شيء آخر افتح [بلاغا](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues) مرفقا بسجلات AutoJs6 وخطوات إعادة الإنتاج.

******

### الحدود

******

تجنبا لسوء الفهم, تقع الأمور التالية صراحة خارج نطاق هذا المكون:

- لا يعمل المكون وحده: لا أيقونة ولا واجهة له, ويستدعيه AutoJs6 متوافق.
- البناء على الجهاز ليس بناء سحابيا: لا يرفع البروتوكول مصدر المشروع.
- لا يحتفظ AutoJs6 بجوهر تغليف ثان داخل عمليته. إذا غاب المكون أو عطل أو لم يكن موثوقا أو متوافقا أو فشل, يتوقف الطلب ويحفظ الناتج السابق.
- يظل مستودع AutoJs6 هو من يولد Runtime Kit; ويتحقق المكون منه ويغلفه ويوزعه ويستخدمه.
- تبقى قدرة "البناء عن بعد" القديمة معطلة للمضيفين القدامى. كان الاسم يعني عملية أخرى على الجهاز, لا خدمة إنترنت, وهي منفصلة عن القدرة الرسمية.

******

### الأسئلة الشائعة

******

**س: كيف يختار مركز المكونات بنية المكون؟**

ج: تستعلم إصدارات AutoJs6 المدعومة عن compat-matrix.json باستخدام versionCode الخاص بها, وتختار البنية ذات أعلى pluginVersionCode ضمن نطاق التوافق, ثم تفضل ABI المطابق للجهاز وترجع إلى universal عند غيابه. لا يمكن لإدخال المصفوفة تغطية نطاق تصحيحات تم التحقق منه إلا عند التصريح صراحة بـ allowPatchVersionMismatch=true: يحزم مضيف البناء المطابق من دون تحذير, ويعيد مضيف آخر داخل النطاق استخدام البنية نفسها مع تحذير, ولا يمكن لمضيف خارج النطاق استخدامها. إذا لم يوجد إدخال صالح في المصفوفة يبقى مسار Release/الوسم الحالي هو البديل. إذا كان إصدار المكون المقترن أقل من الإصدار المثبت, يطلب مركز المكونات إلغاء التثبيت أولا ثم تثبيت البنية المقترنة لأن Android لا يمكنه خفض الإصدار فوق التطبيق الحالي.

**س: لماذا يلزم إصدار مكون مطابق لـ AutoJs6؟**

ج: يجب أن يطابق runtime القالب واجهة المضيف. يختار مركز المكونات أعلى إصدار متوافق وأفضل ABI, ويمنع المضيف خارج النطاق.

**س: لا أرى المكون في المشغل. هل فشل التثبيت؟**

ج: لا. لا يملك أيقونة أو واجهة عمدا ويعمل فقط كخدمة لـ AutoJs6. تحقق منه في الإعدادات > التطبيقات.

**س: هل يرسل مشروعي إلى خادم بعيد؟**

ج: لا. تتواصل عمليتا التطبيق على جهاز Android نفسه. اسم "البناء عن بعد" التاريخي يعني أن Binder يعبر حد العملية; أما النمط الرسمي فهو `on-device-plugin`.

**س: ماذا يحدث إذا فشل المكون؟**

ج: يوقف AutoJs6 الطلب, ويعرض خطأ قابلا للإجراء, ويحفظ أي APK سابق; ولا ينتقل خفية إلى باني ثان داخل المضيف.

******

### مرجع تقني

******

الأقسام التالية موجهة لمطوري المكونات والمدمجين; ولا يحتاج إليها عادة من يستخدم المكون فقط.

#### Runtime Kit

يبنى Runtime Kit في مستودع AutoJs6 الرئيسي وهو مصدر الحقيقة الوحيد لقالب التطبيق المستقل. يتحقق هذا المكون من ذلك الأثر ويغلفه فقط; ولا ينشئ `template.apk`. يحتوي Runtime Kit الكامل عادة على هذه الملفات:

```text
template.apk
template.apk.sha256
default_key_store.bks
default_key_store.bks.sha256
runtime-kit.json
build-contract.json
public-api.txt
assets-manifest.json
native-libs.json
provenance.json
addons/dex-compiler/ (AutoJs6 6.8.1+)
```

#### معرفات الاكتشاف

يكتشف المضيف هذا المكون ويرتبط به عبر المعرفات التالية:

```text
Plugin ID:  autojs6-apk-builder-template
Engine:     apk-builder-template
Variant:    inrt-universal
Actions:    org.autojs.plugin.INFO / org.autojs.plugin.APK_BUILDER
Template:   org.autojs.autojs6.inrt
```

#### البناء المحلي

أنشئ Runtime Kit من مستودع AutoJs6 الرئيسي أولا:

```powershell
.\gradlew.bat --console=plain :app:generateRuntimeKit
```

ثم ابن هذا المستودع مع تحديد دليل Runtime Kit الناتج:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease `
  -Pautojs.apkBuilder.templatePlugin.runtimeKitDir=<runtime-kit-dir>
```

يمكنك أيضا تنزيل `autojs6-runtime-kit-*.zip` من [AutoJs6-Runtime-Kits Releases](https://github.com/SuperMonster003/AutoJs6-Runtime-Kits/releases) وفك ضغطه إلى `runtime-kit/` ثم البناء مباشرة:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease
```

#### مسار الإصدار

مسار إصدار الإنتاج المتوقع هو:

```text
AutoJs6 tag
-> main repository generates autojs6-runtime-kit-*.zip
-> main repository uploads the Runtime Kit to the same tag Release of SuperMonster003/AutoJs6-Runtime-Kits
-> main repository dispatches SuperMonster003/AutoJs6-Plugin-APK-Builder-Template
-> this repository downloads and verifies the Runtime Kit
-> this repository builds the plugin APK
-> this repository uploads the plugin APK to the same tag Release
-> this repository records the pairing into compat-matrix.json
-> AutoJs6 Plugin Center installs this plugin
```

#### التوقيع

يجب توقيع إصدارات الإنتاج للمكون بمفتاح توقيع مكونات AutoJs6 الموثوق. تتطلب إصدارات GitHub Actions أسرار المستودع التالية:

```text
SIGNING_KEY_BASE64
SIGNING_KEY_STORE_PASSWORD
SIGNING_KEY_ALIAS
SIGNING_KEY_PASSWORD
SIGNING_CERT_SHA256
```

ما زالت بنى الإصدار المحلية تدعم ملف الجذر المتجاهل `sign.properties`:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

******

### خارطة الطريق

******

يسجل ROADMAP.md البناء الرسمي المدار بالمكون, والمرشحين, والتوزيع حسب ABI, والتوافق, وأدلة الأمان, وضمان ما بعد GA في قائمة قابلة للتحقق. القدرات المنفذة هي ما ورد أعلاه والبنود المؤشرة في ROADMAP; أما البنود غير المؤشرة مثل ضمان ما بعد GA فلم تُنفذ.

- [عرض ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/ROADMAP.md)

******

### تاريخ الإصدارات

******

# v1.3.0

###### 2026/12/03

* `تلميح` Runtime Kit (AutoJs6 6.8.1 / 6642): لم تعد التطبيقات المحزمة بهذا الإصدار تتضمن الوظائف التي يستخدمها AutoJs6 وحده, وأصبحت الوحدات التي تتطلب إضافات مثل camera وgallery وterminal غير متاحة في التطبيقات المحزمة, وترمي استدعاءاتها الخطأ PACKAGED_APP_UNAVAILABLE
* `ميزة` يمكن للتطبيقات المحزمة الاحتفاظ ببعض اللغات فقط: يزيل خيار اللغات المحتفظ بها في صفحة البناء (الحقل locales في إعدادات المشروع) نصوص الواجهة وملفات اللغات الأخرى, ولا تعرض قائمة لغات التطبيق في النظام إلا اللغات المحتفظ بها ويصغر حجم APK; تبقى الموارد الافتراضية والإنجليزية دائما, وتبقى كل اللغات عند عدم التعيين
* `ميزة` يمكن للتطبيقات المحزمة عدم الإعلان عن خدمة إمكانية الوصول أو خدمة الاستماع إلى الإشعارات: تزيل الخيارات المقابلة في صفحة البناء (الحقلان accessibilityService / notificationListenerService في إعدادات المشروع) هذه الإعلانات, فلا يظهر التطبيق في قائمة خدمات إمكانية الوصول أو قائمة الوصول إلى الإشعارات في النظام; ويعلن عن الخدمتين عند عدم التعيين
* `ميزة` يمكن للتطبيقات المحزمة تضمين ترجمة DEX وقت التشغيل: عند تحديد خيار ترجمة DEX وقت التشغيل في صفحة البناء (Runtime DEX Compilation في الحقل libs في إعدادات المشروع) يضاف مترجم R8 (D8) المرفق مع Runtime Kit, فيستطيع التطبيق تحويل ملفات jar التي تحتوي ملفات class إلى dex وتحميلها وقت التشغيل (مثل runtime.loadJar); وبدونه لا يتضمن التطبيق المترجم ويصغر حجم APK بنحو 6 MiB (يتطلب بناء مقترنا بـ AutoJs6 6.8.1 أو أحدث)
* `إصلاح` Runtime Kit (AutoJs6 6.8.1 / 6642): تعطل التطبيقات المحزمة التي تم فيها تفعيل خيار "يتطلب بدء التشغيل الوصول إلى التخزين المشترك" (requiresSharedStorage في launchConfig ضمن project.json) فور ظهور مربع حوار الوصول إلى التخزين, عندما لم يكن الوصول قد منح بعد وكانت شاشة البداية تظهر عند التشغيل; في Android 10 والإصدارات الأقدم لم يعد مربع الحوار يذكر "الوصول إلى جميع الملفات" غير المتوفر في هذه الإصدارات; يجب إعادة تحزيم التطبيقات المحزمة سابقا باستخدام هذا الإصدار
* `إصلاح` Runtime Kit (AutoJs6 6.8.1 / 6642): مشكلة تعطل التطبيقات المحزمة عند تشغيل "خدمة المقدمة", أو فشلها بعد الموافقة على التقاط الشاشة فقط, أو عدم عملها عند التمهيد دون أي تنبيه, عندما لا يتضمن project.json الخاص بها الأذونات المطلوبة لخدمة المقدمة أو التقاط الشاشة أو التشغيل عند التمهيد; يُحتفظ الآن بهذه الأذونات دائما عند التحزيم, ويُذكر السبب مباشرة عند غيابها; يجب إعادة تحزيم التطبيقات المحزمة سابقا باستخدام هذا الإصدار
* `إصلاح` Runtime Kit (AutoJs6 6.8.1 / 6642): مشكلة تعذر رؤية التطبيقات المحزمة للتطبيقات الأخرى على Android 11+, فتعيد app.launch / launchApp القيمة false للتطبيقات المثبتة, وعدم تشغيل app.launchApp للتطبيق الذي له نقطة دخول للتشغيل عندما تحمل عدة تطبيقات الاسم نفسه; يجب إعادة تحزيم التطبيقات المحزمة سابقا باستخدام هذا الإصدار
* `إصلاح` Runtime Kit (AutoJs6 6.8.1 / 6642): مشكلة طلب التلميح اختيار AutoJs6 بدلا من التطبيق المحزم نفسه عندما تكون خدمة إمكانية الوصول للتطبيق المحزم متوقفة, وعدم قراءة useFeatures مما يمنع استخدام continuation; يجب إعادة تحزيم التطبيقات المحزمة سابقا باستخدام هذا الإصدار
* `إصلاح` عند إلغاء البناء أثناء خطوة التوقيع كان السجل يكتب خطأ ClosedByInterruptException ويُبلغ عن البناء على أنه فاشل بدلا من ملغى; الآن يوقف الإلغاء التوقيع فورا ويحذف المخرجات غير المكتملة ويُبلغ عن البناء على أنه ملغى, ويمكن بناء التطبيق مرة أخرى على الفور
* `تحسين` Runtime Kit (AutoJs6 6.8.1 / 6642): لم تعد التطبيقات المحزمة تتضمن شفرة الواجهة ومواردها ونصوصها التي يستخدمها AutoJs6 وحده (الصفحة الرئيسية, الإعدادات, المحرر, مركز المكونات وغيرها), فأصبح حجم APK أصغر بنحو 5 MiB, كما أصبحت نصوص كل لغة من لغات الواجهة نحو نصف حجمها السابق
* `تحسين` Runtime Kit (AutoJs6 6.8.1 / 6642): لم تعد التطبيقات المحزمة تتضمن أيضا الحزم المرافقة ومدير الملفات ومركز الإضافات وشفرة التحزيم والترجمة التي يستخدمها AutoJs6 وحده والمكتبات المرتبطة بها, ولا شفرة العميل لإضافات Python وLua وQuickJS وAutoJs4 وJava وKotlin Runtime, فأصبح حجم APK أصغر بنحو 5.6 MiB أخرى, وأصبحت نصوص كل لغة من لغات الواجهة أصغر بنحو الثلث أيضا; ومع البند السابق وعدم تضمين مترجم DEX يصبح حجم APK أصغر بنحو 16.5 MiB إجمالا; وعندما يستخدم برنامج نصي هذه الوظائف أو المكتبات يظهر خطأ يوضح أنها متاحة في AutoJs6 فقط
* `تحسين` Runtime Kit (AutoJs6 6.8.1 / 6642): عندما يفتح التطبيق المحزم تطبيقا آخر من الخلفية باستخدام app.launch وما يشابهها, يذكر التحذير كل إذن ناقص ("عرض عبر التطبيقات الأخرى", و"عرض النوافذ المنبثقة أثناء التشغيل في الخلفية" على MIUI / HyperOS) ومكان منحه في إعدادات النظام; ويُطلب من التطبيق المحزم الذي لا يعلن SYSTEM_ALERT_WINDOW تحديده في صفحة البناء ثم البناء من جديد
* `تحسين` عند نجاح البناء تبلغ AutoJs6 بشكل منفصل باللغات المحتفظ بها التي تم تجاهلها (لغات لا يوفرها القالب) وبغياب ملحق ترجمة DEX وقت التشغيل, فيعرضها AutoJs6 في مربع حوار نجاح البناء بلغة الواجهة الحالية (يتطلب AutoJs6 6.8.1 أو أحدث)
* `تحسين` أثناء الخطوات الطويلة مثل التوقيع يُبلغ AutoJs6 كل 5 ثوان بالوقت المنقضي في الخطوة والحجم المكتوب حتى الآن, فيواصل AutoJs6 عرض التقدم ولا يعرض تنبيه عدم التقدم ما دامت الخطوة تسير بشكل طبيعي (يتطلب AutoJs6 6.8.1 أو أحدث)
* `تحسين` إعادة كتابة تعليمات الاستخدام في مركز الإضافات في أربعة أقسام: البدء, والميزات الرئيسية, والمتطلبات, والأسئلة الشائعة
* `تحسين` استبدال الروابط التي تشير إلى autojs6.com بعناوينها على GitHub (ينتهي النطاق في مارس 2027)

# v1.2.27

###### 2026/11/03

* `إصلاح` كانت حزم الإضافة الخاصة بكل ABI تعلن universal في بيانات البيان الوصفية SUPPORTED_ABIS; أصبحت تعلن الآن واجهات ABI التي يدعمها Runtime Kit المضمن

# v1.2.26

###### 2026/10/22

* `ميزة` Runtime Kit (AutoJs6 6.8.0 / 5850): التحكم في مهام ai.agent والأحداث وسياق ونتائج النصوص المسجلة في Node.js وBun وWorker, مع تفويض صريح للتطبيقات المحزمة

##### لمزيد من تاريخ الإصدارات

* [CHANGELOG](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/assets/doc/CHANGELOG-ar.md)

******

### الرخصة

******

ينشر هذا المشروع بموجب رخصة Mozilla Public License 2.0 التي تسمح بالاستخدام والتعديل والتوزيع وفق شروطها.

- [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE)

******

### بنية الموارد

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

يحتوي `strings.xml` على أسماء المكون وأوصافه وتعليمات الاحتياط المترجمة; ويحتوي `plugin_instruction.md` على تعليمات الاستخدام التي يعرضها المضيف. يولد README و CHANGELOG من مصادر JSON بواسطة `.python/generate_markdown.py`; ولتعديل الوثائق حرر ملفات JSON وأعد تشغيل السكربت بدلا من تحرير الملفات المولدة.

******

### روابط

******

- مشروع AutoJs6 الرئيسي: https://github.com/SuperMonster003/AutoJs6
- وثائق AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/docs/16kb.md)
