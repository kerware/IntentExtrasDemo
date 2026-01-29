# IntentExtrasDemo (2 apps)

Projet multi-modules **Android Kotlin + Jetpack Compose** contenant :

- **:sender** (`com.kerware.intentsender`) : envoie des données via Intent + Extras
- **:receiver** (`com.kerware.intentreceiver`) : reçoit et affiche les extras

## Cas couverts

1. **Même app / même process** : `MainActivity -> DetailActivity` (primitives)
2. **Même app / process différent** : `MainActivity -> RemoteDetailActivity` (`android:process=":remote"`)
3. **Deux apps / deux process** :
   - Intent **implicite** : action `com.kerware.intentdemo.ACTION_SEND_PROFILE`
   - Intent **explicite** : `ComponentName("com.kerware.intentreceiver", "com.kerware.intentreceiver.ReceiverActivity")`

## Import / exécution

1. Ouvrir le dossier `IntentExtrasDemo` dans Android Studio.
2. Synchroniser Gradle.
3. Lancer **receiver** puis **sender** (pour tester l'envoi inter-app).

## Tests rapides

- Ouvrir **Sender**
- Bouton **1** : ouvre `DetailActivity` et affiche name/age/isTeacher
- Bouton **2** : ouvre `RemoteDetailActivity` et affiche PID/processName (différent)
- Bouton **3** : envoie vers **Receiver** via Intent implicite (action custom)
- Bouton **4** : envoie vers **Receiver** via Intent explicite (ComponentName)

## Notes pédagogiques

- Les extras doivent rester petits (risque `TransactionTooLargeException` si gros objets).
- Pour des données volumineuses : passer un ID et recharger via DB/Repository/ContentProvider.
- Les singletons ne sont pas partagés entre process (process séparés).
