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

@Mixin(LivingEntity.class)
public abstract class MixinJumpEvent {
    // LivingJumpEvent (client side)
    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void epicfight$clientJump(CallbackInfo ci) {
        LivingEntity self = (LivingEntity)(Object)this;

        if (self.level().isClientSide) {
            EpicFightClientEventHooks.Control.LIVING_JUMP.post(new LivingJumpEvent(self));
        }
    }
}
