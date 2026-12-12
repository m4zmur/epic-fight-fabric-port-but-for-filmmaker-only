package yesman.epicfight.platform.fabric.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.platform.CustomizeGuiOverlayEvent;
import yesman.epicfight.api.client.event.types.platform.RenderGuiEvent;
import yesman.epicfight.api.client.event.types.platform.RenderHandEvent;
import yesman.epicfight.api.client.event.types.platform.RenderLivingEvent;

@Mixin(BossHealthOverlay.class)
public abstract class MixinBossBarEvent {
    // CustomizeGuiOverlayEvent.BossEventProgress
    @Inject(method = "drawBar(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/BossEvent;)V", at = @At("HEAD"), cancellable = true)
    private void epicfight$bossBar(GuiGraphics guiGraphics, int x, int y, BossEvent bossEvent, CallbackInfo ci) {
        if (bossEvent instanceof LerpingBossEvent lerping && EpicFightClientEventHooks.HUD.BOSS_EVENT_PROGRESS.post(new CustomizeGuiOverlayEvent.BossEventProgress(guiGraphics, lerping, x, y)).isCanceled()) {
            ci.cancel();
        }
    }
}
