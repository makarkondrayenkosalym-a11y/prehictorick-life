package com.makarkondrayenkosalym.prehistoricsurvival;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Compact field notebook with bestiary, quests, skills and a first-time guide. */
public final class FieldJournalScreen extends Screen {
    private static final int PANEL_WIDTH = 640;
    private static final int PANEL_HEIGHT = 300;
    private final JournalData.Snapshot snapshot;
    private Tab tab = Tab.BESTIARY;
    private int speciesPage;
    private int guidePage;
    private int biomePage;
    private String selectedWaypointBiomeId = "";
    private Button previousPageButton;
    private Button nextPageButton;
    private Button[] tabButtons = new Button[0];
    private EditBox speciesSearchBox;
    private JournalData.Species selectedSpecies;
    private LivingEntity previewEntity;
    private long detailOpenedAt;

    private enum Tab {
        BESTIARY, QUESTS, SKILLS, EXPEDITION, SURVIVAL, GUIDE, BIOMES
    }

    private static final int GUIDE_LINES_PER_PAGE = 5;
    private static final String[] GUIDE_LINES = {
            "ПРОХОЖДЕНИЕ: 1. ПЕРВЫЕ ДНИ",
            "Начни с кремнёвых камешков и сухих веток: подбирай их с земли в лесах и на равнинах.",
            "Соедини 2 кремнёвых камешка — получишь осколок. Осколок + ветки создают кремнёвый топор.",
            "Руби топором нижнее бревно натурального дерева: весь связанный ствол упадёт, кора выпадет с брёвен.",
            "J открывает журнал; H показывает или скрывает полосы воды, сил и температуры.",
            "2. КАМЕННЫЕ ИНСТРУМЕНТЫ",
            "Собери 3 коры и сделай верёвку. Она нужна для кремнёвой кирки и большинства ранних построек.",
            "Кремнёвая кирка медленно добывает каменные сколы. 4 скола + подходящий инструмент дают заготовку головы.",
            "Переплавь булыжник в печи: для каменных инструментов нужен именно камень, а не булыжник.",
            "Каменные инструменты быстрее и прочнее кремнёвых. Не выбрасывай старые: ими удобно делать заготовки.",
            "3. ОГОНЬ И НОЧЛЕГ",
            "Основа костра: 3 бревна, 3 сухие ветки и верёвка из коры. Сначала поставь основу на землю.",
            "ПКМ по основе с кремнём или кремнёвым осколком: предмет расходуется, шанс розжига каждой попытки — 20%.",
            "Костёр готовит еду и согревает. Под открытым дождём топливо сгорает быстрее; крыша защищает огонь.",
            "Походный спальник занимает 2 блока в длину и задаёт точку возрождения. Оставь место с обоих концов.",
            "4. ВОДА И ЗАПАСЫ ЕДЫ",
            "Фляга хранит 3 порции. Дождевая вода чистая; болотную воду очищай фильтром в левой руке при наборе.",
            "Дождесборник ставь под открытым небом: он набирает воду только во время дождя.",
            "Сушилка принимает сырое мясо и фрукты. ПКМ кладёт одну порцию, Shift + ПКМ — несколько.",
            "Сушилка должна быть под крышей. Коптильня готовит мясо быстрее печи, а копчёные припасы портятся медленнее.",
            "5. ИССЛЕДОВАНИЕ И ОХОТА",
            "Удерживай прицел на незнакомом животном около 3 секунд: шкала изучения заполнится и откроет запись.",
            "Следы не всегда сразу называют хищника. Сопоставляй размер, направление и окружение; слушай звуки рядом.",
            "Начни с костяного копья. Для опасной добычи нужны охотничий опыт, изученные виды, следы и улучшенное оружие.",
            "Трофей выпадает после успешной охоты на существо из каталога. Журнал показывает угрозу и полезные сведения.",
            "6. ЛЕЧЕНИЕ И ЛАГЕРЬ",
            "Бинт останавливает кровотечение; шина лечит растяжение; травяные лекарства помогают при болезнях.",
            "Мокрая одежда быстрее тратит выносливость и усиливает холод. Суши её у костра или на сушилке.",
            "Пугало защищает лагерь от мелких хищников в радиусе 10 блоков, но не остановит крупных охотников.",
            "Костяные колья ранят игроков, монстров и опасную фауну. Ставь их в проходах вокруг лагеря.",
            "7. УКРЕПИ БАЗУ",
            "Кремнёвый осколок + 2 сухие ветки создают 4 заострённых кола — основу палисадной стены.",
            "Палисадная стена — прочная преграда. Соедини несколько стен, чтобы закрыть подходы к лагерю.",
            "Палисадные ворота открываются и закрываются ПКМ. Ворота требуют железных листов и уже готовых стен.",
            "Доска полевого справочника открывает журнал по ПКМ — удобно держать её в основном лагере.",
            "8. КАМЕНЬ И ЖЕЛЕЗО",
            "Каменная коптильня — улучшение лагерной кухни. Используй её для всех рецептов копчения.",
            "Железная станция открывает позднее снаряжение: железные листы нужны для капкана, мачете и копий.",
            "Железный капкан ранит и замедляет крупную добычу. Забирай его каменной киркой или инструментом лучше.",
            "Полевое копьё — позднее улучшение с большой дистанцией удара. Держи правильную дистанцию и не спеши.",
            "9. ДАЛЬНЯЯ ЭКСПЕДИЦИЯ",
            "Экспедиционный паёк делается из копчёного мяса и сушёных фруктов/овощей. Он надолго сохраняет запас еды.",
            "Кемпинговый тайник замедляет порчу мяса. Не носи всё сырым: суши, копти и раскладывай припасы.",
            "Для апекс-хищников готовь оружие, лечение, воду, еду и план отхода. Один трофей не стоит всей экспедиции.",
            "Совет: изучи тропы и поведение зверя заранее. В мезозое выживает не самый сильный, а подготовленный.",
            "10. ЖЁСТКОЕ ВЫЖИВАНИЕ",
            "Вода уходит быстрее, особенно при беге, жаре и болезни. Держи флягу полной и отмечай чистые источники.",
            "Сырая еда портится быстрее. Рыбу готовь сразу, мясо суши или копти, а запас держи в тайнике.",
            "Укус крупного хищника очень опасен: бинтуй кровотечение сразу. Долгая рана может воспалиться.",
            "Болото и джунгли опасны не только зверями: не пей сырую воду и очищай её до наполнения фляги.",
            "Ночью шум привлекает охотников. Не руби и не строй без нужды, закрывай лагерь палисадом и оставляй путь отхода.",
            "В воде хищник быстрее замечает плывущего игрока. Пересекай реку в узком месте и заранее осматривай берега.",
            "11. АРХЕОЛОГИЯ",
            "Сделай полевой мастерок из кремнёвого осколка, сухой ветки и коры. ПКМ по пласту ископаемых даёт фрагменты и редкие зубы.",
            "Пласты ископаемых ищи под землёй на разных глубинах; янтарные жилы встречаются реже и обычно глубже.",
            "На поверхности иногда появляются древние руины. ПКМ по надписи заносит место в личный и общий журнал экспедиции.",
            "На костяном верстаке восстанови образец: 4 фрагмента ископаемых + 1 янтарь + 1 бумага. Это цель для палеонтолога.",
            "12. ПОЛЕВАЯ КАРТОГРАФИЯ",
            "Создай полевой маркер из сухих веток, пера и верёвки из коры. ПКМ по установленному маркеру один раз отмечает текущий биом.",
            "Общий журнал считает уникальные биомы всего сервера; для финала Архива Затерянного мира нужно отметить 15 разных биомов.",
            "13. ЗАПАХ И МАСКИРОВКА",
            "Сырое мясо в инвентаре, кровь и бег усиливают запах. Хищники могут учуять его и начать преследование даже без прямой видимости.",
            "Присядь, чтобы двигаться тише и слабее пахнуть. Дождь смывает часть запаха, а вода полностью сбивает след.",
            "Возьми блок грязи и нажми ПКМ в воздухе: грязевая маскировка действует 5 минут. Погружение в воду смоет её.",
            "Бинтуй кровотечение сразу и не носи сырое мясо без нужды. Копчёное мясо почти не оставляет запаха."
    };

