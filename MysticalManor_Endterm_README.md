<div align="center">

# ✦ Mystical Manor ✦
### The Living Paintings

*Every painting hides a world. Every world hides a secret.*

![Kotlin](https://img.shields.io/badge/Kotlin-2.1-9476D2?style=flat-square&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-26%2B-518B76?style=flat-square&logo=android&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack-Compose-E6BE73?style=flat-square)
![Room](https://img.shields.io/badge/Room-SQLite-30263F?style=flat-square)
![Retrofit](https://img.shields.io/badge/Retrofit-REST-9476D2?style=flat-square)
![Firebase](https://img.shields.io/badge/Firebase-Auth-E6BE73?style=flat-square)

<img src="app/src/main/res/drawable/magical_manor.jpg" width="600" alt="Mystical Manor">

</div>

## 🕯️ About

I created Mystical Manor as my Mobile Development project at KBTU. It is a small fantasy RPG about exploring a mysterious manor and stepping into enchanted paintings. Choose a hero, discover hidden rooms, fight creatures, collect treasures and build an explorer's journal.

### ✧ The adventure

| Painting | Realm | Encounter |
|---|---|---|
| The Starry Night | Astral | Ghost |
| The Enchanted Garden | Emerald | Owlbear |
| The Forgotten Kingdom | Fallen | Wight |

Creature statistics come from the D&D 5e API and are scaled to fit my combat system. Restoring a painting earns gold, experience and a key; signed-in explorers also receive a journal entry.

## Features

- Three hero classes, secret rooms, treasure, inventory, combat and achievements.
- Animated portals, floating particles, glowing controls, screen transitions and health bars.
- Searchable online bestiary with creature details, loading, errors and retry.
- Room-backed journal with create, edit, delete, status progression and history.
- Firebase email/password accounts and persistent sessions.
- Local hero saves and account-specific journals; cached creatures support offline battles.
- WorkManager refreshes the bestiary and the three painting encounters; notifications announce victories and completed background refreshes.

| Guest | Signed-in explorer |
|---|---|
| Explore, fight, browse bestiary | All guest features |
| Use previously cached creatures | Personal journal and victory history |
| Temporary hero progress | Persistent local hero progress and account profile |

## 🖼️ Screenshots

The following screenshots show the earlier working versions of the project.

<details open><summary>Manor & adventure</summary>
<p align="center">
<img src="screenshots/01-character-selection.jpg" width="230" alt="Character selection">
<img src="screenshots/02-grand-hall.jpg" width="230" alt="Grand hall">
<img src="screenshots/03-exploration.jpg" width="230" alt="Exploration">
<img src="screenshots/04-battle.jpg" width="230" alt="Battle">
<img src="screenshots/05-inventory.jpg" width="230" alt="Inventory">
<img src="screenshots/06-achievements.jpg" width="230" alt="Achievements">
</p></details>

<details><summary>Explorer's Journal</summary>
<p align="center">
<img src="task3-quest-board.jpg" width="230" alt="Journal screen">
<img src="task3-quest-board1.jpg" width="230" alt="Journal screen">
<img src="task3-quest-board2.jpg" width="230" alt="Journal screen">
<img src="task3-quest-board3.jpg" width="230" alt="Journal screen">
<img src="task3-quest-board4.jpg" width="230" alt="Journal screen">
<img src="task3-quest-board5.jpg" width="230" alt="Journal screen">
<img src="task3-quest-board6.jpg" width="230" alt="Journal screen">
</p></details>

<details><summary>Arcane Bestiary</summary>
<p align="center">
<img src="screenshots/task4-abilities.jpg" width="230" alt="Bestiary screen">
<img src="screenshots/task4-details.jpg" width="230" alt="Bestiary screen">
<img src="screenshots/task4-error.jpg" width="230" alt="Bestiary screen">
<img src="screenshots/task4-list.jpg" width="230" alt="Bestiary screen">
<img src="screenshots/task4-loading.jpg" width="230" alt="Bestiary screen">
<img src="screenshots/task4-search.jpg" width="230" alt="Bestiary screen">
<img src="screenshots/task4.jpg" width="230" alt="Bestiary screen">
</p></details>

<!-- Add final-version screenshots here after capturing them. See SCREENSHOTS.md. -->

## Architecture

```mermaid
flowchart TD
    UI[Compose screens] --> VM[ViewModels / StateFlow]
    VM --> JR[Journal repository]
    VM --> BR[Bestiary repository]
    JR --> DB[(Room)]
    BR --> DB
    BR --> API[Retrofit / D&D API]
    W[WorkManager] --> BR
    W --> N[Notifications]
    A[Account screen] --> F[Firebase Authentication]
```

The journal uses reactive Room queries and transactions. The network cache stores responses with timestamps; successful refreshes replace cached data. A version 1 → 2 migration preserves the original journal tables. Old pre-account journal entries remain in the legacy database and are not automatically assigned to a new account.

## Getting started

1. Open the project root in Android Studio with JDK 17 and Android SDK 35 installed.
2. Sync Gradle. Use the included wrapper (Gradle 8.11.1).
3. In Firebase Console, create a project and register Android package `com.anastassiya.mysticalmanor`.
4. Enable **Authentication → Sign-in method → Email/Password**.
5. Download `google-services.json` into `app/`. Do not commit it. Without it, guest mode is available.
6. Run the `app` configuration on an API 26+ emulator or device.
7. Enable notifications from the account screen if desired.

Windows build command: `gradlew.bat :app:assembleDebug`.

### Offline & background work

Open a creature or enter a painting online first. The same encounter can then use its Room cache without a connection. The personal journal works locally. WorkManager refreshes the creature list and three encounters approximately every 12 hours when connected; Android decides the exact execution time. Failed work retries with backoff. Hero progress is stored locally, not synchronized across devices.

API: [D&D 5e SRD API](https://www.dnd5eapi.co/) · [2014 monsters](https://www.dnd5eapi.co/api/2014/monsters). Creature data belongs to its respective source and licensing terms.

<div align="center">

✦ **Anastassiya Larionova** · KBTU · Mobile Development ✦

*The manor is waiting.*

</div>
