<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-apk-builder-template-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>為 AutoJs6 "打包應用" 功能提供獨立應用模板的插件</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=534BAE&label=License"/></a>
  </p>
</div>

******

### 語言 (Languages)

******

目前 README.md 支援以下語言:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hans.md)
- 繁體中文 (香港) [zh-Hant-HK] # 目前
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ar.md)

******

### 簡介

******

AutoJs6 的 "打包應用" 功能可把腳本或項目生成能獨立安裝和運行的 APK. 為保持主程式精簡, 體積較大的模板與全部打包核心都由本插件提供.

本插件沒有圖示和介面. AutoJs6 負責發現與校驗插件, 準備有界請求並顯示進度; 插件負責展開自身模板, 寫入項目與資源, 修改 Manifest/resources, 選擇 ABI, 管理簽名並返回候選 APK; AutoJs6 最後獨立覆核輸出再發布.

整個過程都在同一台 Android 裝置上透過 Binder 與檔案描述符完成, 不會把項目原始碼上傳到網絡或雲端構建服務.

******

### 工作原理

******

打包獨立應用時, AutoJs6 與本插件按以下步驟協作:

1. 准入: AutoJs6 校驗官方簽名, 啟用狀態, 宿主版本區間, ABI, 正式構建能力, 協議與裝置內執行模式
2. 準備請求: AutoJs6 生成有大小邊界的項目/原生庫/簽名庫輸入, 並固定預期包身份與簽名者
3. 插件構建: 插件再次校驗請求, 展開自身 Runtime Kit 模板, 寫入項目, 修改 Manifest/resources, 裁剪 ABI 並簽名
4. 返回結果: 插件透過唯讀檔案描述符返回候選 APK, 並清理私有工作區
5. 宿主發布: AutoJs6 重查大小, SHA-256, APK 結構, 簽名, 簽名者, 包名與版本, 全部通過後才原子替換目標

******

### 功能

******

- 完整擁有 AutoJs6 的裝置內打包核心, 包括模板處理, 項目/資源寫入, Manifest 與 resources.arsc 修改, ABI 選擇, 簽名庫操作和簽名.
- 保持 AutoJs6 精簡: 宿主只負責 UI, 信任/兼容准入, 請求準備, 取消/進度和輸出獨立覆核, 不保留第二套構建器.
- 全部在同一台 Android 裝置上透過 Binder/AIDL 與 ParcelFileDescriptor 執行, 不上傳項目原始碼到網絡或雲端.
- 每個插件構建都與經過校驗的 AutoJs6 Runtime Kit 配對, 並可聲明經顯式驗證的補丁版本閉區間.
- 提供 universal, arm64-v8a, armeabi-v7a, x86_64 與 x86 變體, 支援精確 ABI 選擇及 universal 回退.
- 內置預設簽名庫, 並由插件建立/驗證 BKS/JKS, 同時繼續支援自訂簽名庫.
- 插件資訊, 使用說明, README 與 CHANGELOG 覆蓋 10 種語言.

******

### 快速上手

******

- **怎麼裝**: 建議從 AutoJs6 插件中心下載安裝: 支援該機制的宿主會讀取兼容矩陣, 自動選擇配套插件版本與當前設備的精確 ABI 資產, 缺失時回退 universal. 手動安裝時, 請前往本倉庫 [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases) 頁面, 根據與 AutoJs6 同名的發布標籤或插件版本名中的 autojs6- 後綴確認配套宿主 (例如插件 v1.0.0+autojs6-6.8.0-alpha5 配套 AutoJs6 v6.8.0 Alpha5). 若插件中心選出的配套版本低於已安裝版本, 請按提示先卸載再安裝; Android 不支援降級覆蓋安裝.
- **怎麼用**: 無需任何額外操作. 在 AutoJs6 中像往常一樣使用 "打包應用" 功能, 打包過程會自動發現並使用本插件提供的模板.
- **怎麼確認已生效**: 未安裝 (或版本不匹配) 時, AutoJs6 的打包入口會提示先安裝或啟用本插件; 安裝匹配版本後提示消失, 即表示插件已被正常識別. 插件本身沒有圖示與介面, 桌面上找不到它屬於正常現象.
- **出錯了看哪裏**: 提示兼容性警告時, 請使用插件中心按兼容矩陣選出的構建, 或確認目前宿主位於插件聲明區間內; 提示版本不兼容並阻止打包時, 請安裝矩陣匹配的構建; 提示模板損壞或校驗失敗時, 從官方渠道重新下載安裝插件; 其他問題可攜帶 AutoJs6 日誌與復現步驟到 [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues) 反饋.

