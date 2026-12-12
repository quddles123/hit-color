package dev.custom.hitcolor;

import com.mojang.blaze3d.platform.NativeImage;
import dev.custom.hitcolor.mixin.OverlayTextureAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Minecraft's overlay texture is 16x16. The hurt flash of bodies samples row 3. Rows 0-7 are all
 * red in vanilla and row 0 is otherwise unused, so this mod gives row 0 to armor. That is what
 * lets body and armor have separate colours.
 */
public final class OverlayColors {
    public static final int ARMOR_ROW = 0;
    private static final int VANILLA = 0xB2FF0000;

    private OverlayColors() {}

    /** Overlay alpha is inverted: 255 means no tint, 0 means solid colour. */
    private static int argb(HitColorConfig.Target t) {
        float strength = Math.max(0f, Math.min(1f, t.strength));
        int alpha = Math.round((1f - strength) * 255f);
        return (alpha << 24) | (t.rgb & 0xFFFFFF);
    }

    public static void apply() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameRenderer == null) return;
        OverlayTexture overlay = mc.gameRenderer.overlayTexture();
        DynamicTexture texture = ((OverlayTextureAccessor) overlay).customhitcolor$getTexture();
        NativeImage pixels = texture.getPixels();
        if (pixels == null) return;

        HitColorConfig cfg = HitColorConfig.get();
        int body = cfg.body.enabled ? argb(cfg.body) : VANILLA;
        int armor = argb(cfg.armor);
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) {
                pixels.setPixel(x, y, y == ARMOR_ROW ? armor : body);
            }
        }
        texture.upload();
    }
}
