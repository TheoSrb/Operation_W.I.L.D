package net.tiew.operationWild.screen.entity.skins;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.screen.entity.OWSkinsInterface;

@OnlyIn(Dist.CLIENT)
public class OWCosmeticSkinsScreen extends OWSkinsInterface {

    private static final int ORCA_GOLD_INDEX = 1;
    private static final int ORCA_GOLD_LEVEL = 50;

    private final String species;
    private final int defaultIndex;
    private final int scale;
    private Button defaultButton;
    private Button orcaGoldButton;

    public OWCosmeticSkinsScreen(String species, int defaultIndex, int scale) {
        super();
        this.species = species;
        this.defaultIndex = defaultIndex;
        this.scale = scale;
        this.lockedSkins.put(defaultIndex, false);
    }

    private String defaultKey() {
        return "skin.ow." + this.species + ".default";
    }

    @Override
    protected void prepareGhostEntity(OWEntity ghost) {
        ghost.setSaddle(false);
    }

    @Override
    protected SkinInfo getSkinInfo(int skinIndex) {
        if (skinIndex == this.defaultIndex) return SkinInfo.free(defaultKey(), defaultKey() + ".desc");
        if (skinIndex == ORCA_GOLD_INDEX && this.species.equals("orca")) {
            return SkinInfo.level("skin.ow.orca.gold", "skin.ow.orca.gold.desc", ORCA_GOLD_LEVEL);
        }
        return null;
    }

    @Override
    protected void initEntityScale() {
        this.entityScale = this.scale;
    }

    @Override
    protected void createAndAddButtons() {
        LEGENDARY_SKIN.clear();
        EPIC_SKIN.clear();
        HALLOWEEN_SKIN.clear();
        RARE_SKIN.clear();
        COMMON_SKIN.clear();

        this.defaultButton = createSkinButton(Component.translatable(defaultKey()), this.defaultIndex, COMMON_SKIN);
        this.orcaGoldButton = this.species.equals("orca")
                ? createSkinButton(Component.translatable("skin.ow.orca.gold"), ORCA_GOLD_INDEX, LEGENDARY_SKIN) : null;

        updateButtonColors();
        addButtonsToList();
    }

    @Override
    protected int getSkinIndexForButton(Button button) {
        if (button == this.defaultButton) return this.defaultIndex;
        return button != null && button == this.orcaGoldButton ? ORCA_GOLD_INDEX : -1;
    }

    @Override
    protected void updateLockStates() {
        if (this.entity instanceof OrcaEntity) setLockState(ORCA_GOLD_INDEX, this.entity.getLevel() < ORCA_GOLD_LEVEL);
    }
}
