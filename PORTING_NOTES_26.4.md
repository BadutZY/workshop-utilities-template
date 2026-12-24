# Porting notes: Minecraft 26.3 -> 26.4

Fitur dan fungsi mod TIDAK diubah; hanya penyesuaian kode/versi. Sumber referensi: primer migrasi NeoForged 26.3->26.4 (+ changelog),
blog Fabric untuk 26.4, source port 26.4 milik Curios dan JEI. Port ini dikerjakan TANPA bisa mengompilasi/menjalankan game,
jadi bagian "Perlu dicek" di bawah adalah tempat pertama yang dilihat bila ada error.

## Versi (gradle.properties, fabric.mod.json)
- minecraft_version 26.4, fabric_api_version 0.169.4+26.4, loader 0.20.1, Loom 1.19, Gradle 9.8.x, Java 25.
- JEI 32.5.0.12 (jei-26.4-fabric). REI belum punya build 26.4: plugin REI dikompilasi terhadap API 26.3 (rei_version tetap),
  dan `runClient` default memakai JEI. `-Prei=true` hanya bila REI 26.4 sudah ada (naikkan rei_version).
- fabric.mod.json: minecraft "~26.4" (juga menerima 26.4.1).

## Perubahan kode
- `ModMath.clamp` menggantikan `Mth.clamp` (dihapus): BackpackScreenHandler, BackpackScreen, PanelController.
- `Slot` kini butuh `Slot.Section`: semua slot di BackpackScreenHandler, PanelSupport, UpgradeTable/UpgradeEnchanting/Uncrafting/Disenchanting
  handler, ElytraSlot, WornBackpackSlot (EQUIPMENT / CONTAINER / INPUT / SECOND_INPUT / RESULT / FUEL / INVENTORY / HOTBAR).
- BackpackData/BackpackModuleData: parameter lookup menjadi `HolderGetter.Provider` (TagValueInput/Output di 26.4).
- Client registry: `MenuScreens.register` dan `BlockEntityRenderers.register` memakai `BuiltInClientRegistries` (WorkshopUtilitiesClient).
- `BooleanPropertiesAccessor` dihapus; `ConditionalPropertiesMixin` mendaftarkan `stores_enchantment` dan `mod_loaded` di akhir
  `ConditionalItemModelProperties#bootstrap` (registry client sudah beku saat onInitializeClient). mixins.json diperbarui.
- GUI: `RenderPipelines.GUI_TEXTURED` -> `GuiPipeline.TEXTURED`; override extractRenderState/extractBackground/extractLabels/extractContents
  hanya menerima `GuiGraphicsExtractor` (mouse dan partial tick dari `graphics.mouseX()/mouseY()/partialTicks()`).
- `hasClickedOutside(double, double)` (BackpackScreen, PanelHandledScreen, HandledScreenPanelMixin termasuk target redirect `(DD)Z`).
- `AbstractContainerScreen#extractTooltip` dihapus: tooltip slot modul dipindah ke `BackpackScreen#extractModuleTooltip`, dipanggil setelah
  `super.extractRenderState`, memakai `getHoveredSlot().slot()`.
- `AbstractWidget#visible` protected: tombol BackpackScreen memakai `workshop_utilities$setShown`.
- Slot kini punya `SlotWidget` yang dibangun dari posisi slot: `updateSlotWidgets()` dipanggil setelah slot digeser
  (BackpackScreen#layoutSlots, PanelController#placeSlots, CreativeInventoryScreenMixin#selectTab; invoker di HandledScreenAccessor).

## Perlu dicek bila ada masalah
1. `InventoryScreenMixin` / `CreativeInventoryScreenMixin#drawExtraSlots` memakai require = 0: bila InventoryScreen/CreativeModeInventoryScreen tidak lagi
   mendeklarasikan `extractBackground`, bingkai slot Backpack/Elytra tidak tergambar (mod tetap jalan).
2. Hover/klik slot di panel yang digeser (PanelController, BackpackScreen) bergantung pada `updateSlotWidgets`.
3. Tooltip modul menimpa tooltip slot vanilla lewat `setTooltipForNextFrame` (diasumsikan satu tooltip tertunda per frame).
4. Mixin HUD (InGameHudMixin), Lightmap, GameRenderer, cape/elytra layer tidak muncul di changelog 26.4 dan tidak diubah (sebagian require = 0).
5. Plugin REI belum bisa diuji di 26.4 (REI belum rilis).
