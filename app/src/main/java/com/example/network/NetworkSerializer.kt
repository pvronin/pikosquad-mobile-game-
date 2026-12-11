package com.example.network

import com.example.model.BallGoalRuntime
import com.example.model.BallRuntime
import com.example.model.BoxRuntime
import com.example.model.ButtonRuntime
import com.example.model.CounterBlockRuntime
import com.example.model.GameSfxEvent
import com.example.model.GameWorldState
import com.example.model.GateRuntime
import com.example.model.KeyRuntime
import com.example.model.LobbyPlayer
import com.example.model.PlatformRuntime
import com.example.model.PlayerInput
import com.example.model.PlayerState
import org.json.JSONArray
import org.json.JSONObject

object NetworkSerializer {

    fun encodeJoin(player: LobbyPlayer): String {
        return JSONObject().apply {
            put("t", "join")
            put("id", player.id)
            put("name", player.name)
            put("char", player.characterId)
            put("color", player.colorId)
            put("acc", player.accessoryId)
        }.toString()
    }

    fun encodeInput(playerId: String, input: PlayerInput): String {
        return JSONObject().apply {
            put("t", "input")
            put("id", playerId)
            put("dir", input.moveDir)
            put("jh", input.jumpHeld)
            put("jp", input.jumpJustPressed)
        }.toString()
    }

