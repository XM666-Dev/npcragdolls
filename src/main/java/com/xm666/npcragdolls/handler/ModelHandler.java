package com.xm666.npcragdolls.handler;

import com.raiiiden.ragdollified.client.ClientMobTextureCache;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;

public class ModelHandler {
    public static String ragdollMobType(int entityId, String originalType) {
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level != null && level.getEntity(entityId) instanceof EntityCustomNpc npc
                && getDisplayedEntity(npc).getType() == net.minecraft.world.entity.EntityType.PIG) {
            return "minecraft:pig";
        }
        return originalType;
    }

    public static Entity getDisplayedEntity(Entity entity) {
        if (!(entity instanceof EntityNPCInterface npc) || !(npc instanceof EntityCustomNpc customNpc)) {
            return entity;
        }

        LivingEntity displayedEntity = customNpc.modelData.getEntity(npc);
        return displayedEntity != null && displayedEntity != entity ? displayedEntity : entity;
    }

    public static EntityModel<?> resolveDisplayedModel(LivingEntityRenderer<?, ?> renderer) {
        if (renderer instanceof RenderCustomNpc<?, ?> npcRenderer) {
            Model displayedModel = npcRenderer.otherModel;
            if (displayedModel instanceof EntityModel<?> entityModel) {
                return entityModel;
            }
        }
        return renderer.getModel();
    }

    public static void cacheDisplayedTexture(Entity npc, Entity displayedEntity, EntityRenderer<?> renderer) {
        if (npc == displayedEntity) {
            return;
        }

        try {
            ResourceLocation texture = ((EntityRenderer<Entity>) renderer).getTextureLocation(displayedEntity);
            ClientMobTextureCache.cacheTexture(npc.getId(), texture);
        } catch (ClassCastException ignored) {
            // Keep Ragdollified's normal fallback for renderers with incompatible bridge methods.
        }
    }
}
