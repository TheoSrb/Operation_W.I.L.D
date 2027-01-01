package net.tiew.operationWild.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.terrestrial.KodiakEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.entity.goals.crocodile.MonstersAvoidCrocodileGoal;
import net.tiew.operationWild.entity.misc.TranquilizerArrow;
import net.tiew.operationWild.entity.misc.TranquilizerDart;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.DivingSuitItem;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.quests.story.OWStoryQuest;

import java.util.List;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public class ServerEvents {

    private static final java.util.Map<java.util.UUID, Float> WATER_PRESSURE_TIMERS = new java.util.HashMap<>();

    @SubscribeEvent
    public static void onServerPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player)) return;

        int waterDepth = player.isInWater() && !player.serverLevel().isFlat() && !OWExpeditionManager.isInside(player, OWStoryQuest.BURIED_TEMPLE) ? (int) (player.level().getSeaLevel() - player.getY()) : -1;
        float waterPressure = net.tiew.operationWild.core.OWUtils.getWaterPressure(waterDepth);
        boolean inSubmarine = player.getRootVehicle() instanceof net.tiew.operationWild.entity.misc.Submarine
                || player.getVehicle() instanceof net.tiew.operationWild.entity.misc.Submarine
                || player.getVehicle() instanceof net.tiew.operationWild.entity.misc.EscapeBubbleEntity;

        if (waterPressure >= 4 && !player.isCreative() && !player.isSpectator() && !inSubmarine) {
            if (DivingSuitItem.isFullyWorn(player)) {
                WATER_PRESSURE_TIMERS.remove(player.getUUID());
            } else {
                float damageInterval = Math.max((-1.25f * waterPressure + 65) / 30.0f, 0.1f);
                float damageTimer = WATER_PRESSURE_TIMERS.getOrDefault(player.getUUID(), 0.0f) + 0.05f;
                if (damageTimer >= damageInterval) {
                    player.invulnerableTime = 0;
                    player.hurt(net.tiew.operationWild.core.OWDamageSources.createWaterPressureDamage(player.serverLevel()), 1);
                    player.invulnerableTime = 0;
                    damageTimer = 0.0f;
                }
                WATER_PRESSURE_TIMERS.put(player.getUUID(), damageTimer);

                if (player.tickCount % 100 == 0) {
                    player.displayClientMessage(net.minecraft.network.chat.Component.translatable("tooHighPressure")
                            .withStyle(net.minecraft.ChatFormatting.YELLOW), true);
                }
            }
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(OWEffects.WATER_PRESSURE_EFFECT.getDelegate(), 100, 0, false, false, true));
        } else {
            WATER_PRESSURE_TIMERS.remove(player.getUUID());
            if (player.hasEffect(OWEffects.WATER_PRESSURE_EFFECT.getDelegate())) player.removeEffect(OWEffects.WATER_PRESSURE_EFFECT.getDelegate());
        }

        if (!player.isCreative() && (player.getMainHandItem().is(OWItems.SEABUG.get()) || player.getOffhandItem().is(OWItems.SEABUG.get()))) {
            player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 5, 1, false, false, false));
        }

        if (player.hasEffect(OWEffects.BLEEDING_EFFECT.getDelegate()) && !player.isCreative()) {
            player.setSprinting(false);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOutDismount(PlayerEvent.PlayerLoggedOutEvent event) {
        WATER_PRESSURE_TIMERS.remove(event.getEntity().getUUID());
        if (event.getEntity().isPassenger()) event.getEntity().stopRiding();
    }

    @SubscribeEvent
    public static void onSwallowedPlayerAttack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (net.tiew.operationWild.entity.animals.aquatic.OrcaEntity.isSwallowed(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /**
     * Le porteur ne frappe pas son propre passager.
     *
     * <p>Le panda roux perché n'encaisse déjà plus la mêlée, mais le coup partait quand même : bras
     * levé, son d'impact, animation de dégât. Sur une bête assise à hauteur de visage, chaque clic
     * gauche donnait l'impression de tabasser son compagnon. L'attaque est donc annulée avant même
     * d'exister — événement commun aux deux côtés, donc le geste ne se joue pas non plus.</p>
     */
    @SubscribeEvent
    public static void onAttackShoulderCompanion(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getTarget() instanceof net.tiew.operationWild.entity.IOWCarriedCompanion)) return;
        if (event.getTarget().getVehicle() == event.getEntity()) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMimickingCarrierStrike(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player attacker && attacker != event.getEntity()) {
            net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity.breakCarrierMimicry(attacker);
        }
    }


    @SubscribeEvent
    public static void onEntityDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide) {
            return;
        }

        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();

        if (source.getEntity() instanceof CrocodileEntity) {
            if (!victim.isInWater() && (victim.getType().is(OWTags.Entities.DROP_CARCASS) || victim instanceof Player) && !victim.isBaby()) {
                if (victim.level().getRandom().nextFloat() < 0.25f) {
                    BlockPos pos = victim.blockPosition();
                    Level level = victim.level();

                    if (level.getBlockState(pos.below()).isSolid() &&
                            level.getBlockState(pos).canBeReplaced()) {

                        Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(level.getRandom());
                        BlockState carcassState = OWBlocks.ANIMAL_CARCASS.get().defaultBlockState()
                                .setValue(HorizontalDirectionalBlock.FACING, facing);

                        level.setBlock(pos, carcassState, 3);

                        level.playSound(null, pos, SoundEvents.SKELETON_DEATH,
                                SoundSource.BLOCKS, 1.0f, 0.8f);
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerInteractEntity(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack heldItem = player.getItemInHand(event.getHand());

        if (player.getVehicle() instanceof OWEntity
                || heldItem.is(OWItems.REPTILIAN_DAGGER.get())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerPickupXp(PlayerXpEvent.PickupXp event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        if (player.getVehicle() instanceof OWEntity pet
                && pet.isTame() && pet.isOwnedBy(player) && pet.canLevelUp() && pet.getLevel() < 50) {
            ExperienceOrb orb = event.getOrb();
            int value = orb.getValue();
            if (value > 0) {
                pet.gainLevelXp(value);
                player.level().playSound(null, pet.getX(), pet.getY(), pet.getZ(),
                        SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.NEUTRAL, 0.15f,
                        ((player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.35f + 1.0f) * 2.0f);
            }
            orb.discard();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            net.tiew.operationWild.core.OWCurrency.syncWildCoins(player);
            net.tiew.operationWild.core.OWTamingXp.syncTamingXp(player);
            net.minecraft.server.MinecraftServer server = player.getServer();
            if (server != null) {
                net.tiew.operationWild.team.OWReputationData.get(server)
                        .setTamingXp(player.getUUID(), net.tiew.operationWild.core.OWTamingXp.getTamingXp(player));
                net.tiew.operationWild.team.OWTribeManager.refreshEntitiesOfPlayer(server, player.getUUID());
                net.tiew.operationWild.team.OWTribeManager.syncPlayerTribe(server, player);
                net.tiew.operationWild.team.OWTribeManager.syncTribeList(server, player);
                net.tiew.operationWild.team.OWArenaManager.rescueStrandedPlayer(server, player);
                net.tiew.operationWild.team.OWPendingSouls.get(server).deliver(player);
                net.tiew.operationWild.team.OWArenaManager.syncTo(server, player);
            }
            net.tiew.operationWild.core.OWSaddlerUnlocks.refresh(player);
            net.tiew.operationWild.core.OWBannerUnlocks.sync(player);
            net.tiew.operationWild.core.OWArenaVenueUnlocks.sync(player);
            net.tiew.operationWild.waypoint.OWWaypointManager.syncTo(server, player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            net.tiew.operationWild.waypoint.OWWaypointManager.syncTo(player.getServer(), player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            net.tiew.operationWild.waypoint.OWWaypointManager.syncTo(player.getServer(), player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        net.tiew.operationWild.waypoint.OWWaypointManager.forget(event.getEntity().getUUID());
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            net.tiew.operationWild.entity.animals.flying.VultureEntity vulture = net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(player);
            if (vulture != null) vulture.recallAfterLogout(player);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(net.neoforged.neoforge.event.server.ServerStoppedEvent event) {
        net.tiew.operationWild.waypoint.OWWaypointManager.clear();
        net.tiew.operationWild.entity.OWRemotePilots.clearServer();
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        int coins = net.tiew.operationWild.core.OWCurrency.getWildCoins(event.getOriginal());
        net.tiew.operationWild.core.OWCurrency.setWildCoins(event.getEntity(), coins);

        double tamingXp = net.tiew.operationWild.core.OWTamingXp.getTamingXp(event.getOriginal());
        net.tiew.operationWild.core.OWTamingXp.setTamingXp(event.getEntity(), tamingXp);

        net.tiew.operationWild.core.OWSaddlerUnlocks.copy(event.getOriginal(), event.getEntity());

        net.tiew.operationWild.core.OWBannerUnlocks.setMask(event.getEntity(),
                net.tiew.operationWild.core.OWBannerUnlocks.getMask(event.getOriginal()));
        net.tiew.operationWild.core.OWArenaVenueUnlocks.setMask(event.getEntity(),
                net.tiew.operationWild.core.OWArenaVenueUnlocks.getMask(event.getOriginal()));

        long seenQuestPeriod = net.tiew.operationWild.entity.quests.daily_quests.OWDailyQuests
                .getSeenPeriod(event.getOriginal());
        if (seenQuestPeriod != Long.MIN_VALUE) {
            net.tiew.operationWild.entity.quests.daily_quests.OWDailyQuests
                    .setSeenPeriod(event.getEntity(), seenQuestPeriod);
        }
    }

    private static int slingshotDecayCounter = 0;
    private static int reputationSyncCounter = 0;
    private static int arenaTickCounter = 0;
    private static int waypointSyncCounter = 0;

    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (++slingshotDecayCounter >= 200) {
            slingshotDecayCounter = 0;
            net.tiew.operationWild.entity.misc.SlingshotProjectile.decayTick(event.getServer());
        }

        net.tiew.operationWild.team.OWArenaManager.tickOpenings(event.getServer());

        if (++waypointSyncCounter >= 20) {
            waypointSyncCounter = 0;
            net.tiew.operationWild.waypoint.OWWaypointManager.tick(event.getServer());
        }

        if (++arenaTickCounter >= 20) {
            arenaTickCounter = 0;
            net.tiew.operationWild.team.OWArenaManager.tick(event.getServer());
        }

        if (++reputationSyncCounter >= 100) {
            reputationSyncCounter = 0;
            net.minecraft.server.MinecraftServer server = event.getServer();
            java.util.List<net.minecraft.server.level.ServerPlayer> players = server.getPlayerList().getPlayers();
            if (!players.isEmpty()) {
                net.tiew.operationWild.team.OWReputationData repData = net.tiew.operationWild.team.OWReputationData.get(server);
                for (net.minecraft.server.level.ServerPlayer p : players) {
                    repData.setTamingXp(p.getUUID(), net.tiew.operationWild.core.OWTamingXp.getTamingXp(p));
                }
                for (net.minecraft.server.level.ServerPlayer p : players) {
                    net.tiew.operationWild.team.OWTribeManager.syncPlayerTribe(server, p);
                    net.tiew.operationWild.team.OWArenaManager.syncTo(server, p);
                }
                net.tiew.operationWild.team.OWTribeManager.broadcastTribeList(server);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        net.tiew.operationWild.entity.OWEntity pet = null;
        if (event.getSource().getEntity() instanceof net.tiew.operationWild.entity.OWEntity e) {
            pet = e;
        } else if (event.getSource().getEntity() instanceof Player player
                && player.getVehicle() instanceof net.tiew.operationWild.entity.OWEntity e) {
            pet = e;
        }
        if (pet == null || !pet.isTame()) return;

        float multiplier = 1f;
        if (pet instanceof KodiakEntity) {
            multiplier = Math.max(multiplier, OWAttacksConstants.Kodiak.BUTCHER_INSTINCT_MULTIPLIER);
        }
        if (net.tiew.operationWild.entity.attacks.OWPistePassives.has(pet, net.tiew.operationWild.entity.attacks.OWPistePassives.BUTCHER)) {
            multiplier = Math.max(multiplier, net.tiew.operationWild.entity.attacks.OWPistePassives.BUTCHER_MULTIPLIER);
        }

        if (multiplier <= 1f) return;

        for (ItemEntity itemEntity : event.getDrops()) {
            ItemStack stack = itemEntity.getItem();
            if (!stack.has(net.minecraft.core.component.DataComponents.FOOD) && !stack.is(Tags.Items.FOODS_RAW_MEAT)) continue;

            int base  = stack.getCount();
            float raw = base * (multiplier - 1f);
            int bonus = (int) raw;
            if (event.getEntity().level().random.nextFloat() < (raw - bonus)) bonus++;

            ItemStack newStack = stack.copy();
            newStack.setCount(base + bonus);
            itemEntity.setItem(newStack);
        }
    }

    @SubscribeEvent
    public static void onEntitySpawn(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Monster monster) {
            monster.goalSelector.addGoal(3, new MonstersAvoidCrocodileGoal(monster));
        }
    }

    @SubscribeEvent
    public static void onLivingEntityTick(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity livingEntity) {
            if (livingEntity.hasEffect(OWEffects.FRACTURE.getDelegate())) {
                if (livingEntity.onGround()) {
                    if (livingEntity.tickCount % 20 <= 15 && livingEntity.tickCount >= 0) {
                        livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().multiply(0.025, 1.0, 0.025));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof LivingEntity attacker && event.getSource().isDirect()) {
            if (attacker.hasEffect(OWEffects.FRACTURE.getDelegate())) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onMobHitsRider(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player rider) || rider.level().isClientSide()) return;
        if (!(rider.getVehicle() instanceof OWEntity mount) || !mount.isAlive()) return;
        if (!mount.isTameGrabAlly(rider)) return;
        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof net.minecraft.world.entity.Mob attacker) || attacker instanceof OWEntity) return;
        if (attacker.getRootVehicle() == mount.getRootVehicle()) return;
        if (net.tiew.operationWild.entity.bosses.OWBossEntity.isBossDamage(source)) return;
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)) return;
        event.setCanceled(true);
        mount.hurt(source, event.getAmount());
    }

    @SubscribeEvent
    public static void onTranquilizerArrowDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof TranquilizerArrow) {
            event.setAmount(event.getAmount() * TranquilizerArrow.DAMAGE_FACTOR);
        }
        if (event.getSource().getDirectEntity() instanceof TranquilizerDart) {
            event.setAmount(event.getAmount() * TranquilizerDart.DAMAGE_FACTOR);
        }
    }

    @SubscribeEvent
    public static void onGorillaClimbDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();

        net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla = null;
        if (victim instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity self) gorilla = self;
        else if (victim.getVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity mount) gorilla = mount;

        if (gorilla == null || (!gorilla.isClimbing() && !gorilla.isVaulting())) return;

        DamageSource source = event.getSource();
        if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.FLY_INTO_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.CRAMMING)
                || source.is(net.minecraft.world.damagesource.DamageTypes.FALL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClimberClingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        net.minecraft.world.entity.Entity bearer = victim instanceof net.tiew.operationWild.entity.OWClimberEntity ? victim : victim.getVehicle();
        if (!(bearer instanceof net.tiew.operationWild.entity.OWClimberEntity climber) || !climber.isClinging()) return;

        DamageSource source = event.getSource();
        if (source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.FLY_INTO_WALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.CRAMMING)
                || source.is(net.minecraft.world.damagesource.DamageTypes.FALL)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onSentinelShieldedDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide() || event.getAmount() <= 0f) return;
        if (net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.findGuardian(victim) == null) return;
        event.setAmount(event.getAmount() * (1f - net.tiew.operationWild.entity.attacks.OWAttacksConstants.Giraffe.SENTINEL_DAMAGE_REDUCTION));
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onSentinelFatalBlow(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        float damage = event.getNewDamage();
        if (damage <= 0f || damage < victim.getHealth()) return;
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity guardian =
                net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity.findGuardian(victim);
        if (guardian == null) return;
        event.setNewDamage(0f);
        guardian.absorbFatalBlow(victim, damage);
    }

    @SubscribeEvent
    public static void onBossHitsTamedBeast(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof OWEntity beast) || !beast.isTame()) return;
        if (beast.level().isClientSide()) return;
        if (!net.tiew.operationWild.entity.bosses.OWBossEntity.isBossDamage(event.getSource())) return;
        event.setAmount(event.getAmount() * net.tiew.operationWild.entity.bosses.OWBossEntity.TAMED_BEAST_DAMAGE_FACTOR);
    }

    @SubscribeEvent
    public static void onTribeFriendlyFire(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        DamageSource source = event.getSource();
        if (OWEntity.shareTribe(source.getEntity(), victim)
                || OWEntity.shareTribe(source.getDirectEntity(), victim)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBeeIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Bee bee)) {
            return;
        }

        DamageSource source = event.getSource();
        if (source == null) {
            return;
        }

        LivingEntity attacker = null;

        if (source.getDirectEntity() instanceof LivingEntity directEntity) {
            attacker = directEntity;
        }
        else if (source.getEntity() instanceof LivingEntity sourceEntity) {
            attacker = sourceEntity;
        }

        if (attacker == null) {
            return;
        }

        if (attacker instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }

        List<KodiakEntity> kodiaks = bee.level().getEntitiesOfClass(KodiakEntity.class,
                bee.getBoundingBox().inflate(18));

        for (KodiakEntity kodiak : kodiaks) {
            kodiak.setTarget(attacker);
        }
    }

    @SubscribeEvent
    public static void onPlayerTrySleep(CanPlayerSleepEvent event) {
        Player player = event.getEntity();
        Level level = player.level();

        if (hasTeddyBearNearby(player, level)) {
            event.setProblem(null);
        }
    }

    private static boolean hasTeddyBearNearby(Player player, Level level) {
        BlockPos playerPos = player.blockPosition();
        int radius = 3;

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checkPos = playerPos.offset(x, y, z);
                    if (level.getBlockState(checkPos).is(OWBlocks.TEDDY_BEAR.get())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}