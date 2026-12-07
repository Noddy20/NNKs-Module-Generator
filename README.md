# Feature Module Generator

An Android Studio plugin that creates nested Gradle modules from the Project view. Instead of typing module paths, package names and build files by hand, you fill in one dialog and the plugin creates every module for you.

![Feature Module dialog](docs/images/feature-module-dialog.png)

## Features

- Create a whole feature (`presentation`, `domain`, `data`) in one step
- Create any other nested module group with your own names
- Each group gets an `api` and an `implementation` module, which you can rename, remove or extend
- Choose **Android library** or **Java/Kotlin** for every module
- `implementation` depends on the `api` in its group automatically
- Package names and Gradle paths are worked out for you
- Adds each module to `settings.gradle.kts` and syncs Gradle
- Generates a `build.gradle.kts` and a `.gitignore` containing `/build` in each module
- Remembers your SDK, Java and plugin settings
- Existing modules are never overwritten

## Requirements

- Android Studio built on IntelliJ Platform 2026.2 (Rabbit 2) or later
- A project that uses `settings.gradle.kts`

## Installation

1. Download the latest `.zip` from the [Releases](../../releases) page, or build it yourself (see below).
2. In Android Studio, open **Settings → Plugins → ⚙ → Install Plugin from Disk...**
3. Select the zip and restart the IDE.

## Usage

1. Switch the Project panel from **Android** to **Project** view.
2. Right-click a folder, such as `features`.
3. Choose **New → Modules**, then **Feature Module** or **Other Module**.

### Feature Module

Creates the layers of a feature, each with its own `api` and `implementation` modules.

![Feature Module dialog](docs/images/feature-module-dialog.png)

| Field | Description |
|---|---|
| Feature module | Name of the feature, e.g. `home`. Use `parent:child` to place it in a subfolder, e.g. `features:home`. The last part is the feature name. |
| Base package | Base for generated package names. A preview underneath updates as you type. |
| Compile SDK, Min SDK | Values written to Android modules |
| Java version | `11`, `17` or `21` |
| Plugin IDs | Plugins applied to Android library and Java/Kotlin modules |
| Layers | Tick or untick `presentation`, `domain` and `data` |
| Modules | Rename, remove or add modules in each layer, and pick the type |

**Defaults**

| Layer | `api` | `implementation` |
|---|---|---|
| presentation | Android library | Android library |
| domain | Java/Kotlin | Android library |
| data | Java/Kotlin | Android library |

**Example**

Right-click `features`, choose **Feature Module** and enter `home` with base package `com.example.app`:

```text
features/
└── home/
    ├── presentation/
    │   ├── api
    │   └── implementation
    ├── domain/
    │   ├── api
    │   └── implementation
    └── data/
        ├── api
        └── implementation
```

The Gradle paths are `:features:home:presentation:api` through `:features:home:data:implementation`.

### Other Module

Creates one group of modules anywhere in your project, with a name of your choice. It has the same options as Feature Module but no fixed layers.

![Other Module dialog](docs/images/other-module-dialog.png)

| Field | Description |
|---|---|
| Module name | Folder path for the group, e.g. `libraries/network` or `:libraries:network` |
| Other fields | Same as Feature Module |
| Modules | Starts with `api` (Java/Kotlin) and `implementation` (Android library). Rename, remove or add as needed. |

### Module paths

Both dialogs accept `/` or `:` as separators.

| You enter | Result |
|---|---|
| `home` | Created inside the folder you right-clicked |
| `features:home` | Created inside the right-clicked folder, under `features/home` |
| `:features:home` | Created from the project root, whatever folder you clicked |

### Package names

The package is built from the base package, the feature name and the layer name. `.api` is added only for an Android `api` module.

| Module | Package (base `com.example.app`, feature `home`, layer `domain`) |
|---|---|
| `api`, Java/Kotlin | `com.example.app.home.domain` |
| `api`, Android library | `com.example.app.home.domain.api` |
| `implementation` | `com.example.app.home.domain` |

An extra Android library module you add yourself uses its own name as the last part.

### What gets generated

For each module:

- `build.gradle.kts` with the plugin, SDK and Java settings you chose
- `.gitignore` containing `/build`
- An empty package folder under `src/main/kotlin`
- An `include(...)` line in `settings.gradle.kts`

`implementation` modules get a dependency on the `api` module in the same group, unless the types are incompatible. A Java/Kotlin module can't depend on an Android library, and the plugin tells you when it skips a dependency.

![Generated modules](docs/images/generated-modules.png)

## Building from source

1. Clone the repository.
2. Set the path to your Android Studio installation in `~/.gradle/gradle.properties`:

   ```properties
   androidStudioPath=/Applications/Android Studio.app
   ```

3. Run the plugin in a sandbox IDE:

   ```bash
   ./gradlew runIde
   ```

4. Build the installable zip, which is written to `build/distributions`:

   ```bash
   ./gradlew buildPlugin
   ```

## Customizing the generated build files

The `build.gradle.kts` content is produced by `generator/BuildScript.kt`. Edit it if your project uses convention plugins or a version catalog.

## License

Licensed under the [Apache License 2.0](LICENSE). Based on the [IntelliJ Platform Plugin Template](https://github.com/JetBrains/intellij-platform-plugin-template) by JetBrains. See [NOTICE](NOTICE).