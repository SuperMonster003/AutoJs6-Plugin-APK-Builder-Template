<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-apk-builder-template-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>AutoJs6 の "アプリの包装" 機能を支えるテンプレートプラグイン</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=534BAE&label=License"/></a>
  </p>
</div>

******

### 言語

******

現在の README.md は次の言語に対応しています:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-es.md)
- 日本語 [ja] # 現在
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ar.md)

******

### 概要

******

AutoJs6 の "アプリの包装" は, スクリプトやプロジェクトを単体でインストール・実行できる APK にします. AutoJs6 本体を軽量に保つため, 大きなテンプレートと包装処理の中核はすべて本プラグインが持ちます.

プラグインにアイコンや画面はありません. AutoJs6 は発見・検証, 上限付きリクエストの準備, 進捗表示を担当します. プラグインは自身のテンプレートを展開し, プロジェクトとリソースを書き込み, Manifest/resources を変更し, ABI と署名を処理して候補 APK を返します. AutoJs6 は公開前に出力を独立して再検証します.

処理はすべて同じ Android 端末上で Binder とファイル記述子を使って行われます. プロジェクトのソースをネットワークやクラウドへ送信しません.

******

### 仕組み

******

包装時の流れは次のとおりです:

1. 許可判定: AutoJs6 が公式署名, 有効状態, ホスト範囲, ABI, 正式機能, プロトコル, 端末内実行モードを確認
2. リクエスト準備: サイズ制限付きのプロジェクト/ネイティブ/キーストア入力を作り, 期待するパッケージと署名者を固定
3. プラグイン構築: リクエストを再検証し, Runtime Kit テンプレートを展開, プロジェクトを書き込み, Manifest/resources と ABI を処理して署名
4. 結果返却: 読み取り専用 FD で候補 APK を返し, プライベート作業領域を消去
5. ホスト公開: AutoJs6 がサイズ, SHA-256, APK 構造, 署名, 署名者, パッケージ名, バージョンを再検証し, 全合格時だけ原子的に置換

******

### 機能

******

- テンプレート, プロジェクト/リソース, Manifest と resources.arsc, ABI, キーストア, 署名を含む端末内包装の中核を完全に所有します.
- AutoJs6 を軽量に保ちます: ホストは UI, 信頼/互換性判定, 準備, 取消/進捗, 独立出力検証を担当し, 第二のビルダーは持ちません.
- 同じ Android 端末上で Binder/AIDL と ParcelFileDescriptor により完結し, プロジェクトをネットやクラウドへ送りません.
- 各プラグインビルドを検証済み AutoJs6 Runtime Kit と対応付け, 検証済みパッチ閉区間を宣言できます.
- universal, arm64-v8a, armeabi-v7a, x86_64, x86 の各版と universal フォールバックを提供します.
- 既定キーストアを同梱し, プラグイン側で BKS/JKS の作成・検証を行い, カスタムキーストアにも対応します.
- メタデータ, 説明, README, CHANGELOG は 10 言語に対応します.

******

### クイックスタート

******

- **インストール方法**: 可能なら AutoJs6 プラグインセンターからインストールしてください: 対応ホストは互換性マトリクスを読み取り, 対応するプラグインバージョンと端末 ABI に一致するアセットを自動選択し, 見つからない場合は universal にフォールバックします. 手動インストールでは [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases) から APK を取得し, AutoJs6 と同名のリリースタグまたはプラグインバージョンの autojs6- サフィックスで対応ホストを確認してください (例: プラグイン v1.0.0+autojs6-6.8.0-alpha5 は AutoJs6 v6.8.0 Alpha5 に対応). プラグインセンターがインストール済みより低い対応バージョンを選んだ場合は, Android がダウングレード上書きを許可しないため, 表示されるアンインストールと再インストールの案内に従ってください.
- **使い方**: 追加の操作は不要です. AutoJs6 でいつも通り "アプリの包装" 機能を使えば, 包装処理が自動的にプラグインを発見し, 内蔵テンプレートを使用します.
- **動作確認の方法**: プラグイン未インストール (またはバージョン不一致) の場合, AutoJs6 の包装入口にインストールや有効化を促すメッセージが表示されます. 一致するバージョンを入れるとメッセージが消え, プラグインが認識されたことが分かります. プラグインにはアイコンも画面もないため, ホーム画面に見当たらないのは正常です.
- **うまくいかないときは**: 互換性の警告が出たら, プラグインセンターが互換性マトリクスから選んだビルドを使うか, 現在のホストがプラグインの宣言範囲内か確認してください. 非互換として包装がブロックされた場合は, マトリクスに一致するビルドをインストールしてください. テンプレートの破損や検証エラーなら, 公式の入手先からプラグインを再インストールしてください. それ以外は AutoJs6 のログと再現手順を添えて [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues) に報告してください.

