package net.tiew.operationWild.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;

public class OWCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OperationWild.MOD_ID);

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> OPERATION_WILD_TAB = CREATIVE_MODE_TABS.register("operation_wild_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(OWItems.PLANT_FIBER.get())).title(Component.translatable("creativetab.ow.operation_wild"))
                    .displayItems(((itemDisplayParameters, output) -> {

                        output.accept(OWItems.BOA_SPAWN_EGG.get());
                        output.accept(OWItems.CHAMELEON_SPAWN_EGG.get());
                        output.accept(OWItems.COLOSSAL_SQUID_SPAWN_EGG.get());
                        output.accept(OWItems.CONDOR_SPAWN_EGG.get());
                        output.accept(OWItems.CROCODILE_SPAWN_EGG.get());
                        output.accept(OWItems.ELEPHANT_SPAWN_EGG.get());
                        output.accept(OWItems.GIRAFFE_SPAWN_EGG.get());
                        output.accept(OWItems.GORILLA_SPAWN_EGG.get());
                        output.accept(OWItems.HAMMERHEAD_SHARK_SPAWN_EGG.get());
                        output.accept(OWItems.HIPPOPOTAMUS_SPAWN_EGG.get());
                        output.accept(OWItems.JELLYFISH_SPAWN_EGG.get());
                        output.accept(OWItems.KANGAROO_SPAWN_EGG.get());
                        output.accept(OWItems.KODIAK_SPAWN_EGG.get());
                        output.accept(OWItems.KOMODO_DRAGON_SPAWN_EGG.get());
                        output.accept(OWItems.LION_SPAWN_EGG.get());
                        output.accept(OWItems.MANTA_SPAWN_EGG.get());
                        output.accept(OWItems.MOLE_SPAWN_EGG.get());
                        output.accept(OWItems.OARFISH_SPAWN_EGG.get());
                        output.accept(OWItems.ORANGUTAN_SPAWN_EGG.get());
                        output.accept(OWItems.ORCA_SPAWN_EGG.get());
                        output.accept(OWItems.PEACOCK_SPAWN_EGG.get());
                        output.accept(OWItems.RED_PANDA_SPAWN_EGG.get());
                        output.accept(OWItems.RHINOCEROS_SPAWN_EGG.get());
                        output.accept(OWItems.SLOTH_SPAWN_EGG.get());
                        output.accept(OWItems.TARANTULA_SPAWN_EGG.get());
                        output.accept(OWItems.TIGER_SPAWN_EGG.get());
                        output.accept(OWItems.TOUCAN_SPAWN_EGG.get());
                        output.accept(OWItems.VULTURE_SPAWN_EGG.get());
                        output.accept(OWItems.WALRUS_SPAWN_EGG.get());
                        output.accept(OWItems.WHALE_SPAWN_EGG.get());

                        output.accept(OWItems.PLANT_FIBER.get());
                        output.accept(OWItems.LAVENDER_BOUQUET.get());
                        output.accept(OWItems.JADE.get());
                        output.accept(OWBlocks.JADE_ORE.get());
                        output.accept(OWBlocks.DEEPSLATE_JADE_ORE.get());
                        output.accept(OWItems.JADE_SWORD.get());
                        output.accept(OWItems.JADE_SHOVEL.get());
                        output.accept(OWItems.JADE_PICKAXE.get());
                        output.accept(OWItems.JADE_AXE.get());
                        output.accept(OWItems.JADE_HOE.get());
                        output.accept(OWItems.JADE.get());
                        output.accept(OWItems.JADE_HELMET.get());
                        output.accept(OWItems.JADE_CHESTPLATE.get());
                        output.accept(OWItems.JADE_LEGGINGS.get());
                        output.accept(OWItems.JADE_BOOTS.get());
                        output.accept(OWItems.RUBY.get());
                        output.accept(OWBlocks.RUBY_ORE.get());
                        output.accept(OWBlocks.DEEPSLATE_RUBY_ORE.get());
                        output.accept(OWItems.RUBY_SWORD.get());
                        output.accept(OWItems.RUBY_SHOVEL.get());
                        output.accept(OWItems.RUBY_PICKAXE.get());
                        output.accept(OWItems.RUBY_AXE.get());
                        output.accept(OWItems.RUBY_HOE.get());
                        output.accept(OWItems.PLATINUM_INGOT.get());
                        output.accept(OWItems.PLATINUM_PLATED_RUBY_SWORD.get());
                        output.accept(OWItems.MAYA_BLOWPIPE.get());
                        output.accept(OWItems.SYRINGE_RIFLE.get());
                        output.accept(OWItems.SYRINGE_RIFLE_SPY_GLASS.get());
                        output.accept(OWItems.PRIMITIVE_SICKLE.get());
                        output.accept(OWItems.PRIMITIVE_SLINGSHOT.get());
                        output.accept(OWItems.PRIMITIVE_SPEAR.get());
                        output.accept(OWItems.REPTILIAN_DAGGER.get());
                        output.accept(OWItems.CAMOUFLAGE_HELMET.get());
                        output.accept(OWItems.CAMOUFLAGE_CHESTPLATE.get());
                        output.accept(OWItems.CAMOUFLAGE_LEGGINGS.get());
                        output.accept(OWItems.CAMOUFLAGE_BOOTS.get());
                        output.accept(OWItems.BOA_SADDLE.get());
                        output.accept(OWItems.CROCODILE_SADDLE.get());
                        output.accept(OWItems.ELEPHANT_SADDLE.get());
                        output.accept(OWItems.KODIAK_SADDLE.get());
                        output.accept(OWItems.ORCA_SADDLE.get());
                        output.accept(OWItems.PEACOCK_SADDLE.get());
                        output.accept(OWItems.TIGER_SADDLE.get());
                        output.accept(OWItems.GIRAFFE_PLATFORM.get());
                        output.accept(OWItems.WHALE_PLATFORM.get());
                        output.accept(OWItems.TIGER_SHARK_SADDLE.get());
                        output.accept(OWItems.BOXING_GLOVES.get());
                        output.accept(OWItems.RESURRECTION_AMULET.get());
                        output.accept(OWItems.TRANQUILIZER_ARROW.get());
                        output.accept(OWItems.WOODEN_STINGER.get());
                        output.accept(OWItems.TRANQUILIZER_WOODEN_STINGER.get());
                        output.accept(OWItems.TRANQUILIZER_DART.get());
                        output.accept(OWItems.CONCENTRATED_TRANQUILIZER_DART.get());
                        output.accept(OWItems.VENOMOUS_ARROW.get());
                        output.accept(OWItems.TIGER_FUR.get());
                        output.accept(OWItems.BOA_TONG.get());
                        output.accept(OWItems.CROCODILE_SCALE.get());
                        output.accept(OWItems.PREDATOR_TOOTH.get());
                        output.accept(OWItems.VENOMOUS_GLANDS.get());
                        output.accept(OWItems.VENOMOUS_TOOTH.get());
                        output.accept(OWItems.PEACOCK_FEATHER.get());
                        output.accept(OWItems.SHARK_FIN.get());
                        output.accept(OWItems.STINGING_FILAMENT.get());
                        output.accept(OWItems.BIOLUMINESCENT_JELLY.get());
                        output.accept(OWItems.KODIAK_COAT.get());
                        output.accept(OWItems.ANIMAL_SOUL.get());
                        output.accept(OWItems.RAW_BOA.get());
                        output.accept(OWItems.COOKED_BOA.get());
                        output.accept(OWItems.RAW_KODIAK.get());
                        output.accept(OWItems.COOKED_KODIAK.get());
                        output.accept(OWItems.RAW_PEACOCK.get());
                        output.accept(OWItems.COOKED_PEACOCK.get());
                        output.accept(OWItems.RAW_TIGER.get());
                        output.accept(OWItems.COOKED_TIGER.get());
                        output.accept(OWItems.RAW_ELEPHANT.get());
                        output.accept(OWItems.COOKED_ELEPHANT.get());
                        output.accept(OWItems.RAW_GIRAFFE.get());
                        output.accept(OWItems.COOKED_GIRAFFE.get());
                        output.accept(OWItems.RAW_HYENA.get());
                        output.accept(OWItems.COOKED_HYENA.get());
                        output.accept(OWItems.RAW_KANGAROO.get());
                        output.accept(OWItems.COOKED_KANGAROO.get());
                        output.accept(OWItems.RAW_RHINOCEROS.get());
                        output.accept(OWItems.COOKED_RHINOCEROS.get());
                        output.accept(OWItems.SAVAGE_BERRIES.get());
                        output.accept(OWItems.EMPTY_SYRINGE.get());
                        output.accept(OWItems.BATTERY.get());
                        output.accept(OWItems.SEABUG.get());
                        output.accept(OWItems.SEABUG_COCKPIT.get());
                        output.accept(OWItems.SEABUG_HULL.get());
                        output.accept(OWItems.SEABUG_PORTHOLE.get());

                        output.accept(OWItems.MANUSCRIPT_FRAGMENT.get());

                        output.accept(OWBlocks.REDWOOD_LOG.get());
                        output.accept(OWBlocks.REDWOOD_WOOD.get());
                        output.accept(OWBlocks.STRIPPED_REDWOOD_LOG.get());
                        output.accept(OWBlocks.STRIPPED_REDWOOD_WOOD.get());
                        output.accept(OWBlocks.REDWOOD_PLANKS.get());
                        output.accept(OWBlocks.REDWOOD_STAIRS.get());
                        output.accept(OWBlocks.REDWOOD_SLAB.get());
                        output.accept(OWBlocks.REDWOOD_FENCE.get());
                        output.accept(OWBlocks.REDWOOD_FENCE_GATE.get());
                        output.accept(OWBlocks.REDWOOD_DOOR.get());
                        output.accept(OWBlocks.REDWOOD_TRAPDOOR.get());
                        output.accept(OWBlocks.REDWOOD_PRESSURE_PLATE.get());
                        output.accept(OWBlocks.REDWOOD_BUTTON.get());
                        output.accept(OWBlocks.REDWOOD_LEAVES.get());
                        output.accept(OWBlocks.REDWOOD_SAPLING.get());

                        output.accept(OWBlocks.BEAR_TRAP.get());

                        output.accept(OWBlocks.SADDLER.get());
                        output.accept(OWBlocks.SCARIFIED_OAK_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_DARK_OAK_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_SPRUCE_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_MANGROVE_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_CHERRY_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_BIRCH_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_ACACIA_LOG.get());
                        output.accept(OWBlocks.SCARIFIED_JUNGLE_LOG.get());

                        output.accept(OWBlocks.LAVENDER.get());
                        output.accept(OWBlocks.CAMELLIA.get());
                        output.accept(OWBlocks.PEACOCK_EGG.get());
                        output.accept(OWBlocks.TEDDY_BEAR.get());
                        output.accept(OWBlocks.ANIMAL_CARCASS.get());
                        output.accept(OWItems.PLANT_EMPRESS_MUSIC_DISC.get());

                    })).build());
}