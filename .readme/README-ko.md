<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-apk-builder-template-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>AutoJs6 "앱 패키징" 기능을 지원하는 템플릿 플러그인</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=534BAE&label=License"/></a>
  </p>
</div>

******

### 언어

******

현재 README.md 는 다음 언어를 지원합니다:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-en.md)
- [Français [fr]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-fr.md)
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ja.md)
- 한국어 [ko] # 현재
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ar.md)

******

### 소개

******

AutoJs6 의 "애플리케이션 패키징" 기능은 스크립트나 프로젝트를 독립 설치·실행 가능한 APK 로 만듭니다. AutoJs6 본체를 가볍게 유지하기 위해 큰 템플릿과 패키징 핵심 전체를 이 플러그인이 담당합니다.

플러그인에는 아이콘이나 화면이 없습니다. AutoJs6 는 플러그인 검색·검증, 제한된 요청 준비, 진행 표시를 담당합니다. 플러그인은 자체 템플릿을 풀고 프로젝트와 리소스를 기록하며 Manifest/resources, ABI, 키 저장소와 서명을 처리해 후보 APK 를 반환합니다. AutoJs6 는 배포 전에 결과를 독립적으로 다시 검증합니다.

모든 작업은 같은 Android 기기에서 Binder 와 파일 디스크립터로 수행됩니다. 프로젝트 소스를 네트워크나 클라우드 빌드 서비스로 업로드하지 않습니다.

******

### 동작 방식

******

패키징 흐름은 다음과 같습니다:

1. 허용 판정: AutoJs6 가 공식 서명, 활성 상태, 호스트 버전 범위, ABI, 정식 기능, 프로토콜, 기기 내 실행 모드를 확인
2. 요청 준비: 크기 제한이 있는 프로젝트/네이티브/키 저장소 입력을 만들고 예상 패키지와 서명자 신원을 고정
3. 플러그인 빌드: 요청을 다시 검증하고 Runtime Kit 템플릿을 풀어 프로젝트, Manifest/resources, ABI 를 처리하고 서명
4. 결과 반환: 읽기 전용 FD 로 후보 APK 를 반환하고 비공개 작업 공간을 정리
5. 호스트 배포: AutoJs6 가 크기, SHA-256, APK 구조, 서명, 서명자, 패키지명과 버전을 재검증하고 모두 통과할 때만 원자적으로 교체

******

### 기능

******

- 템플릿, 프로젝트/리소스, Manifest 와 resources.arsc, ABI, 키 저장소, 서명을 포함한 기기 내 패키징 핵심을 완전히 소유합니다.
- AutoJs6 를 가볍게 유지합니다: 호스트는 UI, 신뢰/호환성 판정, 준비, 취소/진행, 독립 출력 검증을 맡고 두 번째 빌더는 보유하지 않습니다.
- 같은 Android 기기에서 Binder/AIDL 과 ParcelFileDescriptor 로 완결되며 프로젝트를 인터넷이나 클라우드로 보내지 않습니다.
- 각 플러그인 빌드를 검증된 AutoJs6 Runtime Kit 와 연결하고 검증된 패치 폐구간을 선언할 수 있습니다.
- universal, arm64-v8a, armeabi-v7a, x86_64, x86 변형과 universal 대체를 제공합니다.
- 기본 키 저장소를 포함하고 플러그인이 BKS/JKS 를 생성·검증하며 사용자 키 저장소도 지원합니다.
- 메타데이터, 안내, README, CHANGELOG 는 10개 언어를 지원합니다.

******

### 빠른 시작

******