    public FieldJournalScreen(JournalData.Snapshot snapshot) {
        super(Component.literal("Полевой журнал"));
        this.snapshot = snapshot;
    }

    @Override
    protected void init() {
        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int tabY = top + 34;

        String[] labels = panelWidth < 440
                ? new String[]{"Виды", "Зад.", "Нав.", "Эксп.", "Нуж.", "Инфо", "Биом"}
                : panelWidth < 540
                ? new String[]{"Виды", "Задания", "Навыки", "Эксп.", "Нужды", "Справка", "Биомы"}
                : new String[]{"Виды", "Задания", "Навыки", "Экспедиция", "Выживание", "Справка", "Биомы"};
        tabButtons = new Button[Tab.values().length];
        int tabGap = 5;
        int tabWidth = (panelWidth - 32 - tabGap * (tabButtons.length - 1)) / tabButtons.length;
        for (int i = 0; i < tabButtons.length; i++) {
            Tab target = Tab.values()[i];
            int x = left + 16 + i * (tabWidth + tabGap);
            tabButtons[i] = addRenderableWidget(Button.builder(Component.literal(labels[i]),
                    button -> selectTab(target))
                    .bounds(x, tabY, tabWidth, 20).build());
        }

        speciesSearchBox = new EditBox(this.font, left + 84, top + 76,
                panelWidth - 102, 18, Component.literal(""));
        speciesSearchBox.setMaxLength(40);
        speciesSearchBox.setHint(Component.literal("Название, группа, среда обитания..."));
        speciesSearchBox.setBordered(true);
        speciesSearchBox.setTextColor(0xFF3B3022);
        speciesSearchBox.setTextColorUneditable(0xFF6B5A43);
        speciesSearchBox.setResponder(value -> {
            speciesPage = 0;
            updatePageButtonVisibility();
        });
        addRenderableWidget(speciesSearchBox);

        previousPageButton = addRenderableWidget(Button.builder(Component.literal("◀"), b -> {
            if (tab == Tab.GUIDE) guidePage = Math.max(0, guidePage - 1);
            else if (tab == Tab.BIOMES) biomePage = Math.max(0, biomePage - 1);
            else speciesPage = Math.max(0, speciesPage - 1);
            updatePageButtonVisibility();
        }).bounds(left + 14, top + panelHeight - 27, 24, 18).build());
        nextPageButton = addRenderableWidget(Button.builder(Component.literal("▶"), b -> {
            if (tab == Tab.GUIDE) guidePage = Math.min(guidePageCount() - 1, guidePage + 1);
            else if (tab == Tab.BIOMES) biomePage = Math.min(biomePageCount() - 1, biomePage + 1);
            else {
                int pages = Math.max(1, (filteredSpecies().size() + 7) / 8);
                speciesPage = Math.min(pages - 1, speciesPage + 1);
            }
            updatePageButtonVisibility();
        }).bounds(left + 42, top + panelHeight - 27, 24, 18).build());
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(left + panelWidth - 82, top + panelHeight - 27, 70, 18).build());
        updatePageButtonVisibility();
    }

    private void selectTab(Tab next) {
        tab = next;
        speciesPage = 0;
        guidePage = 0;
        biomePage = 0;
        selectedSpecies = null;
        previewEntity = null;
        if (next != Tab.BIOMES) selectedWaypointBiomeId = "";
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
        updatePageButtonVisibility();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelWidth = panelWidth();
            int left = (this.width - panelWidth) / 2;
            int top = (this.height - panelHeight()) / 2;
            if (selectedSpecies != null) {
                if (mouseX >= left + 14 && mouseX <= left + 220
                        && mouseY >= top + 76 && mouseY <= top + 101) {
                    selectedSpecies = null;
                    previewEntity = null;
                    updatePageButtonVisibility();
                    return true;
                }
            } else if (tab == Tab.BIOMES) {
                List<String> visibleBiomes = sortedSurveyedBiomes();
                int start = biomePage * 8;
                int cardWidth = (panelWidth - 38) / 2;
                for (int i = 0; i < 8 && start + i < visibleBiomes.size(); i++) {
                    int column = i / 4;
                    int row = i % 4;
                    int x = left + 14 + column * (cardWidth + 10);
                    int y = top + 135 + row * 34;
                    if (mouseX >= x && mouseX <= x + cardWidth
                            && mouseY >= y - 3 && mouseY <= y + 29) {
                        String biomeId = visibleBiomes.get(start + i);
                        selectedWaypointBiomeId = selectedWaypointBiomeId.equals(biomeId)
                                ? "" : biomeId;
                        return true;
                    }
                }
            } else if (tab == Tab.BESTIARY) {
                List<JournalData.Species> visibleSpecies = filteredSpecies();
                int start = speciesPage * 8;
                int cardWidth = (panelWidth - 38) / 2;
                for (int i = 0; i < 8 && start + i < visibleSpecies.size(); i++) {
                    JournalData.Species species = visibleSpecies.get(start + i);
                    if (!snapshot.discoveredIds().contains(species.id())) continue;
                    int column = i / 4;
                    int row = i % 4;
                    int x = left + 14 + column * (cardWidth + 10);
                    int y = top + 112 + row * 39;
                    if (mouseX >= x && mouseX <= x + cardWidth
                            && mouseY >= y - 3 && mouseY <= y + 33) {
                        openSpecies(species);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private int guidePageCount() {
        return Math.max(1, (GUIDE_LINES.length + GUIDE_LINES_PER_PAGE - 1) / GUIDE_LINES_PER_PAGE);
    }

    private void updatePageButtonVisibility() {
        boolean bestiaryVisible = tab == Tab.BESTIARY && selectedSpecies == null;
        boolean guideVisible = tab == Tab.GUIDE;
        boolean biomeMapVisible = tab == Tab.BIOMES;
        boolean visible = bestiaryVisible || guideVisible || biomeMapVisible;
        int pages = guideVisible ? guidePageCount()
                : biomeMapVisible ? biomePageCount()
                : Math.max(1, (filteredSpecies().size() + 7) / 8);
        if (guideVisible) guidePage = Math.max(0, Math.min(guidePage, pages - 1));
        else if (biomeMapVisible) biomePage = Math.max(0, Math.min(biomePage, pages - 1));
        else speciesPage = Math.max(0, Math.min(speciesPage, pages - 1));
        int currentPage = guideVisible ? guidePage : biomeMapVisible ? biomePage : speciesPage;
        if (previousPageButton != null) {
            previousPageButton.visible = visible;
            previousPageButton.active = visible && currentPage > 0;
        }
        if (nextPageButton != null) {
            nextPageButton.visible = visible;
            nextPageButton.active = visible && currentPage < pages - 1;
        }
        if (speciesSearchBox != null) {
            speciesSearchBox.visible = bestiaryVisible;
            if (!bestiaryVisible) speciesSearchBox.setFocused(false);
        }
        updateSelectedTabButtons();
    }

    private void updateSelectedTabButtons() {
        for (int i = 0; i < tabButtons.length; i++) {
            if (tabButtons[i] != null) tabButtons[i].active = tab != Tab.values()[i];
        }
    }

    private List<JournalData.Species> filteredSpecies() {
        String query = speciesSearchBox == null ? "" : speciesSearchBox.getValue().trim()
                .toLowerCase(Locale.ROOT);
        if (query.isEmpty()) return JournalData.species();
        List<JournalData.Species> matches = new ArrayList<>();
        for (JournalData.Species species : JournalData.species()) {
            if (species.name().toLowerCase(Locale.ROOT).contains(query)
                    || species.group().toLowerCase(Locale.ROOT).contains(query)
                    || species.habitat().toLowerCase(Locale.ROOT).contains(query)
                    || species.behaviour().toLowerCase(Locale.ROOT).contains(query)
                    || species.id().toLowerCase(Locale.ROOT).contains(query)) {
                matches.add(species);
            }
        }
        return matches;
    }

    private int panelWidth() {
        return Math.max(320, Math.min(PANEL_WIDTH, this.width - 24));
    }

    private int panelHeight() {
        return Math.max(270, Math.min(PANEL_HEIGHT, this.height - 24));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        // Leather cover, inset parchment, visible stitching and a narrow bound spine.
        graphics.fill(left - 5, top - 5, left + panelWidth + 5, top + panelHeight + 5, 0xA0000000);
        graphics.fill(left - 3, top - 3, left + panelWidth + 3, top + panelHeight + 3, 0xFF352217);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xFF6D482B);
        graphics.fill(left + 7, top + 5, left + panelWidth - 7, top + panelHeight - 5, 0xFFB88C58);
        graphics.fill(left + 11, top + 7, left + panelWidth - 11, top + panelHeight - 7, 0xFFE7D6B2);
        graphics.fill(left + panelWidth / 2 - 3, top + 8,
                left + panelWidth / 2 + 3, top + panelHeight - 9, 0xFFB18A5D);
        graphics.fill(left + panelWidth / 2 - 1, top + 8,
                left + panelWidth / 2 + 1, top + panelHeight - 9, 0xFFD8C39C);
        for (int lineY = top + 72; lineY < top + panelHeight - 31; lineY += 16) {
            graphics.fill(left + 16, lineY, left + panelWidth / 2 - 8, lineY + 1, 0x35A58C68);
            graphics.fill(left + panelWidth / 2 + 8, lineY, left + panelWidth - 16, lineY + 1, 0x35A58C68);
        }

        graphics.fill(left + 15, top + 8, left + panelWidth - 15, top + 28, 0xFFCFB98F);
        graphics.drawString(font, "ПОЛЕВОЙ ЖУРНАЛ  /  PREHISTORIC SURVIVAL",
                left + 19, top + 12, 0xFF49321F, false);

        int tabGap = 5;
        int tabCount = Tab.values().length;
        int tabWidth = (panelWidth - 32 - tabGap * (tabCount - 1)) / tabCount;
        int activeIndex = tab.ordinal();
        int activeX = left + 16 + activeIndex * (tabWidth + tabGap);
        graphics.fill(activeX, top + 33, activeX + tabWidth, top + 55, 0xFF52674B);
        graphics.fill(activeX, top + 53, activeX + tabWidth, top + 55, 0xFFD8B878);

        String playerSummary = "УРОВЕНЬ " + snapshot.level()
                + "    •    ОПЫТ " + snapshot.xpProgress() + "/100"
                + "    •    ОТКРЫТО " + snapshot.discoveries() + "/" + snapshot.totalSpecies();
        graphics.drawString(font, trim(playerSummary, Math.max(28, (panelWidth - 38) / 6)),
                left + 19, top + 60, 0xFF60452C, false);
        int xpX = left + 19;
        int xpY = top + 70;
        int xpWidth = panelWidth - 38;
        graphics.fill(xpX, xpY, xpX + xpWidth, xpY + 4, 0xFF8C795C);
        int xpFill = xpWidth * Math.max(0, Math.min(100, snapshot.xpProgress())) / 100;
        if (xpFill > 0) graphics.fill(xpX, xpY, xpX + xpFill, xpY + 4, 0xFF65885A);

        switch (tab) {
            case BESTIARY -> renderBestiary(graphics, left, top, mouseX, mouseY);
            case QUESTS -> renderQuests(graphics, left, top);
            case SKILLS -> renderSkills(graphics, left, top);
            case EXPEDITION -> renderExpedition(graphics, left, top);
            case SURVIVAL -> renderSurvival(graphics, left, top);
            case GUIDE -> renderGuide(graphics, left, top);
            case BIOMES -> renderBiomeMap(graphics, left, top);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderBestiary(GuiGraphics graphics, int left, int top,
                                int mouseX, int mouseY) {
        if (selectedSpecies != null) {
            renderSpeciesDetail(graphics, left, top, mouseX, mouseY);
            return;
        }

        List<JournalData.Species> all = filteredSpecies();
        int pages = Math.max(1, (all.size() + 7) / 8);
        speciesPage = Math.max(0, Math.min(speciesPage, pages - 1));
        int start = speciesPage * 8;
        int cardWidth = (panelWidth() - 38) / 2;

        graphics.drawString(font, "ПОИСК", left + 17, top + 81, 0xFF624E36, false);
        graphics.drawString(font,
                "Записи с зелёной меткой изучены. Нажми на карточку, чтобы открыть подробный профиль.",
                left + 16, top + 99, 0xFF806744, false);

        if (all.isEmpty()) {
            graphics.fill(left + 22, top + 139, left + panelWidth() - 22, top + 205, 0xFFD9C9A6);
            graphics.drawCenteredString(font, "Ничего не найдено",
                    left + panelWidth() / 2, top + 157, 0xFF49321F);
            graphics.drawCenteredString(font, "Попробуй другое название, группу или биом.",
                    left + panelWidth() / 2, top + 173, 0xFF806744);
        }

        for (int i = 0; i < 8 && start + i < all.size(); i++) {
            JournalData.Species species = all.get(start + i);
            boolean discovered = snapshot.discoveredIds().contains(species.id());
            int column = i / 4;
            int row = i % 4;
            int x = left + 14 + column * (cardWidth + 10);
            int y = top + 112 + row * 39;
            boolean hovered = mouseX >= x && mouseX <= x + cardWidth
                    && mouseY >= y - 3 && mouseY <= y + 33;

            graphics.fill(x - 1, y - 4, x + cardWidth + 1, y + 34,
                    hovered && discovered ? 0xFF6B7958 : 0xFF8B704C);
            graphics.fill(x, y - 3, x + cardWidth, y + 33,
                    discovered ? 0xFFF0E2C2 : 0xFFDCCBA8);
            int accent = discovered ? threatColor(species.threat()) : 0xFF8A765A;
            graphics.fill(x, y - 3, x + 4, y + 33, accent);
            if (hovered && discovered) {
                graphics.fill(x + 4, y - 3, x + cardWidth, y + 33, 0x337F9B65);
            }

            if (discovered) {
                boolean compactCard = cardWidth < 230;
                graphics.drawString(font, trim(species.name(), Math.max(12, cardWidth / 6 - (compactCard ? 7 : 13))),
                        x + 8, y, 0xFF3C2C1D, false);
                graphics.drawString(font, (compactCard ? "У" : "УГРОЗА ") + species.threat() + "/10",
                        x + cardWidth - (compactCard ? 43 : 68), y, accent, false);
                graphics.drawString(font, trim(species.group() + "  •  " + species.habitat(),
                                Math.max(20, cardWidth / 6 - 4)),
                        x + 8, y + 11, 0xFF68583F, false);
                graphics.drawString(font, trim(species.behaviour(), Math.max(20, cardWidth / 6 - 4)),
                        x + 8, y + 22, 0xFF75664E, false);
            } else {
                graphics.drawString(font, "Неизвестный вид №" + (start + i + 1),
                        x + 8, y, 0xFF55452F, false);
                graphics.drawString(font, "Среда: " + trim(species.habitat(),
                                Math.max(20, cardWidth / 6 - 13)),
                        x + 8, y + 11, 0xFF66543B, false);
                graphics.drawString(font, "Найди животное, чтобы открыть запись.",
                        x + 8, y + 22, 0xFF66543B, false);
            }
        }

        String query = speciesSearchBox == null ? "" : speciesSearchBox.getValue().trim();
        String pageText = "Страница " + (speciesPage + 1) + "/" + pages
                + "   •   " + all.size() + " видов"
                + (query.isEmpty() ? "   •   " + snapshot.discoveries() + " изучено" : "   •   фильтр: " + query);
        graphics.drawString(font, trim(pageText, Math.max(24, (panelWidth() - 120) / 6)),
                left + 78, top + panelHeight() - 22, 0xFF5C452C, false);
    }

    private static int threatColor(int threat) {
        if (threat >= 8) return 0xFFC35C4D;
        if (threat >= 5) return 0xFFB58A48;
        return 0xFF68865B;
    }

    private void renderSpeciesDetail(GuiGraphics graphics, int left, int top,
                                     int mouseX, int mouseY) {
        int panelTop = top + 77;
        int panelBottom = top + panelHeight() - 18;
        graphics.fill(left + 12, panelTop, left + panelWidth() - 12, panelBottom, 0xFF4A3423);
        graphics.fill(left + 15, panelTop + 3, left + panelWidth() - 15, panelBottom - 3, 0xFFF0E1BF);

        double elapsed = Math.max(0L, System.currentTimeMillis() - detailOpenedAt);
        double progress = Math.min(1.0D, elapsed / 220.0D);
        double eased = 1.0D - (1.0D - progress) * (1.0D - progress);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0D, (1.0D - eased) * 10.0D, 0.0D);

        boolean compact = panelWidth() < 520;
        int portraitWidth = compact ? 92 : 145;
        int portraitLeft = left + 22;
        int textX = left + (compact ? 126 : 184);
        int textMax = Math.max(18, (left + panelWidth() - 24 - textX) / 6);
        int textY = top + 94;

        graphics.drawString(font, "← НАЗАД К БЕСТИАРИЮ",
                left + 23, top + 82, 0xFF5C452C, false);
        graphics.fill(portraitLeft, top + 102, portraitLeft + portraitWidth, top + 245, 0xFFD7C39B);
        graphics.fill(portraitLeft + 2, top + 104, portraitLeft + portraitWidth - 2,
                top + 243, 0xFFBDA47B);
        if (previewEntity != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(graphics,
                    portraitLeft + portraitWidth / 2, top + 180,
                    compact ? 38 : 54, (float) mouseX, (float) mouseY, previewEntity);
        } else {
            graphics.drawCenteredString(font, "Модель недоступна",
                    portraitLeft + portraitWidth / 2, top + 170, 0xFF66543B);
        }

        JournalData.Species species = selectedSpecies;
        String group = species.group().toLowerCase(Locale.ROOT);
        boolean discovered = snapshot.discoveredIds().contains(species.id());
        boolean tracksKnown = snapshot.trackEvidenceIds().contains(species.id());

        graphics.drawString(font, trim(species.name(), textMax), textX, textY,
                0xFF352719, false);
        graphics.drawString(font, trim(species.group(), textMax), textX, textY + 13,
                0xFF665035, false);
        graphics.drawString(font, "Среда: " + trim(species.habitat(), Math.max(12, textMax - 7)),
                textX, textY + 26, 0xFF58462F, false);
        graphics.drawString(font, "Поведение: " + trim(species.behaviour(), Math.max(12, textMax - 11)),
                textX, textY + 39, 0xFF58462F, false);

        graphics.drawString(font, "Опасность: " + species.threat() + "/10",
                textX, textY + 56, 0xFF713D2F, false);
        int threatBarWidth = Math.max(52, Math.min(100, textMax * 6 - 92));
        graphics.fill(textX, textY + 68, textX + threatBarWidth, textY + 74, 0xFFBDB39D);
        graphics.fill(textX, textY + 68, textX + threatBarWidth * species.threat() / 10,
                textY + 74, threatColor(species.threat()));

        graphics.drawString(font, "Рацион: " + trim(dietLabel(group), Math.max(12, textMax - 8)),
                textX, textY + 82, 0xFF3F5D39, false);
        graphics.drawString(font, "Размер: " + trim(sizeLabel(group), Math.max(12, textMax - 8)),
                textX, textY + 95, 0xFF58462F, false);
        graphics.drawString(font, "Тактика: " + trim(tacticsLabel(group), Math.max(12, textMax - 8)),
                textX, textY + 108, 0xFF58462F, false);
        graphics.drawString(font, "Следы: " + (tracksKnown ? "изучены" : "ещё не изучены"),
                textX, textY + 121, tracksKnown ? 0xFF3F5D39 : 0xFF806744, false);
        String researchState = discovered && tracksKnown ? "вид изучен, следы подтверждены"
                : discovered ? "вид изучен, следы не исследованы"
                : tracksKnown ? "есть опознанный след" : "полевые данные отсутствуют";
        graphics.drawString(font, "Исследование: " + trim(researchState, Math.max(12, textMax - 14)),
                textX, textY + 134, 0xFF58462F, false);

        String harvest = group.contains("рыба")
                ? "Улов: примерно 1–2 рыбы."
                : "Добыча: около " + estimatedMeatYield(species) + " порций мяса.";
        graphics.drawString(font, trim(harvest, textMax), textX, textY + 148,
                0xFF3F5D39, false);
        graphics.drawString(font, "Польза: " + trim(usefulness(species), Math.max(12, textMax - 8)),
                textX, textY + 161, 0xFF58462F, false);

        graphics.pose().popPose();
    }

    private static String dietLabel(String group) {
        if (group.contains("травояд") || group.contains("стадо")) return "растительная пища";
        if (group.contains("рыба")) return "водная добыча / рыба";
        if (group.contains("хищ")) return "животная добыча";
        if (group.contains("птица") || group.contains("летун")) return "рацион зависит от вида";
        return "пока не установлен";
    }

    private static String sizeLabel(String group) {
        if (group.contains("мелкий") || group.contains("маленький")) return "небольшой";
        if (group.contains("крупный") || group.contains("крупное")
                || group.contains("стадо")) return "крупный";
        return "точный класс неизвестен";
    }

    private static String tacticsLabel(String group) {
        if (group.contains("стайный")) return "групповая охота";
        if (group.contains("водный") || group.contains("полувод")
                || group.contains("болотный")) return "охота у воды / засада";
        if (group.contains("хищ")) return "наземная охота";
        if (group.contains("травояд")) return "пастьба / защита";
        return "смотри полевую заметку";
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
                new QuestView("first_observation", "Первое наблюдение", "Заметь животное.",
                        snapshot.discoveries(), 1, 25),
                new QuestView("five_species", "Каталог исследователя", "Открой пять видов.",
                        snapshot.discoveries(), 5, 60),
                new QuestView("first_hunt", "Первый трофей", "Добудь одно животное.",
                        snapshot.hunts(), 1, 35),
                new QuestView("seasoned_hunter", "Опытный охотник", "Заверши пять охот.",
                        snapshot.hunts(), 5, 90),
                new QuestView("veteran_hunter", "Ветеран охоты", "Заверши двенадцать охот.",
                        snapshot.hunts(), 12, 180),
                new QuestView("master_hunter", "Мастер охоты", "Заверши двадцать четыре охоты.",
                        snapshot.hunts(), 24, 500),
                new QuestView("legendary_hunter", "Легендарный охотник", "Заверши пятьдесят охот.",
                        snapshot.hunts(), 50, 500),
                new QuestView("fossil_collector", "Собиратель окаменелостей", "Найди десять фрагментов.",
                        snapshot.fossilFinds(), 10, 250),
                new QuestView("fossil_expert", "Знаток древних костей", "Найди тридцать фрагментов.",
                        snapshot.fossilFinds(), 30, 500),
                new QuestView("first_ruin", "Забытые руины", "Прочитай древнюю надпись.",
                        snapshot.ruinDiscoveries(), 1, 200),
                new QuestView("ruin_explorer", "Исследователь руин", "Исследуй три разные руины.",
                        snapshot.ruinDiscoveries(), 3, 500),
                new QuestView("paleontologist", "Палеонтолог", "Восстанови три музейных образца.",
                        snapshot.specimensRestored(), 3, 500),
                new QuestView("three_tracks", "Следопыт", "Исследуй три отпечатка следов.",
                        snapshot.tracksInspected(), 3, 40),
                new QuestView("master_tracker", "Мастер следопыт", "Исследуй двадцать пять следов.",
                        snapshot.tracksInspected(), 25, 500),
                new QuestView("one_day", "Первые сутки в дикой природе", "Проведи один игровой день.",
                        (int) Math.min(24_000L, snapshot.survivalTicks()), 24_000, 50),
                new QuestView("survey_five", "Первые маршруты", "Отметь пять разных биомов.",
                        snapshot.biomeSurveys(), 5, 120),
                new QuestView("survey_ten", "Картограф затерянного мира", "Отметь десять разных биомов.",
                        snapshot.biomeSurveys(), 10, 350),
                new QuestView("survey_fifteen", "Полевой картограф", "Отметь пятнадцать разных биомов.",
                        snapshot.biomeSurveys(), 15, 500),
                new QuestView("survey_twentyfive", "Мастер картографии", "Отметь двадцать пять разных биомов.",
                        snapshot.biomeSurveys(), 25, 900)
        };

        String[] chapterNames = {
                "Следы древнего мира", "Карта неизведанных земель",
                "Тайна окаменелостей", "Вершина пищевой цепи",
                "Король древнего мира"
        };
        int stage = Math.max(0, Math.min(5, snapshot.campaignStage()));
        int campaignX = left + 12;
        int campaignY = top + 80;
        int campaignWidth = panelWidth() - 24;
        graphics.fill(campaignX, campaignY - 2, campaignX + campaignWidth, campaignY + 35,
                0xD6D1BD91);
        graphics.fill(campaignX, campaignY - 2, campaignX + 4, campaignY + 35, 0xFF52674B);

        String campaignTitle = stage >= 5
                ? "ГЛАВНАЯ ЦЕЛЬ ЗАВЕРШЕНА • АРХИВ ЗАТЕРЯННОГО МИРА"
                : "ГЛАВНАЯ ЦЕЛЬ • ГЛАВА " + (stage + 1) + "/5: " + chapterNames[stage].toUpperCase(Locale.ROOT);
        graphics.drawString(font, trim(campaignTitle, Math.max(36, (campaignWidth - 16) / 6)),
                campaignX + 8, campaignY + 2, 0xFF3B4B35, false);

        String objective = switch (stage) {
            case 0 -> "Открой виды " + Math.min(3, snapshot.discoveries()) + "/3"
                    + "  •  изучи следы " + Math.min(3, snapshot.tracksInspected()) + "/3";
            case 1 -> "Отметь биомы " + Math.min(5, snapshot.biomeSurveys()) + "/5"
                    + "  •  выживи два игровых дня "
                    + Math.min(2, (int) (snapshot.survivalTicks() / 24_000L)) + "/2";
            case 2 -> "Найди фрагменты " + Math.min(10, snapshot.fossilFinds()) + "/10"
                    + "  •  исследуй руины " + Math.min(1, snapshot.ruinDiscoveries()) + "/1";
            case 3 -> "Открой виды " + Math.min(15, snapshot.discoveries()) + "/15"
                    + "  •  заверши охоты " + Math.min(12, snapshot.hunts()) + "/12"
                    + "  •  восстанови образец " + Math.min(1, snapshot.specimensRestored()) + "/1";
            case 4 -> "Добудь тираннозавра " + Math.min(1, snapshot.tyrannosaurTrophies()) + "/1"
                    + "  •  отметь биомы " + Math.min(10, snapshot.biomeSurveys()) + "/10";
            default -> "Ты прошёл путь от первых следов до встречи с королём древнего мира.";
        };
        graphics.drawString(font, trim(objective, Math.max(36, (campaignWidth - 16) / 6)),
                campaignX + 8, campaignY + 16, 0xFF5C4932, false);

        String dailyTitle = switch (snapshot.dailyContractType()) {
            case 0 -> "Контракт дня: добудь 3 животных";
            case 1 -> "Контракт дня: изучи 3 следа";
            default -> "Контракт дня: выживи 10 игровых минут";
        };
        int dailyGoal = snapshot.dailyContractType() == 2 ? 10 : 3;
        int dailyProgress = snapshot.dailyContractType() == 2
                ? snapshot.dailyContractProgress() / 1_200
                : snapshot.dailyContractProgress();
        dailyProgress = Math.min(dailyGoal, Math.max(0, dailyProgress));
        int dailyY = top + 120;
        graphics.fill(campaignX, dailyY - 1, campaignX + campaignWidth, dailyY + 17,
                snapshot.dailyContractComplete() ? 0x4D6F8F56 : 0x33806B48);
        String dailyLine = (snapshot.dailyContractComplete() ? "✓ " : "• ")
                + dailyTitle + "  " + dailyProgress + "/" + dailyGoal
                + "  +75 XP" + (snapshot.dailyContractComplete() ? "  •  выполнено" : "");
        graphics.drawString(font, trim(dailyLine, Math.max(36, (campaignWidth - 16) / 6)),
                campaignX + 6, dailyY + 4,
                snapshot.dailyContractComplete() ? 0xFF365B35 : 0xFF49321F, false);

        graphics.drawString(font, "Дополнительные задания дают опыт и выполняются автоматически.",
                left + 14, top + 141, 0xFF624E36, false);
        int perColumn = (quests.length + 1) / 2;
        int cardWidth = (panelWidth() - 34) / 2;
        for (int i = 0; i < quests.length; i++) {
            QuestView quest = quests[i];
            int column = i / perColumn;
            int row = i % perColumn;
            int x = left + 12 + column * (cardWidth + 10);
            int y = top + 156 + row * 11;
            boolean done = snapshot.completedQuests().contains(quest.id());
            int progress = Math.min(quest.current(), quest.goal());
            graphics.fill(x, y - 1, x + cardWidth, y + 10,
                    done ? 0x4D6F8F56 : 0x337B6546);
            String line = (done ? "✓ " : "• ") + quest.title()
                    + "  " + progress + "/" + quest.goal() + "  +" + quest.reward() + " XP";
            graphics.drawString(font, trim(line, Math.max(18, (cardWidth - 10) / 6)),
                    x + 4, y, done ? 0xFF365B35 : 0xFF49321F, false);
        }
    }

    private void renderSkills(GuiGraphics graphics, int left, int top) {
        graphics.drawString(font, "Навыки улучшаются действиями. Уровень и опыт сохраняются за игроком.",
                left + 14, top + 80, 0xFF624E36, false);
        drawSkill(graphics, left + 18, top + 103, "Исследователь", snapshot.researchLevel(),
                snapshot.researchXpProgress(), "Замечает животных дальше: +1 блок за каждые 2 уровня.");
        drawSkill(graphics, left + 18, top + 133, "Следопыт", snapshot.trackingLevel(),
                snapshot.trackingXpProgress(), "Дальше видит следы и раньше замечает угрозу в воде.");
        drawSkill(graphics, left + 18, top + 163, "Охотник", snapshot.huntingLevel(),
                snapshot.huntingXpProgress(), "Каждые 3 уровня дают +1 единицу добычи.");
        drawSkill(graphics, left + 18, top + 193, "Выживальщик", snapshot.survivalLevel(),
                snapshot.survivalXpProgress(), "Каждый уровень после первого снижает расход воды и сил.");
        graphics.drawString(font, "Охотничий опыт усиливает урон по опасной добыче; туши можно разделывать с самого начала.",
                left + 18, top + 228, 0xFF806744, false);
    }

    private void drawSkill(GuiGraphics graphics, int x, int y, String name, int level,
                           int xpProgress, String effect) {
        int skillPanelWidth = panelWidth() - 56;
        graphics.fill(x, y - 2, x + skillPanelWidth, y + 29, 0xD6D7C39F);
        graphics.fill(x, y - 2, x + 3, y + 29, 0xFF98744B);
        graphics.drawString(font, name + "  •  уровень " + level
                + "  •  опыт " + xpProgress + "/100", x + 6, y, 0xFF4A3624, false);
        graphics.drawString(font, effect, x + 6, y + 11, 0xFF6B583D, false);
        int skillBarWidth = skillPanelWidth - 20;
        graphics.fill(x + 6, y + 23, x + 6 + skillBarWidth, y + 27, 0xFF303A34);
        int width = skillBarWidth * Math.max(0, Math.min(100, xpProgress)) / 100;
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
        graphics.drawString(font, "Финал: 30 видов • 20 охот • 15 биомов • 10 руин • 100 фрагментов • 10 образцов",
                left + 14, top + 119, 0xFF806744, false);

        int archiveSteps = (expedition.discoveries() >= 30 ? 1 : 0)
                + (expedition.hunts() >= 20 ? 1 : 0)
                + (expedition.biomeSurveys() >= 15 ? 1 : 0)
                + (expedition.ruinDiscoveries() >= 10 ? 1 : 0)
                + (expedition.fossilFinds() >= 100 ? 1 : 0)
                + (expedition.specimensRestored() >= 10 ? 1 : 0);
        TeamQuestView[] quests = {
                new TeamQuestView("lost_world_archive", "Архив затерянного мира",
                        archiveSteps, 6, 1_500,
                        "30 видов • 20 охот • 15 биомов • 10 руин • 100 фрагментов • 10 образцов"),
                new TeamQuestView("team_discovery", "Общая разведка",
                        expedition.discoveries(), 10, 45, "Открыть 10 разных видов всей группой"),
                new TeamQuestView("team_hunting", "Совместная охота",
                        expedition.hunts(), 5, 60, "Вместе добыть 5 существ из бестиария"),
                new TeamQuestView("team_tracking", "Следы экспедиции",
                        expedition.trackInspections(), 10, 45, "Изучить 10 следов всем сервером"),
                new TeamQuestView("team_survival", "Пять player-дней",
                        (int) Math.min(120_000L, expedition.playerTicks()), 120_000, 75,
                        "Набрать пять игровых дней суммарно всеми участниками"),
                new TeamQuestView("team_camp", "Обустроенный лагерь",
                        (int) Math.min(12_000L, expedition.campRestTicks()), 12_000, 70,
                        "Провести 10 минут спокойного отдыха в подготовленных лагерях"),
                new TeamQuestView("team_fossils", "Коллективные раскопки",
                        expedition.fossilFinds(), 30, 110, "Найти 30 фрагментов ископаемых"),
                new TeamQuestView("team_ruins", "Следы древней цивилизации",
                        expedition.ruinDiscoveries(), 3, 150, "Исследовать 3 разные руины"),
                new TeamQuestView("team_specimens", "Архив образцов",
                        expedition.specimensRestored(), 5, 125, "Восстановить 5 музейных образцов"),
                new TeamQuestView("team_biomes", "Карта экспедиции",
                        expedition.biomeSurveys(), 5, 95, "Отметить 5 разных биомов полевыми маркерами")
        };

        for (int i = 0; i < quests.length; i++) {
            TeamQuestView quest = quests[i];
            int y = top + 133 + i * 15;
            boolean done = expedition.completedQuests().contains(quest.id());
            int progress = Math.min(quest.current(), quest.goal());
            graphics.fill(left + 12, y - 1, left + panelWidth() - 18, y + 12,
                    done ? 0x4D6F8F56 : 0x337B6546);
            String line = (done ? "✓ " : "• ") + quest.title()
                    + "  " + progress + "/" + quest.goal() + "  +" + quest.reward() + " XP";
            graphics.drawString(font, trim(line, Math.max(26, (panelWidth() - 36) / 6)),
                    left + 16, y, done ? 0xFF365B35 : 0xFF49321F, false);
        }
    }

    private int biomePageCount() {
        return Math.max(1, (snapshot.surveyedBiomes().size() + 7) / 8);
    }

    private List<String> sortedSurveyedBiomes() {
        List<String> values = new ArrayList<>(snapshot.surveyedBiomes());
        values.sort(Comparator.comparing(FieldJournalScreen::biomeDisplayName, String.CASE_INSENSITIVE_ORDER));
        return values;
    }

    private JournalData.SurveyedBiomeLocation findSurveyLocation(String biomeId) {
        for (JournalData.SurveyedBiomeLocation location : snapshot.surveyedBiomeLocations()) {
            if (location.biomeId().equals(biomeId)) return location;
        }
        return null;
    }

    private static String dimensionDisplayName(String dimensionId) {
        return switch (dimensionId) {
            case "minecraft:overworld" -> "Верхний мир";
            case "minecraft:the_nether" -> "Незер";
            case "minecraft:the_end" -> "Энд";
            default -> dimensionId;
        };
    }

    private static String biomeDisplayName(String biomeId) {
        ResourceLocation location = ResourceLocation.tryParse(biomeId);
        if (location == null) return biomeId;
        String key = "biome." + location.getNamespace() + "." + location.getPath();
        String translated = I18n.get(key);
        if (!translated.equals(key)) return translated;
        String fallback = location.getPath().replace('_', ' ').replace('/', ' ').trim();
        if (fallback.isEmpty()) return biomeId;
        return fallback.substring(0, 1).toUpperCase(Locale.ROOT) + fallback.substring(1);
    }

    private void renderBiomeMap(GuiGraphics graphics, int left, int top) {
        List<String> biomes = sortedSurveyedBiomes();
        int count = snapshot.biomeSurveys();
        graphics.drawString(font, "АТЛАС ИЗУЧЕННЫХ БИОМОВ",
                left + 16, top + 80, 0xFF49321F, false);
        graphics.drawString(font, "Отмечено уникальных биомов: " + count,
                left + 16, top + 94, 0xFF624E36, false);

        int barX = left + 16;
        int barY = top + 105;
        int barWidth = panelWidth() - 32;
        graphics.fill(barX, barY, barX + barWidth, barY + 5, 0xFF8C795C);
        int barFill = barWidth * Math.max(0, Math.min(25, count)) / 25;
        if (barFill > 0) graphics.fill(barX, barY, barX + barFill, barY + 5, 0xFF65885A);

        String nextMilestone = count < 5 ? "5 биомов — 120 XP"
                : count < 10 ? "10 биомов — 350 XP"
                : count < 15 ? "15 биомов — 500 XP"
                : count < 25 ? "25 биомов — 900 XP" : "Все личные цели картографии выполнены";
        String navigationHint = waypointNavigationHint(selectedWaypointBiomeId);
        String atlasStatus = navigationHint.isEmpty()
                ? "Следующая награда: " + nextMilestone
                : navigationHint;
        graphics.drawString(font, trim(atlasStatus,
                Math.max(24, (panelWidth() - 36) / 6)), left + 16, top + 115,
                navigationHint.isEmpty() ? 0xFF806744 : 0xFF3F6845, false);

        if (biomes.isEmpty()) {
            graphics.fill(left + 22, top + 145, left + panelWidth() - 22, top + 207, 0xFFD9C9A6);
            graphics.drawCenteredString(font, "Атлас пока пуст", left + panelWidth() / 2, top + 162, 0xFF49321F);
            graphics.drawCenteredString(font, "Поставь полевой маркер в новом биоме и нажми ПКМ.",
                    left + panelWidth() / 2, top + 180, 0xFF806744);
        } else {
            int start = biomePage * 8;
            int cardWidth = (panelWidth() - 38) / 2;
            for (int i = 0; i < 8 && start + i < biomes.size(); i++) {
                String id = biomes.get(start + i);
                int column = i / 4;
                int row = i % 4;
                int x = left + 14 + column * (cardWidth + 10);
                int y = top + 135 + row * 34;
                int textLimit = Math.max(18, (cardWidth - 10) / 6);
                boolean selected = id.equals(selectedWaypointBiomeId);
                graphics.fill(x, y - 3, x + cardWidth, y + 29,
                        selected ? 0x667B9B62 : (i % 2 == 0 ? 0x337B6546 : 0x227B6546));
                if (selected) {
                    graphics.fill(x, y - 3, x + 3, y + 29, 0xFF65885A);
                    graphics.fill(x + cardWidth - 3, y - 3, x + cardWidth, y + 29, 0xFF65885A);
                }
                graphics.drawString(font,
                        trim((start + i + 1) + ". " + biomeDisplayName(id), textLimit),
                        x + 5, y, 0xFF49321F, false);
                JournalData.SurveyedBiomeLocation location = findSurveyLocation(id);
                String coordinateText = location == null
                        ? "Старое открытие"
                        : location.x() + ", " + location.y() + ", " + location.z();
                String dimensionText = location == null
                        ? "Координаты недоступны"
                        : dimensionDisplayName(location.dimensionId());
                graphics.drawString(font, trim(coordinateText, textLimit),
                        x + 5, y + 10, 0xFF806744, false);
                graphics.drawString(font, trim(dimensionText, textLimit),
                        x + 5, y + 20, 0xFF806744, false);
            }
        }
        graphics.drawString(font, "Страница " + (biomePage + 1) + "/" + biomePageCount(),
                left + 82, top + panelHeight() - 22, 0xFF5C452C, false);
    }

    private String waypointNavigationHint(String biomeId) {
        if (biomeId == null || biomeId.isEmpty()) return "";
        JournalData.SurveyedBiomeLocation location = findSurveyLocation(biomeId);
        if (location == null) return "Старая отметка: координаты для навигации недоступны";
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return "Точка: "
                + location.x() + ", " + location.y() + ", " + location.z();
        String currentDimension = minecraft.level.dimension().location().toString();
        if (!currentDimension.equals(location.dimensionId())) {
            return "Точка в другом измерении: " + dimensionDisplayName(location.dimensionId())
                    + " (" + location.x() + ", " + location.y() + ", " + location.z() + ")";
        }
        double dx = location.x() + 0.5D - minecraft.player.getX();
        double dz = location.z() + 0.5D - minecraft.player.getZ();
        int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        double angle = Math.toDegrees(Math.atan2(dx, dz));
        int sector = Math.floorMod((int) Math.round(angle / 45.0D), 8);
        String[] directions = {"Ю", "ЮВ", "В", "СВ", "С", "СЗ", "З", "ЮЗ"};
        return "До отметки: " + distance + " блоков · " + directions[sector]
                + " · " + location.x() + ", " + location.y() + ", " + location.z();
    }

    private void renderSurvival(GuiGraphics graphics, int left, int top) {
        graphics.drawString(font, "СОСТОЯНИЕ ЭКСПЕДИЦИИ",
                left + 16, top + 80, 0xFF49321F, false);
        drawNeedBar(graphics, left + 20, top + 111, "Вода", snapshot.hydration(),
                snapshot.hydration() > 25 ? 0xFF568AA1 : 0xFFB85D4D);
        drawNeedBar(graphics, left + 20, top + 151, "Силы", snapshot.stamina(),
                snapshot.stamina() > 25 ? 0xFF7E9665 : 0xFFB88C4B);
        int temp = snapshot.bodyTemperature();
        int tempColor = temp < 20 || temp > 82 ? 0xFFB85D4D : 0xFF9E8055;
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
        int barWidth = Math.max(100, panelWidth() - 250);
        graphics.fill(barX - 1, y + 1, barX + barWidth + 1, y + 12, 0xFF594A36);
        graphics.fill(barX, y + 2, barX + barWidth, y + 11, 0xFF343C35);
        int width = barWidth * Math.max(0, Math.min(100, value)) / 100;
        if (width > 0) graphics.fill(barX, y + 2, barX + width, y + 11, color);
        graphics.drawString(font, value + "%", barX + barWidth + 10, y, 0xFF49321F, false);
    }

    private static String tempState(int value) {
        if (value <= 10) return "опасное переохлаждение";
        if (value <= 20) return "холодно";
        if (value >= 92) return "опасный перегрев";
        if (value >= 82) return "слишком жарко";
        return "комфортно";
    }

    private void renderGuide(GuiGraphics graphics, int left, int top) {
        int start = guidePage * GUIDE_LINES_PER_PAGE;
        int end = Math.min(GUIDE_LINES.length, start + GUIDE_LINES_PER_PAGE);
        for (int i = start; i < end; i++) {
            int row = i - start;
            int y = top + 86 + row * 32;
            graphics.fill(left + 14, y - 5, left + panelWidth() - 16, y + 23,
                    row % 2 == 0 ? 0x227B6546 : 0x1B6D573C);
            List<net.minecraft.util.FormattedCharSequence> wrapped =
                    font.split(Component.literal(GUIDE_LINES[i]), Math.max(120, panelWidth() - 48));
            int color = i == 0 ? 0xFF49321F : 0xFF624E36;
            for (int line = 0; line < Math.min(2, wrapped.size()); line++) {
                graphics.drawString(font, wrapped.get(line), left + 20, y + line * 10, color, false);
            }
        }
        graphics.drawString(font, "Страница " + (guidePage + 1) + "/" + guidePageCount(),
                left + 82, top + panelHeight() - 22, 0xFF5C452C, false);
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