******

### 機能範囲

******

誤解を避けるため, 次の事項は本プラグインの機能範囲外であることを明記します:

- 単独では使えません: アイコンと画面はなく, 互換 AutoJs6 から呼び出されます.
- 端末内ビルドはクラウドビルドではなく, 本プロトコルはプロジェクトのソースを送信しません.
- AutoJs6 はプロセス内に第二の包装中核を持ちません. プラグインが欠落, 無効, 非信頼, 非互換, または失敗した場合は処理を止め, 既存出力を保持します.
- Runtime Kit は引き続き AutoJs6 リポジトリが生成し, プラグインは検証・包装・配布・利用します.
- 旧 "リモートビルド" 機能は旧ホスト向けに無効のままです. 名称は端末内の別プロセスを指し, インターネットサービスではなく, 正式機能とは別です.

******

### よくある質問

******

**Q: プラグインセンターはどのようにビルドを選びますか?**

A: 対応する AutoJs6 は自身の versionCode で compat-matrix.json を照会し, 互換範囲内で pluginVersionCode が最も高いビルドを選択します. 次に端末の正確な ABI を優先し, なければ universal にフォールバックします. マトリクスエントリが検証済みパッチ区間を対象にできるのは allowPatchVersionMismatch=true を明示した場合だけです. 実際の構築ホストでは警告せず包装でき, 区間内の別ホストは同じビルドを警告付きで再利用し, 区間外のホストは利用できません. 使用可能なマトリクスエントリがなければ, 既存の Release/タグ経路へ戻ります. 対応プラグインのバージョンがインストール済みより低い場合, Android はそのままダウングレードできないため, プラグインセンターが先にアンインストールしてから対応ビルドをインストールするよう案内します.

**Q: なぜ AutoJs6 と対応する版が必要ですか?**

A: テンプレート内ランタイムがホスト API と一致する必要があります. プラグインセンターが互換性のある最新版と最適な ABI を選び, 範囲外ホストは拒否します.

**Q: ランチャーに見当たりません. 失敗ですか?**

A: いいえ. 意図的にアイコンと画面を持たず, AutoJs6 のバックグラウンドサービスとしてだけ動作します. 設定 > アプリで確認できます.

**Q: プロジェクトは外部サーバーへ送られますか?**

A: 送られません. 同じ Android 端末上の二つのアプリプロセス間で通信します. 旧コードの "リモートビルド" は Binder のプロセス境界を意味し, 正式モードは `on-device-plugin` です.

**Q: プラグインが失敗すると?**

A: AutoJs6 は処理を止め, 対処可能なエラーを示し, 既存 APK を保持します. ホスト内の第二ビルダーへ暗黙に切り替えません.

******

### 技術リファレンス

******

以下の内容はプラグイン開発者と統合担当者向けです. プラグインを使うだけなら通常は読む必要はありません.

#### Runtime Kit

Runtime Kit は AutoJs6 メインリポジトリがビルドし, スタンドアロンアプリテンプレートの唯一の信頼できるソースです. 本プラグインはその成果物を検証して同梱するだけで, `template.apk` は生成しません. 完全な Runtime Kit には通常これらのファイルが含まれます:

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

#### 発見用識別子

ホストは次の識別子で本プラグインを発見してバインドします:

```text
Plugin ID:  autojs6-apk-builder-template
Engine:     apk-builder-template
Variant:    inrt-universal
Actions:    org.autojs.plugin.INFO / org.autojs.plugin.APK_BUILDER
Template:   org.autojs.autojs6.inrt
```

#### ローカルビルド

まず AutoJs6 メインリポジトリで Runtime Kit を生成します:

```powershell
.\gradlew.bat --console=plain :app:generateRuntimeKit
```

次に生成済み Runtime Kit ディレクトリを指定してこのリポジトリをビルドします:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease `
  -Pautojs.apkBuilder.templatePlugin.runtimeKitDir=<runtime-kit-dir>
```

