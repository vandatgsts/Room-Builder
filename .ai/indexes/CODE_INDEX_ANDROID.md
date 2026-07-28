# CODE INDEX - ANDROID NATIVE

Project: RoomBuilder
Platform: Android Native (Kotlin)
Architecture: MVVM + Modular layers (Core / Feature)
Dependency Injection: Koin
Database: Room ORM

## Architecture Overview

```mermaid
graph TD
    AppApplication --> MainActivity
    MainActivity --> Navigation
    Navigation --> HomeScreen
    Navigation --> EditorScreen
    Navigation --> CollectionScreen
    Navigation --> StoreScreen
    Navigation --> ProfileScreen
    
    EditorScreen --> EditorViewModel
    EditorViewModel --> SceneRepository
    SceneRepository --> AppDatabase
    AppDatabase --> RoomDao
    EditorScreen --> RoomScene3D
    RoomScene3D --> RoomScene3DMapper
```

## Key Entry Points
- **RoomBuilderApplication**: [RoomBuilderApplication.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/RoomBuilderApplication.kt) (Koin setup)
- **MainActivity**: [MainActivity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/MainActivity.kt) (Compose Navigation entry)

## Modular Features & Layers
- **Core Layers**:
  - `core/database`: Room ORM config, DAOs, Entity tables, repositories.
  - `core/asset`: Local and remote decoration asset loaders and URL resolvers.
  - `core/export`: PNG screen export utilities.
  - `core/model`: Pure domain models.
  - `core/renderer`: Maps persisted room world coordinates to and from SceneView transforms for 3D placement and dragging.
- **Feature Layers**:
  - `feature/editor`: Room editor screen, Canvas components, and interaction logic.
  - `feature/home`: Home launcher with setups templates.
  - `feature/collection`: User personal setups overview.
  - `feature/store`: Store marketplace screen to browse/acquire decor items.
  - `feature/profile`: User profile setup statistics.

## Project Structure & Files

