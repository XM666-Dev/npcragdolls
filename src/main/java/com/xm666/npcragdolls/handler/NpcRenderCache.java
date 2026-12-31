package com.xm666.npcragdolls.handler;

import net.minecraft.client.multiplayer.ClientLevel;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class NpcRenderCache {
    private static final Map<ClientLevel, Map<Integer, Appearance>> APPEARANCES = new WeakHashMap<>();

    public record Appearance(int tint, float scale, NpcPartTransforms parts) {
        private static final Appearance DEFAULT = new Appearance(0xFFFFFF, 1.0F, NpcPartTransforms.DEFAULT);

        public static Appearance of(EntityNPCInterface npc) {
            int tint = ModelHandler.ragdollTint(npc);
            float modelSize = npc.display.getSize();
            NpcPartTransforms parts = npc instanceof EntityCustomNpc customNpc && !customNpc.modelData.hasEntity()
                    ? NpcPartTransforms.capture(customNpc.modelData) : NpcPartTransforms.DEFAULT;
            return new Appearance(tint, modelSize > 0 ? modelSize / 5.0F : 1.0F, parts);
        }
    }

    public static void capture(EntityNPCInterface npc) {
        if (npc.level() instanceof ClientLevel level) {
            APPEARANCES.computeIfAbsent(level, ignored -> new HashMap<>()).put(npc.getId(), Appearance.of(npc));
        }
    }

    public static Appearance get(ClientLevel level, int entityId) {
        var entity = level.getEntity(entityId);
        if (entity instanceof EntityNPCInterface npc) {
            return Appearance.of(npc);
        }
        Map<Integer, Appearance> appearances = APPEARANCES.get(level);
        return entity == null && appearances != null
                ? appearances.getOrDefault(entityId, Appearance.DEFAULT)
                : Appearance.DEFAULT;
    }
}
