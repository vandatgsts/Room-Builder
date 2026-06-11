# RoomBuilder - CODING_RULES.md
## Coding Guidelines & Quy Tắc Phát Triển cho Android Native - Jetpack Compose

Tài liệu này là luật nền của dự án RoomBuilder. Trước khi tạo màn hình, database, editor hoặc asset system, toàn bộ code phải tuân thủ các quy tắc dưới đây để giữ kiến trúc sạch, dễ bảo trì và có thể nâng cấp từ Compose Canvas sang LibGDX trong tương lai.

---

## 1. Nguyên tắc kiến trúc cốt lõi

### 1.1 Renderer Abstraction
* Không để business logic hoặc model lõi phụ thuộc trực tiếp vào Jetpack Compose Canvas, Android View, hoặc LibGDX.
* Các model như `RoomScene`, `DecorItem`, `PlacedItem`, `RoomTemplate` phải nằm ở core model/domain.
* Renderer chỉ nhận dữ liệu và vẽ. Renderer không quyết định nghiệp vụ.
* Mục tiêu là có thể thay `ComposeRenderer` bằng `LibGDXRenderer` mà không đổi database, repository hoặc ViewModel.

```kotlin
interface RoomRenderer {
    fun render(scene: RoomScene, camera: RoomCamera)
}
```

### 1.2 World Coordinates
* Tất cả vị trí item lưu bằng hệ tọa độ thế giới, không lưu bằng dp hoặc px.
* Room world size mặc định: 1000 x 1600.
* Renderer chịu trách nhiệm chuyển world coordinate sang screen coordinate.
* Không lưu kích thước phụ thuộc màn hình vào database.

```kotlin
object RoomWorld {
    const val DEFAULT_WIDTH = 1000f
    const val DEFAULT_HEIGHT = 1600f
}
```

### 1.3 Offline-first & Data-driven
* App phải hoạt động offline ở các tính năng chính: Editor, Save, Load, Collection.
* Item mặc định đọc từ JSON local.
* User room, placed items, custom imported items lưu bằng Room Database.
* UI là hàm phản chiếu state: `UI = f(State)`.

---

## 2. Tech Stack V1
* **Language:** Kotlin.
* **UI:** Jetpack Compose + Material 3.
* **Navigation:** Navigation Compose.
* **Database:** Room.
* **Preference:** DataStore.
* **Image loading:** Coil.
* **DI:** Hilt hoặc Koin, nhưng phải thống nhất từ đầu.
* **Concurrency:** Coroutines + Flow.
* **V1 không dùng** LibGDX, ML Kit, ONNX hoặc physics.

---

## 3. Cấu trúc package chuẩn
```
app
core
├── model
├── database
├── datastore
├── designsystem
├── renderer
├── asset
└── common

feature
├── home
├── editor
├── collection
├── store
├── profile
└── import_asset
```

---

## 4. Kotlin Coding Standards

### 4.1 Naming
* Class, Interface, Enum: `PascalCase`.
* Function, variable: `camelCase`.
* Constant: `UPPER_SNAKE_CASE`.
* Không dùng tiền tố `I` cho interface.
* Implementation đặt tên theo chức năng, ví dụ `WallOnlyPlacementRule`.

### 4.2 Async & Coroutine
* Dùng Coroutines và Flow thay cho callback truyền thống.
* `Dispatchers.IO` cho Room DB, đọc asset JSON, file I/O.
* `Dispatchers.Default` cho hit-test, matrix calculation, bitmap/mask processing.
* ViewModel chỉ launch coroutine bằng `viewModelScope`.
* Không block Main Thread.

---

## 5. Jetpack Compose Rules

### 5.1 Stateful / Stateless
* Route/Screen có thể giữ ViewModel và collect state.
* Component con phải stateless, nhận state qua parameter và bắn event qua lambda.
* Composable không query database trực tiếp.
* Composable không chứa business logic.

```kotlin
@Composable
fun EditorRoute(
    viewModel: EditorViewModel
) {
    val state = viewModel.uiState.collectAsStateWithLifecycle()
    EditorScreen(
        state = state.value,
        onEvent = viewModel::onEvent
    )
}
```

### 5.2 Performance
* Dùng `remember` cho tính toán đắt đỏ trong Composable.
* Dùng `derivedStateOf` cho state phụ thuộc thay đổi liên tục.
* Model truyền vào UI nên ổn định. Dùng `@Immutable` hoặc `@Stable` nếu phù hợp.
* Không đặt logic hit-test phức tạp trực tiếp trong Canvas block.
* Không tạo object nặng trong mỗi frame render.

---

## 6. MVI Rules

### 6.1 State / Event / Effect
* **State** = dữ liệu để render UI.
* **Event** = hành động của user.
* **Effect** = hành động một lần như toast, navigation, snackbar.
* Không dùng Effect để lưu dữ liệu lâu dài.

```kotlin
data class EditorUiState(
    val scene: RoomScene? = null,
    val selectedItemId: String? = null,
    val interactionMode: InteractionMode = InteractionMode.IDLE,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface EditorEvent {
    data class SelectItem(val itemId: String) : EditorEvent
    data class PlaceItem(val decorItemId: String, val x: Float, val y: Float) : EditorEvent
    data class MoveItem(val itemId: String, val x: Float, val y: Float) : EditorEvent
    data object SaveClicked : EditorEvent
}

sealed interface EditorEffect {
    data class ShowToast(val message: String) : EditorEffect
    data object NavigateBack : EditorEffect
}
```

