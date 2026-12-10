package com.odtheking.odin.utils.skyblock.dungeon

import com.odtheking.odin.OdinMod.mc
import com.odtheking.odin.OdinMod.scope
import com.odtheking.odin.events.*
import com.odtheking.odin.events.core.on
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.features.impl.dungeon.LeapMenu
import com.odtheking.odin.features.impl.dungeon.LeapMenu.odinSorting
import com.odtheking.odin.features.impl.dungeon.map.DungeonScan
import com.odtheking.odin.utils.network.WebUtils.hasBonusPaulScore
import com.odtheking.odin.utils.noControlCodes
import com.odtheking.odin.utils.romanToInt
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.network.protocol.game.ClientboundTabListPacket
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.player.Player
import kotlin.jvm.optionals.getOrNull

object DungeonListener {

    var dungeonTeammates: ArrayList<DungeonPlayer> = ArrayList(5)
    var dungeonTeammatesNoSelf: List<DungeonPlayer> = ArrayList(4)
    var leapTeammates: List<DungeonPlayer> = ArrayList(4)

    private var expectingBloodUpdate = false
    var dungeonStats = DungeonStats()
    var puzzles = ArrayList<Puzzle>()
    var floor: Floor? = null
    var inBoss = false
    var paul = false

    private fun getBoss(): Boolean = with(mc.player) {
        if (this == null || floor?.floorNumber == null) return false
        when (floor?.floorNumber) {
            1 -> x > -71 && z > -39
            in 2..4 -> x > -39 && z > -39
            in 5..6 -> x > -39 && z > -7
            7 -> x > -7 && z > -7
            else -> false
        }
    }

    init {
        on<TickEvent.End> {
            if (!DungeonUtils.inDungeons) return@on
            val newInBoss = getBoss()
            if (newInBoss == inBoss) return@on
            inBoss = newInBoss
            DungeonUtils.updateScore()
        }

        on<LevelEvent.Load> {
            Blessing.entries.forEach { it.reset() }
            dungeonTeammatesNoSelf = emptyList()
            dungeonStats = DungeonStats()
            expectingBloodUpdate = false
            leapTeammates = emptyList()
            dungeonTeammates.clear()
            puzzles.clear()
            inBoss = false
            floor = null
            paul = false
            DungeonUtils.updateScore()
        }

        on<RoomEnterEvent> {
            dungeonStats.knownSecrets = DungeonScan.rooms.sumOf { if (it.walkedInto) it.data?.maxSecrets ?: 0 else 0 }
        }

        onReceive<ClientboundPlayerInfoUpdatePacket> {
            if (!DungeonUtils.inDungeons && LocationUtils.currentArea != Island.Unknown) return@onReceive
            val tabListEntries = entries().mapNotNull { it.displayName?.string }.ifEmpty { return@onReceive }
            updateDungeonTeammates(tabListEntries)
            updateDungeonStats(tabListEntries)
            getDungeonPuzzles(tabListEntries)
            DungeonUtils.updateScore()
        }

        onReceive<ClientboundSetPlayerTeamPacket> {
            val text = parameters.getOrNull()?.let { it.playerPrefix.string.plus(it.playerSuffix.string).noControlCodes } ?: return@onReceive

            floorRegex.find(text)?.groupValues?.get(1)?.let {
                if (floor == null) {
                    scope.launch(Dispatchers.IO) { paul = hasBonusPaulScore() }
                    val detectedFloor = Floor.valueOf(it)
                    floor = detectedFloor
                    FloorEnterEvent(detectedFloor).postAndCatch()
                }
            }

            clearedRegex.find(text)?.groupValues?.get(1)?.toIntOrNull()?.let {
                if (dungeonStats.percentCleared != it && expectingBloodUpdate) dungeonStats.bloodDone = true
                dungeonStats.percentCleared = it
                DungeonUtils.updateScore()
            }

            dungeonStats.elapsedTime = timeRegex.find(text)?.groupValues?.get(1) ?: dungeonStats.elapsedTime
        }

        onReceive<ClientboundTabListPacket> {
            if (!DungeonUtils.inDungeons) return@onReceive
            Blessing.entries.forEach { blessing ->
                blessing.regex.find(footer.string)?.let { blessing.current = romanToInt(it.groupValues[1]) }
            }
        }

        on<MessageEvent.Chat> {
            if (!DungeonUtils.inDungeons) return@on
            if (expectingBloodRegex.matches(message)) expectingBloodUpdate = true
            doorOpenRegex.find(message)?.let { dungeonStats.doorOpener = it.groupValues[1] }
            deathRegex.find(message)?.let { match ->
                dungeonTeammates.find { teammate ->
                    teammate.name == (match.groupValues[1].takeUnless { it == "You" } ?: mc.player?.name?.string)
                }?.let { it.deaths++ }
            }

            val partyMatch = partyMessageRegex.find(message) ?: return@on
            when (partyMatch.groupValues[2].lowercase()) {
                "mimic killed", "mimic slain", "mimic killed!", "mimic dead", "mimic dead!", ->
                    if (DungeonUtils.isFloor(6, 7)) dungeonStats.mimicKilled = true

                "prince killed", "prince slain", "prince killed!", "prince dead", "prince dead!", ->
                    dungeonStats.princeKilled = true

                "bat killed", "bat slain", "bat killed!", "bat dead", "bat dead!" ->
                    dungeonStats.batKillers.add(partyMatch.groupValues[1])

                "blaze done!", "blaze done", "blaze puzzle solved!" ->
                    puzzles.find { it == Puzzle.BLAZE }.let { it?.status = PuzzleStatus.Completed }

                else -> return@on
            }
            DungeonUtils.updateScore()
        }

        on<EntityEvent.Remove> {
            DungeonUtils.dungeonTeammates.forEach {
                val id = it.entity?.id ?: return@forEach
                if (entity.id == id) it.entity = null
            }
        }

        on<EntityEvent.Add> {
            if (entity.type == EntityTypes.PLAYER && entity.uuid.version() == 4 && DungeonUtils.inDungeons)
                DungeonUtils.dungeonTeammates.find { it.entity == null && it.name == entity.name.string }?.entity = entity as? Player
        }
    }

