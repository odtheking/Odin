package com.odtheking.odin.clickgui

import com.odtheking.odin.utils.ui.compose.UiHost
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

abstract class OdinScreen(title: Component) : Screen(title) {

    protected abstract val ui: UiHost

    override fun init() {
        ui.settle()
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean =
        ui.click(event, doubleClick) || super.mouseClicked(event, doubleClick)

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean =
        ui.drag(event) || super.mouseDragged(event, dragX, dragY)

    override fun mouseReleased(event: MouseButtonEvent): Boolean =
        ui.release(event) || super.mouseReleased(event)

    override fun mouseScrolled(mouseX: Double, mouseY: Double, horizontalAmount: Double, verticalAmount: Double): Boolean =
        ui.scroll(mouseX, mouseY, verticalAmount) ||
            super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)

    override fun charTyped(event: CharacterEvent): Boolean = ui.char(event) || super.charTyped(event)

    override fun keyPressed(event: KeyEvent): Boolean = ui.key(event) || super.keyPressed(event)

    override fun onClose() {
        ui.dismiss()
        super.onClose()
    }

    override fun isPauseScreen(): Boolean = false
    
    // if you want you can port the vars directly into where their called but this
    // way keeps more parity between .3 and .4 so itd be easier to maintain.
    override fun extractRenderState(graphics:GuiGraphicsExtractor) {
        extractRenderState(
            graphics,
            minecraft.mouseHandler.getScaledXPos(minecraft.window).toInt(),
            minecraft.mouseHandler.getScaledYPos(minecraft.window).toInt(),
            minecraft.deltaTracker.gameTimeDeltaTicks
        )
        super.extractRenderState(graphics)
    }
    open fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {}
}