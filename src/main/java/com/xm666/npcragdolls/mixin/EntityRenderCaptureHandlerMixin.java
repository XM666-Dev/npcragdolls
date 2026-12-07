package com.xm666.npcragdolls.mixin;

import com.raiiiden.ragdollified.client.ClientModelSnapshots;
import com.raiiiden.ragdollified.client.EntityRenderCaptureHandler;
import com.xm666.npcragdolls.handler.ModelHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = EntityRenderCaptureHandler.class, remap = false)
public abstract class EntityRenderCaptureHandlerMixin {
    @Redirect(
            method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/raiiiden/ragdollified/client/ClientModelSnapshots;capture(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;)V"))
    private static void npcragdolls$skipNpcModelSnapshot(LivingEntity entity, Object model) {
        if (entity instanceof EntityNPCInterface) {
            ClientModelSnapshots.evict(entity.getId());
            return;
        }
        ClientModelSnapshots.capture(entity, model);
    }

    @Redirect(
            method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Z)V",
            remap = true,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getModel()Lnet/minecraft/client/model/EntityModel;"))
    private static EntityModel<?> npcragdolls$getDisplayedModel(LivingEntityRenderer<?, ?> renderer) {
        return ModelHandler.resolveDisplayedModel(renderer);
    }

    @Redirect(
            method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Z)V",
            remap = true,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"))
    private static <T extends LivingEntity> ResourceLocation npcragdolls$getDisplayedTexture(
            LivingEntityRenderer<T, ?> renderer, Entity entity) {
        Entity displayedEntity = ModelHandler.getDisplayedEntity(entity);
        if (displayedEntity != entity) {
            EntityRenderer<?> displayedRenderer = Minecraft.getInstance()
                    .getEntityRenderDispatcher()
                    .getRenderer(displayedEntity);
            return ((EntityRenderer<Entity>) displayedRenderer).getTextureLocation(displayedEntity);
        }
        return renderer.getTextureLocation((T) entity);
    }
}
