package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Adds catalogue-aware harvest materials to eligible player kills.
 * All drop decisions are made on the logical server.
 */
@Mod.EventBusSubscriber(modid = PrehistoricSurvival.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FieldHarvesting {
    private FieldHarvesting() {
    }

    @SubscribeEvent
    public static void onAnimalDrops(LivingDropsEvent event) {
        if (event.getEntity().level().isClientSide()
                || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        ServerPlayer hunter = HuntingProgression.responsiblePlayer(event.getSource());
        if (hunter == null || hunter.isCreative() || hunter.isSpectator()) return;

        var key = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        String entityId = key == null ? "" : key.toString();
        JournalData.Species species = key == null ? null : JournalData.species(entityId);
        boolean insectEntity = MeatRegistry.isInsectSpecies(entityId);
        if (species == null && !insectEntity) return;
        if (species != null && species.threat() > 4
                && !HuntingProgression.hasPermit(hunter, species)) return;
        // Grounded land carcasses are now harvested in stages with a Field Knife.
        // Fish, insects, airborne deaths and unsafe terrain retain their old instant-drop path.
        if (species != null && mob.level() instanceof net.minecraft.server.level.ServerLevel serverLevel
                && FoodWebEcology.hasPhysicalCarcass(serverLevel, mob.getUUID())) return;

        RandomSource random = mob.getRandom();
        int huntingLevel = JournalData.skillLevel(hunter, "HuntingExperience");
        int skillYieldBonus = Math.min(3, Math.max(0, (huntingLevel - 1) / 3));
        boolean cleanHarvest = hunter.getMainHandItem().is(PrehistoricSurvival.FIELD_KNIFE.get());

        // Arthropod-like mobs from other mods need not be listed in the field journal.
        if (species == null) {
            int insectCount = 1 + random.nextInt(2) + Math.min(1, skillYieldBonus)
                    + (cleanHarvest ? 1 : 0);
            addDrop(event, mob, new ItemStack(MeatRegistry.INSECT_MEAT.get(), insectCount));
            damageKnifeIfUsed(hunter, cleanHarvest);
            hunter.displayClientMessage(Component.literal(
                    "Добыча: " + insectCount + " порц. мяса насекомых.")
                    .withStyle(ChatFormatting.GREEN), true);
            return;
        }

        int bodyTier = bodyTierFor(mob, species);
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        boolean juvenile = mob instanceof AgeableMob ageable && ageable.isBaby();
        if (group.contains("рыба")) {
            int fishCount = 1 + random.nextInt(2) + skillYieldBonus + (cleanHarvest ? 1 : 0);
            addDrop(event, mob, new ItemStack(Items.COD, fishCount));
            damageKnifeIfUsed(hunter, cleanHarvest);
            hunter.displayClientMessage(Component.literal(
                    "Улов: " + fishCount + " рыбы. Навык охотника " + huntingLevel + ".")
                    .withStyle(ChatFormatting.AQUA), true);
            return;
        }

        boolean insect = group.contains("насеком") || MeatRegistry.isInsectSpecies(species.id());
        if (insect) {
            int insectCount = 1 + random.nextInt(2) + Math.min(1, skillYieldBonus)
                    + (cleanHarvest ? 1 : 0);
            addDrop(event, mob, new ItemStack(MeatRegistry.INSECT_MEAT.get(), insectCount));
            damageKnifeIfUsed(hunter, cleanHarvest);
            hunter.displayClientMessage(Component.literal(
                    "Добыча: " + insectCount + " порц. мяса насекомых.")
                    .withStyle(ChatFormatting.GREEN), true);
            return;
        }

        int meatCount = juvenile
                ? Math.max(1, (bodyTier + random.nextInt(2)) / 2)
                : bodyTier + random.nextInt(2) + skillYieldBonus;
        int hideCount = bodyTier >= 3
                ? 1 + (bodyTier - 2) / 2 + random.nextInt(2)
                : random.nextInt(100) < 40 ? 1 : 0;
        int boneCount = bodyTier >= 2
                ? 1 + (bodyTier - 2) / 2 + random.nextInt(2)
                : random.nextInt(100) < 25 ? 1 : 0;

        // Juveniles yield smaller cuts and fewer secondary materials.
        if (juvenile) {
            hideCount = Math.max(0, hideCount - 1);
            boneCount = Math.max(0, boneCount - 1);
        }
        // A field knife improves the yield once, before the drops are created.
        if (cleanHarvest) {
            meatCount += 1;
            if (bodyTier >= 2) hideCount += 1;
        }

        addDrop(event, mob, RawGameMeatItem.create(meatCount, cleanHarvest, bodyTier,
                species.id(), juvenile, species.threat()));

        // Prime cuts are rare bonus loot from the most dangerous and difficult species.
        if (!juvenile && species.threat() >= 8) {
            int delicacyChance = cleanHarvest ? 11 : 5;
            if (random.nextInt(100) < delicacyChance) {
                addDrop(event, mob, new ItemStack(MeatRegistry.PRIME_DELICACY.get(), 1));
            }
        }
        if (hideCount > 0) addDrop(event, mob, new ItemStack(Items.LEATHER, hideCount));
        if (boneCount > 0) addDrop(event, mob, new ItemStack(Items.BONE, boneCount));

        if (cleanHarvest) {
            damageKnifeIfUsed(hunter, true);
            hunter.displayClientMessage(Component.literal(
                    "Аккуратная разделка: добычи больше благодаря охотничьему ножу. Размер туши: "
                            + bodyTier + "/5.")
                    .withStyle(ChatFormatting.GREEN), true);
            if (mob.level() instanceof net.minecraft.server.level.ServerLevel level) {
                level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY() + 0.5D, mob.getZ(),
                        4, 0.22D, 0.18D, 0.22D, 0.04D);
            }
        }
    }

    /** Shared physical body tier used by instant fallback harvesting and field carcasses. */
    public static int bodyTierFor(Mob mob, JournalData.Species species) {
        int bodyTier = Math.max(1, Math.min(5, (species.threat() + 1) / 2));
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        if (group.contains("мелкий")
                || species.id().equals("prehistoricfauna:dryosaurus")
                || species.id().equals("prehistoricfauna:protoceratops")
                || species.id().equals("prehistoricfauna:psittacosaurus")) {
            bodyTier = Math.max(1, bodyTier - 1);
        }
        if (group.contains("крупное") || group.contains("крупный")
                || group.contains("стадо") || species.id().equals("alexsmobs:bison")) {
            bodyTier = Math.min(5, bodyTier + 1);
        }
        return Math.max(bodyTier, WildlifeBodyProfile.sizeTier(mob));
    }

    private static void damageKnifeIfUsed(ServerPlayer hunter, boolean cleanHarvest) {
        if (cleanHarvest) {
            hunter.getMainHandItem().hurtAndBreak(1, hunter,
                    player -> player.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        }
    }

    private static void addDrop(LivingDropsEvent event, Mob mob, ItemStack stack) {
        if (stack.isEmpty()) return;
        FoodPreservation.stampIfMissing(stack, mob.level().getGameTime());
        ItemEntity item = new ItemEntity(mob.level(), mob.getX(), mob.getY() + 0.25D, mob.getZ(), stack);
        item.setDefaultPickUpDelay();
        event.getDrops().add(item);
    }
}
