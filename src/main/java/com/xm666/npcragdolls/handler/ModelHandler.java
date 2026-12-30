package com.xm666.npcragdolls.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.client.renderer.RenderCustomNpc;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;

public class ModelHandler {
    public static String ragdollMobType(int entityId, String originalType) {
        LivingEntity displayed = findAlternateEntity(entityId);
        return displayed == null ? originalType : BuiltInRegistries.ENTITY_TYPE
                .getResourceKey(displayed.getType())
                .map(key -> key.location().toString())
                .orElse(originalType);
    }

    public static boolean ragdollIsBaby(int entityId, boolean originalIsBaby) {
        LivingEntity displayed = findAlternateEntity(entityId);
        return displayed == null ? originalIsBaby : displayed.isBaby();
    }

    private static LivingEntity findAlternateEntity(int entityId) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(entityId) instanceof EntityCustomNpc npc) {
            LivingEntity displayed = getDisplayedEntity(npc);
            return displayed == npc ? null : displayed;
        }
        return null;
    }

    public static LivingEntity getDisplayedEntity(LivingEntity entity) {
        if (entity instanceof EntityCustomNpc npc) {
            LivingEntity displayed = npc.modelData.getEntity(npc);
            if (displayed != null && !(displayed instanceof EntityNPCInterface)) {
                return displayed;
            }
        }
        return entity;
    }

    public static EntityModel<?> resolveDisplayedModel(LivingEntity entity, LivingEntityRenderer<?, ?> renderer) {
        if (renderer instanceof RenderCustomNpc<?, ?> npcRenderer) {
            LivingEntity displayed = getDisplayedEntity(entity);
            if (displayed == entity) {
                return npcRenderer.npcmodel;
            }
            if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(displayed)
                    instanceof LivingEntityRenderer<?, ?> displayedRenderer) {
                return displayedRenderer.getModel();
            }
            return null;
        }
        return renderer.getModel();
    }

    public static boolean usesDisplayedRenderer(LivingEntity entity) {
        return entity instanceof EntityCustomNpc npc && npc.modelData.simpleRender && getDisplayedEntity(npc) != npc;
    }

    public static int ragdollTint(EntityNPCInterface npc) {
        int tint = npc.display.getTint() & 0xFFFFFF;
        if (tint == 0xFFFFFF || !(npc instanceof EntityCustomNpc customNpc)) {
            return tint;
        }
        LivingEntity displayed = getDisplayedEntity(customNpc);
        if (displayed != npc && customNpc.modelData.simpleRender) {
            return 0xFFFFFF;
        }

        if (Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(displayed)
                instanceof LivingEntityRenderer<?, ?> renderer) {
            EntityModel<?> model = renderer instanceof RenderCustomNpc<?, ?> npcRenderer
                    ? npcRenderer.npcmodel : renderer.getModel();
            int shaderColor = FastColor.ARGB32.opaque(tint);
            int vertexColor = switch (model) {
                // The CustomNPCs model mixin writes tint in ARGB for the base mesh and ageable layers.
                case AgeableListModel<?> ageable -> shaderColor;
                // The alternate-model adapter passes an ABGR color to hierarchical models.
                case HierarchicalModel<?> hierarchical when displayed != npc ->
                        FastColor.ABGR32.fromArgb32(shaderColor);
                case null, default -> 0xFFFFFFFF;
            };
            return FastColor.ARGB32.multiply(shaderColor, vertexColor) & 0xFFFFFF;
        }
        return tint;
    }

    public static ResourceLocation displayedTexture(LivingEntity entity) {
        LivingEntity displayed = getDisplayedEntity(entity);
        EntityRenderer<? super LivingEntity> renderer = Minecraft.getInstance().getEntityRenderDispatcher()
                .getRenderer(displayed);
        return renderer.getTextureLocation(displayed);
    }
}
