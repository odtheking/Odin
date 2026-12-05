package com.odtheking.mixin.mixins;

import com.odtheking.odin.features.impl.render.Camera;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CameraType.class)
public class CameraMixin{
    
    @Inject(method = "cycle", at = @At("RETURN"), cancellable = true)
    private static void noBackCamera(CallbackInfoReturnable<CameraType> cir) {
        if(Camera.INSTANCE.getEnabled()&&cir.getReturnValue()==CameraType.THIRD_PERSON_FRONT){
            cir.setReturnValue(CameraType.FIRST_PERSON);
        }
    }
}

