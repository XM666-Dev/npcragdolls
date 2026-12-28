package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientRagdollManager;
import com.xm666.npcragdolls.handler.ModelHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value = ClientRagdollManager.class, remap = false)
public abstract class ClientRagdollManagerMixin {
    @ModifyArgs(method = {"createFromEntity", "captureSpawnData"}, require = 2, at = @At(value = "INVOKE",
            target = "Lcom/raiiiden/ragdollified/client/ClientRagdoll$SpawnData;<init>"))
    private static void npcragdolls$useDisplayedSpecies(Args args) {
        int entityId = args.get(0);
        args.set(2, ModelHandler.ragdollMobType(entityId, args.get(2)));
        args.set(17, ModelHandler.ragdollIsBaby(entityId, args.get(17)));
    }
}
