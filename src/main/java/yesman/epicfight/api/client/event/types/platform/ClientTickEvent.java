package yesman.epicfight.api.client.event.types.platform;

public abstract class ClientTickEvent extends ClientEvent {
    public static class Pre extends ClientTickEvent {}
    public static class Post extends ClientTickEvent {}
}