- **설치 방법**: 가능하면 AutoJs6 플러그인 센터에서 설치하세요: 지원되는 호스트 빌드는 호환성 매트릭스를 읽어 짝이 맞는 플러그인 버전과 현재 기기의 정확한 ABI 자산을 자동 선택하고, 없으면 universal 로 대체합니다. 수동 설치 시에는 [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases) 에서 APK 를 내려받고 AutoJs6 와 같은 이름의 릴리스 태그 또는 플러그인 버전의 autojs6- 접미사로 짝이 맞는 호스트를 확인하세요 (예: 플러그인 v1.0.0+autojs6-6.8.0-alpha5 는 AutoJs6 v6.8.0 Alpha5 와 짝을 이룹니다). 플러그인 센터가 설치된 버전보다 낮은 버전을 선택하면 Android 가 다운그레이드 덮어쓰기를 허용하지 않으므로 안내에 따라 먼저 제거한 뒤 다시 설치하세요.
- **사용 방법**: 추가 조작이 필요 없습니다. AutoJs6 에서 평소처럼 "앱 패키징" 기능을 사용하면 패키징 과정이 플러그인을 자동으로 발견해 내장 템플릿을 사용합니다.
- **적용 확인 방법**: 플러그인이 없거나 버전이 다르면 AutoJs6 의 패키징 진입점에서 설치 또는 활성화를 안내합니다. 일치하는 버전을 설치하면 안내가 사라지며, 이는 플러그인이 정상 인식되었다는 뜻입니다. 플러그인에는 아이콘과 화면이 없으므로 런처에서 보이지 않는 것이 정상입니다.
- **문제가 생기면**: 호환성 경고가 나오면 플러그인 센터가 호환성 매트릭스에서 선택한 빌드를 사용하거나 현재 호스트가 플러그인의 선언 범위 안에 있는지 확인하세요. 비호환으로 패키징이 차단되면 매트릭스에 맞는 빌드를 설치하세요. 템플릿 손상이나 검증 오류가 나오면 공식 경로에서 플러그인을 다시 설치하세요. 그 밖의 문제는 AutoJs6 로그와 재현 절차를 첨부해 [Issues](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues) 에 알려 주세요.

******

### 기능 범위

******

오해를 피하기 위해 다음 사항은 본 플러그인의 기능 범위 밖임을 명시합니다:

- 단독으로 사용할 수 없습니다: 아이콘과 화면이 없고 호환 AutoJs6 가 호출합니다.
- 기기 내 빌드는 클라우드 빌드가 아니며 이 프로토콜은 프로젝트 소스를 업로드하지 않습니다.
- AutoJs6 는 프로세스 안에 두 번째 패키징 핵심을 보유하지 않습니다. 플러그인이 없거나 비활성, 비신뢰, 비호환 또는 실패하면 요청을 중단하고 기존 결과를 보존합니다.
- Runtime Kit 는 계속 AutoJs6 저장소가 생성하며 플러그인은 이를 검증, 패키징, 배포, 사용합니다.
- 이전 "원격 빌드" 기능은 구형 호스트용으로 비활성 상태를 유지합니다. 이름은 기기 안의 다른 프로세스를 뜻했으며 인터넷 서비스가 아니고 정식 기능과 분리됩니다.

******

### 자주 묻는 질문

******

**Q: 플러그인 센터는 빌드를 어떻게 선택하나요?**

A: 지원되는 AutoJs6 는 자체 versionCode 로 compat-matrix.json 을 조회하고 호환 구간에서 pluginVersionCode 가 가장 높은 빌드를 선택합니다. 그런 다음 기기의 정확한 ABI 를 우선하고 없으면 universal 로 대체합니다. 매트릭스 항목은 allowPatchVersionMismatch=true 를 명시한 경우에만 검증된 패치 구간을 포함할 수 있습니다. 실제 빌드 호스트에서는 경고 없이 패키징하고, 구간 안의 다른 호스트는 같은 빌드를 경고와 함께 재사용하며, 구간 밖의 호스트는 사용할 수 없습니다. 사용할 수 있는 매트릭스 항목이 없으면 기존 Release/태그 경로를 사용합니다. 호환 플러그인 버전이 설치된 버전보다 낮으면 Android 가 제자리 다운그레이드를 할 수 없으므로 플러그인 센터가 먼저 제거한 뒤 호환 빌드를 설치하도록 안내합니다.

**Q: 왜 AutoJs6 와 맞는 플러그인 버전이 필요한가요?**

A: 템플릿 런타임이 호스트 API 와 일치해야 합니다. 플러그인 센터가 가장 높은 호환 버전과 최적 ABI 를 선택하며 범위 밖 호스트는 차단됩니다.

**Q: 런처에 플러그인이 없습니다. 설치 실패인가요?**

