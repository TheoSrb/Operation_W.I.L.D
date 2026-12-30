package net.tiew.operationWild.entity.config;

import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.GlowSquid;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.animal.Panda;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.terrestrial.BoaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity;
import net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;

import java.util.List;

/**
 * Tables de proies des créatures du mod.
 *
 * <p>Rassemblées ici plutôt qu'éparpillées dans chaque entité : ce sont des décisions de game
 * design, pas des détails d'implémentation, et elles ne se relisent qu'en les comparant les unes
 * aux autres.</p>
 *
 * <p><b>Ne jamais y remettre {@code Animal.class}.</b> C'est une classe fourre-tout dont héritent
 * aussi les six créatures du mod : elle faisait chasser l'orque par le tigre, et les vaches de la
 * berge par l'orque. Chaque proie se déclare nommément.</p>
 */
public final class OWTargetLists {

    private OWTargetLists() {}

    /**
     * Kodiak — omnivore opportuniste. Poisson d'abord, petit gibier ensuite, et deux concurrents
     * charognards avec qui l'ours se dispute réellement les carcasses.
     */
    public static final List<Class<?>> KODIAK = List.of(
            Salmon.class, Cod.class,
            Pig.class, Sheep.class, Goat.class, Rabbit.class, Chicken.class, Cow.class,
            Fox.class, Wolf.class
    );

    /**
     * Tigre — grand prédateur de jungle. Le panda partage sa forêt de bambous, le villageois et le
     * joueur rappellent le mangeur d'hommes, et les deux entrées du mod tiennent à un lieu précis :
     * le boa qu'il tue et mange, le crocodile qu'il croise dans les Sundarbans. Le paon, proie
     * classique des forêts claires indiennes, complète le tableau.
     */
    public static final List<Class<?>> TIGER = List.of(
            Player.class, Villager.class,
            Pig.class, Cow.class, Sheep.class, Goat.class, Chicken.class, Rabbit.class,
            Horse.class, Donkey.class, Mule.class, Llama.class,
            Panda.class, Parrot.class, Ocelot.class, Cat.class, Fox.class,
            BoaEntity.class, CrocodileEntity.class, RedPandaEntity.class, PeacockEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class
    );

    /**
     * Boa — constricteur : il ne vise que ce qu'il peut avaler. D'où le retrait du tigre et du
     * cheval, qui inversaient le rapport de force ou dépassaient son gabarit.
     */
    public static final List<Class<?>> BOA = List.of(
            Player.class,
            Pig.class, Sheep.class, Cow.class, Horse.class,
            Chicken.class, Rabbit.class, Parrot.class, Bat.class,
            Ocelot.class, Cat.class, Fox.class,
            Frog.class, Turtle.class,
            RedPandaEntity.class, net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class
    );

    /**
     * Crocodile — embuscade au point d'eau : tout ce qui vient boire, plus le poisson de rivière.
     * Les seuls hostiles retenus sont ceux qui entrent réellement dans l'eau.
     */
    public static final List<Class<?>> CROCODILE = List.of(
            Player.class, Villager.class,
            Cow.class, Sheep.class, Pig.class, Goat.class, Chicken.class,
            Horse.class, Donkey.class, Mule.class,
            Salmon.class, Cod.class, TropicalFish.class,
            Turtle.class, Frog.class,
            Drowned.class, Zombie.class,
            KangarooEntity.class, BoaEntity.class, TigerEntity.class, RedPandaEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class
    );

    /**
     * Gorille — végétarien : il ne chasse rien. Cette liste n'est donc pas un menu mais un répertoire
     * d'intrus, celui que le dos argenté charge pour écarter la troupe — les félins à défaut du léopard
     * que le mod n'a pas, le tigre qui tient le même rôle à son échelle, et le zombie qui monte au
     * campement. Rien d'autre : un gorille qui poursuit du bétail ne serait plus un gorille.
     */
    public static final List<Class<?>> GORILLA = List.of(
            Ocelot.class, Cat.class,
            TigerEntity.class,
            Zombie.class
    );

    /**
     * Orque — apex marin. Strictement aquatique : plus une seule proie terrestre. L'ours blanc et
     * le dauphin sont deux prédations documentées, les gardiens sont les seuls hostiles de son
     * élément.
     */
    public static final List<Class<?>> ORCA = List.of(
            Player.class,
            TigerEntity.class, KodiakEntity.class, BoaEntity.class,
            Squid.class, Cod.class, Salmon.class, TropicalFish.class, Pufferfish.class,
            Dolphin.class, Turtle.class, PolarBear.class,
            Drowned.class, Guardian.class, ElderGuardian.class,
            ColossalSquidEntity.class
    );

