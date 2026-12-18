package net.tiew.operationWild.entity.resurrection;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

public final class OWRitualWavePlanner {

    private OWRitualWavePlanner() {}

    public static final int MAX_FOES_PER_WAVE = 14;
    public static final int MAX_ELITES = 4;

    public record Entry(OWRitualFoe foe, OWRitualElite elite) {}

    public record Plan(int threat, List<Entry> entries, OWRitualGuardian guardian, double healthBonus, double damageBonus) {
        public int eliteCount() {
            int n = 0;
            for (Entry e : entries) if (e.elite() != null) n++;
            return n;
        }

        public int size() {
            return entries.size() + (guardian != null ? 1 : 0);
        }
    }

    public static int threat(int tier, int wave, int totalWaves) {
        float progress = totalWaves <= 1 ? 1f : (float) wave / (totalWaves - 1);
        return Mth.clamp(1 + Mth.floor((tier - 1) * 0.6f + progress * 2.5f), 1, 5);
    }

    public static int displayedThreat(int tier, int totalWaves) {
        return threat(tier, totalWaves - 1, totalWaves);
    }

    public static float budget(int tier, int wave) {
        return 3f + 2f * wave + 1.5f * (tier - 1) + 0.3f * wave * (tier - 1);
    }

    public static int eliteCount(int tier, int wave) {
        if (wave < 2) return 0;
        return Math.min(MAX_ELITES, 1 + (wave - 2) / 2 + (tier >= 4 ? 1 : 0));
    }

    public static Plan plan(RandomSource rng, int tier, int wave, int totalWaves, boolean guardianWave) {
        int threat = threat(tier, wave, totalWaves);
        float remaining = budget(tier, wave);
        if (guardianWave) remaining *= 0.6f;
        List<OWRitualFoe> picked = new ArrayList<>();

        OWRitualFoe headliner = pickWeighted(rng, threat, remaining, true);
        if (headliner != null) {
            picked.add(headliner);
            remaining -= headliner.cost();
        }
        while (picked.size() < MAX_FOES_PER_WAVE) {
            OWRitualFoe foe = pickWeighted(rng, threat, remaining, false);
            if (foe == null) break;
            picked.add(foe);
            remaining -= foe.cost();
        }
        if (picked.isEmpty()) picked.add(OWRitualFoe.ZOMBIE);

        int elites = Math.min(eliteCount(tier, wave), picked.size());
        List<Entry> entries = new ArrayList<>(picked.size());
        OWRitualElite[] affixes = OWRitualElite.values();
        for (int i = 0; i < picked.size(); i++) {
            OWRitualElite elite = i < elites ? affixes[rng.nextInt(affixes.length)] : null;
            entries.add(new Entry(picked.get(i), elite));
        }
        java.util.Collections.shuffle(entries, new java.util.Random(rng.nextLong()));

        double health = 0.08 * wave + 0.10 * (tier - 1);
        double damage = 0.05 * wave + 0.07 * (tier - 1);
        OWRitualGuardian guardian = guardianWave ? OWRitualGuardian.forTier(tier) : null;
        return new Plan(threat, entries, guardian, health, damage);
    }

    private static OWRitualFoe pickWeighted(RandomSource rng, int threat, float budget, boolean topOnly) {
        float total = 0f;
        float[] weights = new float[OWRitualFoe.values().length];
        for (OWRitualFoe foe : OWRitualFoe.values()) {
            if (foe.threat() > threat || foe.cost() > budget + 0.01f) continue;
            if (topOnly && foe.threat() != threat) continue;
            float w = 1f;
            if (foe.threat() == threat) w += 2f;
            else if (foe.threat() == threat - 1) w += 1f;
            weights[foe.ordinal()] = w;
            total += w;
        }
        if (total <= 0f) return null;
        float roll = rng.nextFloat() * total;
        for (OWRitualFoe foe : OWRitualFoe.values()) {
            roll -= weights[foe.ordinal()];
            if (weights[foe.ordinal()] > 0f && roll <= 0f) return foe;
        }
        return null;
    }
}