    private fun getDungeonPuzzles(tabList: List<String>) {
        for (entry in tabList) {
            val (name, status, player) = puzzleRegex.find(entry)?.destructured ?: continue
            val puzzle = Puzzle.entries.find { it.displayName == name }?.takeIf { it != Puzzle.UNKNOWN } ?: continue
            if (puzzle !in puzzles) puzzles.add(puzzle)

            if (player.isNotEmpty()) puzzle.player = player
            puzzle.status = when (status) {
                "✖" -> PuzzleStatus.Failed
                "✔" -> PuzzleStatus.Completed
                "✦" -> PuzzleStatus.Incomplete
                else -> continue
            }
        }
    }

    private fun updateDungeonStats(text: List<String>) {
        for (entry in text) {
            with(dungeonStats) {
                secretsPercent = secretPercentRegex.find(entry)?.groupValues?.get(1)?.toFloatOrNull() ?: secretsPercent
                completedRooms = completedRoomsRegex.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: completedRooms
                secretsFound = secretCountRegex.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: secretsFound
                openedRooms = openedRoomsRegex.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: openedRooms
                puzzleCount = puzzleCountRegex.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: puzzleCount
                deaths = deathsRegex.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: deaths
                crypts = cryptRegex.find(entry)?.groupValues?.get(1)?.toIntOrNull() ?: crypts
                elapsedTime = timeRegex.find(entry)?.groupValues?.get(1) ?: elapsedTime
            }
        }
    }

    private fun updateDungeonTeammates(tabList: List<String>) = mc.execute {
        dungeonTeammates = DungeonUtils.getDungeonTeammates(dungeonTeammates, tabList)
        dungeonTeammatesNoSelf = dungeonTeammates.filter { it.name != mc.player?.name?.string }

        leapTeammates =
            when (LeapMenu.type) {
                LeapMenu.Sorting.ODIN -> odinSorting(dungeonTeammatesNoSelf.sortedBy { it.clazz.priority }).toList()
                LeapMenu.Sorting.CLASS -> dungeonTeammatesNoSelf.sortedWith(compareBy({ it.clazz.ordinal }, { it.name }))
                LeapMenu.Sorting.NAME -> dungeonTeammatesNoSelf.sortedBy { it.name }
                LeapMenu.Sorting.CUSTOM -> dungeonTeammatesNoSelf.sortedBy { DungeonUtils.customLeapOrder.indexOf(it.name.lowercase()).takeIf { index -> index != -1 } ?: Int.MAX_VALUE }
                LeapMenu.Sorting.NONE -> dungeonTeammatesNoSelf
            }
    }

    private val puzzleRegex = Regex("^ (\\w+(?: \\w+)*|\\?\\?\\?): \\[([✖✔✦])] ?(?:\\((\\w+)\\))?$")
    private val expectingBloodRegex = Regex("^\\[BOSS] The Watcher: You have proven yourself. You may pass.")
    private val doorOpenRegex = Regex("^(?:\\[\\w+] )?(\\w+) opened a (?:WITHER|Blood) door!")
    private val secretPercentRegex = Regex("^ Secrets Found: ([\\d.]+)%$")
    private val deathRegex = Regex("☠ (\\w{1,16}) .* and became a ghost\\.")
    private val timeRegex = Regex("^ Time: ((?:\\d+h ?)?(?:\\d+m ?)?\\d+s)$")
    private val completedRoomsRegex = Regex("^ Completed Rooms: (\\d+)$")
    private val clearedRegex = Regex("^Cleared: (\\d+)% \\(\\d+\\)$")
    private val secretCountRegex = Regex("^ Secrets Found: (\\d+)$")
    private val openedRoomsRegex = Regex("^ Opened Rooms: (\\d+)$")
    private val floorRegex = Regex("The Catacombs \\((\\w+)\\)$")
    private val partyMessageRegex = Regex("^Party > (?:\\[[^]]+] )*(\\w{1,16}): (.+)$")
    private val puzzleCountRegex = Regex("^Puzzles: \\((\\d+)\\)$")
    private val deathsRegex = Regex("^Team Deaths: (\\d+)$")
    private val cryptRegex = Regex("^ Crypts: (\\d+)$")

    data class DungeonStats(
        var secretsFound: Int = 0,
        var secretsPercent: Float = 0f,
        var knownSecrets: Int = 0,
        var crypts: Int = 0,
        var openedRooms: Int = 0,
        var completedRooms: Int = 0,
        var deaths: Int = 0,
        var percentCleared: Int = 0,
        var elapsedTime: String = "0s",
        private var _mimicKilled: Boolean = false,
        var princeKilled: Boolean = false,
        val batKillers: MutableSet<String> = mutableSetOf(),
        var batKilled: Boolean = false,
        var doorOpener: String = "Unknown",
        var bloodDone: Boolean = false,
        var puzzleCount: Int = 0,
    ) {
        val numBatsKilled: Int get() = batKillers.size

        var mimicKilled: Boolean
            get() = _mimicKilled
            set(value) {
                if (value && !DungeonUtils.isFloor(6, 7)) {
                    error("Attempted to set mimicKilled = true on floor that has no mimic")
                }
                _mimicKilled = value
            }
    }
}