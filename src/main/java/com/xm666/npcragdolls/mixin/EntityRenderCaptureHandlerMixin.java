package com.xm666.npcragdolls.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.raiiiden.ragdollified.MobModelHelper;
import com.raiiiden.ragdollified.client.ClientEvents;
import com.raiiiden.ragdollified.client.ClientModelSnapshots;
import com.raiiiden.ragdollified.client.EntityRenderCaptureHandler;
import com.xm666.npcragdolls.handler.ModelHandler;
import com.xm666.npcragdolls.handler.NpcRenderCache;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityRenderCaptureHandler.class, remap = false)
public abstract class EntityRenderCaptureHandlerMixin {
    @Inject(method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Z)V",
            at = @At("HEAD"))
    private static void npcragdolls$captureNpcAppearance(LivingEntity entity, Object renderer,
                                                         MobModelHelper.ModelType modelType, boolean atDeath,
                                                         CallbackInfo ci) {
        if (entity instanceof EntityNPCInterface npc) {
            NpcRenderCache.capture(npc);
        }
    }

    @Redirect(
            method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/raiiiden/ragdollified/client/ClientModelSnapshots;capture(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;)V"))
    private static void npcragdolls$skipNpcModelSnapshot(LivingEntity entity, Object model) {
        if (entity instanceof EntityNPCInterface && !ModelHandler.usesDisplayedRenderer(entity)) {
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
    private static EntityModel<?> npcragdolls$getDisplayedModel(LivingEntityRenderer<?, ?> renderer,
                                                                @Local(argsOnly = true) LivingEntity entity) {
        return ModelHandler.resolveDisplayedModel(entity, renderer);
    }

    @WrapOperation(
            method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;Lcom/raiiiden/ragdollified/MobModelHelper$ModelType;Z)V",
            remap = true,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/resources/ResourceLocation;"))
    private static ResourceLocation npcragdolls$getNpcTexture(
            LivingEntityRenderer<?, ?> renderer, Entity entity, Operation<ResourceLocation> original) {
        if (entity instanceof LivingEntity living && ModelHandler.usesDisplayedRenderer(living)) {
            ResourceLocation texture = ModelHandler.displayedTexture(living);
            if (texture != null) {
                return texture;
            }
        }
        return original.call(renderer, entity);
    }

    @ModifyArg(
            method = "captureRenderState(Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/raiiiden/ragdollified/client/GenericRigExtractor;refreshAtDeath(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static LivingEntity npcragdolls$refreshDisplayedRig(LivingEntity entity) {
        return ModelHandler.getDisplayedEntity(entity);
    }

    @WrapOperation(
            method = "onRenderLivingPost",
            at = @At(value = "INVOKE",
                    target = "Lcom/raiiiden/ragdollified/client/ClientMobModelHelper;measurePackFit(Lnet/minecraft/world/entity/LivingEntity;Ljava/lang/Object;)V"))
    private static void npcragdolls$measureDisplayedModel(LivingEntity entity, Object model, Operation<Void> original,
                                                          @Local(argsOnly = true) ClientEvents.LivingRender event) {
        if (entity instanceof EntityNPCInterface) {
            model = ModelHandler.resolveDisplayedModel(entity, event.getRenderer());
        }
        original.call(entity, model);
    }
}
