package com.odtheking.odin.features.impl.skyblock

import com.mojang.blaze3d.platform.InputConstants
import com.odtheking.odin.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.clickgui.settings.impl.DropdownSetting
import com.odtheking.odin.clickgui.settings.impl.KeybindSetting
import com.odtheking.odin.events.ScreenEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.clickSlot
import com.odtheking.odin.utils.createSoundSettings
import com.odtheking.odin.utils.playSoundSettings
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

object LoadoutKeybinds : Module(
    name = "Loadout Keybinds",
    description = "Allows you to use keybinds to navigate the loadout.",
    key = null
) {
    private val nextPageKeybind by KeybindSetting("Next Page", InputConstants.KEY_RIGHT, desc = "Keybind to go to the next page in the loadout.")
    private val previousPageKeybind by KeybindSetting("Previous Page", InputConstants.KEY_LEFT, desc = "Keybind to go to the previous page in the loadout.")

    private val soundDropdown by DropdownSetting("Sounds", desc = "")
    private val doSound by BooleanSetting("Sound On Swap", false, "Plays a sound when you swap loadouts").withDependency { soundDropdown }
    private val sound = createSoundSettings("Sound", "entity.experience_orb.pickup") { soundDropdown }

    private val advanced by DropdownSetting("Show Settings", desc = "Shows keybinds to equip each loadout slot directly.")
    private val loadout1 by KeybindSetting("Loadout 1", InputConstants.KEY_1, desc = "Keybind to equip the first loadout slot.").withDependency { advanced }
    private val loadout2 by KeybindSetting("Loadout 2", InputConstants.KEY_2, desc = "Keybind to equip the second loadout slot.").withDependency { advanced }
    private val loadout3 by KeybindSetting("Loadout 3", InputConstants.KEY_3, desc = "Keybind to equip the third loadout slot.").withDependency { advanced }
    private val loadout4 by KeybindSetting("Loadout 4", InputConstants.KEY_4, desc = "Keybind to equip the fourth loadout slot.").withDependency { advanced }
    private val loadout5 by KeybindSetting("Loadout 5", InputConstants.KEY_5, desc = "Keybind to equip the fifth loadout slot.").withDependency { advanced }
    private val loadout6 by KeybindSetting("Loadout 6", InputConstants.KEY_6, desc = "Keybind to equip the sixth loadout slot.").withDependency { advanced }
    private val loadout7 by KeybindSetting("Loadout 7", InputConstants.KEY_7, desc = "Keybind to equip the seventh loadout slot.").withDependency { advanced }
    private val loadout8 by KeybindSetting("Loadout 8", InputConstants.KEY_8, desc = "Keybind to equip the eighth loadout slot.").withDependency { advanced }
    private val loadout9 by KeybindSetting("Loadout 9", InputConstants.KEY_9, desc = "Keybind to equip the ninth loadout slot.").withDependency { advanced }
    private val loadout10 by KeybindSetting("Loadout 10", InputConstants.KEY_0, desc = "Keybind to equip the tenth loadout slot.").withDependency { advanced }
    private val loadout11 by KeybindSetting("Loadout 11", InputConstants.KEY_MINUS, desc = "Keybind to equip the eleventh loadout slot.").withDependency { advanced }
    private val loadout12 by KeybindSetting("Loadout 12", InputConstants.KEY_EQUALS, desc = "Keybind to equip the twelfth loadout slot.").withDependency { advanced }

    private val loadoutRegex = Regex("\\((\\d)/(\\d)\\) Loadout")
    private val loadoutSlots = intArrayOf(
        14, 15, 16,
        23, 24, 25,
        32, 33, 34,
        41, 42, 43
    )

    init {
        on<ScreenEvent.MouseClick> {
            if (screen is AbstractContainerScreen<*> && onClick(screen, InputConstants.Type.MOUSE.getOrCreate(click.button()))) cancel()
        }

        on<ScreenEvent.KeyPress> {
            if (screen is AbstractContainerScreen<*> && onClick(screen, InputConstants.getKey(input))) cancel()
        }
    }

    private fun onClick(screen: AbstractContainerScreen<*>, key: InputConstants.Key): Boolean {
        val (current, total) = loadoutRegex.find(screen.title.string)?.destructured?.let {
            it.component1().toIntOrNull() to it.component2().toIntOrNull()
        } ?: return false
        if (current == null || total == null) return false

        val index = when (key) {
            nextPageKeybind -> if (current < total) 44 else return false
            previousPageKeybind -> if (current > 1) 17 else return false
            else -> {
                val keyIndex = arrayOf(loadout1, loadout2, loadout3, loadout4, loadout5, loadout6, loadout7, loadout8, loadout9, loadout10, loadout11, loadout12)
                    .indexOf(key)
                if (keyIndex == -1) return false

                loadoutSlots.getOrNull(keyIndex) ?: return false
            }
        }

        mc.player?.clickSlot(index)
        if (doSound) playSoundSettings(sound())
        return true
    }
}