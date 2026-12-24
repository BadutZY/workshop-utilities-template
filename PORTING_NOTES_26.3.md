# Catatan porting 26.2 -> 26.3

Fitur/fungsi mod TIDAK diubah. Hanya versi dependensi dan nama/cara pakai API yang berubah.
PENTING: hasil ini ditulis TANPA bisa dikompilasi/dijalankan (lingkungan penulis tidak punya akses Maven Fabric maupun jar Minecraft 26.3).
Dicocokkan dengan primer migrasi NeoForged 26.2->26.3, blog Fabric 26.3, dan laporan port mod lain yang sudah jalan di 26.3.

## Build
- gradle.properties: minecraft 26.3, Fabric API 0.165.0+26.3, REI 26.3.824, JEI 26.3 / 31.0.0.11 (API JEI loncat 30 -> 31), Architectury (compileOnly untuk API REI) 22.0.5.
- Loom, Loader, Gradle tidak diubah (Loom >= 1.17, Gradle >= 9.6, Loader >= 0.19.5 sudah terpenuhi).
- fabric.mod.json: minecraft "~26.3".

## Kode
- Input (GLFW diganti SDL): `GLFW.GLFW_KEY_B` -> `InputConstants.KEY_B`, `Type.KEYSYM` -> `Type.KEYBOARD`; import `org.lwjgl.glfw.GLFW` dihapus.
  Tombol kiri mouse (`button == 0`) -> `InputConstants.MOUSE_BUTTON_LEFT` (nomor tombol mouse berubah di SDL): BackpackScreen, UpgradeEnchantingScreen, PanelController.
- BackpackFeatureRenderer: `PoseStack.mulPose(Axis.ZP.rotationDegrees(180))` -> `rotateDegrees(Axis.ZP, 180)`.
- Block: `CODEC` + `codec()` dihapus dari UncraftingTableBlock dan UpgradeEnchantingTableBlock (sistem codec Block dihapus vanilla).
- Bahan bakar Backpack (Furnace/Blast Furnace/Smoker Module): `Level.fuelValues()` / `FuelValues` dihapus; diganti item component `COOKING_FUEL`.
  `isFuel` = cek component (aman di client). Waktu bakar di server = `AbstractFurnaceBlockEntity.getBurnDuration(ServerLevel, ItemStack)` milik vanilla,
  dipanggil lewat mixin invoker baru `AbstractFurnaceInvoker` pada Furnace sementara, jadi angkanya sama dengan vanilla (batu bara 1600, dst).

## Titik yang paling mungkin perlu penyesuaian setelah ./gradlew build
1. `AbstractFurnaceInvoker` (method `getBurnDuration(ServerLevel, ItemStack)` dianggap protected instance). Bila nama/parameter beda -> error saat start (InvalidInjection/Accessor) - sesuaikan tanda tangan.
2. `ModAdvancements.grant`: `server.getAdvancements().get(Identifier)` - advancement kini bagian dari reloadable registry; bila method hilang, ambil lewat registry advancement server.
3. `ShapedRecipeMixin` / `BackpackUpgradeRecipe` / `ModRecipes`: resep kini reloadable datapack registry; cek serializer dan target mixin.
4. Mixin client (HUD bubble, night vision, renderer) memakai require = 0: bila fitur tidak aktif, cek log Mixin.
5. Plugin JEI (API 30 -> 31) dan REI di src/client/.../compat/: error kompilasi mungkin muncul bila API berubah.
6. Renderer meja enchanting (UpgradeEnchantingTableRenderer) - rendering 26.3 banyak berubah (OIT, Renderpearl, CrumblingOverlay).
7. Versi JEI `31.0.0.11` dan Fabric API `0.165.0+26.3` diambil dari laporan pihak lain; bila Gradle gagal resolve, cek versi terbaru di maven masing-masing.
Tes: semua meja, GUI backpack (scrollbar & klik mouse), tombol B, Furnace/Blast/Smoker Module, tidur di lantai, night vision, bubble HUD, backpack/elytra di model pemain, REI/JEI.
