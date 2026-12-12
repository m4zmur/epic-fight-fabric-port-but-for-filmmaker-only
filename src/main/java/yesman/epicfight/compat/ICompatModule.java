package yesman.epicfight.compat;

/// Kept so that compatibility modules can be ported one at a time (see PORTING_STATUS.md).
///
/// Modules register their Fabric callbacks directly (Fabric API events or Epic Fight event hooks)
/// in [#onClientInit()], which runs once during client initialization.
public interface ICompatModule {
	default void onClientInit() {}
}
