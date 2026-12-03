# NootBook

**NootBook** is a native Android application designed as a personal reading notebook. Its name blends **Note** and **Book** (*Notebook*), with a playful nod to Pingu's iconic *"Noot noot!"*—reflecting its core philosophy: combining reading progress tracking with an intimate space to capture quotes, ideas, and personal reflections.

## Key Features

* **Library & Reading States:** Organize your books by reading status (`Reading`, `Finished`, `Paused`, `To Read`, and `Dropped`).

* **Flexible Progress Tracking:** Track your reading progress either by **pages** or **chapters**, featuring automatic percentage calculation and a visual progress bar.

* **Detailed Book View:**

  * Custom book covers (local image upload or an automatically generated typographic cover).

  * Metadata pills for genre, language, and length, along with an expandable synopsis.

  * Automatic date tracking (start date, last reading session, completion date, and total reading duration in days).

* **Half-Star Rating System:** Interactive `0.0` to `5.0` star rating selector (supporting horizontal swipe gestures or multi-tap cycling) paired with descriptive labels.

* **Reviews & Favorites:** Dedicated space to write personal reviews once a book is finished, plus quick favoriting for both books and individual notes.

* **Book-Linked Notebook:** Create and browse notes tied to specific books, complete with a re-read counter to revisit your favorite passages.

* **Editorial Visual Identity:** Warm paper-and-ink color palette (`NootBookPaper`, `NootBookInk`, `NootBookBlue`, and `NootBookGold`) paired with serif typography for book titles.

## Tech Stack

* **Language:** Kotlin

* **UI Framework:** Jetpack Compose + Material Design 3

* **Architecture:** MVVM (`ViewModel` + `StateFlow` with lifecycle-aware collection via `collectAsStateWithLifecycle`)

* **Local Persistence:** Room (relational entities for books and notes)

* **Image Loading:** Coil (`AsyncImage`)

## Project Structure

```text
eus.julen.wherewasi
├── data
│   └── local
│       └── entity        # Room entities (Libro, Nota, and relations)
├── ui
│   ├── components        # Reusable UI components (NotaCard, custom logos, etc.)
│   ├── screens           # Main app screens (HomeScreen, FichaLibroScreen, etc.)
│   ├── theme             # Color palette, typography, and Material 3 theme
│   └── viewmodels        # ViewModels and AppViewModelProvider
```

## Getting Started

1. Clone this repository:

   ```bash
   git clone https://github.com/Diogiii/NootBook.git
   ```

2. Open the project in **Android Studio** (Ladybug or newer recommended).

3. Sync Gradle dependencies and run the app on an Android emulator or physical device.
