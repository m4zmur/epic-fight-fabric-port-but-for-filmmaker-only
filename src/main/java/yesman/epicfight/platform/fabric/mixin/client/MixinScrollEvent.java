package yesman.epicfight.platform.fabric.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.client.event.impl.VanillaGeneralClientEventHooks;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;
import yesman.epicfight.api.client.event.types.platform.EntityRenderersEvent;
import yesman.epicfight.api.client.event.types.platform.InputEvent;
import yesman.epicfight.api.client.event.types.platform.LivingJumpEvent;
import yesman.epicfight.api.client.event.types.platform.MovementInputUpdateEvent;

@Mixin(MouseHandler.class)
public abstract class MixinScrollEvent {
    @Shadow
    @Final
    private Minecraft minecraft;

    // InputEvent.MouseScrollingEvent
    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void epicfight$scroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (this.minecraft.screen == null && EpicFightClientEventHooks.Control.MOUSE_SCROLL.post(new InputEvent.MouseScrollingEvent(xOffset, yOffset)).isCanceled()) {
            ci.cancel();
        }
    }
}
