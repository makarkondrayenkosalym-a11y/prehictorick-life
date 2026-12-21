package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Per-player, persistent progression for moving from flint tools to stone tools.
 *
 * Active play time is counted only while the player has recently moved or interacted.
 * A short grace period means normal pauses for inventory management do not reset progress,
 * while leaving the player AFK stops the timer.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PrimitiveProgression {
    private static final String ACTIVE_TICKS = "prehistoric_survival_primitive_active_ticks";
    private static final String LAST_ACTIVE_TICK = "prehistoric_survival_primitive_last_active_tick";
    private static final String HATCHET_READY = "prehistoric_survival_primitive_flint_hatchet";
    private static final String FIRE_READY = "prehistoric_survival_primitive_campfire";
    private static final String HUNT_READY = "prehistoric_survival_primitive_first_hunt";
    private static final String STONE_AGE_UNLOCKED = "prehistoric_survival_primitive_stone_age";
    private static final String LOCKED_HINT_SENT = "prehistoric_survival_primitive_locked_hint";

    private static final long REQUIRED_ACTIVE_TICKS = 45L * 60L * 20L;
    private static final long ACTIVITY_GRACE_TICKS = 2L * 60L * 20L;

    private PrimitiveProgression() {}

    public static boolean isStoneAgeUnlocked(Player player) {
        return player.getPersistentData().getBoolean(STONE_AGE_UNLOCKED);
    }

    private static void markActivity(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.getPersistentData().putLong(LAST_ACTIVE_TICK, serverPlayer.level().getGameTime());
        }
    }

    private static boolean hasItem(Player player, net.minecraft.world.item.Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) return true;
        }
        for (ItemStack stack : player.getInventory().offhand) {
            if (stack.is(item)) return true;
        }
        return false;
    }

    private static void refreshHatchetMilestone(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(HATCHET_READY) && hasItem(player, PrimitiveForaging.FLINT_HATCHET.get())) {
            data.putBoolean(HATCHET_READY, true);
        }
    }

    private static void tryUnlockStoneAge(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(STONE_AGE_UNLOCKED)) return;

        long activeTicks = data.getLong(ACTIVE_TICKS);
        boolean hasHatchet = data.getBoolean(HATCHET_READY);
        boolean hasCampfire = data.getBoolean(FIRE_READY);
        boolean hasHunted = data.getBoolean(HUNT_READY);

        if (activeTicks >= REQUIRED_ACTIVE_TICKS && hasHatchet && hasCampfire && hasHunted) {
            data.putBoolean(STONE_AGE_UNLOCKED, true);

            ItemStack manual = new ItemStack(PrimitiveForaging.STONEWORKING_MANUAL.get());
            if (!player.getInventory().add(manual)) {
                player.drop(manual, false);
            }

            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.stone_age.unlocked").withStyle(ChatFormatting.GOLD), false);
            return;
        }

        if (activeTicks >= REQUIRED_ACTIVE_TICKS && !data.getBoolean(LOCKED_HINT_SENT)) {
            data.putBoolean(LOCKED_HINT_SENT, true);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.stone_age.locked").withStyle(ChatFormatting.GRAY), false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;

        CompoundTag data = player.getPersistentData();
        long now = player.level().getGameTime();

        // Movement, sprinting and active item use keep the play timer alive.
        if (player.getDeltaMovement().lengthSqr() > 0.0009D || player.isUsingItem() || player.isSprinting()) {
            data.putLong(LAST_ACTIVE_TICK, now);
        }

        if (data.contains(LAST_ACTIVE_TICK) && now - data.getLong(LAST_ACTIVE_TICK) <= ACTIVITY_GRACE_TICKS) {
            data.putLong(ACTIVE_TICKS, data.getLong(ACTIVE_TICKS) + 1L);
        }

        refreshHatchetMilestone(player);

        if (now % 20L == 0L) {
            tryUnlockStoneAge(player);
        }
    }

    @SubscribeEvent
    public static void onHatchetCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        markActivity(player);
        if (event.getCrafting().is(PrimitiveForaging.FLINT_HATCHET.get())) {
            player.getPersistentData().putBoolean(HATCHET_READY, true);
        }
    }

    @SubscribeEvent
    public static void onCampfirePlaced(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        markActivity(player);
        if (event.getPlacedBlock().is(Blocks.CAMPFIRE) || event.getPlacedBlock().is(Blocks.SOUL_CAMPFIRE)) {
            player.getPersistentData().putBoolean(FIRE_READY, true);
        }
    }

    @SubscribeEvent
    public static void onCampfireUsed(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        markActivity(player);
        var state = event.getLevel().getBlockState(event.getPos());
        if (state.is(Blocks.CAMPFIRE) || state.is(Blocks.SOUL_CAMPFIRE)) {
            player.getPersistentData().putBoolean(FIRE_READY, true);
        }
    }

    @SubscribeEvent
    public static void onPlayerHunt(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player) return;
        if (event.getEntity().getKillCredit() instanceof ServerPlayer player) {
            markActivity(player);
            player.getPersistentData().putBoolean(HUNT_READY, true);
        }
    }

    @SubscribeEvent
    public static void onBlockBroken(BlockEvent.BreakEvent event) {
        markActivity(event.getPlayer());
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof Player player) {
            markActivity(player);
        }
    }

    @SubscribeEvent
    public static void onItemUsed(PlayerInteractEvent.RightClickItem event) {
        markActivity(event.getEntity());
    }

    @SubscribeEvent
    public static void onBlockInteracted(PlayerInteractEvent.LeftClickBlock event) {
        markActivity(event.getEntity());
    }

    @SubscribeEvent
    public static void preventEarlyStoneToolUse(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator() || isStoneAgeUnlocked(player)) return;

        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof DiggerItem digger) || digger.getTier().getLevel() < Tiers.STONE.getLevel()) {
            return;
        }

        event.setCanceled(true);
        long now = player.level().getGameTime();
        long lastHint = player.getPersistentData().getLong("prehistoric_survival_stone_tool_hint");
        if (now - lastHint >= 60L) {
            player.getPersistentData().putLong("prehistoric_survival_stone_tool_hint", now);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.stone_age.locked").withStyle(ChatFormatting.GRAY), true);
        }
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("prehistoric")
                .then(Commands.literal("progression")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            sendProgress(player);
                            return 1;
                        })));
    }

    private static void sendProgress(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        refreshHatchetMilestone(player);

        long activeTicks = data.getLong(ACTIVE_TICKS);
        int minutes = (int) (activeTicks / (20L * 60L));
        int remainingMinutes = (int) Math.max(0L,
                (REQUIRED_ACTIVE_TICKS - activeTicks + 1199L) / 1200L);
        boolean unlocked = data.getBoolean(STONE_AGE_UNLOCKED);

        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.stone_age.progress_title").withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(Component.translatable(
                "message.prehistoric_survival.stone_age.progress_time", minutes, remainingMinutes)
                .withStyle(unlocked ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
        player.sendSystemMessage(Component.translatable("message.prehistoric_survival.stone_age.progress_stage_" +
                (unlocked ? "unlocked" : "locked")));
        player.sendSystemMessage(Component.translatable("message.prehistoric_survival.stone_age.progress_hatchet",
                Component.translatable(data.getBoolean(HATCHET_READY) ? "message.prehistoric_survival.stone_age.progress_done"
                        : "message.prehistoric_survival.stone_age.progress_needed")));
        player.sendSystemMessage(Component.translatable("message.prehistoric_survival.stone_age.progress_fire",
                Component.translatable(data.getBoolean(FIRE_READY) ? "message.prehistoric_survival.stone_age.progress_done"
                        : "message.prehistoric_survival.stone_age.progress_needed")));
        player.sendSystemMessage(Component.translatable("message.prehistoric_survival.stone_age.progress_hunt",
                Component.translatable(data.getBoolean(HUNT_READY) ? "message.prehistoric_survival.stone_age.progress_done"
                        : "message.prehistoric_survival.stone_age.progress_needed")));
        if (unlocked) {
            player.sendSystemMessage(Component.translatable("message.prehistoric_survival.stone_age.progress_manual")
                    .withStyle(ChatFormatting.GREEN));
        }
    }
}
