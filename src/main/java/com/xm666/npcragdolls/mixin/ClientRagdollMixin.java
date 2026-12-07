package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientPhysicsWorld;
import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.xm666.npcragdolls.handler.NpcRagdollTint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientRagdoll.class, remap = false)
public abstract class ClientRagdollMixin implements NpcRagdollTint {
    @Unique
    private int npcragdolls$tint = 0xFFFFFF;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void npcragdolls$copyNpcTint(ClientRagdoll.SpawnData data, ClientPhysicsWorld world, CallbackInfo ci) {
        npcragdolls$tint = ((NpcRagdollTint) data).npcragdolls$getTint();
    }

    @Override
    public int npcragdolls$getTint() {
        return npcragdolls$tint;
    }

}
