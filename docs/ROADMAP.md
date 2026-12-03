# Feuille de route — Scanny v2 (KMP/CMP)

Point de départ (2026-11-20) : `develop` ne contient qu'un squelette Android (Hilt, Navigation 3,
écran Scan en cours avec CameraX). La v1 publiée sur Android sert de référence fonctionnelle : son
code est au commit `c38ffc5`.

Chaque lot est livré par une pull request vers `develop` (voir la section Git de `CLAUDE.md`). Un
élément se coche dans le commit qui le termine.

## Parité avec la v1 (minimum)

### Scan

- [x] Aperçu caméra plein écran, détection de tous les formats de `BarcodeFormat` *(détection en
      direct vérifiée sur un Galaxy S21 FE ; iOS à vérifier sur iPhone)*
- [x] Lampe torche *(à vérifier sur appareil)*
- [x] Détection dans une image de la galerie, avec un message si aucun code n'est trouvé *(iOS à
      vérifier sur iPhone)*
- [x] Écran de permission refusée, avec un accès aux réglages de l'app
- [x] Vibration après un scan (réglage) *(testée, non observée)*
- [x] Ouverture automatique du contenu après un scan (réglage) : lien, e-mail, SMS, contact,
      réseau Wi-Fi, téléphone, position, marque-page, clé à usage unique, paiement Bitcoin, MMS *(lien
      observé sur le simulateur iOS)*
- [x] Détection en pause tant qu'un résultat est affiché *(testée)*

### Détail d'un scan

- [x] Type (icône et libellé) et format du code
- [x] Contenu formaté et contenu brut (le brut selon le réglage), chaque partie copiable, le code
      partageable (sa valeur brute)
- [x] Action selon le type : URL → ouvrir ; email → écrire le mail ; SMS, MMS → écrire le message ;
      WiFi → rejoindre le réseau (Android : l'écran du système à partir d'Android 11, les réglages
      Wi-Fi et le mot de passe copié sinon, avec un message dans tous les cas ; iOS plus tard) ; contact →
      l'ajouter aux contacts ; téléphone → appeler ; position → voir sur la carte ; marque-page →
      ouvrir le lien ; clé à usage unique → l'ajouter à l'authentificateur ; Bitcoin → ouvrir le
      portefeuille ; événement → l'ajouter au calendrier

### Réglages, Feedback, À propos

- [x] Réglages : vibration après un scan, ouverture automatique des liens, affichage du contenu
      brut
- [x] Liens : Feedback, noter l'app (Android ; iOS une fois l'app sur l'App Store), politique de
      confidentialité, site d'Openium, version et build
- [x] Feedback : choix d'un sujet (scan, détection du type, autre ; étendu en 2.1.0) et message,
  envoyés par mail
- [x] À propos : version, auteur, lien GitHub, description, dans l'en-tête et les liens des réglages
      (l'écran À propos de la v1 n'existe plus)

## Nouveautés

- [x] Zoom (pincement) et mise au point (appui) *(vérifiés sur un Galaxy S21 FE et un iPhone 14 Pro,
      macro comprise)* ; le niveau de zoom affiché dans le cadre, qui revient à 1× d'une touche
- [x] Historique des scans : liste, détail, suppression ; l'enregistrer ou non, ignorer les doublons
      consécutifs, durée de conservation (30 jours par défaut, ou toujours)
- [x] Scan multiple : un mode qu'on active, on passe autant de codes qu'on veut devant la caméra, on
      termine, et la liste dédoublonnée des codes trouvés s'affiche et s'enregistre comme un groupe
- [x] Bip après un scan et copie du code après un scan (réglages) *(bip testé, non entendu)*
- [x] Création de QR codes : texte, URL, email, SMS, WiFi *(et contact, codes-barres)*
- [x] Personnalisation d'un QR code : couleurs, logo au centre, formes
- [x] Modifier un code scanné : reprendre son contenu, le modifier, le personnaliser et générer le
      nouveau QR code
- [x] Partager et enregistrer un QR code créé *(enregistrer : Android 10 et plus)*
- [x] Historique des créations
- [ ] Favori et annotation d'une capture, scan simple ou groupe entier *(pas urgent)*
- Nouveaux types de contenu, chacun lu, affiché avec son action, et créé :
  - [x] Téléphone (`tel:`), position (`geo:`), marque-page (`MEBKM:`)
  - [x] Mot de passe à usage unique (`otpauth://`, chacun de ses paramètres à la création), Bitcoin
        (`bitcoin:`)
  - [x] MMS, et le format MeCard pour un contact créé
  - [x] Événement (`VEVENT`), ajouté au calendrier