    fun encodeLobby(roomName: String, levelId: String, players: List<LobbyPlayer>): String {
        val arr = JSONArray()
        for (p in players) {
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("char", p.characterId)
                put("color", p.colorId)
                put("acc", p.accessoryId)
                put("host", p.isHost)
            })
        }
        return JSONObject().apply {
            put("t", "lobby")
            put("room", roomName)
            put("lvl", levelId)
            put("players", arr)
        }.toString()
    }

    fun encodeStartMatch(levelId: String): String {
        return JSONObject().apply {
            put("t", "start")
            put("lvl", levelId)
        }.toString()
    }

    fun encodeReturnLobby(): String {
        return JSONObject().apply {
            put("t", "lobby_return")
        }.toString()
    }

    fun encodeWorldState(state: GameWorldState): String {
        val playersArr = JSONArray()
        for (p in state.players) {
            playersArr.put(JSONObject().apply {
                put("id", p.id)
                put("n", p.name)
                put("ch", p.characterId)
                put("c", p.colorId)
                put("a", p.accessoryId)
                put("x", p.x.toDouble())
                put("y", p.y.toDouble())
                put("vx", p.vx.toDouble())
                put("vy", p.vy.toDouble())
                put("w", p.width.toDouble())
                put("h", p.height.toDouble())
                put("sc", p.scaleFactor.toDouble())
                put("fr", p.facingRight)
                put("og", p.onGround)
                put("gi", p.gravityInverted)
                put("wp", p.walkPhase.toDouble())
                put("in", p.inDoor)
                put("al", p.alive)
                put("sq", p.squashY.toDouble())
            })
        }

        val boxesArr = JSONArray()
        for (b in state.boxes) {
            boxesArr.put(JSONObject().apply {
                put("id", b.id)
                put("x", b.x.toDouble())
                put("y", b.y.toDouble())
                put("w", b.width.toDouble())
                put("h", b.height.toDouble())
                put("rq", b.requiredPlayers)
                put("ap", b.activePushers)
            })
        }

        val ballsArr = JSONArray()
        for (bl in state.balls) {
            ballsArr.put(JSONObject().apply {
                put("id", bl.id)
                put("x", bl.x.toDouble())
                put("y", bl.y.toDouble())
                put("r", bl.radius.toDouble())
                put("sd", bl.scored)
            })
        }

        val ballGoalsArr = JSONArray()
        for (bg in state.ballGoals) {
            ballGoalsArr.put(JSONObject().apply {
                put("id", bg.id)
                put("sd", bg.scored)
            })
        }

        val countersArr = JSONArray()
        for (cb in state.counterBlocks) {
            countersArr.put(JSONObject().apply {
                put("id", cb.id)
                put("rc", cb.remainingCount)
            })
        }

        val btnsArr = JSONArray()
        for (bt in state.buttons) {
            btnsArr.put(JSONObject().apply {
                put("id", bt.id)
                put("pr", bt.pressed)
                put("sc", bt.standingCount)
                put("rc", bt.requiredCount)
            })
        }

        val gatesArr = JSONArray()
        for (g in state.gates) {
            gatesArr.put(JSONObject().apply {
                put("id", g.id)
                put("op", g.open)
            })
        }

        val platsArr = JSONArray()
        for (pl in state.platforms) {
            platsArr.put(JSONObject().apply {
                put("id", pl.id)
                put("x", pl.x.toDouble())
                put("y", pl.y.toDouble())
                put("in", pl.intact)
                put("ct", pl.crumbleTimerMs)
            })
        }

        val hazObj = JSONObject()
        for ((k, v) in state.hazardActive) {
            hazObj.put(k, v)
        }

        val sfxArr = JSONArray()
        for (ev in state.sfxEvents) {
            sfxArr.put(ev.name)
        }

        return JSONObject().apply {
            put("t", "state")
            put("lvl", state.levelId)
            put("el", state.elapsedMs)
            put("fl", state.flipState)
            put("lo", state.lightsOn)
            put("lw", state.lightWarning)
            put("clr", state.stageCleared)
            put("dc", state.deathCount)
            put("kx", state.key.x.toDouble())
            put("ky", state.key.y.toDouble())
            put("kc", state.key.carrierId ?: "")
            put("kcol", state.key.collected)
            put("kdo", state.key.doorUnlocked)
            put("p", playersArr)
            put("bx", boxesArr)
            put("bl", ballsArr)
            put("bg", ballGoalsArr)
            put("cb", countersArr)
            put("bt", btnsArr)
            put("gt", gatesArr)
            put("pl", platsArr)
            put("hz", hazObj)
            put("sx", sfxArr)
        }.toString()
    }

    fun decodeLobbyPlayers(arr: JSONArray): List<LobbyPlayer> {
        val list = mutableListOf<LobbyPlayer>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                LobbyPlayer(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    characterId = o.optString("char", "cat"),
                    colorId = o.getString("color"),
                    accessoryId = o.getString("acc"),
                    isHost = o.optBoolean("host", false)
                )
            )
        }
        return list
    }

    fun decodeWorldState(o: JSONObject): GameWorldState {
        val pArr = o.getJSONArray("p")
        val players = mutableListOf<PlayerState>()
        for (i in 0 until pArr.length()) {
            val po = pArr.getJSONObject(i)
            players.add(
                PlayerState(
                    id = po.getString("id"),
                    name = po.getString("n"),
                    characterId = po.optString("ch", "cat"),
                    colorId = po.getString("c"),
                    accessoryId = po.getString("a"),
                    x = po.getDouble("x").toFloat(),
                    y = po.getDouble("y").toFloat(),
                    vx = po.getDouble("vx").toFloat(),
                    vy = po.getDouble("vy").toFloat(),
                    width = po.optDouble("w", 44.0).toFloat(),
                    height = po.optDouble("h", 46.0).toFloat(),
                    scaleFactor = po.optDouble("sc", 1.0).toFloat(),
                    facingRight = po.getBoolean("fr"),
                    onGround = po.getBoolean("og"),
                    gravityInverted = po.getBoolean("gi"),
                    walkPhase = po.getDouble("wp").toFloat(),
                    inDoor = po.getBoolean("in"),
                    alive = po.getBoolean("al"),
                    squashY = po.getDouble("sq").toFloat()
                )
            )
        }

        val bxArr = o.getJSONArray("bx")
        val boxes = (0 until bxArr.length()).map { i ->
            val bo = bxArr.getJSONObject(i)
            BoxRuntime(
                id = bo.getString("id"),
                x = bo.getDouble("x").toFloat(),
                y = bo.getDouble("y").toFloat(),
                width = bo.getDouble("w").toFloat(),
                height = bo.getDouble("h").toFloat(),
                requiredPlayers = bo.getInt("rq"),
                activePushers = bo.getInt("ap")
            )
        }

        val blArr = o.optJSONArray("bl")
        val balls = if (blArr != null) {
            (0 until blArr.length()).map { i ->
                val blo = blArr.getJSONObject(i)
                BallRuntime(
                    id = blo.getString("id"),
                    x = blo.getDouble("x").toFloat(),
                    y = blo.getDouble("y").toFloat(),
                    radius = blo.getDouble("r").toFloat(),
                    scored = blo.optBoolean("sd", false)
                )
            }
        } else emptyList()

        val bgArr = o.optJSONArray("bg")
        val ballGoals = if (bgArr != null) {
            (0 until bgArr.length()).map { i ->
                val bgo = bgArr.getJSONObject(i)
                BallGoalRuntime(
                    id = bgo.getString("id"),
                    scored = bgo.optBoolean("sd", false)
                )
            }
        } else emptyList()

        val cbArr = o.optJSONArray("cb")
        val counters = if (cbArr != null) {
            (0 until cbArr.length()).map { i ->
                val cbo = cbArr.getJSONObject(i)
                CounterBlockRuntime(
                    id = cbo.getString("id"),
                    remainingCount = cbo.getInt("rc")
                )
            }
        } else emptyList()

        val btArr = o.getJSONArray("bt")
        val buttons = (0 until btArr.length()).map { i ->
            val bto = btArr.getJSONObject(i)
            ButtonRuntime(
                id = bto.getString("id"),
                pressed = bto.getBoolean("pr"),
                standingCount = bto.getInt("sc"),
                requiredCount = bto.getInt("rc")
            )
        }

        val gtArr = o.getJSONArray("gt")
        val gates = (0 until gtArr.length()).map { i ->
            val go = gtArr.getJSONObject(i)
            GateRuntime(id = go.getString("id"), open = go.getBoolean("op"))
        }

        val plArr = o.getJSONArray("pl")
        val plats = (0 until plArr.length()).map { i ->
            val plo = plArr.getJSONObject(i)
            PlatformRuntime(
                id = plo.getString("id"),
                x = plo.getDouble("x").toFloat(),
                y = plo.getDouble("y").toFloat(),
                intact = plo.getBoolean("in"),
                crumbleTimerMs = plo.getLong("ct")
            )
        }

        val hzObj = o.getJSONObject("hz")
        val hazMap = mutableMapOf<String, Boolean>()
        val keys = hzObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            hazMap[k] = hzObj.getBoolean(k)
        }

        val sxArr = o.getJSONArray("sx")
        val sfx = mutableListOf<GameSfxEvent>()
        for (i in 0 until sxArr.length()) {
            runCatching { GameSfxEvent.valueOf(sxArr.getString(i)) }.getOrNull()?.let { sfx.add(it) }
        }

        val carrier = o.getString("kc").ifEmpty { null }
        return GameWorldState(
            levelId = o.getString("lvl"),
            elapsedMs = o.getLong("el"),
            players = players,
            key = KeyRuntime(
                x = o.getDouble("kx").toFloat(),
                y = o.getDouble("ky").toFloat(),
                carrierId = carrier,
                collected = o.getBoolean("kcol"),
                doorUnlocked = o.getBoolean("kdo")
            ),
            boxes = boxes,
            balls = balls,
            ballGoals = ballGoals,
            counterBlocks = counters,
            buttons = buttons,
            gates = gates,
            platforms = plats,
            hazardActive = hazMap,
            flipState = o.optBoolean("fl", true),
            lightsOn = o.optBoolean("lo", true),
            lightWarning = o.optBoolean("lw", false),
            stageCleared = o.getBoolean("clr"),
            deathCount = o.getInt("dc"),
            sfxEvents = sfx
        )
    }
}
