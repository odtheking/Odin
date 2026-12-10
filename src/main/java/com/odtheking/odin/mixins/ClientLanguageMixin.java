package com.odtheking.odin.mixins;

import com.odtheking.odin.features.impl.render.CustomNameReplacer;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientLanguage.class)
public class ClientLanguageMixin {

    @ModifyArg(method = "getVisualOrder(Lnet/minecraft/network/chat/FormattedText;)Lnet/minecraft/util/FormattedCharSequence;", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resources/language/FormattedBidiReorder;reorder(Lnet/minecraft/network/chat/FormattedText;Z)Lnet/minecraft/util/FormattedCharSequence;"), index = 0)
    private FormattedText replaceNames(FormattedText text) {
        return CustomNameReplacer.replaceTextIfNeeded(text);
    }
}
