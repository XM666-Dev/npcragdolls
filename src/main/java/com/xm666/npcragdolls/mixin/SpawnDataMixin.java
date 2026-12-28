package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.xm666.npcragdolls.handler.ModelHandler;
import com.xm666.npcragdolls.handler.NpcRagdollTint;
import com.xm666.npcragdolls.handler.NpcTintCache;
import net.minecraft.client.Minecraft;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientRagdoll.SpawnData.class, remap = false)
public abstract class SpawnDataMixin implements NpcRagdollTint {
    @Shadow
    @Final
    public int originalEntityId;

    @Unique
    private int npcragdolls$tint = 0xFFFFFF;

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void npcragdolls$captureNpcTint(CallbackInfo ci) {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            if (level.getEntity(originalEntityId) instanceof EntityNPCInterface npc) {
                if (!ModelHandler.usesDisplayedRenderer(npc)) {
                    npcragdolls$tint = npc.display.getTint();
                }
            } else {
                npcragdolls$tint = NpcTintCache.get(level, originalEntityId);
            }
        }
    }

    @Override
    public int npcragdolls$getTint() {
        return npcragdolls$tint;
    }

}
