package com.example.model

import androidx.compose.ui.graphics.Color

data class CatColor(
    val id: String,
    val nameFa: String,
    val primaryColor: Color,
    val shadeColor: Color,
    val price: Int
)

data class CatAccessory(
    val id: String,
    val nameFa: String,
    val subtitleFa: String,
    val price: Int
)

data class CharacterSkin(
    val id: String,
    val nameFa: String,
    val subtitleFa: String,
    val price: Int,
    val recommendedColorId: String
)

data class PlayerProfile(
    val playerName: String = "بازیکن ۱",
    val coins: Int = 200,
    val selectedCharacterId: String = "cat",
    val selectedColorId: String = "orange",
    val selectedAccessoryId: String = "none",
    val unlockedCharacterIds: Set<String> = setOf("cat", "wolf", "koala"),
    val unlockedColorIds: Set<String> = setOf("orange", "blue", "coral", "mint"),
    val unlockedAccessoryIds: Set<String> = setOf("none"),
    val clearedStageIds: Set<String> = emptySet(),
    val showNamesAbovePlayers: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soloDuoCompanion: Boolean = true,
    val hudOpacity: Float = 0.45f,
    val hudScale: Float = 0.85f
)

object CosmeticCatalog {
    val characters: List<CharacterSkin> = listOf(
        CharacterSkin("cat", "گربه پیکو", "شخصیت کلاسیک بازی", 0, "orange"),
        CharacterSkin("wolf", "گرگ آلفا", "چابک با گوش‌های تیز گرگی", 0, "obsidian"),
        CharacterSkin("koala", "کوالا خوابالو", "گوش‌های پشمالو و بانمک", 0, "cyan"),
        CharacterSkin("ghost", "Simon Ghost", "نقاب جمجمه و هدست تاکتیکی", 90, "obsidian"),
        CharacterSkin("bunny", "خرگوش جهنده", "گوش‌های بلند خرگوشی", 60, "snow"),
        CharacterSkin("panda", "پاندا بامبو", "چشم‌های سیاه و گوش گرد", 75, "snow"),
        CharacterSkin("fox", "روباه زیرک", "سریع و باهوش با دم پشمالو", 80, "orange"),
        CharacterSkin("bat", "شوالیه تاریکی", "نقاب قهرمان شب", 120, "obsidian"),
        CharacterSkin("spider", "مرد عنکبوتی", "چشم‌های سفید و خطوط تار", 130, "coral"),
        CharacterSkin("plumber", "قهرمان قارچ‌خور", "کلاه لوله‌کش و سبیل معروف", 110, "coral"),
        CharacterSkin("cyber", "ربات سایبورگ", "عینک نئونی و آنتن دیجیتال", 140, "cyan"),
        CharacterSkin("spartan", "اسپارتان افسانه‌ای", "کلاه‌خود زره‌پوش فضایی", 160, "mint")
    )

    val colors: List<CatColor> = listOf(
        CatColor("orange", "نارنجی کلاسیک", Color(0xFFFF9F1C), Color(0xFFE07A00), 0),
        CatColor("blue", "آبی آسمانی", Color(0xFF3A86FF), Color(0xFF1D5FD1), 0),
        CatColor("coral", "قرمز مرجانی", Color(0xFFFF595E), Color(0xFFD6383E), 0),
        CatColor("mint", "سبز نعنایی", Color(0xFF2EC4B6), Color(0xFF1A968A), 0),
        CatColor("yellow", "زرد خورشیدی", Color(0xFFFFCA3A), Color(0xFFD99B00), 50),
        CatColor("purple", "بنفش سلطنتی", Color(0xFF8338EC), Color(0xFF5D1BB8), 75),
        CatColor("pink", "صورتی آدامسی", Color(0xFFFF6B9D), Color(0xFFD43F73), 75),
        CatColor("lime", "سبز لیمویی", Color(0xFF8AC926), Color(0xFF639A10), 90),
        CatColor("obsidian", "مشکی تاکتیکی", Color(0xFF343A40), Color(0xFF1B1E22), 100),
        CatColor("snow", "سفید برفی", Color(0xFFF8F9FA), Color(0xFFDCE2E8), 100),
        CatColor("cyan", "فیروزه‌ای نئون", Color(0xFF00BBF9), Color(0xFF0088C2), 130),
        CatColor("gold", "طلایی افسانه‌ای", Color(0xFFFFB703), Color(0xFFC98300), 200)
    )

    val accessories: List<CatAccessory> = listOf(
        CatAccessory("none", "بدون اکسسوری", "ظاهر خالص کاراکتر", 0),
        CatAccessory("bowtie", "پاپیون قرمز", "شیک و رسمی برای تیم", 40),
        CatAccessory("sunglasses", "عینک آفتابی", "خونسرد در سخت‌ترین مراحل", 60),
        CatAccessory("headphones", "هدفون گیمینگ", "آماده چالش موزیکال", 80),
        CatAccessory("ninja_band", "هدبند نینجا", "سریع و چابک مثل سایه", 95),
        CatAccessory("pirate_bandana", "دستمال دزد دریایی", "شکارچی کلیدهای طلایی", 110),
        CatAccessory("wizard_hat", "کلاه جادوگر", "جادوی همکاری تیمی", 125),
        CatAccessory("top_hat", "کلاه شعبده‌بازی", "پرش‌های حیرت‌انگیز", 135),
        CatAccessory("devil_horns", "شاخ شیطونی", "مناسب کرم‌ریزی دوستانه!", 145),
        CatAccessory("halo", "هاله فرشته", "هم‌تیمی مهربان و کمک‌کار", 160),
        CatAccessory("tiny_wings", "بال‌های کوچک", "پرواز سبک‌بال روی سرها", 185),
        CatAccessory("crown", "تاج پادشاهی", "فرمانده کلید و در خروج", 240)
    )

    fun characterById(id: String): CharacterSkin =
        characters.find { it.id == id } ?: characters.first()

    fun colorById(id: String): CatColor =
        colors.find { it.id == id } ?: colors.first()

    fun accessoryById(id: String): CatAccessory =
        accessories.find { it.id == id } ?: accessories.first()
}
