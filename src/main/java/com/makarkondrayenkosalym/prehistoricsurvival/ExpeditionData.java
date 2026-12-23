package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Persistent server-wide expedition objectives. Contributions and completed
 * objectives are stored in the Overworld SavedData, shared by every dimension.
 * Rewards remain pending for offline contributors until their next login.
 */
public final class ExpeditionData extends SavedData {
    private static final String DATA_ID = "prehistoric_survival_expedition";
    private static final long FIVE_PLAYER_DAYS = 120_000L;
    private static final long CAMP_REST_GOAL_TICKS = 12_000L;

    private final ListTag discoveredSpecies = new ListTag();
    private final ListTag discoveredRuins = new ListTag();
    private final ListTag surveyedBiomes = new ListTag();
    private final ListTag completedQuests = new ListTag();
    private final ListTag participants = new ListTag();
    private final CompoundTag pendingRewards = new CompoundTag();

    private int hunts;
    private int trackInspections;
    private int fossilFinds;
    private int specimensRestored;
    private long playerTicks;
    private long campRestTicks;

    private ExpeditionData() {
    }

    private static ExpeditionData load(CompoundTag tag) {
        ExpeditionData data = new ExpeditionData();
        copyStringList(tag, "DiscoveredSpecies", data.discoveredSpecies);
        copyStringList(tag, "DiscoveredRuins", data.discoveredRuins);
        copyStringList(tag, "SurveyedBiomes", data.surveyedBiomes);
        copyStringList(tag, "CompletedQuests", data.completedQuests);
        copyStringList(tag, "Participants", data.participants);
        if (tag.contains("PendingRewards", Tag.TAG_COMPOUND)) {
            data.pendingRewards.merge(tag.getCompound("PendingRewards"));
        }
        data.hunts = Math.max(0, tag.getInt("Hunts"));
        data.trackInspections = Math.max(0, tag.getInt("TrackInspections"));
        data.fossilFinds = Math.max(0, tag.getInt("FossilFinds"));
        data.specimensRestored = Math.max(0, tag.getInt("SpecimensRestored"));
        data.playerTicks = Math.max(0L, tag.getLong("PlayerTicks"));
        data.campRestTicks = Math.max(0L, tag.getLong("CampRestTicks"));
        return data;
    }

    private static void copyStringList(CompoundTag source, String key, ListTag destination) {
        if (!source.contains(key, Tag.TAG_LIST)) return;
        ListTag saved = source.getList(key, Tag.TAG_STRING);
        for (int i = 0; i < saved.size(); i++) {
            destination.add(StringTag.valueOf(saved.getString(i)));
        }
    }

    private static ExpeditionData get(ServerPlayer player) {
        ServerLevel overworld = player.serverLevel().getServer().overworld();
        return overworld.getDataStorage().computeIfAbsent(
                ExpeditionData::load, ExpeditionData::new, DATA_ID);
    }

    private static boolean contains(ListTag list, String value) {
        for (int i = 0; i < list.size(); i++) {
            if (value.equals(list.getString(i))) return true;
        }
        return false;
    }

    private void registerParticipant(ServerPlayer player) {
        String id = player.getUUID().toString();
        if (!contains(participants, id)) {
            participants.add(StringTag.valueOf(id));
            setDirty();
        }
    }

    public static void recordDiscovery(ServerPlayer player, String speciesId) {
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        if (!contains(data.discoveredSpecies, speciesId)) {
            data.discoveredSpecies.add(StringTag.valueOf(speciesId));
            data.setDirty();
        }
        data.updateObjectives(player);
    }

    public static void recordHunt(ServerPlayer player) {
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        data.hunts++;
        data.setDirty();
        data.updateObjectives(player);
    }

    public static void recordTrackInspection(ServerPlayer player) {
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        data.trackInspections++;
        data.setDirty();
        data.updateObjectives(player);
    }

    /** Counts recovered fossil pieces across the whole server expedition. */
    public static void recordFossilExcavation(ServerPlayer player, int recoveredPieces) {
        if (recoveredPieces <= 0) return;
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        data.fossilFinds += recoveredPieces;
        data.setDirty();
        data.updateObjectives(player);
    }

    /** A ruin is counted once globally by its dimension and generated marker position. */
    public static void recordRuinDiscovery(ServerPlayer player, String siteId) {
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        if (contains(data.discoveredRuins, siteId)) return;
        data.discoveredRuins.add(StringTag.valueOf(siteId));
        data.setDirty();
        data.updateObjectives(player);
    }

    /** Adds a biome to the shared survey map only once across the whole server. */
    public static void recordBiomeSurvey(ServerPlayer player, String biomeId) {
        if (biomeId == null || biomeId.isBlank()) return;
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        if (contains(data.surveyedBiomes, biomeId)) return;
        data.surveyedBiomes.add(StringTag.valueOf(biomeId));
        data.setDirty();
        data.updateObjectives(player);
    }

    public static void recordSpecimenRestored(ServerPlayer player) {
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        data.specimensRestored++;
        data.setDirty();
        data.updateObjectives(player);
    }

