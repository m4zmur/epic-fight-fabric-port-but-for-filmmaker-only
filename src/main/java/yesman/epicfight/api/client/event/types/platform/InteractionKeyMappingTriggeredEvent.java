package yesman.epicfight.api.client.event.types.platform;

import net.minecraft.client.KeyMapping;
import net.minecraft.world.InteractionHand;
import yesman.epicfight.api.client.event.EpicFightClientEventHooks;

/// Posted when a vanilla interaction key (attack / use / pick block) is triggered, so Epic Fight can
/// consume the click instead of letting vanilla handle it.
public final class InteractionKeyMappingTriggeredEvent extends ClientEvent {
    private final int button;
    private final KeyMapping keyMapping;
    private final InteractionHand hand;
    private boolean swingHand = true;

    private InteractionKeyMappingTriggeredEvent(int button, KeyMapping keyMapping, InteractionHand hand) {
        this.button = button;
        this.keyMapping = keyMapping;
        this.hand = hand;
    }

    /// Creates the event and dispatches it to the registered listeners.
    public static InteractionKeyMappingTriggeredEvent fire(int button, KeyMapping keyMapping, InteractionHand hand) {
        return EpicFightClientEventHooks.Control.INTERACTION_KEY_MAPPING.post(new InteractionKeyMappingTriggeredEvent(button, keyMapping, hand));
    }

    public boolean shouldSwingHand() { return this.swingHand; }
    public void setSwingHand(boolean swingHand) { this.swingHand = swingHand; }
    public int getButton() { return this.button; }
    public KeyMapping getKeyMapping() { return this.keyMapping; }
    public InteractionHand getHand() { return this.hand; }
    public boolean isAttack() { return this.button == 0; }
    public boolean isUseItem() { return this.button == 1; }
    public boolean isPickBlock() { return this.button == 2; }
}
