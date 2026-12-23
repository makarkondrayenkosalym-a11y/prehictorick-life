package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Persistent fuel for primitive campfires.
 * Only recorded campfire positions in already-loaded chunks are checked, once per second.
 * Exposed fires consume fuel twice as fast during rain; covered fires are protected.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CampfireFuelSystem extends SavedData {
    private static final String DATA_ID = "prehistoric_survival_campfire_fuel";
    private static final long INITIAL_FUEL = 12_000L; // 10 minutes
    private static final long MAX_FUEL = 48_000L; // 40 minutes
    private static final int MAX_TRACKED_FIRES = 512;

    private final Map<Long, FuelEntry> fires = new HashMap<>();

    private static CampfireFuelSystem data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                CampfireFuelSystem::load, CampfireFuelSystem::new, DATA_ID);
    }

    /** Called only when the primitive campfire base successfully catches fire. */
    public static void startNewFire(ServerLevel level, BlockPos pos) {
        CampfireFuelSystem data = data(level);
        data.fires.put(pos.asLong(), new FuelEntry(INITIAL_FUEL, level.getGameTime()));
        trimOldest(data);
        data.setDirty();
    }

    public static boolean isBurning(ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.CAMPFIRE) || !state.getValue(CampfireBlock.LIT)) return false;
        FuelEntry entry = data(level).fires.get(pos.asLong());
        // Old vanilla campfires not created by this system keep normal vanilla behaviour.
        return entry == null || entry.remainingTicks > 0L;
    }

    private static void trimOldest(CampfireFuelSystem data) {
        while (data.fires.size() > MAX_TRACKED_FIRES) {
            Long oldest = data.fires.entrySet().stream()
                    .min((a, b) -> Long.compare(a.getValue().lastTick, b.getValue().lastTick))
                    .map(Map.Entry::getKey).orElse(null);
            if (oldest == null) return;
            data.fires.remove(oldest);
        }
    }

    private static long fuelValue(ItemStack stack) {
        if (stack.is(PrimitiveForaging.TINDER_BUNDLE.get())) return 4_800L; // 4 minutes
        if (stack.is(PrimitiveForaging.DRY_BRANCH.get())) return 1_200L; // 1 minute
        if (stack.is(Items.STICK)) return 400L; // 20 seconds
        if (stack.is(PrimitiveForaging.COAL_FRAGMENT.get())) return 2_400L; // 2 minutes
        if (stack.is(Items.CHARCOAL)) return 7_200L; // 6 minutes
        if (stack.is(Items.COAL)) return 9_600L; // 8 minutes
        if (stack.is(ItemTags.LOGS)) return 4_800L; // 4 minutes
        return 0L;
    }

    private static void addFuel(ServerLevel level, BlockPos pos, ItemStack stack,
                                ServerPlayer player, boolean creative) {
        CampfireFuelSystem data = data(level);
        long now = level.getGameTime();
        long amount = fuelValue(stack);
        FuelEntry entry = data.fires.computeIfAbsent(pos.asLong(), key -> new FuelEntry(0L, now));
        BlockState state = level.getBlockState(pos);
        advance(level, pos, state, entry, now);
        if (entry.remainingTicks >= MAX_FUEL) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.campfire.fuel_full"), true);
            return;
        }

        entry.remainingTicks = Math.min(MAX_FUEL, entry.remainingTicks + amount);
        entry.lastTick = now;
        data.setDirty();

        if (!creative) stack.shrink(1);
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.campfire.fuel_added",
                String.format(java.util.Locale.ROOT, "%.1f", entry.remainingTicks / 1_200.0D)), true);
    }

    private static void advance(ServerLevel level, BlockPos pos, BlockState state,
                                FuelEntry entry, long now) {
        long elapsed = Math.max(0L, now - entry.lastTick);
        if (elapsed == 0L) return;
        if (state.is(Blocks.CAMPFIRE) && state.getValue(CampfireBlock.LIT)) {
            boolean exposedToRain = level.isRainingAt(pos) && level.canSeeSky(pos);
            entry.remainingTicks = Math.max(0L,
                    entry.remainingTicks - elapsed * (exposedToRain ? 2L : 1L));
        }
        entry.lastTick = now;
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)
                || level.getGameTime() % 20L != 0L) return;

        CampfireFuelSystem data = data(level);
        if (data.fires.isEmpty()) return;
        long now = level.getGameTime();
        boolean changed = false;
        boolean importantChange = false;

        Iterator<Map.Entry<Long, FuelEntry>> iterator = data.fires.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, FuelEntry> tracked = iterator.next();
            BlockPos pos = BlockPos.of(tracked.getKey());
            FuelEntry fuel = tracked.getValue();

            // Never force-load a chunk just to update a campfire.
            if (!level.hasChunkAt(pos)) {
                fuel.lastTick = now;
                changed = true;
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (!state.is(Blocks.CAMPFIRE)) {
                iterator.remove();
                changed = true;
                importantChange = true;
                continue;
            }

            // An extinguished campfire keeps its remaining fuel and can be re-lit with flint.
            if (!state.getValue(CampfireBlock.LIT)) {
                fuel.lastTick = now;
                continue;
            }

            long before = fuel.remainingTicks;
            advance(level, pos, state, fuel, now);
            if (fuel.remainingTicks <= 0L) {
                level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), 3);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.BLOCKS, 0.7F, 0.9F + level.random.nextFloat() * 0.15F);
                importantChange = true;
            } else if (fuel.remainingTicks != before) {
                changed = true;
            }
        }

        // Save in coarse intervals, but persist immediately when a fire expires or is removed.
        if (importantChange || (changed && now % 200L == 0L)) data.setDirty();
    }

    @SubscribeEvent
    public static void onCampfireInteraction(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel level = player.serverLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.CAMPFIRE)) return;

        ItemStack held = player.getItemInHand(event.getHand());
        long value = fuelValue(held);
        if (value > 0L) {
            addFuel(level, pos, held, player, player.getAbilities().instabuild);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }

        boolean spark = held.is(PrimitiveForaging.FLINT_SPARK.get());
        if (state.getValue(CampfireBlock.LIT)
                || !(held.is(PrimitiveForaging.FLINT_SHARD.get()) || held.is(Items.FLINT) || spark)) return;

        CampfireFuelSystem data = data(level);
        FuelEntry fuel = data.fires.get(pos.asLong());
        if (fuel == null || fuel.remainingTicks <= 0L) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.campfire.needs_fuel"), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }

        if (!player.getAbilities().instabuild) held.shrink(1);
        float relightChance = spark ? 0.65F : 0.20F;
        if (level.random.nextFloat() < relightChance) {
            level.setBlock(pos, state.setValue(CampfireBlock.LIT, true), 3);
            fuel.lastTick = level.getGameTime();
            data.setDirty();
            level.playSound(null, pos, SoundEvents.FIRECHARGE_USE,
                    SoundSource.BLOCKS, 0.8F, 0.95F);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.campfire.relit"), true);
        } else {
            level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE,
                    SoundSource.BLOCKS, 0.55F, 0.8F);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.campfire.ignition_failed"), true);
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
    }

    private static CampfireFuelSystem load(CompoundTag tag) {
        CampfireFuelSystem data = new CampfireFuelSystem();
        if (tag.contains("Fires", 9)) {
            ListTag list = tag.getList("Fires", 10);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag fire = list.getCompound(i);
                long pos = fire.getLong("Pos");
                long remaining = Math.max(0L, fire.getLong("Remaining"));
                long lastTick = fire.getLong("LastTick");
                data.fires.put(pos, new FuelEntry(remaining, lastTick));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Long, FuelEntry> tracked : fires.entrySet()) {
            CompoundTag fire = new CompoundTag();
            fire.putLong("Pos", tracked.getKey());
            fire.putLong("Remaining", tracked.getValue().remainingTicks);
            fire.putLong("LastTick", tracked.getValue().lastTick);
            list.add(fire);
        }
        tag.put("Fires", list);
        return tag;
    }

    private static final class FuelEntry {
        private long remainingTicks;
        private long lastTick;

        private FuelEntry(long remainingTicks, long lastTick) {
            this.remainingTicks = remainingTicks;
            this.lastTick = lastTick;
        }
    }
}
