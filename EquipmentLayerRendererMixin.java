package dev.custom.hitcolor.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.custom.hitcolor.HitColorConfig;
import dev.custom.hitcolor.OverlayColors;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Vanilla armor render types ignore the overlay texture, so armor never flashes. While the wearer
 * is hurt, switch to a render type that reads the overlay and point it at the armor row.
 */
@Mixin(EquipmentLayerRenderer.class)
public abstract class EquipmentLayerRendererMixin {
    @Unique
    private static final String RENDER_LAYERS =
            "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;"
            + "Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;"
            + "Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V";

    @Unique
    private static boolean customhitcolor$tint(Object state) {
        return HitColorConfig.get().armor.enabled
                && state instanceof LivingEntityRenderState living
                && living.hasRedOverlay;
    }

    @WrapOperation(method = RENDER_LAYERS, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/rendertype/RenderTypes;armorCutoutNoCull(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType customhitcolor$armorType(Identifier texture, Operation<RenderType> original,
                                                @Local(argsOnly = true) Object state) {
        return customhitcolor$tint(state) ? RenderTypes.entityCutout(texture) : original.call(texture);
    }

    @WrapOperation(method = RENDER_LAYERS, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Sheets;armorTrimsSheet(Z)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private RenderType customhitcolor$trimType(boolean decal, Operation<RenderType> original,
                                               @Local(argsOnly = true) Object state) {
        return customhitcolor$tint(state)
                ? RenderTypes.entityCutout(Sheets.ARMOR_TRIMS_SHEET)
                : original.call(decal);
    }

    @ModifyArg(method = RENDER_LAYERS, index = 5, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private int customhitcolor$overlay(int overlay, @Local(argsOnly = true) Object state) {
        return customhitcolor$tint(state) ? OverlayTexture.pack(0, OverlayColors.ARMOR_ROW) : overlay;
    }
}
