package yesman.epicfight.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import yesman.epicfight.network.client.*;
import yesman.epicfight.network.common.BiDirectionalAnimationVariable;
import yesman.epicfight.network.common.BiDirectionalSyncAnimationPositionPacket;
import yesman.epicfight.network.common.BiDirectionalSyncEmoteSlots;
import yesman.epicfight.network.server.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/// Fabric networking entry point.
///
/// Payload types are registered on both logical sides (the server must know the clientbound codecs to
/// send them), serverbound receivers are attached here, and clientbound receivers are attached by
/// [yesman.epicfight.client.network.EpicFightClientBoundPayloadHandler#registerReceivers()] from the
/// client initializer. Keeping the client receivers out of this class means a dedicated server never
/// loads the client-only handler (or the vanilla client classes it references).
public class EpicFightNetworkManager {
	private static volatile Consumer<CustomPacketPayload> clientSender = payload -> {};

	public static void register() {
		// --- clientbound payload types ---
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_ABSORPTION, SPAbsorption.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_ADD_LEARNED_SKILL, SPAddLearnedSkill.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_HANDLE_SKILL_DATA, SPHandleSkillData.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_ANIMATOR_CONTROL, SPAnimatorControl.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_GAMERULE, SPChangeGamerule.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_LIVING_MOTION, SPChangeLivingMotion.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_PLAYER_MODE, SPChangePlayerMode.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_SKILL, SPChangeSkill.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_CLEAR_SKILLS, SPClearSkills.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_DATAPACK_SYNC, SPDatapackSync.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_ENTITY_PAIRING, SPEntityPairingPacket.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_CREATE_FRACTURE, SPCreateTerrainFracture.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SET_PLAYER_Y_ROT, SPModifyPlayerData.SetPlayerYRot.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_DISABLE_Y_ROT, SPModifyPlayerData.DisablePlayerYRot.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SET_LAST_ATTACK_RESULT, SPModifyPlayerData.SetLastAttackResult.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SET_PLAYER_MODE, SPModifyPlayerData.SetPlayerMode.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SET_GRAPPLING_TARGET, SPModifyPlayerData.SetGrapplingTarget.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_MOB_EFFECT, SPMobEffectControl.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_MODIFY_EXPANDED_ENTITY_DATA, SPModifyExpandedEntityData.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_PLAY_UI_SOUND, SPPlayUISound.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_REMOVE_SKILL, SPRemoveSkillAndLearn.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SET_ATTACK_TARGET, SPSetAttackTarget.STREAM_CODEC);
		clientBound(SPSetRemotePlayerSkill.CLIENT_BOUND_SET_REMOTE_PLAYER_SKILL, SPSetRemotePlayerSkill.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SET_SKILL_CONTAINER_VALUE, SPSetSkillContainerValue.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_SKILL_FEEDBACK, SPSkillFeedback.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_UPDATE_PLAYER_INPUT, SPUpdatePlayerInput.STREAM_CODEC);
		clientBound(ManagedCustomPacketPayload.CLIENT_BOUND_INIT_SKILLS, SPInitSkills.STREAM_CODEC);

