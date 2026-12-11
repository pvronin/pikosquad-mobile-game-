package com.example.model

enum class SeasonTheme {
    CLASSIC_MEADOW,
    FROST_WIND,
    LASER_FACTORY,
    GRAVITY_PORTALS,
    DARK_TETHER
}

data class SeasonDefinition(
    val id: String,
    val number: Int,
    val titleFa: String,
    val subtitleFa: String,
    val mechanicHighlightFa: String,
    val theme: SeasonTheme,
    val accentColorHex: Long,
    val bgTopHex: Long,
    val bgBottomHex: Long,
    val blockColorHex: Long,
    val blockShadeHex: Long
)

enum class PlatformType {
    SOLID,
    ICE,
    CRUMBLING,
    MOVING,
    BOUNCE,
    FLIP_A,
    FLIP_B,
    CONVEYOR
}

enum class MoveAxis {
    NONE,
    HORIZONTAL,
    VERTICAL
}

data class PlatformDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: PlatformType = PlatformType.SOLID,
    val moveAxis: MoveAxis = MoveAxis.NONE,
    val moveRange: Float = 0f,
    val moveSpeed: Float = 1.4f,
    val bounceVelocity: Float = -820f,
    val beltSpeed: Float = 0f
)

data class ButtonDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 66f,
    val requiredPlayers: Int = 1,
    val isToggle: Boolean = false,
    val targetGateIds: List<String> = emptyList(),
    val disablesHazardIds: List<String> = emptyList(),
    val colorHex: Long = 0xFFFF595EL
)

data class GateDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val startsOpen: Boolean = false,
    val isBridge: Boolean = false,
    val colorHex: Long = 0xFFFF595EL
)

data class PushBoxDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 56f,
    val height: Float = 56f,
    val requiredPlayers: Int = 2
)

enum class HazardType {
    SPIKE,
    LASER_H,
    LASER_V
}

data class HazardDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val type: HazardType,
    val cycleOnMs: Long = 0L,
    val cycleOffMs: Long = 0L,
    val phaseOffsetMs: Long = 0L
)

data class WindZoneDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val forceX: Float,
    val forceY: Float
)

data class PortalPairDef(
    val id: String,
    val ax: Float,
    val ay: Float,
    val bx: Float,
    val by: Float,
    val radius: Float = 32f,
    val colorHex: Long = 0xFF8338ECL
)

data class GravityPadDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 58f,
    val height: Float = 24f,
    val targetInverted: Boolean? = null
)

data class ScalePadDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 56f,
    val height: Float = 22f,
    val targetScale: Float = 0.55f
)

data class BallDef(
    val id: String,
    val x: Float,
    val y: Float,
    val radius: Float = 24f,
    val bounciness: Float = 0.72f,
    val colorHex: Long = 0xFFFF595EL
)

data class BallGoalDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 68f,
    val height: Float = 54f,
    val targetGateIds: List<String> = emptyList(),
    val disablesHazardIds: List<String> = emptyList(),
    val colorHex: Long = 0xFF2EC4B6L
)

data class CounterBlockDef(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float = 58f,
    val height: Float = 58f,
    val targetCount: Int = 5,
    val colorHex: Long = 0xFFFFCA3AL
)

data class DarkModeDef(
    val alwaysDark: Boolean = false,
    val watcherCycle: Boolean = false,
    val darkDurationMs: Long = 3400L,
    val lightDurationMs: Long = 2000L,
    val warningMs: Long = 650L,
    // Pico Park 2 style "memory flash": screen hides with the same cycle but
    // moving while visible is NOT punished — navigate from memory instead.
    val nonLethalFlash: Boolean = false
)

data class LevelDefinition(
    val id: String,
    val seasonId: String,
    val stageNumber: Int,
    val titleFa: String,
    val hintFa: String,
    val worldWidth: Float,
    val worldHeight: Float = 720f,
    val spawnX: Float,
    val spawnY: Float,
    val keyX: Float,
    val keyY: Float,
    val doorX: Float,
    val doorY: Float,
    val platforms: List<PlatformDef>,
    val buttons: List<ButtonDef> = emptyList(),
    val gates: List<GateDef> = emptyList(),
    val boxes: List<PushBoxDef> = emptyList(),
    val hazards: List<HazardDef> = emptyList(),
    val windZones: List<WindZoneDef> = emptyList(),
    val portals: List<PortalPairDef> = emptyList(),
    val gravityPads: List<GravityPadDef> = emptyList(),
    val scalePads: List<ScalePadDef> = emptyList(),
    val balls: List<BallDef> = emptyList(),
    val ballGoals: List<BallGoalDef> = emptyList(),
    val counterBlocks: List<CounterBlockDef> = emptyList(),
    val tetherMaxDist: Float? = null,
    val darkMode: DarkModeDef? = null,
    // Pico Park "World 3: Time limit" — level auto-resets when the timer runs out
    val timeLimitMs: Long = 0L,
    // Pico Park "World 5: All for one" — control rotates between players
    val allForOne: Boolean = false,
    val allForOneSwitchMs: Long = 4200L,
    val rewardCoins: Int = 45
)

