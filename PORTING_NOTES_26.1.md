# Catatan porting 1.21.11 -> 26.1

Hasil port ini ditulis TANPA bisa dikompilasi (lingkungan penulis tidak punya Java 25 maupun akses Maven Fabric).
Nama API dicocokkan dengan source resmi Fabric API 26.1, NeoForge 26.1.x, REI 26.1, JEI 26.1 dan primer migrasi NeoForge.
Fitur/fungsi mod TIDAK diubah; yang berubah hanya nama kelas/method dan cara memanggil API.

## Cara memverifikasi
1. `./gradlew build` (JDK 25). Perbaiki error kompilasi yang tersisa (kemungkinan kecil, lihat daftar di bawah).
2. `./gradlew runClient`, lalu cek: semua meja, GUI backpack, tidur di lantai (Bed Module), night vision, air bubble HUD,
   backpack/elytra di model pemain, slot ekstra di inventory & Creative, REI/JEI.

## Perubahan utama
- Build: Loom `net.fabricmc.fabric-loom` 1.19-SNAPSHOT, tanpa mapping (Mojang names), Java 25, Gradle 9.8.2,
  Loader 0.20.1, Fabric API 0.145.1+26.1, REI 26.1.+, JEI 26.1.2 (artifact JEI memakai nomor 26.1.2).
- Semua nama Yarn -> nama resmi Mojang; GUI memakai GuiGraphicsExtractor (`extractRenderState`, `extractBackground`, `extractLabels`).
- Resep Backpack Upgrade: serializer baru (`MapCodec.unit` + `StreamCodec.unit`), `assemble(CraftingInput)`.
- Tidur di lantai: waktu diatur lewat world clock (`ClockTimeMarkers.WAKE_UP_FROM_SLEEP`), bukan `setTimeOfDay`.
- BackpackScreen: `imageWidth/imageHeight` kini final di vanilla -> diubah lewat accessor `@Mutable` (HandledScreenAccessor).
- Pesan overlay: `displayClientMessage(x, true)` -> `sendOverlayMessage(x)`.

## Bagian yang paling mungkin perlu penyesuaian setelah build/run
Nama berikut tidak ditemukan di source referensi, hanya berdasarkan pengetahuan Mojang mapping:
- Mixin: `LivingEntity.checkTotemDeathProtection`, `Entity.isIgnoringBlockTriggers`, `GameRenderer.getNightVisionScale`,
  `LightmapRenderStateExtractor.extract` (night vision), `Gui.extractPlayerHealth/extractAirBubbles/extractAirLevel` (air bubble HUD).
  Semua mixin ini memakai `require = 0`, jadi bila nama salah game tetap jalan tetapi fiturnya tidak aktif (cek log Mixin).
- API: `LightningBolt.setCause`, `LivingEntityRenderer.getOverlayCoords`, `Block.getDrops`, `ServerLevel.setWeatherParameters`,
  `Slot.getContainerSlot`, `NeutralMob.getPersistentAngerTarget`, `ConditionalItemModelProperty.get/type`.
- Kelas: StringSplitter, LightmapRenderStateExtractor, EnchantTableRenderState, WingsLayer, TransientCraftingContainer, DataSlot.
- Resep `backpack_upgrade.json`: field `"category": "equipment"` kini diabaikan oleh codec baru (kategori recipe book bisa berbeda).