| File Path | Layer | Purpose |
| --- | --- | --- |
| [MainActivity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/MainActivity.kt) | `app` | Provides implementation for MainActivity. |
| [RoomBuilderApplication.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/RoomBuilderApplication.kt) | `app` | Provides implementation for RoomBuilderApplication. |
| [AssetCatalogLoader.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/asset/AssetCatalogLoader.kt) | `core/asset` | Provides implementation for AssetCatalogLoader. |
| [AssetModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/asset/AssetModule.kt) | `core/asset` | Dependency injection module defining bindings for Asset. |
| [AssetUrlResolver.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/asset/AssetUrlResolver.kt) | `core/asset` | Provides implementation for AssetUrlResolver. |
| [AppDatabase.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/AppDatabase.kt) | `core/database` | Room Database configuration and entry point. |
| [DatabaseModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/DatabaseModule.kt) | `core/database` | Dependency injection module defining bindings for Database. |
| [RoomDao.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/RoomDao.kt) | `core/database` | Data Access Object (DAO) defining Room database queries. |
| [SceneRepository.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/SceneRepository.kt) | `core/database` | Repository abstraction or implementation managing data operations. |
| [SceneRepositoryImpl.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/SceneRepositoryImpl.kt) | `core/database` | Repository abstraction or implementation managing data operations. |
| [UserDataManager.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/UserDataManager.kt) | `core/database` | Provides implementation for UserDataManager. |
| [DecorItemEntity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/entity/DecorItemEntity.kt) | `core/database` | Room database entity representing data model for DecorItem. |
| [PlacedItemEntity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/entity/PlacedItemEntity.kt) | `core/database` | Room database entity representing data model for PlacedItem. |
| [RoomEntity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/entity/RoomEntity.kt) | `core/database` | Room database entity representing data model for Room. |
| [ThemeEntity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/entity/ThemeEntity.kt) | `core/database` | Room database entity representing data model for Theme. |
| [UserAssetEntity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/database/entity/UserAssetEntity.kt) | `core/database` | Room database entity representing data model for UserAsset. |
| [ExportModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/export/ExportModule.kt) | `core/export` | Dependency injection module defining bindings for Export. |
| [SceneExporter.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/export/SceneExporter.kt) | `core/export` | Provides implementation for SceneExporter. |
| [DecorItem.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/DecorItem.kt) | `core/model` | Provides implementation for DecorItem. |
| [ItemCategory.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/ItemCategory.kt) | `core/model` | Provides implementation for ItemCategory. |
| [LayerType.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/LayerType.kt) | `core/model` | Provides implementation for LayerType. |
| [PlacedItem.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/PlacedItem.kt) | `core/model` | Provides implementation for PlacedItem. |
| [Rarity.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/Rarity.kt) | `core/model` | Provides implementation for Rarity. |
| [RoomScene.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/RoomScene.kt) | `core/model` | Provides implementation for RoomScene. |
| [RoomWorld.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/model/RoomWorld.kt) | `core/model` | Provides implementation for RoomWorld. |
| [RoomScene3DMapper.kt](file:///E:/only_jetpack/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/core/renderer/RoomScene3DMapper.kt) | `core/renderer` | Maps 2D room coordinates to SceneView 3D transforms. |
| [CollectionModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/collection/CollectionModule.kt) | `feature/collection` | Dependency injection module defining bindings for Collection. |
| [CollectionScreen.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/collection/CollectionScreen.kt) | `feature/collection` | Compose UI screen implementation for the Collection feature. |
| [CollectionViewModel.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/collection/CollectionViewModel.kt) | `feature/collection` | ViewModel managing UI state and events for the Collection screen. |
| [EditorCommand.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/domain/EditorCommand.kt) | `feature/editor` | Provides implementation for EditorCommand. |
| [EditorModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/di/EditorModule.kt) | `feature/editor` | Dependency injection module defining bindings for Editor. |
| [EditorScreen.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/ui/EditorScreen.kt) | `feature/editor` | Compose UI screen implementation for the Editor feature. |
| [EditorState.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/state/EditorState.kt) | `feature/editor` | Provides implementation for EditorState. |
| [EditorViewModel.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/viewmodel/EditorViewModel.kt) | `feature/editor` | ViewModel managing UI state and events for the Editor screen. |
| [InteractionMode.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/state/InteractionMode.kt) | `feature/editor` | Provides implementation for InteractionMode. |
| [RoomCanvas.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/editor/ui/RoomCanvas.kt) | `feature/editor` | Provides implementation for RoomCanvas. |
| [HomeModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/home/HomeModule.kt) | `feature/home` | Dependency injection module defining bindings for Home. |
| [HomeScreen.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/home/HomeScreen.kt) | `feature/home` | Compose UI screen implementation for the Home feature. |
| [HomeState.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/home/HomeState.kt) | `feature/home` | Provides implementation for HomeState. |
| [HomeViewModel.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/home/HomeViewModel.kt) | `feature/home` | ViewModel managing UI state and events for the Home screen. |
| [ProfileModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/profile/ProfileModule.kt) | `feature/profile` | Dependency injection module defining bindings for Profile. |
| [ProfileScreen.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/profile/ProfileScreen.kt) | `feature/profile` | Compose UI screen implementation for the Profile feature. |
| [ProfileViewModel.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/profile/ProfileViewModel.kt) | `feature/profile` | ViewModel managing UI state and events for the Profile screen. |
| [StoreModule.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/store/StoreModule.kt) | `feature/store` | Dependency injection module defining bindings for Store. |
| [StoreScreen.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/store/StoreScreen.kt) | `feature/store` | Compose UI screen implementation for the Store feature. |
| [StoreViewModel.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/feature/store/StoreViewModel.kt) | `feature/store` | ViewModel managing UI state and events for the Store screen. |
| [Color.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/ui/theme/Color.kt) | `ui/theme` | Provides implementation for Color. |
| [Theme.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/ui/theme/Theme.kt) | `ui/theme` | Provides implementation for Theme. |
| [Type.kt](file:///E:/flutter/RoomBuilder/app/src/main/java/com/vandatgsts/roombuilder/ui/theme/Type.kt) | `ui/theme` | Provides implementation for Type. |
