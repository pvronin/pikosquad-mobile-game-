package com.example.data

import com.example.model.*

/**
 * Rebuilt WORLD campaign.
 *
 * Design rules:
 * - each stage has one readable central idea and a short teach / twist / payoff arc;
 * - every required player-count interaction is capped by the physics engine's solo adaptation;
 * - keys and exits remain on reachable routes; hazards are optional pressure, never the only puzzle;
 * - existing stable level IDs are retained for saves and regression tests.
 */
object PikoWorldLevels {
    private fun floor(id: String, x: Float, width: Float, type: PlatformType = PlatformType.SOLID) =
        PlatformDef(id, x, 620f, width, 100f, type)

    private fun ledge(id: String, x: Float, y: Float, width: Float, type: PlatformType = PlatformType.SOLID,
                      axis: MoveAxis = MoveAxis.NONE, range: Float = 0f, speed: Float = 1.4f) =
        PlatformDef(id, x, y, width, 26f, type, axis, range, speed)

    private fun gate(id: String, x: Float, y: Float = 450f, h: Float = 170f) =
        GateDef(id, x, y, 28f, h, startsOpen = false, isBridge = false, colorHex = 0xFF2EC4B6L)

    val levels = listOf(
        // SEASON 1 — learn to cooperate: stack, synchronize, stay connected, improvise.
        LevelDefinition(
            id = "s1_l1", seasonId = "s1", stageNumber = 1,
            titleFa = "نردبانِ آدم‌ها",
            hintFa = "جعبه را روی صفحه فشار بگذارید تا پل ظاهر شود؛ بعد با کمک هم از جعبه برای رسیدن به سکوی کلید استفاده کنید.",
            worldWidth = 1840f, spawnX = 70f, spawnY = 540f,
            keyX = 1050f, keyY = 315f, doorX = 1730f, doorY = 538f,
            platforms = listOf(
                floor("f_start", 0f, 470f), ledge("step_a", 510f, 540f, 150f),
                ledge("step_b", 700f, 455f, 160f), ledge("key_shelf", 930f, 350f, 250f),
                floor("f_finish", 1230f, 610f)
            ),
            boxes = listOf(PushBoxDef("bridge_crate", 260f, 564f, width = 56f, height = 56f, requiredPlayers = 2)),
            buttons = listOf(ButtonDef("bridge_plate", 350f, 608f, width = 72f, requiredPlayers = 2, isToggle = false, targetGateIds = listOf("bridge_s1"))),
            gates = listOf(GateDef("bridge_s1", 470f, 620f, 330f, 26f, startsOpen = false, isBridge = true)),
            hazards = listOf(HazardDef("pit_teach", 472f, 680f, 328f, 24f, HazardType.SPIKE))
        ),
        LevelDefinition(
            id = "s1_l2", seasonId = "s1", stageNumber = 2,
            titleFa = "یک پرش، یک تصمیم",
            hintFa = "هر پرش رنگ سکوها را عوض می‌کند؛ قبل از پریدن نگاه کنید کدام سکو بعدی باقی می‌ماند.",
            worldWidth = 1920f, spawnX = 70f, spawnY = 540f,
            keyX = 1120f, keyY = 255f, doorX = 1780f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 330f), ledge("fa1", 365f, 555f, 145f, PlatformType.FLIP_A),
                ledge("fb1", 535f, 475f, 145f, PlatformType.FLIP_B),
                ledge("fa2", 705f, 395f, 145f, PlatformType.FLIP_A),
                ledge("fb2", 875f, 315f, 145f, PlatformType.FLIP_B),
                ledge("key_balcony", 1050f, 285f, 220f),
                ledge("return_a", 1320f, 405f, 140f, PlatformType.FLIP_A),
                ledge("return_b", 1490f, 505f, 140f, PlatformType.FLIP_B),
                floor("f2", 1650f, 270f)
            ),
            hazards = listOf(HazardDef("flip_pit", 335f, 680f, 1310f, 24f, HazardType.SPIKE))
        ),
        LevelDefinition(
            id = "s1_l3", seasonId = "s1", stageNumber = 3,
            titleFa = "طنابِ کشسان",
            hintFa = "یک نفر مسیر را جلو می‌برد و دیگری لنگر می‌شود؛ طناب اجازه نمی‌دهد از هم دور شوید.",
            worldWidth = 1660f, spawnX = 70f, spawnY = 440f,
            keyX = 835f, keyY = 420f, doorX = 1510f, doorY = 438f,
            tetherMaxDist = 185f,
            platforms = listOf(
                PlatformDef("f1", 0f, 520f, 390f, 200f),
                ledge("rope_step1", 455f, 520f, 150f),
                ledge("rope_step2", 650f, 445f, 180f),
                ledge("rope_key", 805f, 470f, 170f),
                ledge("rope_step3", 1030f, 520f, 170f),
                PlatformDef("f2", 1250f, 520f, 410f, 200f)
            ),
            hazards = listOf(HazardDef("rope_gap", 395f, 680f, 50f, 24f, HazardType.SPIKE))
        ),
        // Keep the tested counter-block / elevator interaction while improving its teaching text.
        LevelDefinition(
            id = "s1_l4", seasonId = "s1", stageNumber = 4,
            titleFa = "اتاقِ ضربه‌های حساب‌شده",
            hintFa = "بلوک سقف را چند بار از زیر ضربه بزنید؛ بعد از اتاقک بیرون بیایید و با آسانسور به خروجی برسید.",
            worldWidth = 1980f, spawnX = 70f, spawnY = 540f,
            keyX = 765f, keyY = 562f, doorX = 1800f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 980f), ledge("p_step_a", 500f, 520f, 130f),
                PlatformDef("vault_l", 660f, 420f, 26f, 200f),
                PlatformDef("vault_r", 890f, 420f, 26f, 200f),
                PlatformDef("vault_roof_l", 660f, 420f, 70f, 26f),
                PlatformDef("vault_roof_r", 840f, 420f, 76f, 26f),
                PlatformDef("vault_in_step", 805f, 520f, 85f, 24f),
                PlatformDef("m_elev", 1010f, 590f, 150f, 26f, PlatformType.MOVING, MoveAxis.HORIZONTAL, moveRange = 210f, moveSpeed = 1.45f),
                floor("f2", 1380f, 600f)
            ),
            counterBlocks = listOf(
                CounterBlockDef("cb_1", 730f, 412f, width = 110f, height = 34f, targetCount = 5, colorHex = 0xFFFFCA3AL),
                CounterBlockDef("cb_2", 1560f, 560f, width = 62f, height = 60f, targetCount = 4, colorHex = 0xFFFF595EL)
            ),
            buttons = listOf(ButtonDef("b_s1_4", 1680f, 608f, requiredPlayers = 2, isToggle = true, targetGateIds = listOf("g_s1_4"))),
            gates = listOf(gate("g_s1_4", 1745f))
        ),

        // SEASON 2 — object play: the team must manipulate a shared thing, not just run.
        LevelDefinition(
            id = "s2_l1", seasonId = "s2", stageNumber = 1,
            titleFa = "توپ، پاس، گل",
            hintFa = "توپ را از شیب یخی رد کنید؛ یک نفر توپ را هدایت کند و دیگری مسیر سبد را باز نگه دارد.",
            worldWidth = 1880f, spawnX = 70f, spawnY = 540f,
            keyX = 1270f, keyY = 390f, doorX = 1760f, doorY = 538f,
            platforms = listOf(
                floor("ice_start", 0f, 680f, PlatformType.ICE),
                ledge("ice_step", 740f, 540f, 120f),
                ledge("goal_shelf", 920f, 470f, 220f),
                ledge("key_shelf", 1200f, 420f, 190f),
                floor("ice_finish", 1430f, 450f, PlatformType.ICE)
            ),
            balls = listOf(BallDef("team_ball", 250f, 550f, radius = 24f, bounciness = 0.76f)),
            ballGoals = listOf(BallGoalDef("team_goal", 1000f, 414f, targetGateIds = listOf("g_s2_1"))),
            gates = listOf(gate("g_s2_1", 1550f))
        ),
        LevelDefinition(
            id = "s2_l2", seasonId = "s2", stageNumber = 2,
            titleFa = "بالابرِ بادی",
            hintFa = "توپ را وارد ستون باد کنید؛ باد آن را بالا می‌برد و هم‌تیمی باید در بالا مسیرش را تنظیم کند.",
            worldWidth = 1900f, spawnX = 70f, spawnY = 540f,
            keyX = 1120f, keyY = 280f, doorX = 1780f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 1900f), ledge("wind_catch", 720f, 380f, 240f),
                ledge("upper_run", 990f, 330f, 350f), ledge("key_perch", 1080f, 315f, 210f)
            ),
            windZones = listOf(WindZoneDef("lift_column", 440f, 180f, 220f, 440f, forceX = 60f, forceY = -1750f)),
            balls = listOf(BallDef("wind_ball", 220f, 550f, radius = 24f, bounciness = 0.72f)),
            ballGoals = listOf(BallGoalDef("wind_goal", 820f, 324f, targetGateIds = listOf("g_s2_2"))),
            gates = listOf(gate("g_s2_2", 1660f))
        ),
        LevelDefinition(
            id = "s2_l3", seasonId = "s2", stageNumber = 3,
            titleFa = "یخِ دونفره",
            hintFa = "روی یخ شتاب می‌گیرید؛ هم‌تیمی باید جلوی سر خوردن شما را بگیرد تا هر دو روی سکو بمانید.",
            worldWidth = 1900f, spawnX = 70f, spawnY = 540f,
            keyX = 1170f, keyY = 295f, doorX = 1780f, doorY = 538f,
            tetherMaxDist = 195f,
            platforms = listOf(
                floor("ice_a", 0f, 350f, PlatformType.ICE),
                ledge("ice_flip_a", 390f, 555f, 160f, PlatformType.FLIP_A),
                ledge("ice_flip_b", 580f, 485f, 160f, PlatformType.FLIP_B),
                ledge("ice_rest", 770f, 455f, 240f, PlatformType.ICE),
                ledge("ice_key", 1080f, 330f, 210f),
                floor("ice_b", 1320f, 580f, PlatformType.ICE)
            ),
            hazards = listOf(HazardDef("ice_chasm", 355f, 680f, 960f, 24f, HazardType.SPIKE))
        ),
        LevelDefinition(
            id = "s2_l4", seasonId = "s2", stageNumber = 4,
            titleFa = "فنرِ اشتراکی",
            hintFa = "با فنر به سکوی بلند برسید؛ سکوهای شکننده فقط فرصت کوتاهی می‌دهند، پس نفر دوم باید توپ را به موقع بفرستد.",
            worldWidth = 2050f, spawnX = 70f, spawnY = 540f,
            keyX = 1430f, keyY = 285f, doorX = 1940f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 560f, PlatformType.ICE),
                ledge("launch", 430f, 594f, 110f, PlatformType.BOUNCE),
                ledge("crumb_a", 610f, 535f, 135f, PlatformType.CRUMBLING),
                ledge("crumb_b", 790f, 475f, 135f, PlatformType.CRUMBLING),
                ledge("goal_deck", 970f, 430f, 270f),
                ledge("key_deck", 1350f, 345f, 220f),
                floor("f2", 1260f, 790f)
            ),
            balls = listOf(BallDef("spring_ball", 230f, 550f, radius = 24f, bounciness = 0.78f)),
            ballGoals = listOf(BallGoalDef("spring_goal", 1100f, 374f, targetGateIds = listOf("g_s2_4"))),
            hazards = listOf(HazardDef("spring_laser", 1780f, 410f, 18f, 210f, HazardType.LASER_V, cycleOnMs = 1000L, cycleOffMs = 1400L)),
            gates = listOf(gate("g_s2_4", 1850f))
        ),

        // SEASON 3 — perception and timing: information is the puzzle.
        LevelDefinition(
            id = "s3_l1", seasonId = "s3", stageNumber = 1,
            titleFa = "چراغ قرمز، چراغ سبز",
            hintFa = "در تاریکی حرکت کنید؛ هنگام هشدار آماده توقف شوید و وقتی نور روشن است حتی یک قدم برندارید.",
            worldWidth = 1840f, spawnX = 70f, spawnY = 540f,
            keyX = 1110f, keyY = 285f, doorX = 1700f, doorY = 538f,
            darkMode = DarkModeDef(watcherCycle = true, darkDurationMs = 3900L, warningMs = 850L, lightDurationMs = 1600L),
            platforms = listOf(
                floor("f1", 0f, 650f), ledge("watch_a", 620f, 520f, 150f),
                ledge("watch_b", 820f, 430f, 160f), ledge("watch_key", 1040f, 345f, 210f),
                floor("f2", 900f, 940f)
            )
        ),
        LevelDefinition(
            id = "s3_l2", seasonId = "s3", stageNumber = 2,
            titleFa = "لیزر را خاموش کن",
            hintFa = "در تاریکی از راه باریک عبور کنید؛ یک نفر کلید دکمه را فعال کند تا لیزر برای همه خاموش شود.",
            worldWidth = 1900f, spawnX = 70f, spawnY = 540f,
            keyX = 1320f, keyY = 360f, doorX = 1780f, doorY = 538f,
            darkMode = DarkModeDef(alwaysDark = true),
            platforms = listOf(floor("f1", 0f, 1900f), ledge("approach_step", 700f, 540f, 150f), ledge("laser_step", 1040f, 455f, 240f), ledge("key_step", 1270f, 390f, 180f)),
            buttons = listOf(ButtonDef("dark_switch", 720f, 608f, requiredPlayers = 2, isToggle = true, disablesHazardIds = listOf("dark_laser"))),
            hazards = listOf(HazardDef("dark_laser", 900f, 440f, 18f, 180f, HazardType.LASER_V))
        ),
        LevelDefinition(
            id = "s3_l3", seasonId = "s3", stageNumber = 3,
            titleFa = "آسانسوری که صبر ندارد",
            hintFa = "آسانسور فقط در یک بازه به سکوی بالا می‌رسد؛ یکی سوار شود و دیگری زمان حرکتش را خبر بدهد.",
            worldWidth = 1880f, spawnX = 70f, spawnY = 540f,
            keyX = 1040f, keyY = 300f, doorX = 1740f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 520f), ledge("lift_step", 420f, 540f, 120f),
                ledge("lift", 560f, 470f, 150f, PlatformType.MOVING, MoveAxis.VERTICAL, 120f, 1.15f),
                ledge("upper_a", 800f, 430f, 180f), ledge("upper_key", 1010f, 350f, 210f),
                ledge("return_lift", 1300f, 470f, 140f, PlatformType.MOVING, MoveAxis.VERTICAL, 130f, 1.55f),
                floor("f2", 1450f, 430f)
            )
        ),
        LevelDefinition(
            id = "s3_l4", seasonId = "s3", stageNumber = 4,
            titleFa = "سایه‌ها نوبتی‌اند",
            hintFa = "لیزرها نوبتی روشن می‌شوند؛ بازیکن‌ها باید از دو مسیر جدا عبور کنند و در سکوی میانی دوباره جمع شوند.",
            worldWidth = 2020f, spawnX = 70f, spawnY = 540f,
            keyX = 1430f, keyY = 300f, doorX = 1900f, doorY = 538f,
            darkMode = DarkModeDef(watcherCycle = true, darkDurationMs = 3200L, warningMs = 700L, lightDurationMs = 1200L),
            platforms = listOf(
                floor("f1", 0f, 500f), ledge("route_low", 520f, 560f, 220f),
                ledge("route_high", 520f, 420f, 220f), ledge("rejoin", 820f, 470f, 230f),
                ledge("key_route", 1250f, 350f, 250f), floor("f2", 1540f, 480f)
            ),
            hazards = listOf(
                HazardDef("laser_low", 760f, 560f, 18f, 60f, HazardType.LASER_V, cycleOnMs = 900L, cycleOffMs = 1500L),
                HazardDef("laser_high", 1080f, 390f, 18f, 220f, HazardType.LASER_V, cycleOnMs = 1100L, cycleOffMs = 1300L, phaseOffsetMs = 700L)
            )
        ),

        // SEASON 4 — change your body / route to change the puzzle.
        LevelDefinition(
            id = "s4_l1", seasonId = "s4", stageNumber = 1,
            titleFa = "تونلِ موشی",
            hintFa = "کوچک شوید، از تونل ۳۴ پیکسلی رد شوید، کلید را بردارید و بیرون تونل دوباره به اندازه عادی برگردید.",
            worldWidth = 1880f, spawnX = 70f, spawnY = 540f,
            keyX = 950f, keyY = 570f, doorX = 1710f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 1880f),
                PlatformDef("tunnel_wall1", 560f, 240f, 180f, 346f),
                PlatformDef("tunnel_ceil", 740f, 240f, 420f, 30f),
                PlatformDef("tunnel_wall2", 1160f, 240f, 160f, 346f),
                ledge("p_exit_step", 1420f, 520f, 150f)
            ),
            scalePads = listOf(
                ScalePadDef("sp_shrink", 410f, 598f, targetScale = 0.55f),
                ScalePadDef("sp_normal", 1365f, 598f, targetScale = 1.0f)
            ),
            buttons = listOf(ButtonDef("b_mouse", 1040f, 608f, requiredPlayers = 1, isToggle = true, targetGateIds = listOf("g_mouse"))),
            gates = listOf(gate("g_mouse", 1590f))
        ),
        LevelDefinition(
            id = "s4_l2", seasonId = "s4", stageNumber = 2,
            titleFa = "وزنِ درست",
            hintFa = "یک نفر کوچک از شکاف رد شود؛ نفر دیگر بزرگ شود و با وزنش سکوی فشاری را پایین بیاورد.",
            worldWidth = 1900f, spawnX = 70f, spawnY = 540f,
            keyX = 1240f, keyY = 420f, doorX = 1790f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 1900f),
                PlatformDef("tunnel_left", 520f, 300f, 26f, 276f),
                PlatformDef("low_roof", 520f, 550f, 330f, 26f),
                PlatformDef("tunnel_right", 824f, 300f, 26f, 276f),
                ledge("weight_step", 930f, 540f, 130f),
                ledge("key_step", 1150f, 465f, 210f)
            ),
            scalePads = listOf(
                ScalePadDef("tiny_pad", 390f, 598f, targetScale = 0.55f),
                ScalePadDef("giant_pad", 920f, 598f, targetScale = 1.5f),
                ScalePadDef("reset_pad", 1450f, 598f, targetScale = 1.0f)
            ),
            buttons = listOf(ButtonDef("weight_plate", 1020f, 608f, requiredPlayers = 2, isToggle = true, targetGateIds = listOf("weight_gate"))),
            gates = listOf(gate("weight_gate", 1600f))
        ),
        // Keep the portal-ball regression route while making the puzzle's goal explicit.
        LevelDefinition(
            id = "s4_l3", seasonId = "s4", stageNumber = 3,
            titleFa = "بانکِ پورتالی",
            hintFa = "توپ را از پورتال ورودی شلیک کنید؛ درون محفظه مسیر برگشت بسته است و فقط گل‌کردن توپ دروازه را باز می‌کند.",
            worldWidth = 1980f, spawnX = 70f, spawnY = 540f,
            keyX = 1120f, keyY = 390f, doorX = 1800f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 1980f),
                PlatformDef("v_l", 860f, 240f, 34f, 380f),
                PlatformDef("v_r", 1360f, 240f, 34f, 380f),
                PlatformDef("v_top", 860f, 240f, 534f, 30f),
                PlatformDef("v_floor", 894f, 455f, 466f, 26f)
            ),
            portals = listOf(
                PortalPairDef("port_ball", ax = 660f, ay = 560f, bx = 970f, by = 365f),
                PortalPairDef("port_exit", ax = 1280f, ay = 390f, bx = 1480f, by = 560f, colorHex = 0xFF00BBF9L)
            ),
            balls = listOf(BallDef("ball_p", 260f, 550f, radius = 24f, bounciness = 0.72f)),
            ballGoals = listOf(BallGoalDef("goal_p", 1180f, 399f, width = 76f, height = 56f, targetGateIds = listOf("g_port_ball"))),
            gates = listOf(gate("g_port_ball", 1640f))
        ),
        LevelDefinition(
            id = "s4_l4", seasonId = "s4", stageNumber = 4,
            titleFa = "سقف، کفِ تازه",
            hintFa = "با تغییر جاذبه به سقف بروید؛ هم‌تیمی پایین بماند تا هر دو سمت موانع را باز کنید.",
            worldWidth = 1960f, spawnX = 70f, spawnY = 540f,
            keyX = 1360f, keyY = 95f, doorX = 1830f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 520f), ledge("gravity_step", 520f, 560f, 110f),
                ledge("mid", 650f, 500f, 210f), ledge("ceiling_entry", 520f, 220f, 380f),
                PlatformDef("ceiling_a", 900f, 40f, 650f, 44f),
                floor("f2", 1500f, 460f)
            ),
            gravityPads = listOf(
                GravityPadDef("flip_up", 560f, 536f, targetInverted = true),
                GravityPadDef("flip_down", 1450f, 84f, targetInverted = false)
            )
        ),

        // SEASON 5 — combine ideas, but keep each stage's central twist legible.
        LevelDefinition(
            id = "s5_l1", seasonId = "s5", stageNumber = 1,
            titleFa = "طناب در تاریکی",
            hintFa = "طناب را شل و سفت کنید: یک نفر جلوتر می‌رود تا مسیر را پیدا کند، دیگری از لبه امن نگهش می‌دارد.",
            worldWidth = 1940f, spawnX = 70f, spawnY = 540f,
            keyX = 1280f, keyY = 310f, doorX = 1840f, doorY = 538f,
            tetherMaxDist = 205f,
            darkMode = DarkModeDef(watcherCycle = true, darkDurationMs = 3600L, warningMs = 800L, lightDurationMs = 1400L),
            platforms = listOf(
                floor("f1", 0f, 420f), ledge("rope_a", 470f, 540f, 180f),
                ledge("rope_b", 700f, 455f, 190f), ledge("rope_key", 1010f, 350f, 260f),
                floor("f2", 1320f, 620f)
            ),
            hazards = listOf(HazardDef("rope_laser", 900f, 440f, 18f, 180f, HazardType.LASER_V, cycleOnMs = 1000L, cycleOffMs = 1500L))
        ),
        LevelDefinition(
            id = "s5_l2", seasonId = "s5", stageNumber = 2,
            titleFa = "کوچولو، حالا غول شو",
            hintFa = "از تونل کوچک عبور کنید، برگردید و با ضربه‌های هماهنگ بلوک سقف را بشکنید تا کلید آزاد شود.",
            worldWidth = 1960f, spawnX = 70f, spawnY = 540f,
            keyX = 1320f, keyY = 390f, doorX = 1850f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 1960f), PlatformDef("mini_left", 470f, 300f, 26f, 276f),
                PlatformDef("mini_roof", 470f, 550f, 320f, 26f),
                PlatformDef("mini_right", 764f, 300f, 26f, 276f),
                ledge("growth_step", 900f, 540f, 130f),
                ledge("roof_step", 1050f, 480f, 130f),
                ledge("key_shelf", 1190f, 430f, 260f),
                ),
            scalePads = listOf(
                ScalePadDef("mini", 350f, 598f, targetScale = 0.55f),
                ScalePadDef("giant", 900f, 598f, targetScale = 1.5f),
                ScalePadDef("normal", 1530f, 598f, targetScale = 1.0f)
            ),
            counterBlocks = listOf(CounterBlockDef("s5_roof", 1280f, 340f, width = 110f, height = 34f, targetCount = 4))
        ),
        LevelDefinition(
            id = "s5_l3", seasonId = "s5", stageNumber = 3,
            titleFa = "گل در لحظه آخر",
            hintFa = "توپ را از پل‌های متناوب عبور دهید؛ یک نفر مسیر را باز می‌کند و دیگری توپ را به هدف می‌رساند.",
            worldWidth = 2160f, spawnX = 70f, spawnY = 540f,
            keyX = 1380f, keyY = 100f, doorX = 1990f, doorY = 538f,
            platforms = listOf(
                floor("f1", 0f, 540f, PlatformType.ICE),
                ledge("fa_b", 560f, 620f, 190f, PlatformType.FLIP_A),
                ledge("fb_b", 780f, 620f, 190f, PlatformType.FLIP_B),
                floor("f_mid", 1000f, 360f),
                PlatformDef("ceil_s5", 980f, 40f, 640f, 44f),
                floor("f2", 1500f, 660f)
            ),
            gravityPads = listOf(
                GravityPadDef("gp_5_3_a", 1080f, 596f, targetInverted = true),
                GravityPadDef("gp_5_3_b", 1520f, 84f, targetInverted = false)
            ),
            balls = listOf(BallDef("ball_5_3", 230f, 550f, radius = 24f, bounciness = 0.74f)),
            ballGoals = listOf(BallGoalDef("goal_5_3", 1710f, 564f, width = 76f, height = 56f, targetGateIds = listOf("g_5_3_exit"))),
            buttons = listOf(ButtonDef("b_5_3_ceil", 1260f, 84f, requiredPlayers = 1, isToggle = true, targetGateIds = listOf("br_5_3_cage"))),
            gates = listOf(
                GateDef("br_5_3_cage", 1360f, 620f, 140f, 26f, startsOpen = false, isBridge = true),
                gate("g_5_3_exit", 1870f)
            ),
            hazards = listOf(
                HazardDef("sp_5_3", 550f, 680f, 440f, 24f, HazardType.SPIKE),
                HazardDef("sp_5_3_b", 1365f, 680f, 130f, 24f, HazardType.SPIKE)
            )
        ),
        LevelDefinition(
            id = "s5_l4", seasonId = "s5", stageNumber = 4,
            titleFa = "آخرین پارک: همه با هم",
            hintFa = "یک نفر پورتال را فعال می‌کند، یکی مسیر سقفی را باز می‌کند و همه باید با طناب به در خروج برسند.",
            worldWidth = 2420f, spawnX = 60f, spawnY = 540f,
            keyX = 1910f, keyY = 100f, doorX = 2250f, doorY = 538f,
            tetherMaxDist = 210f,
            platforms = listOf(
                floor("f1", 0f, 520f), ledge("fa_fin", 550f, 550f, 150f, PlatformType.FLIP_A),
                ledge("fb_fin", 730f, 480f, 150f, PlatformType.FLIP_B),
                floor("f_mid", 910f, 680f), PlatformDef("tun_fin", 1040f, 280f, 240f, 306f),
                PlatformDef("ceil_fin", 1620f, 40f, 480f, 44f), floor("f2", 1620f, 800f)
            ),
            scalePads = listOf(
                ScalePadDef("sp_fin_mini", 945f, 598f, targetScale = 0.55f),
                ScalePadDef("sp_fin_norm", 1320f, 598f, targetScale = 1.0f)
            ),
            portals = listOf(PortalPairDef("port_fin", ax = 1450f, ay = 560f, bx = 1710f, by = 560f)),
            gravityPads = listOf(
                GravityPadDef("gp_fin_up", 1810f, 596f, targetInverted = true),
                GravityPadDef("gp_fin_dn", 2040f, 84f, targetInverted = false)
            ),
            counterBlocks = listOf(CounterBlockDef("cb_fin", 1375f, 560f, width = 62f, height = 60f, targetCount = 3)),
            hazards = listOf(
                HazardDef("sp_fin", 530f, 680f, 370f, 24f, HazardType.SPIKE),
                HazardDef("las_fin", 2130f, 400f, 18f, 220f, HazardType.LASER_V, cycleOnMs = 1100L, cycleOffMs = 1500L)
            )
        )
    )
}