[AutoJs6-Runtime-Kits Releases](https://github.com/SuperMonster003/AutoJs6-Runtime-Kits/releases) から `autojs6-runtime-kit-*.zip` をダウンロードし, `runtime-kit/` に展開して直接ビルドすることもできます:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease
```

#### リリースフロー

想定される本番リリースフローは次のとおりです:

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

#### 署名

本番プラグインリリースは信頼済みの AutoJs6 プラグイン署名鍵で署名する必要があります. GitHub Actions リリースには次のリポジトリシークレットが必要です:

```text
SIGNING_KEY_BASE64
SIGNING_KEY_STORE_PASSWORD
SIGNING_KEY_ALIAS
SIGNING_KEY_PASSWORD
SIGNING_CERT_SHA256
```

ローカルのリリースビルドでは, 無視対象のルート `sign.properties` ファイルも引き続き使えます:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

******

### ロードマップ

******

ROADMAP.md には正式なプラグイン管理ビルド, 候補, ABI 別配布, 互換性, セキュリティ証拠, GA 後保証が検証可能な一覧として記録されています. 実装済みの機能は上記と ROADMAP のチェック済み項目のとおりです. GA 後保証などの未チェック項目は実装されていません.

- [ROADMAP.md を見る](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/ROADMAP.md)

******

### リリース履歴

******

# v1.3.0

###### 2026/12/03

* `ヒント` Runtime Kit (AutoJs6 6.8.1 / 6642): このバージョンでパッケージ化したアプリは AutoJs6 だけが使う機能を含まなくなり, camera, gallery, terminal などプラグインが必要なモジュールはパッケージアプリでは使用できず, 呼び出すと PACKAGED_APP_UNAVAILABLE エラーになる
* `機能` パッケージアプリで一部の言語だけを残せるように: ビルド画面の保持する言語オプション (プロジェクト設定の locales フィールド) に従い, ほかの言語の画面テキストと言語ファイルを除去し, システムのアプリの言語一覧には残した言語だけを表示, APK も小さくなります; 既定のリソースと英語は常に残り, 未設定の場合はすべての言語を残します
* `機能` パッケージアプリでユーザー補助サービスと通知リスナーサービスの宣言を省けるように: ビルド画面の対応するオプション (プロジェクト設定の accessibilityService / notificationListenerService フィールド) に従いサービスの宣言を除去し, システムのユーザー補助サービス一覧や通知へのアクセス一覧に表示されなくなります; 未設定の場合は従来どおり宣言します
* `機能` パッケージアプリに実行時 DEX コンパイルを含められるように: ビルド画面の実行時 DEX コンパイルオプション (プロジェクト設定の libs フィールドの Runtime DEX Compilation) を選ぶと Runtime Kit 付属の R8 (D8) コンパイラを組み込み, パッケージアプリが実行時に class ファイルの jar を dex に変換して読み込めます (runtime.loadJar など); 選ばない場合はコンパイラを含まず, APK が約 6 MiB 小さくなります (AutoJs6 6.8.1 以降と対になるビルドが必要)
* `修正` Runtime Kit (AutoJs6 6.8.1 / 6642): "起動に共有ストレージへのアクセスが必要" (project.json の launchConfig の requiresSharedStorage) をオンにしたパッケージアプリで, ストレージへのアクセスがまだ許可されておらず起動時にスプラッシュ画面を表示する場合, ストレージアクセスのダイアログが表示された瞬間にクラッシュする問題; Android 10 以前では, このダイアログはそのバージョンにない "すべてのファイルへのアクセス" に触れなくなりました; パッケージ化済みのアプリはこのバージョンで再度パッケージ化する必要があります
* `修正` Runtime Kit (AutoJs6 6.8.1 / 6642): パッケージアプリの project.json にフォアグラウンドサービス, 画面キャプチャまたは起動時の実行に必要な権限が含まれていない場合, "フォアグラウンドサービス" をオンにするとクラッシュする, 画面キャプチャの許可に同意した後で失敗する, または起動時に実行されず何も表示されない問題; 現在はパッケージ化時にこれらの権限を常に保持し, 権限がない場合は理由を直接表示します; パッケージ化済みのアプリはこのバージョンで再度パッケージ化する必要があります
* `修正` Runtime Kit (AutoJs6 6.8.1 / 6642): Android 11 以降でパッケージアプリから他のアプリが見えず, app.launch / launchApp がインストール済みのアプリに対して false を返す問題, および同じ名前のアプリが複数ある場合に app.launchApp が起動エントリのあるアプリを起動しない問題; パッケージ化済みのアプリはこのバージョンで再度パッケージ化する必要があります
* `修正` Runtime Kit (AutoJs6 6.8.1 / 6642): パッケージアプリのユーザー補助サービスがオフのとき, パッケージアプリ自身ではなく AutoJs6 を選ぶよう案内する問題, および useFeatures を読み込まず continuation を使えない問題; パッケージ化済みのアプリはこのバージョンで再度パッケージ化する必要があります
* `修正` 署名ステップ中にビルドをキャンセルすると, キャンセルではなく失敗として報告され, ログに ClosedByInterruptException のエラーが出力される問題; キャンセルすると署名をすぐに中断して未完成の出力を削除し, キャンセルとして報告するようになり, すぐに再度ビルドできる
* `改善` Runtime Kit (AutoJs6 6.8.1 / 6642): パッケージアプリは AutoJs6 だけが使う UI のコード, リソース, テキスト (ホーム, 設定, エディター, プラグインセンターなど) を含まなくなり, APK が約 5 MiB 小さくなりました (各画面言語のテキストもおよそ半分になりました)
* `改善` Runtime Kit (AutoJs6 6.8.1 / 6642): パッケージアプリは AutoJs6 だけが使うコンパニオンパック, ファイルマネージャー, プラグインセンター, パッケージ化とコンパイルのコードおよび関連ライブラリ, Python, Lua, QuickJS, AutoJs4, Java, Kotlin Runtime プラグインのクライアントコードも含まなくなり, APK がさらに約 5.6 MiB 小さくなりました (各画面言語のテキストもさらに約 3 分の 1 減りました); 前の項目とコンパイラを含まない場合を合わせると, APK は合計で約 16.5 MiB 小さくなります; スクリプトがこれらの機能やライブラリを使うと, AutoJs6 でのみ使えることを説明するエラーになります
* `改善` Runtime Kit (AutoJs6 6.8.1 / 6642): パッケージアプリが app.launch などでバックグラウンドから他のアプリを開くとき, 警告に不足している権限 ("他のアプリの上に表示", MIUI / HyperOS の "バックグラウンドで実行中にポップアップウィンドウを表示") とシステム設定での付与場所を項目ごとに示すように; SYSTEM_ALERT_WINDOW を宣言していないパッケージアプリにはビルド画面でチェックしてから再度ビルドするよう案内
* `改善` ビルド成功時, 無視された保持する言語 (テンプレートにない言語) と実行時 DEX コンパイルのアドオンがないことを AutoJs6 に個別に伝えるように; AutoJs6 がビルド成功ダイアログで現在の画面の言語で知らせます (AutoJs6 6.8.1 以降が必要)
* `改善` 署名など時間のかかるステップの実行中, そのステップの経過時間と書き込み済みのサイズを 5 秒ごとに AutoJs6 に報告するように; AutoJs6 は進捗を表示し続け, 正常に進んでいる間は進捗なしの通知を表示しません (AutoJs6 6.8.1 以降が必要)
* `改善` プラグインセンターの使い方の説明を, はじめに, 主な機能, 動作要件, よくある質問の 4 部構成に書き直し
* `改善` autojs6.com へのリンクを GitHub 上のアドレスに変更 (このドメインは 2027 年 3 月で期限切れ)

# v1.2.27

###### 2026/11/03

* `修正` ABI 別のプラグインパッケージがマニフェストの meta-data SUPPORTED_ABIS ですべて universal を宣言していた問題, 内蔵の Runtime Kit が対応する ABI を宣言するよう変更

# v1.2.26

###### 2026/10/22

* `機能` Runtime Kit (AutoJs6 6.8.0 / 5850): Node.js/Bun/Worker の ai.agent タスク制御とイベント, 登録済みスクリプトのコンテキストと結果, パッケージ化アプリの明示的な認可

##### さらに詳しいリリース履歴

* [CHANGELOG](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/assets/doc/CHANGELOG-ja.md)

******

### ライセンス

******

本プロジェクトは Mozilla Public License 2.0 の下で公開されており, その条件に従った使用, 改変, 配布が可能です.

- [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE)

******

### リソース構成

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` はローカライズされたプラグイン名, 説明, フォールバック説明を提供します; `plugin_instruction.md` はホスト側に表示される使用説明を提供します. README と CHANGELOG は `.python/generate_markdown.py` により JSON ソースから生成されます; ドキュメントを変更するときは生成物ではなく JSON を編集してスクリプトを再実行してください.

******

### 関連リンク

******

- AutoJs6 メインプロジェクト: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 ドキュメント: https://supermonster003.github.io/AutoJs6-Documentation


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/docs/16kb.md)
