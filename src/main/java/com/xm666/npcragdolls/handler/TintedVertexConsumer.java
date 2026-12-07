package com.xm666.npcragdolls.handler;

import com.mojang.blaze3d.vertex.VertexConsumer;

public final class TintedVertexConsumer implements VertexConsumer {
    private final VertexConsumer delegate;
    private final int red;
    private final int green;
    private final int blue;

    public TintedVertexConsumer(VertexConsumer delegate, int tint) {
        this.delegate = delegate;
        red = (tint >> 16) & 0xFF;
        green = (tint >> 8) & 0xFF;
        blue = tint & 0xFF;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        delegate.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        delegate.setColor(red * this.red / 255, green * this.green / 255, blue * this.blue / 255, alpha);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        delegate.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        delegate.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        delegate.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        delegate.setNormal(x, y, z);
        return this;
    }

    @Override
    public void addVertex(float x, float y, float z, int color, float u, float v,
                          int overlay, int light, float normalX, float normalY, float normalZ) {
        int alpha = (color >>> 24) & 0xFF;
        int tintedRed = ((color >>> 16) & 0xFF) * red / 255;
        int tintedGreen = ((color >>> 8) & 0xFF) * green / 255;
        int tintedBlue = (color & 0xFF) * blue / 255;
        delegate.addVertex(x, y, z, (alpha << 24) | (tintedRed << 16) | (tintedGreen << 8) | tintedBlue,
                u, v, overlay, light, normalX, normalY, normalZ);
    }
}
