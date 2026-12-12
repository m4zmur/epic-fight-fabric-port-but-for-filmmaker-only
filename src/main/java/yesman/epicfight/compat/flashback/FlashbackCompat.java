package yesman.epicfight.compat.flashback;

import net.fabricmc.loader.api.FabricLoader;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/// Soft compatibility with Moulberry's Flashback.
///
/// Flashback records the packets a client <b>receives</b>. Animations that Epic Fight plays only on the
/// local client (input prediction, emotes, jump) are sent to every other player but never back to the
/// acting client, so they never end up in the recorded stream.
///
/// While Flashback is recording, Epic Fight asks the server to echo those animations back to the sender
/// (`responseToSender = true` in [yesman.epicfight.network.client.CPAnimatorControl]) and skips the local
/// prediction, so the animation is played exactly once and is part of the clientbound packet stream that
/// Flashback records.
///
/// No compile-time dependency on Flashback is required; everything goes through reflection and is skipped
/// entirely when the mod is absent.
public final class FlashbackCompat {

    public static final String MOD_ID = "flashback";

    private static volatile boolean reflectionResolved = false;
    private static volatile Field recorderField = null;
    private static volatile Method readyToWriteMethod = null;

    private FlashbackCompat() {}

    /// True when Flashback is loaded and actively writing a recording.
    public static boolean isRecording() {
        if (!FabricLoader.getInstance().isModLoaded(MOD_ID)) {
            return false;
        }

        try {
            if (!reflectionResolved) {
                resolveReflection();
            }

            if (recorderField == null) {
                return false;
            }

            Object recorder = recorderField.get(null);

            if (recorder == null) {
                return false;
            }

            if (readyToWriteMethod != null) {
                return (Boolean) readyToWriteMethod.invoke(recorder);
            }

            return true;
        } catch (Throwable ignored) {
            // Flashback internals changed or the recording is shutting down; fall back to normal behaviour.
            return false;
        }
    }

    private static void resolveReflection() {
        reflectionResolved = true;

        try {
            Class<?> flashback = Class.forName("com.moulberry.flashback.Flashback");
            recorderField = flashback.getField("RECORDER");
            Class<?> recorderClass = Class.forName("com.moulberry.flashback.record.Recorder");
            readyToWriteMethod = recorderClass.getMethod("readyToWrite");
        } catch (Throwable ignored) {
            recorderField = null;
            readyToWriteMethod = null;
        }
    }
}
