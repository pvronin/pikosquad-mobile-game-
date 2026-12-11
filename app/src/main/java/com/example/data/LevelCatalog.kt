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

    val levels: List<LevelDefinition> = listOf(
        // ================= SEASON 1: CLASSIC & CO-OP =================
        LevelDefinition(
            id = "s1_l1",
            seasonId = "s1",
            stageNumber = 1,
            titleFa = "معمای کلید و پل",
            hintFa = "جعبه را روی دکمه بگذارید تا پل باز بماند، سپس بالا بروید و کلید را بگیرید",
            worldWidth = 1780f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1140f,
            keyY = 275f,
            doorX = 1610f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 680f, 100f),
                PlatformDef("p_box_step", 160f, 520f, 160f, 26f),
                PlatformDef("f2", 980f, 620f, 800f, 100f),
                PlatformDef("p_up1", 1000f, 520f, 140f, 26f),
                PlatformDef("p_up2", 1160f, 425f, 150f, 26f),
                PlatformDef("p_key", 1070f, 330f, 170f, 26f)
            ),
            boxes = listOf(
                PushBoxDef("bx_s1", 210f, 464f, width = 56f, height = 56f, requiredPlayers = 1)
            ),
            buttons = listOf(
                ButtonDef("b_bridge", 540f, 608f, width = 72f, requiredPlayers = 1, isToggle = false, targetGateIds = listOf("br_s1"), colorHex = 0xFFFF595EL),
                ButtonDef("b_gate", 1360f, 608f, width = 68f, requiredPlayers = 1, isToggle = true, targetGateIds = listOf("gt_s1"), colorHex = 0xFF3A86FFL)
            ),
            gates = listOf(
                GateDef("br_s1", 680f, 620f, 300f, 26f, startsOpen = false, isBridge = true, colorHex = 0xFFFF595EL),
                GateDef("gt_s1", 1500f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFF3A86FFL)
            )
        ),
        LevelDefinition(
            id = "s1_l2",
            seasonId = "s1",
            stageNumber = 2,
            titleFa = "پرش متناوب قرمز و آبی",
            hintFa = "با هر پرش سکوهای قرمز و آبی جابه‌جا می‌شوند! با ریتم بپرید",
            worldWidth = 1920f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1140f,
            keyY = 235f,
            doorX = 1750f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 340f, 100f, PlatformType.SOLID),
                // Alternating Red (FLIP_A) -> Blue (FLIP_B) -> Red -> Blue -> Solid Key Balcony
                PlatformDef("fa1", 370f, 560f, 150f, 26f, PlatformType.FLIP_A),
                PlatformDef("fb1", 560f, 490f, 150f, 26f, PlatformType.FLIP_B),
                PlatformDef("fa2", 750f, 420f, 150f, 26f, PlatformType.FLIP_A),
                PlatformDef("fb2", 940f, 355f, 150f, 26f, PlatformType.FLIP_B),
                PlatformDef("p_mid", 1090f, 295f, 180f, 26f, PlatformType.SOLID),
                // Return descent + Flip Barrier wall
                PlatformDef("fb3", 1310f, 410f, 150f, 26f, PlatformType.FLIP_B),
                PlatformDef("fa3", 1490f, 510f, 140f, 26f, PlatformType.FLIP_A),
                PlatformDef("f2", 1590f, 620f, 330f, 100f, PlatformType.SOLID)
            ),
            hazards = listOf(
                HazardDef("sp_pit", 345f, 680f, 1240f, 24f, HazardType.SPIKE)
            )
        ),
        LevelDefinition(
            id = "s1_l3",
            seasonId = "s1",
            stageNumber = 3,
            titleFa = "طناب همبستگی",
            hintFa = "همه با طناب به هم وصلند! همزمان بپرید تا کلید پایین و دکمه را بگیرید",
            worldWidth = 1940f,
            spawnX = 70f,
            spawnY = 440f,
            keyX = 955f,
            keyY = 555f,
            doorX = 1770f,
            doorY = 438f,
            tetherMaxDist = 185f,
            platforms = listOf(
                PlatformDef("f1", 0f, 520f, 420f, 200f),
                PlatformDef("p_gap1", 495f, 520f, 190f, 26f),
                // Sunken key pocket with safe exit stairs
                PlatformDef("p_pocket_l", 750f, 520f, 110f, 26f),
                PlatformDef("p_pocket_bot", 860f, 610f, 220f, 110f),
                PlatformDef("p_pocket_r", 1080f, 520f, 160f, 26f),
                PlatformDef("p_coop_plat", 1290f, 520f, 240f, 26f),
                PlatformDef("f2", 1590f, 520f, 350f, 200f)
            ),
            boxes = listOf(
                PushBoxDef("bx_rope", 1310f, 464f, width = 56f, height = 56f, requiredPlayers = 2)
            ),
            buttons = listOf(
                ButtonDef("b_rope", 1455f, 508f, width = 66f, requiredPlayers = 1, isToggle = true, targetGateIds = listOf("gt_rope"), colorHex = 0xFF2EC4B6L)
            ),
            gates = listOf(
                GateDef("gt_rope", 1680f, 360f, 28f, 160f, startsOpen = false, isBridge = false, colorHex = 0xFF2EC4B6L)
            )
        ),
        LevelDefinition(
            id = "s1_l4",
            seasonId = "s1",
            stageNumber = 4,
            titleFa = "بلوک شمارشی و آسانسور",
            hintFa = "از پله‌ها بالا بروید، بلوک شماره‌دار سقف را بشکنید و کلید داخل اتاقک را بردارید",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 765f,
            keyY = 562f,
            doorX = 1800f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 980f, 100f),
                PlatformDef("p_step_a", 500f, 520f, 130f, 26f),
                PlatformDef("vault_l", 660f, 420f, 26f, 200f),
                PlatformDef("vault_r", 890f, 420f, 26f, 200f),
                PlatformDef("vault_roof_l", 660f, 420f, 70f, 26f),
                PlatformDef("vault_roof_r", 840f, 420f, 76f, 26f),
                PlatformDef("vault_in_step", 805f, 520f, 85f, 24f),
                // Moving elevator bridging to the exit deck
                PlatformDef("m_elev", 1010f, 590f, 150f, 26f, PlatformType.MOVING, MoveAxis.HORIZONTAL, moveRange = 210f, moveSpeed = 1.45f),
                PlatformDef("f2", 1380f, 620f, 600f, 100f)
            ),
            counterBlocks = listOf(
                // Roof plug over the sealed key vault (jump onto y=420 from p_step_a and stomp 5x!)
                CounterBlockDef("cb_1", 730f, 412f, width = 110f, height = 34f, targetCount = 5, colorHex = 0xFFFFCA3AL),
                // Stomp block on exit platform blocking path to switch
                CounterBlockDef("cb_2", 1560f, 560f, width = 62f, height = 60f, targetCount = 4, colorHex = 0xFFFF595EL)
            ),
            buttons = listOf(
                ButtonDef("b_s1_4", 1680f, 608f, requiredPlayers = 2, isToggle = true, targetGateIds = listOf("g_s1_4"), colorHex = 0xFFFF9F1CL)
            ),
            gates = listOf(
                GateDef("g_s1_4", 1745f, 450f, 24f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFFFF9F1CL)
            )
        ),

        // ================= SEASON 2: BALL PARK, FROST & WIND =================
        LevelDefinition(
            id = "s2_l1",
            seasonId = "s2",
            stageNumber = 1,
            titleFa = "پارک توپ و دروازه",
            hintFa = "توپ را روی یخ هدایت کنید و با فنر داخل سبد هدف بیندازید!",
            worldWidth = 1920f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1360f,
            keyY = 300f,
            doorX = 1740f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 700f, 100f, PlatformType.ICE),
                PlatformDef("b_mid", 730f, 594f, 120f, 26f, PlatformType.BOUNCE, bounceVelocity = -880f),
                PlatformDef("f2", 890f, 620f, 1030f, 100f, PlatformType.ICE),
                PlatformDef("p_goal_shelf", 1040f, 480f, 210f, 26f, PlatformType.SOLID),
                PlatformDef("p_key_plat", 1290f, 365f, 190f, 26f, PlatformType.SOLID),
                // Backstop behind goal so ball stays nicely in scoring zone
                PlatformDef("backstop", 1230f, 380f, 24f, 100f, PlatformType.SOLID)
            ),
            balls = listOf(
                BallDef("ball1", 260f, 550f, radius = 24f, bounciness = 0.76f, colorHex = 0xFFFF595EL)
            ),
            ballGoals = listOf(
                BallGoalDef("goal1", 1110f, 424f, width = 76f, height = 56f, targetGateIds = listOf("g_ball1"), colorHex = 0xFF2EC4B6L)
            ),
            gates = listOf(
                GateDef("g_ball1", 1580f, 440f, 28f, 180f, startsOpen = false, isBridge = false, colorHex = 0xFF2EC4B6L)
            )
        ),
        LevelDefinition(
            id = "s2_l2",
            seasonId = "s2",
            stageNumber = 2,
            titleFa = "توپ در تونل باد",
            hintFa = "توپ را داخل جریان باد صعودی ببرید تا بالا برود و قفل کلید باز شود",
            worldWidth = 1960f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1520f,
            keyY = 230f,
            doorX = 1790f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 1960f, 100f, PlatformType.ICE),
                PlatformDef("p_wind_top", 670f, 380f, 340f, 26f, PlatformType.SOLID),
                PlatformDef("p_goal_wall", 1000f, 270f, 26f, 136f, PlatformType.SOLID),
                PlatformDef("p_key_l", 1240f, 360f, 180f, 26f, PlatformType.ICE),
                PlatformDef("p_key_r", 1460f, 290f, 200f, 26f, PlatformType.SOLID)
            ),
            windZones = listOf(
                WindZoneDef("w_ball_up", 410f, 180f, 220f, 440f, forceX = 75f, forceY = -1820f)
            ),
            balls = listOf(
                BallDef("ball_wind", 220f, 550f, radius = 24f, bounciness = 0.74f, colorHex = 0xFF00BBF9L)
            ),
            ballGoals = listOf(
                BallGoalDef("goal_wind", 895f, 324f, width = 76f, height = 56f, disablesHazardIds = listOf("las_key"), targetGateIds = listOf("g_wind"), colorHex = 0xFFFF9F1CL)
            ),
            hazards = listOf(
                HazardDef("las_key", 1435f, 150f, 18f, 210f, HazardType.LASER_V)
            ),
            gates = listOf(
                GateDef("g_wind", 1680f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFFFF9F1CL)
            )
        ),
        LevelDefinition(
            id = "s2_l3",
            seasonId = "s2",
            stageNumber = 3,
            titleFa = "طناب روی پل یخی متناوب",
            hintFa = "با طناب روی یخ سر بخورید و با پرش‌های هماهنگ پل قرمز و آبی را عوض کنید!",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1230f,
            keyY = 260f,
            doorX = 1810f,
            doorY = 538f,
            tetherMaxDist = 195f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 360f, 100f, PlatformType.ICE),
                PlatformDef("fa_ice", 400f, 550f, 170f, 26f, PlatformType.FLIP_A),
                PlatformDef("fb_ice", 610f, 480f, 170f, 26f, PlatformType.FLIP_B),
                PlatformDef("ice_mid", 820f, 480f, 250f, 26f, PlatformType.ICE),
                PlatformDef("fa_hi", 1090f, 390f, 150f, 26f, PlatformType.FLIP_A),
                PlatformDef("p_key_balc", 1180f, 315f, 190f, 26f, PlatformType.SOLID),
                PlatformDef("fb_down", 1410f, 440f, 160f, 26f, PlatformType.FLIP_B),
                PlatformDef("f2", 1590f, 620f, 390f, 100f, PlatformType.ICE)
            ),
            hazards = listOf(
                HazardDef("sp_ice", 370f, 680f, 1210f, 24f, HazardType.SPIKE)
            )
        ),
        LevelDefinition(
            id = "s2_l4",
            seasonId = "s2",
            stageNumber = 4,
            titleFa = "طوفان شکننده و سبد فنری",
            hintFa = "توپ را با فنر از روی تیغه‌ها بفرستید و از سکوهای شکننده مقابل باد بگذرید",
            worldWidth = 2120f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1480f,
            keyY = 285f,
            doorX = 1940f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 560f, 100f, PlatformType.ICE),
                PlatformDef("b_launch", 430f, 594f, 110f, 26f, PlatformType.BOUNCE, bounceVelocity = -900f),
                PlatformDef("c1", 600f, 535f, 135f, 26f, PlatformType.CRUMBLING),
                PlatformDef("c2", 790f, 480f, 135f, 26f, PlatformType.CRUMBLING),
                PlatformDef("p_goal", 970f, 450f, 260f, 26f, PlatformType.SOLID),
                PlatformDef("p_wall_b", 1210f, 330f, 24f, 120f, PlatformType.SOLID),
                PlatformDef("p_hi", 1380f, 345f, 220f, 26f, PlatformType.SOLID),
                PlatformDef("f2", 1280f, 620f, 840f, 100f, PlatformType.SOLID)
            ),
            balls = listOf(
                BallDef("b_storm", 230f, 550f, radius = 24f, bounciness = 0.78f, colorHex = 0xFFFFCA3AL)
            ),
            ballGoals = listOf(
                BallGoalDef("g_storm", 1110f, 394f, width = 76f, height = 56f, disablesHazardIds = listOf("las_storm"), targetGateIds = listOf("gate_storm"), colorHex = 0xFF00BBF9L)
            ),
            windZones = listOf(
                WindZoneDef("w_head_s2", 1580f, 360f, 220f, 260f, forceX = -320f, forceY = 0f)
            ),
            hazards = listOf(
                HazardDef("sp_gap", 570f, 675f, 700f, 24f, HazardType.SPIKE),
                HazardDef("las_storm", 1790f, 410f, 18f, 210f, HazardType.LASER_V)
            ),
            gates = listOf(
                GateDef("gate_storm", 1840f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFF00BBF9L)
            )
        ),

        // ================= SEASON 3: LIGHTS OUT & SHADOW =================
        LevelDefinition(
            id = "s3_l1",
            seasonId = "s3",
            stageNumber = 1,
            titleFa = "چراغ خاموش! (ایست در نور)",
            hintFa = "فقط وقتی چراغ خاموش است حرکت کنید! تا چشم باز شد بی‌حرکت بایستید",
            worldWidth = 1860f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1120f,
            keyY = 285f,
            doorX = 1690f,
            doorY = 538f,
            darkMode = DarkModeDef(
                alwaysDark = false,
                watcherCycle = true,
                darkDurationMs = 3400L,
                warningMs = 750L,
                lightDurationMs = 1900L
            ),
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 760f, 100f),
                PlatformDef("p1", 620f, 520f, 150f, 26f),
                PlatformDef("p2", 810f, 430f, 170f, 26f),
                PlatformDef("p_key", 1030f, 345f, 210f, 26f),
                PlatformDef("f2", 900f, 620f, 960f, 100f)
            ),
            hazards = listOf(
                HazardDef("sp_s3_1", 770f, 675f, 120f, 25f, HazardType.SPIKE),
                HazardDef("sp_s3_2", 1360f, 598f, 80f, 22f, HazardType.SPIKE)
            )
        ),
        LevelDefinition(
            id = "s3_l2",
            seasonId = "s3",
            stageNumber = 2,
            titleFa = "تاریکی مطلق و لیزرها",
            hintFa = "در تاریکی کلید را بردارید، بلوک شمارشی سقف اتاقک را بشکنید و لیزر دروازه را قطع کنید",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1120f,
            keyY = 275f,
            doorX = 1810f,
            doorY = 538f,
            darkMode = DarkModeDef(alwaysDark = true, watcherCycle = false),
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 820f, 100f),
                PlatformDef("p1", 630f, 520f, 140f, 26f),
                PlatformDef("p2", 810f, 430f, 170f, 26f),
                PlatformDef("p3", 1030f, 335f, 220f, 26f),
                PlatformDef("f2", 960f, 620f, 1020f, 100f),
                PlatformDef("p_dark_step", 1250f, 520f, 120f, 26f),
                PlatformDef("dv_l", 1390f, 420f, 26f, 200f),
                PlatformDef("dv_r", 1600f, 420f, 26f, 200f),
                PlatformDef("dv_roof_l", 1390f, 420f, 60f, 26f),
                PlatformDef("dv_roof_r", 1550f, 420f, 76f, 26f),
                PlatformDef("dv_in_step", 1515f, 520f, 85f, 24f)
            ),
            counterBlocks = listOf(
                CounterBlockDef("cb_dark", 1450f, 412f, width = 100f, height = 34f, targetCount = 3, colorHex = 0xFFFFCA3AL)
            ),
            buttons = listOf(
                ButtonDef("b_dark", 1455f, 608f, requiredPlayers = 1, isToggle = true, disablesHazardIds = listOf("las_dark_door"), colorHex = 0xFF2EC4B6L)
            ),
            hazards = listOf(
                HazardDef("las_cycle", 460f, 420f, 18f, 200f, HazardType.LASER_V, cycleOnMs = 1200L, cycleOffMs = 1500L),
                HazardDef("sp_dark", 830f, 675f, 120f, 25f, HazardType.SPIKE),
                HazardDef("las_dark_door", 1680f, 400f, 18f, 220f, HazardType.LASER_V)
            )
        ),
        LevelDefinition(
            id = "s3_l3",
            seasonId = "s3",
            stageNumber = 3,
            titleFa = "پل شکننده و بلوک متناوب",
            hintFa = "قبل از شکستن سکوها به بلوک قرمز یا آبی بعدی بپرید و لیزر را قطع کنید",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1250f,
            keyY = 260f,
            doorX = 1810f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 360f, 100f),
                PlatformDef("c1", 400f, 560f, 130f, 26f, PlatformType.CRUMBLING),
                PlatformDef("fa_s3", 580f, 480f, 150f, 26f, PlatformType.FLIP_A),
                PlatformDef("fb_s3", 780f, 400f, 150f, 26f, PlatformType.FLIP_B),
                PlatformDef("p_sw", 980f, 360f, 180f, 26f, PlatformType.SOLID),
                PlatformDef("p_key_s3", 1200f, 320f, 180f, 26f, PlatformType.SOLID),
                PlatformDef("c2", 1420f, 470f, 140f, 26f, PlatformType.CRUMBLING),
                PlatformDef("f2", 1590f, 620f, 390f, 100f)
            ),
            buttons = listOf(
                ButtonDef("b_s3_las", 1040f, 348f, requiredPlayers = 1, isToggle = true, disablesHazardIds = listOf("las_s3_end"), colorHex = 0xFFFF595EL)
            ),
            hazards = listOf(
                HazardDef("sp_s3_3", 370f, 680f, 1210f, 24f, HazardType.SPIKE),
                HazardDef("las_s3_end", 1680f, 400f, 18f, 220f, HazardType.LASER_V)
            )
        ),
        LevelDefinition(
            id = "s3_l4",
            seasonId = "s3",
            stageNumber = 4,
            titleFa = "فرار شکننده در نور خاموش",
            hintFa = "وقتی چراغ خاموش شد سریع از پل‌های شکننده و فنر عبور کنید و سر جزیره بایستید",
            worldWidth = 2080f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1480f,
            keyY = 235f,
            doorX = 1910f,
            doorY = 538f,
            darkMode = DarkModeDef(
                alwaysDark = false,
                watcherCycle = true,
                darkDurationMs = 3600L,
                warningMs = 800L,
                lightDurationMs = 1800L
            ),
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 420f, 100f),
                PlatformDef("c_1", 460f, 575f, 130f, 26f, PlatformType.CRUMBLING),
                PlatformDef("p_island1", 640f, 540f, 220f, 26f),
                PlatformDef("b_s3", 750f, 514f, 100f, 26f, PlatformType.BOUNCE, bounceVelocity = -880f),
                PlatformDef("p_island2", 930f, 370f, 240f, 26f),
                PlatformDef("c_2", 1220f, 340f, 140f, 26f, PlatformType.CRUMBLING),
                PlatformDef("p_key_end", 1410f, 300f, 220f, 26f),
                PlatformDef("f2", 1620f, 620f, 460f, 100f)
            ),
            hazards = listOf(
                HazardDef("sp_s3_4", 430f, 680f, 1180f, 24f, HazardType.SPIKE)
            )
        ),

        // ================= SEASON 4: SHRINK, GIANT, PORTALS & GRAVITY =================
        LevelDefinition(
            id = "s4_l1",
            seasonId = "s4",
            stageNumber = 1,
            titleFa = "سوراخ موش!",
            hintFa = "با پد کوچک‌کننده ریز شوید تا از تونل تنگ عبور کنید و کلید را بردارید",
            worldWidth = 1880f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 950f,
            keyY = 570f,
            doorX = 1710f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 1880f, 100f),
                // Tunnel roof leaves 34px clearance (y=586 bottom -> 620 floor = 34px! Mini cat is 25.3px!)
                PlatformDef("tunnel_wall1", 560f, 240f, 180f, 346f),
                PlatformDef("tunnel_ceil", 740f, 240f, 420f, 30f),
                PlatformDef("tunnel_wall2", 1160f, 240f, 160f, 346f),
                PlatformDef("p_exit_step", 1420f, 520f, 150f, 26f)
            ),
            scalePads = listOf(
                ScalePadDef("sp_shrink", 410f, 598f, targetScale = 0.55f),
                ScalePadDef("sp_normal", 1365f, 598f, targetScale = 1.0f)
            ),
            buttons = listOf(
                ButtonDef("b_mouse", 1040f, 608f, requiredPlayers = 1, isToggle = true, targetGateIds = listOf("g_mouse"), colorHex = 0xFF00BBF9L)
            ),
            gates = listOf(
                GateDef("g_mouse", 1590f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFF00BBF9L)
            )
        ),
        LevelDefinition(
            id = "s4_l2",
            seasonId = "s4",
            stageNumber = 2,
            titleFa = "غول و دکمه سنگین",
            hintFa = "اول کوچک شوید و از زیر سقف بگذرید، سپس غول شوید تا جعبه سنگین و دکمه ۲نفره را بزنید!",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 740f,
            keyY = 570f,
            doorX = 1810f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 1980f, 100f),
                // Narrow 34px tunnel at x=460..840
                PlatformDef("low_block", 460f, 280f, 380f, 306f),
                PlatformDef("step_giant", 1540f, 510f, 140f, 26f)
            ),
            scalePads = listOf(
                ScalePadDef("pad_tiny", 330f, 598f, targetScale = 0.55f),
                ScalePadDef("pad_giant", 940f, 598f, targetScale = 1.45f)
            ),
            boxes = listOf(
                PushBoxDef("bx_heavy_s4", 1120f, 558f, width = 62f, height = 62f, requiredPlayers = 2)
            ),
            buttons = listOf(
                ButtonDef("b_heavy_s4", 1420f, 608f, width = 80f, requiredPlayers = 2, isToggle = false, targetGateIds = listOf("g_giant"), colorHex = 0xFF8338ECL)
            ),
            gates = listOf(
                GateDef("g_giant", 1680f, 440f, 30f, 180f, startsOpen = false, isBridge = false, colorHex = 0xFF8338ECL)
            )
        ),
        LevelDefinition(
            id = "s4_l3",
            seasonId = "s4",
            stageNumber = 3,
            titleFa = "فوتبال پورتالی",
            hintFa = "توپ را وارد پورتال بنفش کنید تا داخل گاوصندوق برود و سبد هدف را بزند!",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1120f,
            keyY = 390f,
            doorX = 1800f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 1980f, 100f),
                // Sealed vault with portal entry
                PlatformDef("v_l", 860f, 240f, 34f, 380f),
                PlatformDef("v_r", 1360f, 240f, 34f, 380f),
                PlatformDef("v_top", 860f, 240f, 534f, 30f),
                PlatformDef("v_floor", 894f, 455f, 466f, 26f)
            ),
            portals = listOf(
                PortalPairDef("port_ball", ax = 660f, ay = 560f, bx = 970f, by = 365f, colorHex = 0xFF8338ECL),
                PortalPairDef("port_exit", ax = 1280f, ay = 390f, bx = 1480f, by = 560f, colorHex = 0xFF00BBF9L)
            ),
            balls = listOf(
                BallDef("ball_p", 260f, 550f, radius = 24f, bounciness = 0.72f, colorHex = 0xFFFF595EL)
            ),
            ballGoals = listOf(
                BallGoalDef("goal_p", 1180f, 399f, width = 76f, height = 56f, targetGateIds = listOf("g_port_ball"), colorHex = 0xFF2EC4B6L)
            ),
            gates = listOf(
                GateDef("g_port_ball", 1640f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFF2EC4B6L)
            )
        ),
        LevelDefinition(
            id = "s4_l4",
            seasonId = "s4",
            stageNumber = 4,
            titleFa = "سقف متناوب وارونه",
            hintFa = "روی سقف راه بروید و سکوهای قرمز و آبی سقفی را با پرش جابه‌جا کنید!",
            worldWidth = 2040f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1320f,
            keyY = 100f,
            doorX = 1860f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 540f, 100f),
                PlatformDef("ceil_start", 250f, 40f, 360f, 44f),
                // Ceiling flip platforms!
                PlatformDef("fa_ceil", 640f, 120f, 180f, 28f, PlatformType.FLIP_A),
                PlatformDef("fb_ceil", 860f, 185f, 180f, 28f, PlatformType.FLIP_B),
                PlatformDef("ceil_end", 1080f, 40f, 560f, 44f),
                PlatformDef("f2", 1420f, 620f, 620f, 100f)
            ),
            gravityPads = listOf(
                GravityPadDef("gp_up", 380f, 596f, targetInverted = true),
                GravityPadDef("gp_down", 1520f, 84f, targetInverted = false)
            ),
            hazards = listOf(
                HazardDef("las_c_s4", 1190f, 84f, 18f, 140f, HazardType.LASER_V, cycleOnMs = 1100L, cycleOffMs = 1500L)
            )
        ),

        // ================= SEASON 5: LAST PARK (GRAND MASHUP) =================
        LevelDefinition(
            id = "s5_l1",
            seasonId = "s5",
            stageNumber = 1,
            titleFa = "طناب در تاریکی مطلق",
            hintFa = "در تاریکی با هم‌تیمی طناب‌بسته با نور اطراف یکدیگر از روی تیغه‌ها بگذرید",
            worldWidth = 1980f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1230f,
            keyY = 235f,
            doorX = 1810f,
            doorY = 538f,
            tetherMaxDist = 195f,
            darkMode = DarkModeDef(alwaysDark = true, watcherCycle = false),
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 460f, 100f),
                PlatformDef("p_step1", 520f, 540f, 170f, 26f),
                PlatformDef("b_dark_rope", 760f, 540f, 130f, 26f, PlatformType.BOUNCE, bounceVelocity = -880f),
                PlatformDef("p_hi1", 950f, 360f, 200f, 26f),
                PlatformDef("p_key_dr", 1180f, 295f, 200f, 26f),
                PlatformDef("p_down", 1430f, 450f, 150f, 26f),
                PlatformDef("f2", 1600f, 620f, 380f, 100f)
            ),
            hazards = listOf(
                HazardDef("sp_dr", 470f, 680f, 1120f, 24f, HazardType.SPIKE)
            )
        ),
        LevelDefinition(
            id = "s5_l2",
            seasonId = "s5",
            stageNumber = 2,
            titleFa = "غول چراغ‌خاموش",
            hintFa = "فقط در تاریکی حرکت کنید! کوچک شوید، از تونل بگذرید، غول شوید و سقف دکمه را بشکنید",
            worldWidth = 2120f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 870f,
            keyY = 570f,
            doorX = 1950f,
            doorY = 538f,
            darkMode = DarkModeDef(
                alwaysDark = false,
                watcherCycle = true,
                darkDurationMs = 3700L,
                warningMs = 800L,
                lightDurationMs = 1800L
            ),
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 2120f, 100f),
                PlatformDef("tun_blk", 520f, 280f, 440f, 306f),
                PlatformDef("step_52", 1160f, 515f, 130f, 26f),
                PlatformDef("v52_l", 1310f, 420f, 26f, 200f),
                PlatformDef("v52_r", 1560f, 420f, 26f, 200f),
                PlatformDef("v52_rl", 1310f, 420f, 70f, 26f),
                PlatformDef("v52_rr", 1490f, 420f, 96f, 26f),
                PlatformDef("v52_in", 1475f, 515f, 85f, 24f)
            ),
            scalePads = listOf(
                ScalePadDef("sp_5_2_a", 360f, 598f, targetScale = 0.55f),
                ScalePadDef("sp_5_2_b", 1040f, 598f, targetScale = 1.45f)
            ),
            counterBlocks = listOf(
                CounterBlockDef("cb_5_2", 1380f, 412f, width = 110f, height = 34f, targetCount = 4, colorHex = 0xFFFFCA3AL)
            ),
            buttons = listOf(
                ButtonDef("b_5_2", 1390f, 608f, width = 82f, requiredPlayers = 2, isToggle = true, targetGateIds = listOf("g_5_2"), colorHex = 0xFFFF595EL)
            ),
            gates = listOf(
                GateDef("g_5_2", 1770f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFFFF595EL)
            )
        ),
        LevelDefinition(
            id = "s5_l3",
            seasonId = "s5",
            stageNumber = 3,
            titleFa = "فوتبال جاذبه و بلوک متناوب",
            hintFa = "توپ را روی پل‌های متناوب رد کنید و دکمه سقف را بزنید تا پل دروازه باز شود!",
            worldWidth = 2160f,
            spawnX = 70f,
            spawnY = 540f,
            keyX = 1380f,
            keyY = 100f,
            doorX = 1990f,
            doorY = 538f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 540f, 100f, PlatformType.ICE),
                PlatformDef("fa_b", 560f, 620f, 190f, 26f, PlatformType.FLIP_A),
                PlatformDef("fb_b", 780f, 620f, 190f, 26f, PlatformType.FLIP_B),
                PlatformDef("f_mid", 1000f, 620f, 360f, 100f, PlatformType.SOLID),
                PlatformDef("ceil_s5", 980f, 40f, 640f, 44f),
                PlatformDef("f2", 1500f, 620f, 660f, 100f, PlatformType.SOLID)
            ),
            gravityPads = listOf(
                GravityPadDef("gp_5_3_a", 1080f, 596f, targetInverted = true),
                GravityPadDef("gp_5_3_b", 1520f, 84f, targetInverted = false)
            ),
            balls = listOf(
                BallDef("ball_5_3", 230f, 550f, radius = 24f, bounciness = 0.74f, colorHex = 0xFF00BBF9L)
            ),
            ballGoals = listOf(
                BallGoalDef("goal_5_3", 1710f, 564f, width = 76f, height = 56f, targetGateIds = listOf("g_5_3_exit"), colorHex = 0xFF2EC4B6L)
            ),
            buttons = listOf(
                ButtonDef("b_5_3_ceil", 1260f, 84f, requiredPlayers = 1, isToggle = true, targetGateIds = listOf("br_5_3_cage"), colorHex = 0xFFFF9F1CL)
            ),
            gates = listOf(
                GateDef("br_5_3_cage", 1360f, 620f, 140f, 26f, startsOpen = false, isBridge = true, colorHex = 0xFFFF9F1CL),
                GateDef("g_5_3_exit", 1870f, 450f, 28f, 170f, startsOpen = false, isBridge = false, colorHex = 0xFF2EC4B6L)
            ),
            hazards = listOf(
                HazardDef("sp_5_3", 550f, 680f, 440f, 24f, HazardType.SPIKE),
                HazardDef("sp_5_3_b", 1365f, 680f, 130f, 24f, HazardType.SPIKE)
            )
        ),
        LevelDefinition(
            id = "s5_l4",
            seasonId = "s5",
            stageNumber = 4,
            titleFa = "آخرین پارک: آزمون افسانه‌ای",
            hintFa = "شاهکار پایانی: طناب، تغییر اندازه، پورتال، توپ، جاذبه معکوس و خروج باشکوه!",
            worldWidth = 2420f,
            spawnX = 60f,
            spawnY = 540f,
            keyX = 1910f,
            keyY = 100f,
            doorX = 2250f,
            doorY = 538f,
            tetherMaxDist = 210f,
            platforms = listOf(
                PlatformDef("f1", 0f, 620f, 520f, 100f),
                PlatformDef("fa_fin", 550f, 550f, 150f, 26f, PlatformType.FLIP_A),
                PlatformDef("fb_fin", 730f, 480f, 150f, 26f, PlatformType.FLIP_B),
                PlatformDef("f_mid", 910f, 620f, 680f, 100f),
                PlatformDef("tun_fin", 1040f, 280f, 240f, 306f),
                PlatformDef("ceil_fin", 1620f, 40f, 480f, 44f),
                PlatformDef("f2", 1620f, 620f, 800f, 100f)
            ),
            scalePads = listOf(
                ScalePadDef("sp_fin_mini", 945f, 598f, targetScale = 0.55f),
                ScalePadDef("sp_fin_norm", 1320f, 598f, targetScale = 1.0f)
            ),
            portals = listOf(
                PortalPairDef("port_fin", ax = 1450f, ay = 560f, bx = 1710f, by = 560f, colorHex = 0xFF8338ECL)
            ),
            gravityPads = listOf(
                GravityPadDef("gp_fin_up", 1810f, 596f, targetInverted = true),
                GravityPadDef("gp_fin_dn", 2040f, 84f, targetInverted = false)
            ),
            counterBlocks = listOf(
                CounterBlockDef("cb_fin", 1375f, 560f, width = 62f, height = 60f, targetCount = 3, colorHex = 0xFFFFCA3AL)
            ),
            hazards = listOf(
                HazardDef("sp_fin", 530f, 680f, 370f, 24f, HazardType.SPIKE),
                HazardDef("las_fin", 2130f, 400f, 18f, 220f, HazardType.LASER_V, cycleOnMs = 1100L, cycleOffMs = 1500L)
            )
        )
    )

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
