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

/** Minimal request/snapshot channel for the server-authoritative field journal. */
public final class JournalNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PrehistoricSurvival.MOD_ID, "journal"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
    private static boolean registered;

    private JournalNetwork() {
    }

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, OpenRequest.class,
                OpenRequest::encode, OpenRequest::decode, OpenRequest::handle);
        CHANNEL.registerMessage(1, JournalSync.class,
                JournalSync::encode, JournalSync::decode, JournalSync::handle);
    }

    public static void requestJournal() {
        CHANNEL.sendToServer(new OpenRequest());
    }

    private record OpenRequest() {
        private static void encode(OpenRequest message, FriendlyByteBuf buffer) {
        }

        private static OpenRequest decode(FriendlyByteBuf buffer) {
            return new OpenRequest();
        }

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
            writeStrings(buffer, value.discoveredIds());
            writeStrings(buffer, value.completedQuests());
            ExpeditionData.Snapshot expedition = value.expedition();
            buffer.writeVarInt(expedition.discoveries());
            buffer.writeVarInt(expedition.hunts());
            buffer.writeVarInt(expedition.trackInspections());
            buffer.writeLong(expedition.playerTicks());
            buffer.writeVarInt(expedition.participants());
            writeStrings(buffer, expedition.completedQuests());
        }

        private static JournalSync decode(FriendlyByteBuf buffer) {
            JournalData.Snapshot value = new JournalData.Snapshot(
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readLong(), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                    readStrings(buffer), readStrings(buffer),
                    new ExpeditionData.Snapshot(
                            buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt(),
                            buffer.readLong(), buffer.readVarInt(), readStrings(buffer)));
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
        buffer.writeVarInt(values.size());
        for (String value : values) buffer.writeUtf(value, 128);
    }

    private static List<String> readStrings(FriendlyByteBuf buffer) {
        int size = Math.min(256, buffer.readVarInt());
        List<String> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) values.add(buffer.readUtf(128));
        return values;
    }
}
