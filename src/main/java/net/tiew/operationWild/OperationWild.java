package net.tiew.operationWild;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.core.OWCommands;
import net.tiew.operationWild.core.OWGameRules;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.enchantment.OWEnchantments;
import net.tiew.operationWild.enchantment.OWEnchantmentsEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.client.render.*;
import net.tiew.operationWild.entity.client.render.BasiliskRenderer;
import net.tiew.operationWild.entity.client.render.misc.*;
import net.tiew.operationWild.entity.misc.SeaBugEntity;
import net.tiew.operationWild.event.ColorEvents;
import net.tiew.operationWild.gui.HeartRenderHandler;
import net.tiew.operationWild.item.OWCreativeTabs;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.particle.HazeParticle;
import net.tiew.operationWild.particle.ElectricParticles;
import net.tiew.operationWild.particle.GoldTrailParticle;
import net.tiew.operationWild.particle.NapParticles;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.screen.OWMenuRegister;
import net.tiew.operationWild.screen.blocks.DNAAnalyserScreen;
import net.tiew.operationWild.screen.blocks.SaddlerScreen;
import net.tiew.operationWild.screen.entity.OWInventoryScreen;
import net.tiew.operationWild.screen.entity.submarine.SubmarineInventoryScreen;
import net.tiew.operationWild.sound.OWSounds;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.tiew.operationWild.worldgen.OWFeatures;
import net.tiew.operationWild.worldgen.biome.OWTerrablender;
import net.tiew.operationWild.worldgen.biome.surface.OWSurfaceRules;
import net.tiew.operationWild.worldgen.tree.foliage.OWFoliagePlacerType;
import net.tiew.operationWild.worldgen.tree.trunk.OWTrunkPlacerTypes;
import terrablender.api.SurfaceRuleManager;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Mod(OperationWild.MOD_ID)
public class OperationWild {

    public static final String MOD_ID = "ow";

    public OperationWild(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        OWEntityRegistry.register(modEventBus);
        OWEnchantmentsEffects.register(modEventBus);
        OWCreativeTabs.register(modEventBus);
        OWItems.register(modEventBus);
        OWBlocks.register(modEventBus);
        net.tiew.operationWild.worldgen.OWStructureProcessors.register(modEventBus);
        net.tiew.operationWild.block.OWBlockEntities.register(modEventBus);
        OWSounds.register(modEventBus);
        OWMenuRegister.register(modEventBus);
        OWEffects.register(modEventBus);
        OWDataComponentTypes.register(modEventBus);
        OWParticles.register(modEventBus);
        OWTrunkPlacerTypes.register(modEventBus);
        OWFoliagePlacerType.register(modEventBus);
        OWFeatures.register(modEventBus);
        ColorEvents.register(modEventBus);
        OWTerrablender.registerBiomes();
        // Construit le registre des quêtes quotidiennes (les deux côtés). Chaque OWEntity tire et
        // réinitialise ensuite ses 3 propres quêtes sur son tick serveur (quêtes par individu).
        net.tiew.operationWild.entity.quests.daily_quests.DailyQuestRegistry.init();

        OWGameRules.init();

        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        if (FMLEnvironment.dist.isClient()) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }

