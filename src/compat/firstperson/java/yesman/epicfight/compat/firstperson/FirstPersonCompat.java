package yesman.epicfight.compat.firstperson;

import dev.tr7zw.firstperson.api.ActivationHandler;
import dev.tr7zw.firstperson.api.FirstPersonAPI;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import yesman.epicfight.compat.ICompatModule;
import yesman.epicfight.config.ClientConfig;
import yesman.epicfight.client.world.capabilites.EpicFightCapabilitiesClient;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

public class FirstPersonCompat implements ICompatModule {
    @Override
    public void onClientInit() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client ->
            FirstPersonAPI.getActivationHandlers().add(new ActivationHandler() {
                @Override
                public boolean preventFirstperson() {
                    LocalPlayerPatch playerpatch = EpicFightCapabilitiesClient.getCachedLocalPlayerPatch();

                    return playerpatch != null
                        && (playerpatch.getPlayerMode() == PlayerPatch.PlayerMode.EPICFIGHT || !ClientConfig.enableOriginalModel)
                        && ClientConfig.enableAnimatedFirstPersonModel;
                }
            }));
    }
}
