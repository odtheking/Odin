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
import com.odtheking.odin.utils.loreString
import com.odtheking.odin.utils.modMessage
import com.odtheking.odin.utils.playSoundSettings
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen

object PetKeybinds : Module(
    name = "Pet Keybinds",
    description = "Keybinds for the pets menu."
) {
    private val unequipKeybind by KeybindSetting("Unequip", InputConstants.UNKNOWN, "Unequips the current Pet.")
    private val nextPageKeybind by KeybindSetting("Next Page", InputConstants.UNKNOWN, "Goes to the next page.")
    private val previousPageKeybind by KeybindSetting("Previous Page", InputConstants.UNKNOWN, "Goes to the previous page.")
    private val nounequip by BooleanSetting("Disable Unequip", false, desc = "Prevents using a pets keybind to unequip a pet. Does not prevent unequip keybind or normal clicking.")
    private val closeIfAlreadyEquipped by BooleanSetting("Close If Equipped", false, "If the pet is already equipped, closes the Pets menu instead.")

    private val soundDropdown by DropdownSetting("Sounds", desc = "")
    private val doSound by BooleanSetting("Sound On Swap", false, "Plays a sound when you swap loadouts").withDependency { soundDropdown }
    private val sound = createSoundSettings("Sound", "entity.experience_orb.pickup") { soundDropdown }

    private val advanced by DropdownSetting("Show Settings", desc = "Shows keybinds to equip each pet directly.")
    private val pet1 by KeybindSetting("Pet 1", InputConstants.KEY_1, "Pet 1 on the list.").withDependency { advanced }
    private val pet2 by KeybindSetting("Pet 2", InputConstants.KEY_2, "Pet 2 on the list.").withDependency { advanced }
    private val pet3 by KeybindSetting("Pet 3", InputConstants.KEY_3, "Pet 3 on the list.").withDependency { advanced }
    private val pet4 by KeybindSetting("Pet 4", InputConstants.KEY_4, "Pet 4 on the list.").withDependency { advanced }
    private val pet5 by KeybindSetting("Pet 5", InputConstants.KEY_5, "Pet 5 on the list.").withDependency { advanced }
    private val pet6 by KeybindSetting("Pet 6", InputConstants.KEY_6, "Pet 6 on the list.").withDependency { advanced }
    private val pet7 by KeybindSetting("Pet 7", InputConstants.KEY_7, "Pet 7 on the list.").withDependency { advanced }
    private val pet8 by KeybindSetting("Pet 8", InputConstants.KEY_8, "Pet 8 on the list.").withDependency { advanced }
    private val pet9 by KeybindSetting("Pet 9", InputConstants.KEY_9, "Pet 9 on the list.").withDependency { advanced }

    private val petSlots = intArrayOf(10, 11, 12, 13, 14, 15, 16, 19, 20)
    private val petsRegex = Regex("(?:\\((\\d)/(\\d)\\)\\s*)?Pets")

    init {
        on<ScreenEvent.MouseClick> {
            if (screen is AbstractContainerScreen<*> && onClick(screen, InputConstants.Type.MOUSE.getOrCreate(click.button()))) cancel()
        }

        on<ScreenEvent.KeyPress> {
            if (screen is AbstractContainerScreen<*> && onClick(screen, InputConstants.getKey(input))) cancel()
        }
    }

    private fun onClick(screen: AbstractContainerScreen<*>, key: InputConstants.Key): Boolean {
        val (current, total) = petsRegex.find(screen.title.string)?.destructured?.let {
            (it.component1().toIntOrNull() ?: 1) to (it.component2().toIntOrNull() ?: 1)
        } ?: return false

        var index = when (key) {
            nextPageKeybind -> if (current < total) 53 else return false.also { modMessage("§cYou are already on the last page.") }
            previousPageKeybind -> if (current > 1) 45 else return false.also { modMessage("§cYou are already on the first page.") }
            unequipKeybind ->
                screen.menu.slots.subList(10, 43)
                    .indexOfFirst { it.item.loreString.contains("Click to despawn!") }
                    .takeIf { it != -1 }?.plus(10) ?: return false.also { modMessage("§cCouldn't find equipped pet") }

            else -> {
                val petIndex = arrayOf(pet1, pet2, pet3, pet4, pet5, pet6, pet7, pet8, pet9).indexOf(key)
                if (petIndex == -1) return false

                petSlots.getOrNull(petIndex) ?: return false
            }
        }

        if (screen.menu.slots[index].item.loreString.contains("Click to despawn!") && key != unequipKeybind) {
            modMessage("§cThat pet is already equipped!")
            if (closeIfAlreadyEquipped) index = 49
            else if (nounequip) return false
        }

        mc.player?.clickSlot(index)
        if (doSound) playSoundSettings(sound())
        return true
    }
}