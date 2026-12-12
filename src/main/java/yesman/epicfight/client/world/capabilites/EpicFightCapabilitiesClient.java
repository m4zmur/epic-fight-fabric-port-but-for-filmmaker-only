package yesman.epicfight.client.world.capabilites;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.registry.entries.EpicFightAttachmentTypes;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;
import yesman.epicfight.world.capabilities.provider.AttachmentEntityPatchProvider;

import java.util.Optional;

/// Client-only half of [yesman.epicfight.world.capabilities.EpicFightCapabilities].
///
/// The dedicated server must never load [LocalPlayer] or [LocalPlayerPatch], so every member that mentions
/// those types lives here and is called from client code only.
public final class EpicFightCapabilitiesClient {

    private EpicFightCapabilitiesClient() {}

    /// Returns [LocalPlayerPatch] from a local player, or null when the entity has no such patch.
    public static @Nullable LocalPlayerPatch getLocalPlayerPatch(@Nullable LocalPlayer localPlayer) {
        if (localPlayer != null) {
            AttachmentEntityPatchProvider attachmentEntitypatchProvider = EpicFightAttachmentTypes.getPatchProvider(localPlayer);
            EntityPatch<?> entitypatch = attachmentEntitypatchProvider.getCapability();

            if (entitypatch != null && LocalPlayerPatch.class.isAssignableFrom(entitypatch.getClass())) {
                return (LocalPlayerPatch)entitypatch;
            }
        }

        return null;
    }

    /// Returns [LocalPlayerPatch] from the cached client player.
    public static @Nullable LocalPlayerPatch getCachedLocalPlayerPatch() {
        if (Minecraft.getInstance().player == null) {
            return null;
        }

        return getLocalPlayerPatch(Minecraft.getInstance().player);
    }

    /// Returns [LocalPlayerPatch] from the cached client player, wrapped by [Optional].
    public static Optional<LocalPlayerPatch> getCachedLocalPlayerPatchAsOptional() {
        return Optional.ofNullable(getCachedLocalPlayerPatch());
    }

    /// Returns [LocalPlayerPatch] from an entity, wrapped by [Optional].
    public static Optional<LocalPlayerPatch> getLocalPlayerPatchAsOptional(@Nullable Entity entity) {
        if (entity != null) {
            AttachmentEntityPatchProvider attachmentEntitypatchProvider = EpicFightAttachmentTypes.getPatchProvider(entity);
            EntityPatch<?> entitypatch = attachmentEntitypatchProvider.getCapability();

            if (entitypatch instanceof LocalPlayerPatch localplayerpatch) {
                return Optional.of(localplayerpatch);
            }
        }

        return Optional.empty();
    }
}
