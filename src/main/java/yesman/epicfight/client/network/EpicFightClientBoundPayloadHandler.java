package yesman.epicfight.client.network;

import yesman.epicfight.client.world.capabilites.EpicFightCapabilitiesClient;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import yesman.epicfight.network.ManagedCustomPacketPayload;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.AttackAnimation;
import yesman.epicfight.api.client.animation.ClientAnimator;
import yesman.epicfight.api.data.reloader.ItemCapabilityReloadListener;
import yesman.epicfight.api.data.reloader.MobPatchReloadListener;
import yesman.epicfight.api.data.reloader.SkillReloadListener;
import yesman.epicfight.api.ex_cap.listeners.ConditionalReloadListener;
import yesman.epicfight.api.ex_cap.listeners.ItemPresetReloadListener;
import yesman.epicfight.api.ex_cap.listeners.MovesetReloadListener;
import yesman.epicfight.api.ex_cap.listeners.WeaponModifierReloadListener;
import yesman.epicfight.api.exception.DatapackException;
import yesman.epicfight.api.utils.LevelUtil;
import yesman.epicfight.client.ClientEngine;
import yesman.epicfight.client.events.engine.ControlEngine;
import yesman.epicfight.client.world.capabilites.entitypatch.player.AbstractClientPlayerPatch;
import yesman.epicfight.compat.flashback.FlashbackActorsCompat;
import yesman.epicfight.compat.flashback.FlashbackCompat;
import yesman.epicfight.network.common.AbstractAnimatorControl;
import yesman.epicfight.network.common.BiDirectionalAnimationVariable;
import yesman.epicfight.network.common.BiDirectionalSyncAnimationPositionPacket;
import yesman.epicfight.network.common.BiDirectionalSyncEmoteSlots;
import yesman.epicfight.network.server.*;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.skill.SkillDataManager;
import yesman.epicfight.skill.modules.HoldableSkill;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.EntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.ItemKeywordReloadListener;
import yesman.epicfight.world.capabilities.item.WeaponTypeReloadListener;
import yesman.epicfight.world.capabilities.skill.PlayerSkills;

import java.util.function.BiConsumer;

