package yesman.epicfight.compat.iris;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import yesman.epicfight.client.events.engine.RenderEngine;
import yesman.epicfight.client.renderer.FakeBlockRenderer;
import yesman.epicfight.client.renderer.shader.compute.loader.ComputeShaderProvider;
import yesman.epicfight.compat.ICompatModule;

public class IRISCompat implements ICompatModule {
    private static final Logger LOGGER = LoggerFactory.getLogger("epicfight/compat/iris");

    @Override
    public void onClientInit() {
        // Shader packs and Sodium/Iris renderers are only available once the client is fully started.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            ComputeShaderProvider.initIris();

            // The Sodium-specific block renderer lives in the "iris" compat source set (needs Sodium and Iris at build time).
            // It is loaded reflectively; when it is not built, the vanilla renderer is used.
            try {
                FakeBlockRenderer renderer = (FakeBlockRenderer) Class.forName("yesman.epicfight.compat.sodium.client.SodiumFakeBlockRenderer").getDeclaredConstructor().newInstance();
                RenderEngine.getInstance().reloadFakeBlockRenderer(renderer);
            } catch (ClassNotFoundException | NoClassDefFoundError e) {
                LOGGER.info("SodiumFakeBlockRenderer tidak ikut ter-build, memakai renderer blok vanilla");
            } catch (Throwable t) {
                LOGGER.error("Gagal memasang SodiumFakeBlockRenderer, memakai renderer vanilla", t);
            }
        });
    }
}
