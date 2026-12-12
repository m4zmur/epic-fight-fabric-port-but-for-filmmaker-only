package yesman.epicfight.api.client.event.types.platform;

import yesman.epicfight.api.event.CancelableEvent;
import yesman.epicfight.api.event.Event;

/// Base of the client events that mirror the vanilla/Fabric client callbacks Epic Fight needs.
///
/// These are regular Epic Fight [Event]s dispatched through [yesman.epicfight.api.client.event.EpicFightClientEventHooks],
/// so no separate event-bus implementation is required.
public abstract class ClientEvent extends Event implements CancelableEvent {
    /// Kept for callers that used the previous shim API. Only cancelling is supported, matching
    /// [Event#cancel()].
    public void setCanceled(boolean canceled) {
        if (canceled) {
            this.cancel();
        }
    }
}
