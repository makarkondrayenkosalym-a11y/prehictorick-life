package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * A bounded scent-and-camouflage layer that connects raw-food handling,
 * bleeding, movement, weather and predator awareness.
 *
 * The mud mask is a temporary player NBT effect. Predator checks only inspect
 * loaded mobs in a small AABB and never force chunks or replace native AI.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WildlifeScent {
    private static final String MASK_UNTIL = "prehistoric_survival_mud_mask_until";
    private static final String LAST_SNIFF_NOTICE = "prehistoric_survival_last_scent_notice";
    private static final String LAST_TARGET_PLAYER = "prehistoric_survival_scent_target_player";
    private static final String NEXT_TARGET_CHECK = "prehistoric_survival_scent_next_check";
    private static final long MASK_DURATION = 6_000L;
    private static final long PREDATOR_RETRY = 240L;

    private WildlifeScent() {}

    @SubscribeEvent
    public static void applyMudMask(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !event.getItemStack().is(Items.MUD)
                || player.isCreative() || player.isSpectator()) return;

        long now = player.serverLevel().getGameTime();
        player.getPersistentData().putLong(MASK_UNTIL, now + MASK_DURATION);
        event.getItemStack().shrink(1);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.SLIME_BLOCK_PLACE,
                SoundSource.PLAYERS, 0.65F, 0.82F + player.getRandom().nextFloat() * 0.12F);
        player.displayClientMessage(Component.translatable(
                "message.prehistoric_survival.scent.mask_applied").withStyle(ChatFormatting.GREEN), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    @SubscribeEvent
    public static void mudTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(Items.MUD)) {
            event.getToolTip().add(Component.translatable(
                    "tooltip.prehistoric_survival.scent.mud_mask").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Called at the existing 20-tick player tracking cadence. */
    public static void tick(Player player, ServerLevel level) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) return;
        long now = level.getGameTime();
        var data = player.getPersistentData();
        long maskUntil = data.getLong(MASK_UNTIL);

        if (maskUntil > 0L && player.isInWaterOrBubble()) {
            data.putLong(MASK_UNTIL, 0L);
            player.displayClientMessage(Component.translatable(
                    "message.prehistoric_survival.scent.mask_washed").withStyle(ChatFormatting.AQUA), true);
            maskUntil = 0L;
        }
        boolean masked = maskUntil > now;
        if (maskUntil > 0L && !masked) data.putLong(MASK_UNTIL, 0L);

        double scent = scentStrength(player);
        if (player.isCrouching()) scent *= 0.62D;
        if (level.isRainingAt(player.blockPosition())) scent *= 0.78D;
        if (masked) scent *= 0.22D;
        if (player.isInWaterOrBubble()) scent = 0.0D;

        if (scent >= (masked ? 2.0D : 3.0D)) {
            attractPredators(player, level, scent, now);
            if (now >= data.getLong(LAST_SNIFF_NOTICE)) {
                data.putLong(LAST_SNIFF_NOTICE, now + 600L);
                player.displayClientMessage(Component.translatable(
                        masked ? "message.prehistoric_survival.scent.mask_holding"
                                : "message.prehistoric_survival.scent.strong")
                        .withStyle(masked ? ChatFormatting.GRAY : ChatFormatting.RED), true);
            }
        }
    }

    private static double scentStrength(Player player) {
        double scent = 0.0D;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof MeatFoodItem meat && !meat.isSmoked()) {
                scent += Math.min(5.0D, stack.getCount() * 0.85D);
            } else if (stack.is(Items.BEEF) || stack.is(Items.PORKCHOP)
                    || stack.is(Items.CHICKEN) || stack.is(Items.MUTTON)
                    || stack.is(Items.RABBIT) || stack.is(Items.COD) || stack.is(Items.SALMON)) {
                scent += Math.min(3.0D, stack.getCount() * 0.65D);
            }
        }
        if (player.getMainHandItem().getItem() instanceof MeatFoodItem meat && !meat.isSmoked()) {
            scent += 1.5D;
        }
        if (player instanceof ServerPlayer serverPlayer && SurvivalInjuries.hasBleeding(serverPlayer)) {
            scent += 5.0D;
        }
        if (player.isSprinting()) scent += 1.4D;
        return Math.min(12.0D, scent);
    }

    private static void attractPredators(Player player, ServerLevel level, double scent, long now) {
        double radius = Math.min(34.0D, 10.0D + scent * 2.0D);
        AABB area = player.getBoundingBox().inflate(radius, 10.0D, radius);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, area,
                candidate -> candidate.isAlive() && !candidate.isNoAi()
                        && candidate.getTarget() == null && !candidate.isInWaterOrBubble()
                        && WildlifeTracking.isTrackedPredator(registryId(candidate)))) {
            double distance = mob.distanceToSqr(player);
            if (distance > radius * radius) continue;
            var mobData = mob.getPersistentData();
            String playerId = player.getUUID().toString();
            if (playerId.equals(mobData.getString(LAST_TARGET_PLAYER))
                    && now < mobData.getLong(NEXT_TARGET_CHECK)) continue;

            double chance = Math.min(0.30D, 0.08D + Math.max(0.0D, scent - 3.0D) * 0.025D);
            mobData.putString(LAST_TARGET_PLAYER, playerId);
            mobData.putLong(NEXT_TARGET_CHECK, now + PREDATOR_RETRY);
            if (level.random.nextDouble() < chance) {
                mob.setTarget(player);
            }
        }
    }

    private static String registryId(Mob mob) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        return key == null ? "" : key.toString();
    }
}
