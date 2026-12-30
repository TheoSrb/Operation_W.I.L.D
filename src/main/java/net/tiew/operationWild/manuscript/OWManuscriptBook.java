package net.tiew.operationWild.manuscript;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class OWManuscriptBook {

    static final Codec<OWManuscriptBook> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, OWManuscriptPage.CODEC).fieldOf("pages").forGetter(book -> book.pages),
            OWManuscriptCompanion.CODEC.listOf().fieldOf("companions").forGetter(book -> List.copyOf(book.companions.values())),
            UUIDUtil.CODEC.listOf().fieldOf("tamed").forGetter(book -> List.copyOf(book.tamed)),
            Codec.STRING.listOf().fieldOf("bosses").forGetter(book -> List.copyOf(book.bosses)),
            ResourceLocation.CODEC.listOf().optionalFieldOf("biomes", List.of()).forGetter(book -> List.copyOf(book.biomes)),
            Codec.STRING.listOf().optionalFieldOf("vehicles", List.of()).forGetter(book -> List.copyOf(book.vehicles)),
            ResourceLocation.CODEC.listOf().optionalFieldOf("upgrades", List.of()).forGetter(book -> List.copyOf(book.upgrades)),
            Codec.STRING.listOf().fieldOf("news").forGetter(book -> List.copyOf(book.news)),
            ResourceLocation.CODEC.listOf().optionalFieldOf("plans", List.of()).forGetter(book -> List.copyOf(book.plans)),
            OWFoundNote.CODEC.listOf().optionalFieldOf("notes", List.of()).forGetter(book -> List.copyOf(book.notes.values())),
            Codec.STRING.listOf().optionalFieldOf("picked_notes", List.of()).forGetter(book -> List.copyOf(book.pickedNotes))
    ).apply(instance, OWManuscriptBook::new));

    final Map<String, OWManuscriptPage> pages = new HashMap<>();
    final Map<UUID, OWManuscriptCompanion> companions = new LinkedHashMap<>();
    final Set<UUID> tamed = new LinkedHashSet<>();
    final Set<String> bosses = new LinkedHashSet<>();
    final Set<ResourceLocation> biomes = new LinkedHashSet<>();
    final Set<String> vehicles = new LinkedHashSet<>();
    final Set<ResourceLocation> upgrades = new LinkedHashSet<>();
    final Set<String> news = new LinkedHashSet<>();
    final Set<ResourceLocation> plans = new LinkedHashSet<>();
    final Map<String, OWFoundNote> notes = new LinkedHashMap<>();
    final Set<String> pickedNotes = new LinkedHashSet<>();

    OWManuscriptBook() {
    }

    private OWManuscriptBook(Map<String, OWManuscriptPage> pages, List<OWManuscriptCompanion> companions, List<UUID> tamed,
                             List<String> bosses, List<ResourceLocation> biomes, List<String> vehicles,
                             List<ResourceLocation> upgrades, List<String> news, List<ResourceLocation> plans, List<OWFoundNote> notes,
                             List<String> pickedNotes) {
        this.pages.putAll(pages);
        companions.forEach(companion -> this.companions.put(companion.uuid(), companion));
        this.tamed.addAll(tamed);
        this.bosses.addAll(bosses);
        this.biomes.addAll(biomes);
        this.vehicles.addAll(vehicles);
        this.upgrades.addAll(upgrades);
        this.news.addAll(news);
        this.plans.addAll(plans);
        notes.forEach(note -> this.notes.put(note.id(), note));
        this.pickedNotes.addAll(pickedNotes);
        this.pickedNotes.addAll(this.notes.keySet());
    }

    List<OWManuscriptCompanion> companionList() {
        return new ArrayList<>(companions.values());
    }
}
