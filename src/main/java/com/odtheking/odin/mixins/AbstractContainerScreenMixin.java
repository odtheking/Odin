package com.odtheking.odin.mixins;

import com.odtheking.odin.events.GuiEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin extends Screen{
    protected AbstractContainerScreenMixin(Component title){super(title);}

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void onRender(GuiGraphicsExtractor graphics,CallbackInfo ci) {
        if (new GuiEvent.Render(this, graphics).postAndCatch()) ci.cancel();
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void onMouseClickedSlot(SlotWidget slotWidget, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
        if (new GuiEvent.SlotClick(this, slotId, buttonNum, containerInput).postAndCatch()) ci.cancel();
    }
}