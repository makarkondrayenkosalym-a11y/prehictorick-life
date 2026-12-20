package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Compact field notebook with bestiary, quests, skills and a first-time guide. */
public final class FieldJournalScreen extends Screen {
    private static final int PANEL_WIDTH = 560;
    private static final int PANEL_HEIGHT = 270;
    private final JournalData.Snapshot snapshot;
    private Tab tab = Tab.BESTIARY;
    private int speciesPage;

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

        addRenderableWidget(Button.builder(Component.literal("◀"), b -> {
            speciesPage = Math.max(0, speciesPage - 1);
        }).bounds(left + 12, top + PANEL_HEIGHT - 27, 24, 18).build());
        addRenderableWidget(Button.builder(Component.literal("▶"), b -> {
            int pages = Math.max(1, (JournalData.species().size() + 7) / 8);
            speciesPage = Math.min(pages - 1, speciesPage + 1);
        }).bounds(left + 40, top + PANEL_HEIGHT - 27, 24, 18).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(left + PANEL_WIDTH - 82, top + PANEL_HEIGHT - 27, 70, 18).build());
    }

    private void selectTab(Tab next) {
        tab = next;
        speciesPage = 0;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int left = (this.width - PANEL_WIDTH) / 2;
        int top = (this.height - PANEL_HEIGHT) / 2;

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0171A19);
        graphics.fill(left + 2, top + 2, left + PANEL_WIDTH - 2, top + 3, 0xFFB99A68);
        graphics.drawString(font, "ПОЛЕВОЙ ЖУРНАЛ ИССЛЕДОВАТЕЛЯ",
                left + 14, top + 12, 0xFFE9DCC0, false);
        graphics.drawString(font, "Уровень " + snapshot.level()
                        + "  •  Опыт " + snapshot.xpProgress() + "/100"
                        + "  •  Изучено " + snapshot.discoveries() + "/" + snapshot.totalSpecies(),
                left + 14, top + 59, 0xFFB7C7B5, false);

        switch (tab) {
            case BESTIARY -> renderBestiary(graphics, left, top);
            case QUESTS -> renderQuests(graphics, left, top);
            case SKILLS -> renderSkills(graphics, left, top);
            case EXPEDITION -> renderExpedition(graphics, left, top);
            case SURVIVAL -> renderSurvival(graphics, left, top);
            case GUIDE -> renderGuide(graphics, left, top);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderBestiary(GuiGraphics graphics, int left, int top) {
        List<JournalData.Species> all = JournalData.species();
        int pageSize = 8;
        int pages = Math.max(1, (all.size() + pageSize - 1) / pageSize);
        speciesPage = Math.max(0, Math.min(speciesPage, pages - 1));
        int start = speciesPage * pageSize;

        graphics.drawString(font, "Виды открываются, когда ты замечаешь животное рядом с собой.",
                left + 14, top + 78, 0xFFCFD2C7, false);

        for (int i = 0; i < pageSize && start + i < all.size(); i++) {
            JournalData.Species species = all.get(start + i);
            boolean discovered = snapshot.discoveredIds().contains(species.id());
            int column = i / 4;
            int row = i % 4;
            int x = left + 14 + column * 204;
            int y = top + 101 + row * 37;

            graphics.fill(x, y - 3, x + 196, y + 31, 0x70464A43);
            if (discovered) {
                graphics.drawString(font, species.name() + "  •  " + species.group(),
                        x + 5, y, 0xFFE6D9B9, false);
                graphics.drawString(font, trim(species.habitat(), 31),
                        x + 5, y + 11, 0xFFB2C7A8, false);
                graphics.drawString(font, trim(species.behaviour(), 31),
                        x + 5, y + 22, 0xFFBFC0B9, false);
            } else {
                graphics.drawString(font, "Неизвестный вид №" + (start + i + 1),
                        x + 5, y, 0xFF9B9D98, false);
                graphics.drawString(font, "Среда: " + trim(species.habitat(), 27),
                        x + 5, y + 12, 0xFF858E82, false);
                graphics.drawString(font, "Найди животное, чтобы изучить его.",
                        x + 5, y + 23, 0xFF858E82, false);
            }
        }

        graphics.drawString(font, "Страница " + (speciesPage + 1) + "/" + pages
                        + "   •   " + snapshot.discoveries() + " открытий",
                left + 78, top + PANEL_HEIGHT - 22, 0xFFB7C7B5, false);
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
                left + 14, top + 80, 0xFFCFD2C7, false);
        for (int i = 0; i < quests.length; i++) {
            QuestView quest = quests[i];
            int y = top + 97 + i * 21;
            boolean done = snapshot.completedQuests().contains(quest.id());
            int progress = Math.min(quest.current(), quest.goal());
            graphics.drawString(font, (done ? "✓ " : "• ") + quest.title()
                            + "  " + progress + "/" + quest.goal() + "  +" + quest.reward() + " опыта",
                    left + 16, y, done ? 0xFF9CCB8D : 0xFFE0D7C4, false);
            graphics.fill(left + 18, y + 12, left + 402, y + 16, 0xFF303A34);
            int width = (int) (384.0D * Math.min(1.0D, (double) progress / quest.goal()));
            if (width > 0) graphics.fill(left + 18, y + 12, left + 18 + width, y + 16,
                    done ? 0xFF79AA70 : 0xFFB69A62);
        }
    }

    private void renderSkills(GuiGraphics graphics, int left, int top) {
        graphics.drawString(font, "Опыт растёт за реальные действия, а не за простое нажатие кнопки.",
                left + 14, top + 80, 0xFFCFD2C7, false);
        drawSkill(graphics, left + 18, top + 112, "Исследование", snapshot.researchLevel(),
                "Открытие новых видов и изучение мира");
        drawSkill(graphics, left + 18, top + 145, "Следопыт", snapshot.trackingLevel(),
                "Изучение следов и направлений движения");
        drawSkill(graphics, left + 18, top + 178, "Охотник", snapshot.huntingLevel(),
                "Охота и добыча животных");
        drawSkill(graphics, left + 18, top + 211, "Выживание", snapshot.survivalLevel(),
                "Время, проведённое в опасном мире");
        graphics.drawString(font, "Опыт: " + snapshot.totalExperience()
                        + "  •  Охотник: " + snapshot.huntingLevel()
                        + "  •  Виды: " + snapshot.discoveries()
                        + "  •  Следы: " + snapshot.tracksInspected()
                        + "  •  Охоты: " + snapshot.hunts(),
                left + 18, top + 231, 0xFFB7C7B5, false);
        graphics.drawString(font, "Угроза 5–6: уровень 3, 5 видов, 3 следа, 3 охоты + костяное копьё.",
                left + 18, top + 244, 0xFFB7C7B5, false);
        graphics.drawString(font, "Угроза 7–8: уровень 6, 10 видов, 8 следов, 6 охот; апекс 9–10: уровень 11 и 15/12/10 + усиленное копьё.",
                left + 18, top + 257, 0xFFB7C7B5, false);
    }

    private void drawSkill(GuiGraphics graphics, int x, int y, String name, int level, String detail) {
        graphics.fill(x, y - 3, x + 390, y + 27, 0x70464A43);
        graphics.drawString(font, name + "  •  уровень " + level, x + 6, y, 0xFFE6D9B9, false);
        graphics.drawString(font, detail, x + 6, y + 12, 0xFFBFC0B9, false);
    }

    private void renderExpedition(GuiGraphics graphics, int left, int top) {
        ExpeditionData.Snapshot expedition = snapshot.expedition();
        graphics.drawString(font, "ОБЩАЯ ЭКСПЕДИЦИЯ СЕРВЕРА",
                left + 14, top + 80, 0xFFE9DCC0, false);
        graphics.drawString(font, "Общие цели выполняются всеми игроками. Награда сохраняется даже для вышедших участников.",
                left + 14, top + 94, 0xFFCFD2C7, false);
        graphics.drawString(font, "Участников экспедиции: " + expedition.participants(),
                left + 14, top + 107, 0xFFB7C7B5, false);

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
            graphics.drawString(font, (done ? "✓ " : "• ") + quest.title()
                            + "  " + progress + "/" + quest.goal() + "  +" + quest.reward() + " опыта",
                    left + 16, y, done ? 0xFF9CCB8D : 0xFFE0D7C4, false);
            graphics.drawString(font, quest.description(), left + 24, y + 11, 0xFFBFC0B9, false);
            graphics.fill(left + 24, y + 17, left + PANEL_WIDTH - 22, y + 20, 0xFF303A34);
            int width = (int) ((PANEL_WIDTH - 46) * Math.min(1.0D, (double) progress / quest.goal()));
            if (width > 0) graphics.fill(left + 24, y + 17, left + 24 + width, y + 20,
                    done ? 0xFF79AA70 : 0xFFB69A62);
        }
    }

    private void renderSurvival(GuiGraphics graphics, int left, int top) {
        graphics.drawString(font, "СОСТОЯНИЕ ЭКСПЕДИЦИИ",
                left + 16, top + 80, 0xFFE9DCC0, false);
        drawNeedBar(graphics, left + 20, top + 111, "Вода", snapshot.hydration(),
                snapshot.hydration() > 25 ? 0xFF4A9BC5 : 0xFFC65D4D);
        drawNeedBar(graphics, left + 20, top + 151, "Силы", snapshot.stamina(),
                snapshot.stamina() > 25 ? 0xFF78AD69 : 0xFFC69B4D);
        int temp = snapshot.bodyTemperature();
        int tempColor = temp < 20 || temp > 82 ? 0xFFC65D4D : 0xFFB88C52;
        drawNeedBar(graphics, left + 20, top + 191, "Температура", temp, tempColor);

        graphics.drawString(font, "Температура тела: " + tempState(temp),
                left + 20, top + 220, 0xFFCFD2C7, false);
        graphics.drawString(font, "Бинт останавливает кровотечение, шина лечит растяжение.",
                left + 20, top + 234, 0xFFBFC0B9, false);
        graphics.drawString(font, "Коптите мясо на костре или в коптильне, чтобы сохранить добычу.",
                left + 20, top + 247, 0xFFBFC0B9, false);
    }

    private void drawNeedBar(GuiGraphics graphics, int x, int y, String label, int value, int color) {
        graphics.drawString(font, label, x, y, 0xFFE6D9B9, false);
        int barX = x + 118;
        graphics.fill(barX, y + 2, barX + 250, y + 11, 0xFF303A34);
        int width = 250 * value / 100;
        if (width > 0) graphics.fill(barX, y + 2, barX + width, y + 11, color);
        graphics.drawString(font, value + "%", barX + 260, y, 0xFFCFD2C7, false);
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
                "",
                "J — открыть этот полевой журнал.",
                "Подойди к животному и держи его в поле зрения: запись откроется автоматически.",
                "Shift + ПКМ по отпечатку — определить вид, возраст и направление движения.",
                "Задания выдаются за исследования, охоту, следы и выживание.",
                "Опыт повышает общий уровень и четыре направления навыков.",
                "Вода: пей из фляги. Присядь и нажми флягой по источнику воды, чтобы наполнить её.",
                "Кожаная броня защищает от жары и холода. Укрытие помогает стабилизировать температуру.",
                "Бинт останавливает кровотечение, шина лечит растяжение.",
                "Сырое и приготовленное мясо портится в инвентаре. Копчёное хранится долго.",
                "Ловушка ловит только небольших травоядных. Усиленное копьё нужно для опасной добычи.",
                "Охота на крупных существ требует изучения видов, следов, опыта и прошлых охот.",
                "",
                "Сборка: Prehistoric Fauna, Unearthed Journey, Alex's Mobs,",
                "Terralith, Tectonic, Swampier Swamps и сам Prehistoric Survival.",
                "",
                "В мультиплеере прогресс и открытия сохраняются отдельно у каждого игрока."
        };
        for (int i = 0; i < lines.length; i++) {
            graphics.drawString(font, lines[i], left + 16, top + 82 + i * 13,
                    i == 0 ? 0xFFE9DCC0 : 0xFFCFD2C7, false);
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
