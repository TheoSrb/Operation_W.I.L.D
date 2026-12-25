package net.tiew.operationWild.mixin;

import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(PartDefinition.class)
public interface PartDefinitionAccessor {

    @Accessor("children")
    Map<String, PartDefinition> ow$children();
}
