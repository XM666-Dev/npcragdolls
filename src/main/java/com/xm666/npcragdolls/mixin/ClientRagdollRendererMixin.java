package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientRagdollRenderer;
import com.xm666.npcragdolls.handler.NpcRagdollTint;
import com.xm666.npcragdolls.handler.TintedVertexConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = ClientRagdollRenderer.class, remap = false)
public abstract class ClientRagdollRendererMixin {
    @ModifyArgs(method = "renderMobRagdoll", at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdollRenderer;renderMobModel"))
    private static void npcragdolls$applyNpcTint(Args args) {
        int tint = ((NpcRagdollTint) args.get(0)).npcragdolls$getTint();
        if (tint != 0xFFFFFF) {
            args.set(6, new TintedVertexConsumer(args.get(6), tint));
        }
    }
}
