package yesman.epicfight.client.util;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import yesman.epicfight.platform.fabric.client.model.SeparateTransformsModels;

/// Client helpers that Epic Fight used to get from NeoForge's ClientHooks.
public final class ClientHooks {
    private ClientHooks() {}

    public static BakedModel handleCameraTransforms(PoseStack poseStack, BakedModel model, ItemDisplayContext context, boolean applyLeftHandTransform) {
        model.getTransforms().getTransform(context).apply(applyLeftHandTransform, poseStack);
        return model;
    }

    /// Resolves the model per display context (separate_transforms), applies its transform and returns it.
    public static BakedModel handleCameraTransforms(PoseStack poseStack, BakedModel model, ItemDisplayContext context, boolean applyLeftHandTransform, ItemStack stack) {
        BakedModel resolved = SeparateTransformsModels.resolve(stack, model, context);
        resolved.getTransforms().getTransform(context).apply(applyLeftHandTransform, poseStack);
        return resolved;
    }

    /// NeoForge raises the GUI far plane; the same value keeps Epic Fight's screens consistent.
    public static float getGuiFarPlane() {
        return 21000.0F;
    }
}
