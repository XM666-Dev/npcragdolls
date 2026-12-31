package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientRagdoll;
import com.xm666.npcragdolls.handler.*;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientRagdoll.SpawnData.class, remap = false)
public abstract class SpawnDataMixin implements NpcRagdollTint, NpcRagdollScale {
    @Shadow
    @Final
    public int originalEntityId;

    @Shadow
    @Final
    @Mutable
    public String mobType;

    @Shadow
    @Final
    @Mutable
    public boolean isBaby;

    @Unique
    private int npcragdolls$tint = 0xFFFFFF;

    @Unique
    private float npcragdolls$modelScale = 1.0F;

    @Unique
    private NpcPartTransforms npcragdolls$partTransforms = NpcPartTransforms.DEFAULT;

    @Inject(method = "<init>*", at = @At("TAIL"))
    private void npcragdolls$captureNpcAppearance(CallbackInfo ci) {
        mobType = ModelHandler.ragdollMobType(originalEntityId, mobType);
        isBaby = ModelHandler.ragdollIsBaby(originalEntityId, isBaby);

        var level = Minecraft.getInstance().level;
        if (level != null) {
            var appearance = NpcRenderCache.get(level, originalEntityId);
            npcragdolls$tint = appearance.tint();
            npcragdolls$modelScale = appearance.scale();
            npcragdolls$partTransforms = appearance.parts();
        }
    }

    @Override
    public int npcragdolls$getTint() {
        return npcragdolls$tint;
    }

    @Override
    public float npcragdolls$getModelScale() {
        return npcragdolls$modelScale;
    }

    @Override
    public NpcPartTransforms npcragdolls$getPartTransforms() {
        return npcragdolls$partTransforms;
    }
}
