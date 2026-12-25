package net.tiew.operationWild.entity.skin;

import net.tiew.operationWild.screen.entity.SkinRarity;
import org.jetbrains.annotations.Nullable;

public record OWCosmeticSkin(String species, int index, String id, SkinRarity rarity, @Nullable OWSkinTheme theme,
                             boolean gold, boolean reworked) {

    public String modelId() {
        return this.species + "_" + this.id;
    }

    public String nameKey() {
        return "skin.ow." + this.species + "." + this.id;
    }

    public String descriptionKey() {
        return nameKey() + ".desc";
    }

    public boolean legendary() {
        return this.rarity == SkinRarity.LEGENDARY;
    }
}
