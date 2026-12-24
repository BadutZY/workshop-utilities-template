# Catatan porting 26.1 -> 26.2

Fitur/fungsi mod TIDAK diubah. Hanya versi dependensi dan nama API yang berubah.
PENTING: hasil ini ditulis tanpa bisa dikompilasi/dijalankan (lingkungan penulis tidak punya JDK 25, akses Maven, maupun jar Minecraft).
Nama API dicocokkan dengan primer migrasi NeoForged 26.1.x->26.2, blog Fabric 26.2, dan laporan port mod lain yang sudah diuji di 26.2.

## Build
- gradle.properties: minecraft 26.2, Fabric API 0.161.0+26.2, REI 26.2.820, JEI 26.2 / 30.47.0.238
  (Loom, Loader, Gradle tidak diubah; Loom >=1.17 sudah cukup untuk 26.2).
- build.gradle: Architectury (compileOnly, untuk API REI) 21.1.12.
- fabric.mod.json: minecraft "~26.2".

## Kode
- ThunderSlash: EntityType.LIGHTNING_BOLT -> EntityTypes.LIGHTNING_BOLT
- FloorSleep: Blocks.RED_BED -> Blocks.BED.pick(DyeColor.RED) (blok berwarna kini ColorCollection)
- ChatFormatting kini "digunduli" (tidak punya warna): semua .withStyle(ChatFormatting.X) diganti .withColor(<RGB sama persis>)
  (italic lewat .withStyle(style -> style.withItalic(true))). Tampilan tooltip tidak berubah.
- InGameHudMixin: HUD dalam game pindah dari Gui ke Hud -> target {Hud, Gui}; nama method + regex cadangan (require = 0).
- GameRendererMixin: getNightVisionScale -> nightVisionScale (kedua nama dicantumkan, require = 0).
- Data pack (advancement/enchantment/recipe/loot) dicek: tidak memakai entity predicate, jadi tidak perlu perubahan format.

## Titik yang paling mungkin perlu penyesuaian setelah ./gradlew build
1. Plugin JEI (versi API loncat 29 -> 30) dan REI: error kompilasi di src/client/.../compat/ bila API berubah.
2. Blocks.BED.pick(...) / EntityTypes: bila nama beda, compiler akan langsung menunjuk barisnya.
3. Mixin HUD & night vision memakai require = 0: bila fitur Water Breathing (bubble) / Night Vision tidak aktif, cek log Mixin.
4. Mixin utama memakai defaultRequire 1: bila ada "InjectionError" saat start, nama method vanilla tersebut berubah di 26.2.
Tes: semua meja, GUI backpack, tidur di lantai, night vision, bubble HUD, backpack/elytra di model pemain, REI/JEI.

## Perbaikan setelah build pertama
- ToolEnchantments: BlockTags.*_ORES hilang di 26.2 -> TagKey dibuat dari id tag vanilla (minecraft:coal_ores dst), perilaku sama.
- WorkshopUtilitiesClient: I18n.exists(key) hilang -> Language.getInstance().has(key).

## Sinkronisasi dengan versi 26.1 (pembersihan)
Upload 26.2 sebelumnya bercampur dengan nama API lama (ClickType, net.minecraft.world.container.*, TagKey.of, ItemStack.areEqual,
Tooltip.of, drawIcon, net.minecraft.util.ChatFormatting, sprite slot kosong lama, VanillaScreenBackgroundMixin versi lama).
Sekarang basis kode = versi 26.1 (fitur identik), ditambah HANYA perubahan API 26.2 di atas:
- Dikembalikan ke kode 26.1: ScreenHandlerPanelMixin, BackpackScreenHandler, PanelHost, PanelSupport, PanelController,
  PanelHandledScreen, ArcaneJeiPlugin, VanillaScreenBackgroundMixin, BackpackScreen (selain warna).
- BackpackScreen & ArcaneCompat: ChatFormatting -> withColor, I18n.exists -> Language.getInstance().has (sama seperti file lain).
- Tidak ada fitur yang ditambah/dihapus; daftar file src identik dengan 26.1.
- README: versi Fabric API / JEI / REI disesuaikan ke 26.2.
