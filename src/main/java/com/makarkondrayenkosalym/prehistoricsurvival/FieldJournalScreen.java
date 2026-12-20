package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

/** Compact field notebook with bestiary, quests, skills and a first-time guide. */
public final class FieldJournalScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 270;
    private final JournalData.Snapshot snapshot;
    private Tab tab = Tab.BESTIARY;
    private int speciesPage;
    private Button previousPageButton;
    private Button nextPageButton;
    private JournalData.Species selectedSpecies;
    private LivingEntity previewEntity;
    private long detailOpenedAt;

    private enum Tab {
        BESTIARY, QUESTS, SKILLS, EXPEDITION, SURVIVAL, GUIDE
    }

    public FieldJournalScreen(JournalData.Snapshot snapshot) {
        super(Component.literal("Полевой журнал"));
        this.snapshot = snapshot;
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;
        int tabY = top + 34;
        addRenderableWidget(Button.builder(Component.literal("Бестиарий"), b -> selectTab(Tab.BESTIARY))
                .bounds(left + 10, tabY, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Задания"), b -> selectTab(Tab.QUESTS))
                .bounds(left + 100, tabY, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Навыки"), b -> selectTab(Tab.SKILLS))
                .bounds(left + 190, tabY, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Экспедиция"), b -> selectTab(Tab.EXPEDITION))
                .bounds(left + 280, tabY, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Выживание"), b -> selectTab(Tab.SURVIVAL))
                .bounds(left + 370, tabY, 84, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Справка"), b -> selectTab(Tab.GUIDE))
                .bounds(left + 460, tabY, 84, 20).build());

        previousPageButton = addRenderableWidget(Button.builder(Component.literal("◀"), b -> {
            speciesPage = Math.max(0, speciesPage - 1);
        }).bounds(left + 12, top + PANEL_HEIGHT - 27, 24, 18).build());
        nextPageButton = addRenderableWidget(Button.builder(Component.literal("▶"), b -> {
            int pages = Math.max(1, (JournalData.species().size() + 7) / 8);
            speciesPage = Math.min(pages - 1, speciesPage + 1);
        }).bounds(left + 40, top + PANEL_HEIGHT - 27, 24, 18).build());
        updatePageButtonVisibility();
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(left + PANEL_WIDTH - 82, top + PANEL_HEIGHT - 27, 70, 18).build());
    }

    private void selectTab(Tab next) {
        tab = next;
        speciesPage = 0;
        selectedSpecies = null;
        previewEntity = null;
        updatePageButtonVisibility();
    }

    private void openSpecies(JournalData.Species species) {
        selectedSpecies = species;
        detailOpenedAt = System.currentTimeMillis();
        previewEntity = null;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        ResourceLocation id = ResourceLocation.tryParse(species.id());
        if (id == null) return;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(id);
        if (type == null) return;
        Entity entity = type.create(minecraft.level);
        if (entity instanceof LivingEntity living) {
            if (living instanceof Mob mob) {
                mob.setNoAi(true);
                mob.setSilent(true);
            }
            previewEntity = living;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int left = (this.width - PANEL_WIDTH) / 2;
            int top = (this.height - PANEL_HEIGHT) / 2;
            if (selectedSpecies != null) {
                if (mouseX >= left + 14 && mouseX <= left + 210
                        && mouseY >= top + 76 && mouseY <= top + 101) {
                    selectedSpecies = null;
                    previewEntity = null;
                    return true;
                }
            } else if (tab == Tab.BESTIARY) {
                List<JournalData.Species> all = JournalData.species();
                int start = speciesPage * 8;
                for (int i = 0; i < 8 && start + i < all.size(); i++) {
                    JournalData.Species species = all.get(start + i);
                    if (!snapshot.discoveredIds().contains(species.id())) continue;
                    int column = i / 4;
                    int row = i % 4;
                    int x = left + 14 + column * 204;
                    int y = top + 101 + row * 37;
                    if (mouseX >= x && mouseX <= x + 196
                            && mouseY >= y - 3 && mouseY <= y + 31) {
                        openSpecies(species);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void updatePageButtonVisibility() {
        boolean visible = tab == Tab.BESTIARY;
        if (previousPageButton != null) previousPageButton.visible = visible;
        if (nextPageButton != null) nextPageButton.visible = visible;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        // Leather cover, parchment pages and a narrow bound spine.
        graphics.fill(left - 5, top - 5, left + PANEL_WIDTH + 5, top + PANEL_HEIGHT + 5, 0xA0000000);
        graphics.fill(left - 3, top - 3, left + PANEL_WIDTH + 3, top + PANEL_HEIGHT + 3, 0xFF352217);
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xFF6D482B);
        graphics.fill(left + 7, top + 5, left + PANEL_WIDTH - 7, top + PANEL_HEIGHT - 5, 0xFFB88C58);
        graphics.fill(left + 11, top + 7, left + PANEL_WIDTH - 11, top + PANEL_HEIGHT - 7, 0xFFE7D6B2);
        graphics.fill(left + PANEL_WIDTH / 2 - 3, top + 8,
                left + PANEL_WIDTH / 2 + 3, top + PANEL_HEIGHT - 9, 0xFFB18A5D);
        graphics.fill(left + PANEL_WIDTH / 2 - 1, top + 8,
                left + PANEL_WIDTH / 2 + 1, top + PANEL_HEIGHT - 9, 0xFFD8C39C);
        // Faint ruled lines make the inner sheets read like a field notebook.
        for (int lineY = top + 72; lineY < top + PANEL_HEIGHT - 31; lineY += 16) {
            graphics.fill(left + 16, lineY, left + PANEL_WIDTH / 2 - 8, lineY + 1, 0x35A58C68);
            graphics.fill(left + PANEL_WIDTH / 2 + 8, lineY, left + PANEL_WIDTH - 16, lineY + 1, 0x35A58C68);
        }
        graphics.fill(left + 15, top + 8, left + PANEL_WIDTH - 15, top + 28, 0xFFCFB98F);
        graphics.drawString(font, "ПОЛЕВОЙ ДНЕВНИК • ЭКСПЕДИЦИОННЫЙ БЕСТИАРИЙ",
                left + 19, top + 12, 0xFF49321F, false);
        graphics.drawString(font, "Уровень " + snapshot.level()
                        + "  •  Опыт " + snapshot.xpProgress() + "/100"
                        + "  •  Изучено " + snapshot.discoveries() + "/" + snapshot.totalSpecies(),
                left + 19, top + 59, 0xFF60452C, false);

        switch (tab) {
            case BESTIARY -> renderBestiary(graphics, left, top, mouseX, mouseY);
            case QUESTS -> renderQuests(graphics, left, top);
            case SKILLS -> renderSkills(graphics, left, top);
            case EXPEDITION -> renderExpedition(graphics, left, top);
            case SURVIVAL -> renderSurvival(graphics, left, top);
            case GUIDE -> renderGuide(graphics, left, top);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderBestiary(GuiGraphics graphics, int left, int top,
                                int mouseX, int mouseY) {
        if (selectedSpecies != null) {
            renderSpeciesDetail(graphics, left, top, mouseX, mouseY);
            return;
        }
        List<JournalData.Species> all = JournalData.species();
        int pageSize = 8;
        int pages = Math.max(1, (all.size() + pageSize - 1) / pageSize);
        speciesPage = Math.max(0, Math.min(speciesPage, pages - 1));
        int start = speciesPage * pageSize;

        graphics.drawString(font, "Клавиша G не нужна: наведи прицел на незнакомое животное и смотри около 3 секунд.",
                left + 14, top + 78, 0xFF624E36, false);
        graphics.drawString(font, "Полоса появится под прицелом; J открывает журнал. Нужен прямой обзор.",
                left + 14, top + 90, 0xFF806744, false);

        for (int i = 0; i < pageSize && start + i < all.size(); i++) {
            JournalData.Species species = all.get(start + i);
            boolean discovered = snapshot.discoveredIds().contains(species.id());
            int column = i / 4;
            int row = i % 4;
            int x = left + 14 + column * 204;
            int y = top + 101 + row * 37;

            graphics.fill(x, y - 3, x + 196, y + 31, discovered ? 0xFFE8D9B6 : 0xFFD9C9A6);
            graphics.fill(x, y - 3, x + 3, y + 31, discovered ? 0xFF526E45 : 0xFF8A765A);
            if (discovered && mouseX >= x && mouseX <= x + 196
                    && mouseY >= y - 3 && mouseY <= y + 31) {
                graphics.fill(x + 3, y - 3, x + 196, y + 31, 0x337F9B65);
            }
            if (discovered) {
                graphics.drawString(font, species.name() + "  •  " + species.group(),
                        x + 5, y, 0xFF4A3624, false);
                graphics.drawString(font, trim(species.habitat(), 31),
                        x + 5, y + 11, 0xFF68583F, false);
                graphics.drawString(font, trim(species.behaviour(), 31),
                        x + 5, y + 22, 0xFF75664E, false);
            } else {
                graphics.drawString(font, "Неизвестный вид №" + (start + i + 1),
                        x + 5, y, 0xFF55452F, false);
                graphics.drawString(font, "Среда: " + trim(species.habitat(), 27),
                        x + 5, y + 12, 0xFF66543B, false);
                graphics.drawString(font, "Найди животное, чтобы изучить его.",
                        x + 5, y + 23, 0xFF66543B, false);
            }
        }

        graphics.drawString(font, "Страница " + (speciesPage + 1) + "/" + pages
                        + "   •   " + snapshot.discoveries() + " открытий",
                left + 78, top + PANEL_HEIGHT - 22, 0xFF5C452C, false);
    }

    private void renderSpeciesDetail(GuiGraphics graphics, int left, int top,
                                     int mouseX, int mouseY) {
        int panelTop = top + 77;
        int panelBottom = top + PANEL_HEIGHT - 18;
        graphics.fill(left + 12, panelTop, left + PANEL_WIDTH - 12, panelBottom, 0xFF4A3423);
        graphics.fill(left + 15, panelTop + 3, left + PANEL_WIDTH - 15, panelBottom - 3, 0xFFF0E1BF);
        double elapsed = Math.max(0L, System.currentTimeMillis() - detailOpenedAt);
        double progress = Math.min(1.0D, elapsed / 220.0D);
        double eased = 1.0D - (1.0D - progress) * (1.0D - progress);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0D, (1.0D - eased) * 10.0D, 0.0D);

        graphics.drawString(font, "← НАЗАД К БЕСТИАРИЮ",
                left + 23, top + 82, 0xFF5C452C, false);
        graphics.fill(left + 24, top + 102, left + 169, top + 245, 0xFFD7C39B);
        graphics.fill(left + 26, top + 104, left + 167, top + 243, 0xFFBDA47B);
        if (previewEntity != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    left + 27, top + 103, left + 167, top + 244,
                    54, (float) mouseY, (float) mouseX, previewEntity);
        } else {
            graphics.drawCenteredString(font, "Модель недоступна",
                    left + 97, top + 170, 0xFF66543B);
        }

        JournalData.Species species = selectedSpecies;
        int textX = left + 184;
        int textY = top + 103;
        graphics.drawString(font, trim(species.name(), 42), textX, textY,
                0xFF352719, false);
        graphics.drawString(font, trim(species.group(), 46), textX, textY + 16,
                0xFF665035, false);
        graphics.drawString(font, "Среда: " + trim(species.habitat(), 43),
                textX, textY + 32, 0xFF58462F, false);
        graphics.drawString(font, trim(species.behaviour(), 49),
                textX, textY + 47, 0xFF58462F, false);
        graphics.drawString(font, "Опасность: " + species.threat() + "/10",
                textX, textY + 68, 0xFF713D2F, false);
        for (int i = 0; i < 10; i++) {
            int x = textX + 102 + i * 10;
            graphics.fill(x, textY + 69, x + 8, textY + 77,
                    i < species.threat() ? 0xFFAA5941 : 0xFFBDB39D);
        }
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        String harvest = group.contains("рыба")
                ? "Добыча: примерно 1–2 рыбы за улов."
                : "Добыча: примерно " + estimatedMeatYield(species) + " порций мяса.";
        graphics.drawString(font, harvest, textX, textY + 89, 0xFF3F5D39, false);
        graphics.drawString(font, group.contains("рыба")
                        ? "Пища: рыба; безопаснее ловить с берега."
                        : "Пища: 5 ед. сытости за порцию сырой дичи.",
                textX, textY + 103, 0xFF3F5D39, false);
        graphics.drawString(font, "Польза: " + usefulness(species),
                textX, textY + 117, 0xFF58462F, false);
        graphics.drawString(font, "Открытие сохранено в твоём личном журнале.",
                textX, textY + 132, 0xFF806744, false);
        graphics.pose().popPose();
    }

    private static String estimatedMeatYield(JournalData.Species species) {
        int tier = Math.max(1, Math.min(5, (species.threat() + 1) / 2));
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        if (group.contains("мелкий") || species.id().equals("prehistoricfauna:dryosaurus")
                || species.id().equals("prehistoricfauna:protoceratops")
                || species.id().equals("prehistoricfauna:psittacosaurus")) {
            tier = Math.max(1, tier - 1);
        }
        if (group.contains("крупное") || group.contains("крупный")
                || group.contains("стадо") || species.id().equals("alexsmobs:bison")) {
            tier = Math.min(5, tier + 1);
        }
        return tier + "–" + (tier + 1);
    }

    private static String usefulness(JournalData.Species species) {
        String group = species.group().toLowerCase(java.util.Locale.ROOT);
        if (group.contains("рыба")) return "источник рыбы и водных ресурсов";
        if (group.contains("травояд") || group.contains("стадо")
                || group.contains("птица") || group.contains("животное")) {
            return "мясо, кожа и кости для снаряжения";
        }
        return species.threat() >= 5
                ? "опасный трофей; охота требует подготовки"
                : "полевая добыча и материалы для лагеря";
    }

    private void renderQuests(GuiGraphics graphics, int left, int top) {
        QuestView[] quests = {
                new QuestView("first_observation", "Первое наблюдение",
                        "Заметь любое животное из бестиария.", snapshot.discoveries(), 1, 25),
                new QuestView("five_species", "Каталог исследователя",
                        "Открой пять разных видов.", snapshot.discoveries(), 5, 60),
                new QuestView("first_hunt", "Первый трофей",
                        "Добудь одно животное из каталога.", snapshot.hunts(), 1, 35),
                new QuestView("seasoned_hunter", "Опытный охотник",
                        "Заверши пять успешных охот.", snapshot.hunts(), 5, 90),
                new QuestView("veteran_hunter", "Ветеран охоты",
                        "Заверши двенадцать успешных охот.", snapshot.hunts(), 12, 180),
                new QuestView("three_tracks", "Следопыт",
                        "Исследуй три отпечатка следов.", snapshot.tracksInspected(), 3, 40),
                new QuestView("one_day", "Первые сутки в дикой природе",
                        "Проведи один игровой день в мире.", (int) Math.min(24_000L, snapshot.survivalTicks()),
                        24_000, 50)
        };

        graphics.drawString(font, "Задания выполняются автоматически. Прогресс общий для каждого игрока.",
                left + 14, top + 80, 0xFF624E36, false);
        for (int i = 0; i < quests.length; i++) {
            QuestView quest = quests[i];
            int y = top + 97 + i * 21;
            boolean done = snapshot.completedQuests().contains(quest.id());
            int progress = Math.min(quest.current(), quest.goal());
            graphics.fill(left + 12, y - 3, left + PANEL_WIDTH - 18, y + 18,
                    done ? 0x4D6F8F56 : 0x337B6546);
            graphics.drawString(font, (done ? "✓ " : "• ") + quest.title()
                            + "  " + progress + "/" + quest.goal() + "  +" + quest.reward() + " опыта",
                    left + 16, y, done ? 0xFF365B35 : 0xFF49321F, false);
            graphics.fill(left + 18, y + 12, left + 402, y + 16, 0xFF303A34);
            int width = (int) (384.0D * Math.min(1.0D, (double) progress / quest.goal()));
            if (width > 0) graphics.fill(left + 18, y + 12, left + 18 + width, y + 16,
                    done ? 0xFF79AA70 : 0xFFB69A62);
        }
    }

    private void renderSkills(GuiGraphics graphics, int left, int top) {
        graphics.drawString(font, "Навыки улучшаются действиями. Уровень и опыт сохраняются за игроком.",
                left + 14, top + 80, 0xFF624E36, false);
        drawSkill(graphics, left + 18, top + 103, "Исследователь", snapshot.researchLevel(),
                snapshot.researchXpProgress(), "Замечает животных дальше: +1 блок за каждые 2 уровня.");
        drawSkill(graphics, left + 18, top + 133, "Следопыт", snapshot.trackingLevel(),
                snapshot.trackingXpProgress(), "Может изучать следы с большего расстояния.");
        drawSkill(graphics, left + 18, top + 163, "Охотник", snapshot.huntingLevel(),
                snapshot.huntingXpProgress(), "Каждые 3 уровня дают +1 единицу добычи.");
        drawSkill(graphics, left + 18, top + 193, "Выживальщик", snapshot.survivalLevel(),
                snapshot.survivalXpProgress(), "Каждый уровень после первого снижает расход воды и сил.");
        graphics.drawString(font, "Допуск: крупная добыча — охотник ур.3 + костяное; опасная — ур.6 + усиленное; апекс — ур.11.",
                left + 18, top + 228, 0xFF806744, false);
    }

    private void drawSkill(GuiGraphics graphics, int x, int y, String name, int level,
                           int xpProgress, String effect) {
        graphics.fill(x, y - 2, x + 390, y + 29, 0xD6D7C39F);
        graphics.fill(x, y - 2, x + 3, y + 29, 0xFF98744B);
        graphics.drawString(font, name + "  •  уровень " + level
                + "  •  опыт " + xpProgress + "/100", x + 6, y, 0xFF4A3624, false);
        graphics.drawString(font, effect, x + 6, y + 11, 0xFF6B583D, false);
        graphics.fill(x + 6, y + 23, x + 376, y + 27, 0xFF303A34);
        int width = 370 * Math.max(0, Math.min(100, xpProgress)) / 100;
        if (width > 0) graphics.fill(x + 6, y + 23, x + 6 + width, y + 27, 0xFFB69A62);
    }

    private void renderExpedition(GuiGraphics graphics, int left, int top) {
        ExpeditionData.Snapshot expedition = snapshot.expedition();
        graphics.drawString(font, "ОБЩАЯ ЭКСПЕДИЦИЯ СЕРВЕРА",
                left + 14, top + 80, 0xFF49321F, false);
        graphics.drawString(font, "Цели общие для сервера; награды ждут участника до следующего входа.",
                left + 14, top + 94, 0xFF49321F, false);
        graphics.drawString(font, "Участников экспедиции: " + expedition.participants(),
                left + 14, top + 107, 0xFF806744, false);

        TeamQuestView[] quests = {
                new TeamQuestView("team_discovery", "Общая разведка",
                        expedition.discoveries(), 10, 45, "Открыть 10 разных видов всей группой"),
                new TeamQuestView("team_hunting", "Совместная охота",
                        expedition.hunts(), 5, 60, "Вместе добыть 5 существ из бестиария"),
                new TeamQuestView("team_tracking", "Следы экспедиции",
                        expedition.trackInspections(), 10, 45, "Изучить 10 следов всем сервером"),
                new TeamQuestView("team_survival", "Пять player-дней",
                        (int) Math.min(120_000L, expedition.playerTicks()), 120_000, 75,
                        "Набрать пять игровых дней суммарно всеми участниками")
        };

        for (int i = 0; i < quests.length; i++) {
            TeamQuestView quest = quests[i];
            int y = top + 126 + i * 28;
            boolean done = expedition.completedQuests().contains(quest.id());
            int progress = Math.min(quest.current(), quest.goal());
            graphics.fill(left + 12, y - 3, left + PANEL_WIDTH - 18, y + 18,
                    done ? 0x4D6F8F56 : 0x337B6546);
            graphics.drawString(font, (done ? "✓ " : "• ") + quest.title()
                            + "  " + progress + "/" + quest.goal() + "  +" + quest.reward() + " опыта",
                    left + 16, y, done ? 0xFF365B35 : 0xFF49321F, false);
            graphics.drawString(font, quest.description(), left + 24, y + 11, 0xFF665139, false);
            graphics.fill(left + 24, y + 17, left + PANEL_WIDTH - 22, y + 20, 0xFF303A34);
            int width = (int) ((PANEL_WIDTH - 46) * Math.min(1.0D, (double) progress / quest.goal()));
            if (width > 0) graphics.fill(left + 24, y + 17, left + 24 + width, y + 20,
                    done ? 0xFF79AA70 : 0xFFB69A62);
        }
    }

    private void renderSurvival(GuiGraphics graphics, int left, int top) {
        graphics.drawString(font, "СОСТОЯНИЕ ЭКСПЕДИЦИИ",
                left + 16, top + 80, 0xFF49321F, false);
        drawNeedBar(graphics, left + 20, top + 111, "Вода", snapshot.hydration(),
                snapshot.hydration() > 25 ? 0xFF4A9BC5 : 0xFFC65D4D);
        drawNeedBar(graphics, left + 20, top + 151, "Силы", snapshot.stamina(),
                snapshot.stamina() > 25 ? 0xFF78AD69 : 0xFFC69B4D);
        int temp = snapshot.bodyTemperature();
        int tempColor = temp < 20 || temp > 82 ? 0xFFC65D4D : 0xFFB88C52;
        drawNeedBar(graphics, left + 20, top + 191, "Температура", temp, tempColor);

        graphics.drawString(font, "Температура тела: " + tempState(temp),
                left + 20, top + 220, 0xFF624E36, false);
        graphics.drawString(font, "Бинт останавливает кровотечение, шина лечит растяжение.",
                left + 20, top + 234, 0xFF796347, false);
        graphics.drawString(font, "Фильтр в левой руке очищает болотную воду при наполнении фляги.",
                left + 20, top + 247, 0xFF796347, false);
    }

    private void drawNeedBar(GuiGraphics graphics, int x, int y, String label, int value, int color) {
        graphics.drawString(font, label, x, y, 0xFF49321F, false);
        int barX = x + 118;
        graphics.fill(barX - 1, y + 1, barX + 251, y + 12, 0xFF594A36);
        graphics.fill(barX, y + 2, barX + 250, y + 11, 0xFF343C35);
        int width = 250 * value / 100;
        if (width > 0) graphics.fill(barX, y + 2, barX + width, y + 11, color);
        graphics.drawString(font, value + "%", barX + 260, y, 0xFF49321F, false);
    }

    private static String tempState(int value) {
        if (value <= 10) return "опасное переохлаждение";
        if (value <= 20) return "холодно";
        if (value >= 92) return "опасный перегрев";
        if (value >= 82) return "слишком жарко";
        return "комфортно";
    }

    private void renderGuide(GuiGraphics graphics, int left, int top) {
        String[] lines = {
                "PREHISTORIC SURVIVAL — ПАМЯТКА ЭКСПЕДИЦИИ",
                "J — открыть журнал. Подойди к животному и изучи его взглядом.",
                "Открытая запись сохраняется у игрока, даже после смерти.",
                "Shift + ПКМ по следу — вид, свежесть и направление движения.",
                "Задания и навыки растут за исследования, охоту, следы и выживание.",
                "Фляга: присядь и ПКМ по источнику воды, чтобы наполнить 3 порции.",
                "Фильтр во второй руке очистит болотную воду при наполнении фляги.",
                "Грязную воду можно также прокипятить у горящего костра.",
                "Бинт останавливает кровотечение; шина лечит растяжение.",
                "Сырое мясо портится. Копчёное мясо не портится в походе.",
                "Ловушка ловит небольших травоядных; для опасной добычи нужен допуск.",
                "Крупная охота требует открытий, изученных следов, опыта и подходящего копья."
        };
        for (int i = 0; i < lines.length; i++) {
            graphics.drawString(font, lines[i], left + 16, top + 82 + i * 13,
                    i == 0 ? 0xFF49321F : 0xFF624E36, false);
        }
    }

    private static String trim(String value, int maxChars) {
        if (value.length() <= maxChars) return value;
        return value.substring(0, Math.max(0, maxChars - 1)) + "…";
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private record QuestView(String id, String title, String description,
                             int current, int goal, int reward) {
    }

    private record TeamQuestView(String id, String title, int current, int goal,
                                 int reward, String description) {
    }
}