    public static void recordSurvival(ServerPlayer player, long ticks) {
        if (ticks <= 0L || !player.isAlive() || player.isCreative() || player.isSpectator()) return;
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        data.playerTicks += ticks;
        data.setDirty();
        if (data.playerTicks >= FIVE_PLAYER_DAYS && data.playerTicks - ticks < FIVE_PLAYER_DAYS) {
            data.updateObjectives(player);
        }
    }

    /** Counts real, server-authoritative time spent resting at a prepared camp. */
    public static void recordCampRest(ServerPlayer player, long ticks) {
        if (ticks <= 0L || !player.isAlive() || player.isCreative() || player.isSpectator()) return;
        ExpeditionData data = get(player);
        data.registerParticipant(player);
        long previous = data.campRestTicks;
        data.campRestTicks = Math.min(CAMP_REST_GOAL_TICKS, previous + ticks);
        data.setDirty();
        if (previous < CAMP_REST_GOAL_TICKS && data.campRestTicks >= CAMP_REST_GOAL_TICKS) {
            data.updateObjectives(player);
        }
    }

    private void updateObjectives(ServerPlayer contributor) {
        completeObjective(contributor, "team_discovery",
                discoveredSpecies.size() >= 10, 45);
        completeObjective(contributor, "team_hunting",
                hunts >= 5, 60);
        completeObjective(contributor, "team_tracking",
                trackInspections >= 10, 45);
        completeObjective(contributor, "team_survival",
                playerTicks >= FIVE_PLAYER_DAYS, 75);
        completeObjective(contributor, "team_camp",
                campRestTicks >= CAMP_REST_GOAL_TICKS, 70);
        completeObjective(contributor, "team_fossils", fossilFinds >= 30, 110);
        completeObjective(contributor, "team_ruins", discoveredRuins.size() >= 3, 150);
        completeObjective(contributor, "team_specimens", specimensRestored >= 5, 125);
        completeObjective(contributor, "team_biomes", surveyedBiomes.size() >= 5, 95);
        boolean lostWorldArchive = discoveredSpecies.size() >= 30 && hunts >= 20
                && surveyedBiomes.size() >= 15 && discoveredRuins.size() >= 10
                && fossilFinds >= 100 && specimensRestored >= 10;
        completeObjective(contributor, "lost_world_archive", lostWorldArchive, 1_500);
    }

    private void completeObjective(ServerPlayer trigger, String id, boolean condition, int reward) {
        if (!condition || contains(completedQuests, id)) return;

        completedQuests.add(StringTag.valueOf(id));
        for (int i = 0; i < participants.size(); i++) {
            String participantId = participants.getString(i);
            pendingRewards.putInt(participantId, pendingRewards.getInt(participantId) + reward);
        }
        setDirty();

        for (ServerPlayer online : trigger.serverLevel().getServer().getPlayerList().getPlayers()) {
            deliverPendingRewards(online);
        }
    }

    public static void deliverPendingRewards(ServerPlayer player) {
        ExpeditionData data = get(player);
        String id = player.getUUID().toString();
        int reward = data.pendingRewards.getInt(id);
        if (reward <= 0) return;

        data.pendingRewards.remove(id);
        data.setDirty();
        JournalData.grantExpeditionExperience(player, reward);
    }

    public static Snapshot snapshot(ServerPlayer player) {
        ExpeditionData data = get(player);
        return new Snapshot(
                data.discoveredSpecies.size(),
                data.hunts,
                data.trackInspections,
                data.playerTicks,
                data.campRestTicks,
                data.participants.size(),
                data.fossilFinds,
                data.discoveredRuins.size(),
                data.specimensRestored,
                data.surveyedBiomes.size(),
                strings(data.completedQuests)
        );
    }

    private static List<String> strings(ListTag tag) {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < tag.size(); i++) values.add(tag.getString(i));
        return values;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("DiscoveredSpecies", discoveredSpecies.copy());
        tag.put("DiscoveredRuins", discoveredRuins.copy());
        tag.put("SurveyedBiomes", surveyedBiomes.copy());
        tag.put("CompletedQuests", completedQuests.copy());
        tag.put("Participants", participants.copy());
        tag.put("PendingRewards", pendingRewards.copy());
        tag.putInt("Hunts", hunts);
        tag.putInt("TrackInspections", trackInspections);
        tag.putInt("FossilFinds", fossilFinds);
        tag.putInt("SpecimensRestored", specimensRestored);
        tag.putLong("PlayerTicks", playerTicks);
        tag.putLong("CampRestTicks", campRestTicks);
        return tag;
    }

    public record Snapshot(int discoveries, int hunts, int trackInspections,
                           long playerTicks, long campRestTicks,
                           int participants, int fossilFinds, int ruinDiscoveries,
                           int specimensRestored, int biomeSurveys, List<String> completedQuests) {
        public Snapshot {
            completedQuests = List.copyOf(completedQuests);
        }
    }
}