		// --- serverbound payload types and receivers ---
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_ANIMATOR_CONTROL, CPAnimatorControl.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleAnimatorControl);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_CHANGE_PLAYER_MODE, CPChangePlayerMode.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleChangePlayerMode);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_CHANGE_SKILL, CPChangeSkill.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleChangeSkill);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_EXECUTE_SKILL, CPSkillRequest.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleExecuteSkill);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_MODIFY_ENTITY_PATCH_Y_ROT, CPModifyEntityModelYRot.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleModifyPlayerModelYRot);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_MODIFY_SKILL_DATA, CPHandleSkillData.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleSkillData);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_PAIRING_ANIMATION_REGISTRY, CPPairingAnimationRegistry.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handlePairingAnimationRegistry);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_SET_PLAYER_TARGET, CPSetPlayerTarget.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleSetPlayerTarget);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_SET_STAMINA, CPSetStamina.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleSetStamina);
		serverBound(ManagedCustomPacketPayload.SERVER_BOUND_UPDATE_PLAYER_INPUT, CPUpdatePlayerInput.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleUpdatePlayerInput);

		// --- bidirectional payloads: clientbound type here, clientbound receiver in the client initializer ---
		clientBound(ManagedCustomPacketPayload.BI_DIRECTIONAL_MODIFY_ANIMATION_VARIABLE, BiDirectionalAnimationVariable.STREAM_CODEC);
		serverBound(ManagedCustomPacketPayload.BI_DIRECTIONAL_MODIFY_ANIMATION_VARIABLE, BiDirectionalAnimationVariable.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleAnimationVariablePacket);
		clientBound(ManagedCustomPacketPayload.BI_DIRECTIONAL_SYNC_ANIMATION_POSITION, BiDirectionalSyncAnimationPositionPacket.STREAM_CODEC);
		serverBound(ManagedCustomPacketPayload.BI_DIRECTIONAL_SYNC_ANIMATION_POSITION, BiDirectionalSyncAnimationPositionPacket.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleSyncAnimationPosition);
		clientBound(ManagedCustomPacketPayload.BI_DIRECTIONAL_SYNC_EMOTE_SLOTS, BiDirectionalSyncEmoteSlots.STREAM_CODEC);
		serverBound(ManagedCustomPacketPayload.BI_DIRECTIONAL_SYNC_EMOTE_SLOTS, BiDirectionalSyncEmoteSlots.STREAM_CODEC, EpicFightServerBoundPayloadHandler::handleSyncEmoteSlot);
	}

	private static <T extends CustomPacketPayload> void clientBound(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		PayloadTypeRegistry.playS2C().register(type, codec);
	}

	private static <T extends CustomPacketPayload> void serverBound(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
		PayloadTypeRegistry.playC2S().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload, context.player()));
	}

	/// Installed by the client initializer so common code can send packets without referencing
	/// client-only networking classes. On a dedicated server this stays a no-op.
	public static void setClientSender(Consumer<CustomPacketPayload> sender) {
		clientSender = sender == null ? payload -> {} : sender;
	}

	@SuppressWarnings("unchecked")
	public static FriendlyByteBuf encodeObjectToBuffer(StreamEncoder<ByteBuf, ?> encoder, Object value) {
		FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
		((StreamEncoder<ByteBuf, Object>)encoder).encode(buf, value);
		return buf;
	}

	public static void sendToServer(CustomPacketPayload message, CustomPacketPayload... others) {
		clientSender.accept(message);

		for (CustomPacketPayload other : others) {
			clientSender.accept(other);
		}
	}

	public static void sendToAll(CustomPacketPayload message, CustomPacketPayload... others) {
		net.minecraft.server.MinecraftServer server = yesman.epicfight.platform.fabric.util.ServerHolder.get();

		if (server != null) {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				sendToPlayer(message, player, others);
			}
		}
	}

	public static void sendToAllPlayerTrackingThisEntity(CustomPacketPayload message, Entity entity, CustomPacketPayload... others) {
		for (ServerPlayer player : PlayerLookup.tracking(entity)) {
			sendToPlayer(message, player, others);
		}
	}

	public static void sendToPlayer(CustomPacketPayload message, ServerPlayer player, CustomPacketPayload... others) {
		// During login the connection is not ready yet; the payload is resent by the login synchronisation.
		if (player.connection == null) {
			return;
		}

		ServerPlayNetworking.send(player, message);

		for (CustomPacketPayload other : others) {
			ServerPlayNetworking.send(player, other);
		}
	}

	public static void sendToAllPlayerTrackingThisEntityWithSelf(CustomPacketPayload message, ServerPlayer entity, CustomPacketPayload... others) {
		Set<ServerPlayer> targets = new LinkedHashSet<>(PlayerLookup.tracking(entity));
		targets.add(entity);

		for (ServerPlayer player : targets) {
			sendToPlayer(message, player, others);
		}
	}

	public static void sendToAllPlayerTrackingThisChunkWithSelf(CustomPacketPayload message, ServerLevel serverLevel, ChunkPos chunkPos, CustomPacketPayload... others) {
		Collection<ServerPlayer> players = PlayerLookup.tracking(serverLevel, chunkPos);

		for (ServerPlayer player : players) {
			sendToPlayer(message, player, others);
		}
	}

	public static class PayloadBundleBuilder {
		public static PayloadBundleBuilder create() {
			return new PayloadBundleBuilder();
		}

		public static PayloadBundleBuilder beginWith(CustomPacketPayload payload) {
			return new PayloadBundleBuilder().and(payload);
		}

		private final List<CustomPacketPayload> payloads = new ArrayList<> ();

		public PayloadBundleBuilder and(CustomPacketPayload payload) {
			this.payloads.add(payload);
			return this;
		}

		public void send(BiConsumer<CustomPacketPayload, CustomPacketPayload[]> sendTo) {
			if (this.payloads.size() == 1) {
				sendTo.accept(this.payloads.getFirst(), new CustomPacketPayload[0]);
			} else if (!this.payloads.isEmpty()) {
				sendTo.accept(this.payloads.getFirst(), this.payloads.subList(1, this.payloads.size()).toArray(new CustomPacketPayload[0]));
			}
		}
	}
}
