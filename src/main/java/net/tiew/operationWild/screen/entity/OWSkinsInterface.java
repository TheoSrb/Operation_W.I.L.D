package net.tiew.operationWild.screen.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.skin.OWCosmeticSkin;
import net.tiew.operationWild.entity.skin.OWCosmeticSkins;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.OWVariantsSkinsPacket;
import net.tiew.operationWild.networking.packets.to_server.SkinBuyingPacket;
import net.tiew.operationWild.quests.CosmeticsQuest;
import net.tiew.operationWild.quests.CosmeticsQuestsRegistry;
import net.tiew.operationWild.screen.OWScreenUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class OWSkinsInterface extends Screen {

    private static final ResourceLocation BG_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/ow_options_screen.png");
    private static final ResourceLocation BG_2_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/ow_skins_interface.png");
    private static final ResourceLocation ICONS_LOCATION =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/mob_types.png");
    private static final ResourceLocation COIN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/misc/coin.png");

    protected final OWEntity entity;
    private float xMouse;
    private float yMouse;

    public int imageWidth = 176;
    public int imageHeight = 166;
    protected int entityScale = 30;

    public int selectedSkinIndex = -1;

    private final OWTabsRenderer tabsRenderer = new OWTabsRenderer();

    private OWEntity previewEntity = null;
    private int previewEntitySkinIndex = -1;

    private static final int LST_X = 5;
    private static final int LST_Y = 18;
    private static final int LST_W = 163;
    private static final int LST_H = 112;
    private static final int STRIP_H = 28;
    private static final int SEP_X = 87;

    private static final int DET_X = 185;
    private static final int DET_Y = -15;
    private static final int DET_W = 100;
    private static final int PREV_H = 80;

    private static final int OBTAIN_X_PAD = 4;
    private static final int OBTAIN_Y_GAP = 4;
    private static final int OBTAIN_LBL_H = 10;
    private static final int OBTAIN_LINE_H = 8;
    private static final int OBTAIN_W = DET_W - 8;

    private static final int SKIN_ROW_GAP = 10;
    private static final int GOLD_LEVEL = 50;

    protected Button equipButton;
    protected Button buyButton;
    private Button confirmYesButton;
    private Button confirmNoButton;
    private boolean confirmingPurchase = false;
    protected OWScreenUtils.ButtonListWidget buttonList;

    public final List<Button> LEGENDARY_SKIN = new ArrayList<>();
    public final List<Button> EPIC_SKIN = new ArrayList<>();
    public final List<Button> RARE_SKIN = new ArrayList<>();
    public final List<Button> COMMON_SKIN = new ArrayList<>();
    public final List<Button> HALLOWEEN_SKIN = new ArrayList<>();

    protected final Map<Integer, Boolean> lockedSkins = new HashMap<>();
    protected final Map<Integer, Integer> skinPrices = new HashMap<>();
    private final Map<Integer, OWCosmeticSkin> cosmetics = new LinkedHashMap<>();
    private final Map<Integer, Button> cosmeticButtons = new LinkedHashMap<>();

    public static class SkinInfo {
        public enum UnlockType {FREE, LEVEL, PRESTIGE, QUEST}

        public final String nameKey;
        public final String descriptionKey;
        public final UnlockType unlockType;
        public final int unlockValue;
        public final int questId;

        public SkinInfo(String nameKey, String descriptionKey,
                        UnlockType unlockType, int unlockValue, int questId) {
            this.nameKey = nameKey;
            this.descriptionKey = descriptionKey;
            this.unlockType = unlockType;
            this.unlockValue = unlockValue;
            this.questId = questId;
        }

        public static SkinInfo free(String n, String d) {
            return new SkinInfo(n, d, UnlockType.FREE, 0, -1);
        }

        public static SkinInfo level(String n, String d, int lvl) {
            return new SkinInfo(n, d, UnlockType.LEVEL, lvl, -1);
        }

        public static SkinInfo prestige(String n, String d, int pts) {
            return new SkinInfo(n, d, UnlockType.PRESTIGE, pts, -1);
        }

        /** Skin achetable en Pièces Sauvages dont le coût est déterminé par sa rareté. */
        public static SkinInfo rarity(String n, String d, SkinRarity rarity) {
            return new SkinInfo(n, d, UnlockType.PRESTIGE, rarity.cost, -1);
        }

        public static SkinInfo quest(String n, String d, int id) {
            return new SkinInfo(n, d, UnlockType.QUEST, 0, id);
        }
    }

    public OWSkinsInterface() {
        super(Component.literal("OWSkinsInterface"));
        // Même résolution que l'écran d'inventaire : le panda roux n'est pas le véhicule du joueur
        // mais son passager, et le chercher parmi les véhicules ne rendait que null — l'écran
        // s'ouvrait alors sans entité et plantait au premier aperçu de skin.
        this.entity = net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity
                .resolveControlledEntity(Minecraft.getInstance().player);
        initLockedSkins();
        initSkinPrices();
        if (this.entity != null) withCosmeticsOf(this.entity.getType());
    }

    public OWSkinsInterface withCosmeticsOf(EntityType<?> type) {
        this.cosmetics.clear();
        this.cosmeticButtons.clear();
        for (OWCosmeticSkin skin : OWCosmeticSkins.added(type)) {
            this.cosmetics.put(skin.index(), skin);
            this.lockedSkins.put(skin.index(), isCosmeticLocked(skin));
            if (!skin.gold()) this.skinPrices.put(skin.index(), skin.rarity().cost);
        }
        return this;
    }

    private boolean isCosmeticLocked(OWCosmeticSkin skin) {
        if (this.entity == null) return false;
        return skin.gold() ? this.entity.getLevel() < GOLD_LEVEL : !this.entity.isSkinUnlocked(skin.index());
    }

    private void refreshCosmeticLocks() {
        for (OWCosmeticSkin skin : this.cosmetics.values()) setLockState(skin.index(), isCosmeticLocked(skin));
    }

    private void appendCosmeticButtons() {
        for (OWCosmeticSkin skin : this.cosmetics.values()) {
            List<Button> list = switch (skin.rarity()) {
                case LEGENDARY -> LEGENDARY_SKIN;
                case EPIC -> EPIC_SKIN;
                case RARE -> RARE_SKIN;
                case COMMON -> COMMON_SKIN;
            };
            Button button = this.cosmeticButtons.get(skin.index());
            if (button == null) {
                this.cosmeticButtons.put(skin.index(), createSkinButton(Component.translatable(skin.nameKey()), skin.index(), list));
            } else if (!list.contains(button)) {
                list.add(button);
            }
        }
    }

    private SkinInfo skinInfo(int skinIndex) {
        OWCosmeticSkin skin = this.cosmetics.get(skinIndex);
        if (skin == null) return getSkinInfo(skinIndex);
        return skin.gold() ? SkinInfo.level(skin.nameKey(), skin.descriptionKey(), GOLD_LEVEL)
                : SkinInfo.rarity(skin.nameKey(), skin.descriptionKey(), skin.rarity());
    }

    private int skinIndexOf(Button button) {
        for (Map.Entry<Integer, Button> entry : this.cosmeticButtons.entrySet()) {
            if (entry.getValue() == button) return entry.getKey();
        }
        return getSkinIndexForButton(button);
    }

    protected void initLockedSkins() {
    }

    protected void initSkinPrices() {
    }

    protected void initEntityScale() {
    }

    protected SkinInfo getSkinInfo(int skinIndex) {
        return null;
    }

    protected void prepareGhostEntity(OWEntity ghost) {
    }

    private OWEntity getOrCreatePreviewEntity(int targetSkinIndex) {
        if (previewEntity != null && previewEntitySkinIndex == targetSkinIndex) return previewEntity;

        @SuppressWarnings("unchecked")
        OWEntity ghost = (OWEntity) entity.getType().create(entity.level());
        if (ghost == null) return null;

        try {
            net.minecraft.nbt.CompoundTag nbt = new net.minecraft.nbt.CompoundTag();
            entity.saveWithoutId(nbt);
            nbt.putBoolean("Saddle", false);
            nbt.remove("SaddleItem");
            ghost.load(nbt);
        } catch (Exception ignored) {
        }

        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            try {
                ghost.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
            } catch (Exception ignored) {
            }
        }

        prepareGhostEntity(ghost);
        ghost.changeSkinSilent(targetSkinIndex);
        previewEntity = ghost;
        previewEntitySkinIndex = targetSkinIndex;
        return previewEntity;
    }

    private void discardPreviewEntity() {
        previewEntity = null;
        previewEntitySkinIndex = -1;
    }

    public int getRarityColor(int skinIndex) {
        if (LEGENDARY_SKIN.stream().anyMatch(b -> skinIndexOf(b) == skinIndex)) return 0xfdd85f;
        if (EPIC_SKIN.stream().anyMatch(b -> skinIndexOf(b) == skinIndex)) return 0x9b59b6;
        if (HALLOWEEN_SKIN.stream().anyMatch(b -> skinIndexOf(b) == skinIndex)) return 0xd86a2e;
        if (RARE_SKIN.stream().anyMatch(b -> skinIndexOf(b) == skinIndex)) return 0xf19f60;
        return 0xc4def2;
    }

    public record SkinEntry(int index, SkinInfo info, int rarityColor, int rarityRow) {
    }

    public List<SkinEntry> catalogue() {
        createAndAddButtons();
        List<SkinEntry> entries = new ArrayList<>();
        collectSkins(entries, COMMON_SKIN, 3);
        collectSkins(entries, RARE_SKIN, 2);
        collectSkins(entries, HALLOWEEN_SKIN, 1);
        collectSkins(entries, EPIC_SKIN, 1);
        collectSkins(entries, LEGENDARY_SKIN, 0);
        return entries;
    }

    private void collectSkins(List<SkinEntry> entries, List<Button> buttons, int rarityRow) {
        for (Button button : buttons) {
            int index = skinIndexOf(button);
            SkinInfo info = skinInfo(index);
            if (index >= 0 && info != null) entries.add(new SkinEntry(index, info, getRarityColor(index), rarityRow));
        }
    }

    public static Component getUnlockDescription(SkinInfo info) {
        return switch (info.unlockType) {
            case FREE -> Component.translatable("tooltip.skinUnlockFree");
            case LEVEL -> Component.translatable("tooltip.skinUnlockLevel", info.unlockValue);
            case PRESTIGE -> Component.translatable("tooltip.skinUnlockPrestige", info.unlockValue);
            case QUEST -> Component.translatable("tooltip.skinUnlockQuest",
                    info.questId != -1 ? Component.translatable("skin.unlock.quest." + info.questId) : Component.empty());
        };
    }

    public boolean isLocked(int skinIndex) {
        return lockedSkins.getOrDefault(skinIndex, false);
    }

    public int getSkinPrice(int skinIndex) {
        return skinPrices.getOrDefault(skinIndex, 0);
    }

    public void setLockState(int skinIndex, boolean locked) {
        if (lockedSkins.getOrDefault(skinIndex, false) == locked) return;
        lockedSkins.put(skinIndex, locked);
        updateButtonColors();
        addButtonsToList();
    }

    @Override
    protected void init() {
        super.init();
        int i = (this.width - imageWidth) / 2;
        int j = (this.height - imageHeight) / 2;

        this.buttonList = new OWScreenUtils.ButtonListWidget(
                this.minecraft, LST_W - 4, LST_H,
                j + LST_Y, 20 + SKIN_ROW_GAP, this);
        this.buttonList.setX(i + LST_X + 2);
        createAndAddButtons();
        this.addWidget(this.buttonList);

        equipButton = Button.builder(
                        Component.translatable("tooltip.equipSkin")
                                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x7ddd73)).withBold(true)),
                        btn -> doEquip())
                .bounds(0, 0, 72, 20).build();
        equipButton.visible = false;
        this.addRenderableWidget(equipButton);

        buyButton = Button.builder(Component.empty(), btn -> doBuy())
                .bounds(0, 0, 60, 20).build();
        buyButton.visible = false;
        this.addRenderableWidget(buyButton);

        confirmYesButton = Button.builder(
                        Component.translatable("tooltip.yesButton")
                                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x7ddd73))),
                        btn -> doConfirmBuy())
                .bounds(0, 0, 52, 20).build();
        confirmYesButton.visible = false;
        this.addRenderableWidget(confirmYesButton);

        confirmNoButton = Button.builder(
                        Component.translatable("tooltip.noButton")
                                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xdd4444))),
                        btn -> {
                            confirmingPurchase = false;
                        })
                .bounds(0, 0, 52, 20).build();
        confirmNoButton.visible = false;
        this.addRenderableWidget(confirmNoButton);

        initEntityScale();

        tabsRenderer.init(this.width, this.height, imageWidth, imageHeight, entity, this::addWidget);
        tabsRenderer.setActiveTab(OWTabsRenderer.Tab.COSMETICS);
    }

    private void doEquip() {
        if (selectedSkinIndex == -1 || isLocked(selectedSkinIndex) || entity == null) return;
        entity.changeSkin(selectedSkinIndex, true);
        OWNetworkHandler.sendToServer(new OWVariantsSkinsPacket(selectedSkinIndex));
    }

    private void doBuy() {
        if (selectedSkinIndex == -1 || !isLocked(selectedSkinIndex) || entity == null) return;
        int price = getSkinPrice(selectedSkinIndex);
        if (price > 0 && net.tiew.operationWild.networking.ClientCoinData.wildCoins >= price) confirmingPurchase = true;
        else showLockedMessage(price);
    }

    private void doConfirmBuy() {
        confirmingPurchase = false;
        if (entity == null || selectedSkinIndex == -1) return;
        entity.level().playSound(
                Minecraft.getInstance().player,
                Minecraft.getInstance().player.blockPosition(),
                SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                SoundSource.MASTER, 0.5f, 1.2f);
        buySkin(selectedSkinIndex, getSkinPrice(selectedSkinIndex));
    }

    protected Button createSkinButton(Component text, int skinIndex, List<Button> list) {
        Button button = Button.builder(
                        text.copy().setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF)).withBold(true)),
                        btn -> onSkinButtonPressed(skinIndex))
                .width(LST_W - 8).build();
        list.add(button);
        return button;
    }

    protected void createAndAddButtons() {
        LEGENDARY_SKIN.clear();
        EPIC_SKIN.clear();
        HALLOWEEN_SKIN.clear();
        RARE_SKIN.clear();
        COMMON_SKIN.clear();
        updateButtonColors();
        addButtonsToList();
    }

    protected void addButtonsToList() {
        if (this.buttonList == null) return;
        this.buttonList.clearEntries();
        addCategoryGroup(buildLegendaryOrdered());
        addCategoryGroup(HALLOWEEN_SKIN);
        addCategoryGroup(EPIC_SKIN);
        addCategoryGroup(RARE_SKIN);
        addCategoryGroup(COMMON_SKIN);
    }

    private void addCategoryGroup(List<Button> buttons) {
        if (buttons.isEmpty()) return;
        for (Button btn : buttons) {
            int idx = skinIndexOf(btn);
            if (idx != -1)
                this.buttonList.addButtonEntry(new OWScreenUtils.ButtonListWidget.ButtonEntry(btn, idx, this));
        }
    }

    private List<Button> buildLegendaryOrdered() {
        List<Button> ordered = new ArrayList<>(LEGENDARY_SKIN);
        Button skin1 = ordered.stream().filter(b -> skinIndexOf(b) == 1).findFirst().orElse(null);
        if (skin1 != null) {
            ordered.remove(skin1);
            ordered.add(skin1);
        }
        this.cosmetics.values().stream().filter(OWCosmeticSkin::gold).map(skin -> this.cosmeticButtons.get(skin.index())).forEach(button -> {
            if (ordered.remove(button)) ordered.add(button);
        });
        return ordered;
    }

    protected void updateButtonColors() {
        appendCosmeticButtons();
        tintButtons(LEGENDARY_SKIN, 0xfdd85f);
        tintButtons(HALLOWEEN_SKIN, 0xd86a2e);
        tintButtons(EPIC_SKIN, 0x9b59b6);
        tintButtons(RARE_SKIN, 0xf19f60);
        tintButtons(COMMON_SKIN, 0xc4def2);
    }

    private void tintButtons(List<Button> list, int color) {
        for (Button btn : list) {
            int idx = skinIndexOf(btn);
            btn.setMessage(btn.getMessage().copy().setStyle(
                    Style.EMPTY.withColor(TextColor.fromRgb(isLocked(idx) ? 0x777777 : color)).withBold(true)));
        }
    }

    protected int getSkinIndexForButton(Button button) {
        return -1;
    }

    protected void onSkinButtonPressed(int skinIndex) {
        confirmingPurchase = false;
        if (this.selectedSkinIndex == skinIndex) {
            this.selectedSkinIndex = -1;
            discardPreviewEntity();
        } else {
            this.selectedSkinIndex = skinIndex;
        }
    }

    public static void buySkin(int skinIndex, int price) {
        OWNetworkHandler.sendToServer(new SkinBuyingPacket(price, skinIndex));
        Minecraft.getInstance().player.displayClientMessage(
                Component.translatable("skin.unlocked.message").withStyle(ChatFormatting.GREEN), false);
    }

    private void showLockedMessage(int price) {
        Minecraft.getInstance().player.displayClientMessage(
                Component.translatable(price > 0 ? "skin.locked.message.prestige" : "skin.locked.message")
                        .withStyle(ChatFormatting.RED), false);
    }

    @Override
    public void onClose() {
        discardPreviewEntity();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.xMouse = mouseX;
        this.yMouse = mouseY;

        int i = (this.width - imageWidth) / 2;
        int j = (this.height - imageHeight) / 2;

        boolean showEquip = selectedSkinIndex != -1 && !isLocked(selectedSkinIndex)
                && entity != null && selectedSkinIndex != entity.getSkinIndex();
        boolean showBuy = selectedSkinIndex != -1 && isLocked(selectedSkinIndex)
                && getSkinPrice(selectedSkinIndex) > 0;

        equipButton.visible = false;
        buyButton.visible = false;
        confirmYesButton.visible = false;
        confirmNoButton.visible = false;

        // Assombrit le monde derrière (même rendu que l'inventaire / la tribu).
        this.renderBackground(g, mouseX, mouseY, partial);
        super.render(g, mouseX, mouseY, partial);

        g.blit(BG_TEXTURE, i, j, 0, 0, imageWidth, imageHeight);
        if (selectedSkinIndex != -1)
            g.blit(BG_2_TEXTURE, i + imageHeight + 9, j - 25, 0, 0, 121, 233);

        tabsRenderer.renderTabs(g, this.font, entity, i, j, mouseX, mouseY);

        renderLeftPanel(g, i, j);
        renderRightPanel(g, i, j, mouseX, mouseY);

        this.buttonList.render(g, mouseX, mouseY, partial);

        int btnCX = i + DET_X + DET_W / 2;
        int btnBottom = j - 25 + 233 - 20 - 5;

        equipButton.setX(btnCX - 36);
        equipButton.setY(btnBottom);
        buyButton.setX(btnCX - 30);
        buyButton.setY(btnBottom);
        confirmYesButton.setX(btnCX - 55);
        confirmYesButton.setY(btnBottom);
        confirmNoButton.setX(btnCX + 3);
        confirmNoButton.setY(btnBottom);

        if (showEquip) {
            equipButton.visible = true;
            equipButton.render(g, mouseX, mouseY, partial);
        }
        if (showBuy && !confirmingPurchase) {
            buyButton.visible = true;
            buyButton.render(g, mouseX, mouseY, partial);
            renderBuyButtonContent(g, getSkinPrice(selectedSkinIndex));
        }
        if (showBuy && confirmingPurchase)
            renderConfirmationOverlay(g, i, j, mouseX, mouseY, partial);

        addTooltipsToButtons();
        updateLockStates();
        refreshCosmeticLocks();
    }

    private void renderLeftPanel(GuiGraphics g, int i, int j) {
        if (entity == null) return;

        // Titre "Cosmétiques" en haut à gauche.
        g.drawString(this.font, Component.translatable("tooltip.cosmetics"), i + LST_X, j + 6, 0xFFFFFF);

        // Monnaie alignée à droite : icône tout à droite, nombre juste à sa gauche (aligné à droite).
        int coinStr = net.tiew.operationWild.networking.ClientCoinData.wildCoins;
        String coinText = String.valueOf(coinStr);
        int coinIconX = i + LST_X + LST_W - 11;
        int coinIconY = j + 5;
        g.blit(COIN_TEXTURE, coinIconX, coinIconY, 10, 10, 0f, 0f, 16, 16, 16, 16);
        int numRightEdge = coinIconX - 2;
        g.drawString(this.font, coinText, numRightEdge - this.font.width(coinText), (int) (j + 6.5f),
                net.tiew.operationWild.networking.ClientCoinData.COLOR);

        int fx = i + LST_X;
        int fy = j + LST_Y + LST_H + 3;
        int fw = LST_W;
        int currentSkin = entity.getSkinIndex();
        int rc = getRarityColor(currentSkin);

        g.fill(fx, fy, fx + fw, fy + STRIP_H, 0xBB08080F);
        g.fill(fx, fy, fx + 2, fy + STRIP_H, rc | 0xFF000000);
        g.fill(fx, fy, fx + fw, fy + 1, 0xFF2A2A2A);

        net.tiew.operationWild.entity.client.model.BoaModel.RENDER_FULL_BODY = true;
        net.tiew.operationWild.entity.client.model.CrocodileModel.RENDER_FULL_BODY = true;
        net.tiew.operationWild.entity.client.render.OWEntityRenderer.SUPPRESS_INFO_IN_GUI = true;
        try {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g, fx + 2, fy + 1, fx + 22, fy + STRIP_H - 1,
                    Math.min(entityScale / 4 + 3, 13), 0.04f,
                    xMouse, yMouse, entity);
        } finally {
            net.tiew.operationWild.entity.client.model.BoaModel.RENDER_FULL_BODY = false;
            net.tiew.operationWild.entity.client.model.CrocodileModel.RENDER_FULL_BODY = false;
            net.tiew.operationWild.entity.client.render.OWEntityRenderer.SUPPRESS_INFO_IN_GUI = false;
        }

        g.fill(fx + 24, fy + 4, fx + 25, fy + STRIP_H - 4, 0xFF252525);

        SkinInfo info = skinInfo(currentSkin);
        Component nameComp = info != null
                ? Component.translatable(info.nameKey).setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rc)).withBold(true))
                : Component.empty();

        g.drawString(this.font,
                Component.translatable("tooltip.currentSkin")
                        .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x555555)).withItalic(true)),
                fx + 28, fy + 4, 0x555555);

        int nameW = this.font.width(nameComp);
        int maxW = fw - 30;
        if (nameW > maxW) {
            float s = (float) maxW / nameW;
            g.pose().pushPose();
            g.pose().translate(fx + 28, fy + 14, 0);
            g.pose().scale(s, s, 1f);
            g.drawString(this.font, nameComp, 0, 0, rc);
            g.pose().popPose();
        } else {
            g.drawString(this.font, nameComp, fx + 28, fy + 14, rc);
        }
    }

    private void renderRightPanel(GuiGraphics g, int i, int j, int mouseX, int mouseY) {
        int px = i + DET_X;
        int py = j + DET_Y;
        int pw = DET_W;

        if (selectedSkinIndex == -1) return;

        SkinInfo info = skinInfo(selectedSkinIndex);
        if (info == null) return;
        int rc = getRarityColor(selectedSkinIndex);

        g.fill(px, py, px + pw, py + 3, rc | 0xFF000000);
        g.fill(px, py + 3, px + pw, py + 4, (0x55 << 24) | (rc & 0x00FFFFFF));

        int prevTop = py + 5;
        int prevBottom = py + PREV_H;
        g.fill(px + 2, prevTop, px + pw - 2, prevBottom, 0x22FFFFFF);
        g.fill(px + 2, prevTop, px + pw - 2, prevTop + 1, 0xFF3A3A3A);
        g.fill(px + 2, prevBottom - 1, px + pw - 2, prevBottom, 0xFF3A3A3A);

        OWEntity ghost = getOrCreatePreviewEntity(selectedSkinIndex);
        if (ghost != null) {
            int ps = Math.min(Math.max((int) (entityScale * 0.75f), 18), 44);

            g.enableScissor(px + 2, prevTop, px + pw - 2, prevBottom);
            // Boa entier (tete + corps) dans la preview : la queue multipart n'existe pas
            // dans le GUI, donc on demande au BoaModel d'afficher le corps complet.
            // Le boa entier est long : on le retrecit un peu et on le remonte un peu pour
            // qu'il tienne dans l'apercu (valeurs a ajuster a l'oeil).
            boolean isBoa = "BoaEntity".equals(ghost.getClass().getSimpleName());
            int previewScale = isBoa ? Math.round(ps * 0.85f) : ps;
            int boaUp = isBoa ? 6 : 0;
            net.tiew.operationWild.entity.client.model.BoaModel.RENDER_FULL_BODY = true;
            net.tiew.operationWild.entity.client.model.CrocodileModel.RENDER_FULL_BODY = true;
            net.tiew.operationWild.entity.client.render.OWEntityRenderer.SUPPRESS_INFO_IN_GUI = true;
            try {
                InventoryScreen.renderEntityInInventoryFollowsMouse(
                        g, px + 2, prevTop + 6 - boaUp, px + pw - 2, prevBottom - 2 - boaUp,
                        previewScale, 0.08f, mouseX, mouseY, ghost);
            } finally {
                net.tiew.operationWild.entity.client.model.BoaModel.RENDER_FULL_BODY = false;
                net.tiew.operationWild.entity.client.model.CrocodileModel.RENDER_FULL_BODY = false;
                net.tiew.operationWild.entity.client.render.OWEntityRenderer.SUPPRESS_INFO_IN_GUI = false;
            }
            g.disableScissor();
        }

        Component previewLabel = Component.translatable("tooltip.skinPreview")
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x555555)).withItalic(true));
        g.drawString(this.font, previewLabel,
                px + pw / 2 - this.font.width(previewLabel) / 2, prevTop + 2, 0x555555);

        int curY = prevBottom + 5;

        Component nameComp = Component.translatable(info.nameKey)
                .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(rc)).withBold(true));
        // Nom replié sur la largeur du panneau, comme sa description juste dessous. Écrit d'un seul
        // tenant, « Crocodile Par Défaut » en gras dépasse les cent pixels du cadre et débordait des
        // deux côtés — et rien ne garantit qu'une traduction soit plus courte que le français.
        for (FormattedCharSequence nameLine : this.font.split(nameComp, pw - 8)) {
            g.drawString(this.font, nameLine, px + pw / 2 - this.font.width(nameLine) / 2, curY, rc);
            curY += 9;
        }
        curY += 3;

        g.fill(px + 4, curY, px + pw - 4, curY + 1, (0x77 << 24) | (rc & 0x00FFFFFF));
        curY += 5;

        for (FormattedCharSequence line : this.font.split(Component.translatable(info.descriptionKey), pw - 8)) {
            g.drawString(this.font, line, px + pw / 2 - this.font.width(line) / 2, curY, 0xBBBBBB);
            curY += 8;
        }

        curY += OBTAIN_Y_GAP;
        g.fill(px + OBTAIN_X_PAD, curY, px + DET_W - OBTAIN_X_PAD, curY + 1, 0xFF333333);
        curY += 5;

        if (confirmingPurchase) {
            Component question = Component.translatable("tooltip.confirmationBuyingSkin")
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xCCCCCC)));
            for (FormattedCharSequence line : this.font.split(question, OBTAIN_W)) {
                g.drawString(this.font, line, px + pw / 2 - this.font.width(line) / 2, curY, 0xCCCCCC);
                curY += OBTAIN_LINE_H;
            }
        } else {
            Component obtLabel = Component.translatable("tooltip.skinObtention")
                    .setStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x777777)).withItalic(true));
            g.drawString(this.font, obtLabel, px + pw / 2 - this.font.width(obtLabel) / 2, curY, 0x777777);
            curY += OBTAIN_LBL_H;

            for (FormattedCharSequence line : this.font.split(getUnlockDescription(info), OBTAIN_W)) {
                g.drawString(this.font, line, px + pw / 2 - this.font.width(line) / 2, curY, 0xDDDDDD);
                curY += OBTAIN_LINE_H;
            }
        }

        curY += 4;
        g.fill(px + OBTAIN_X_PAD, curY, px + DET_W - OBTAIN_X_PAD, curY + 1, 0xFF333333);

        if (info.unlockType == SkinInfo.UnlockType.QUEST && info.questId != -1 && entity != null) {
            CosmeticsQuest quest = CosmeticsQuestsRegistry.getById(info.questId);
            if (quest != null) {
                curY += 8;
                boolean completed = quest.isCompleted(entity.getUUID());
                float frac = Math.max(0f, Math.min(quest.getProgressFraction(entity.getUUID()), 1f));
                int barX = px + 6;
                int barW = pw - 12;
                // Assez haute pour porter son propre chiffre : le pourcentage se lit AU MILIEU de la
                // jauge, il faut donc que les neuf pixels d'une ligne de texte y tiennent. Une barre
                // de quatre pixels ne laissait d'autre choix que de l'écrire à côté.
                int barH = 11;
                g.fill(barX - 1, curY - 1, barX + barW + 1, curY + barH + 1, 0xFF2A2A2A);
                g.fill(barX, curY, barX + barW, curY + barH, 0xFF111111);
                // Une progression entamée doit se voir : sans ce plancher, tout ce qui n'atteint pas
                // un pixel plein s'arrondissait à zéro et la barre restait obstinément vide.
                int fillW = frac > 0f ? Math.max(1, Math.round(barW * frac)) : 0;
                if (fillW > 0)
                    g.fill(barX, curY, barX + fillW, curY + barH, completed ? 0xFF44CC66 : 0xFFE8901A);

                // Blanc et ombré : le chiffre chevauche à la fois le remplissage et le fond vide, et
                // doit rester lisible sur les deux.
                Component pctText = Component.translatable("tooltip.skinQuestProgress",
                        Math.round(frac * 100f));
                g.drawString(this.font, pctText,
                        px + pw / 2 - this.font.width(pctText) / 2,
                        curY + (barH - this.font.lineHeight) / 2 + 1, 0xFFFFFF, true);
                curY += barH;
            }
        }
    }

    private void renderConfirmationOverlay(GuiGraphics g, int i, int j, int mouseX, int mouseY, float partial) {
        confirmYesButton.visible = true;
        confirmNoButton.visible = true;
        confirmYesButton.render(g, mouseX, mouseY, partial);
        confirmNoButton.render(g, mouseX, mouseY, partial);
    }

    private void renderBuyButtonContent(GuiGraphics g, int price) {
        // Le bouton vanilla gris biseauté est déjà dessiné par buyButton.render() (cohérent avec les
        // boutons Équiper / Oui-Non) ; on ne fait qu'ajouter le contenu lisible par-dessus.
        boolean canAfford = net.tiew.operationWild.networking.ClientCoinData.wildCoins >= price;

        int bx = buyButton.getX();
        int by = buyButton.getY();
        int bw = buyButton.getWidth();
        int bh = buyButton.getHeight();

        // Prix en blanc gras + ombre (rouge si pas assez de Pièces Sauvages) → contraste fort sur le gris.
        Component priceComp = Component.literal(String.valueOf(price)).withStyle(Style.EMPTY.withBold(true));
        int totalW = 11 + 3 + this.font.width(priceComp);
        int startX = bx + (bw - totalW) / 2;
        g.blit(COIN_TEXTURE, startX, by + (bh - 11) / 2, 11, 11, 0f, 0f, 16, 16, 16, 16);
        int priceColor = canAfford ? 0xFFFFFF : 0xE05B5B;
        g.drawString(this.font, priceComp, startX + 14, by + (bh - 8) / 2, priceColor, true);
    }

    protected void addTooltipsToButtons() {
    }

    protected void updateLockStates() {
    }
}