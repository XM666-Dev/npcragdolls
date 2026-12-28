package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.network.RagdollSpawnPacket;
import com.xm666.npcragdolls.handler.ModelHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = RagdollSpawnPacket.class, remap = false)
public abstract class RagdollSpawnPacketMixin {
    @ModifyArgs(method = "handleClient", require = 1, at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdoll$SpawnData;<init>"))
    private static void npcragdolls$useDisplayedSpecies(Args args) {
        int entityId = args.get(0);
        args.set(2, ModelHandler.ragdollMobType(entityId, args.get(2)));
        args.set(17, ModelHandler.ragdollIsBaby(entityId, args.get(17)));
    }
}