        modEventBus.addListener(this::addCreative);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.LAVENDER.getId(), OWBlocks.POTTED_LAVENDER);});
        event.enqueueWork(() -> {((FlowerPotBlock) Blocks.FLOWER_POT).addPlant(OWBlocks.CAMELLIA.getId(), OWBlocks.POTTED_CAMELLIA);});
        event.enqueueWork(net.tiew.operationWild.block.OWWoodSetup::commonSetup);

        SurfaceRuleManager.addSurfaceRules(SurfaceRuleManager.RuleCategory.OVERWORLD, MOD_ID, OWSurfaceRules.makeRules());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
    }

    private final Set<UUID> revealedTargets = new HashSet<>();
    private LivingEntity lastVisibleTarget = null;

    @SubscribeEvent
    public void onItemPickup(ItemEntityPickupEvent.Pre event) {
        ItemStack pickedUpStack = event.getItemEntity().getItem();
        Player player = event.getPlayer();

        if (!player.level().isClientSide()) {
            for (net.minecraft.world.entity.Entity passenger : player.getPassengers()) {
                if (!(passenger instanceof OWEntity companion) || !net.tiew.operationWild.entity.OWCarriedCompanions.isCarried(passenger)) continue;
                if (!companion.isTame() || !companion.isAutoPickup()) continue;
                companion.absorbGroundItem(event.getItemEntity());
                if (event.getItemEntity().isRemoved() || event.getItemEntity().getItem().isEmpty()) {
                    event.setCanPickup(TriState.FALSE);
                    return;
                }
            }
            pickedUpStack = event.getItemEntity().getItem();
        }

        if (pickedUpStack.getItem() == OWItems.ANIMAL_SOUL.get()) {
            // Une âme n'appartient qu'à son propriétaire — en toutes circonstances, pas seulement
            // en arène. Personne ne peut ramasser le compagnon défunt de quelqu'un d'autre.
            // Une âme sans propriétaire (créature jamais apprivoisée) reste libre d'accès.
            net.tiew.operationWild.component.SoulData soul =
                    net.tiew.operationWild.item.custom.AnimalSoulItem.getSoul(pickedUpStack);
            UUID soulOwner = soul.ownerUuid();
            if (soulOwner != null && !net.tiew.operationWild.component.SoulData.NO_UUID.equals(soulOwner)
                    && !soulOwner.equals(player.getUUID())) {
                event.setCanPickup(TriState.FALSE);
                return;
            }

            boolean alreadyHasItem = player.getInventory().items.stream()
                    .anyMatch(stack -> stack.getItem() == OWItems.ANIMAL_SOUL.get());

            if (alreadyHasItem) {
                event.setCanPickup(TriState.FALSE);
            }
        }
    }

    @SubscribeEvent
    public void onLivingChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob) {
            LivingEntity target = mob.getTarget();

            if (target != null) {
                if (target.getRootVehicle() instanceof OWEntity owVehicle && !target.equals(owVehicle)) {
                    event.setNewAboutToBeSetTarget(owVehicle);
                    return;
                }

                if (target.getRootVehicle() instanceof SeaBugEntity seaBug && !target.equals(seaBug)) {
                    event.setNewAboutToBeSetTarget(seaBug);
                    return;
                }

                boolean hasCamouflage = target.hasEffect(OWEffects.CAMOUFLAGE_EFFECT.getDelegate()) && target.isSteppingCarefully();
                boolean isRevealed = revealedTargets.contains(target.getUUID());
                boolean hasSight = mob.hasLineOfSight(target);

                if (!hasSight) {
                    if (lastVisibleTarget != null && lastVisibleTarget.equals(target)) {
                        lastVisibleTarget = null;
                    }
                    revealedTargets.remove(target.getUUID());
                    event.setCanceled(true);
                    return;
                }

                if (!hasCamouflage || isRevealed) {
                    lastVisibleTarget = target;
                    return;
                }

                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof Mob mob) {
            Entity attacker = event.getSource().getEntity();
            if (attacker instanceof LivingEntity attackerLiving) {
                lastVisibleTarget = attackerLiving;

                boolean hasCamouflage = attackerLiving.hasEffect(OWEffects.CAMOUFLAGE_EFFECT.getDelegate()) && attackerLiving.isSteppingCarefully();
                if (hasCamouflage) {
                    revealedTargets.add(attackerLiving.getUUID());
                }
            }
        }
        if (event.getEntity().hasEffect(OWEffects.VENOM_EFFECT.getDelegate())) {
            int venomLevel = Objects.requireNonNull(event.getEntity().getEffect(OWEffects.VENOM_EFFECT.getDelegate())).getAmplifier() + 1;

            float venomDamage = 1.0F + ((float) venomLevel / 5);

            Holder<Enchantment> slidingHolder = event.getEntity().level().registryAccess()
                    .registryOrThrow(Registries.ENCHANTMENT)
                    .getHolderOrThrow(OWEnchantments.VENOM_PROTECTION);

            int venomProtectionLevel = EnchantmentHelper.getEnchantmentLevel(slidingHolder, event.getEntity());
            float modifier = venomDamage * (1 - ((float) venomProtectionLevel / 10));
            modifier = Math.max(modifier, 1.0F);
            event.setNewDamage(event.getNewDamage() * modifier);
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        OWCommands.AddExperienceCommand.register(event.getDispatcher());
        OWCommands.SetPrestigeCommand.register(event.getDispatcher());
        OWCommands.ForceTameCommand.register(event.getDispatcher());
        OWCommands.GetTamingExperienceCommand.register(event.getDispatcher());
        OWCommands.SetTamingExperienceCommand.register(event.getDispatcher());
        OWCommands.VehicleUpgradeCommand.register(event.getDispatcher());
        OWCommands.ManuscriptCommand.register(event.getDispatcher());
        OWCommands.TeamInviteAcceptCommand.register(event.getDispatcher());
        OWCommands.TeamInviteDeclineCommand.register(event.getDispatcher());
        OWCommands.TribeInviteAcceptCommand.register(event.getDispatcher());
        OWCommands.TribeInviteDeclineCommand.register(event.getDispatcher());
        OWCommands.TribeRequestApproveCommand.register(event.getDispatcher());
        OWCommands.TribeRequestRejectCommand.register(event.getDispatcher());
        OWCommands.TribeTestMembersCommand.register(event.getDispatcher());
        OWCommands.ResetBannerUnlocksCommand.register(event.getDispatcher());
        OWCommands.SetTribeReputationCommand.register(event.getDispatcher());
        OWCommands.ArenaPrestigeCommand.register(event.getDispatcher());
        OWCommands.ArenaSparringCommand.register(event.getDispatcher());
        OWCommands.WipeTribesCommand.register(event.getDispatcher());
        OWCommands.RebuildArenaCommand.register(event.getDispatcher());
        OWCommands.ExportArenaCommand.register(event.getDispatcher());
        net.tiew.operationWild.quests.story.OWStoryQuestCommand.register(event.getDispatcher());
        net.tiew.operationWild.cinematic.OWCinematicCommand.register(event.getDispatcher());
    }

    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.REDWOOD));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.EBONY));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.CYPRESS));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.BAOBAB));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.PINE));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.LARCH));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.PALM));
            event.enqueueWork(() -> net.minecraft.client.renderer.Sheets.addWoodType(net.tiew.operationWild.block.OWWoodTypes.WILLOW));
            EntityRenderers.register(OWEntityRegistry.CROCODILE.get(), CrocodileRenderer::new);
            EntityRenderers.register(OWEntityRegistry.KODIAK.get(), KodiakRenderer::new);
            EntityRenderers.register(OWEntityRegistry.KANGAROO.get(), KangarooRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TIGER.get(), TigerRenderer::new);
            EntityRenderers.register(OWEntityRegistry.BOA.get(), BoaRenderer::new);
            EntityRenderers.register(OWEntityRegistry.ORCA.get(), OrcaRenderer::new);
            EntityRenderers.register(OWEntityRegistry.ELEPHANT.get(), ElephantRenderer::new);
            EntityRenderers.register(OWEntityRegistry.RED_PANDA.get(), RedPandaRenderer::new);
            EntityRenderers.register(OWEntityRegistry.CHAMELEON.get(), net.tiew.operationWild.entity.client.render.ChameleonRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TARANTULA.get(), net.tiew.operationWild.entity.client.render.TarantulaRenderer::new);
            EntityRenderers.register(OWEntityRegistry.GORILLA.get(), net.tiew.operationWild.entity.client.render.GorillaRenderer::new);
            EntityRenderers.register(OWEntityRegistry.HIPPOPOTAMUS.get(), net.tiew.operationWild.entity.client.render.HippopotamusRenderer::new);
            EntityRenderers.register(OWEntityRegistry.LION.get(), net.tiew.operationWild.entity.client.render.LionRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PEACOCK.get(), net.tiew.operationWild.entity.client.render.PeacockRenderer::new);
            EntityRenderers.register(OWEntityRegistry.GIRAFFE.get(), net.tiew.operationWild.entity.client.render.GiraffeRenderer::new);
            EntityRenderers.register(OWEntityRegistry.KOMODO_DRAGON.get(), net.tiew.operationWild.entity.client.render.KomodoDragonRenderer::new);
            EntityRenderers.register(OWEntityRegistry.CASSOWARY.get(), net.tiew.operationWild.entity.client.render.CassowaryRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PRAYING_MANTIS.get(), net.tiew.operationWild.entity.client.render.PrayingMantisRenderer::new);
            EntityRenderers.register(OWEntityRegistry.CENTIPEDE.get(), net.tiew.operationWild.entity.client.render.CentipedeRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SPIDER_CRAB.get(), net.tiew.operationWild.entity.client.render.SpiderCrabRenderer::new);
            EntityRenderers.register(OWEntityRegistry.EMPEROR_SCORPION.get(), net.tiew.operationWild.entity.client.render.EmperorScorpionRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MOOSE.get(), net.tiew.operationWild.entity.client.render.MooseRenderer::new);
            EntityRenderers.register(OWEntityRegistry.BUFFALO.get(), net.tiew.operationWild.entity.client.render.BuffaloRenderer::new);
            EntityRenderers.register(OWEntityRegistry.RHINOCEROS.get(), net.tiew.operationWild.entity.client.render.RhinocerosRenderer::new);
            EntityRenderers.register(OWEntityRegistry.WALRUS.get(), net.tiew.operationWild.entity.client.render.WalrusRenderer::new);
            EntityRenderers.register(OWEntityRegistry.VULTURE.get(), net.tiew.operationWild.entity.client.render.VultureRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TOUCAN.get(), net.tiew.operationWild.entity.client.render.ToucanRenderer::new);
            EntityRenderers.register(OWEntityRegistry.OWL.get(), net.tiew.operationWild.entity.client.render.OwlRenderer::new);
            EntityRenderers.register(OWEntityRegistry.WALRUS_ICE_SPIKE.get(), net.tiew.operationWild.entity.client.render.WalrusIceSpikeRenderer::new);
            EntityRenderers.register(OWEntityRegistry.KOMODO_ACID_BALL.get(), net.tiew.operationWild.entity.client.render.KomodoAcidBallRenderer::new);
            EntityRenderers.register(OWEntityRegistry.KOMODO_ACID_POOL.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
            EntityRenderers.register(OWEntityRegistry.WHALE.get(), net.tiew.operationWild.entity.client.render.WhaleRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MANTA.get(), net.tiew.operationWild.entity.client.render.MantaRenderer::new);
            EntityRenderers.register(OWEntityRegistry.OARFISH.get(), net.tiew.operationWild.entity.client.render.OarfishRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SLOTH.get(), net.tiew.operationWild.entity.client.render.SlothRenderer::new);
            EntityRenderers.register(OWEntityRegistry.JELLYFISH.get(), net.tiew.operationWild.entity.client.render.JellyfishRenderer::new);
            EntityRenderers.register(OWEntityRegistry.GOBLIN_SHARK.get(), net.tiew.operationWild.entity.client.render.GoblinSharkRenderer::new);
            EntityRenderers.register(OWEntityRegistry.ANGLERFISH.get(), net.tiew.operationWild.entity.client.render.AnglerfishRenderer::new);
            EntityRenderers.register(OWEntityRegistry.BATHYNOME.get(), net.tiew.operationWild.entity.client.render.BathynomeRenderer::new);
            EntityRenderers.register(OWEntityRegistry.ORANGUTAN.get(), net.tiew.operationWild.entity.client.render.OrangutanRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MOLE.get(), net.tiew.operationWild.entity.client.render.MoleRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MOLE_HILL.get(), net.tiew.operationWild.entity.client.render.MoleHillRenderer::new);
            EntityRenderers.register(OWEntityRegistry.FENNEC.get(), net.tiew.operationWild.entity.client.render.FennecRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PORCUPINE.get(), net.tiew.operationWild.entity.client.render.PorcupineRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SLOTH_MOSS_BALL.get(), net.tiew.operationWild.entity.client.render.SlothMossBallRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SLOTH_REWIND_DIAL.get(), net.tiew.operationWild.entity.client.render.SlothRewindDialRenderer::new);
            EntityRenderers.register(OWEntityRegistry.HAMMERHEAD_SHARK.get(), net.tiew.operationWild.entity.client.render.HammerheadSharkRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MANTA_VORTEX.get(), net.tiew.operationWild.entity.client.render.MantaVortexRenderer::new);
            EntityRenderers.register(OWEntityRegistry.CONDOR.get(), net.tiew.operationWild.entity.client.render.CondorRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PEACOCK_FEATHER.get(), net.tiew.operationWild.entity.client.render.PeacockFeatherRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TARANTULA_HAIR.get(), net.tiew.operationWild.entity.client.render.TarantulaHairRenderer::new);
            EntityRenderers.register(OWEntityRegistry.OARFISH_WAVE.get(), net.tiew.operationWild.entity.client.render.OarfishWaveRenderer::new);
            EntityRenderers.register(OWEntityRegistry.COLOSSAL_SQUID.get(), net.tiew.operationWild.entity.client.render.ColossalSquidRenderer::new);
            EntityRenderers.register(OWEntityRegistry.FALLING_ROCK.get(), net.tiew.operationWild.entity.client.render.FallingRockRenderer::new);
            EntityRenderers.register(OWEntityRegistry.THROWN_ROCK.get(), net.tiew.operationWild.entity.client.render.ThrownRockRenderer::new);
            EntityRenderers.register(OWEntityRegistry.HEAL_SNACK.get(), net.tiew.operationWild.entity.client.render.HealSnackRenderer::new);
            EntityRenderers.register(OWEntityRegistry.FEAST_PILE.get(), net.tiew.operationWild.entity.client.render.FeastPileRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SEABUG.get(), SeaBugRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SEAWRAITH.get(), net.tiew.operationWild.entity.client.render.SeaWraithRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SEACRAWLER.get(), net.tiew.operationWild.entity.client.render.SeaCrawlerRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SUBMARINE_DECOY.get(), net.tiew.operationWild.entity.client.render.submarine.SubmarineDecoyRenderer::new);
            EntityRenderers.register(OWEntityRegistry.ESCAPE_BUBBLE.get(), net.tiew.operationWild.entity.client.render.submarine.EscapeBubbleRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SEATITAN.get(), net.tiew.operationWild.entity.client.render.SeaTitanRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PLANT_EMPRESS.get(), PlantEmpressRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MORVETH.get(), net.tiew.operationWild.entity.client.render.MorvethRenderer::new);
            EntityRenderers.register(OWEntityRegistry.MAYA_GUARDIAN.get(), net.tiew.operationWild.entity.client.render.MayaGuardianRenderer::new);
            EntityRenderers.register(OWEntityRegistry.BASILISK.get(), BasiliskRenderer::new);
            EntityRenderers.register(OWEntityRegistry.COLLECTOR.get(), net.tiew.operationWild.entity.client.render.CollectorRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TEMPLE_TIGER.get(), TempleTigerRenderer::new);
            EntityRenderers.register(OWEntityRegistry.EMPRESS_SEED.get(), net.tiew.operationWild.entity.client.render.EmpressHazardRenderer::new);
            EntityRenderers.register(OWEntityRegistry.EMPRESS_THORN_BUSH.get(), net.tiew.operationWild.entity.client.render.EmpressSproutRenderer::new);
            EntityRenderers.register(OWEntityRegistry.EMPRESS_ROOT_SPIKE.get(), net.tiew.operationWild.entity.client.render.EmpressHazardRenderer::new);
            EntityRenderers.register(OWEntityRegistry.EMPRESS_VINE_SNARE.get(), net.tiew.operationWild.entity.client.render.EmpressHazardRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PRIMITIVE_SPEAR_PROJECTILE.get(), PrimitiveSpearProjectileRenderer::new);
            EntityRenderers.register(OWEntityRegistry.CASSOWARY_SPEAR_PROJECTILE.get(), context -> new net.tiew.operationWild.entity.client.render.misc.ThrownSpearRenderer<>(context, OWItems.CASSOWARY_SPEAR.get()));
            EntityRenderers.register(OWEntityRegistry.PRIMITIVE_JAVELIN.get(), context -> new net.tiew.operationWild.entity.client.render.misc.ThrownSpearRenderer<>(context, OWItems.PRIMITIVE_JAVELIN.get()));
            EntityRenderers.register(OWEntityRegistry.PRIMITIVE_LASSO.get(), net.tiew.operationWild.entity.client.render.misc.PrimitiveLassoRenderer::new);
            EntityRenderers.register(OWEntityRegistry.GRAPPLING_HOOK.get(), net.tiew.operationWild.entity.client.render.misc.GrapplingHookRenderer::new);
            EntityRenderers.register(OWEntityRegistry.PRIMITIVE_BOOMERANG.get(), net.tiew.operationWild.entity.client.render.misc.PrimitiveBoomerangRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TRANQUILIZER_ARROW.get(), TranquilizerArrowRenderer::new);
            EntityRenderers.register(OWEntityRegistry.WOODEN_STINGER.get(), WoodenStingerRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(), TranquilizerWoodenStingerRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TRANQUILIZER_DART.get(), TranquilizerDartRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SEATITAN_RIVET.get(), net.tiew.operationWild.entity.client.render.misc.SeaTitanRivetRenderer::new);
            EntityRenderers.register(OWEntityRegistry.VENOMOUS_ARROW.get(), VenomousArrowRenderer::new);
            EntityRenderers.register(OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), SlingshotProjectileRenderer::new);

            EntityRenderers.register(OWEntityRegistry.CROCODILE_TAIL_PART.get(), CrocodileTailPartRenderer::new);
            EntityRenderers.register(OWEntityRegistry.BOA_TAIL_PART.get(), BoaTailPartRenderer::new);

            EntityRenderers.register(OWEntityRegistry.SEABUG_SHARD_0.get(), SeaBugShard0Renderer::new);
            EntityRenderers.register(OWEntityRegistry.SEABUG_SHARD_1.get(), SeaBugShard1Renderer::new);
            EntityRenderers.register(OWEntityRegistry.SEABUG_SHARD_2.get(), SeaBugShard2Renderer::new);


            EntityRenderers.register(OWEntityRegistry.SOUL_GHOST.get(), SoulGhostRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TEMPLE_BOULDER.get(), TempleBoulderRenderer::new);
            EntityRenderers.register(OWEntityRegistry.TEMPLE_RUBBLE.get(), TempleRubbleRenderer::new);

            HeartRenderHandler.register();



            event.enqueueWork(() -> {
                ItemProperties.register(OWItems.UPGRADE_SCHEMATIC.get(),
                        ResourceLocation.fromNamespaceAndPath(MOD_ID, "upgrade_module"),
                        (stack, level, entity, seed) -> {
                            var module = net.tiew.operationWild.item.custom.UpgradeSchematicItem.moduleOf(stack);
                            return module == null ? 0.0F : net.tiew.operationWild.item.custom.UpgradeSchematicItem.modelValue(module);
                        });
                ItemProperties.register(OWItems.REPTILIAN_DAGGER.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "selected"),
                        (stack, level, entity, seed) -> {
                            Minecraft mc = Minecraft.getInstance();
                            if (mc.player == null) return 0.0f;
                            boolean isHeld = mc.player.getMainHandItem() == stack
                                    || mc.player.getOffhandItem() == stack;
                            return isHeld ? 1.0f : 0.0f;
                        });
                ItemProperties.register(OWItems.BEAVER_CHAINSAW.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "sawing"),
                        (stack, level, entity, seed) -> entity instanceof net.minecraft.world.entity.player.Player player && player.getMainHandItem() == stack
                                && net.tiew.operationWild.client.ChainsawClient.power(player, 1.0f) > 0.0f ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.BANANA.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "ripeness"),
                        (stack, level, entity, seed) -> net.tiew.operationWild.item.custom.BananaItem.getRipeness(stack).getModelValue());
                ItemProperties.register(OWItems.PRIMITIVE_SPEAR.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "throwing"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.CASSOWARY_SPEAR.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "throwing"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.PRIMITIVE_JAVELIN.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "throwing"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.PRIMITIVE_LASSO.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "cast"),
                        (stack, level, entity, seed) -> entity instanceof net.minecraft.world.entity.player.Player player
                                && (player.getMainHandItem() == stack || player.getOffhandItem() == stack)
                                && (net.tiew.operationWild.item.custom.PrimitiveLassoItem.isUsing(player)
                                || net.tiew.operationWild.entity.misc.PrimitiveLassoEntity.activeOf(player) != null) ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.GRAPPLING_HOOK.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "cast"),
                        (stack, level, entity, seed) -> entity instanceof net.minecraft.world.entity.player.Player player
                                && (player.getMainHandItem() == stack || player.getOffhandItem() == stack)
                                && net.tiew.operationWild.entity.misc.GrapplingHookEntity.activeOf(player) != null ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.IVORY_BOW.get(),
                        ResourceLocation.withDefaultNamespace("pull"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? net.tiew.operationWild.item.custom.IvoryBowItem.drawProgress(stack, entity) : 0.0f);
                ItemProperties.register(OWItems.IVORY_BOW.get(),
                        ResourceLocation.withDefaultNamespace("pulling"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.REPTILIAN_SHIELD.get(),
                        ResourceLocation.withDefaultNamespace("blocking"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.ROYAL_HORN.get(),
                        ResourceLocation.withDefaultNamespace("tooting"),
                        (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.CONDOR_GLIDER.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "gliding"),
                        (stack, level, entity, seed) -> net.tiew.operationWild.item.custom.CondorGliderItem.isOpen(stack) ? 1.0f : 0.0f);
                ItemProperties.register(OWItems.PRIMITIVE_ELECTRIC_MACE.get(),
                        ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "recharging"),
                        (stack, level, entity, seed) -> net.tiew.operationWild.item.custom.PrimitiveElectricMaceItem.isRecharging(stack, Minecraft.getInstance().level) ? 1.0f : 0.0f);
            });
        }

        @SubscribeEvent
        public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
            event.register(OWMenuRegister.OW_INVENTORY_MENU.get(), OWInventoryScreen::new);
            event.register(OWMenuRegister.SUBMARINE_INVENTORY_MENU.get(), SubmarineInventoryScreen::new);
            event.register(OWMenuRegister.SADDLER_MENU.get(), SaddlerScreen::new);
            event.register(OWMenuRegister.SHIPYARD_MENU.get(), net.tiew.operationWild.screen.shipyard.ShipyardScreen::new);
            event.register(OWMenuRegister.UPGRADE_TABLE_MENU.get(), net.tiew.operationWild.screen.upgrade.UpgradeTableScreen::new);
            event.register(OWMenuRegister.DNA_ANALYSER_MENU.get(), DNAAnalyserScreen::new);
        }

        @SubscribeEvent
        public static void registerTooltipComponents(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(net.tiew.operationWild.item.custom.SaddleWoolsTooltip.class,
                    net.tiew.operationWild.client.SaddleWoolsClientTooltip::new);
        }

        @SubscribeEvent
        public static void registerParticleFactories(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(OWParticles.ELECTRIC_PARTICLES.get(), ElectricParticles.Provider::new);
            event.registerSpriteSet(OWParticles.NAP_PARTICLES.get(), NapParticles.Provider::new);
            event.registerSpriteSet(OWParticles.GOLD_TRAIL_PARTICLE.get(), GoldTrailParticle.Provider::new);
            event.registerSpriteSet(OWParticles.TRANQUILIZER_DART_TRAIL.get(), net.tiew.operationWild.particle.DartTrailParticle.Provider::new);
            event.registerSpriteSet(OWParticles.WIND_TRAIL.get(), net.tiew.operationWild.particle.WindTrailParticle.Provider::new);
            event.registerSpriteSet(OWParticles.WATER_JET_PARTICLE.get(),
                    net.tiew.operationWild.particle.WaterJetParticle.Provider::new);
            event.registerSpriteSet(OWParticles.WATER_SPLAT_PARTICLE.get(),
                    net.tiew.operationWild.particle.WaterSplatParticle.Provider::new);
            event.registerSpriteSet(OWParticles.DIZZY_STAR.get(),
                    net.tiew.operationWild.particle.DizzyStarParticle.Provider::new);
            event.registerSpriteSet(OWParticles.AIM_MARKER.get(),
                    net.tiew.operationWild.particle.AimMarkerParticle.Provider::new);
            event.registerSpriteSet(OWParticles.FROST_PATCH.get(),
                    net.tiew.operationWild.particle.FrostPatchParticle.Provider::new);
            event.registerSpriteSet(OWParticles.OIL_SMOKE.get(), sprites -> new net.tiew.operationWild.particle.HazeParticle.Provider(sprites, net.tiew.operationWild.particle.HazeParticle.Style.SMOKE));
            event.registerSpriteSet(OWParticles.TOXIC_MIST.get(), sprites -> new net.tiew.operationWild.particle.HazeParticle.Provider(sprites, net.tiew.operationWild.particle.HazeParticle.Style.TOXIC));
            event.registerSpriteSet(OWParticles.GROUND_HAZE.get(), sprites -> new net.tiew.operationWild.particle.HazeParticle.Provider(sprites, net.tiew.operationWild.particle.HazeParticle.Style.GROUND));
            event.registerSpriteSet(OWParticles.TEMPLE_DUST.get(), sprites -> new HazeParticle.Provider(sprites, HazeParticle.Style.DUST));
            event.registerSpriteSet(OWParticles.MIDNIGHT_VAPOR.get(), sprites -> new net.tiew.operationWild.particle.HazeParticle.Provider(sprites, net.tiew.operationWild.particle.HazeParticle.Style.VAPOR));
            event.registerSpriteSet(OWParticles.PLANT_EMPRESS_FX.get(),
                    net.tiew.operationWild.particle.EmpressFxParticle.Provider::new);
        }
    }
}
