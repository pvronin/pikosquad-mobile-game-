package com.example.engine

import com.example.model.BallGoalRuntime
import com.example.model.BallRuntime
import com.example.model.BoxRuntime
import com.example.model.ButtonRuntime
import com.example.model.CounterBlockRuntime
import com.example.model.GameSfxEvent
import com.example.model.GameWorldState
import com.example.model.GateRuntime
import com.example.model.KeyRuntime
import com.example.model.LevelDefinition
import com.example.model.MoveAxis
import com.example.model.PlatformRuntime
import com.example.model.PlatformType
import com.example.model.PlayerInput
import com.example.model.PlayerState
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class GamePhysicsEngine {

    companion object {
        const val BASE_WIDTH = 44f
        const val BASE_HEIGHT = 46f
        const val GRAVITY = 1520f
        const val MOVE_SPEED = 275f
        const val JUMP_VELOCITY = -640f
        const val MAX_FALL_SPEED = 780f
        const val DOOR_WIDTH = 64f
        const val DOOR_HEIGHT = 82f
        const val KEY_SIZE = 32f
    }

    fun createInitialState(
        level: LevelDefinition,
        players: List<PlayerState>
    ): GameWorldState {
        val positioned = players.mapIndexed { idx, p ->
            p.copy(
                x = level.spawnX + (idx % 4) * 52f,
                y = level.spawnY - (idx / 4) * 54f,
                vx = 0f,
                vy = 0f,
                width = BASE_WIDTH,
                height = BASE_HEIGHT,
                scaleFactor = 1f,
                inDoor = false,
                alive = true,
                gravityInverted = false,
                respawnTimerMs = 0L,
                portalCooldownMs = 0L,
                gravityCooldownMs = 0L,
                scaleCooldownMs = 0L
            )
        }
        val initialLightsOn = when {
            level.darkMode == null -> true
            level.darkMode.alwaysDark -> false
            level.darkMode.watcherCycle -> false
            else -> true
        }
        return GameWorldState(
            levelId = level.id,
            elapsedMs = 0L,
            players = positioned,
            key = KeyRuntime(x = level.keyX, y = level.keyY),
            boxes = level.boxes.map {
                BoxRuntime(
                    id = it.id,
                    x = it.x,
                    y = it.y,
                    width = it.width,
                    height = it.height,
                    requiredPlayers = it.requiredPlayers
                )
            },
            balls = level.balls.map {
                BallRuntime(
                    id = it.id,
                    x = it.x,
                    y = it.y,
                    radius = it.radius
                )
            },
            ballGoals = level.ballGoals.map {
                BallGoalRuntime(id = it.id, scored = false)
            },
            counterBlocks = level.counterBlocks.map {
                CounterBlockRuntime(id = it.id, remainingCount = it.targetCount)
            },
            buttons = level.buttons.map {
                ButtonRuntime(
                    id = it.id,
                    pressed = false,
                    standingCount = 0,
                    requiredCount = it.requiredPlayers
                )
            },
            gates = level.gates.map {
                GateRuntime(id = it.id, open = it.startsOpen)
            },
            platforms = level.platforms.map {
                PlatformRuntime(id = it.id, x = it.x, y = it.y, intact = true)
            },
            hazardActive = level.hazards.associate { it.id to true },
            flipState = true,
            lightsOn = initialLightsOn,
            lightWarning = false,
            stageCleared = false,
            deathCount = 0
        )
    }

    fun step(
        state: GameWorldState,
        level: LevelDefinition,
        inputs: Map<String, PlayerInput>,
        dtSec: Float
    ): GameWorldState {
        if (state.stageCleared) return state.copy(sfxEvents = emptyList())

        val dt = dtSec.coerceIn(0.001f, 0.033f)
        val dtMs = (dt * 1000f).toLong().coerceAtLeast(1L)
        val newElapsed = state.elapsedMs + dtMs
        val sfx = mutableListOf<GameSfxEvent>()

        // Pico Park "World 3" Time Limit: whole level retries when clock runs out
        if (level.timeLimitMs > 0L && newElapsed >= level.timeLimitMs && !state.stageCleared) {
            return createInitialState(level, state.players).copy(
                deathCount = state.deathCount + 1,
                sfxEvents = listOf(GameSfxEvent.TIME_UP)
            )
        }

        // Pico Park "World 5: All for one" — only the active player responds to
        // inputs; control rotates among alive players every allForOneSwitchMs.
        val effectiveInputs: Map<String, PlayerInput> = if (level.allForOne) {
            val eligible = state.players.filter { it.alive && !it.inDoor }
            if (eligible.isEmpty()) {
                inputs
            } else {
                val switchMs = level.allForOneSwitchMs.coerceAtLeast(500L)
                val activeId = eligible[((newElapsed / switchMs).toInt()) % eligible.size].id
                inputs.mapValues { (pid, inp) -> if (pid == activeId) inp else PlayerInput() }
            }
        } else {
            inputs
        }

        // 0. Dark Mode & Watcher Light state
        var lightsOn = state.lightsOn
        var lightWarning = state.lightWarning
        var watcherActiveZap = false
        val darkDef = level.darkMode
        if (darkDef != null) {
            if (darkDef.alwaysDark) {
                lightsOn = false
                lightWarning = false
            } else if (darkDef.watcherCycle) {
                val period = (darkDef.darkDurationMs + darkDef.warningMs + darkDef.lightDurationMs).coerceAtLeast(1000L)
                val t = newElapsed % period
                val warnStart = darkDef.darkDurationMs
                val lightStart = darkDef.darkDurationMs + darkDef.warningMs
                lightWarning = t in warnStart until lightStart
                lightsOn = t >= lightStart
                if (!state.lightWarning && lightWarning) sfx.add(GameSfxEvent.LIGHT_WARN)
                if (!state.lightsOn && lightsOn) sfx.add(GameSfxEvent.LIGHT_ON)
                if (state.lightsOn && !lightsOn && !lightWarning) sfx.add(GameSfxEvent.LIGHT_OFF)
                if (lightsOn && (t - lightStart) >= 140L && !darkDef.nonLethalFlash) {
                    watcherActiveZap = true
                }
            }
        } else {
            lightsOn = true
            lightWarning = false
        }

        // 1. Update platforms (moving & crumbling)
        val oldPlatMap = state.platforms.associateBy { it.id }
        val updatedPlatforms = level.platforms.map { def ->
            val prev = oldPlatMap[def.id] ?: PlatformRuntime(def.id, def.x, def.y)
            when (def.type) {
                PlatformType.MOVING -> {
                    val phase = (newElapsed / 1000f) * def.moveSpeed
                    val offset = ((sin(phase.toDouble()).toFloat() + 1f) * 0.5f) * def.moveRange
                    val nx = if (def.moveAxis == MoveAxis.HORIZONTAL) def.x + offset else def.x
                    val ny = if (def.moveAxis == MoveAxis.VERTICAL) def.y + offset else def.y
                    prev.copy(x = nx, y = ny, dx = nx - prev.x, dy = ny - prev.y)
                }
                PlatformType.CRUMBLING -> {
                    if (prev.intact) {
                        if (prev.crumbleTimerMs > 0L) {
                            val rem = prev.crumbleTimerMs - dtMs
                            if (rem <= 0L) {
                                prev.copy(intact = false, crumbleTimerMs = 2400L, dx = 0f, dy = 0f)
                            } else {
                                prev.copy(crumbleTimerMs = rem, dx = 0f, dy = 0f)
                            }
                        } else {
                            prev.copy(dx = 0f, dy = 0f)
                        }
                    } else {
                        val rem = prev.crumbleTimerMs - dtMs
                        if (rem <= 0L) {
                            prev.copy(intact = true, crumbleTimerMs = 0L, dx = 0f, dy = 0f)
                        } else {
                            prev.copy(crumbleTimerMs = rem, dx = 0f, dy = 0f)
                        }
                    }
                }
                else -> prev.copy(dx = 0f, dy = 0f)
            }
        }
        val platRuntimeMap = updatedPlatforms.associateBy { it.id }

        // Counter blocks cooldowns
        val counterMap = state.counterBlocks.associateBy { it.id }
        val updatedCounters = level.counterBlocks.map { def ->
            val prev = counterMap[def.id] ?: CounterBlockRuntime(def.id, def.targetCount)
            prev.copy(hitCooldownMs = (prev.hitCooldownMs - dtMs).coerceAtLeast(0L))
        }.toMutableList()

        // 2. Players setup & jump-flip check
        val players = state.players.map { it.copy() }.toMutableList()
        val prevPositions = state.players.associate { it.id to (it.x to it.y) }
        val aliveWeightTotal = players.filter { it.alive && !it.inDoor }
            .sumOf { if (it.scaleFactor >= 1.3f) 2 else 1 }
            .coerceAtLeast(1)
        val activePlayers = players.filter { !it.inDoor }

        // Handle respawn timers
        for (i in players.indices) {
            val p = players[i]
            if (!p.alive) {
                val rem = p.respawnTimerMs - dtMs
                if (rem <= 0L) {
                    players[i] = p.copy(
                        x = level.spawnX + (i % 4) * 50f,
                        y = level.spawnY - (i / 4) * 52f,
                        vx = 0f,
                        vy = 0f,
                        width = BASE_WIDTH,
                        height = BASE_HEIGHT,
                        scaleFactor = 1f,
                        alive = true,
                        gravityInverted = false,
                        respawnTimerMs = 0L,
                        squashY = 0.85f
                    )
                } else {
                    players[i] = p.copy(respawnTimerMs = rem)
                }
            }
        }

        // Build solid colliders list from intact platforms, active FLIP_A/FLIP_B, gates, and active counter blocks
        var flipState = state.flipState
        val boxes = state.boxes.map { it.copy() }.toMutableList()

        // Check if any player triggers a jump first (so flipState toggles responsively!)
        var anyJumped = false
        for (i in players.indices) {
            val p = players[i]
            if (!p.alive || p.inDoor) continue
            val input = effectiveInputs[p.id] ?: PlayerInput()
            if (input.jumpJustPressed && p.onGround) {
                anyJumped = true
                break
            }
        }
        if (anyJumped && level.platforms.any { it.type == PlatformType.FLIP_A || it.type == PlatformType.FLIP_B }) {
            flipState = !flipState
            sfx.add(GameSfxEvent.FLIP_BLOCK)
        }

        val gateMap = state.gates.associateBy { it.id }
        val activeSolids = mutableListOf<SolidRect>()
        for (def in level.platforms) {
            val rt = platRuntimeMap[def.id] ?: continue
            val isFlipSolid = when (def.type) {
                PlatformType.FLIP_A -> flipState
                PlatformType.FLIP_B -> !flipState
                else -> true
            }
            if (rt.intact && isFlipSolid) {
                activeSolids.add(
                    SolidRect(
                        id = def.id,
                        x = rt.x,
                        y = rt.y,
                        w = def.width,
                        h = def.height,
                        type = def.type,
                        dx = rt.dx,
                        dy = rt.dy,
                        bounceVelocity = def.bounceVelocity
                    )
                )
            }
        }
        for (gateDef in level.gates) {
            val gRt = gateMap[gateDef.id] ?: continue
            val isSolid = if (gateDef.isBridge) gRt.open else !gRt.open
            if (isSolid) {
                activeSolids.add(
                    SolidRect(
                        id = gateDef.id,
                        x = gateDef.x,
                        y = gateDef.y,
                        w = gateDef.width,
                        h = gateDef.height,
                        type = PlatformType.SOLID
                    )
                )
            }
        }
        for (cIdx in level.counterBlocks.indices) {
            val cDef = level.counterBlocks[cIdx]
            val cRt = updatedCounters[cIdx]
            if (cRt.remainingCount > 0) {
                activeSolids.add(
                    SolidRect(
                        id = cDef.id,
                        x = cDef.x,
                        y = cDef.y,
                        w = cDef.width,
                        h = cDef.height,
                        type = PlatformType.SOLID,
                        isCounterBlock = true
                    )
                )
            }
        }

        // Step active alive players: apply inputs, wind, gravity, moving platform carry
        for (i in players.indices) {
            var p = players[i]
            if (!p.alive || p.inDoor) continue

            val input = effectiveInputs[p.id] ?: PlayerInput()
            val portalCd = (p.portalCooldownMs - dtMs).coerceAtLeast(0L)
            val gravCd = (p.gravityCooldownMs - dtMs).coerceAtLeast(0L)
            val scaleCd = (p.scaleCooldownMs - dtMs).coerceAtLeast(0L)

            // Carry from moving platform standing on
            for (solid in activeSolids) {
                if ((solid.dx != 0f || solid.dy != 0f) && isStandingOn(p, solid.x, solid.y, solid.w, solid.h)) {
                    p = p.copy(x = p.x + solid.dx, y = p.y + solid.dy)
                    break
                }
            }

            // Wind zones
            var windFx = 0f
            var windFy = 0f
            for (w in level.windZones) {
                if (rectsOverlap(p.x, p.y, p.width, p.height, w.x, w.y, w.width, w.height)) {
                    windFx += w.forceX
                    windFy += w.forceY
                }
            }

            // Conveyor belts carry grounded players along the belt direction
            val beltVx = if (p.onGround) {
                conveyorSpeedAt(p.x, p.y + p.height, p.width, level)
            } else 0f

            // Horizontal velocity
            val moveSpeed = when {
                p.scaleFactor < 0.8f -> MOVE_SPEED * 0.92f
                p.scaleFactor > 1.25f -> MOVE_SPEED * 0.90f
                else -> MOVE_SPEED
            }
            val targetVx = input.moveDir * moveSpeed + windFx * 0.25f + beltVx
            val newVx = if (p.onIce) {
                val accel = if (input.moveDir != 0) 9.5f * dt else 1.8f * dt
                p.vx + (targetVx - p.vx) * accel.coerceAtMost(1f)
            } else {
                if (input.moveDir != 0) targetVx else windFx * 0.22f + beltVx
            }

            val facing = when {
                input.moveDir > 0 -> true
                input.moveDir < 0 -> false
                else -> p.facingRight
            }

            // Jump
            var newVy = p.vy
            var squash = p.squashY + (1f - p.squashY) * (12f * dt).coerceAtMost(1f)
            if (input.jumpJustPressed && p.onGround) {
                val jumpImpulse = if (p.scaleFactor < 0.8f) JUMP_VELOCITY * 0.93f else JUMP_VELOCITY
                newVy = if (p.gravityInverted) -jumpImpulse else jumpImpulse
                squash = 1.24f
                sfx.add(GameSfxEvent.JUMP)
            }

            // Gravity & wind
            val gravSign = if (p.gravityInverted) -1f else 1f
            newVy += (GRAVITY * gravSign + windFy) * dt
            newVy = newVy.coerceIn(-MAX_FALL_SPEED, MAX_FALL_SPEED)

            val walkPhase = if (input.moveDir != 0 && p.onGround) {
                (p.walkPhase + dt * 13f) % 6.283f
            } else 0f

            p = p.copy(
                vx = newVx,
                vy = newVy,
                facingRight = facing,
                portalCooldownMs = portalCd,
                gravityCooldownMs = gravCd,
                scaleCooldownMs = scaleCd,
                walkPhase = walkPhase,
                squashY = squash
            )
            players[i] = p
        }

        // Box horizontal pushing logic (Giant cats count as 2 pushers!)
        for (bIdx in boxes.indices) {
            val box = boxes[bIdx]
            var pushRight = 0
            var pushLeft = 0
            for (p in players) {
                if (!p.alive || p.inDoor) continue
                val input = effectiveInputs[p.id] ?: PlayerInput()
                val vertOverlap = p.y + p.height > box.y + 6f && p.y < box.y + box.height - 6f
                if (vertOverlap) {
                    val weight = when {
                        p.scaleFactor >= 1.3f -> 2
                        p.scaleFactor < 0.8f -> 0
                        else -> 1
                    }
                    if (input.moveDir > 0 && abs((p.x + p.width) - box.x) < 12f) {
                        pushRight += weight
                    } else if (input.moveDir < 0 && abs(p.x - (box.x + box.width)) < 12f) {
                        pushLeft += weight
                    }
                }
            }
            val req = min(box.requiredPlayers, aliveWeightTotal).coerceAtLeast(1)
            val activePushers = max(pushRight, pushLeft)
            val bvx = when {
                pushRight >= req && pushRight > pushLeft -> 125f
                pushLeft >= req && pushLeft > pushRight -> -125f
                else -> 0f
            }
            var bvy = (box.vy + GRAVITY * dt).coerceAtMost(MAX_FALL_SPEED)
            // Conveyor belts slide resting boxes along the belt direction
            val boxBeltVx = conveyorSpeedAt(box.x, box.y + box.height, box.width, level)
            var bx = (box.x + (bvx + boxBeltVx) * dt).coerceIn(0f, level.worldWidth - box.width)
            for (solid in activeSolids) {
                if (rectsOverlap(bx, box.y, box.width, box.height, solid.x, solid.y, solid.w, solid.h)) {
                    if (bvx > 0) bx = solid.x - box.width
                    else if (bvx < 0) bx = solid.x + solid.w
                }
            }
            var by = box.y + bvy * dt
            for (solid in activeSolids) {
                if (rectsOverlap(bx, by, box.width, box.height, solid.x, solid.y, solid.w, solid.h)) {
                    if (bvy > 0) {
                        by = solid.y - box.height
                        bvy = 0f
                    } else if (bvy < 0) {
                        by = solid.y + solid.h
                        bvy = 0f
                    }
                }
            }
            boxes[bIdx] = box.copy(x = bx, y = by, vx = bvx, vy = bvy, activePushers = activePushers)
        }

        val boxSolids = boxes.map {
            SolidRect(it.id, it.x, it.y, it.width, it.height, PlatformType.SOLID, dx = it.vx * dt)
        }
        val allWorldSolids = activeSolids + boxSolids

        // Resolve Player X movement against world & boxes (avoiding trapping inside newly flipped blocks)
        for (i in players.indices) {
            var p = players[i]
            if (!p.alive || p.inDoor) continue
            val prevPos = prevPositions[p.id] ?: (p.x to p.y)
            var nx = (p.x + p.vx * dt).coerceIn(0f, level.worldWidth - p.width)
            for (s in allWorldSolids) {
                if ((s.type == PlatformType.FLIP_A || s.type == PlatformType.FLIP_B) &&
                    wasDeepInside(prevPos.first, prevPos.second, p.width, p.height, s)
                ) {
                    continue
                }
                if (rectsOverlap(nx, p.y + 2f, p.width, p.height - 4f, s.x, s.y, s.w, s.h)) {
                    if (p.vx > 0f) nx = s.x - p.width
                    else if (p.vx < 0f) nx = s.x + s.w
                    p = p.copy(vx = 0f)
                }
            }
            players[i] = p.copy(x = nx)
        }

        // Resolve Player-to-Player horizontal collisions
        for (i in players.indices) {
            for (j in i + 1 until players.size) {
                var a = players[i]
                var b = players[j]
                if (!a.alive || !b.alive || a.inDoor || b.inDoor) continue
                val vertOverlap = a.y + a.height > b.y + 8f && a.y < b.y + b.height - 8f
                if (vertOverlap && rectsOverlap(a.x, a.y, a.width, a.height, b.x, b.y, b.width, b.height)) {
                    val overlapX = min(a.x + a.width, b.x + b.width) - max(a.x, b.x)
                    if (overlapX > 0f) {
                        val half = overlapX * 0.5f
                        if (a.x < b.x) {
                            a = a.copy(x = (a.x - half).coerceAtLeast(0f))
                            b = b.copy(x = (b.x + half).coerceAtMost(level.worldWidth - b.width))
                        } else {
                            a = a.copy(x = (a.x + half).coerceAtMost(level.worldWidth - a.width))
                            b = b.copy(x = (b.x - half).coerceAtLeast(0f))
                        }
                        players[i] = a
                        players[j] = b
                    }
                }
            }
        }

        // Resolve Player Y movement against world solids + counter block hits
        val touchedCrumbleIds = mutableSetOf<String>()
        for (i in players.indices) {
            var p = players[i]
            if (!p.alive || p.inDoor) continue
            val prevPos = prevPositions[p.id] ?: (p.x to p.y)
            var ny = p.y + p.vy * dt
            var grounded = false
            var onIce = false
            var bounced = false
            var newVy = p.vy

            for (s in allWorldSolids) {
                if ((s.type == PlatformType.FLIP_A || s.type == PlatformType.FLIP_B) &&
                    wasDeepInside(prevPos.first, prevPos.second, p.width, p.height, s)
                ) {
                    continue
                }
                if (rectsOverlap(p.x + 2f, ny, p.width - 4f, p.height, s.x, s.y, s.w, s.h)) {
                    if (!p.gravityInverted) {
                        if (p.vy >= 0f && p.y + p.height <= s.y + 20f) {
                            ny = s.y - p.height
                            if (s.type == PlatformType.BOUNCE) {
                                newVy = s.bounceVelocity
                                bounced = true
                                sfx.add(GameSfxEvent.BOUNCE)
                            } else {
                                newVy = 0f
                                grounded = true
                                if (s.type == PlatformType.ICE) onIce = true
                                if (s.type == PlatformType.CRUMBLING) touchedCrumbleIds.add(s.id)
                                if (s.isCounterBlock && !p.onGround) {
                                    triggerCounterBlock(s.id, updatedCounters, sfx)
                                }
                            }
                        } else if (p.vy < 0f && p.y >= s.y + s.h - 20f) {
                            ny = s.y + s.h
                            newVy = 0f
                            if (s.isCounterBlock) {
                                triggerCounterBlock(s.id, updatedCounters, sfx)
                            }
                        }
                    } else {
                        // Inverted gravity
                        if (p.vy <= 0f && p.y >= s.y + s.h - 20f) {
                            ny = s.y + s.h
                            if (s.type == PlatformType.BOUNCE) {
                                newVy = -s.bounceVelocity
                                bounced = true
                                sfx.add(GameSfxEvent.BOUNCE)
                            } else {
                                newVy = 0f
                                grounded = true
                                if (s.type == PlatformType.ICE) onIce = true
                                if (s.type == PlatformType.CRUMBLING) touchedCrumbleIds.add(s.id)
                                if (s.isCounterBlock && !p.onGround) {
                                    triggerCounterBlock(s.id, updatedCounters, sfx)
                                }
                            }
                        } else if (p.vy > 0f && p.y + p.height <= s.y + 20f) {
                            ny = s.y - p.height
                            newVy = 0f
                            if (s.isCounterBlock) {
                                triggerCounterBlock(s.id, updatedCounters, sfx)
                            }
                        }
                    }
                }
            }

            players[i] = p.copy(
                y = ny,
                vy = newVy,
                onGround = grounded && !bounced,
                onIce = onIce,
                squashY = if (grounded && !p.onGround) 0.78f else p.squashY
            )
        }

        // Resolve Player-on-Player stacking (standing on teammate's head & carrying!)
        repeat(2) {
            for (i in players.indices) {
                for (j in players.indices) {
                    if (i == j) continue
                    var top = players[i]
                    val bottom = players[j]
                    if (!top.alive || !bottom.alive || top.inDoor || bottom.inDoor) continue
                    val horizOverlap = top.x + top.width - 6f > bottom.x && top.x + 6f < bottom.x + bottom.width
                    if (!horizOverlap) continue

                    if (!top.gravityInverted) {
                        val prevBottom = (prevPositions[top.id]?.second ?: top.y) + top.height
                        if (top.vy >= 0f &&
                            top.y + top.height >= bottom.y &&
                            top.y + top.height <= bottom.y + 24f &&
                            prevBottom <= bottom.y + 18f
                        ) {
                            val bottomDx = bottom.x - (prevPositions[bottom.id]?.first ?: bottom.x)
                            top = top.copy(
                                y = bottom.y - top.height,
                                x = (top.x + bottomDx).coerceIn(0f, level.worldWidth - top.width),
                                vy = 0f,
                                onGround = true
                            )
                            players[i] = top
                        }
                    } else {
                        val prevTop = prevPositions[top.id]?.second ?: top.y
                        if (top.vy <= 0f &&
                            top.y <= bottom.y + bottom.height &&
                            top.y >= bottom.y + bottom.height - 24f &&
                            prevTop >= bottom.y + bottom.height - 18f
                        ) {
                            val bottomDx = bottom.x - (prevPositions[bottom.id]?.first ?: bottom.x)
                            top = top.copy(
                                y = bottom.y + bottom.height,
                                x = (top.x + bottomDx).coerceIn(0f, level.worldWidth - top.width),
                                vy = 0f,
                                onGround = true
                            )
                            players[i] = top
                        }
                    }
                }
            }
        }

        // Rope / Tether Constraint between consecutive active players!
        val maxTether = level.tetherMaxDist
        if (maxTether != null && maxTether > 20f) {
            val activeIndices = players.indices.filter { players[it].alive && !players[it].inDoor }
            if (activeIndices.size >= 2) {
                repeat(3) {
                    for (k in 0 until activeIndices.size - 1) {
                        val ia = activeIndices[k]
                        val ib = activeIndices[k + 1]
                        var a = players[ia]
                        var b = players[ib]
                        val acx = a.x + a.width * 0.5f
                        val acy = a.y + a.height * 0.5f
                        val bcx = b.x + b.width * 0.5f
                        val bcy = b.y + b.height * 0.5f
                        val dx = bcx - acx
                        val dy = bcy - acy
                        val dist = sqrt(dx * dx + dy * dy)
                        if (dist > maxTether && dist > 0.001f) {
                            val nx = dx / dist
                            val ny = dy / dist
                            val excess = dist - maxTether
                            val wA: Float
                            val wB: Float
                            when {
                                a.onGround && !b.onGround -> { wA = 0.2f; wB = 0.8f }
                                !a.onGround && b.onGround -> { wA = 0.8f; wB = 0.2f }
                                else -> { wA = 0.5f; wB = 0.5f }
                            }
                            a = a.copy(
                                x = (a.x + nx * excess * wA).coerceIn(0f, level.worldWidth - a.width),
                                y = a.y + ny * excess * wA
                            )
                            b = b.copy(
                                x = (b.x - nx * excess * wB).coerceIn(0f, level.worldWidth - b.width),
                                y = b.y - ny * excess * wB
                            )
                            // Dampen separating outward velocity component along the rope
                            val rvx = b.vx - a.vx
                            val rvy = b.vy - a.vy
                            val relAlong = rvx * nx + rvy * ny
                            if (relAlong > 0f) {
                                a = a.copy(
                                    vx = a.vx + nx * relAlong * wA * 0.8f,
                                    vy = a.vy + ny * relAlong * wA * 0.8f
                                )
                                b = b.copy(
                                    vx = b.vx - nx * relAlong * wB * 0.8f,
                                    vy = b.vy - ny * relAlong * wB * 0.8f
                                )
                            }
                            players[ia] = resolveSolidPushOut(a, allWorldSolids, level.worldWidth)
                            players[ib] = resolveSolidPushOut(b, allWorldSolids, level.worldWidth)
                        }
                    }
                }
            }
        }

        // Start crumble timers for touched crumbling platforms
        val finalPlatforms = updatedPlatforms.map { rt ->
            if (rt.id in touchedCrumbleIds && rt.intact && rt.crumbleTimerMs == 0L) {
                rt.copy(crumbleTimerMs = 650L)
            } else rt
        }

        // 3. Portals, Gravity Flip Pads, & Scale Pads (Shrink / Grow)
        for (i in players.indices) {
            var p = players[i]
            if (!p.alive || p.inDoor) continue

            if (p.portalCooldownMs <= 0L) {
                val pcx = p.x + p.width * 0.5f
                val pcy = p.y + p.height * 0.5f
                for (portal in level.portals) {
                    val distA = hypot(pcx - portal.ax, pcy - portal.ay)
                    val distB = hypot(pcx - portal.bx, pcy - portal.by)
                    if (distA < portal.radius + 16f) {
                        p = p.copy(
                            x = portal.bx - p.width * 0.5f,
                            y = portal.by - p.height * 0.5f,
                            portalCooldownMs = 750L
                        )
                        sfx.add(GameSfxEvent.PORTAL)
                        break
                    } else if (distB < portal.radius + 16f) {
                        p = p.copy(
                            x = portal.ax - p.width * 0.5f,
                            y = portal.ay - p.height * 0.5f,
                            portalCooldownMs = 750L
                        )
                        sfx.add(GameSfxEvent.PORTAL)
                        break
                    }
                }
            }

            if (p.gravityCooldownMs <= 0L) {
                for (pad in level.gravityPads) {
                    if (rectsOverlap(p.x, p.y, p.width, p.height, pad.x, pad.y, pad.width, pad.height)) {
                        val target = pad.targetInverted ?: !p.gravityInverted
                        if (target != p.gravityInverted) {
                            p = p.copy(
                                gravityInverted = target,
                                vy = p.vy * 0.25f,
                                gravityCooldownMs = 650L
                            )
                            sfx.add(GameSfxEvent.GRAVITY_FLIP)
                        }
                        break
                    }
                }
            }

            if (p.scaleCooldownMs <= 0L) {
                for (pad in level.scalePads) {
                    if (rectsOverlap(p.x, p.y, p.width, p.height, pad.x, pad.y, pad.width, pad.height)) {
                        if (abs(p.scaleFactor - pad.targetScale) > 0.05f) {
                            val newW = BASE_WIDTH * pad.targetScale
                            val newH = BASE_HEIGHT * pad.targetScale
                            val newX = (p.x + (p.width - newW) * 0.5f).coerceIn(0f, level.worldWidth - newW)
                            val newY = if (!p.gravityInverted) (p.y + p.height) - newH else p.y
                            val blockedGrowing = newH > p.height && allWorldSolids.any { s ->
                                rectsOverlap(newX + 3f, newY + 2f, newW - 6f, newH - 4f, s.x, s.y, s.w, s.h)
                            }
                            if (!blockedGrowing) {
                                p = p.copy(
                                    x = newX,
                                    y = newY,
                                    width = newW,
                                    height = newH,
                                    scaleFactor = pad.targetScale,
                                    scaleCooldownMs = 450L
                                )
                                sfx.add(GameSfxEvent.SCALE_CHANGE)
                            }
                        }
                        break
                    }
                }
            }

            players[i] = p
        }

        // 4. Update Physics Balls & Ball Goals (must happen before gate/hazard computation!)
        val prevGoalMap = state.ballGoals.associateBy { it.id }
        val updatedGoals = level.ballGoals.map { def ->
            BallGoalRuntime(id = def.id, scored = prevGoalMap[def.id]?.scored == true)
        }.toMutableList()

        val prevBallMap = state.balls.associateBy { it.id }
        val updatedBalls = level.balls.map { def ->
            var b = prevBallMap[def.id] ?: BallRuntime(def.id, def.x, def.y, radius = def.radius)
            if (b.scored) {
                b
            } else {
                val pCd = (b.portalCooldownMs - dtMs).coerceAtLeast(0L)
                val kCd = (b.kickSfxCooldownMs - dtMs).coerceAtLeast(0L)
                var bvx = b.vx
                var bvy = b.vy
                var bx = b.x
                var by = b.y

                // Wind forces on ball
                for (w in level.windZones) {
                    if (rectsOverlap(bx - b.radius, by - b.radius, b.radius * 2f, b.radius * 2f, w.x, w.y, w.width, w.height)) {
                        bvx += w.forceX * 0.9f * dt
                        bvy += w.forceY * 0.72f * dt
                    }
                }

                // Conveyor belts drag balls touching the belt surface
                for (c in level.platforms) {
                    if (c.type == PlatformType.CONVEYOR &&
                        rectsOverlap(bx - b.radius, by - b.radius, b.radius * 2f, b.radius * 2f, c.x, c.y - 6f, c.width, c.height + 10f)
                    ) {
                        bvx += c.beltSpeed * 2.4f * dt
                    }
                }

                bvy = (bvy + GRAVITY * dt).coerceIn(-920f, MAX_FALL_SPEED)
                bx += bvx * dt
                by += bvy * dt

                // World horizontal walls
                if (bx - b.radius < 0f) {
                    bx = b.radius
                    bvx = abs(bvx) * def.bounciness
                } else if (bx + b.radius > level.worldWidth) {
                    bx = level.worldWidth - b.radius
                    bvx = -abs(bvx) * def.bounciness
                }

                // World solid collisions (circle vs rect)
                for (s in allWorldSolids) {
                    val closestX = bx.coerceIn(s.x, s.x + s.w)
                    val closestY = by.coerceIn(s.y, s.y + s.h)
                    val dx = bx - closestX
                    val dy = by - closestY
                    val distSq = dx * dx + dy * dy
                    if (distSq < b.radius * b.radius) {
                        val dist = sqrt(distSq)
                        val nx: Float
                        val ny: Float
                        val pen: Float
                        if (dist > 0.001f) {
                            nx = dx / dist
                            ny = dy / dist
                            pen = b.radius - dist
                        } else {
                            nx = 0f
                            ny = -1f
                            pen = b.radius
                        }
                        bx += nx * pen
                        by += ny * pen

                        if (s.type == PlatformType.BOUNCE && ny < -0.5f) {
                            bvy = -780f
                            sfx.add(GameSfxEvent.BOUNCE)
                        } else {
                            val vn = bvx * nx + bvy * ny
                            if (vn < 0f) {
                                val bounce = if (abs(vn) > 75f) def.bounciness else 0f
                                bvx -= (1f + bounce) * vn * nx
                                bvy -= (1f + bounce) * vn * ny
                            }
                            if (ny < -0.5f) {
                                val drag = if (s.type == PlatformType.ICE) 0.45f else 2.1f
                                bvx *= (1f - drag * dt).coerceAtLeast(0f)
                            }
                        }
                    }
                }

                // Player kicking / dribbling / heading ball
                var newKickCd = kCd
                for (p in players) {
                    if (!p.alive || p.inDoor) continue
                    val closestX = bx.coerceIn(p.x, p.x + p.width)
                    val closestY = by.coerceIn(p.y, p.y + p.height)
                    val dx = bx - closestX
                    val dy = by - closestY
                    val distSq = dx * dx + dy * dy
                    if (distSq < b.radius * b.radius) {
                        val dist = sqrt(distSq)
                        val pcx = p.x + p.width * 0.5f
                        val pcy = p.y + p.height * 0.5f
                        val nx = if (dist > 0.001f) dx / dist else if (bx >= pcx) 1f else -1f
                        val ny = if (dist > 0.001f) dy / dist else -0.4f
                        val pen = b.radius - dist
                        bx += nx * (pen + 1.5f)
                        by += ny * (pen + 1.5f)

                        val kickSide = if (bx >= pcx) 1f else -1f
                        val kickStrength = if (p.scaleFactor >= 1.3f) 245f else 185f
                        bvx = (p.vx * 1.15f + kickSide * kickStrength).coerceIn(-560f, 560f)
                        bvy = if (by < pcy - 6f && p.vy < -40f) {
                            -540f // Header volley!
                        } else {
                            min(bvy, -135f)
                        }
                        if (newKickCd <= 0L) {
                            sfx.add(GameSfxEvent.BOUNCE)
                            newKickCd = 160L
                        }
                    }
                }

                // Ball teleporting through portals!
                var newPortalCd = pCd
                if (newPortalCd <= 0L) {
                    for (portal in level.portals) {
                        if (hypot(bx - portal.ax, by - portal.ay) < portal.radius + b.radius * 0.5f) {
                            bx = portal.bx
                            by = portal.by
                            newPortalCd = 750L
                            sfx.add(GameSfxEvent.PORTAL)
                            break
                        } else if (hypot(bx - portal.bx, by - portal.by) < portal.radius + b.radius * 0.5f) {
                            bx = portal.ax
                            by = portal.ay
                            newPortalCd = 750L
                            sfx.add(GameSfxEvent.PORTAL)
                            break
                        }
                    }
                }

                // Check Ball Goal Socket
                var scoredNow = false
                for (gIdx in level.ballGoals.indices) {
                    val gDef = level.ballGoals[gIdx]
                    if (rectsOverlap(
                            bx - b.radius, by - b.radius, b.radius * 2f, b.radius * 2f,
                            gDef.x, gDef.y, gDef.width, gDef.height
                        )
                    ) {
                        scoredNow = true
                        bx = gDef.x + gDef.width * 0.5f
                        by = gDef.y + gDef.height * 0.5f
                        bvx = 0f
                        bvy = 0f
                        if (!updatedGoals[gIdx].scored) {
                            updatedGoals[gIdx] = updatedGoals[gIdx].copy(scored = true)
                            sfx.add(GameSfxEvent.BALL_GOAL)
                        }
                        break
                    }
                }

                // Ball hazard or pit respawn
                val ballPit = by > level.worldHeight + 80f
                val ballHazard = level.hazards.any { h ->
                    (state.hazardActive[h.id] == true) &&
                        rectsOverlap(bx - b.radius * 0.7f, by - b.radius * 0.7f, b.radius * 1.4f, b.radius * 1.4f, h.x, h.y, h.width, h.height)
                }
                if (!scoredNow && (ballPit || ballHazard)) {
                    sfx.add(GameSfxEvent.POOF)
                    BallRuntime(def.id, def.x, def.y, 0f, 0f, def.radius, scored = false)
                } else {
                    b.copy(
                        x = bx,
                        y = by,
                        vx = bvx,
                        vy = bvy,
                        scored = scoredNow,
                        portalCooldownMs = newPortalCd,
                        kickSfxCooldownMs = newKickCd
                    )
                }
            }
        }

        // 5. Update Buttons, Ball Goals -> Gates & Hazard Disables
        val prevBtnMap = state.buttons.associateBy { it.id }
        val updatedButtons = level.buttons.map { def ->
            val prev = prevBtnMap[def.id] ?: ButtonRuntime(def.id, requiredCount = def.requiredPlayers)
            val playerWeight = players.filter { p ->
                p.alive && !p.inDoor &&
                    rectsOverlap(p.x, p.y, p.width, p.height, def.x, def.y - 12f, def.width, 30f)
            }.sumOf { p -> if (p.scaleFactor >= 1.3f) 2 else 1 }

            val boxWeight = boxes.count { b ->
                rectsOverlap(b.x, b.y, b.width, b.height, def.x, def.y - 12f, def.width, 30f)
            }
            val standing = playerWeight + boxWeight
            val req = min(def.requiredPlayers, max(1, aliveWeightTotal.coerceAtMost(max(1, activePlayers.size * 2))))
            // Ensure 1 Giant cat (weight 2) or 1 normal cat when alone can press single/adapted buttons smoothly
            val effectiveReq = if (activePlayers.size == 1 && def.requiredPlayers >= 2 && players.firstOrNull { !it.inDoor }?.scaleFactor ?: 1f < 1.3f) {
                1
            } else {
                min(def.requiredPlayers, aliveWeightTotal).coerceAtLeast(1)
            }
            val nowPressed = if (def.isToggle) {
                prev.pressed || standing >= effectiveReq
            } else {
                standing >= effectiveReq
            }
            if (nowPressed && !prev.pressed) {
                sfx.add(GameSfxEvent.BUTTON_PRESS)
            }
            ButtonRuntime(
                id = def.id,
                pressed = nowPressed,
                standingCount = standing,
                requiredCount = effectiveReq
            )
        }
        val pressedBtnIds = updatedButtons.filter { it.pressed }.map { it.id }.toSet()
        val scoredGoalIds = updatedGoals.filter { it.scored }.map { it.id }.toSet()

        val updatedGates = level.gates.map { gDef ->
            val btnToggled = level.buttons.any { b -> b.id in pressedBtnIds && gDef.id in b.targetGateIds }
            val goalToggled = level.ballGoals.any { g -> g.id in scoredGoalIds && gDef.id in g.targetGateIds }
            val toggled = btnToggled || goalToggled
            GateRuntime(
                id = gDef.id,
                open = if (toggled) !gDef.startsOpen else gDef.startsOpen
            )
        }

        val disabledHazardIds = (
            level.buttons.filter { it.id in pressedBtnIds }.flatMap { it.disablesHazardIds } +
                level.ballGoals.filter { it.id in scoredGoalIds }.flatMap { it.disablesHazardIds }
            ).toSet()

        val hazardActiveMap = level.hazards.associate { h ->
            val active = if (h.id in disabledHazardIds) {
                false
            } else if (h.cycleOnMs > 0L && h.cycleOffMs > 0L) {
                val cycle = h.cycleOnMs + h.cycleOffMs
                ((newElapsed + h.phaseOffsetMs) % cycle) < h.cycleOnMs
            } else {
                true
            }
            h.id to active
        }

        // 6. Hazards, Out-of-bounds, & Watcher Light Movement Penalty
        var deathDelta = 0
        for (i in players.indices) {
            val p = players[i]
            if (!p.alive || p.inDoor) continue
            val input = effectiveInputs[p.id] ?: PlayerInput()
            val outOfBounds = p.y > level.worldHeight + 80f || p.y < -180f
            val hitHazard = level.hazards.any { h ->
                (hazardActiveMap[h.id] == true) &&
                    rectsOverlap(p.x + 5f, p.y + 5f, p.width - 10f, p.height - 8f, h.x, h.y, h.width, h.height)
            }
            val caughtByWatcher = watcherActiveZap && (input.moveDir != 0 || input.jumpJustPressed || abs(p.vx) > 42f)
            if (outOfBounds || hitHazard || caughtByWatcher) {
                players[i] = p.copy(alive = false, respawnTimerMs = 520L)
                deathDelta++
                sfx.add(GameSfxEvent.POOF)
            }
        }

        // 7. Key & Door Logic
        var key = state.key
        if (!key.doorUnlocked) {
            val carrier = key.carrierId?.let { cid -> players.find { it.id == cid } }
            if (key.collected && (carrier == null || !carrier.alive)) {
                key = KeyRuntime(x = level.keyX, y = level.keyY, carrierId = null, collected = false, doorUnlocked = false)
            }

            if (!key.collected) {
                for (p in players) {
                    if (!p.alive || p.inDoor) continue
                    if (rectsOverlap(p.x, p.y, p.width, p.height, key.x, key.y, KEY_SIZE, KEY_SIZE)) {
                        key = key.copy(collected = true, carrierId = p.id)
                        sfx.add(GameSfxEvent.KEY_PICKUP)
                        break
                    }
                }
            } else if (carrier != null && carrier.alive) {
                val followX = if (carrier.facingRight) carrier.x - 28f else carrier.x + carrier.width + 2f
                val followY = carrier.y + 6f
                val kx = key.x + (followX - key.x) * (10f * dt).coerceAtMost(1f)
                val ky = key.y + (followY - key.y) * (10f * dt).coerceAtMost(1f)
                key = key.copy(x = kx, y = ky)

                if (rectsOverlap(
                        carrier.x, carrier.y, carrier.width, carrier.height,
                        level.doorX, level.doorY, DOOR_WIDTH, DOOR_HEIGHT
                    )
                ) {
                    key = key.copy(doorUnlocked = true)
                    sfx.add(GameSfxEvent.DOOR_OPEN)
                }
            }
        }

        // Door entry once unlocked
        if (key.doorUnlocked) {
            for (i in players.indices) {
                val p = players[i]
                if (!p.alive || p.inDoor) continue
                if (rectsOverlap(
                        p.x, p.y, p.width, p.height,
                        level.doorX + 6f, level.doorY + 6f, DOOR_WIDTH - 12f, DOOR_HEIGHT - 8f
                    )
                ) {
                    players[i] = p.copy(inDoor = true, vx = 0f, vy = 0f)
                    sfx.add(GameSfxEvent.ENTER_DOOR)
                }
            }
        }

        val allInDoor = players.isNotEmpty() && players.all { it.inDoor }
        if (allInDoor) {
            sfx.add(GameSfxEvent.STAGE_CLEAR)
        }

        return state.copy(
            elapsedMs = newElapsed,
            players = players,
            key = key,
            boxes = boxes,
            balls = updatedBalls,
            ballGoals = updatedGoals,
            counterBlocks = updatedCounters,
            buttons = updatedButtons,
            gates = updatedGates,
            platforms = finalPlatforms,
            hazardActive = hazardActiveMap,
            flipState = flipState,
            lightsOn = lightsOn,
            lightWarning = lightWarning,
            stageCleared = allInDoor,
            deathCount = state.deathCount + deathDelta,
            sfxEvents = sfx.distinct()
        )
    }

    private fun triggerCounterBlock(
        id: String,
        counters: MutableList<CounterBlockRuntime>,
        sfx: MutableList<GameSfxEvent>
    ) {
        val idx = counters.indexOfFirst { it.id == id }
        if (idx < 0) return
        val cur = counters[idx]
        if (cur.remainingCount > 0 && cur.hitCooldownMs <= 0L) {
            val next = cur.remainingCount - 1
            counters[idx] = cur.copy(remainingCount = next, hitCooldownMs = 170L)
            sfx.add(if (next <= 0) GameSfxEvent.BLOCK_BREAK else GameSfxEvent.BUTTON_PRESS)
        }
    }

    private fun wasDeepInside(px: Float, py: Float, pw: Float, ph: Float, s: SolidRect): Boolean {
        val ox = min(px + pw, s.x + s.w) - max(px, s.x)
        val oy = min(py + ph, s.y + s.h) - max(py, s.y)
        return ox > 8f && oy > 10f
    }

    private fun resolveSolidPushOut(p: PlayerState, solids: List<SolidRect>, worldWidth: Float): PlayerState {
        var nx = p.x
        var ny = p.y
        for (s in solids) {
            if (rectsOverlap(nx + 2f, ny + 2f, p.width - 4f, p.height - 4f, s.x, s.y, s.w, s.h)) {
                val pushTop = (ny + p.height) - s.y
                val pushBot = (s.y + s.h) - ny
                val pushLeft = (nx + p.width) - s.x
                val pushRight = (s.x + s.w) - nx
                val minPen = min(min(pushTop, pushBot), min(pushLeft, pushRight))
                when (minPen) {
                    pushTop -> ny = s.y - p.height
                    pushBot -> ny = s.y + s.h
                    pushLeft -> nx = s.x - p.width
                    else -> nx = s.x + s.w
                }
            }
        }
        return p.copy(x = nx.coerceIn(0f, worldWidth - p.width), y = ny)
    }

    private fun conveyorSpeedAt(feetX: Float, feetY: Float, width: Float, level: LevelDefinition): Float {
        for (c in level.platforms) {
            if (c.type != PlatformType.CONVEYOR) continue
            val horizOverlap = feetX + width > c.x + 4f && feetX < c.x + c.width - 4f
            if (horizOverlap && feetY >= c.y - 8f && feetY <= c.y + 14f) {
                return c.beltSpeed
            }
        }
        return 0f
    }

    private fun isStandingOn(p: PlayerState, sx: Float, sy: Float, sw: Float, sh: Float): Boolean {
        val horiz = p.x + p.width - 4f > sx && p.x + 4f < sx + sw
        return if (!p.gravityInverted) {
            horiz && abs((p.y + p.height) - sy) <= 4f
        } else {
            horiz && abs(p.y - (sy + sh)) <= 4f
        }
    }

    private fun rectsOverlap(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
    }

    private fun hypot(dx: Float, dy: Float): Float {
        return sqrt(dx * dx + dy * dy)
    }

    private data class SolidRect(
        val id: String,
        val x: Float,
        val y: Float,
        val w: Float,
        val h: Float,
        val type: PlatformType,
        val dx: Float = 0f,
        val dy: Float = 0f,
        val bounceVelocity: Float = -820f,
        val isCounterBlock: Boolean = false
    )
}