- [x] Chaque champ de la spec de chaque contenu à la création, les obligatoires marqués d'un
      astérisque : la clé à usage unique, l'e-mail (plusieurs destinataires, copie, copie cachée), la
      position (altitude, incertitude), le contact (vCard et MeCard complets) et le Wi-Fi (modes sans
      repli, SAE, SAE-PK et Enhanced Open de la spécification WPA3, réseaux d'entreprise)
- [x] Création de Data Matrix, Aztec et PDF417, l'éditeur partagé entre QR code, code 2D et
      code-barres *(Data Matrix et Aztec : latin-1 seulement, encodeurs corrigés, voir ADR-0004)*
- [x] Un éditeur plus lisible : une barre fixée en bas avec le code en miniature et le bouton, les
      champs en cartes titrées, les plus rares repliés, un exemple sous la valeur d'un code-barres,
      les valeurs des exemples de la FAQ en police à chasse fixe
- Version 2.1.0 (décidée le 2026-12-02) :
  - [x] Créer un code depuis le presse-papiers : le texte copié prend le type que le parseur lui
        reconnaît, sinon il devient un texte *(bouton « Coller » de l'éditeur, le collage annulable)*
  - [x] Un logo qui n'est pas carré, centré dans sa marge blanche et sans être déformé
  - [x] Plus d'objets pour un avis : la création, le style d'un code, le partage, l'historique,
        l'apparence de l'app, la traduction, un bug, une idée *(les étiquettes déjà en place gardées)*
  - [x] « Me soutenir » dans les réglages, vers la page Buy Me a Coffee de l'auteur *(Android seulement :
        App Review refuse un pourboire hors de l'achat intégré)*
- Version future, nouveaux types de contenu, lus puis créés (décidé le 2026-11-23, pour plus tard) :
  - paiements : virement SEPA (EPC QR, `BCD…`, le plus utile en France), QR-facture suisse (`SPC…`),
    Pix, UPI (`upi://pay`) et les QR marchands EMVCo, autres cryptomonnaies (`ethereum:`, Litecoin,
    Bitcoin Cash, Monero), factures Lightning, et le BIP 321 qui remplace le BIP 21 ;
  - produits et documents : contenu GS1 des Data Matrix (GTIN, lot, péremption, série) et GS1 Digital
    Link, carte d'embarquement (IATA BCBP), permis de conduire américain (AAMVA) ;
  - appareils : Wi-Fi Easy Connect (`DPP:`), appairage Matter (`MT:`) et HomeKit (`X-HM://`), passkeys
    (`FIDO:/`) ;
  - agenda et contacts : tâche (`VTODO`), ancienne carte de visite (`BIZCARD:`).
- Pistes, non engagées : avis et mise à jour depuis l'app ; un logo en SVG, retiré de la 2.1.0 le
  2026-12-03 (Compose ne lit le SVG que sur iOS, Android demanderait une bibliothèque, et le
  sélecteur de photos des deux systèmes ne montre pas les SVG).

## Lots techniques

Dans l'ordre. Chaque lot laisse l'app compilable sur les deux plateformes.

1. **Fondation**
   - [x] Modules `androidApp` (renommage de `app`), `shared`, `designSystem`, `domain`, `data`
   - [x] Koin à la place de Hilt, Kermit pour les logs (Crashlytics derrière sur Android)
   - [x] Compose Resources (polices Lato), `ScannyApp` commune affichée par `MainActivity`
   - [x] Navigation 3 multiplateforme (`Route`, `RootNavDisplay`)
   - [x] `compose-stability.conf` à la racine, branché sur les modules Compose
   - Les textes de la v1 (anglais et français) ne sont pas repris en bloc : chacun revient avec son
     écran, sa clé renommée selon la convention. Ils se retrouvent dans `app/src/main/res/` au
     commit `c38ffc5`.
2. **Hôte iOS**
   - [x] Projet Xcode généré par XcodeGen (`iosApp/project.yml`), app SwiftUI qui affiche
         `ScannyApp`, démarrage de Koin
   - [x] Phase de build du framework `Shared`, `Info.plist`, icône, signature locale (l'équipe Apple
         se déclare dans `Configuration/Local.xcconfig`, ignoré par git)
   - [x] Firebase Crashlytics par SPM, branché sur les logs Kermit et les crashs Kotlin (CrashKiOS),
         avec l'envoi des symboles des builds release
   - [x] `iosApp/CLAUDE.md` pour les règles propres au projet Xcode
3. **Design system**
   - [x] Material 3, dans `designSystem` seulement
   - [x] `SCTheme` : couleurs, Lato, formes, style de texte par défaut, ripple
   - [x] Structure d'écran (`SCScreenStructure`), barre du haut (`SCTopAppBar`), bouton icône
         (`SCIconButton`)
   - Les autres composants (bouton, dialog, champ de texte, interrupteur…) arrivent avec le premier
     écran qui en a besoin.
4. **Domain**
   - [x] `BarcodeContent`, `BarcodeFormat` (Codabar compris), `WifiEncryption`
   - [x] Parseur et encodeur, avec leurs tests, sur la JVM et le simulateur iOS
   - Le modèle `Scan` et les UseCases arrivent avec la donnée, au lot 5.
5. **Data**
   - [x] Base Room (historique des scans), schéma exporté
   - [x] DataStore des réglages, avec le fichier et les clés de la v1
   - [x] `ScanRepository`, `SettingsRepository`
   - [x] Modèle `Scan`, réglages, et les UseCases qui les exposent, avec leurs tests
   - Le câblage Koin n'est vérifié à l'exécution qu'au lot 6, quand le premier ViewModel s'en sert.
6. **Scan**
   - [x] `ScanCamera` Android et iOS, permission, torche, zoom et mise au point, scan d'une image
   - [x] Icônes des barres système claires sur l'écran noir
   - [x] `ScanViewModel` : enregistrement dans l'historique, vibration et ouverture des liens selon
         les réglages, pause de la détection, avec ses tests
   - [x] Feuille de résultat minimale : le type et le texte brut du code scanné
   - Vérifié sur l'émulateur Android : permission (refus, refus définitif, accord), aperçu, scan
     d'une image jusqu'à la base. Sur le simulateur iOS : lancement, demande de permission et sa
     description. **Reste à vérifier sur un appareil** : détection en direct, torche, zoom, mise au
     point sur Android et iPhone, et le scan d'une image sur iPhone (le simulateur n'a pas de caméra
     et Vision n'y détecte rien).
7. **Détail d'un scan et actions natives**, en trois pull requests :
   - [x] 7a : la base et le domaine passent au modèle « capture » (voir les décisions prises), sans
         changement visible. Vérifié sur l'émulateur Android : le scan d'une image enregistre une
         capture et son code
   - [x] 7b : la feuille rapide après un scan (type, résumé, action principale, copier, « Voir le
         détail »), l'écran `ScanDetail` (contenu par parties et brut, copie, partage, suppression)
         et les actions qui passent par Compose : ouvrir un lien, écrire un e-mail ou un SMS.
         Vérifié sur l'émulateur Android. Son action « Modifier » arrive avec l'éditeur, au lot 11
   - [x] 7c : les actions natives qui ouvrent un écran du système : ajouter un contact (Android et
         iOS), rejoindre un réseau WiFi (Android ; `ACTION_WIFI_ADD_NETWORKS` demande Android 11,
         le WEP n'y est pas pris en charge). Vérifié sur l'émulateur Android
   - [x] Tests d'interface iOS (`iosAppUITests`) : sur le simulateur, une caméra simulée lit le code
         donné au lancement ; la feuille, le détail, la copie, le partage, Safari, Messages, Contacts,
         la suppression et les textes français y sont vérifiés
8. **Historique des scans**
   - [x] `Route.ScanHistory`, ouvert depuis le scan (icône en haut à droite) : une ligne par capture,
         par jour (aujourd'hui, hier, puis la date), de la plus récente à la plus ancienne ; une ligne
         ouvre le `ScanDetail` de son code ; « Effacer l'historique » après confirmation ; un état vide
   - [x] La date du scan dans le `ScanDetail` (« Aujourd'hui à 21:48 »)
   - Vérifié sur l'émulateur Android et sur le simulateur iOS (tests d'interface, et jours plus
     anciens en anglais et en français sur une base préremplie)
   - L'écran du groupe passe au lot 9 : seul le scan multiple crée des captures de plusieurs codes,
     et c'est là qu'il se vérifie de bout en bout. D'ici là, une telle ligne ouvrirait son premier
     code.
9. **Scan multiple**
   - [x] Le mode, activé par un bouton des contrôles du scan : la détection ne s'arrête plus, chaque
         nouveau code est compté une fois (et fait vibrer selon le réglage), « Terminer » enregistre
         une seule capture ; l'arrêter avec des codes trouvés demande confirmation
   - [x] La feuille qui liste les codes trouvés (un appui ouvre le `ScanDetail` du code) ; un seul
         code trouvé s'affiche comme un scan simple
   - [x] L'écran du groupe, `Route.ScanGroup(scanId)` : ses codes, sa date, le partage (une valeur
         brute par ligne), la suppression ; ouvert depuis la feuille et depuis l'historique, où un
         groupe a sa propre icône
   - [x] La caméra remonte tous les codes d'une image, Android et iOS
   - Vérifié sur l'émulateur Android (codes ajoutés depuis des images) et sur le simulateur iOS
     (tests d'interface, caméra simulée qui lit plusieurs codes)
10. **Réglages, Feedback, À propos**
    - [x] `Route.Settings`, ouvert depuis le scan (roue dentée en haut à droite) : les trois réglages
          du scan, À propos, Feedback, noter l'app, la politique de confidentialité, Openium, la
          version et le build
    - [x] `Route.Feedback` : un sujet, un message, envoyés par l'app de mail (`mailto:` vers
          scanny.contact@gmail.com, le tag du sujet en objet)
    - [x] `Route.About` : logo, version, description, auteur, lien GitHub (retiré au lot 10 bis, son
          contenu est passé dans l'en-tête des réglages)
    - La politique de confidentialité de la v1 (`skylekayma.github.io`) répond 404 depuis le
      renommage du compte GitHub : l'app pointe vers `ludoskyle.github.io/Scanny`, le site de la
      branche `gh-pages` (l'ancienne adresse `ludoskyle.github.io/scanny.github.io` y redirige). Le
      lien GitHub pointe vers `LudoSkyle/Scanny`, où l'ancien redirige.
    - Vérifié sur l'émulateur Android (Play Store, Gmail ouvert par le feedback) et sur le simulateur
      iOS (tests d'interface : le réglage du contenu brut jusque dans un détail, À propos, feedback,
      politique de confidentialité dans Safari, textes français)
10 bis. **Peaufinage avant la création**
    - [x] Feedback : le sujet se choisit dans un menu qui se déplie sous son champ
    - [x] Scan multiple : un code ne compte qu'une fois lu trois fois en une seconde, pour écarter
          les lectures erronées d'un code tenu devant la caméra
    - [x] Réglages redécoupés : un en-tête (logo, nom, version, description), puis « Préférences du
          scan » (vibration, bip, copie, ouverture du contenu), « Réglages de l'app » (contenu brut)
          et « Support » (étoile sur GitHub, feedback, noter l'app, politique
          de confidentialité, Openium) ; des lignes à icône ronde ; l'écran À propos est retiré, son
          contenu passe dans l'en-tête
    - Vérifié sur l'émulateur Android (écran, effacement de l'historique) et sur le simulateur iOS
      (tests d'interface : en-tête et sections, copie d'un code scanné collée dans le feedback,
      effacement de l'historique, textes français)
    - [x] Transitions entre les écrans : un glissement simple sur les deux plateformes, l'écran
          ouvert pousse l'autre sur toute la largeur, le geste retour joue le retour ;
          vers et depuis la caméra, un fondu de l'autre écran par-dessus elle, immobile (vérifié sur
          l'émulateur, animations ralenties : ouverture, retour, geste retour)
    - [x] Android : lecture de loin sans zoomer (le centre de l'image lu à part, une image sur deux)
          et aperçu plus net (16:9 en 1920×1080) ; sur un Galaxy S21 FE, une carte lue à plus de
          60 cm au lieu de 30, comme l'appareil photo de Samsung
    - [x] « Effacer l'historique » retiré des réglages : l'historique le propose déjà
    - [x] « Ouvrir les liens après un scan » devient « Ouvrir le contenu après un scan » : lien,
          e-mail, SMS, contact, réseau Wi-Fi
    - [x] Garde-fou : en scan simple, le même code est ignoré 1,5 s après la reprise de la détection
          (feuille fermée, retour du détail ou dans l'app) ; la caméra n'est pas écoutée quand une
          autre app ou un panneau du système est devant
    - [x] Historique : enregistrer ou non les scans, ignorer les doublons consécutifs (les mêmes
          codes dans les 5 minutes), durée de conservation (30 jours par défaut, ou toujours),
          purgée au démarrage ; la base passe en version 2 par une migration automatique
    - [x] Caméra avant ou arrière, en réglage (Android vérifié sur l'émulateur ; iOS à vérifier sur un
          iPhone)
11. **Création de QR codes et historique des créations** : l'éditeur et la personnalisation
    (couleurs, logo au centre, formes), et « Modifier » depuis le `ScanDetail` d'un code, qui ouvre
    l'éditeur prérempli avec son contenu. Décidé : la création s'ouvre par un « + » de la barre du
    scan ; l'historique bascule entre « Scans » et « Créations » sur le même écran ; le logo est une
    image de la galerie ; on crée un texte, un lien, un e-mail, un SMS, un réseau Wi-Fi, un contact,
    et des codes-barres.
    - [x] Le code d'un scan redessiné (qrose, qrose-oned) dans une boîte de dialogue, depuis la barre
          du `ScanDetail` ; pas de bouton pour un Data Matrix, un Aztec ou un PDF417, que qrose ne
          dessine pas *(depuis dessinés par Scanny, voir ADR-0004)*
    - [x] Donnée et domaine des créations : table (base en version 3), encodage du contenu,
          enregistrement ou non dans l'historique (réglage, activé par défaut), durée de conservation
    - [x] L'éditeur : le « + » du scan, le type, les champs de chacun, l'aperçu en direct, la
          validation, l'enregistrement, et l'écran d'une création (son code, son contenu, sa
          suppression)
    - [x] Partager et enregistrer l'image d'un code créé
    - [x] La personnalisation : couleurs (une palette lisible) et formes, gardées avec la création
    - [x] Le logo au centre, depuis la galerie, réduit et gardé avec la création
    - [x] L'historique des créations : une seconde vue de l'historique, « Scans » ou « Créations »,
          chacune effacée à part
    - [x] « Modifier » depuis le `ScanDetail` : l'éditeur prérempli avec le contenu du code (un
          code-barres que l'éditeur dessine reste un code-barres), la création remplaçant l'éditeur
11 bis. **Retours après essai du lot 11** : la feuille d'un scan montre tout le contenu ; le code
    s'affiche dans une feuille, depuis le détail d'un scan comme d'une création, avec le partage et
    l'enregistrement de son image ; le contenu brut toujours accessible, replié, dans les deux détails
    (le réglage disparaît) ; dans l'historique, le type en pastille, les groupes mis en avant, et un
    glissement entre « Scans » et « Créations » ; une couleur libre en plus de la palette, avec un
    avertissement si le code risque d'être mal lu. Décidé : PNG d'abord, puis l'export en SVG, fait
    (un `Canvas` qui écrit du SVG, sur lequel dessinent les peintres de l'écran).
    - [x] La feuille d'un scan montre tous les champs du contenu (le message d'un SMS, le mot de
          passe d'un réseau…), un long texte coupé à quatre lignes
    - [x] Le code dans une feuille, depuis les deux détails, avec le partage et l'enregistrement de
          son image (un code scanné aussi)
    - [x] Le contenu brut replié dans les deux détails, sans réglage (pas pour un texte ou un lien,
          qui sont leur propre contenu brut)
    - [x] L'historique : le type en pastille, les groupes mis en avant (badge et pastille remplis), le
          glissement entre les vues ; puis le format d'un code seul dans sa pastille, son type étant
          déjà dessiné, et l'onglet qui glisse avec le doigt
    - [x] Une couleur libre, avec un avertissement de lisibilité (contraste trop faible ou code clair
          sur fond sombre), qui n'empêche pas de créer
    - [ ] L'export en SVG *(décidé, non engagé)*
11 ter. **Deuxièmes retours** : l'éditeur en deux étapes ; modifier une création ; un compteur de la
    taille du contenu ; une couleur saisie en hexadécimal ou en RVB ; une snackbar « Voir » après
    l'enregistrement d'une image ; le contenu brut plus visible replié, et un réglage pour l'afficher
    dans la feuille d'un scan ; la ligne et le détail d'un groupe ; une fiche « i » sur le type et le
    format d'un code. Décidé : modifier une création en crée une nouvelle, comme pour un code scanné ;
    pas de notification après l'enregistrement d'une image ; un groupe montre « Groupe de 3 codes »
    et les types de ses codes ; « Étape 1 sur 2 » en sous-titre. Ajouté en cours de route : des
    options avancées. Le niveau de correction va dans celles de l'étape 1, là où le compteur montre
    ce qu'il change : la limite du contenu le suit (jusqu'à 2953 octets en correction faible), et un
    logo, qui demande la correction maximale, se désactive avec sa raison quand le niveau ou le contenu
    ne le permettent pas. La couleur des coins, un dégradé, la forme et la marge du logo vont dans
    celles de l'étape 2. Écartés : la forme ronde du code et le quatrième œil, hors norme, qui
    gênent la lecture.
    - [x] L'éditeur en deux étapes : le contenu et son aperçu, puis la personnalisation ; le retour,
          de la barre comme du système, ramène au contenu sans perdre la personnalisation, perdue en
          quittant l'éditeur ; un code-barres n'a qu'une étape
    - [x] Modifier une création : son contenu et son style dans l'éditeur, un nouveau code au bout
    - [x] Le compteur de la taille du contenu : ce que le contenu entier prend du QR code, rouge
          au-delà de ce qu'il tient
    - [x] Le niveau de correction, dans les options avancées du contenu : la limite et le compteur
          le suivent ; un logo n'est possible qu'en correction automatique ou maximale
    - [x] Les options avancées de la personnalisation : la couleur des coins
    - [x] Un dégradé, dans les options avancées de la personnalisation
    - [x] La forme et la marge du logo, dans les options avancées de la personnalisation
    - [x] Une couleur saisie en hexadécimal ou en RVB
    - [x] La snackbar « Voir » après l'enregistrement d'une image
    - [x] Le contenu brut plus visible replié, et son réglage pour la feuille d'un scan
    - [x] La ligne d'un groupe dans l'historique, et la séparation dans son détail
    - [x] Les fiches « i » du format, juste à côté de lui : son usage, comment il est formé, et un
          exemple décortiqué
    - [x] Une FAQ des formats de codes dans les réglages, avec les textes de ces fiches
    - [x] Réinitialiser la personnalisation depuis sa barre du haut, avec une annulation
    - [x] L'avertissement de lisibilité calé sur ce que ZXing lit, plutôt que sur le contraste d'un
          texte
12. **Finitions** : splash, README à jour (il cite encore Hilt et Camera 2), CI. Deux remarques
    d'ergonomie relevées au lot 6 : le message « aucun code trouvé » masque le bouton galerie le temps
    de son affichage, et le Photo Picker range les images de la plus récente à la plus ancienne.
    - [x] Build et tests sans le sous-module privé (fork, CI des pull requests)
    - [x] CI GitHub Actions : tests JVM et simulateur iOS, app Android et app iOS à chaque pull
          request ; l'ancienne configuration CircleCI retirée
    - [x] Publication Android sur le Play Store en un clic (workflow lancé à la main), le sous-module
          privé lu par une clé de déploiement en lecture seule *(le compte de service de la Play
          Console reste à fournir, secret `PLAY_SERVICE_ACCOUNT_JSON`)* ; iOS attend le compte payant
    - [x] Écran de démarrage : l'icône sur fond blanc, sur Android et iOS
    - [x] README à jour
    - [x] Les messages de l'écran de scan au-dessus de ses boutons
    - [x] L'ordre du Photo Picker est celui du système : rien à changer
13. **Langues** : dix langues de plus que l'anglais et le français.
    - [x] Allemand, espagnol, italien, portugais du Brésil, néerlandais, russe, turc, japonais, coréen
          et chinois simplifié : textes de l'app, autorisations iOS, fiches des deux stores
    - [x] Les jours des puces de répétition par leur abréviation dans chaque langue (« 一 » à « 日 »
          en chinois, où tous les noms commencent par « 周 »)
    - [ ] Relecture par des locuteurs natifs
    - [ ] Captures des stores dans chaque langue
14. **Favoris et annotations**
    - [x] Les favoris : une étoile dans le détail d'un scan, d'un groupe (en entier) et d'une création,
          et sur la fiche du scan, ou par un appui long sur une ligne de l'historique, qui propose aussi
          de la supprimer ; une section « Favoris » en haut de l'historique, où ils quittent
          leur journée ; épargnés par la durée de conservation, supprimés par « Tout supprimer »
    - [ ] Les annotations, sur une capture, depuis l'historique et l'écran du groupe

## Décisions prises

- **Projet Xcode** : généré par XcodeGen (`iosApp/project.yml`), jamais édité à la main ; le projet
  généré est commité.
- **Identité iOS** : bundle ID `fr.skyle.scanny`, comme sur Android. Cible minimale iOS 18.5 : les
  mêmes iPhone que les iOS 17 et 18 (XS/XR et plus récents) ; en dessous, l'éditeur de liens avertit
  qu'un objet embarqué par Compose Multiplatform est compilé pour 18.5. Pas encore de compte Apple : le
  développement se fait sur simulateur, un Apple ID gratuit suffit pour un iPhone, le programme
  payant n'est nécessaire que pour TestFlight, l'App Store et le WiFi.
- **Tests d'écran** : en Compose (`runComposeUiTest`), sur la JVM et le simulateur iOS ; XCUITest
  ne garde que les parcours qui passent par le système, en parallèle
  ([ADR-0003](./adr/0003-les-ecrans-se-testent-en-compose.md)).
- **Crashlytics sur iOS** : oui, par SPM dans `iosApp` (`FirebaseCrashlytics` seul, sans Analytics),
  le `GoogleService-Info.plist` iOS dans `private/firebase/`.
- **WiFi sur iOS** : reporté jusqu'à l'obtention d'un compte développeur payant (l'entitlement
  *Hotspot Configuration* l'exige). En attendant, l'action WiFi n'est pas proposée sur iOS.
- **Génération des QR codes** : qrose (`io.github.alexzhirkevich:qrose`), la plus maintenue, la plus
  à jour et la plus riche des bibliothèques multiplateformes sans ZXing (vérifié le 2026-11-20). Elle
  rend un `Painter` en code commun, exporte en PNG sur Android et iOS, gère couleurs, dégradés,
  formes des points et des yeux, logo, niveau de correction, et sait aussi générer Data Matrix,
  Aztec, PDF417 et les codes-barres 1D (`qrose-encoder-matrix`, `qrose-oned`). Ne jamais utiliser la
  1.3.0, qui produisait des QR codes inversés : 1.3.1 au minimum. Ses encodeurs Data Matrix et Aztec
  écrivent des codes faux : Scanny en garde une copie corrigée
  ([ADR-0004](./adr/0004-encodeurs-data-matrix-et-aztec-corriges.md)).

- **Material 3** : 1.12.0-alpha03, l'alpha compilée sur Compose Multiplatform 1.12 comme le reste de
  l'app (la dernière stable, 1.9.0, est compilée contre Compose 1.9). Seul `designSystem` en dépend,
  et le projet n'utilise aucune API Expressive. On passera à une stable dès qu'il en sortira une
  alignée sur la version de Compose.

- **Un scan est une capture de 1 à N codes** : un scan normal est une capture d'un code, un scan
  multiple une capture de tous les codes trouvés pendant la session. L'historique liste les captures,
  et retrouve ainsi un groupe complet.
- **Après un scan, une feuille rapide** reste par-dessus la caméra : un code y montre son type, tout
  son contenu (chaque champ, un long texte coupé à quatre lignes) et son action principale ; plusieurs codes (scan multiple) y sont listés. « Voir le détail »
  et un appui sur un code ouvrent l'écran `Route.ScanDetail(codeId)`, celui d'**un** code, partagé avec
  l'historique.
- **« Modifier » un code scanné**, c'est reprendre son contenu dans l'éditeur de création, le
  modifier, le personnaliser (couleurs, logo au centre…) et générer le nouveau QR code. Un code
  s'édite seul, jamais un groupe. Le scan, lui, reste tel qu'il a été lu : le QR code généré est une
  création, rangée dans l'historique des créations.
- **Favori et annotation** portent sur une capture : un scan simple, ou un groupe entier. Pas urgent
  (lot 13) ; qu'un code d'un groupe puisse avoir les siens se décidera avec le lot.

## Décisions ouvertes

- **CI** : le build iOS demande un exécuteur macOS sur CircleCI.