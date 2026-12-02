package net.tiew.operationWild.screen.entity.skins;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.entity.animals.flying.VultureEntity;
import net.tiew.operationWild.screen.entity.OWSkinsInterface;

@OnlyIn(Dist.CLIENT)
public class VultureSkinsScreen extends OWSkinsInterface {

    private Button skinButton0;

    public VultureSkinsScreen() { super(); }

    @Override
    protected SkinInfo getSkinInfo(int skinIndex) {
        return skinIndex == VultureEntity.DEFAULT_SKIN_INDEX
                ? SkinInfo.free("tooltip.vultureSkin0", "tooltip.vultureSkin0.desc")
                : null;
    }

    @Override
    protected void initEntityScale() {
        if (this.entity != null && "VultureEntity".equals(this.entity.getClass().getSimpleName())) {
            entityScale = (int) (30 * 2.0f);
        }
    }

    @Override
    protected void initLockedSkins() {
        lockedSkins.put(VultureEntity.DEFAULT_SKIN_INDEX, false);
    }

    @Override
    protected void initSkinPrices() {
    }

    @Override
    protected void createAndAddButtons() {
        LEGENDARY_SKIN.clear();
        EPIC_SKIN.clear();
        HALLOWEEN_SKIN.clear();
        RARE_SKIN.clear();
        COMMON_SKIN.clear();

        skinButton0 = createSkinButton(Component.translatable("tooltip.vultureSkin0"), VultureEntity.DEFAULT_SKIN_INDEX, COMMON_SKIN);

        updateButtonColors();
        addButtonsToList();
    }

    @Override
    protected int getSkinIndexForButton(Button button) {
        return button == skinButton0 ? VultureEntity.DEFAULT_SKIN_INDEX : -1;
    }

    @Override
    protected void addTooltipsToButtons() {
    }

    @Override
    protected void updateLockStates() {
    }
}
