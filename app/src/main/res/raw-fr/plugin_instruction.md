APK Builder Template fournit le modèle d'application autonome et le cœur d'empaquetage de "Construire un APK" dans AutoJs6, qui transforme un script ou un projet en APK fonctionnant sans AutoJs6. Le plugin n'a ni icône ni interface; AutoJs6 l'appelle automatiquement pendant l'empaquetage, tout se déroule sur l'appareil et aucune source du projet n'est envoyée.

### Prise en main

1. Vérifiez que ce plugin est activé dans le Centre des plugins d'AutoJs6.
2. Dans le gestionnaire de fichiers d'AutoJs6, ouvrez le menu d'un script ou d'un projet et choisissez "Construire un APK"; le menu de l'éditeur propose le même élément.
3. Renseignez les informations de l'application et lancez l'empaquetage; AutoJs6 appelle automatiquement ce plugin pour produire l'APK.

### Fonctionnalités principales

- **Appariement des versions**: chaque build du plugin correspond à une version d'AutoJs6, indiquée par le suffixe à la fin du nom de version (par exemple `+autojs6-6.8.0`); le Centre des plugins choisit le build adapté à l'AutoJs6 actuel et à l'architecture de l'appareil.
- **Signature**: un keystore par défaut est intégré, et un keystore personnalisé peut être utilisé lors de l'empaquetage.
- **Empaquetage sur l'appareil**: l'empaquetage se fait sur le même appareil; AutoJs6 vérifie l'APK produit par le plugin avant de l'enregistrer et conserve la sortie précédente en cas d'échec.
- **Options d'allègement**: avec AutoJs6 6.8.1 ou ultérieur, la page de génération permet de ne garder que certaines langues, de ne pas déclarer le service d'accessibilité ou le service d'écoute des notifications, et d'inclure au besoin la compilation DEX à l'exécution (nécessaire quand l'application empaquetée convertit en dex des jar de fichiers class à l'exécution; les jar du projet sont convertis lors de l'empaquetage et se chargent sans elle).

### Prérequis

- Android 7.0 ou version ultérieure, AutoJs6 6.8.0 ou version ultérieure.
- La version d'AutoJs6 doit correspondre au build du plugin: dans la plage compatible sans correspondance exacte, un avertissement s'affiche; hors de la plage, l'empaquetage est impossible.

### Questions fréquentes

**Cas où "Le modèle APK Builder est indisponible" s'affiche**

Ce message apparaît lorsque ce plugin n'est pas installé, est désactivé ou ne correspond pas à l'AutoJs6 actuel. Appuyez sur "Centre des plugins" dans la boîte de dialogue, installez ou activez le build correspondant à l'AutoJs6 actuel, puis réessayez.

**Raisons d'un avertissement de version avant l'empaquetage**

Le build du plugin vise une autre version d'AutoJs6, mais la version actuelle se trouve dans sa plage compatible déclarée. Appuyez sur "Continuer avec le modèle du plugin" pour poursuivre, même si l'application générée risque de ne pas fonctionner correctement; après la mise à jour vers le build correspondant dans le Centre des plugins, l'avertissement disparaît.

**Raisons pour lesquelles le Centre des plugins demande de désinstaller avant d'installer**

Lorsque le build correspondant à l'AutoJs6 actuel a une version inférieure à celle installée (par exemple après un retour à une version antérieure d'AutoJs6), Android n'autorise pas l'installation d'une version inférieure par-dessus; désinstallez d'abord ce plugin, puis installez-le.

**Raisons de l'absence d'icône sur l'écran d'accueil**

Le plugin n'a pas d'entrée propre et n'est appelé par AutoJs6 que pendant l'empaquetage. Son installation peut être vérifiée dans la liste des applications des paramètres du système.

Les paramètres d'empaquetage d'un projet sont décrits dans [Documentation AutoJs6 > Configuration du projet](https://supermonster003.github.io/AutoJs6-Documentation/#/projectConfig); les autres informations se trouvent sur la [page du projet](https://github.com/SuperMonster003/AutoJs6-Plugin-APK-Builder-Template).