A: 아닙니다. 의도적으로 아이콘과 화면이 없고 AutoJs6 백그라운드 서비스로만 동작합니다. 설정 > 애플리케이션에서 확인하세요.

**Q: 프로젝트가 원격 서버로 전송되나요?**

A: 아닙니다. 같은 Android 기기의 두 앱 프로세스가 통신합니다. 예전 코드의 "원격 빌드" 는 Binder 가 프로세스 경계를 넘는다는 뜻이며 정식 모드는 `on-device-plugin` 입니다.

**Q: 플러그인 빌드가 실패하면 어떻게 되나요?**

A: AutoJs6 가 요청을 중단하고 조치 가능한 오류를 표시하며 기존 APK 를 보존합니다. 호스트 내부의 두 번째 빌더로 몰래 전환하지 않습니다.

******

### 기술 참고

******

아래 내용은 플러그인 개발자와 통합 담당자를 위한 것으로, 플러그인을 사용하기만 한다면 보통 읽을 필요가 없습니다.

#### Runtime Kit

Runtime Kit 는 AutoJs6 메인 저장소가 빌드하며 독립 실행형 앱 템플릿의 유일한 기준입니다. 본 플러그인은 해당 산출물을 검증하고 동봉할 뿐 `template.apk` 를 생성하지 않습니다. 완전한 Runtime Kit 에는 일반적으로 다음 파일이 포함됩니다:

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

#### 발견 식별자

호스트는 다음 식별자로 본 플러그인을 발견하고 바인딩합니다:

```text
Plugin ID:  autojs6-apk-builder-template
Engine:     apk-builder-template
Variant:    inrt-universal
Actions:    org.autojs.plugin.INFO / org.autojs.plugin.APK_BUILDER
Template:   org.autojs.autojs6.inrt
```

#### 로컬 빌드

먼저 AutoJs6 메인 저장소에서 Runtime Kit 를 생성합니다:

```powershell
.\gradlew.bat --console=plain :app:generateRuntimeKit
```

그런 다음 생성된 Runtime Kit 디렉터리를 지정하여 이 저장소를 빌드합니다:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease `
  -Pautojs.apkBuilder.templatePlugin.runtimeKitDir=<runtime-kit-dir>
```

