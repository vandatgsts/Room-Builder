## BUG-0001 - Debug build fails with preview AGP and unresolved Compose dependencies

Status:
FIXED

Feature:
Build configuration

Affected Files:
- gradle/libs.versions.toml
- gradle.properties
- app/build.gradle.kts

Symptoms:
- Android Gradle Plugin was pinned to `9.3.0-alpha11`.
- `:app:assembleDebug` could not resolve Material 3 dependencies because their version was empty.

Root Cause:
The project used a preview AGP release. The Compose BOM was only applied to instrumentation tests, not the app runtime classpath.

Fix:
Use stable AGP `9.3.0`, keep the existing Kotlin Gradle Plugin by disabling AGP built-in Kotlin, and apply the Compose BOM to `implementation`.

Fixed Files:
- gradle/libs.versions.toml
- gradle.properties
- app/build.gradle.kts

Verification:
- Run `./gradlew :app:assembleDebug`.
- Passed on 2026-07-15: `BUILD SUCCESSFUL` (36 tasks executed).

Regression Risk:
Low. This changes only build-tooling configuration and Compose dependency version alignment.

Related Bugs:
- None

---

## BUG-0002 - Application class missing from debug APK

Status:
FIXED

Feature:
Build configuration

Affected Files:
- build.gradle.kts
- gradle/libs.versions.toml
- app/build.gradle.kts

Symptoms:
- App crashes at launch with `ClassNotFoundException` for `com.vandatgsts.roombuilder.RoomBuilderApplication`.

Root Cause:
The previous workaround disabled AGP built-in Kotlin. Without the legacy Kotlin Android plugin, Kotlin sources were consequently excluded from the APK. The legacy plugin cannot be used with AGP 9's new DSL.

Fix:
Restore AGP built-in Kotlin and upgrade KSP to `2.3.7`, which supports AGP 9 built-in Kotlin.

Fixed Files:
- build.gradle.kts
- gradle/libs.versions.toml
- app/build.gradle.kts
- gradle.properties

Verification:
- Run `./gradlew :app:assembleDebug` and confirm Kotlin compilation executes.
- Verify the generated APK contains `RoomBuilderApplication`.
- Passed on 2026-07-15: `kspDebugKotlin`, `compileDebugKotlin`, and `assembleDebug` all completed successfully.

Regression Risk:
Low. Restores Kotlin compilation through AGP's supported path; no runtime behavior or manifest changes.

Related Bugs:
- BUG-0001

---

## BUG-0003 - Editor 3D integration breaks Kotlin compilation

Status:
FIXED

Feature:
Editor 3D viewport

Affected Files:
- gradle/libs.versions.toml
- app/build.gradle.kts
- app/src/main/java/com/vandatgsts/roombuilder/feature/editor/RoomScene3D.kt

Symptoms:
- `:app:assembleDebug` failed after adding SceneView 4.25.0.
- The library Kotlin metadata was `2.4.0`, while the project compiler supports up to `2.3.0`.

Root Cause:
The selected SceneView version transitively resolved Kotlin 2.4.10, which is incompatible with the project's Kotlin 2.2 compiler. Its newer composable API also differs from the compatible library release.

Fix:
Use SceneView 2.3.0, which is compatible with Kotlin 2.2, and render the viewport through its `Scene` composable.

Fixed Files:
- gradle/libs.versions.toml
- app/src/main/java/com/vandatgsts/roombuilder/feature/editor/RoomScene3D.kt

Verification:
- Run `./gradlew :app:assembleDebug`.
- Passed on 2026-07-22: `BUILD SUCCESSFUL` (38 tasks actionable).

Regression Risk:
Low. The change is isolated to the editor's optional 3D renderer dependency and keeps the existing Kotlin toolchain unchanged.

Related Bugs:
- BUG-0001
- BUG-0002
