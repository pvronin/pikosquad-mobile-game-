package com.example

import com.example.data.LevelCatalog
import com.example.engine.GamePhysicsEngine
import com.example.model.CosmeticCatalog
import com.example.model.DarkModeDef
import com.example.model.HazardType
import com.example.model.LevelDefinition
import com.example.model.PlatformDef
import com.example.model.PlatformType
import com.example.model.PlayerInput
import com.example.model.PlayerState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PikoPhysicsAndCatalogTest {

    @Test
    fun catalogHasAll5Seasons20LevelsAndPicoPark2Mechanics() {
        assertEquals(5, LevelCatalog.seasons.size)
        assertEquals(20, LevelCatalog.levels.size)
        assertEquals(12, CosmeticCatalog.characters.map { it.id }.distinct().size)
        assertEquals(12, CosmeticCatalog.colors.map { it.id }.distinct().size)
        assertEquals(12, CosmeticCatalog.accessories.map { it.id }.distinct().size)

        // Verify authentic Pico Park 1 & 2 mechanics across catalog
        assertTrue(LevelCatalog.levels.any { l -> l.platforms.any { it.type == PlatformType.FLIP_A } })
        assertTrue(LevelCatalog.levels.any { l -> l.platforms.any { it.type == PlatformType.FLIP_B } })
        assertTrue(LevelCatalog.levels.any { it.tetherMaxDist != null })
        assertTrue(LevelCatalog.levels.any { it.darkMode?.watcherCycle == true })
        assertTrue(LevelCatalog.levels.any { it.darkMode?.alwaysDark == true })
        assertTrue(LevelCatalog.levels.any { it.scalePads.isNotEmpty() })
        assertTrue(LevelCatalog.levels.any { it.balls.isNotEmpty() && it.ballGoals.isNotEmpty() })
        assertTrue(LevelCatalog.levels.any { it.counterBlocks.isNotEmpty() })
        assertTrue(LevelCatalog.levels.any { l -> l.hazards.any { it.type == HazardType.LASER_V } })
        assertTrue(LevelCatalog.levels.any { l -> l.portals.isNotEmpty() })
        assertTrue(LevelCatalog.levels.any { l -> l.gravityPads.isNotEmpty() })
    }

    @Test
    fun playerCanStackOnTeammatesHeadAndRideAlong() {
        val engine = GamePhysicsEngine()
        val level = LevelDefinition(
            id = "test_stack",
            seasonId = "s1",
            stageNumber = 1,
            titleFa = "Test",
            hintFa = "",
            worldWidth = 1200f,
            spawnX = 100f,
            spawnY = 500f,
            keyX = 900f,
            keyY = 500f,
            doorX = 1000f,
            doorY = 500f,
            platforms = listOf(PlatformDef("floor", 0f, 600f, 1200f, 100f))
        )
        val p1 = PlayerState("p1", "A", "wolf", "orange", "none", x = 200f, y = 554f)
        val p2 = PlayerState("p2", "B", "koala", "blue", "none", x = 200f, y = 490f)
        var state = engine.createInitialState(level, listOf(p1, p2)).copy(players = listOf(p1, p2))

        repeat(25) {
            state = engine.step(state, level, emptyMap(), 0.016f)
        }
        val landedP1 = state.players.first { it.id == "p1" }
        val landedP2 = state.players.first { it.id == "p2" }
        assertTrue("p2 should be standing on p1", landedP2.onGround)
        assertEquals(landedP1.y - landedP2.height, landedP2.y, 1.5f)

        val startP2X = landedP2.x
        repeat(15) {
            state = engine.step(state, level, mapOf("p1" to PlayerInput(moveDir = 1)), 0.016f)
        }
        val movedP2 = state.players.first { it.id == "p2" }
        assertTrue("p2 should ride along horizontally with p1", movedP2.x > startP2X + 20f)
    }

    @Test
    fun tetheredPlayersStayBoundWithinRopeLength() {
        val engine = GamePhysicsEngine()
        val level = LevelCatalog.levelById("s1_l3")
        val p1 = PlayerState("p1", "A", "cat", "orange", "none", x = 70f, y = 474f)
        val p2 = PlayerState("p2", "B", "koala", "blue", "none", x = 120f, y = 474f)
        var state = engine.createInitialState(level, listOf(p1, p2))

        // Move only p2 right for 120 frames; rope (max 185f) must pull p1 along instead of letting them drift far apart
        repeat(120) {
            state = engine.step(state, level, mapOf("p2" to PlayerInput(moveDir = 1)), 0.016f)
        }
        val a = state.players[0]
        val b = state.players[1]
        val dist = abs((b.x + b.width * 0.5f) - (a.x + a.width * 0.5f))
        assertTrue("Rope should constrain separation <= tetherMaxDist + tolerance (was $dist)", dist <= (level.tetherMaxDist!! + 12f))
        assertTrue("Anchored p1 should be pulled forward by p2", a.x > 110f)
    }

    @Test
    fun jumpFlipBlocksSwapOnJump() {
        val engine = GamePhysicsEngine()
        val level = LevelCatalog.levelById("s1_l2")
        val p1 = PlayerState("p1", "A", "cat", "orange", "none", x = 100f, y = 574f)
        var state = engine.createInitialState(level, listOf(p1))
        assertTrue("Initial flipState starts true (FLIP_A active)", state.flipState)

        // Let p1 land on floor
        repeat(15) { state = engine.step(state, level, emptyMap(), 0.016f) }
        state = engine.step(state, level, mapOf("p1" to PlayerInput(jumpJustPressed = true, jumpHeld = true)), 0.016f)
        assertFalse("Jumping should toggle flipState to false (FLIP_B active)", state.flipState)
    }

    @Test
    fun darkWatcherAllowsDarkMovementAndPenalizesMovingWhenLightsOn() {
        val engine = GamePhysicsEngine()
        val level = LevelDefinition(
            id = "test_watch",
            seasonId = "s3",
            stageNumber = 1,
            titleFa = "Watcher",
            hintFa = "",
            worldWidth = 1200f,
            spawnX = 80f,
            spawnY = 540f,
            keyX = 900f,
            keyY = 560f,
            doorX = 1050f,
            doorY = 538f,
            darkMode = DarkModeDef(alwaysDark = false, watcherCycle = true, darkDurationMs = 500L, warningMs = 200L, lightDurationMs = 800L),
            platforms = listOf(PlatformDef("f1", 0f, 620f, 1200f, 100f))
        )
        val p1 = PlayerState("p1", "A", "ghost", "obsidian", "none", x = 80f, y = 574f)
        var state = engine.createInitialState(level, listOf(p1))

        // During first 400ms (darkDurationMs=500): lightsOn is false, moving is safe!
        repeat(20) {
            state = engine.step(state, level, mapOf("p1" to PlayerInput(moveDir = 1)), 0.016f)
        }
        assertFalse("Lights should be OFF during dark phase", state.lightsOn)
        assertTrue("Player should stay alive moving in dark", state.players.first().alive)
        assertTrue("Player should have moved forward", state.players.first().x > 130f)

        // Advance without moving into Lights ON phase (> 700ms)
        repeat(45) {
            state = engine.step(state, level, emptyMap(), 0.016f)
        }
        assertTrue("Lights should now be ON", state.lightsOn)
        assertTrue("Standing still when lights turn on keeps player alive", state.players.first().alive)

        // Now move during Lights ON -> caught by Watcher!
        repeat(5) {
            state = engine.step(state, level, mapOf("p1" to PlayerInput(moveDir = 1)), 0.016f)
        }
        assertFalse("Moving while Lights ON must zap player", state.players.first().alive)
    }

    @Test
    fun shrinkPadAllowsPassingNarrowMouseTunnelAndCollectingKey() {
        val engine = GamePhysicsEngine()
        val level = LevelCatalog.levelById("s4_l1")
        val p1 = PlayerState("p1", "Mouse", "bunny", "snow", "none", x = 70f, y = 574f)
        var state = engine.createInitialState(level, listOf(p1))

        // Run right across Shrink Pad (x=410) through 34px tunnel (x=560..1320) to Key (x=950)
        repeat(240) {
            state = engine.step(state, level, mapOf("p1" to PlayerInput(moveDir = 1)), 0.016f)
        }
        val player = state.players.first()
        assertTrue("Player should shrink to mini size", player.scaleFactor < 0.7f)
        assertTrue("Mini-player should squeeze through 34px tunnel past x=950", player.x > 960f)
        assertTrue("Mini-player should collect key inside tunnel", state.key.collected)
    }

    @Test
    fun ballGoalOpensLinkedGateAndCounterBlockBreaksOnStomp() {
        val engine = GamePhysicsEngine()
        val level = LevelCatalog.levelById("s4_l3")
        val p1 = PlayerState("p1", "Striker", "cat", "orange", "none", x = 180f, y = 574f)
        var state = engine.createInitialState(level, listOf(p1))

        // Dribble ball right through portal ax=660 -> vault bx=970 -> goal_p at x=1180
        var goalScoredEver = false
        repeat(240) {
            state = engine.step(state, level, mapOf("p1" to PlayerInput(moveDir = 1)), 0.016f)
            if (state.ballGoals.first().scored) goalScoredEver = true
        }
        assertEquals(1, state.balls.size)
        assertTrue("Ball should teleport through portal into vault and score in goal_p", goalScoredEver)
        assertTrue("Gate g_port_ball should open once ball scores", state.gates.first { it.id == "g_port_ball" }.open)

        // Also verify CounterBlock decrements on jump bonk/stomp
        val s1l4 = LevelCatalog.levelById("s1_l4")
        val jumper = PlayerState("p2", "Breaker", "cat", "orange", "none", x = 760f, y = 370f)
        var cbState = engine.createInitialState(s1l4, listOf(jumper)).copy(players = listOf(jumper))
        val initialRem = cbState.counterBlocks.first { it.id == "cb_1" }.remainingCount
        repeat(35) {
            cbState = engine.step(cbState, s1l4, emptyMap(), 0.016f)
        }
        val afterRem = cbState.counterBlocks.first { it.id == "cb_1" }.remainingCount
        assertTrue("Landing on counter block should decrement remainingCount ($initialRem -> $afterRem)", afterRem < initialRem)
    }

    @Test
    fun rebuiltWorldCampaignHasUniqueStagesAndResolvablePuzzleTargets() {
        assertEquals(20, LevelCatalog.levels.size)
        assertEquals(5, LevelCatalog.seasons.size)
        assertEquals(20, LevelCatalog.levels.map { it.id }.distinct().size)
        assertTrue("The campaign should teach movable crate cooperation", LevelCatalog.levels.any { it.boxes.isNotEmpty() })

        LevelCatalog.seasons.forEach { season ->
            val stages = LevelCatalog.levelsForSeason(season.id)
            assertEquals("Each season must contain four ordered stages", listOf(1, 2, 3, 4), stages.map { it.stageNumber })
        }

        LevelCatalog.levels.forEach { level ->
            assertTrue("${level.id}: world width must be positive", level.worldWidth > 0f)
            assertTrue("${level.id}: spawn must be inside world", level.spawnX in 0f..level.worldWidth)
            assertTrue("${level.id}: key must be inside world", level.keyX in 0f..level.worldWidth)
            assertTrue("${level.id}: door must be inside world", level.doorX in 0f..level.worldWidth)

            val gateIds = level.gates.map { it.id }.toSet()
            val hazardIds = level.hazards.map { it.id }.toSet()
            level.buttons.forEach { button ->
                assertTrue("${level.id}: button points to missing gate", gateIds.containsAll(button.targetGateIds))
                assertTrue("${level.id}: button points to missing hazard", hazardIds.containsAll(button.disablesHazardIds))
            }
            level.ballGoals.forEach { goal ->
                assertTrue("${level.id}: ball goal points to missing gate", gateIds.containsAll(goal.targetGateIds))
                assertTrue("${level.id}: ball goal points to missing hazard", hazardIds.containsAll(goal.disablesHazardIds))
            }
            level.platforms.forEach { platform ->
                assertTrue("${level.id}/${platform.id}: platform starts outside world", platform.x >= 0f)
                assertTrue("${level.id}/${platform.id}: platform exceeds world width", platform.x + platform.width <= level.worldWidth)
            }
            level.gates.forEach { gate ->
                assertTrue("${level.id}/${gate.id}: gate exceeds world width", gate.x >= 0f && gate.x + gate.width <= level.worldWidth)
            }
        }
    }
}
