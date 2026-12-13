package yesman.epicfight.network.server;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import yesman.epicfight.network.ManagedCustomPacketPayload;

/// Movement input of another player, relayed by the server so its client patch can pick WALK/RUN/SNEAK.
///
/// The sprint/crouch flags are redundant in normal play (entity metadata already carries them) but they survive
/// Flashback recordings, where the recorded player's metadata is only snapshotted at the start.
public record SPUpdatePlayerInput(int entityId, float forward, float strafe, boolean sprinting, boolean crouching) implements ManagedCustomPacketPayload {
	public static final StreamCodec<ByteBuf, SPUpdatePlayerInput> STREAM_CODEC =
		StreamCodec.composite(
			ByteBufCodecs.INT,
			SPUpdatePlayerInput::entityId,
			ByteBufCodecs.FLOAT,
			SPUpdatePlayerInput::forward,
			ByteBufCodecs.FLOAT,
			SPUpdatePlayerInput::strafe,
			ByteBufCodecs.BOOL,
			SPUpdatePlayerInput::sprinting,
			ByteBufCodecs.BOOL,
			SPUpdatePlayerInput::crouching,
			SPUpdatePlayerInput::new
	    );
}
