# APK bouwen

De projectbroncode is voorbereid voor Android Gradle Plugin 8.6.1, Gradle 8.7, JDK 17 en Android SDK 35.

## Via GitHub Actions
1. Maak een lege GitHub-repository.
2. Upload de volledige inhoud van deze projectmap naar de repository (de map `GalaxyA56UltimateOptimizer` zelf is de projectroot).
3. Open **Actions** en kies **Build Galaxy A56 APK**.
4. Klik **Run workflow**.
5. Na een geslaagde build download je onder **Artifacts** `Galaxy-A56-Ultimate-Optimizer-APK`.
6. Pak het artifact uit en installeer `app-debug.apk` op de Galaxy A56. Sta zo nodig installatie vanuit die bestandsbron toe.

## Lokaal met Android Studio
Open de projectmap met Android Studio, gebruik JDK 17 en installeer Android SDK Platform 35. Kies **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Dit is een debug-APK voor eigen gebruik. Voor openbare distributie moet een release-build met een eigen signing key worden gemaakt.
