package yesman.epicfight.api.client.event.types.platform;

public abstract class RenderFrameEvent extends ClientEvent {
    public static class Pre extends RenderFrameEvent {}
    public static class Post extends RenderFrameEvent {}
}