******

### 能力邊界

******

為避免誤解, 以下事項明確不屬於本插件的功能範圍:

- 本插件不能獨立使用: 它沒有圖示和介面, 只能由兼容的 AutoJs6 宿主調用.
- 裝置內構建不是雲端構建: 本協議不會上傳項目原始碼.
- AutoJs6 不再保留第二套進程內打包核心. 插件缺失, 被停用, 不受信任, 不兼容或構建失敗時, 本次請求停止並保留舊產物.
- Runtime Kit 仍由 AutoJs6 倉庫生成; 插件負責校驗, 封裝, 分發和使用該套件, 不自行創造運行時模板.
- 舊 "遠程構建" 能力繼續為舊宿主保持關閉. 該名稱只表示另一個裝置內應用進程, 不是互聯網服務, 且與正式插件託管能力分離.

******

### 常見問題

******

**問: 插件中心如何選擇構建?**

答: 支援該機制的 AutoJs6 會用自身 versionCode 查詢 compat-matrix.json, 選擇兼容區間內 pluginVersionCode 最高的構建, 再優先選擇當前設備的精確 ABI 資產並在缺失時回退 universal. 只有顯式設定 allowPatchVersionMismatch=true 時, 矩陣條目才可覆蓋已驗證的補丁區間: 實際構建所用宿主可無提示打包, 區間內其他宿主重用同一構建時會收到警告, 區間外宿主不能使用該條目. 若矩陣沒有可用條目, 仍回退現有 Release/標籤通道. 若配套插件版本低於已安裝版本, 插件中心會提示先卸載再安裝配套構建; Android 無法執行覆蓋降級安裝.

**問: 為什麼插件必須與 AutoJs6 版本配套?**

答: 模板內的運行時必須匹配宿主 API. 插件中心會從兼容矩陣選擇最高兼容插件版本與最合適的 ABI 資產; 區間外宿主會被阻止.

**問: 桌面上找不到插件, 是安裝失敗嗎?**

答: 不是. 插件特意不提供圖示和介面, 只作為 AutoJs6 的後台服務運行; 可在系統 設定 > 應用程式 中確認.

**問: 項目會發送到遠程伺服器嗎?**

答: 不會. 宿主與插件只在同一台 Android 裝置的兩個應用進程之間通信. 歷史源碼稱 "遠程構建" 是因為 Binder 調用跨進程; 正式模式明確為 `on-device-plugin`.

**問: 插件構建失敗會怎樣?**

答: AutoJs6 會停止請求, 顯示可行動錯誤並保留已有輸出 APK, 不會靜默切換到宿主內第二套構建器.

******

### 技術參考

******

以下內容面向插件開發者與整合方; 僅使用插件時通常無需閱讀.

#### Runtime Kit

Runtime Kit (運行時套件) 由 AutoJs6 主倉庫構建, 是獨立應用模板的唯一來源. 本插件只校驗並封裝該產物, 不生成 `template.apk`. 一個完整的 Runtime Kit 通常包含以下文件:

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

#### 插件發現標識

宿主透過以下標識發現並綁定本插件:

```text
Plugin ID:  autojs6-apk-builder-template
Engine:     apk-builder-template
Variant:    inrt-universal
Actions:    org.autojs.plugin.INFO / org.autojs.plugin.APK_BUILDER
Template:   org.autojs.autojs6.inrt
```

#### 本地構建

