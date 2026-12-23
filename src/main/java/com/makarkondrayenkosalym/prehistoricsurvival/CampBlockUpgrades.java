package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/** Persistent two-tier improvements for field stations and camp defences. */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CampBlockUpgrades extends SavedData {
    private static final String DATA_ID = "prehistoric_survival_workshop_upgrades";
    private static final int MAX_TRACKED_BLOCKS = 4096;
    private final Map<Long, Integer> tiers = new LinkedHashMap<>();

    private CampBlockUpgrades() {}

    private static CampBlockUpgrades data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                CampBlockUpgrades::load, CampBlockUpgrades::new, DATA_ID);
    }

    public static int level(Level level, BlockPos pos) {
        return level instanceof ServerLevel serverLevel
                ? data(serverLevel).tiers.getOrDefault(pos.asLong(), 0) : 0;
    }

    public static int processingTicks(Level level, BlockPos pos, int baseTicks) {
        double multiplier = switch (level(level, pos)) {
            case 1 -> 0.80D;
            case 2 -> 0.50D;
            default -> 1.0D;
        };
        return Math.max(1, (int) Math.ceil(baseTicks * multiplier));
    }

    public static int cisternInterval(Level level, BlockPos pos) {
        return switch (level(level, pos)) {
            case 1 -> 900;
            case 2 -> 600;
            default -> 1_200;
        };
    }

    public static boolean isUpgradeable(Block block) {
        return switch (path(block)) {
            case "drying_rack", "tanning_rack", "water_cistern", "rain_collector",
                    "bone_workbench", "fletching_rack", "scarecrow", "watchtower",
                    "alarm_post", "field_clinic", "spiked_barricade", "sawhorse",
                    "ironworking_station", "palisade_wall", "palisade_gate" -> true;
            default -> false;
        };
    }

    public static String path(Block block) {
        var key = ForgeRegistries.BLOCKS.getKey(block);
        return key == null || !key.getNamespace().equals(PrehistoricSurvival.MOD_ID) ? "" : key.getPath();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUpgradeInteraction(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide
                || !player.isCrouching()) return;
        ServerLevel level = player.serverLevel();
        BlockPos pos = event.getPos();
        Block block = level.getBlockState(pos).getBlock();
        if (!isUpgradeable(block)) return;

        int currentTier = level(level, pos);
        ItemStack held = player.getItemInHand(event.getHand());
        boolean relevantMaterial = currentTier == 0 ? held.is(Items.COBBLESTONE)
                : held.is(Items.IRON_INGOT) || held.is(CampExpansion.REINFORCED_ROPE.get());
        if (!relevantMaterial) return;

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        if (currentTier >= 2) {
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.block_upgrade.max").withStyle(ChatFormatting.GREEN), false);
            return;
        }

        Item[] materials = currentTier == 0
                ? new Item[]{Items.COBBLESTONE}
                : new Item[]{Items.IRON_INGOT, CampExpansion.REINFORCED_ROPE.get()};
        int[] amounts = currentTier == 0 ? new int[]{3} : new int[]{2, 1};
        if (!player.getAbilities().instabuild) {
            for (int i = 0; i < materials.length; i++) {
                if (count(player, materials[i]) < amounts[i]) {
                    player.displayClientMessage(Component.translatable(
                            "message.prehistoric_survival.block_upgrade.need_materials",
                            Component.translatable(currentTier == 0
                                    ? "message.prehistoric_survival.block_upgrade.cost_stone"
                                    : "message.prehistoric_survival.block_upgrade.cost_reinforced"))
                            .withStyle(ChatFormatting.RED), false);
                    return;
                }
            }
            for (int i = 0; i < materials.length; i++) consume(player, materials[i], amounts[i]);
        }

        int nextTier = currentTier + 1;
        CampBlockUpgrades saved = data(level);
        saved.tiers.put(pos.asLong(), nextTier);
        while (saved.tiers.size() > MAX_TRACKED_BLOCKS) {
            Iterator<Long> oldest = saved.tiers.keySet().iterator();
            if (!oldest.hasNext()) break;
            oldest.next();
            oldest.remove();
        }
        saved.setDirty();
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ANVIL_USE,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.7F, 1.0F + nextTier * 0.08F);
        String effectKey = "tooltip.prehistoric_survival.block_upgrade_effect."
                + path(block) + "." + nextTier;
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.block_upgrade.done", nextTier,
                Component.translatable(effectKey)).withStyle(ChatFormatting.GREEN), false);
    }

    /** Nearby reinforced palisades provide a local cover bonus against creature attacks. */
    @SubscribeEvent
    public static void onPlayerProtectedByPalisade(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getSource().getEntity() instanceof Mob)) return;
        ServerLevel level = player.serverLevel();
        BlockPos center = player.blockPosition();
        int bestTier = 0;
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {
                    BlockPos pos = center.offset(x, y, z);
                    Block block = level.getBlockState(pos).getBlock();
                    if (block != PrehistoricSurvival.PALISADE_WALL_BLOCK.get()
                            && block != PrehistoricSurvival.PALISADE_GATE_BLOCK.get()) continue;
                    bestTier = Math.max(bestTier, level(level, pos));
                }
            }
        }
        if (bestTier > 0) event.setAmount(event.getAmount() * (1.0F - 0.08F * bestTier));
    }

    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer().level() instanceof ServerLevel level)) return;
        CampBlockUpgrades saved = data(level);
        if (saved.tiers.remove(event.getPos().asLong()) != null) saved.setDirty();
    }

    private static int count(Player player, Item item) {
        int amount = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) amount += stack.getCount();
        }
        return amount;
    }

    private static void consume(Player player, Item item, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.is(item)) continue;
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
    }

    private static CampBlockUpgrades load(CompoundTag tag) {
        CampBlockUpgrades saved = new CampBlockUpgrades();
        ListTag blocks = tag.getList("UpgradedBlocks", Tag.TAG_COMPOUND);
        for (int i = 0; i < blocks.size(); i++) {
            CompoundTag entry = blocks.getCompound(i);
            int tier = Math.max(0, Math.min(2, entry.getInt("Tier")));
            if (tier > 0) saved.tiers.put(entry.getLong("Pos"), tier);
        }
        return saved;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag blocks = new ListTag();
        for (Map.Entry<Long, Integer> entry : tiers.entrySet()) {
            CompoundTag value = new CompoundTag();
            value.putLong("Pos", entry.getKey());
            value.putInt("Tier", entry.getValue());
            blocks.add(value);
        }
        tag.put("UpgradedBlocks", blocks);
        return tag;
    }
}
