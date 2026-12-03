<!--suppress HtmlDeprecatedAttribute, HttpUrlsUsage -->

<div align="center">
  <p>
    <picture>
      <img src="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/res/mipmap/ic_launcher.png?raw=true" alt="autojs6-plugin-apk-builder-template-ic-launcher" border="0" width="128" />
    </picture>
  </p>

  <p>Plugin de modèle pour la fonction "Empaqueter l'application" d'AutoJs6</p>

  <p>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases"><img alt="GitHub release (latest by date)" src="https://img.shields.io/github/v/release/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?label=Release"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues"><img alt="GitHub closed issues" src="https://img.shields.io/github/issues/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=A24232&label=Issues"/></a>
    <a href="https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE"><img alt="GitHub License" src="https://img.shields.io/github/license/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template?color=534BAE&label=License"/></a>
  </p>
</div>

******

### Langues

******

Le README.md actuel prend en charge les langues suivantes:

- [简体中文 [zh-Hans]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hans.md)
- [繁體中文 (香港) [zh-Hant-HK]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-HK.md)
- [繁體中文 (台灣) [zh-Hant-TW]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-zh-Hant-TW.md)
- [English [en]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-en.md)
- Français [fr] # actuel
- [Español [es]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-es.md)
- [日本語 [ja]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ja.md)
- [한국어 [ko]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ko.md)
- [Русский [ru]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ru.md)
- [العربية [ar]](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/.readme/README-ar.md)

******

### Introduction

******

La fonction "Empaqueter l'application" d'AutoJs6 transforme un script ou un projet en APK autonome. Pour alléger l'application principale, le modèle volumineux et tout le cœur d'empaquetage résident dans ce plugin.

Le plugin n'a ni icône ni interface. AutoJs6 le découvre et le valide, prépare une requête bornée et affiche la progression. Le plugin décompresse son propre modèle, écrit le projet et les ressources, modifie Manifest/resources, choisit les ABI, gère la signature et renvoie un APK candidat. AutoJs6 vérifie indépendamment ce résultat avant de le publier.

Tout s'exécute sur le même appareil Android via Binder et des descripteurs de fichier. Le code source du projet n'est envoyé ni sur le réseau ni vers un service de build cloud.

******

### Fonctionnement

******

Lors de l'empaquetage, AutoJs6 et le plugin coopèrent ainsi :

1. Admission : AutoJs6 vérifie signature officielle, activation, intervalle d'hôte, ABI, capacité formelle, protocole et exécution sur l'appareil
2. Préparation : AutoJs6 crée des entrées bornées projet/bibliothèques/keystore et fixe l'identité attendue du package et du signataire
3. Build du plugin : il valide la requête, ouvre son modèle Runtime Kit, écrit le projet, modifie Manifest/resources, élague les ABI et signe
4. Résultat : il renvoie l'APK candidat par descripteur en lecture seule et nettoie son espace privé
5. Publication : AutoJs6 revérifie taille, SHA-256, structure, signature, signataire, package et version, puis remplace atomiquement la cible

******

### Fonctions

******

- Possède tout le cœur d'empaquetage sur l'appareil : modèle, projet/ressources, Manifest et resources.arsc, ABI, keystores et signature.
- Maintient AutoJs6 léger : l'hôte fournit UI, admission de confiance/compatibilité, préparation, annulation/progression et validation indépendante, pas un second builder.
- S'exécute entièrement sur le même appareil via Binder/AIDL et ParcelFileDescriptor ; aucun projet n'est envoyé sur Internet ou dans le cloud.
- Associe chaque build du plugin à un Runtime Kit AutoJs6 validé et prend en charge des intervalles fermés de correctifs vérifiés.
- Fournit les variantes universal, arm64-v8a, armeabi-v7a, x86_64 et x86 avec sélection ABI précise et repli universal.
- Inclut un keystore par défaut et la création/vérification BKS/JKS gérée par le plugin, tout en acceptant les keystores personnalisés.
- Métadonnées, instructions, README et CHANGELOG couvrent 10 langues.

******

### Démarrage Rapide

******

