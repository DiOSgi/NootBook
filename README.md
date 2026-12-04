::: {align="center"}
# NootBook

### Tu cuaderno personal de lectura

Organiza tus libros, registra tu progreso y guarda las ideas que
encuentras entre páginas.

[![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-App-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack
Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License:
MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
:::

------------------------------------------------------------------------

## Sobre el proyecto

**NootBook** es una aplicación Android para gestionar tu biblioteca
personal y llevar un registro de tu experiencia como lector.

Su objetivo es reunir en un mismo lugar tus libros, tu progreso de
lectura, tus valoraciones y las notas que quieras conservar. No pretende
ser una red social de lectura: es un espacio personal para organizar lo
que lees y recordar lo que te aporta cada libro.

> El proyecto está actualmente en desarrollo. Algunas funcionalidades,
> pantallas y detalles de la aplicación pueden cambiar entre versiones.

## Funcionalidades

-   **Biblioteca personal:** añade y organiza los libros de tu
    colección.
-   **Seguimiento de lectura:** consulta y actualiza el progreso de tus
    libros.
-   **Fichas de libro:** accede a la información y actividad asociada a
    cada lectura.
-   **Valoraciones:** puntúa tus lecturas, incluidas las valoraciones de
    media estrella.
-   **Favoritos:** marca los libros que quieras destacar.
-   **Notas de lectura:** crea notas vinculadas a un libro para guardar
    ideas, citas o reflexiones.
-   **Persistencia local:** los datos de la aplicación se almacenan
    localmente mediante Room.

La lista de funcionalidades refleja el estado de desarrollo y puede
ampliarse o modificarse.

## Capturas de pantalla

Las capturas se añadirán aquí cuando estén preparadas.

```{=html}
<!--
Guarda las capturas en docs/screenshots/ y elimina este comentario.
Ejemplo:

| Biblioteca | Ficha de libro | Notas |
|:---:|:---:|:---:|
| ![Biblioteca](docs/screenshots/home.png) | ![Ficha](docs/screenshots/book-detail.png) | ![Notas](docs/screenshots/notes.png) |
-->
```
## Tecnologías

NootBook está desarrollado como una aplicación Android nativa con:

-   **Kotlin** --- lenguaje principal.
-   **Jetpack Compose** --- construcción de la interfaz declarativa.
-   **Material 3** --- componentes y sistema visual.
-   **Room** --- persistencia de datos local.
-   **ViewModel** --- gestión del estado de las pantallas.
-   **Kotlin Coroutines y Flow** --- operaciones asíncronas y
    observación de datos.

## Arquitectura

El proyecto sigue una organización basada en separación de
responsabilidades y el patrón **MVVM**:

-   **Data:** acceso a los datos locales, entidades, relaciones, DAO y
    repositorios.
-   **UI:** pantallas, componentes reutilizables, navegación y tema
    visual.
-   **ViewModels:** estado de interfaz y coordinación de las operaciones
    necesarias para cada pantalla.

La estructura concreta puede evolucionar a medida que crezca la
aplicación.

## Requisitos

Para abrir y ejecutar el proyecto necesitarás:

-   Android Studio.
-   JDK compatible con la configuración de Gradle del proyecto.
-   Android SDK y las herramientas de compilación requeridas por el
    proyecto.

Las versiones concretas de Gradle, Android Gradle Plugin, Kotlin y SDK
se definen en los archivos de configuración del repositorio. Consulta
esos archivos si necesitas reproducir exactamente el entorno de
desarrollo.

## Instalación y ejecución

1.  Clona el repositorio:

    ``` bash
    git clone https://github.com/Diogiii/NootBook.git
    ```

2.  Abre la carpeta `NootBook` desde Android Studio.

3.  Espera a que Android Studio sincronice el proyecto con Gradle.

4.  Conecta un dispositivo Android o inicia un emulador.

5.  Ejecuta la configuración `app`.

También puedes compilar una versión de depuración desde la terminal, en
la raíz del proyecto:

``` bash
./gradlew assembleDebug
```

En Windows:

``` powershell
.\gradlew.bat assembleDebug
```

## Estructura del proyecto

La aplicación se encuentra en el módulo `app`. A grandes rasgos, el
código fuente se organiza en paquetes para los datos, la interfaz, la
navegación y los ViewModels.

``` text
NootBook/
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── eus/julen/nootbook/
│           │       ├── data/
│           │       ├── navigation/
│           │       └── ui/
│           └── res/
├── gradle/
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
└── README.md
```

Esta es una vista orientativa: los paquetes y archivos pueden cambiar
conforme avance el desarrollo.

## Roadmap

Algunas áreas que se pueden seguir mejorando durante el desarrollo:

-   [ ] Completar y pulir la experiencia de gestión de notas.
-   [ ] Revisar los estados vacíos, de carga y de error.
-   [ ] Añadir pruebas para ViewModels y operaciones de base de datos.
-   [ ] Verificar las migraciones de Room para proteger los datos
    existentes.
-   [ ] Mejorar la documentación con capturas actualizadas.
-   [ ] Preparar una versión estable y una publicación de GitHub
    Releases.

El roadmap no implica que todas estas tareas estén ya implementadas o
tengan una fecha de lanzamiento.

## Contribuciones

Por el momento, NootBook es un proyecto personal en desarrollo. Si
encuentras un error o tienes alguna sugerencia, puedes abrir un
[Issue](https://github.com/Diogiii/NootBook/issues).

Antes de proponer cambios grandes, es recomendable abrir un Issue para
comentar la idea.

## Licencia

Este proyecto se distribuye bajo la licencia **MIT**. Consulta el
archivo [LICENSE](LICENSE) para leer el texto completo.

La licencia del proyecto no sustituye ni modifica las licencias de las
bibliotecas y recursos de terceros utilizados por la aplicación.

------------------------------------------------------------------------

::: {align="center"}
Hecho con Kotlin y muchas ganas de leer.
:::
