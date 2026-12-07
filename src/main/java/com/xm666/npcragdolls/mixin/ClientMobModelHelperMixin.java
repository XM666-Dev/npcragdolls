package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientMobModelHelper;
import com.xm666.npcragdolls.handler.ModelHandler;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ClientMobModelHelper.class, remap = false)
public abstract class ClientMobModelHelperMixin {
    @Redirect(
            method = {"getActualModelType", "modelTypeOf"},
            remap = true,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;getRenderer(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/renderer/entity/EntityRenderer;"))
    private static EntityRenderer<?> npcragdolls$getActualNpcRenderer(
            EntityRenderDispatcher dispatcher, Entity entity) {
        Entity displayedEntity = ModelHandler.getDisplayedEntity(entity);
        EntityRenderer<?> renderer = dispatcher.getRenderer(displayedEntity);
        ModelHandler.cacheDisplayedTexture(entity, displayedEntity, renderer);
        return renderer;
    }
}
