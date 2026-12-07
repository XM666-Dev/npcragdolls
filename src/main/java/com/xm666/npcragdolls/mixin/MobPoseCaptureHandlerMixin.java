package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.MobPoseCaptureHandler;
import com.xm666.npcragdolls.handler.ModelHandler;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = MobPoseCaptureHandler.class, remap = false)
public abstract class MobPoseCaptureHandlerMixin {
    @Redirect(
            method = "onRenderLivingPre",
            remap = true,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getModel()Lnet/minecraft/client/model/EntityModel;"))
    private static EntityModel<?> npcragdolls$getDisplayedModel(LivingEntityRenderer<?, ?> renderer) {
        return ModelHandler.resolveDisplayedModel(renderer);
    }
}