public interface EpicFightClientBoundPayloadHandler {
	/// Registers every client-bound receiver with Fabric's networking API.
	/// Only the client initializer calls this, so a dedicated server never touches this class (or the
	/// vanilla client classes it references).
	static void registerReceivers() {
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_ABSORPTION, EpicFightClientBoundPayloadHandler::handleAbsorption);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_ADD_LEARNED_SKILL, EpicFightClientBoundPayloadHandler::handleAddLearnedSkill);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_HANDLE_SKILL_DATA, EpicFightClientBoundPayloadHandler::handleSkillData);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_ANIMATOR_CONTROL, EpicFightClientBoundPayloadHandler::handleAnimatorControl);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_GAMERULE, EpicFightClientBoundPayloadHandler::handleChangeGameRule);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_LIVING_MOTION, EpicFightClientBoundPayloadHandler::handleChangeLivingMotion);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_PLAYER_MODE, EpicFightClientBoundPayloadHandler::handleChangePlayerMode);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_CHANGE_SKILL, EpicFightClientBoundPayloadHandler::handleChangeSkill);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_CLEAR_SKILLS, EpicFightClientBoundPayloadHandler::handleClearSkills);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_DATAPACK_SYNC, EpicFightClientBoundPayloadHandler::handleDataPack);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_ENTITY_PAIRING, EpicFightClientBoundPayloadHandler::handleEntityPairing);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_CREATE_FRACTURE, EpicFightClientBoundPayloadHandler::handleFracture);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SET_PLAYER_Y_ROT, EpicFightClientBoundPayloadHandler::handleModelYRot);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_DISABLE_Y_ROT, EpicFightClientBoundPayloadHandler::handleDisableModelYRot);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SET_LAST_ATTACK_RESULT, EpicFightClientBoundPayloadHandler::handleSetLastAttackResult);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SET_PLAYER_MODE, EpicFightClientBoundPayloadHandler::handleSetPlayerMode);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SET_GRAPPLING_TARGET, EpicFightClientBoundPayloadHandler::handleSetGrapplingTarget);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_MOB_EFFECT, EpicFightClientBoundPayloadHandler::handleMobEffect);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_MODIFY_EXPANDED_ENTITY_DATA, EpicFightClientBoundPayloadHandler::handleModifyExpandedEntityData);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_PLAY_UI_SOUND, EpicFightClientBoundPayloadHandler::handlePlayUiSound);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_REMOVE_SKILL, EpicFightClientBoundPayloadHandler::handleRemoveSkill);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SET_ATTACK_TARGET, EpicFightClientBoundPayloadHandler::handleSetAttackTarget);
		receive(SPSetRemotePlayerSkill.CLIENT_BOUND_SET_REMOTE_PLAYER_SKILL, EpicFightClientBoundPayloadHandler::handleSetRemotePlayerSkill);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SET_SKILL_CONTAINER_VALUE, EpicFightClientBoundPayloadHandler::handleSetSkillContainerValue);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_SKILL_FEEDBACK, EpicFightClientBoundPayloadHandler::handleSkillFeedback);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_UPDATE_PLAYER_INPUT, EpicFightClientBoundPayloadHandler::handleUpdatePlayerInput);
		receive(ManagedCustomPacketPayload.CLIENT_BOUND_INIT_SKILLS, EpicFightClientBoundPayloadHandler::handleInitSkills);
		receive(ManagedCustomPacketPayload.BI_DIRECTIONAL_MODIFY_ANIMATION_VARIABLE, EpicFightClientBoundPayloadHandler::handleAnimationVariablePacket);
		receive(ManagedCustomPacketPayload.BI_DIRECTIONAL_SYNC_ANIMATION_POSITION, EpicFightClientBoundPayloadHandler::handleSyncAnimationPosition);
		receive(ManagedCustomPacketPayload.BI_DIRECTIONAL_SYNC_EMOTE_SLOTS, EpicFightClientBoundPayloadHandler::handleSyncEmoteSlot);
	}

	private static <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, BiConsumer<T, LocalPlayer> handler) {
		ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.accept(payload, context.player()));
	}

	static void handleAbsorption(final SPAbsorption data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		if (entity instanceof LivingEntity livingentity && !(entity instanceof Player)) {
			livingentity.setAbsorptionAmount(data.amount());
		}
	}
	
	static void handleAddLearnedSkill(final SPAddLearnedSkill data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class).ifPresent(playerpatch -> {
			PlayerSkills skillCapability = playerpatch.getPlayerSkills();
			data.skills().stream().map(Holder::value).forEach(skillCapability::addLearnedSkill);
		});
	}
	
	static void handleSkillData(final SPHandleSkillData data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> {
			SkillDataManager dataManager = playerpatch.getSkill(data.skillSlot()).getDataManager();
			
			switch (data.workType()) {
			case REGISTER -> {
				Object value = data.skillDataKey().value().decode(data.buffer());

				if (!dataManager.hasData(data.skillDataKey())) {
					dataManager.registerData(data.skillDataKey());
				}

				dataManager.setDataRawtype(data.skillDataKey(), value);
			}
			case REMOVE -> {
				// Some keys (e.g. epicfight:sheath) are deliberately not synchronized to remote players,
				// so a replay can deliver MODIFY/REMOVE for a key this client never registered.
				if (dataManager.hasData(data.skillDataKey())) {
					dataManager.removeData(data.skillDataKey());
				}
			}
			case MODIFY -> {
				Object value = data.skillDataKey().value().decode(data.buffer());

				// Replays restore packets for keys that only the recording client had registered.
				// Register on demand instead of throwing "is unregistered." out of a network handler.
				if (!dataManager.hasData(data.skillDataKey())) {
					dataManager.registerData(data.skillDataKey());
				}

				dataManager.setDataRawtype(data.skillDataKey(), value);
			}
			}
		});
	}
	
	static void handleAnimationVariablePacket(final BiDirectionalAnimationVariable data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player.level().getEntity(data.entityId()), LivingEntityPatch.class).ifPresent(data::commonProcess);
	}
	
	static void handleAnimatorControl(final SPAnimatorControl data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player.level().getEntity(data.entityId()), LivingEntityPatch.class).ifPresent(entitypatch -> {
			data.animationVariables().forEach(animationVariable -> handleAnimationVariablePacket(animationVariable, player));
			
			if ((data.action() == AbstractAnimatorControl.Action.PLAY || data.action() == AbstractAnimatorControl.Action.PLAY_INSTANTLY)
				&& data.animation().get() instanceof AttackAnimation) {
				// Epic Fight cancels vanilla swings, so Flashback Actors' LivingEntity#swing hook never
				// fires. The server echo is the reliable moment to record the swing for actor takes,
				// including takes that replay an existing recording.
				FlashbackActorsCompat.recordSwingFromClient(entitypatch.getOriginal().getUUID());
			}
			
			if (data.action() == AbstractAnimatorControl.Action.PLAY_CLIENT && data.layer() != AbstractAnimatorControl.Layer.ANIMATION && data.priority() != AbstractAnimatorControl.Priority.ANIMATION) {
				entitypatch.getClientAnimator().playAnimationAt(data.animation(), data.transitionTimeModifier(), data.layer(), data.priority());
			} else {
				data.commonProcess(entitypatch);
			}
		});
	}
	
	@SuppressWarnings("unchecked")
	static void handleChangeGameRule(final SPChangeGamerule data, final LocalPlayer player) {
		GameRules.Value<?> ruleValue = player.level().getGameRules().getRule(data.keyValuePair().gamerule().getRuleKey());
		((BiConsumer<GameRules.Value<?>, Object>)data.keyValuePair().gamerule().getRuleType().setRule()).accept(ruleValue, data.keyValuePair().value());
	}
	
	static void handleChangeLivingMotion(final SPChangeLivingMotion data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, LivingEntityPatch.class).ifPresent(entitypatch -> {
			ClientAnimator animator = entitypatch.getClientAnimator();
			animator.resetLivingAnimations();
			animator.offAllLayers();
			animator.resetMotion(false);
			animator.resetCompositeMotion();
			
			for (int i = 0; i < data.livingMotions().size(); i++) {
				entitypatch.getClientAnimator().addLivingAnimation(data.livingMotions().get(i), data.animations().get(i));
			}
			
			if (data.setChangesAsDefault()) {
				animator.setCurrentMotionsAsDefault();
			}
		});
	}
	
	static void handleChangePlayerMode(final SPChangePlayerMode data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> {
			playerpatch.toMode(data.mode(), false);
		});
	}
	
	static void handleChangeSkill(final SPChangeSkill data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player.level().getEntity(data.entityId()), PlayerPatch.class).ifPresent(playerpatch -> {
			Skill skill = Skill.skillOrNull(data.skill());
			playerpatch.getSkill(data.skillSlot()).setSkill(skill);
			
			if (skill != null && data.skillSlot().category().learnable()) {
				playerpatch.getPlayerSkills().addLearnedSkill(skill);
			}
			
			playerpatch.getSkill(data.skillSlot()).setDisabled(false);
		});
	}
	
	static void handleClearSkills(final SPClearSkills data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());

        EpicFightCapabilities.getPlayerPatchAsOptional(entity).ifPresent(playerpatch -> {
			playerpatch.getPlayerSkills().clearContainersAndLearnedSkills(playerpatch.getOriginal().isLocalPlayer());
		});
	}
	
	static void handleDataPack(final SPDatapackSync data, final LocalPlayer player) {
		try {
			switch (data.packetType()) {
                case MOB -> MobPatchReloadListener.processServerPacket(data);
                case SKILL_PARAMS -> {
                    SkillReloadListener.processServerPacket(data);
                    yesman.epicfight.client.data.ClientSkillSync.refreshLearnedSkills();
                }
                case WEAPON -> ItemCapabilityReloadListener.processServerPacket(data);
                case ITEM_PRESET ->  ItemPresetReloadListener.processServerPacket(data);
                case PROVIDER_CONDITIONAL -> ConditionalReloadListener.processServerPacket(data);
                case MOVESET -> MovesetReloadListener.processServerPacket(data);
				case MODIFIER -> WeaponModifierReloadListener.processServerPacket(data);
                case ARMOR -> ItemCapabilityReloadListener.processServerPacket(data);
                case WEAPON_TYPE -> WeaponTypeReloadListener.processServerPacket(data);
                case ITEM_KEYWORD -> ItemKeywordReloadListener.handleClientBoundSyncPacket(data);
                case MANDATORY_RESOURCE_PACK_ANIMATION, RESOURCE_PACK_ANIMATION -> AnimationManager.getInstance().processServerPacket(data, data.packetType() == SPDatapackSync.PacketType.MANDATORY_RESOURCE_PACK_ANIMATION);
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new DatapackException(e.getMessage());
		}
	}
	
	static void handleEntityPairing(final SPEntityPairingPacket data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, EntityPatch.class).ifPresent(entitypatch -> entitypatch.fireEntityPairingEvent(data));
	}
	
	static void handleFracture(final SPCreateTerrainFracture data, final LocalPlayer player) {
		LevelUtil.circleSlamFracture(null, player.level(), data.location(), data.radius(), data.noSound(), data.noParticle());
	}
	
	static void handleModelYRot(final SPModifyPlayerData.SetPlayerYRot data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> playerpatch.setModelYRot(data.yRot(), false));
	}
	
	static void handleDisableModelYRot(final SPModifyPlayerData.DisablePlayerYRot data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> playerpatch.disableModelYRot(false));
	}
	
	static void handleSetLastAttackResult(final SPModifyPlayerData.SetLastAttackResult data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> playerpatch.setLastAttackSuccess(data.lastAttackSuccess()));
	}
	
	static void handleSetPlayerMode(final SPModifyPlayerData.SetPlayerMode data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> playerpatch.toMode(data.mode(), false));
	}
	
	static void handleSetGrapplingTarget(final SPModifyPlayerData.SetGrapplingTarget data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> {
			Entity grapplingTarget = player.level().getEntity(data.grapplingTargetEntityId());
			
			if (grapplingTarget instanceof LivingEntity) {
				playerpatch.setGrapplingTarget((LivingEntity)grapplingTarget);
			} else {
				playerpatch.setGrapplingTarget(null);
			}
		});
	}
	
	static void handleMobEffect(final SPMobEffectControl data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		if (entity != null && entity instanceof LivingEntity livingEntity) {
			switch (data.action()) {
			case ACTIVATE -> livingEntity.addEffect(new MobEffectInstance(data.mobEffect()));
			case REMOVE -> livingEntity.removeEffect(data.mobEffect());
			}
		}
	}
	
	static void handleModifyExpandedEntityData(final SPModifyExpandedEntityData data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, LivingEntityPatch.class).ifPresent(entitypatch -> {
			Object value = data.expandedEntityDataAccessor().value().streamCodec().decode(data.buffer());
			entitypatch.getExpandedSynchedData().setRaw(data.expandedEntityDataAccessor(), value);
		});
	}
	
	static void handlePlayUiSound(final SPPlayUISound data, final LocalPlayer player) {
		ClientEngine.getInstance().playUISound(data);
	}
	
	static void handleRemoveSkill(final SPRemoveSkillAndLearn data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class).ifPresent(playerpatch -> {
			Skill skill = data.skill().value();
			playerpatch.getPlayerSkills().removeLearnedSkill(skill);
			SkillContainer skillContainer = playerpatch.getSkill(data.skillSlot());
			
			if (skillContainer.getSkill() == skill) {
				skillContainer.setSkill(null);
			}
		});
	}
	
	static void handleSetAttackTarget(final SPSetAttackTarget data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		Entity targetEntity = player.level().getEntity(data.targetEntityId());
		
		if (entity != null && entity instanceof Mob mob) {
			if (targetEntity == null || !(targetEntity instanceof LivingEntity)) {
				mob.setTarget(null);
			} else {
				mob.setTarget((LivingEntity)targetEntity);
			}
		}
	}
	
	static void handleSetRemotePlayerSkill(final SPSetRemotePlayerSkill data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, AbstractClientPlayerPatch.class).ifPresent(playerpatch -> {
			playerpatch.getSkill(data.skillSlot()).setSkillRemote(Skill.skillOrNull(data.skill()));
		});
	}
	
	static void handleSetSkillContainerValue(final SPSetSkillContainerValue data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class).ifPresent(playerpatch -> {
			SkillContainer container = playerpatch.getSkill(data.skillSlot());
			
			switch (data.target()) {
			case ENABLE -> container.setDisabled(data.boolVal());
			case ACTIVATE -> { if (data.boolVal()) container.activate(); else container.deactivate(); }
			case RESOURCE -> container.setResource(data.floatVal());
			case DURATION -> container.setDuration((int)data.floatVal());
			case MAX_DURATION -> container.setMaxDuration((int)data.floatVal());
			case STACKS -> container.setStack((int)data.floatVal());
			case MAX_RESOURCE -> container.setMaxResource(data.floatVal());
			case REPLACE_COOLDOWN -> container.setReplaceCooldown((int)data.floatVal());
			}
		});
	}
	
	static void handleSkillFeedback(final SPSkillFeedback data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class).ifPresent(playerpatch -> {
			switch(data.feedbackType()) {
			case EXECUTED -> {
				SkillContainer skillContainer = playerpatch.getSkill(data.skillSlot());

				// Replays (and late-arriving feedback) can deliver feedback before the skill list is synced.
				if (skillContainer.getSkill() != null) {
					skillContainer.getSkill().executeOnClient(skillContainer, data.arguments());
				}
			}
			case HOLDING_START -> {
				SkillContainer container = playerpatch.getSkill(data.skillSlot());
				
				if (container.getSkill() instanceof HoldableSkill holdableSkill) {
					playerpatch.startSkillHolding(holdableSkill);
					ControlEngine.getInstance().setHoldingKey(container.getSlot(), holdableSkill.getKeyMapping());
				}
			}
			case EXPIRED -> {
				SkillContainer skillContainer = playerpatch.getSkill(data.skillSlot());

				if (skillContainer.getSkill() != null) {
					skillContainer.getSkill().cancelOnClient(skillContainer, data.arguments());
				}
			}
			default -> {}
			}
		});
	}
	
	static void handleUpdatePlayerInput(final SPUpdatePlayerInput data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());

		// The local player predicts its own movement input in MixinLocalPlayer, so the echo is redundant in normal
		// play. In a Flashback replay the local player *is* the recorded entity and its keyboard input is empty,
		// so the echoed values are the only source of movement input for the replay animations.
		if (entity == null || (entity == player && !FlashbackCompat.isInReplay())) {
			return;
		}

		EpicFightCapabilities.getUnparameterizedEntityPatch(entity, PlayerPatch.class).ifPresent(playerpatch -> {
			playerpatch.dx = data.strafe();
			playerpatch.dz = data.forward();
			playerpatch.inputSprinting = data.sprinting();
			playerpatch.inputCrouching = data.crouching();
		});
	}
	
	static void handleSyncAnimationPosition(final BiDirectionalSyncAnimationPositionPacket data, final LocalPlayer player) {
		Entity entity = player.level().getEntity(data.entityId());
		
		if (entity instanceof LivingEntity livingentity) {
			livingentity.lerpX = data.position().x;
			livingentity.lerpY = data.position().y;
			livingentity.lerpZ = data.position().z;
			livingentity.lerpSteps = data.lerpSteps();
		}
	}
	
	static void handleInitSkills(final SPInitSkills data, final LocalPlayer player) {
		EpicFightCapabilities.getUnparameterizedEntityPatch(player, PlayerPatch.class).ifPresent(playerpatch -> playerpatch.getPlayerSkills().read(data.serializedSkill()));
	}

    static void handleSyncEmoteSlot(final BiDirectionalSyncEmoteSlots data, final LocalPlayer player) {
        EpicFightCapabilitiesClient.getLocalPlayerPatchAsOptional(player.level().getEntity(data.playerId())).ifPresent(playerpatch -> playerpatch.getEmoteSlots().deserialize(data.compoundTag(), playerpatch.getOriginal().registryAccess()));
    }
}