data class PlayerInput(
    val moveDir: Int = 0, // -1 left, 0 idle, 1 right
    val jumpHeld: Boolean = false,
    val jumpJustPressed: Boolean = false
)

data class PlayerState(
    val id: String,
    val name: String,
    val characterId: String = "cat",
    val colorId: String = "orange",
    val accessoryId: String = "none",
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val width: Float = 44f,
    val height: Float = 46f,
    val scaleFactor: Float = 1f,
    val facingRight: Boolean = true,
    val onGround: Boolean = false,
    val onIce: Boolean = false,
    val gravityInverted: Boolean = false,
    val walkPhase: Float = 0f,
    val inDoor: Boolean = false,
    val alive: Boolean = true,
    val respawnTimerMs: Long = 0L,
    val portalCooldownMs: Long = 0L,
    val gravityCooldownMs: Long = 0L,
    val scaleCooldownMs: Long = 0L,
    val squashY: Float = 1f
)

data class KeyRuntime(
    val x: Float,
    val y: Float,
    val carrierId: String? = null,
    val collected: Boolean = false,
    val doorUnlocked: Boolean = false
)

data class BoxRuntime(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val requiredPlayers: Int = 1,
    val activePushers: Int = 0
)

data class BallRuntime(
    val id: String,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val radius: Float = 24f,
    val scored: Boolean = false,
    val portalCooldownMs: Long = 0L,
    val kickSfxCooldownMs: Long = 0L
)

data class BallGoalRuntime(
    val id: String,
    val scored: Boolean = false
)

data class CounterBlockRuntime(
    val id: String,
    val remainingCount: Int,
    val hitCooldownMs: Long = 0L
)

data class ButtonRuntime(
    val id: String,
    val pressed: Boolean = false,
    val standingCount: Int = 0,
    val requiredCount: Int = 1
)

data class GateRuntime(
    val id: String,
    val open: Boolean = false
)

data class PlatformRuntime(
    val id: String,
    val x: Float,
    val y: Float,
    val dx: Float = 0f,
    val dy: Float = 0f,
    val intact: Boolean = true,
    val crumbleTimerMs: Long = 0L
)

enum class GameSfxEvent {
    JUMP,
    KEY_PICKUP,
    DOOR_OPEN,
    ENTER_DOOR,
    BUTTON_PRESS,
    BOUNCE,
    PORTAL,
    GRAVITY_FLIP,
    SCALE_CHANGE,
    FLIP_BLOCK,
    BLOCK_BREAK,
    BALL_GOAL,
    LIGHT_WARN,
    LIGHT_ON,
    LIGHT_OFF,
    POOF,
    STAGE_CLEAR,
    TIME_UP
}

data class GameWorldState(
    val levelId: String,
    val elapsedMs: Long = 0L,
    val players: List<PlayerState> = emptyList(),
    val key: KeyRuntime = KeyRuntime(0f, 0f),
    val boxes: List<BoxRuntime> = emptyList(),
    val balls: List<BallRuntime> = emptyList(),
    val ballGoals: List<BallGoalRuntime> = emptyList(),
    val counterBlocks: List<CounterBlockRuntime> = emptyList(),
    val buttons: List<ButtonRuntime> = emptyList(),
    val gates: List<GateRuntime> = emptyList(),
    val platforms: List<PlatformRuntime> = emptyList(),
    val hazardActive: Map<String, Boolean> = emptyMap(),
    val flipState: Boolean = true,
    val lightsOn: Boolean = true,
    val lightWarning: Boolean = false,
    val stageCleared: Boolean = false,
    val deathCount: Int = 0,
    val sfxEvents: List<GameSfxEvent> = emptyList()
)