- **Comment installer**: Installez de préférence depuis le Centre de plugins AutoJs6 : les versions hôtes compatibles lisent la matrice de compatibilité et sélectionnent automatiquement la version appariée du plugin ainsi que l'artefact ABI exact de l'appareil, avec repli sur universal. Pour une installation manuelle, téléchargez l'APK depuis [Releases](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/releases) et repérez l'hôte apparié grâce au tag portant le nom d'AutoJs6 ou au suffixe autojs6- de la version du plugin (par ex. le plugin v1.0.0+autojs6-6.8.0-alpha5 va avec AutoJs6 v6.8.0 Alpha5). Si le Centre de plugins sélectionne une version inférieure à celle installée, suivez son guide de désinstallation puis réinstallation, car Android ne permet pas une installation en rétrogradation par-dessus l'application.
- **Comment utiliser**: Aucune étape supplémentaire. Utilisez la fonction "Empaqueter l'application" dans AutoJs6 comme d'habitude ; le processus d'empaquetage découvre le plugin et utilise automatiquement son modèle intégré.
- **Comment vérifier que ça marche**: Sans le plugin (ou avec une version divergente), l'entrée d'empaquetage d'AutoJs6 vous invite à l'installer ou à l'activer ; une fois la version correspondante installée, l'invite disparaît, signe que le plugin est reconnu. Le plugin n'a ni icône ni interface : il est normal de ne pas le trouver sur l'écran d'accueil.
- **Où regarder en cas d'échec**: En cas d'avertissement de compatibilité, utilisez le build sélectionné par le Centre de plugins selon la matrice de compatibilité, ou vérifiez que l'hôte actuel appartient à l'intervalle déclaré du plugin ; si une incompatibilité bloque l'empaquetage, installez le build correspondant dans la matrice ; en cas d'erreur de vérification ou de modèle corrompu, réinstallez le plugin depuis une source officielle ; pour le reste, ouvrez un [ticket](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/issues) avec les journaux AutoJs6 et les étapes de reproduction.

******

### Limites

******

Pour éviter tout malentendu, les points suivants sont explicitement hors du périmètre de ce plugin:

- Le plugin ne fonctionne pas seul : il n'a ni icône ni interface et doit être appelé par un AutoJs6 compatible.
- Le build sur l'appareil n'est pas un build cloud : ce protocole n'envoie pas le code du projet.
- AutoJs6 ne conserve pas un second cœur d'empaquetage dans son processus. Plugin absent, désactivé, non fiable, incompatible ou en échec : la requête s'arrête et l'ancien résultat est conservé.
- Le dépôt AutoJs6 génère toujours le Runtime Kit ; le plugin le vérifie, l'empaquette, le distribue et l'utilise sans inventer seul un modèle de runtime.
- L'ancienne capacité de "construction distante" reste désactivée pour les hôtes historiques. Ce nom désignait un autre processus local, pas un service Internet, et reste distinct de la capacité formelle.

******

### FAQ

******

**Q : Comment le Centre de plugins choisit-il un build ?**

R : Les versions compatibles d'AutoJs6 interrogent compat-matrix.json avec leur propre versionCode, sélectionnent le build ayant le pluginVersionCode le plus élevé dans l'intervalle compatible, puis privilégient l'ABI exact de l'appareil avec repli sur universal. Une entrée ne peut couvrir un intervalle de correctifs vérifié que si allowPatchVersionMismatch=true est explicite: l'hôte exact de construction empaquette sans avertissement, un autre hôte dans l'intervalle réutilise le même build avec un avertissement et un hôte hors intervalle ne peut pas l'utiliser. Si aucune entrée de la matrice n'est exploitable, le canal Release/tag existant reste utilisé. Si la version appariée du plugin est inférieure à celle installée, le Centre de plugins demande de désinstaller d'abord, puis d'installer le build apparié, car Android ne peut pas effectuer une rétrogradation sur place.

**Q : Pourquoi le plugin doit-il correspondre à AutoJs6 ?**

R : Le runtime du modèle doit correspondre à l'API hôte. Le Centre de plugins choisit le build compatible le plus récent et le meilleur ABI ; un hôte hors intervalle est bloqué.