### 6.2 Interaction Mode
* Không dùng nhiều boolean rời rạc như `isDragging`, `isReplacing`, `isSelecting`.
* Dùng một `InteractionMode` duy nhất để kiểm soát flow editor.

```kotlin
enum class InteractionMode {
    IDLE,
    PLACING_ITEM,
    SELECTING_ITEM,
    MOVING_ITEM,
    REPLACING_ITEM,
    PREVIEW_TEMPLATE
}
```

---

## 7. Editor Domain Model

```kotlin
enum class LayerType {
    BACKGROUND,
    WALL,
    FLOOR,
    FURNITURE,
    DESK_ITEM,
    PET,
    EFFECT
}

data class PlacedItem(
    val id: String,
    val itemId: String,
    val x: Float,
    val y: Float,
    val scale: Float,
    val rotation: Float,
    val layer: LayerType,
    val zIndex: Int,
    val locked: Boolean
)

data class RoomScene(
    val id: String,
    val templateId: String,
    val name: String,
    val width: Float = RoomWorld.DEFAULT_WIDTH,
    val height: Float = RoomWorld.DEFAULT_HEIGHT,
    val placedItems: List<PlacedItem>
)
```

---

## 8. Undo / Redo Rule
* Editor phải hỗ trợ undo/redo ở các thao tác lớn: place, move, delete, replace.
* Không clone state lung tung không kiểm soát.
* Mỗi thay đổi lớn nên đi qua `EditorCommand`.
* Giới hạn undo stack bằng `MAX_UNDO_STEPS`.

```kotlin
sealed interface EditorCommand {
    fun apply(scene: RoomScene): RoomScene
    fun undo(scene: RoomScene): RoomScene
}

const val MAX_UNDO_STEPS = 30
```

---

## 9. Room Database Rules
* Query đọc dữ liệu nên trả về `Flow<T>`.
* Insert/Update/Delete dùng `suspend`.
* Autosave bằng debounce 500ms - 1000ms.
* Không ghi database liên tục trên mỗi pixel drag.
* Scene lưu dạng entity rõ ràng hoặc snapshot JSON có version để migration.

```kotlin
private val saveStateTrigger = MutableSharedFlow<RoomScene>(replay = 0)

init {
    viewModelScope.launch {
        saveStateTrigger
            .debounce(1000)
            .collect { scene ->
                repository.saveScene(scene)
            }
    }
}
```

---

## 10. Asset System Rules
* Toàn bộ item mặc định định nghĩa bằng JSON local trong `assets/items/`.
* Không hardcode item trong UI.
* Ảnh item dùng PNG transparent.
* Asset có metadata: `id`, `name`, `category`, `layer`, `rarity`, `imagePath`, `defaultSize`, `anchor`.
* Coil dùng để load/cache image, không tự decode bitmap trên Main Thread.

```kotlin
data class DecorItem(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val layer: LayerType,
    val rarity: Rarity,
    val imagePath: String,
    val defaultWidth: Float,
    val defaultHeight: Float,
    val anchorX: Float,
    val anchorY: Float
)
```

---

## 11. Editor V1 Scope

### V1 phải làm
* Home, Collection, Editor, Store, Profile.
* Room Template.
* Place Item.
* Select Item.
* Move Item.
* Replace Item.
* Save Room.
* Load Room.
* Collection Progress.

### V1 không làm
* ML Kit.
* ONNX/TFLite background removal.
* LibGDX.
* Physics.
* Multiplayer.
* Cloud sync.
* Free rotate phức tạp.
* Collision phức tạp.

---

## 12. Definition of Done
* Code không chứa warning nghiêm trọng.
* Tuân thủ naming convention.
* Model tách biệt khỏi UI framework.
* Editor hoạt động offline.
* Save/Load hoạt động ổn định.
* Không giật lag khi select, move, preview và place item trên thiết bị Android tầm trung.
* Không hardcode màu/string/magic number trong màn hình chính.
* Composable lớn phải được tách component hợp lý.
* Mọi item mặc định đến từ asset catalog, không hardcode trong UI.
* Nếu task liên quan editor, phải kiểm tra không phá world coordinate và renderer abstraction.

---

## 13. Quy tắc làm việc với AI / Code Generator
* Trước khi sinh code, AI phải đọc `CODING_RULES.md`.
* Mọi code mới phải tuân thủ renderer abstraction.
* Không tự ý thêm dependency lớn như LibGDX, ML Kit, ONNX nếu chưa nằm trong scope.
* Không tự ý đổi kiến trúc feature-based.
* Nếu yêu cầu chưa rõ, phải hỏi lại trước khi code.
* Khi sửa bug, phải giải thích nguyên nhân và phạm vi thay đổi.

---
*Kết luận: `CODING_RULES.md` là tài liệu bắt buộc. Nếu code mới vi phạm tài liệu này, cần sửa lại trước khi merge.*
