package yesman.epicfight.compat.betterthirdperson;

import yesman.epicfight.client.camera.EpicFightTpsCameraDisableState;
import yesman.epicfight.client.camera.EpicFightTpsCameraDisabledReason;
import yesman.epicfight.compat.ICompatModule;

/// Mematikan perspektif TPS milik Epic Fight bila Better Third Person terpasang (keduanya mengubah kamera orang ketiga).
public final class BetterThirdPersonCompat implements ICompatModule {
    @Override
    public void onClientInit() {
        EpicFightTpsCameraDisableState.disable(EpicFightTpsCameraDisabledReason.BetterThirdPerson);
    }
}
