# CLAUDE.md — hôte iOS

Périmètre : l'hôte iOS (`iosApp/`) — projet Xcode, app SwiftUI, `Info.plist`, assets, réglages de
build. Ne couvre ni les écrans (dans `shared`, voir [../docs/INDEX.md](../docs/INDEX.md)), ni le code
natif iOS des écrans (dans `shared/src/iosMain`, voir
[../docs/KMP/03_CODE_PLATEFORME.md](../docs/KMP/03_CODE_PLATEFORME.md)).

## Règles

- **Le projet Xcode est généré par XcodeGen.** Seul `project.yml` s'édite, puis
  `xcodegen generate` se lance depuis `iosApp/`. Le `.pbxproj` ne se modifie jamais à la main ni par
  l'interface de Xcode : il serait écrasé à la génération suivante. Le projet généré est commité,
  pour s'ouvrir directement, et régénéré dans le commit qui change `project.yml`.
- **Aucun écran en SwiftUI** ([ADR-0002](../docs/adr/0002-ui-commune-en-compose-multiplatform.md)).
  L'app ne fait que démarrer Koin (`KoinInitializerKt.doInitKoin()`) et afficher
  `MainViewControllerKt.MainViewController()`. Du Swift ne s'ajoute que pour une API inaccessible
  depuis Kotlin, fournie à `shared` au démarrage derrière une interface commune, et pour les tests
  d'interface (XCUITest n'existe qu'en Swift).
- **Tests d'interface** : la cible `iosAppUITests` (XCUITest) pilote l'app sur le simulateur, voir
  [../docs/Common/03_TESTS.md](../docs/Common/03_TESTS.md). Le simulateur n'a pas de caméra : un build
  Debug y lit le code donné dans la variable d'environnement `SCANNY_SIMULATED_CODE` (et son format
  dans `SCANNY_SIMULATED_FORMAT`, `QR_CODE` par défaut) comme si la caméra le voyait, une fois par
  lancement. Pour un scan multiple, `SCANNY_SIMULATED_CODES` donne plusieurs codes séparés par le
  séparateur d'enregistrements (U+001E), lus l'un après l'autre (chacun plusieurs fois, comme le fait
  une caméra, et comme l'attend le scan multiple), et `SCANNY_SIMULATED_DELAY_MS`
  retarde la première lecture (une seconde par défaut), le temps d'activer le mode. Les tests les
  passent par `launchEnvironment` ; à la main :
  `SIMCTL_CHILD_SCANNY_SIMULATED_CODE='https://scanny.app' xcrun simctl launch booted fr.skyle.scanny`.
  Un build Release ne la lit jamais.
  Le schéma marque la cible `parallelizable` : Xcode répartit les classes de test sur des clones du
  simulateur. Sans ce réglage, l'option `-parallel-testing-enabled` de la ligne de commande ne suffit
  pas toujours : il lui est arrivé de tout lancer sur un seul clone.
- La phase de build « Compile Kotlin Framework » lance
  `./gradlew :shared:embedAndSignAppleFrameworkForXcode` : elle construit le framework statique
  `Shared` et copie les Compose Resources dans le bundle (`compose-resources/`). Elle a besoin de
  `ENABLE_USER_SCRIPT_SANDBOXING = NO`.
- `MARKETING_VERSION` et `CURRENT_PROJECT_VERSION` de `project.yml` suivent `versionName` et
  `versionCode` de `androidApp`.
- Cible minimale : **iOS 18.5**. Elle tourne sur les mêmes iPhone que les iOS 17 et 18 (XS/XR de 2018
  et plus récents). En dessous, l'éditeur de liens avertit qu'un objet embarqué par Compose
  Multiplatform (les données ICU de son moteur graphique) est compilé pour iOS 18.5.
- iPhone seulement, en portrait, comme l'app Android.
- **Signature** : aucune équipe Apple dans le dépôt. Le simulateur signe localement, sans équipe.
  Pour un iPhone, l'équipe (`DEVELOPMENT_TEAM = ...`, un Apple ID gratuit suffit) se déclare dans
  `Configuration/Local.xcconfig`, ignoré par git, inclus par `Configuration/Scanny.xcconfig`.
- **Crashlytics** : Firebase vient par Swift Package Manager (`packages` de `project.yml`), le seul
  produit `FirebaseCrashlytics`. La phase « Copy the Firebase file » copie
  `private/firebase/GoogleService-Info.plist` dans l'app s'il existe ; `iOSApp` ne démarre Firebase,
  puis `startCrashReporting()`, que s'il y est. La phase « Upload the symbols to Crashlytics » envoie
  le dSYM d'un build release.
- Toute API qui demande une autorisation déclare sa clé d'usage dans `iosApp/Info.plist`, traduite
  dans chaque langue de l'app (`<langue>.lproj/InfoPlist.strings`). Son texte dit à quoi sert l'accès
  **et en donne un exemple concret** : l'App Review refuse un texte vague comme « pour scanner les
  codes » (règle 5.1.1(ii)).
  `CADisableMinimumFrameDurationOnPhone` reste à `true` : Compose Multiplatform s'arrête sans elle.

## Commandes

```bash
cd iosApp && xcodegen generate     # après toute modification de project.yml
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 17' build   # depuis la racine du dépôt
xcodebuild test -project iosApp/iosApp.xcodeproj -scheme iosApp \
  -destination 'platform=iOS Simulator,name=iPhone 17' -parallel-testing-worker-count 3 \
  -resultBundlePath /tmp/scanny-ui.xcresult    # ajouter OS=… à la destination si deux simulateurs portent ce nom
xcrun xcresulttool export attachments --path /tmp/scanny-ui.xcresult \
  --output-path /tmp/scanny-ui        # captures d'écran gardées par les tests (manifest.json)
```