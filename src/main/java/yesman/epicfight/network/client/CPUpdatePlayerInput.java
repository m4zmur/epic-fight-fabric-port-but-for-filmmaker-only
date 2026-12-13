package yesman.epicfight.network.client;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import yesman.epicfight.network.ManagedCustomPacketPayload;

/// The local player's movement input, sent every tick.
///
/// `responseToSender` asks the server to mirror the resulting [yesman.epicfight.network.server.SPUpdatePlayerInput]
/// back to the sender. That is only used while a Flashback recording is active, because the recording client never
/// receives its own tracking updates; without the echo the recorded player has no input in the replay and slides
/// around in the idle pose.
public record CPUpdatePlayerInput(int entityId, float forward, float strafe, boolean sprinting, boolean crouching, boolean responseToSender) implements ManagedCustomPacketPayload {
	public static final StreamCodec<ByteBuf, CPUpdatePlayerInput> STREAM_CODEC =
		StreamCodec.composite(
			ByteBufCodecs.INT,
			CPUpdatePlayerInput::entityId,
			ByteBufCodecs.FLOAT,
			CPUpdatePlayerInput::forward,
			ByteBufCodecs.FLOAT,
			CPUpdatePlayerInput::strafe,
			ByteBufCodecs.BOOL,
			CPUpdatePlayerInput::sprinting,
			ByteBufCodecs.BOOL,
			CPUpdatePlayerInput::crouching,
			ByteBufCodecs.BOOL,
			CPUpdatePlayerInput::responseToSender,
			CPUpdatePlayerInput::new
	    );
}