**Q : Le plugin n'apparaît pas dans le lanceur. L'installation a-t-elle échoué ?**

R : Non. Il n'a volontairement ni icône ni interface et ne fonctionne que comme service AutoJs6. Vérifiez-le dans Paramètres > Applications.

**Q : Mon projet est-il envoyé à un serveur distant ?**

R : Non. Hôte et plugin communiquent entre deux processus du même appareil Android. Les anciens noms parlent de "construction distante" parce que Binder traverse une frontière de processus ; le mode formel est `on-device-plugin`.

**Q : Que se passe-t-il si le plugin échoue ?**

R : AutoJs6 arrête la requête, affiche une erreur exploitable et conserve tout APK existant ; il ne bascule pas silencieusement vers un second builder hôte.

******

### Référence Technique

******

Les sections ci-dessous s'adressent aux développeurs et intégrateurs ; elles ne sont généralement pas nécessaires pour simplement utiliser le plugin.

#### Runtime Kit

Le Runtime Kit est construit par le dépôt principal AutoJs6 et constitue la seule source de vérité pour le modèle d'application autonome. Ce plugin ne fait que vérifier et empaqueter cet artefact ; il ne génère pas `template.apk`. Un Runtime Kit complet contient généralement ces fichiers:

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

#### Identifiants De Découverte

L'hôte découvre et lie ce plugin via les identifiants suivants:

```text
Plugin ID:  autojs6-apk-builder-template
Engine:     apk-builder-template
Variant:    inrt-universal
Actions:    org.autojs.plugin.INFO / org.autojs.plugin.APK_BUILDER
Template:   org.autojs.autojs6.inrt
```

#### Construction Locale

Générez d'abord un Runtime Kit depuis le dépôt principal AutoJs6:

```powershell
.\gradlew.bat --console=plain :app:generateRuntimeKit
```

Construisez ensuite ce dépôt avec le répertoire Runtime Kit généré:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease `
  -Pautojs.apkBuilder.templatePlugin.runtimeKitDir=<runtime-kit-dir>
```

