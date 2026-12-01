package com.odtheking.odin.features.impl.dungeon

import com.odtheking.odin.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.*
import com.odtheking.odin.events.*
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.Color.Companion.withAlpha
import com.odtheking.odin.utils.Colors
import com.odtheking.odin.utils.createSoundSettings
import com.odtheking.odin.utils.getBlockBounds
import com.odtheking.odin.utils.handlers.schedule
import com.odtheking.odin.utils.playSoundSettings
import com.odtheking.odin.utils.render.BoxStyle
import com.odtheking.odin.utils.render.drawStyledBox
import com.odtheking.odin.utils.skyblock.dungeon.DungeonUtils
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import java.util.concurrent.CopyOnWriteArrayList

object SecretClicked : Module(
    name = "Secret Clicked",
    description = "Provides both audio and visual feedback when a secret is clicked."
) {
    private val boxesDropdown by DropdownSetting("Secret Boxes Dropdown", desc = "Shows settings for the boxes drawn around clicked secrets.")
    private val boxes by BooleanSetting("Secret Boxes", true, desc = "Whether or not to render boxes around clicked secrets.").withDependency { boxesDropdown }
    private val style by SelectorSetting("Box style", BoxStyle.FILLED_OUTLINE, desc = "The style of the box.").withDependency { boxesDropdown && boxes }
    private val color by ColorSetting("Box color", Colors.MINECRAFT_GOLD.withAlpha(.8f), true, desc = "The color of the box.").withDependency { boxesDropdown && boxes }
    private val depthCheck by BooleanSetting("Depth check", false, desc = "Boxes show through walls.").withDependency { boxesDropdown && boxes }
    private val lockedColor by ColorSetting("Locked Color", Colors.MINECRAFT_RED.withAlpha(.8f), true, desc = "The color of the box when the chest is locked.").withDependency { boxesDropdown && boxes }
    private val timeToStay by NumberSetting("Time To Stay", 7, 1..120, 0.5, desc = "The time the chests should remain highlighted.", unit = "s").withDependency { boxesDropdown && boxes }
    private val boxInBoss by BooleanSetting("Box In Boss", false, desc = "Highlight clicks in boss.").withDependency { boxesDropdown && boxes }
    private val toggleItems by BooleanSetting("Item Boxes", true, desc = "Render boxes for collected items.").withDependency { boxesDropdown && boxes }

    private val chimeDropdownSetting by DropdownSetting("Secret Chime Dropdown", desc = "Shows settings for the sound played when a secret is clicked.")
    private val chime by BooleanSetting("Secret Chime", true, desc = "Whether or not to play a sound when a secret is clicked.").withDependency { chimeDropdownSetting }
    private val soundSettings = createSoundSettings("Chime Sound", "entity.blaze.hurt") { chimeDropdownSetting && chime }
    private val chimeInBoss by BooleanSetting("Chime In Boss", false, desc = "Prevent playing the sound if in boss room.").withDependency { chimeDropdownSetting && chime }

    private val closeOnInput by BooleanSetting("Close Chest On Input", false, desc = "Closes a secret chest when you press any key or mouse button while it is open.")

    private data class Secret(val aabb: AABB, var locked: Boolean = false)
    private val clickedSecretsList = CopyOnWriteArrayList<Secret>()
    private var lastPlayed = System.currentTimeMillis()

    init {
        on<SecretPickupEvent.Interact> {
            secretBox(blockPos)
            secretChime()
        }

        on<ScreenEvent.KeyPress> {
            if (closeSecretChest(screen)) cancel()
        }

        on<ScreenEvent.MouseClick> {
            if (closeSecretChest(screen)) cancel()
        }

        on<SecretPickupEvent.Bat> {
            secretBox(BlockPos(packet.x.toInt(), packet.y.toInt(), packet.z.toInt()))
            secretChime()
        }

        on<SecretPickupEvent.Item> {
            if (toggleItems) secretBox(entity.blockPosition())
            secretChime()
        }

        on<MessageEvent.Chat> {
            if (message == "That chest is locked!") clickedSecretsList.lastOrNull()?.locked = true
        }

        on<RenderExtractEvent> {
            if (!boxes || !DungeonUtils.inDungeons || (DungeonUtils.inBoss && !boxInBoss) || clickedSecretsList.isEmpty()) return@on

            clickedSecretsList.forEach { secret ->
                drawStyledBox(secret.aabb, if (secret.locked) lockedColor else color, style, depthCheck)
            }
        }

        on<LevelEvent.Load> {
            clickedSecretsList.clear()
        }
    }

    private fun closeSecretChest(screen: Screen): Boolean {
        if (!closeOnInput) return false
        screen.onClose()
        return true
    }

    private fun secretChime() {
        if (!chime || (DungeonUtils.inBoss && !chimeInBoss) || System.currentTimeMillis() - lastPlayed <= 10) return
        playSoundSettings(soundSettings())
        lastPlayed = System.currentTimeMillis()
    }

    private fun secretBox(pos: BlockPos) {
        if (!boxes || (DungeonUtils.inBoss && !boxInBoss) || clickedSecretsList.any { it.aabb.intersects(pos) }) return
        clickedSecretsList.add(Secret(pos.getBlockBounds()?.move(pos) ?: AABB(pos)))
        schedule(timeToStay * 20) { clickedSecretsList.removeFirstOrNull() }
    }
}