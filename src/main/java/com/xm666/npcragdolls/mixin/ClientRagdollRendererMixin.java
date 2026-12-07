package com.xm666.npcragdolls.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.raiiiden.ragdollified.client.ClientRagdollRenderer;
import com.xm666.npcragdolls.handler.NpcRagdollTint;
import com.xm666.npcragdolls.handler.TintedVertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = ClientRagdollRenderer.class, remap = false)
public abstract class ClientRagdollRendererMixin {
    @ModifyArg(method = "renderMobRagdoll", index = 6, at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdollRenderer;renderMobModel"))
    private static VertexConsumer npcragdolls$applyNpcTint(VertexConsumer vc, @Local(argsOnly = true) ClientRagdoll ragdoll) {
        int tint = ((NpcRagdollTint) ragdoll).npcragdolls$getTint();
        return tint == 0xFFFFFF ? vc : new TintedVertexConsumer(vc, tint);
    }
}