先在 AutoJs6 主倉庫生成 Runtime Kit:

```powershell
.\gradlew.bat --console=plain :app:generateRuntimeKit
```

再在本倉庫指定 Runtime Kit 目錄構建插件:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease `
  -Pautojs.apkBuilder.templatePlugin.runtimeKitDir=<runtime-kit-dir>
```

也可以從 [AutoJs6-Runtime-Kits Releases](https://github.com/SuperMonster003/AutoJs6-Runtime-Kits/releases) 下載 `autojs6-runtime-kit-*.zip`, 解壓到 `runtime-kit/`, 然後直接構建:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease
```

#### 發布流程

生產發布流程如下:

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

#### 簽名

生產插件必須使用受信任的 AutoJs6 插件簽名密鑰. GitHub Actions 發布需要以下倉庫密鑰:

```text
SIGNING_KEY_BASE64
SIGNING_KEY_STORE_PASSWORD
SIGNING_KEY_ALIAS
SIGNING_KEY_PASSWORD
SIGNING_CERT_SHA256
```

本地發布構建仍支援被忽略的根目錄 `sign.properties`:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

******

### 開發路線圖

******

ROADMAP.md 以可核查清單記錄正式插件託管構建, 發布候選, 分 ABI 交付, 兼容性, 安全證據與 GA 後保證. 已實現能力以上文與 ROADMAP 勾選條目為準; GA 後保證等未勾選條目沒有實施.

- [查看 ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/ROADMAP.md)

******

### 發行歷史

******

# v1.3.0

###### 2026/12/03

* `提示` Runtime Kit (AutoJs6 6.8.1 / 6642): 用本版本打包的應用程式不再包含只供 AutoJs6 使用的功能, camera, gallery, terminal 等需要插件的模塊在打包應用程式中不可用, 調用時報 PACKAGED_APP_UNAVAILABLE
* `新增` 打包應用程式可只保留部分語言: 按打包頁的保留語言選項 (項目設定 locales 欄位) 移除其餘語言的介面文字與語言檔案, 系統的應用程式語言列表只列出保留的語言, 安裝套件隨之縮小; 預設資源與英文始終保留, 未設定時保留全部語言
* `新增` 打包應用程式可不聲明無障礙服務或通知監聽服務: 按打包頁的對應選項 (項目設定 accessibilityService / notificationListenerService 欄位) 移除服務聲明, 打包應用程式不再出現在系統的無障礙服務列表或通知存取權列表中; 未設定時照常聲明
* `新增` 打包應用程式可選擇附帶運行時 DEX 編譯: 勾選打包頁的運行時 DEX 編譯選項 (項目設定 libs 中的 Runtime DEX Compilation) 時, 併入 Runtime Kit 附帶的 R8 (D8) 編譯器, 打包應用程式可在運行時把含 class 檔案的 jar 轉換為 dex 後載入 (例如 runtime.loadJar); 未勾選時不帶編譯器, 安裝套件約小 6 MiB (需要與 AutoJs6 6.8.1 或更高版本配套的構建)
* `修復` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式開啟 "啟動需要共用儲存空間存取" (project.json 中 launchConfig 的 requiresSharedStorage) 且尚未獲得儲存權限時, 如果啟動時顯示啟動頁, 應用程式一彈出儲存授權對話框就閃退的問題; 在 Android 10 及以下, 該對話框不再提及這些系統沒有的 "所有檔案存取權"; 已打包的應用程式需用本版本重新打包
* `修復` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式的 project.json 未包含前台服務, 屏幕捕獲或開機啟動所需的權限時, 開啟 "前台服務" 即崩潰, 截圖授權同意後才失敗, 或開機不運行且沒有提示的問題; 現在打包時始終保留這些權限, 缺少時直接說明原因; 已打包的應用程式需用本版本重新打包
* `修復` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式在 Android 11 及以上看不到其他應用程式, app.launch / launchApp 對已安裝的應用程式返回 false, 以及 app.launchApp 遇到同名的多個應用程式時不啟動有啟動入口的那個的問題; 已打包的應用程式需用本版本重新打包
* `修復` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式的無障礙服務未開啟時提示選擇 AutoJs6 而不是打包應用程式自己, 以及不讀取 useFeatures 導致無法使用 continuation 的問題; 已打包的應用程式需用本版本重新打包
* `修復` 在簽名步驟取消打包時, 日誌寫出 ClosedByInterruptException 錯誤並按打包失敗報告, 而不是報告已取消的問題; 現在取消立即中斷簽名並刪除未完成的輸出, 報告為已取消, 之後可以立即再次打包
* `優化` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式不再包含只供 AutoJs6 使用的介面代碼, 資源與文字 (主頁, 設定, 編輯器, 插件中心等), 安裝套件約小 5 MiB, 每種介面語言的文字也約為此前的一半
* `優化` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式也不再包含只供 AutoJs6 使用的伴生包, 文件管理器, 插件中心, 打包與編譯代碼及相關的程式庫, 以及 Python, Lua, QuickJS, AutoJs4, Java 與 Kotlin Runtime 插件的客戶端代碼, 安裝套件再小約 5.6 MiB, 每種介面語言的文字再少約三分之一; 連同上一條與不帶 DEX 編譯器, 安裝套件合計約小 16.5 MiB; 腳本用到這些功能或程式庫時, 報錯說明它們只在 AutoJs6 中可用
* `優化` Runtime Kit (AutoJs6 6.8.1 / 6642): 打包應用程式從後台用 app.launch 等方法打開其他應用程式時, 警告逐項寫明缺少的權限 ("顯示在其他應用上層", MIUI / HyperOS 的 "後台彈出界面") 與在系統設定中的授予位置; 打包應用程式沒有聲明 SYSTEM_ALERT_WINDOW 時提示在打包頁勾選後重新打包
* `優化` 打包成功時把被忽略的保留語言 (模板沒有的語言) 與缺少運行時 DEX 編譯附加件這兩種情況單獨告訴 AutoJs6, 由 AutoJs6 在打包成功的對話框裡用目前介面語言提示 (需要 AutoJs6 6.8.1 或更高版本)
* `優化` 簽名等耗時較長的步驟進行期間, 每 5 秒向 AutoJs6 報告一次本步驟的已用時間與已寫入的大小, AutoJs6 據此持續顯示進度, 正常進行時不再提示無進度 (需要 AutoJs6 6.8.1 或更高版本)
* `優化` 插件中心中的使用說明重新編寫, 分為開始使用, 主要功能, 運行要求與常見問題四部分
* `優化` 指向 autojs6.com 的連結改為 GitHub 上的地址 (該域名將於 2027 年 3 月到期)

# v1.2.27

###### 2026/11/03

* `修復` 各 ABI 版本插件套件的清單 meta-data SUPPORTED_ABIS 均聲明為 universal 的問題, 現按內置 Runtime Kit 聲明實際支援的 ABI

# v1.2.26

###### 2026/10/22

* `新增` Runtime Kit (AutoJs6 6.8.0 / 5850): Node.js/Bun/Worker 的 ai.agent 任務控制與事件, 登記指令碼上下文和結果回傳, 以及打包應用程式的獨立授權

##### 更多發行歷史可參閱

* [CHANGELOG](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/assets/doc/CHANGELOG-zh-Hant-HK.md)

******

### 許可證

******

本項目基於 Mozilla Public License 2.0 開源, 允許在遵循該協議的前提下使用, 修改與分發.

- [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE)

******

### 資源結構

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` 提供插件名稱, 描述和兜底說明的本地化; `plugin_instruction.md` 提供宿主側展示的插件使用說明. README 與 CHANGELOG 由 `.python/generate_markdown.py` 根據 JSON 語料生成; 修改文檔請編輯對應 JSON 後重新運行腳本, 不要直接編輯生成產物.

******

### 相關連結

******

- AutoJs6 主項目: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 文件: https://supermonster003.github.io/AutoJs6-Documentation


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/docs/16kb.md)
