package yesman.epicfight.client.events.engine;

public interface IEventBasedEngine {
	/// Registers the gameplay-side listeners (render/tick/input callbacks).
	public void registerGameEvents();

	/// Registers the registry/loader-side listeners (shaders, renderers, resources).
	public void registerModEvents();

	public static void init() {
		RenderEngine.getInstance().registerGameEvents();
		RenderEngine.getInstance().registerModEvents();
		ControlEngine.getInstance().registerGameEvents();
		ControlEngine.getInstance().registerModEvents();
	}
}