Vous pouvez aussi télécharger un `autojs6-runtime-kit-*.zip` depuis [AutoJs6-Runtime-Kits Releases](https://github.com/SuperMonster003/AutoJs6-Runtime-Kits/releases), l'extraire dans `runtime-kit/` et construire directement:

```powershell
.\gradlew.bat --console=plain :app:assembleRelease
```

#### Flux De Publication

Le flux de publication de production attendu est:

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

#### Signature

Les versions de production du plugin doivent être signées avec la clé de signature de plugin AutoJs6 approuvée. Les publications GitHub Actions requièrent ces secrets de dépôt:

```text
SIGNING_KEY_BASE64
SIGNING_KEY_STORE_PASSWORD
SIGNING_KEY_ALIAS
SIGNING_KEY_PASSWORD
SIGNING_CERT_SHA256
```

Les constructions locales de publication prennent toujours en charge le fichier racine ignoré `sign.properties`:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

******

### Feuille De Route

******

ROADMAP.md consigne sous forme de liste vérifiable le build formel géré par le plugin, les candidats, la livraison par ABI, la compatibilité, les preuves de sécurité et l'assurance après GA. Les capacités ci-dessus et les éléments cochés de ROADMAP reflètent l'existant ; les éléments non cochés, tels que l'assurance après GA, n'ont pas été implémentés.

- [Voir ROADMAP.md](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/ROADMAP.md)

******

### Historique Des Versions

******

# v1.3.0

###### 2026/12/03

* `Note` Runtime Kit (AutoJs6 6.8.1 / 6642): Les applications empaquetées avec cette version ne contiennent plus les fonctions réservées à AutoJs6; les modules qui nécessitent un plugin, comme camera, gallery et terminal, ne sont pas disponibles dans les applications empaquetées et leurs appels échouent avec PACKAGED_APP_UNAVAILABLE
* `Fonctionnalité` Les applications empaquetées peuvent ne garder que certaines langues : l'option des langues conservées de la page de génération (champ locales de la configuration du projet) retire les textes d'interface et les fichiers des autres langues, la liste des langues de l'application du système n'affiche que les langues conservées et l'APK est plus léger ; les ressources par défaut et l'anglais sont toujours conservés, et toutes les langues le sont si rien n'est défini
* `Fonctionnalité` Les applications empaquetées peuvent ne pas déclarer le service d'accessibilité ou le service d'écoute des notifications : les options correspondantes de la page de génération (champs accessibilityService / notificationListenerService de la configuration du projet) retirent ces déclarations, et l'application n'apparaît plus dans la liste des services d'accessibilité ni dans celle de l'accès aux notifications du système ; les deux sont déclarés si rien n'est défini
* `Fonctionnalité` Les applications empaquetées peuvent inclure la compilation DEX à l'exécution : lorsque l'option Compilation DEX à l'exécution de la page de génération est cochée (Runtime DEX Compilation dans le champ libs de la configuration du projet), le compilateur R8 (D8) fourni avec le Runtime Kit est ajouté, et l'application peut convertir en dex puis charger des jar de fichiers class à l'exécution (par exemple runtime.loadJar) ; sinon elle ne contient pas de compilateur et l'APK est plus léger d'environ 6 Mio (nécessite une version associée à AutoJs6 6.8.1 ou ultérieur)
* `Correctif` Runtime Kit (AutoJs6 6.8.1 / 6642): Les applications empaquetées avec "Le démarrage nécessite un accès au stockage partagé" activé (requiresSharedStorage dans launchConfig de project.json) plantaient dès l'apparition de la boîte de dialogue d'accès au stockage, lorsque l'accès n'était pas encore accordé et que l'écran de démarrage s'affichait au lancement ; sous Android 10 et versions antérieures, la boîte de dialogue ne mentionne plus "L'accès à tous les fichiers", absent de ces versions ; les applications déjà empaquetées doivent être empaquetées à nouveau avec cette version
* `Correctif` Runtime Kit (AutoJs6 6.8.1 / 6642): Lorsque le project.json d'une application empaquetée n'incluait pas les autorisations requises par le service d'avant-plan, la capture d'écran ou le lancement au démarrage, l'activation de "Service d'avant-plan" provoquait un plantage, la capture d'écran n'échouait qu'après l'acceptation de l'autorisation, ou l'application ne se lançait pas au démarrage sans aucune indication; ces autorisations sont désormais toujours conservées lors de l'empaquetage, et leur absence est expliquée directement; les applications déjà empaquetées doivent être empaquetées à nouveau avec cette version
* `Correctif` Runtime Kit (AutoJs6 6.8.1 / 6642): Les applications empaquetées ne voyaient pas les autres applications sous Android 11 et versions ultérieures, et app.launch / launchApp renvoyaient false pour des applications installées; de plus, app.launchApp ne lançait pas celle qui a un point d'entrée de lancement lorsque plusieurs applications portent le même nom; les applications déjà empaquetées doivent être empaquetées à nouveau avec cette version
* `Correctif` Runtime Kit (AutoJs6 6.8.1 / 6642): Lorsque le service d'accessibilité d'une application empaquetée était désactivé, l'invite demandait de choisir AutoJs6 au lieu de l'application empaquetée elle-même, et les applications empaquetées ne lisaient pas useFeatures et ne pouvaient donc pas utiliser continuation; les applications déjà empaquetées doivent être empaquetées à nouveau avec cette version
* `Correctif` Annuler une génération pendant l'étape de signature consignait une erreur ClosedByInterruptException et signalait la génération comme un échec au lieu d'une annulation; l'annulation interrompt désormais immédiatement la signature, supprime la sortie inachevée et signale la génération comme annulée, et l'application peut être générée de nouveau tout de suite
* `Amélioration` Runtime Kit (AutoJs6 6.8.1 / 6642): Les applications empaquetées ne contiennent plus le code, les ressources et les textes d'interface réservés à AutoJs6 (accueil, paramètres, éditeur, centre des plugins, etc.), et l'APK est plus léger d'environ 5 Mio, les textes de chaque langue de l'interface occupant aussi environ moitié moins qu'avant
* `Amélioration` Runtime Kit (AutoJs6 6.8.1 / 6642): Les applications empaquetées ne contiennent plus non plus les packs compagnons, le gestionnaire de fichiers, le centre des plugins ni le code d'empaquetage et de compilation réservés à AutoJs6, ni les bibliothèques associées, ni le code client des plugins Python, Lua, QuickJS, AutoJs4, Java et Kotlin Runtime, et l'APK est encore plus léger d'environ 5,6 Mio, les textes de chaque langue de l'interface occupant encore environ un tiers de moins ; avec l'entrée précédente et sans le compilateur DEX, l'APK est au total plus léger d'environ 16,5 Mio ; lorsqu'un script utilise ces fonctions ou bibliothèques, l'erreur indique qu'elles ne sont disponibles que dans AutoJs6
* `Amélioration` Runtime Kit (AutoJs6 6.8.1 / 6642): Lorsqu'une application empaquetée ouvre une autre application depuis l'arrière-plan avec app.launch ou une méthode semblable, l'avertissement indique chaque autorisation manquante ("afficher par-dessus d'autres applications", et "Afficher les fenêtres pop-up lors de l'exécution en arrière-plan" sur MIUI / HyperOS) et où l'accorder dans les paramètres système; une application empaquetée qui ne déclare pas SYSTEM_ALERT_WINDOW est invitée à la cocher dans la page de génération puis à générer de nouveau
* `Amélioration` Lors d'une génération réussie, les langues conservées ignorées (langues que le modèle ne fournit pas) et l'absence du module complémentaire de compilation DEX à l'exécution sont signalées séparément à AutoJs6, qui les indique dans la boîte de dialogue de réussite dans la langue de l'interface (nécessite AutoJs6 6.8.1 ou ultérieur)
* `Amélioration` Pendant les étapes longues comme la signature, le temps écoulé dans l'étape et la taille déjà écrite sont signalés à AutoJs6 toutes les 5 secondes, qui affiche ainsi la progression en continu et n'affiche plus d'avertissement d'absence de progression tant que l'étape se déroule normalement (nécessite AutoJs6 6.8.1 ou ultérieur)
* `Amélioration` Réécriture des instructions affichées dans le Centre des plugins en quatre parties: prise en main, fonctionnalités principales, prérequis et questions fréquentes
* `Amélioration` Remplacement des liens vers autojs6.com par leurs adresses GitHub (ce domaine expire en mars 2027)

# v1.2.27

###### 2026/11/03

* `Correctif` Chaque paquet de plugin propre à une ABI déclarait universal dans la meta-data de manifeste SUPPORTED_ABIS ; il déclare désormais les ABI prises en charge par son Runtime Kit intégré

# v1.2.26

###### 2026/10/22

* `Fonctionnalité` Runtime Kit (AutoJs6 6.8.0 / 5850): Contrôle des tâches ai.agent, événements et contexte/résultats des scripts enregistrés pour Node.js, Bun et Workers, avec autorisation explicite des applications empaquetées

##### Pour plus d'historique

* [CHANGELOG](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/app/src/main/assets/doc/CHANGELOG-fr.md)

******

### Licence

******

Ce projet est publié sous la Mozilla Public License 2.0, qui permet l'utilisation, la modification et la distribution selon ses termes.

- [Mozilla Public License 2.0](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/LICENSE)

******

### Structure Des Ressources

******

```text
.readme/lang_*.json
.changelog/lang_*.json
.python/generate_markdown.py
app/src/main/res/values-*/strings.xml
app/src/main/res/raw-*/plugin_instruction.md
app/src/main/assets/doc/CHANGELOG-*.md
```

`strings.xml` contient les noms, descriptions et instructions de secours localisés du plugin ; `plugin_instruction.md` contient les instructions affichées par l'hôte. Les fichiers README et CHANGELOG sont générés depuis les sources JSON par `.python/generate_markdown.py` ; pour modifier la documentation, éditez les JSON puis relancez le script au lieu de modifier les fichiers générés.

******

### Liens

******

- Projet principal AutoJs6: https://github.com/SuperMonster003/AutoJs6
- Documentation AutoJs6: https://supermonster003.github.io/AutoJs6-Documentation


[16 KB page alignment and build verification](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template/blob/master/docs/16kb.md)
