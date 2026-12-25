package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Server-authoritative sync for the field journal and survival HUD. */
public final class JournalNetwork {
    private static final String PROTOCOL = "9";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PrehistoricSurvival.MOD_ID, "journal"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    private JournalNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, OpenRequest.class,
                OpenRequest::encode, OpenRequest::decode, OpenRequest::handle);
        CHANNEL.registerMessage(1, JournalSync.class,
                JournalSync::encode, JournalSync::decode, JournalSync::handle);
        CHANNEL.registerMessage(2, NeedsSync.class,
                NeedsSync::encode, NeedsSync::decode, NeedsSync::handle);
        CHANNEL.registerMessage(3, DiscoveryToast.class,
                DiscoveryToast::encode, DiscoveryToast::decode, DiscoveryToast::handle);
        CHANNEL.registerMessage(4, StudyProgress.class,
                StudyProgress::encode, StudyProgress::decode, StudyProgress::handle);
    }

    public static void requestJournal() {
        CHANNEL.sendToServer(new OpenRequest());
    }

    public static void sendNeeds(ServerPlayer player, int hydration, int stamina, int temperature) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new NeedsSync(hydration, stamina, temperature));
    }

    public static void sendDiscoveryToast(ServerPlayer player, String name, String group, String habitat) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new DiscoveryToast(name, group, habitat));
    }

    public static void sendStudyProgress(ServerPlayer player, String name, int percent, boolean active) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new StudyProgress(name, Math.max(0, Math.min(100, percent)), active));
    }

    private record StudyProgress(String name, int percent, boolean active) {
        private static void encode(StudyProgress message, FriendlyByteBuf buffer) {
            buffer.writeBoolean(message.active());
            buffer.writeUtf(message.name(), 64);
            buffer.writeVarInt(message.percent());
        }

        private static StudyProgress decode(FriendlyByteBuf buffer) {
            boolean active = buffer.readBoolean();
            String name = buffer.readUtf(64);
            int percent = buffer.readVarInt();
            return new StudyProgress(name, percent, active);
        }

        private static void handle(StudyProgress message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> FieldJournalClient.updateStudyProgress(
                            message.name(), message.percent(), message.active())));
            context.setPacketHandled(true);
        }
    }

    private record DiscoveryToast(String name, String group, String habitat) {
        private static void encode(DiscoveryToast message, FriendlyByteBuf buffer) {
            buffer.writeUtf(message.name(), 64);
            buffer.writeUtf(message.group(), 64);
            buffer.writeUtf(message.habitat(), 128);
        }

        private static DiscoveryToast decode(FriendlyByteBuf buffer) {
            return new DiscoveryToast(buffer.readUtf(64), buffer.readUtf(64), buffer.readUtf(128));
        }

        private static void handle(DiscoveryToast message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> FieldJournalClient.showDiscovery(message.name(), message.group(), message.habitat())));
            context.setPacketHandled(true);
        }
    }

    private record OpenRequest() {
        private static void encode(OpenRequest message, FriendlyByteBuf buffer) {}
        private static OpenRequest decode(FriendlyByteBuf buffer) { return new OpenRequest(); }
        private static void handle(OpenRequest message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                            new JournalSync(JournalData.snapshot(player)));
                }
            });
            context.setPacketHandled(true);
        }
    }

    private record NeedsSync(int hydration, int stamina, int temperature) {
        private static void encode(NeedsSync message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.hydration());
            buffer.writeVarInt(message.stamina());
            buffer.writeVarInt(message.temperature());
        }
        private static NeedsSync decode(FriendlyByteBuf buffer) {
            return new NeedsSync(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
        }
        private static void handle(NeedsSync message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> SurvivalHud.update(message.hydration(), message.stamina(), message.temperature())));
            context.setPacketHandled(true);
        }
    }

    private record JournalSync(JournalData.Snapshot snapshot) {
        private static void encode(JournalSync message, FriendlyByteBuf buffer) {
            JournalData.Snapshot value = message.snapshot();
            buffer.writeVarInt(value.level());
            buffer.writeVarInt(value.xpProgress());
            buffer.writeVarInt(value.totalExperience());
            buffer.writeVarInt(value.discoveries());
            buffer.writeVarInt(value.totalSpecies());
            buffer.writeVarInt(value.hunts());
            buffer.writeVarInt(value.tracksInspected());
            buffer.writeLong(value.survivalTicks());
            buffer.writeVarInt(value.researchLevel());
            buffer.writeVarInt(value.trackingLevel());
            buffer.writeVarInt(value.huntingLevel());
            buffer.writeVarInt(value.survivalLevel());
            buffer.writeVarInt(value.researchXpProgress());
            buffer.writeVarInt(value.trackingXpProgress());
            buffer.writeVarInt(value.huntingXpProgress());
            buffer.writeVarInt(value.survivalXpProgress());
            writeStrings(buffer, value.discoveredIds());
            writeStrings(buffer, value.trackEvidenceIds());
            writeStrings(buffer, value.completedQuests());
            ExpeditionData.Snapshot expedition = value.expedition();
            buffer.writeVarInt(expedition.discoveries());
            buffer.writeVarInt(expedition.hunts());
            buffer.writeVarInt(expedition.trackInspections());
            buffer.writeLong(expedition.playerTicks());
            buffer.writeLong(expedition.campRestTicks());
            buffer.writeVarInt(expedition.participants());
            buffer.writeVarInt(expedition.fossilFinds());
            buffer.writeVarInt(expedition.ruinDiscoveries());
            buffer.writeVarInt(expedition.specimensRestored());
            buffer.writeVarInt(expedition.biomeSurveys());
            writeStrings(buffer, expedition.completedQuests());
            buffer.writeVarInt(value.fossilFinds());
            buffer.writeVarInt(value.ruinDiscoveries());
            buffer.writeVarInt(value.specimensRestored());
            buffer.writeVarInt(value.biomeSurveys());
            writeStrings(buffer, value.surveyedBiomes());
            writeSurveyLocations(buffer, value.surveyedBiomeLocations());
            buffer.writeVarInt(value.hydration());
            buffer.writeVarInt(value.stamina());
            buffer.writeVarInt(value.bodyTemperature());
            buffer.writeVarInt(value.campaignStage());
            buffer.writeVarInt(value.tyrannosaurTrophies());
            buffer.writeVarInt(value.dailyContractType());
            buffer.writeVarInt(value.dailyContractProgress());
            buffer.writeBoolean(value.dailyContractComplete());
        }

        private static JournalSync decode(FriendlyByteBuf buffer) {
            JournalData.Snapshot value = new JournalData.Snapshot(
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readLong(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    readStrings(buffer), readStrings(buffer), readStrings(buffer),
                    new ExpeditionData.Snapshot(
                            buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                            buffer.readLong(), buffer.readLong(), buffer.readVarInt(),
                            buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                            buffer.readVarInt(), readStrings(buffer)),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), readStrings(buffer), readSurveyLocations(buffer),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readBoolean());
            return new JournalSync(value);
        }

        private static void handle(JournalSync message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> FieldJournalClient.open(message.snapshot())));
            context.setPacketHandled(true);
        }
    }

    private static void writeStrings(FriendlyByteBuf buffer, List<String> values) {
        int size = Math.min(256, values.size());
        buffer.writeVarInt(size);
        for (int i = 0; i < size; i++) buffer.writeUtf(values.get(i), 128);
    }

    private static List<String> readStrings(FriendlyByteBuf buffer) {
        int size = Math.max(0, Math.min(256, buffer.readVarInt()));
        List<String> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) values.add(buffer.readUtf(128));
        return values;
    }

    private static void writeSurveyLocations(FriendlyByteBuf buffer,
            List<JournalData.SurveyedBiomeLocation> locations) {
        int size = Math.min(256, locations.size());
        buffer.writeVarInt(size);
        for (int i = 0; i < size; i++) {
            JournalData.SurveyedBiomeLocation location = locations.get(i);
            buffer.writeUtf(location.biomeId(), 128);
            buffer.writeUtf(location.dimensionId(), 128);
            buffer.writeInt(location.x());
            buffer.writeInt(location.y());
            buffer.writeInt(location.z());
        }
    }

    private static List<JournalData.SurveyedBiomeLocation> readSurveyLocations(FriendlyByteBuf buffer) {
        int size = Math.max(0, Math.min(256, buffer.readVarInt()));
        List<JournalData.SurveyedBiomeLocation> locations = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            locations.add(new JournalData.SurveyedBiomeLocation(
                    buffer.readUtf(128), buffer.readUtf(128),
                    buffer.readInt(), buffer.readInt(), buffer.readInt()));
        }
        return locations;
    }
}
