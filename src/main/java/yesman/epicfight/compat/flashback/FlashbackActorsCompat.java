package yesman.epicfight.compat.flashback;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import yesman.epicfight.main.EpicFightMod;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;

/// Soft compatibility with Flashback Actors (`fbactors`).
///
/// Flashback Actors records performer actions through vanilla hooks (`Player#attack`, `LivingEntity#swing`).
/// Epic Fight cancels both while in Epic Fight mode: the swing never reaches the vanilla path and damage is
/// applied by [yesman.epicfight.api.animation.types.AttackAnimation] instead of `Player#attack`. Without a
/// bridge, a recorded take contains walk frames but no attack/swing events, so the actor clone never throws
/// a punch during playback.
///
/// Everything here is reflective so the mod has no build-time dependency on Flashback Actors and stays inert
/// when it is not installed.
public final class FlashbackActorsCompat {

    public static final String MOD_ID = "fbactors";

    private static volatile boolean resolved = false;
    private static volatile boolean available = false;
    private static volatile boolean combatWarningLogged = false;

    private static Field recorderField;
    private static Field viewerField;
    private static Method isRecordingMethod;
    private static Method isPerformerMethod;
    private static Method captureSwingMethod;
    private static Method onAttackMethod;
    private static Method actorModePhaseMethod;
    private static Method settingsMethod;
    private static Field combatEnabledField;

    private FlashbackActorsCompat() {}

    /// True while a Flashback Actors take is being recorded inside the replay editor.
    public static boolean isTakeRecording() {
        if (!resolve()) {
            return false;
        }

        try {
            Object phase = actorModePhaseMethod.invoke(null);
            return phase instanceof Enum<?> value && "RECORDING".equals(value.name());
        } catch (Throwable ignored) {
            return false;
        }
    }

    /// Called when an Epic Fight attack animation starts. Vanilla `swing` is skipped in Epic Fight mode,
    /// so this is the only way Flashback Actors learns that the performer threw a punch.
    public static void recordSwing(ServerPlayer player) {
        if (!isPerformerRecording(player)) {
            return;
        }

        try {
            captureSwingMethod.invoke(null, player, InteractionHand.MAIN_HAND, null, -1);
        } catch (Throwable ignored) {
            // Flashback Actors internals changed; never break the attack itself.
        }
    }

    /// Called from the client when a synchronized Epic Fight attack animation starts on the take viewer.
    /// The recording client sees the server echo, which is also present when a take replays an existing
    /// recording (there is no serverbound attack in that case). The take recorder itself lives on the
    /// server thread, so the capture is queued there.
    public static void recordSwingFromClient(UUID attackerId) {
        if (!isTakeRecording()) {
            return;
        }

        try {
            Object recorder = recorderField.get(null);

            if (recorder == null) {
                return;
            }

            Object viewerObject = viewerField.get(recorder);

            if (!(viewerObject instanceof ServerPlayer viewer) || !viewer.getUUID().equals(attackerId)) {
                return;
            }

            MinecraftServer server = viewer.server;

            if (server != null) {
                server.execute(() -> recordSwing(viewer));
            }
        } catch (Throwable ignored) {
            // Take recording is best-effort; never disturb the animation.
        }
    }

    /// Called when Epic Fight resolves an attack against an entity. Records the target so the actor clone
    /// repeats the punch towards the same entity during playback (when actor combat is enabled).
    public static void recordAttack(Player player, Entity target) {
        if (!(player instanceof ServerPlayer serverPlayer) || !isPerformerRecording(serverPlayer)) {
            return;
        }

        try {
            if (target != null) {
                onAttackMethod.invoke(null, target.getUUID(), serverPlayer);
            }

            warnIfCombatDisabled();
        } catch (Throwable ignored) {
            // Flashback Actors internals changed; never break the attack itself.
        }
    }

    private static boolean isPerformerRecording(ServerPlayer player) {
        if (!resolve()) {
            return false;
        }

        try {
            Object recorder = recorderField.get(null);

            if (recorder == null || !(Boolean) isRecordingMethod.invoke(recorder)) {
                return false;
            }

            return (Boolean) isPerformerMethod.invoke(recorder, player.getUUID());
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void warnIfCombatDisabled() {
        if (combatWarningLogged || settingsMethod == null || combatEnabledField == null) {
            return;
        }

        try {
            Object settings = settingsMethod.invoke(null);

            if (settings != null && !(Boolean) combatEnabledField.get(settings)) {
                combatWarningLogged = true;
                EpicFightMod.LOGGER.warn("Flashback Actors: 'Actor combat' is disabled, so Epic Fight attacks are recorded as swings but cannot hit actors. Enable it in Flashback Actors settings > Combat if the scene needs hit reactions.");
            }
        } catch (Throwable ignored) {
            combatWarningLogged = true;
        }
    }

    private static boolean resolve() {
        if (resolved) {
            return available;
        }

        resolved = true;

        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) {
            return false;
        }

        try {
            Class<?> flashbackActors = Class.forName("pdx.dev.fbactors.FlashbackActors");
            Class<?> takeRecorder = Class.forName("pdx.dev.fbactors.record.TakeRecorder");
            Class<?> actorMode = Class.forName("pdx.dev.fbactors.actor.ActorMode");
            Class<?> fbSettings = Class.forName("pdx.dev.fbactors.settings.FbSettings");

            recorderField = flashbackActors.getField("RECORDER");
            viewerField = takeRecorder.getDeclaredField("viewer");
            viewerField.setAccessible(true);
            onAttackMethod = flashbackActors.getMethod("onAttack", UUID.class, ServerPlayer.class);
            isRecordingMethod = takeRecorder.getMethod("isRecording");
            isPerformerMethod = takeRecorder.getMethod("isPerformer", UUID.class);
            captureSwingMethod = takeRecorder.getMethod("captureSwing", LivingEntity.class, InteractionHand.class, String.class, int.class);
            actorModePhaseMethod = actorMode.getMethod("phase");
            settingsMethod = fbSettings.getMethod("settings");
            combatEnabledField = fbSettings.getField("combatEnabled");

            available = true;
            EpicFightMod.LOGGER.info("Flashback Actors detected; Epic Fight attack swings are recorded for actor takes.");
        } catch (Throwable ignored) {
            available = false;
        }

        return available;
    }
}
