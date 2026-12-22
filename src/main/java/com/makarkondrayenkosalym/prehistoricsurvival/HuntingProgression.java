package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Research-and-equipment hunting progression, primitive snares and collectible trophies.
 * All permissions and trap timers are evaluated on the logical server.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class HuntingProgression {
    private static final String JOURNAL_ROOT = "prehistoric_survival_field_journal";
    private static final String SNARED_UNTIL = "prehistoric_survival_snared_until";
    private static final String SNARE_WAS_NO_AI = "prehistoric_survival_snare_was_no_ai";
    private static final String NEXT_GATE_MESSAGE = "prehistoric_survival_next_hunt_gate_message";

    private HuntingProgression() {}

    /**
     * Resolve the real player responsible for a hit. For indirect damage,
     * getEntity() is normally the shooter; the direct projectile owner is a
     * fallback for weapon mods that only populate the direct entity.
     */
    public static ServerPlayer responsiblePlayer(DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer player) return player;
        Entity direct = source.getDirectEntity();
        if (direct instanceof ServerPlayer player) return player;
        if (direct instanceof Projectile projectile
                && projectile.getOwner() instanceof ServerPlayer player) return player;
        return null;
    }

    public record Permit(int requiredHuntingXp, int requiredDiscoveries, int requiredTracks,
                         int requiredHunts, boolean reinforcedWeapon, String tierName) {}

    public static Permit permitFor(int threat) {
        if (threat <= 4) return new Permit(0, 0, 0, 0, false, "Мелкая добыча");
        if (threat <= 6) return new Permit(300, 6, 4, 4, false, "Крупная добыча");
        if (threat <= 8) return new Permit(850, 12, 10, 8, true, "Опасная крупная добыча");
        return new Permit(1_500, 18, 15, 12, true, "Верховный хищник");
    }

    public static boolean hasPermit(ServerPlayer player, JournalData.Species species) {
        if (!PrehistoricSurvival.isHuntingProgressionEnabled()) return true;
        Permit permit = permitFor(species.threat());
        if (permit.requiredHuntingXp() == 0) return true;

        CompoundTag journal = player.getPersistentData().getCompound(JOURNAL_ROOT);
        int huntingXp = journal.getInt("HuntingExperience");
        int discoveries = journal.getInt("Discoveries");
        int tracks = journal.getInt("TracksInspected");
        int hunts = journal.getInt("Hunts");

        if (huntingXp < permit.requiredHuntingXp()
                || discoveries < permit.requiredDiscoveries()
                || tracks < permit.requiredTracks()
                || hunts < permit.requiredHunts()) return false;

        ItemStack weapon = player.getMainHandItem();
        if (permit.reinforcedWeapon()) {
            return weapon.is(PrehistoricSurvival.REINFORCED_SPEAR.get())
                    || weapon.is(PrehistoricSurvival.FIELD_SPEAR.get());
        }
        return weapon.is(PrehistoricSurvival.BONE_SPEAR.get())
                || weapon.is(PrehistoricSurvival.REINFORCED_SPEAR.get())
                || weapon.is(PrehistoricSurvival.FIELD_SPEAR.get());
    }

    private static String missingRequirements(ServerPlayer player, JournalData.Species species) {
        Permit permit = permitFor(species.threat());
        CompoundTag journal = player.getPersistentData().getCompound(JOURNAL_ROOT);
        StringBuilder text = new StringBuilder("Допуск: ").append(permit.tierName()).append(". Не хватает: ");
        boolean missing = false;

        int xp = journal.getInt("HuntingExperience");
        int discoveries = journal.getInt("Discoveries");
        int tracks = journal.getInt("TracksInspected");
        int hunts = journal.getInt("Hunts");

        if (xp < permit.requiredHuntingXp()) {
            text.append("опыт охотника ").append(xp).append("/").append(permit.requiredHuntingXp());
            missing = true;
        }
        if (discoveries < permit.requiredDiscoveries()) {
            if (missing) text.append("; ");
            text.append("открытые виды ").append(discoveries).append("/").append(permit.requiredDiscoveries());
            missing = true;
        }
        if (tracks < permit.requiredTracks()) {
            if (missing) text.append("; ");
            text.append("следы ").append(tracks).append("/").append(permit.requiredTracks());
            missing = true;
        }
        if (hunts < permit.requiredHunts()) {
            if (missing) text.append("; ");
            text.append("предыдущие охоты ").append(hunts).append("/").append(permit.requiredHunts());
            missing = true;
        }

        boolean correctWeapon = permit.reinforcedWeapon()
                ? player.getMainHandItem().is(PrehistoricSurvival.REINFORCED_SPEAR.get())
                    || player.getMainHandItem().is(PrehistoricSurvival.FIELD_SPEAR.get())
                : player.getMainHandItem().is(PrehistoricSurvival.BONE_SPEAR.get())
                    || player.getMainHandItem().is(PrehistoricSurvival.REINFORCED_SPEAR.get())
                    || player.getMainHandItem().is(PrehistoricSurvival.FIELD_SPEAR.get());
        if (!correctWeapon) {
            if (missing) text.append("; ");
            text.append(permit.reinforcedWeapon() ? "усиленное копьё" : "костяное копьё");
            missing = true;
        }
        if (!missing) text.append("условия выполнены — проверьте оружие в основной руке");
        return text.toString();
    }

    @SubscribeEvent
    public static void onLargeAnimalHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob mob)
                || !mob.isAlive()) return;
        ServerPlayer player = responsiblePlayer(event.getSource());
        if (player == null) return;

        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        JournalData.Species species = key == null ? null : JournalData.species(key.toString());
        if (species == null || species.threat() <= 4 || hasPermit(player, species)) return;

        // A player can still defend themselves, but cannot go on an unprepared hunt.
        boolean selfDefence = mob.getTarget() == player || mob.getLastHurtByMob() == player;
        if (selfDefence) {
            event.setAmount(Math.max(0.1F, event.getAmount()
                    * (float) PrehistoricSurvival.getUnpreparedHuntDamage()));
        } else {
            event.setCanceled(true);
        }

        long now = player.level().getGameTime();
        long nextMessage = player.getPersistentData().getLong(NEXT_GATE_MESSAGE);
        if (now >= nextMessage) {
            player.getPersistentData().putLong(NEXT_GATE_MESSAGE, now + 100L);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    missingRequirements(player, species)).withStyle(ChatFormatting.RED), true);
            if (selfDefence) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Это самооборона: урон снижен, пока вы не готовы к охоте.")
                        .withStyle(ChatFormatting.YELLOW), true);
            }
        }
    }

    @SubscribeEvent
    public static void onTrophyDrop(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()) return;
        ServerPlayer player = responsiblePlayer(event.getSource());
        if (player == null) return;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        JournalData.Species species = key == null ? null : JournalData.species(key.toString());
        if (species == null) return;
        if (species.threat() > 4 && !hasPermit(player, species)) return;

        ItemStack trophy = HuntTrophyItem.create(species, player.getGameProfile().getName());
        ItemEntity item = new ItemEntity(mob.level(), mob.getX(), mob.getY() + 0.25D, mob.getZ(), trophy);
        item.setDefaultPickUpDelay();
        event.getDrops().add(item);
        if (mob.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, mob.getX(), mob.getY() + 0.8D, mob.getZ(),
                    3, 0.25D, 0.25D, 0.25D, 0.02D);
        }
    }

    public static boolean isSuitableSnarePrey(Mob mob, boolean baited) {
        return isSuitableSnarePrey(mob, baited, false);
    }

    public static boolean isSuitableSnarePrey(Mob mob, boolean baited, boolean meatBait) {
        if (!mob.isAlive() || mob.isNoAi() || mob.isPassenger() || !mob.onGround()) return false;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        JournalData.Species species = key == null ? null : JournalData.species(key.toString());
        if (species == null) return false;

        if (meatBait) {
            String group = species.group().toLowerCase(java.util.Locale.ROOT);
            return baited && group.contains("хищ") && !group.contains("водн")
                    && species.threat() <= 3
                    && mob.getBbWidth() <= 1.35F && mob.getBbHeight() <= 1.75F;
        }

        int maxThreat = baited ? 3 : 2;
        float maxWidth = baited ? 1.50F : 1.25F;
        float maxHeight = baited ? 1.85F : 1.55F;
        return species.group().contains("Травоядное") && species.threat() <= maxThreat
                && mob.getBbWidth() <= maxWidth && mob.getBbHeight() <= maxHeight;
    }

    public static void tryTriggerSnare(Mob mob, BlockPos position) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BlockState snareState = level.getBlockState(position);
        if (!(snareState.getBlock() instanceof HuntingSnareBlock snareBlock)
                || !snareState.getValue(HuntingSnareBlock.ARMED)) return;

        boolean hasBait = snareState.getValue(HuntingSnareBlock.BAITED);
        boolean meatBait = snareState.getValue(HuntingSnareBlock.MEAT_BAITED);
        if (!isSuitableSnarePrey(mob, hasBait, meatBait)) return;

        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        JournalData.Species species = key == null ? null : JournalData.species(key.toString());
        if (species == null) return;

        CompoundTag data = mob.getPersistentData();
        if (data.getLong(SNARED_UNTIL) > level.getGameTime()) return;

        long duration = meatBait ? 140L : hasBait ? 240L : 120L;
        data.putBoolean(SNARE_WAS_NO_AI, mob.isNoAi());
        data.putLong(SNARED_UNTIL, level.getGameTime() + duration);
        mob.setTarget(null);
        mob.getNavigation().stop();
        mob.setNoAi(true);
        mob.setDeltaMovement(Vec3.ZERO);

        level.setBlock(position, snareState.setValue(HuntingSnareBlock.ARMED, false)
                .setValue(HuntingSnareBlock.BAITED, false)
                .setValue(HuntingSnareBlock.MEAT_BAITED, false), 3);
        level.scheduleTick(position, snareBlock, (int) duration);
        level.playSound(null, position, SoundEvents.TRIPWIRE_CLICK_ON,
                SoundSource.BLOCKS, 0.8F, meatBait ? 0.95F : 0.75F);
        level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + 0.25D, mob.getZ(),
                6, 0.2D, 0.1D, 0.2D, 0.05D);

        String messageKey = meatBait
                ? "message.prehistoric_survival.snare.caught_meat"
                : hasBait ? "message.prehistoric_survival.snare.caught_baited"
                : "message.prehistoric_survival.snare.caught";
        level.players().stream().filter(player -> player.distanceToSqr(mob) <= 24.0D * 24.0D)
                .forEach(player -> player.displayClientMessage(
                        net.minecraft.network.chat.Component.translatable(messageKey, species.name())
                                .withStyle(ChatFormatting.GREEN), true));
    }

    /** Compatibility overload retained for integrations compiled against older releases. */
    public static void tryTriggerSnare(Mob mob, BlockPos position, boolean ignoredBaitFlag) {
        tryTriggerSnare(mob, position);
    }

    @SubscribeEvent
    public static void onMobTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.level().isClientSide()
                || !mob.getPersistentData().contains(SNARED_UNTIL)) return;
        long until = mob.getPersistentData().getLong(SNARED_UNTIL);
        if (mob.level().getGameTime() < until) {
            mob.setNoAi(true);
            mob.getNavigation().stop();
            mob.setDeltaMovement(0.0D, mob.getDeltaMovement().y, 0.0D);
            return;
        }

        mob.setNoAi(mob.getPersistentData().getBoolean(SNARE_WAS_NO_AI));
        mob.getPersistentData().remove(SNARED_UNTIL);
        mob.getPersistentData().remove(SNARE_WAS_NO_AI);
    }
}
