package net.tiew.operationWild.screen.entity;

import net.minecraft.world.entity.EntityType;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.screen.entity.skins.BoaSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.CassowarySkinsScreen;
import net.tiew.operationWild.screen.entity.skins.PrayingMantisSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.CentipedeSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.SpiderCrabSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.EmperorScorpionSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.MooseSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.BuffaloSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.CrocodileSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.ElephantSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.FennecSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.GorillaSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.HammerheadSharkSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.HippopotamusSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.JellyfishSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.KangarooSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.KodiakSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.KomodoDragonSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.LionSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.MantaSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.MoleSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.OWCosmeticSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.OarfishSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.OrangutanSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.RedPandaSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.RhinocerosSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.SlothSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.TigerSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.VultureSkinsScreen;
import net.tiew.operationWild.screen.entity.skins.WalrusSkinsScreen;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class OWSkinScreens {

    private static final class Table {
        private static final Map<EntityType<?>, Supplier<OWSkinsInterface>> SCREENS = new HashMap<>();

        static {
            SCREENS.put(OWEntityRegistry.KODIAK.get(), KodiakSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.TIGER.get(), TigerSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.CROCODILE.get(), CrocodileSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.BOA.get(), BoaSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.KANGAROO.get(), KangarooSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.ELEPHANT.get(), ElephantSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.GORILLA.get(), GorillaSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.HIPPOPOTAMUS.get(), HippopotamusSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.LION.get(), LionSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.RHINOCEROS.get(), RhinocerosSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.WALRUS.get(), WalrusSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.MANTA.get(), MantaSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.OARFISH.get(), OarfishSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.SLOTH.get(), SlothSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.JELLYFISH.get(), JellyfishSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.ORANGUTAN.get(), OrangutanSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.MOLE.get(), MoleSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.FENNEC.get(), FennecSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.HAMMERHEAD_SHARK.get(), HammerheadSharkSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.VULTURE.get(), VultureSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.KOMODO_DRAGON.get(), KomodoDragonSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.CASSOWARY.get(), CassowarySkinsScreen::new);
            SCREENS.put(OWEntityRegistry.PRAYING_MANTIS.get(), PrayingMantisSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.CENTIPEDE.get(), CentipedeSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.SPIDER_CRAB.get(), SpiderCrabSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.EMPEROR_SCORPION.get(), EmperorScorpionSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.MOOSE.get(), MooseSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.BUFFALO.get(), BuffaloSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.RED_PANDA.get(), RedPandaSkinsScreen::new);
            SCREENS.put(OWEntityRegistry.ORCA.get(), () -> new OWCosmeticSkinsScreen("orca", 7, 24));
            SCREENS.put(OWEntityRegistry.COLOSSAL_SQUID.get(), () -> new OWCosmeticSkinsScreen("colossal_squid", 0, 12));
            SCREENS.put(OWEntityRegistry.WHALE.get(), () -> new OWCosmeticSkinsScreen("whale", 1, 8));
            SCREENS.put(OWEntityRegistry.GIRAFFE.get(), () -> new OWCosmeticSkinsScreen("giraffe", 1, 18));
            SCREENS.put(OWEntityRegistry.PEACOCK.get(), () -> new OWCosmeticSkinsScreen("peacock", 1, 40));
            SCREENS.put(OWEntityRegistry.CHAMELEON.get(), () -> new OWCosmeticSkinsScreen("chameleon", 0, 44));
            SCREENS.put(OWEntityRegistry.CONDOR.get(), () -> new OWCosmeticSkinsScreen("condor", 0, 36));
            SCREENS.put(OWEntityRegistry.TARANTULA.get(), () -> new OWCosmeticSkinsScreen("tarantula", 0, 44));
            SCREENS.put(OWEntityRegistry.TOUCAN.get(), () -> new OWCosmeticSkinsScreen("toucan", 0, 50));
            SCREENS.put(OWEntityRegistry.GOBLIN_SHARK.get(), () -> new OWCosmeticSkinsScreen("goblin_shark", 0, 22));
            SCREENS.put(OWEntityRegistry.ANGLERFISH.get(), () -> new OWCosmeticSkinsScreen("anglerfish", 0, 46));
            SCREENS.put(OWEntityRegistry.BATHYNOME.get(), () -> new OWCosmeticSkinsScreen("bathynome", 0, 48));
            SCREENS.put(OWEntityRegistry.PORCUPINE.get(), () -> new OWCosmeticSkinsScreen("porcupine", 0, 46));
            SCREENS.put(OWEntityRegistry.OWL.get(), () -> new OWCosmeticSkinsScreen("owl", 0, 50));
        }
    }

    private static final Map<EntityType<?>, List<OWSkinsInterface.SkinEntry>> CATALOGUES = new HashMap<>();

    private OWSkinScreens() {
    }

    public static @Nullable OWSkinsInterface create(EntityType<?> type) {
        Supplier<OWSkinsInterface> screen = Table.SCREENS.get(type);
        return screen == null ? null : screen.get().withCosmeticsOf(type);
    }

    public static List<OWSkinsInterface.SkinEntry> catalogue(EntityType<?> type) {
        return CATALOGUES.computeIfAbsent(type, key -> {
            OWSkinsInterface screen = create(key);
            return screen == null ? List.of() : screen.catalogue();
        });
    }
}
