package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementTree;
import net.tiew.operationWild.advancements.OWAdvancements;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

@Mixin(AdvancementTree.class)
public class AdvancementTabOrderMixin {

    @ModifyExpressionValue(method = "setListener", at = @At(value = "FIELD", target = "Lnet/minecraft/advancements/AdvancementTree;roots:Ljava/util/Set;", opcode = Opcodes.GETFIELD))
    private Set<AdvancementNode> ow$orderCategories(Set<AdvancementNode> roots) {
        Iterator<AdvancementNode> categories = roots.stream()
                .filter(root -> OWAdvancements.CATEGORIES.contains(root.holder().id()))
                .sorted(Comparator.comparingInt(root -> OWAdvancements.CATEGORIES.indexOf(root.holder().id())))
                .iterator();
        Set<AdvancementNode> ordered = new LinkedHashSet<>();
        for (AdvancementNode root : roots) {
            ordered.add(OWAdvancements.CATEGORIES.contains(root.holder().id()) ? categories.next() : root);
        }
        return ordered;
    }
}
