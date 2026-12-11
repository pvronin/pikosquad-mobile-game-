package com.example.data

import com.example.model.BallDef
import com.example.model.BallGoalDef
import com.example.model.ButtonDef
import com.example.model.CounterBlockDef
import com.example.model.DarkModeDef
import com.example.model.GateDef
import com.example.model.GravityPadDef
import com.example.model.HazardDef
import com.example.model.HazardType
import com.example.model.LevelDefinition
import com.example.model.MoveAxis
import com.example.model.PlatformDef
import com.example.model.PlatformType
import com.example.model.PortalPairDef
import com.example.model.PushBoxDef
import com.example.model.ScalePadDef
import com.example.model.SeasonDefinition
import com.example.model.SeasonTheme
import com.example.model.WindZoneDef

object LevelCatalog {

    val seasons: List<SeasonDefinition> = listOf(
        SeasonDefinition(
            id = "s1",
            number = 1,
            titleFa = "فصل ۱: کلاسیک و همبستگی",
            subtitleFa = "پرش متناوب، طناب تیمی و بلوک شمارشی",
            mechanicHighlightFa = "بلوک‌های قرمز/آبی با هر پرش جابه‌جا می‌شوند و طناب هم‌تیمی‌ها را به هم وصل می‌کند!",
            theme = SeasonTheme.CLASSIC_MEADOW,
            accentColorHex = 0xFFFF9F1CL,
            bgTopHex = 0xFFFFFDF5L,
            bgBottomHex = 0xFFFFF3D6L,
            blockColorHex = 0xFFFF9F1CL,
            blockShadeHex = 0xFFE07A00L
        ),
        SeasonDefinition(
            id = "s2",
            number = 2,
            titleFa = "فصل ۲: پارک توپ و یخ",
            subtitleFa = "فوتبال پلتفرمی، فنر، یخ و طوفان",
            mechanicHighlightFa = "توپ جهنده را با پاس‌کاری و فنر وارد سبد هدف کنید تا دروازه‌ها باز شوند!",
            theme = SeasonTheme.FROST_WIND,
            accentColorHex = 0xFF00BBF9L,
            bgTopHex = 0xFFF2FAFFL,
            bgBottomHex = 0xFFD9F0FFL,
            blockColorHex = 0xFF3A86FFL,
            blockShadeHex = 0xFF1D5FD1L
        ),
        SeasonDefinition(
            id = "s3",
            number = 3,
            titleFa = "فصل ۳: بازی نور و سایه",
            subtitleFa = "چراغ خاموش (حرکت فقط در تاریکی) و لیزر",
            mechanicHighlightFa = "وقتی چشم ناظر روشن است حرکت نکنید! فقط در تاریکی بدوید و بپرید!",
            theme = SeasonTheme.LASER_FACTORY,
            accentColorHex = 0xFFFF595EL,
            bgTopHex = 0xFFFFF5F6L,
            bgBottomHex = 0xFFFFE0E3L,
            blockColorHex = 0xFF4A4E69L,
            blockShadeHex = 0xFF22223BL
        ),
        SeasonDefinition(
            id = "s4",
            number = 4,
            titleFa = "فصل ۴: دنیای کوچک، غول و پورتال",
            subtitleFa = "تغییر اندازه موشی و غول‌پیکر، جاذبه معکوس",
            mechanicHighlightFa = "برای رد شدن از سوراخ موش کوچک شوید و برای دکمه‌های سنگین غول شوید!",
            theme = SeasonTheme.GRAVITY_PORTALS,
            accentColorHex = 0xFF8338ECL,
            bgTopHex = 0xFFF7F2FFL,
            bgBottomHex = 0xFFE8DBFFL,
            blockColorHex = 0xFF8338ECL,
            blockShadeHex = 0xFF5D1BB8L
        ),
        SeasonDefinition(
            id = "s5",
            number = 5,
            titleFa = "فصل ۵: آخرین پارک (چالش نهایی)",
            subtitleFa = "ترکیب طناب، تاریکی، توپ، تغییر اندازه و جاذبه",
            mechanicHighlightFa = "آزمون نهایی پیکو: ترکیب تمام مکانیک‌های خلاقانه در مراحل افسانه‌ای!",
            theme = SeasonTheme.DARK_TETHER,
            accentColorHex = 0xFF2EC4B6L,
            bgTopHex = 0xFFEEF7F6L,
            bgBottomHex = 0xFFD0ECE9L,
            blockColorHex = 0xFF2B2D42L,
            blockShadeHex = 0xFF161724L
        )
    )

    val levels: List<LevelDefinition> = PikoWorldLevels.levels

    fun seasonById(id: String): SeasonDefinition =
        seasons.find { it.id == id } ?: seasons.first()

    fun levelsForSeason(seasonId: String): List<LevelDefinition> =
        levels.filter { it.seasonId == seasonId }.sortedBy { it.stageNumber }

    fun levelById(id: String): LevelDefinition =
        levels.find { it.id == id } ?: levels.first()

    fun nextLevel(currentLevelId: String): LevelDefinition? {
        val idx = levels.indexOfFirst { it.id == currentLevelId }
        return if (idx in 0 until levels.lastIndex) levels[idx + 1] else null
    }
}
