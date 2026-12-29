package com.odtheking.odin.mixins;

import com.odtheking.odin.events.GuiEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SlotWidget.class)
public class SlotWidgetMixin{
    @Shadow @Final private Slot slot;
    @Inject(method = "extractWidgetRenderState", at = @At(value="HEAD"), cancellable = true)
    private void onDrawSlot(GuiGraphicsExtractor graphics,CallbackInfo ci) {
        if (new GuiEvent.RenderSlot(graphics, slot).postAndCatch()) ci.cancel();
    }
    @Inject(method="extractTooltipForNextRenderPass",at=@At(value="INVOKE", target="Lnet/minecraft/client/gui/components/AbstractWidget;extractTooltipForNextRenderPass(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"), cancellable=true)
    private void onDrawTooltip(GuiGraphicsExtractor graphics,CallbackInfo ci){
        if (new GuiEvent.DrawTooltip(graphics).postAndCatch()) ci.cancel();
        //TODO make sure this works while not hovering over stuff but also dosent render twice per frame
    }
}
