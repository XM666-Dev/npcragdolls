package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientMobModelHelper;
import com.xm666.npcragdolls.handler.ModelHandler;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = ClientMobModelHelper.class, remap = false)
public abstract class ClientMobModelHelperMixin {
    @ModifyVariable(method = {"getActualModelType", "measurePackFit"}, at = @At("HEAD"), argsOnly = true, require = 2)
    private static LivingEntity npcragdolls$useDisplayedEntity(LivingEntity entity) {
        return ModelHandler.getDisplayedEntity(entity);
    }
}