[AutoJs6-Runtime-Kits Releases](https://github.com/SuperMonster003/AutoJs6-Runtime-Kits/releases) 에서 `autojs6-runtime-kit-*.zip` 을 내려받아 `runtime-kit/` 에 풀고 바로 빌드할 수도 있습니다:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease
```

#### 릴리스 흐름

예상되는 프로덕션 릴리스 흐름은 다음과 같습니다:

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

#### 서명

프로덕션 플러그인 릴리스는 신뢰된 AutoJs6 플러그인 서명 키로 서명해야 합니다. GitHub Actions 릴리스에는 다음 저장소 시크릿이 필요합니다:

```text
SIGNING_KEY_BASE64
SIGNING_KEY_STORE_PASSWORD
SIGNING_KEY_ALIAS
SIGNING_KEY_PASSWORD
SIGNING_CERT_SHA256
```

로컬 릴리스 빌드는 무시되는 루트 `sign.properties` 파일도 계속 지원합니다:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

******

### 로드맵

******

ROADMAP.md 에는 정식 플러그인 관리 빌드, 후보, ABI 별 배포, 호환성, 보안 증거와 GA 이후 보증이 검증 가능한 목록으로 기록되어 있습니다. 구현된 기능은 위 내용과 ROADMAP 의 체크된 항목이 기준입니다. GA 이후 보증 등 체크되지 않은 항목은 구현되지 않았습니다.

- [ROADMAP.md 보기](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/ROADMAP.md)

******

### 릴리스 기록

******

# v1.3.0

###### 2026/12/03

* `힌트` Runtime Kit (AutoJs6 6.8.1 / 6642): 이 버전으로 패키징한 앱에는 AutoJs6에서만 사용하는 기능이 더 이상 포함되지 않으며, camera, gallery, terminal 등 플러그인이 필요한 모듈은 패키지 앱에서 사용할 수 없고 호출하면 PACKAGED_APP_UNAVAILABLE 오류가 발생함
* `기능` 패키지 앱에 일부 언어만 남길 수 있음: 빌드 화면의 유지할 언어 옵션 (프로젝트 설정 locales 필드)에 따라 나머지 언어의 화면 텍스트와 언어 파일을 제거하고, 시스템 앱 언어 목록에는 남긴 언어만 표시되며 APK 크기도 줄어듦; 기본 리소스와 영어는 항상 유지되고, 설정하지 않으면 모든 언어를 유지
* `기능` 패키지 앱에서 접근성 서비스나 알림 리스너 서비스를 선언하지 않을 수 있음: 빌드 화면의 해당 옵션 (프로젝트 설정 accessibilityService / notificationListenerService 필드)에 따라 서비스 선언을 제거하며, 시스템의 접근성 서비스 목록이나 알림 접근 목록에 더 이상 표시되지 않음; 설정하지 않으면 기존대로 선언
* `기능` 패키지 앱에 런타임 DEX 컴파일을 포함할 수 있음: 빌드 화면의 런타임 DEX 컴파일 옵션 (프로젝트 설정 libs 필드의 Runtime DEX Compilation)을 선택하면 Runtime Kit에 포함된 R8 (D8) 컴파일러를 넣어 패키지 앱이 실행 중에 class 파일 jar를 dex로 변환해 로드할 수 있음 (예: runtime.loadJar); 선택하지 않으면 컴파일러가 포함되지 않아 APK가 약 6 MiB 작아짐 (AutoJs6 6.8.1 이상과 짝을 이루는 빌드 필요)
* `수정` Runtime Kit (AutoJs6 6.8.1 / 6642): "시작 시 공유 저장소 접근 필요" (project.json의 launchConfig의 requiresSharedStorage)를 켠 패키지 앱에서 저장소 접근 권한이 아직 없고 실행 시 시작 화면을 표시하는 경우, 저장소 접근 대화 상자가 나타나자마자 앱이 비정상 종료되던 문제; Android 10 이하에서는 이 대화 상자가 해당 버전에 없는 "모든 파일 접근 권한"을 더 이상 언급하지 않음; 이미 패키징된 앱은 이 버전으로 다시 패키징해야 함
* `수정` Runtime Kit (AutoJs6 6.8.1 / 6642): 패키지 앱의 project.json에 포그라운드 서비스, 화면 캡처 또는 부팅 시 실행에 필요한 권한이 없을 때, "전경 서비스"를 켜면 바로 충돌하거나, 화면 캡처 권한을 허용한 뒤에야 실패하거나, 부팅 시 실행되지 않고 아무 안내도 없던 문제; 이제 패키징 시 이 권한들을 항상 유지하며, 없으면 바로 원인을 표시함; 이미 패키징된 앱은 이 버전으로 다시 패키징해야 함
* `수정` Runtime Kit (AutoJs6 6.8.1 / 6642): Android 11 이상에서 패키지 앱이 다른 앱을 볼 수 없어 app.launch / launchApp가 설치된 앱에 대해 false를 반환하던 문제, 그리고 같은 이름의 앱이 여러 개일 때 app.launchApp가 실행 진입점이 있는 앱을 실행하지 않던 문제; 이미 패키징된 앱은 이 버전으로 다시 패키징해야 함
* `수정` Runtime Kit (AutoJs6 6.8.1 / 6642): 패키지 앱의 접근성 서비스가 꺼져 있을 때 패키지 앱 자체가 아니라 AutoJs6를 선택하라고 안내하던 문제, 그리고 useFeatures를 읽지 않아 continuation을 사용할 수 없던 문제; 이미 패키징된 앱은 이 버전으로 다시 패키징해야 함
* `수정` 서명 단계에서 빌드를 취소하면 취소가 아니라 실패로 보고되고 로그에 ClosedByInterruptException 오류가 기록되는 문제; 이제 취소하면 서명을 즉시 중단하고 완성되지 않은 출력을 삭제한 뒤 취소로 보고하며, 바로 다시 빌드할 수 있음
* `개선` Runtime Kit (AutoJs6 6.8.1 / 6642): 패키지 앱이 AutoJs6만 사용하는 UI 코드, 리소스와 텍스트 (홈, 설정, 편집기, 플러그인 센터 등)를 더 이상 포함하지 않아 APK가 약 5 MiB 작아짐 (화면 언어별 텍스트도 이전의 절반 정도)
* `개선` Runtime Kit (AutoJs6 6.8.1 / 6642): 패키지 앱이 AutoJs6만 사용하는 컴패니언 팩, 파일 관리자, 플러그인 센터, 패키징 및 컴파일 코드와 관련 라이브러리, 그리고 Python, Lua, QuickJS, AutoJs4, Java 및 Kotlin Runtime 플러그인의 클라이언트 코드도 더 이상 포함하지 않아 APK가 약 5.6 MiB 더 작아짐 (화면 언어별 텍스트도 약 3분의 1 더 줄어듦); 이전 항목 및 컴파일러를 포함하지 않는 경우와 합치면 APK가 모두 약 16.5 MiB 작아짐; 스크립트가 이러한 기능이나 라이브러리를 사용하면 AutoJs6에서만 사용할 수 있다는 오류를 표시
* `개선` Runtime Kit (AutoJs6 6.8.1 / 6642): 패키지 앱이 app.launch 등으로 백그라운드에서 다른 앱을 열 때 경고에 없는 권한 ("다른 앱 위에 표시", MIUI / HyperOS의 "백그라운드에서 실행 중 팝업 창 표시")과 시스템 설정에서 허용하는 위치를 항목별로 표시함; SYSTEM_ALERT_WINDOW를 선언하지 않은 패키지 앱에는 빌드 화면에서 선택한 뒤 다시 빌드하도록 안내함
* `개선` 빌드 성공 시 무시된 유지할 언어 (템플릿에 없는 언어)와 런타임 DEX 컴파일 애드온이 없는 상황을 AutoJs6에 따로 알림; AutoJs6가 빌드 성공 대화 상자에서 현재 화면 언어로 안내함 (AutoJs6 6.8.1 이상 필요)
* `개선` 서명처럼 오래 걸리는 단계가 진행되는 동안 해당 단계의 경과 시간과 지금까지 기록한 크기를 5초마다 AutoJs6에 알림; AutoJs6가 진행 상황을 계속 표시하며 정상적으로 진행되는 동안에는 진행 없음 안내를 표시하지 않음 (AutoJs6 6.8.1 이상 필요)
* `개선` 플러그인 센터의 사용 설명을 시작하기, 주요 기능, 요구 사항, 자주 묻는 질문의 네 부분으로 다시 작성함
* `개선` autojs6.com으로 연결되던 링크를 GitHub 주소로 변경함 (해당 도메인은 2027년 3월에 만료됨)

# v1.2.27

###### 2026/11/03

* `수정` ABI별 플러그인 패키지가 매니페스트 meta-data SUPPORTED_ABIS에 모두 universal을 선언하던 문제, 이제 내장 Runtime Kit가 지원하는 ABI를 선언

# v1.2.26

###### 2026/10/22

* `기능` Runtime Kit (AutoJs6 6.8.0 / 5850): Node.js/Bun/Worker의 ai.agent 작업 제어와 이벤트, 등록된 스크립트의 컨텍스트와 결과, 패키징된 앱의 명시적 승인

##### 더 많은 릴리스 기록

* [CHANGELOG](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/assets/doc/CHANGELOG-ko.md)

******

### 라이선스

******

본 프로젝트는 Mozilla Public License 2.0 에 따라 공개되며, 해당 조건에 따른 사용, 수정, 배포가 가능합니다.

- [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE)

******

### 리소스 구조

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` 은 현지화된 플러그인 이름, 설명, 대체 안내를 제공합니다; `plugin_instruction.md` 는 호스트에 표시되는 사용 안내를 제공합니다. README 와 CHANGELOG 는 `.python/generate_markdown.py` 가 JSON 소스에서 생성합니다; 문서를 수정할 때는 생성물이 아니라 JSON 을 편집한 뒤 스크립트를 다시 실행하세요.

******

### 관련 링크

******

- AutoJs6 메인 프로젝트: https://github.com/SuperMonster003/AutoJs6
- AutoJs6 문서: https://supermonster003.github.io/AutoJs6-Documentation


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/docs/16kb.md)
