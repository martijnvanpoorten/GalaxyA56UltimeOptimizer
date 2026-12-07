# Galaxy A56 Ultimate Optimizer

Android-app voor Samsung Galaxy A56 5G (SM-A566B/DS), zonder root.

## Functies
- Dashboard met batterijpercentage en accutemperatuur (indien beschikbaar).
- Live interne opslaginformatie en RAM-informatie.
- Snelkoppelingen naar Samsung/Android batterij-, app-, display-, netwerk-, opslag- en ontwikkelaarsinstellingen.
- Schermtime-out instellen na expliciete toestemming via 'Systeeminstellingen wijzigen'.
- Profieladvies voor maximale accuduur, gebalanceerd gebruik en vlotte bediening.
- Donkere interface.
- Geen INTERNET-permission en geen analytics.

## Belangrijke Android-beperkingen
Een normale app zonder root kan niet alle systeeminstellingen rechtstreeks veranderen. Android/Samsung beschermt onder meer CPU/GPU-klokken, thermische limieten, mobiele radio's, wifi, Bluetooth, GPS en beveiligde ontwikkelaarsinstellingen. Deze app opent de bijbehorende systeemschermen in plaats van beveiligingen te omzeilen. Beschikbare Samsung-menu's kunnen per One UI-versie verschillen.

## APK bouwen
Deze werkomgeving bevat geen Android SDK of Gradle-installatie. Daarom is hier geen APK gecompileerd of getest. De meegeleverde GitHub Actions-workflow bouwt een debug-APK:

1. Pak de ZIP uit en plaats de mapinhoud in een nieuwe GitHub-repository.
2. Open **Actions** en voer **Build Android APK** uit (of push naar `main`).
3. Download het artifact `Galaxy-A56-Ultimate-Optimizer-APK`.
4. Installeer `app-debug.apk` op je telefoon. Mogelijk moet Android toestemming geven voor installatie uit deze bron.

Voor distributie buiten eigen gebruik is een ondertekende release-build aanbevolen.

## Bouwen met Android Studio
Open de projectmap in Android Studio (JDK 17, Android SDK Platform 35) en kies **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
