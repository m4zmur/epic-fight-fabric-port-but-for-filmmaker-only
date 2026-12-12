package yesman.epicfight.client.data;

import yesman.epicfight.api.data.reloader.SkillReloadListener;
import yesman.epicfight.client.world.capabilites.EpicFightCapabilitiesClient;
import yesman.epicfight.client.world.capabilites.entitypatch.player.LocalPlayerPatch;
import yesman.epicfight.registry.entries.EpicFightSkills;
import yesman.epicfight.skill.SkillCategories;
import yesman.epicfight.skill.SkillContainer;
import yesman.epicfight.world.capabilities.skill.PlayerSkills;

/// Client-only half of [SkillReloadListener#processServerPacket].
///
/// After the server syncs new skill parameters, the local player's learned skills have to be pointed at the
/// reloaded [yesman.epicfight.skill.Skill] instances. This lives outside the reload listener so that the listener
/// (which also runs on a dedicated server) never mentions [LocalPlayerPatch].
public final class ClientSkillSync {

    private ClientSkillSync() {}

    public static void refreshLearnedSkills() {
        LocalPlayerPatch localplayerpatch = EpicFightCapabilitiesClient.getCachedLocalPlayerPatch();

        if (localplayerpatch == null) {
            return;
        }

        PlayerSkills skillCapability = localplayerpatch.getPlayerSkills();

        for (SkillContainer skill : skillCapability.skillContainers) {
            if (skill.getSkill() != null) {
                // Reload skill
                skill.setSkill(SkillReloadListener.getSkill(skill.getSkill().toString()), true);
            }
        }

        skillCapability.skillContainers[SkillCategories.BASIC_ATTACK.universalOrdinal()].setSkill(EpicFightSkills.COMBO_ATTACKS.get());
        skillCapability.skillContainers[SkillCategories.KNOCKDOWN_WAKEUP.universalOrdinal()].setSkill(EpicFightSkills.KNOCKDOWN_WAKEUP.get());
    }
}
