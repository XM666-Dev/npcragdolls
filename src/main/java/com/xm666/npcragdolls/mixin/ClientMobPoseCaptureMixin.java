package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.MobModelHelper;
import com.raiiiden.ragdollified.MobPoseCapture;
import com.raiiiden.ragdollified.client.ClientMobPoseCapture;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityCustomNpc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ClientMobPoseCapture.class, remap = false)
public abstract class ClientMobPoseCaptureMixin {
    @Inject(method = "captureNow", at = @At("HEAD"), cancellable = true)
    private static void npcragdolls$captureDisplayedEntity(
            LivingEntity entity,
            MobModelHelper.ModelType modelType,
            CallbackInfoReturnable<Boolean> cir) {
        if (!(entity instanceof EntityCustomNpc npc)) {
            return;
        }

        LivingEntity displayedEntity = npc.modelData.getEntity(npc);
        if (displayedEntity == null || displayedEntity == entity) {
            return;
        }

        boolean captured = ClientMobPoseCapture.captureNow(displayedEntity, modelType);
        if (captured) {
            MobPoseCapture.MobPose pose = MobPoseCapture.getAndRemovePose(displayedEntity.getId());
            if (pose != null) {
                MobPoseCapture.storePose(entity.getId(), pose);
            } else {
                captured = false;
            }
        }
        cir.setReturnValue(captured);
    }
}