    /**
     * Calamar Colossal — l'horreur des fonds. Il ne quitte jamais le noir : poisson des abysses,
     * céphalopodes plus petits que lui (qui se dévorent entre eux), le noyé qui hante le fond, et
     * le joueur qui ose plonger. Rien qui vive hors de l'eau.
     */
    public static final List<Class<?>> COLOSSAL_SQUID = List.of(
            Player.class,
            Cod.class, Salmon.class, TropicalFish.class, Pufferfish.class,
            Squid.class, GlowSquid.class,
            Drowned.class
    );

    /**
     * Condor — charognard des cimes : il ne s'en prend qu'aux petites bêtes isolées des pentes,
     * jamais à ce qui pourrait le blesser au sol.
     */
    public static final List<Class<?>> CONDOR = List.of(
            Rabbit.class, Chicken.class
    );

    public static final List<Class<?>> VULTURE = List.of(
            Rabbit.class, Chicken.class
    );

    public static final List<Class<?>> CASSOWARY = List.of(
            Chicken.class, Rabbit.class, Fox.class, Frog.class
    );

    public static final List<Class<?>> KOMODO_DRAGON = List.of(
            Pig.class, Sheep.class, Goat.class, Chicken.class
    );

    public static final List<Class<?>> HAMMERHEAD_SHARK = List.of(
            Player.class,
            Cod.class, Salmon.class, TropicalFish.class, Pufferfish.class,
            Squid.class, GlowSquid.class,
            Dolphin.class, Turtle.class, Drowned.class,
            net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class
    );

    public static final List<Class<?>> GOBLIN_SHARK = List.of(
            Player.class,
            Cod.class, Salmon.class, TropicalFish.class, Pufferfish.class,
            Squid.class, GlowSquid.class,
            net.tiew.operationWild.entity.animals.aquatic.AnglerfishEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class
    );

    public static final List<Class<?>> ANGLERFISH = List.of(
            Player.class,
            Cod.class, Salmon.class, TropicalFish.class, Pufferfish.class
    );

    public static final List<Class<?>> JELLYFISH = List.of(
            Player.class,
            Cod.class, Salmon.class, TropicalFish.class, Pufferfish.class,
            net.tiew.operationWild.entity.animals.aquatic.OarfishEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.MantaEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.OrcaEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.WhaleEntity.class,
            ColossalSquidEntity.class,
            net.tiew.operationWild.entity.animals.aquatic.WalrusEntity.class
    );

    public static final List<Class<?>> TARANTULA = List.of(
            net.minecraft.world.entity.monster.Silverfish.class, net.minecraft.world.entity.monster.Endermite.class
    );

    public static final List<Class<?>> PRAYING_MANTIS = List.of(
            net.minecraft.world.entity.monster.Spider.class,
            net.minecraft.world.entity.monster.Silverfish.class, net.minecraft.world.entity.monster.Endermite.class,
            net.minecraft.world.entity.animal.Bee.class,
            Chicken.class, Rabbit.class,
            net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class
    );

    public static final List<Class<?>> SPIDER_CRAB = List.of(
            Cod.class, Salmon.class, TropicalFish.class,
            net.tiew.operationWild.entity.animals.aquatic.BathynomeEntity.class
    );

    public static final List<Class<?>> CENTIPEDE = List.of(
            Player.class,
            net.minecraft.world.entity.npc.AbstractVillager.class,
            net.minecraft.world.entity.monster.Zombie.class, net.minecraft.world.entity.monster.AbstractSkeleton.class,
            net.minecraft.world.entity.monster.Spider.class, net.minecraft.world.entity.monster.Witch.class,
            net.minecraft.world.entity.monster.Slime.class,
            net.minecraft.world.entity.monster.Silverfish.class, net.minecraft.world.entity.monster.Endermite.class,
            Chicken.class, Rabbit.class, net.minecraft.world.entity.animal.Pig.class, net.minecraft.world.entity.animal.Sheep.class,
            net.minecraft.world.entity.animal.Cow.class, net.minecraft.world.entity.animal.Wolf.class, net.minecraft.world.entity.animal.goat.Goat.class,
            net.minecraft.world.entity.ambient.Bat.class,
            net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.MoleEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.SlothEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.CassowaryEntity.class
    );

    public static final List<Class<?>> EMPEROR_SCORPION = List.of(
            Player.class,
            net.minecraft.world.entity.monster.Spider.class,
            net.minecraft.world.entity.monster.Silverfish.class, net.minecraft.world.entity.monster.Endermite.class,
            Chicken.class, Rabbit.class,
            net.tiew.operationWild.entity.animals.terrestrial.TarantulaEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.FennecEntity.class,
            net.tiew.operationWild.entity.animals.terrestrial.PrayingMantisEntity.class
    );
}
