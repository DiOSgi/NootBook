# NootBook

**NootBook** is a personal reading journal for keeping your books,
tracking your reading progress, and collecting notes in one place.

The project is currently under development.

## Features

The application is being developed with the following features:

-   **Personal library:** keep your books organised in one place.
-   **Reading progress:** track your progress through each book.
-   **Book details:** view information and details for each book.
-   **Ratings:** rate books, including half-star ratings.
-   **Favourites:** mark books as favourites for quick access.
-   **Reading notes:** create notes linked to the books you are reading.
-   **Local persistence:** store application data locally using Room.

> Features and screens may change while development continues.

## Tech stack

-   **Kotlin** --- primary programming language.
-   **Jetpack Compose** --- declarative UI toolkit.
-   **Material 3** --- UI components and design system.
-   **Room** --- local database.
-   **ViewModel** --- UI state and business-logic coordination.
-   **Kotlin Coroutines and Flow** --- asynchronous work and reactive
    data streams.

## Architecture

NootBook follows the **MVVM (Model--View--ViewModel)** pattern.

The codebase is organised around three main areas:

-   **Data:** local database, entities, relations, and repositories.
-   **UI:** Compose screens and reusable interface components.
-   **ViewModels:** screen state and interaction with repositories.

## Getting started

### Requirements

-   Android Studio.
-   A compatible JDK, Android Gradle Plugin, and Android SDK version as
    configured by the project.

### Clone the repository

``` bash
git clone https://github.com/Diogiii/NootBook.git
cd NootBook
```

Open the project in Android Studio and allow Gradle to sync.

You can also build the debug version from the command line:

**Linux / macOS**

``` bash
./gradlew assembleDebug
```

**Windows**

``` powershell
.\gradlew.bat assembleDebug
```

## Project structure

The project broadly follows this structure (some files and packages may
change as development progresses):

``` text
app/
└── src/
    └── main/
        ├── java/eus/julen/nootbook/
        │   ├── data/
        │   │   ├── local/
        │   │   └── repository/
        │   ├── navigation/
        │   ├── ui/
        │   └── ...
        └── res/
```

## Roadmap

Planned improvements may include:

-   Refining the user interface and navigation.
-   Improving the organisation and management of notes.
-   Adding further reading statistics and insights.
-   Improving validation, error handling, and overall usability.

This roadmap is subject to change as the project evolves.

## Screenshots

Screenshots will be added here as the application develops.

```{=html}
<!-- Example:
![Library screen](docs/screenshots/library.png)
-->
```
## Contributing

NootBook is currently a personal project, but suggestions and bug
reports are welcome.

If you find a problem or have an idea for an improvement, feel free to
open an issue.

## License

This project is intended to be released under the MIT License. See the
`LICENSE` file for details once it has been added to the repository.
