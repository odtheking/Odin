package com.odtheking.odin.events

import com.odtheking.odin.OdinMod
import com.odtheking.odin.events.core.CancellableEvent
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.Slot

abstract class GuiEvent(screenQ: Screen?) : CancellableEvent() {
    val screen: Screen = screenQ ?: OdinMod.mc.gui.screen()!!

    class Render(screen: Screen, val guiGraphics: GuiGraphicsExtractor) : GuiEvent(screen)

    class SlotClick(screen: Screen, val slotIndex: Int, val button: Int, val containerInput: ContainerInput) : GuiEvent(screen)

    class RenderSlot(val guiGraphics: GuiGraphicsExtractor,val slot: Slot) : GuiEvent(null) {
        val title: String = screen.title.string
    }

    class DrawTooltip(val guiGraphics: GuiGraphicsExtractor) : GuiEvent(null) {
        val title: String = screen.title.string
    }
}