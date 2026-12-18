package net.tiew.operationWild.event;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.OnlyIn;
import net.tiew.operationWild.ClientConfig;
import net.tiew.operationWild.entity.animals.aquatic.OrcaEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.behavior.OWFearHandler;
import net.tiew.operationWild.entity.IOWWaypointEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.client.MousePositionSaver;
import net.tiew.operationWild.entity.misc.SeaBugEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.variants.CrocodileVariant;
import net.tiew.operationWild.entity.variants.KodiakVariant;
import net.tiew.operationWild.entity.variants.KangarooVariant;
import net.tiew.operationWild.entity.variants.BoaVariant;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.tiew.operationWild.core.OWDatasSave;
import net.tiew.operationWild.quests.CosmeticsQuestsRegistry;
import net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity;
import net.tiew.operationWild.entity.animals.terrestrial.*;
import net.tiew.operationWild.networking.ClientKillData;
import net.tiew.operationWild.screen.player.adventurer_manuscript.AdventurerManuscriptScreen;
import net.tiew.operationWild.entity.variants.TigerVariant;
import net.tiew.operationWild.particle.OWParticles;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.gui.*;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.item.custom.MayaBlowpipeItem;
import net.tiew.operationWild.entity.attacks.OWAttackLogic;
import net.tiew.operationWild.entity.attacks.OWAttacksHandler;
import net.tiew.operationWild.entity.attacks.OWPassive;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.*;
import net.tiew.operationWild.core.OWDamageSources;
import net.tiew.operationWild.core.OWKeysBinding;

import java.io.*;
import java.util.*;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = OperationWild.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ClientEvents {

    public static boolean isNotifiedOWBook = false;

    private static int questUpdateTick = 0;
    private static boolean pendingWarning = false;
    private static int warningTick = 0;

    @SubscribeEvent
    public static void onDebate(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null || mc.screen != null) return;
        int button = event.getButton();
        if (button != 0 && button != 1) return;
        if (RightClickAlertOverlay.captorOf(player) == null) return;
        if (button == 0) event.setCanceled(true);
        if (event.getAction() != 1) return;
        if (!RightClickAlertOverlay.tryStruggle(button == 0)) return;

        OWNetworkHandler.sendToServer(new OWEntityGrabManagerPacket(true));
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();

        if (player.getMainHandItem().is(OWItems.REPTILIAN_DAGGER.get())) {
            if (player.getOffhandItem().is(OWItems.REPTILIAN_DAGGER.get())) {
                player.swing(InteractionHand.OFF_HAND, true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerInput(MovementInputUpdateEvent event) {
        Entity entity = event.getEntity();

        if (entity != null && entity instanceof Player player) {
            if (player.getVehicle() instanceof CrocodileEntity crocodile && crocodile.getGrabbedTarget() == player ||
                    player.getVehicle() instanceof TigerEntity tiger && tiger.getGrabbedTarget() == player ||
                    player.getVehicle() instanceof BoaEntity boa && boa.getGrabbedTarget() == player ||
                    player.getVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity orangutan && orangutan.holdsPrey(player)) {
                event.getInput().shiftKeyDown = false;
            }

            // Peur primitive : on est cramponné à une bête qui rue, on ne choisit pas de descendre.
            // La crise se subit jusqu'au bout, sauter en marche n'en fait pas partie.
            if (OWFearOverlay.panickingMount(player) != null) {
                event.getInput().shiftKeyDown = false;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        // Waypoints : rien à sauvegarder ici, la sauvegarde du monde s'en est déjà chargée. On se
        // contente de tout oublier, pour que la partie suivante ne puisse hériter de rien.
        net.tiew.operationWild.waypoint.OWClientWaypoints.clear();
        computedClusters.clear();
        clusterPopSmoothed.clear();
        waypointStates.clear();
        computedWaypoints.clear();
        currentEntityIds.clear();
        cachedWorldName = null;
        pendingWarning = false;
        warningTick = 0;
        currentVenomBlur = null;
        maxEffectDuration = 0;
        setBlurPercentage(0);
    }

    @SubscribeEvent
    public static void onMouseClick(InputEvent.MouseButton.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        boolean leftButtonIsPressed = event.getButton() == 0 && event.getAction() == 1;
        boolean rightButtonIsPressed = event.getButton() == 1 && event.getAction() == 1;

        if (minecraft.screen != null &&
                (minecraft.screen instanceof InventoryScreen ||
                        minecraft.screen instanceof ContainerScreen)) {
            return;
        }

        if (leftButtonIsPressed && net.tiew.operationWild.client.platform.OWPlatformClient.capturesAttack()) return;
        if (rightButtonIsPressed && net.tiew.operationWild.client.platform.OWPlatformClient.capturesUse()) return;
        if (player != null) {
            Entity ridingEntity = player.getRootVehicle();
            if (ridingEntity instanceof Submarine) {
                if (rightButtonIsPressed && canUseRightClick(minecraft)) {
                    OWNetworkHandler.sendToServer(new ClientPressedRightClick());
                }
            } else if (ridingEntity instanceof OWEntity entity && entity.isAlive() && entity.isRideEquipped()) {
                if (entity instanceof CrocodileEntity crocodile && crocodile.crocodileBehaviorHandler.isReadyForTaming() && !crocodile.isTame()) {
                    if (leftButtonIsPressed && !OWAttackLogic.isCharging) {
                        boolean isScreenOpen = minecraft.screen != null;
                        OWNetworkHandler.sendToServer(new ClientPressedLeftClick(isScreenOpen));
                    } else if (rightButtonIsPressed && canUseRightClick(minecraft)) {
                        OWNetworkHandler.sendToServer(new ClientPressedRightClick());
                    }
                } else if (entity.isTame()) {
                    if (leftButtonIsPressed && !OWAttackLogic.isCharging) {
                        boolean isScreenOpen = minecraft.screen != null;
                        OWNetworkHandler.sendToServer(new ClientPressedLeftClick(isScreenOpen));
                    } else if (rightButtonIsPressed && canUseRightClick(minecraft)) {
                        OWNetworkHandler.sendToServer(new ClientPressedRightClick());
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();

        // Dans une gueule d'orque, aucun écran du mod ne s'ouvre. Le joueur y est passager de la
        // bête : sans ce refus, l'inventaire de sa « monture » lui restait accessible — c'est-à-dire
        // celui de ce qui est en train de le dévorer — au même titre que le manuscrit ou la tribu.
        if (minecraft.player != null
                && net.tiew.operationWild.entity.animals.aquatic.OrcaEntity.isSwallowed(minecraft.player)) {
            return;
        }

        // Renoncement aux didacticiels : traité avant tout le reste, et sans autre condition que
        // d'en avoir un sous les yeux — la touche ne fait rien le reste du temps.
        if (event.getAction() == GLFW.GLFW_PRESS
                && OWIndicationOverlay.isSkipKey(event.getKey(), event.getScanCode())
                && OWIndicationOverlay.skipAll()) {
            return;
        }

        // Chevaucher l'emporte sur porter : à cheval sur une bête avec un panda roux sur l'épaule,
        // c'est l'inventaire de la monture qui s'ouvre, jamais celui du passager.
        OWEntity owEntity = net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity
                .resolveControlledEntity(minecraft.player);
        if (owEntity != null) {

            // Inventaire bloqué tant qu'un didacticiel (vie / énergie / niveau / attaques) est affiché.
            if (OWKeysBinding.PET_INVENTORY.isDown() && event.getAction() == GLFW.GLFW_PRESS
                    && (owEntity.isTame() || owEntity instanceof Submarine)
                    && !OWIndicationOverlay.isActive()) {
                OWNetworkHandler.sendToServer(new OpenOWInventoryPacket());
            }
        }
        if (minecraft.player != null && OWKeysBinding.OW_ENTITY_JOURNAL.isDown()) {
            minecraft.setScreen(new AdventurerManuscriptScreen());
            isNotifiedOWBook = false;
            minecraft.player.playSound(SoundEvents.BOOK_PAGE_TURN);
        }
        // Menu de tribu (touche T) : demande les données au serveur puis ouvre l'écran.
        if (minecraft.player != null && OWKeysBinding.OW_TRIBE_MENU.isDown()
                && event.getAction() == GLFW.GLFW_PRESS
                && minecraft.screen == null
                && !OWIndicationOverlay.isActive()) {
            OWNetworkHandler.sendToServer(new net.tiew.operationWild.networking.packets.to_server.OpenTribeMenuPacket());
            minecraft.setScreen(new net.tiew.operationWild.screen.tribe.OWTribeMenuScreen());
        }
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().is(OWItems.SEABUG.get()) || player.getOffhandItem().is(OWItems.SEABUG.get())) {
            if (!player.isCreative()) {
                event.getInput().jumping = false;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(ClientPlayerNetworkEvent.LoggingIn event) {
        currentVenomBlur = null;
        maxEffectDuration = 0;
        setBlurPercentage(0);

        // Les quêtes sont propres à chaque individu et gérées côté serveur : chaque OWEntity tire et
        // remet à zéro ses quêtes sur son tick, puis synchronise son cavalier. Plus de reset client ici.
        String worldName = getWorldName(event.getPlayer());
        ClientKillData.createEmptyFile(worldName);

        // Waypoints : rien n'est deviné ni relu sur le disque du client. On repart d'une mémoire
        // vierge, que le serveur du monde où l'on vient d'entrer remplira lui-même.
        net.tiew.operationWild.waypoint.OWClientWaypoints.clear();
        waypointStates.clear();
        computedWaypoints.clear();
        computedClusters.clear();
        clusterPopSmoothed.clear();
        currentEntityIds.clear();
    }

    private static String cachedWorldName = null;

    public static String getWorldName(Player player) {
        if (cachedWorldName != null) return cachedWorldName;

        Minecraft mc = Minecraft.getInstance();

        if (mc.hasSingleplayerServer() && mc.getSingleplayerServer() != null) {
            try {
                java.nio.file.Path root = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT);
                cachedWorldName = root.toAbsolutePath().normalize().getFileName().toString();
            } catch (Exception ignored) {
                cachedWorldName = mc.getSingleplayerServer().getWorldData().getLevelName();
            }
            return cachedWorldName;
        }

        if (mc.getCurrentServer() != null) {
            cachedWorldName = "multiplayer_" + mc.getCurrentServer().ip
                    .replace(":", "_").replace(".", "_");
            return cachedWorldName;
        }

        return "unknown_world";
    }


    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        ItemStack stack = event.getItemStack();

        if (stack.getItem() instanceof MayaBlowpipeItem) {
            LocalPlayer player = Minecraft.getInstance().player;

            if (player != null && player.isUsingItem() && player.getUseItem() == stack) {
                float chargeProgress = MayaBlowpipeItem.getChargeProgress(stack, player);
                applyBlowpipeRotation(event.getPoseStack(), chargeProgress, event.getHand());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
        OWDatasSave.loadFromFile();
        if (!OWDatasSave.hasSeenDevWarning()) {
            pendingWarning = true;
            warningTick = 10;
        }
    }

    private static void applyBlowpipeRotation(PoseStack poseStack, float chargeProgress, InteractionHand hand) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        double yTranslate = 1.0D - (chargeProgress * 0.25D);
        double zTranslate = 0.9D - (chargeProgress * 0.125D);

        if (hand == InteractionHand.OFF_HAND) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-110));
            poseStack.mulPose(Axis.ZP.rotationDegrees(90));
            poseStack.translate(0.35D, yTranslate, zTranslate);
        } else {
            poseStack.mulPose(Axis.YP.rotationDegrees(110));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-90));
            poseStack.translate(-0.35D, yTranslate, zTranslate);
        }
    }

    @SubscribeEvent
    public static void onPlayerAttackEntity(AttackEntityEvent event) {

        Player player = event.getEntity();
        if (player.getVehicle() instanceof OWEntity) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (player.getVehicle() instanceof OWEntity) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        Player player = Minecraft.getInstance().player;

        // Ouverture et verdict d'un duel : les commandes sont rendues à la fin de l'animation.
        if (OWArenaClashOverlay.isPlaying() || OWArenaVictoryOverlay.isPlaying()
                || (player != null && net.tiew.operationWild.entity.misc.SlothStatus.isActive(player, net.tiew.operationWild.entity.misc.SlothStatus.REWIND))) {
            var input = event.getInput();
            input.forwardImpulse = 0f;
            input.leftImpulse = 0f;
            input.up = input.down = input.left = input.right = false;
            input.jumping = false;
            input.shiftKeyDown = false;
            return;
        }

        if (player != null && !player.isCreative()) {
            boolean holdingSeaBug = player.getMainHandItem().is(OWItems.SEABUG.get()) || player.getOffhandItem().is(OWItems.SEABUG.get());
            if (holdingSeaBug) {
                event.getInput().shiftKeyDown = false;
            }
        }
    }

    private static boolean canUseRightClick(Minecraft minecraft) {
        return minecraft.player != null && !OWItemUseRestrictions.isUsableItem(minecraft.player.getMainHandItem())
                && !(minecraft.player.getMainHandItem().getItem() instanceof MayaBlowpipeItem);
    }

    @SubscribeEvent
    public static void onHypnosisCameraPull(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;
        if (player.isCreative() || player.isSpectator()) return;

        net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa = player.level()
                .getEntitiesOfClass(net.tiew.operationWild.entity.animals.terrestrial.BoaEntity.class,
                        player.getBoundingBox().inflate(12.0))
                .stream()
                .filter(b -> b.isHypnotizing() && b.getHypnosisTargetId() == player.getId())
                .findFirst().orElse(null);
        if (boa == null) {
            wasHypnotized = false;
            return;
        }

        if (!wasHypnotized) {
            hypnosisOverlayStart = System.currentTimeMillis();
            wasHypnotized = true;
        }

        Vec3 eyes = boa.getEyePosition();
        double dx = eyes.x - player.getX();
        double dz = eyes.z - player.getZ();
        double dy = eyes.y - player.getEyeY();
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float wantedYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        float wantedPitch = (float) (-(Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG));

        float dt = (float) mc.getTimer().getRealtimeDeltaTicks();
        float pull = Mth.clamp(dt * HYPNOSIS_PULL_SPEED, 0f, 1f);

        float newYaw = approachAngle(player.getYRot(), wantedYaw, pull);
        float newPitch = Mth.clamp(approachAngle(player.getXRot(), wantedPitch, pull), -90f, 90f);
        player.setYRot(newYaw);
        player.yRotO = newYaw;
        player.setXRot(newPitch);
        player.xRotO = newPitch;
        player.setYHeadRot(newYaw);
        player.yHeadRot = newYaw;
        player.yHeadRotO = newYaw;
        player.yBodyRot = newYaw;
        player.yBodyRotO = newYaw;
        event.setYaw(newYaw);
        event.setPitch(newPitch);
    }

    private static final float HYPNOSIS_PULL_SPEED = 0.25f;

    @SubscribeEvent
    public static void onSquidPreyGaze(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) return;
        if (player.isCreative() || player.isSpectator()) return;

        net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid = player.level()
                .getEntitiesOfClass(net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.class,
                        player.getBoundingBox().inflate(SQUID_GAZE_SEARCH))
                .stream()
                .filter(s -> s.holdsGazeOf(player))
                .findFirst().orElse(null);
        if (squid == null) return;

        float partialTick = (float) event.getPartialTick();
        Vec3 beak = squid.beakPosition(partialTick);
        Vec3 eyes = player.getEyePosition(partialTick);
        double dx = beak.x - eyes.x;
        double dz = beak.z - eyes.z;
        double dy = beak.y - eyes.y;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        float wantedYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        float wantedPitch = (float) (-(Mth.atan2(dy, horiz) * Mth.RAD_TO_DEG));

        int seabugPhase = squid.getSeabugPhase();
        boolean scare = seabugPhase == net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.SEABUG_JUMPSCARE;
        float dt = (float) mc.getTimer().getRealtimeDeltaTicks();
        float pull = 1f - (float) Math.exp(-dt * (scare ? SQUID_SCARE_PULL_SPEED : SQUID_GAZE_PULL_SPEED));

        float newYaw = approachAngle(player.getYRot(), wantedYaw, pull);
        float newPitch = Mth.clamp(approachAngle(player.getXRot(), wantedPitch, pull), -90f, 90f);
        player.setYRot(newYaw);
        player.yRotO = newYaw;
        player.setXRot(newPitch);
        player.xRotO = newPitch;
        player.setYHeadRot(newYaw);
        player.yHeadRot = newYaw;
        player.yHeadRotO = newYaw;

        float shakeYaw = 0f;
        float shakePitch = 0f;
        float shakeRoll = 0f;
        double now = System.currentTimeMillis();
        if (scare) {
            float since = squid.tickCount - squid.seabugPhaseStartTick + partialTick;
            float strike = since - net.tiew.operationWild.entity.attacks.OWAttacksConstants.ColossalSquid.SEABUG_STRIKE_TICK;
            float amplitude = SQUID_SCARE_SHAKE * (float) Math.exp(-since / 10f)
                    + (strike >= 0f ? SQUID_STRIKE_SHAKE * (float) Math.exp(-strike / 6f) : 0f);
            shakeYaw = amplitude * (float) Math.sin(now / 23.0);
            shakePitch = amplitude * (float) Math.cos(now / 31.0);
            shakeRoll = amplitude * 0.6f * (float) Math.sin(now / 41.0);
        } else if (seabugPhase == net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity.SEABUG_SHAKE) {
            float thrash = squid.seabugThrash(partialTick);
            shakeYaw = thrash * SQUID_THRASH_FOLLOW + SQUID_THRASH_SHAKE * (float) Math.sin(now / 29.0);
            shakePitch = SQUID_THRASH_SHAKE * 0.8f * (float) Math.cos(now / 37.0);
            shakeRoll = -thrash * SQUID_THRASH_ROLL;
        }
        event.setYaw(newYaw + shakeYaw);
        event.setPitch(newPitch + shakePitch);
        event.setRoll(event.getRoll() + shakeRoll);
    }

    private static final double SEABUG_HULL_PIVOT = 1.7;
    private static final double SQUID_GAZE_SEARCH = 32.0;
    private static final float SQUID_GAZE_PULL_SPEED = 0.15f;
    private static final float SQUID_SCARE_PULL_SPEED = 0.7f;
    private static final float SQUID_SCARE_SHAKE = 9f;
    private static final float SQUID_STRIKE_SHAKE = 14f;
    private static final float SQUID_THRASH_FOLLOW = 0.35f;
    private static final float SQUID_THRASH_SHAKE = 2.2f;
    private static final float SQUID_THRASH_ROLL = 0.5f;

    private static float approachAngle(float current, float wanted, float fraction) {
        return current + Mth.wrapDegrees(wanted - current) * fraction;
    }

    private static boolean wasHypnotized = false;
    private static long hypnosisOverlayStart = -1L;

    private static final ResourceLocation HYP_OVERLAY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/gui/hypnosis_overlay.png");
    private static final int HYP_OVERLAY_FRAME_W = 64;
    private static final int HYP_OVERLAY_FRAME_H = 64;
    private static final int HYP_OVERLAY_FRAMES = 1;
    private static final long HYP_OVERLAY_DURATION_MS = 1500;
    private static final long HYP_OVERLAY_FRAME_MS = 60;
    private static final float HYP_OVERLAY_SCALE = 2.3f;

    /**
     * Escamote <b>tout</b> le HUD pendant les cinématiques d'arène, comme le ferait F1 : barre
     * d'action, vie, faim, expérience, tchat, effets…
     *
     * <p>On supprime les couches à la source plutôt que de basculer {@code options.hideGui} : ce
     * réglage appartient au joueur, et le forcer obligerait à le restaurer — au moindre chemin de
     * sortie oublié, l'interface resterait éteinte. Ici, il suffit que la cinématique s'achève pour
     * que tout revienne, sans état à défaire.</p>
     *
     * <p>Nos propres animations ne passent pas par une couche mais par {@code RenderGuiEvent.Post},
     * qui est émis après cette phase : elles restent donc affichées.</p>
     */
    /**
     * Une proie dans la gueule d'une orque n'existe plus à l'écran.
     *
     * <p>Le rendu est coupé <b>à la racine</b>, avant que le renderer de la créature ne s'exécute :
     * son modèle disparaît, mais aussi tout ce qu'il dessine par-dessus — plaque de nom, et pour les
     * créatures du mod la ribambelle d'informations d'{@code OWRendererUtils} (niveau, propriétaire,
     * bannière de tribu, jauges). Les rendre invisibles ne suffisait pas : l'invisibilité n'agit que
     * sur le corps, et ces surcouches continuaient de flotter au-dessus de la tête de l'orque comme
     * si de rien n'était.</p>
     *
     * <p>Le joueur avalé est couvert par la même passe, {@code RenderPlayerEvent} dérivant de
     * celle-ci.</p>
     */
    @SubscribeEvent
    public static void onRenderSwallowedEntity(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        if (net.tiew.operationWild.entity.animals.aquatic.OrcaEntity.isSwallowed(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderGuiLayer(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
        if (net.tiew.operationWild.gui.OWCinematicState.anyPlaying()) { event.setCanceled(true); return; }

        // Sortie de combat de la monture : la jauge prend la place de la barre d'expérience — ou de
        // celle de saut, selon l'espèce. Les deux occupent la même bande, on écarte donc celle qui
        // se présente et on dessine la nôtre à la suite (cf. onRenderStage).
        if (net.tiew.operationWild.gui.OWCombatBarOverlay.isActive()
                && (event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.EXPERIENCE_BAR)
                || event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.JUMP_METER))) {
            event.setCanceled(true);
        }

        if (event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.FOOD_LEVEL)) {
            Player player = Minecraft.getInstance().player;
            if (player != null && (player.getVehicle() != null
                    || net.tiew.operationWild.entity.OWCarriedCompanions.getCarried(player) != null
                    || net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(player) != null)) {
                event.setCanceled(true);
                Entity foodVehicle = player.getVehicle();
                if (!(foodVehicle instanceof LivingEntity) || foodVehicle instanceof OWEntity) {
                    Minecraft.getInstance().gui.rightHeight += 10;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLevelUpOverlay(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        OWLevelUpOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
        OWCoinGainOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
        // Duel d'arène : rendu en dernier pour passer par-dessus tout le HUD.
        net.tiew.operationWild.gui.OWArenaClashOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
        net.tiew.operationWild.gui.OWArenaVictoryOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
        net.tiew.operationWild.gui.OWXpGainOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
        net.tiew.operationWild.gui.OWTamingXpGainOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
        // Quand on chevauche un pet, l'indication est rendue par onRenderStage (après le HUD, donc au-dessus).
        // Ici, on ne la rend que hors monture (ex : tip de niveau reçu sans être monté).
        boolean mountedOnPet = mc.player.getVehicle() instanceof OWEntity ow && !(ow instanceof Submarine);
        if (!mountedOnPet) {
            OWIndicationOverlay.render(event.getGuiGraphics(),
                    event.getGuiGraphics().guiWidth(),
                    event.getGuiGraphics().guiHeight());
        }
    }

    /** Empêche l'ouverture de l'inventaire du joueur tant qu'un didacticiel est affiché. */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (OWIndicationOverlay.isActive() && event.getNewScreen() instanceof InventoryScreen) {
            event.setCanceled(true);
        }
    }

    /** Rendu des indications par-dessus l'écran d'inventaire de l'entité (les hooks HUD ne tournent pas écran ouvert). */
    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof net.tiew.operationWild.screen.entity.OWInventoryScreen) {
            OWIndicationOverlay.render(event.getGuiGraphics(),
                    event.getGuiGraphics().guiWidth(),
                    event.getGuiGraphics().guiHeight());
        }

        // Animations d'obtention de récompense (XP / pièces / exp. d'apprivoisement) rendues PAR-DESSUS
        // les écrans (ex : franchissement d'un palier de la Piste Sauvage écran ouvert). Le HUD ne
        // s'affiche pas quand un écran est ouvert, d'où ce rendu dédié à z élevé.
        GuiGraphics g = event.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight();
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        OWCoinGainOverlay.render(g, w, h);
        net.tiew.operationWild.gui.OWXpGainOverlay.render(g, w, h);
        net.tiew.operationWild.gui.OWTamingXpGainOverlay.render(g, w, h);
        g.pose().popPose();
    }

    @SubscribeEvent
    public static void onRenderHypnosisOverlay(RenderGuiEvent.Post event) {
        if (hypnosisOverlayStart < 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        long el = System.currentTimeMillis() - hypnosisOverlayStart;
        if (el > HYP_OVERLAY_DURATION_MS) {
            hypnosisOverlayStart = -1L;
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int sw = g.guiWidth(), sh = g.guiHeight();
        float t = el / (float) HYP_OVERLAY_DURATION_MS;

        float alpha = Mth.clamp(1f - t, 0f, 1f);
        float pop = 1f - (float) Math.pow(1f - Math.min(t / 0.25f, 1f), 3);
        float scale = HYP_OVERLAY_SCALE * (0.7f + 0.3f * pop);
        float yDrift = -t * sh * 0.06f;

        int frame = (int) (el / HYP_OVERLAY_FRAME_MS) % HYP_OVERLAY_FRAMES;

        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, alpha);
        g.pose().pushPose();
        g.pose().translate(sw / 2f, sh / 2f + yDrift, 0);
        g.pose().scale(scale, scale, 1f);
        g.pose().translate(-HYP_OVERLAY_FRAME_W / 2f, -HYP_OVERLAY_FRAME_H / 2f, 0);
        g.blit(HYP_OVERLAY_TEXTURE, 0, 0, 0f, (float) frame * HYP_OVERLAY_FRAME_H,
                HYP_OVERLAY_FRAME_W, HYP_OVERLAY_FRAME_H,
                HYP_OVERLAY_FRAME_W, HYP_OVERLAY_FRAME_H * HYP_OVERLAY_FRAMES);
        g.pose().popPose();
        g.setColor(1f, 1f, 1f, 1f);
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }

    private static net.tiew.operationWild.entity.animals.terrestrial.BoaEntity localHypnotizingBoa() {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.level == null || p.isCreative() || p.isSpectator()) return null;
        return p.level().getEntitiesOfClass(
                        net.tiew.operationWild.entity.animals.terrestrial.BoaEntity.class,
                        p.getBoundingBox().inflate(12.0))
                .stream()
                .filter(b -> b.isHypnotizing() && b.getHypnosisTargetId() == p.getId())
                .findFirst().orElse(null);
    }

    private static float hypnoScreenAlpha = 0f;
    private static final float HYPNO_VEIL_MIN_ALPHA = 0.10f;
    private static final float HYPNO_VEIL_MAX_ALPHA = 0.25f;

    @SubscribeEvent
    public static void onRenderHypnosisScreen(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        boolean active = localHypnotizingBoa() != null;
        float dt = (float) mc.getTimer().getRealtimeDeltaTicks();
        float fade = Mth.clamp(dt * 0.18f, 0f, 1f);
        hypnoScreenAlpha += ((active ? 1f : 0f) - hypnoScreenAlpha) * fade;
        if (hypnoScreenAlpha < 0.01f) {
            if (!active) hypnoScreenAlpha = 0f;
            return;
        }

        GuiGraphics g = event.getGuiGraphics();
        int sw = g.guiWidth(), sh = g.guiHeight();
        float time = (System.currentTimeMillis() % 1_000_000L) / 1000f;
        float mid = (HYPNO_VEIL_MIN_ALPHA + HYPNO_VEIL_MAX_ALPHA) * 0.5f;
        float amp = (HYPNO_VEIL_MAX_ALPHA - HYPNO_VEIL_MIN_ALPHA) * 0.5f;
        float osc = mid + amp * (float) Math.sin(time * 1.3);
        int aInt = (int) (hypnoScreenAlpha * osc * 255f);
        if (aInt <= 0) return;

        float cx = sw / 2f + (float) Math.sin(time * 2.1) * sw * 0.025f;
        float cy = sh / 2f + (float) Math.cos(time * 1.7) * sh * 0.025f;
        int rings = 24;
        int cycle = (int) (time * 6);

        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        for (int i = 1; i <= rings; i++) {
            float fo = i / (float) rings;
            float fi = (i - 1) / (float) rings;
            boolean yellow = ((i + cycle) & 1) == 0;
            int col = (aInt << 24) | (yellow ? 0xFFE000 : 0xE000E0);

            int ox0 = (int) (cx - cx * fo), oy0 = (int) (cy - cy * fo);
            int ox1 = (int) (cx + (sw - cx) * fo), oy1 = (int) (cy + (sh - cy) * fo);
            int ix0 = (int) (cx - cx * fi), iy0 = (int) (cy - cy * fi);
            int ix1 = (int) (cx + (sw - cx) * fi), iy1 = (int) (cy + (sh - cy) * fi);

            g.fill(ox0, oy0, ox1, iy0, col);
            g.fill(ox0, iy1, ox1, oy1, col);
            g.fill(ox0, iy0, ix0, iy1, col);
            g.fill(ix1, iy0, ox1, iy1, col);
        }
        com.mojang.blaze3d.systems.RenderSystem.disableBlend();
    }

    @SubscribeEvent
    public static void onClientTick(PlayerTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.getEntity() != minecraft.player) return;

        if (pendingWarning) {
            if (warningTick > 0) {
                warningTick--;
            } else if (minecraft.screen == null) {
                pendingWarning = false;
                minecraft.setScreen(new net.tiew.operationWild.screen.OWDevWarningScreen());
            }
        }

        if (minecraft.level != null && minecraft.level.isClientSide()) {
            if (minecraft.player != null && minecraft.player.getVehicle() instanceof OWEntity owEntity) {
                // Conducteur = passager principal (index 0), comme la permission d'attaque côté serveur.
                boolean isDriver = !owEntity.getPassengers().isEmpty()
                        && owEntity.getPassengers().get(0) == minecraft.player;

                if (isDriver) {
                    boolean isSprintKeyDown = minecraft.options.keySprint.isDown();
                    OWNetworkHandler.sendToServer(new OWRunningPacket(isSprintKeyDown));

                    // Le didacticiel des attaques ne concerne QUE le conducteur : un passager annexe
                    // ne peut pas attaquer, donc pas de « appuyez sur X pour afficher les attaques ».
                    if (owEntity.getId() != lastTutorialVehicleId) {
                        lastTutorialVehicleId = owEntity.getId();
                        tryShowMountTutorials(owEntity);
                    }
                }
            } else if (minecraft.player == null || !(minecraft.player.getVehicle() instanceof OWEntity)) {
                lastTutorialVehicleId = -1;
            }
        }
    }

    private static int lastTutorialVehicleId = -1;

    /**
     * Didacticiels au montage d'un animal APPRIVOISÉ (uniquement package entity.animals.* : exclut
     * véhicules misc et boss).
     * <ul>
     *   <li>Première entité jamais chevauchée (une fois, tous mondes confondus) : séquence
     *       Vie → Énergie → Attaques/touche → Cartes d'attaque.</li>
     *   <li>Le message « touche d'attaque » (8 s) est le seul qui se répète à chaque nouvelle espèce.</li>
     * </ul>
     */
    private static void tryShowMountTutorials(OWEntity entity) {
        if (!entity.isTame()) return;
        if (!entity.getClass().getPackageName().startsWith("net.tiew.operationWild.entity.animals")) return;

        String speciesId = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE
                .getKey(entity.getType()).toString();

        boolean firstEntity = !net.tiew.operationWild.core.OWTutorialData.hasSeenMountTutorial();
        boolean newSpecies = !net.tiew.operationWild.core.OWTutorialData.hasSeenAttacksTutorial(speciesId);
        boolean cameraTip = !net.tiew.operationWild.core.OWTutorialData.hasSeenCameraTutorial();
        if (!firstEntity && !newSpecies && !cameraTip) return;
        if (!firstEntity && !newSpecies) {
            enqueueCameraTutorial();
            return;
        }

        if (firstEntity) {
            OWIndicationOverlay.enqueue(Component.translatable("indication.ow.tuto_health"), 200, OWIndicationOverlay.Anchor.HEALTH);
            OWIndicationOverlay.enqueue(Component.translatable("indication.ow.tuto_energy"), 200, OWIndicationOverlay.Anchor.ENERGY);
            // Message d'attaque : au centre en bas, et ne disparaît qu'après maintien de la touche 1 s.
            OWIndicationOverlay.enqueue(buildAttacksIndication(entity), 200, OWIndicationOverlay.Anchor.BOTTOM, true);
            OWIndicationOverlay.enqueue(Component.translatable("indication.ow.tuto_attack_cards"), 200, OWIndicationOverlay.Anchor.ATTACKS);
            if (cameraTip) enqueueCameraTutorial();
            net.tiew.operationWild.core.OWTutorialData.markMountTutorialSeen();
            net.tiew.operationWild.core.OWTutorialData.markAttacksTutorialSeen(speciesId);
        } else {
            // Nouvelle espèce : même comportement que le tuto de base (maintien de la touche 1 s pour valider).
            OWIndicationOverlay.enqueue(buildAttacksIndication(entity), 200, OWIndicationOverlay.Anchor.BOTTOM, true);
            if (cameraTip) enqueueCameraTutorial();
            net.tiew.operationWild.core.OWTutorialData.markAttacksTutorialSeen(speciesId);
        }
    }

    private static void enqueueCameraTutorial() {
        Style bold = Style.EMPTY.withBold(true);
        Component shoulderKey = OWKeysBinding.OW_SHOULDER_CAMERA.getTranslatedKeyMessage().copy().withStyle(bold);
        Component viewKey = Minecraft.getInstance().options.keyTogglePerspective.getTranslatedKeyMessage().copy().withStyle(bold);
        OWIndicationOverlay.enqueue(Component.translatable("indication.ow.tuto_camera", viewKey, shoulderKey), 200, OWIndicationOverlay.Anchor.CENTER);
        net.tiew.operationWild.core.OWTutorialData.markCameraTutorialSeen();
    }

    /** Construit l'indication « afficher les attaques » : nom d'espèce coloré+gras et touche en gras. */
    private static Component buildAttacksIndication(OWEntity entity) {
        Component species = entity.getType().getDescription().copy()
                .withStyle(Style.EMPTY.withColor(net.minecraft.network.chat.TextColor.fromRgb(entity.getEntityColor())).withBold(true));
        Component key = OWKeysBinding.OW_ATTACKS_INFO.getTranslatedKeyMessage().copy()
                .withStyle(Style.EMPTY.withBold(true));
        return Component.translatable("indication.ow.show_attacks", species, key);
    }

    private static void spawnGoldTrailParticles(Player player, LivingEntity entity, float yRot) {
        if (entity.getDeltaMovement().horizontalDistanceSqr() > 4e-4) {
            var rand = entity.getRandom();
            float yaw = (float) Math.toRadians(yRot);
            for (int p = 0; p < 18; p++) {
                double bx = entity.getX() - Math.sin(yaw) * (0.3 + rand.nextDouble() * 0.8) + (rand.nextDouble() - 0.5) * 0.8;
                double by = entity.getY() + rand.nextDouble() * 1.0;
                double bz = entity.getZ() + Math.cos(yaw) * (0.3 + rand.nextDouble() * 0.8) + (rand.nextDouble() - 0.5) * 0.8;
                player.level().addParticle(
                        OWParticles.GOLD_TRAIL_PARTICLE.get(),
                        bx, by, bz,
                        (rand.nextDouble() - 0.5) * 0.05, 0.02 + rand.nextDouble() * 0.04, (rand.nextDouble() - 0.5) * 0.05);
            }
        }
    }

    private static boolean hasGoldCosmetic(OWEntity entity) {
        if (entity instanceof TigerEntity tiger) return tiger.getVariant() == TigerVariant.Cosmetics.GOLD.variant;
        if (entity instanceof KodiakEntity kodiak) return kodiak.getVariant() == KodiakVariant.Cosmetics.GOLD.variant;
        if (entity instanceof CrocodileEntity crocodile) return crocodile.getVariant() == CrocodileVariant.Cosmetics.GOLD.variant;
        if (entity instanceof KangarooEntity kangaroo) return kangaroo.getVariant() == KangarooVariant.Cosmetics.GOLD.variant;
        if (entity instanceof BoaEntity boa) return boa.getVariant() == BoaVariant.Cosmetics.GOLD.variant;
        return false;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        boolean localPlayer = player.level().isClientSide() && player == Minecraft.getInstance().player;
        if (player.level().isClientSide() && !localPlayer) return;

        if (localPlayer && ++questUpdateTick >= 20) {
            questUpdateTick = 0;
            player.level().getEntitiesOfClass(TigerEntity.class,
                    player.getBoundingBox().inflate(64),
                    e -> e.isTame() && e.isOwnedBy(player)
            ).forEach(tiger -> CosmeticsQuestsRegistry.getAllQuests().forEach(q -> q.update(tiger)));
        }

        if (localPlayer) {
            player.level().getEntitiesOfClass(OWEntity.class,
                    player.getBoundingBox().inflate(32),
                    e -> e.isTame() && !e.isDeadOrDying() && hasGoldCosmetic(e)
            ).forEach(entity -> spawnGoldTrailParticles(player, entity, entity.getYRot()));
        }

        int waterDepth = player.isInWater() ? (int) (player.level().getSeaLevel() - player.getY()) : -1;
        float waterPressure = getWaterPressure(waterDepth);

        if (localPlayer && waterPressure >= 4 && !player.isCreative() && player.isAlive() && !isInSubmarine(player)) {
            float normalizedPressure = waterPressure / 4.0f;
            float intensity = 0.05f * (float) Math.pow(normalizedPressure, 2f);
            shakeCamera(intensity, player);
        }

        if (localPlayer && player.hasEffect(OWEffects.BLEEDING_EFFECT.getDelegate()) && !player.isCreative()) {
            player.setSprinting(false);
        }

        if (player.getVehicle() instanceof OWEntity owEntity && owEntity.isTame() && owEntity.isAlive() && owEntity.getLevelPoints() > 0) {
            List<Entity> passengers = owEntity.getPassengers();
            boolean isDriver = !passengers.isEmpty() && passengers.get(0) == player;
            boolean isOwner = player.getUUID().equals(owEntity.getOwnerUUID());

            if (isDriver && isOwner && player == Minecraft.getInstance().player
                    && net.tiew.operationWild.gui.OWNoticeBadges.shouldAnnounceLevelPoints(owEntity, owEntity.getLevelPoints())) {
                Component message = Component.translatable("tooltip.level_points", owEntity.getLevelPoints())
                        .withStyle(Style.EMPTY.withColor(0xb8e45a).withBold(true));

                Minecraft.getInstance().gui.setOverlayMessage(message, true);
            }
        } else if (localPlayer) {
            net.tiew.operationWild.gui.OWNoticeBadges.clearLevelPoints();
        }

    }

    private static void updateWaterMovement(OWEntity entity, Player player, int speed, double VERTICAL_DRAG) {
        final float WATER_RESISTANCE = 0.85f;
        final double HORIZONTAL_DRAG = 0.95;
        final double GRAVITY_IN_WATER = 0;
        final double BUOYANCY_FACTOR = 0.015;
        final double MAX_SPEED_IN_WATER = 0.4;
        final double VERTICAL_SPEED_DAMPENING = 0.7;

        float playerYaw = player.getYRot();
        float playerPitch = player.getXRot();
        float baseSpeed = entity.getSpeed() * speed;
        float adjustedSpeed = baseSpeed * WATER_RESISTANCE;

        float pitchRadians = playerPitch * ((float) Math.PI / 180F);
        float yawRadians = -playerYaw * ((float) Math.PI / 180F);

        double horizontalDistance = Math.cos(pitchRadians);
        Vec3 direction = new Vec3(horizontalDistance * Math.sin(yawRadians), -Math.sin(pitchRadians) * VERTICAL_SPEED_DAMPENING, horizontalDistance * Math.cos(yawRadians));

        if (direction.y > -0.3) direction = direction.add(0, -GRAVITY_IN_WATER, 0);
        else if (direction.y < -0.7) direction = new Vec3(direction.x, Math.max(direction.y, -0.7), direction.z);

        direction = direction.add(0, BUOYANCY_FACTOR, 0);

        Vec3 currentMotion = entity.getDeltaMovement();
        Vec3 movementVector = direction.normalize().scale(adjustedSpeed / 100);

        Vec3 newMotion = new Vec3(currentMotion.x * HORIZONTAL_DRAG + movementVector.x, currentMotion.y * VERTICAL_DRAG + movementVector.y, currentMotion.z * HORIZONTAL_DRAG + movementVector.z);

        if (newMotion.length() > MAX_SPEED_IN_WATER) newMotion = newMotion.normalize().scale(MAX_SPEED_IN_WATER);

        if (newMotion.y < -0.1) newMotion = new Vec3(newMotion.x, Math.max(newMotion.y, -0.1), newMotion.z);

        entity.setDeltaMovement(newMotion);
    }

    @SubscribeEvent
    public static void onRenderStage(RenderGuiLayerEvent.Post event) {
        boolean hotbarPass = event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR);
        boolean hudPass = event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.BOSS_OVERLAY);
        if (!hotbarPass && !hudPass) return;
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null) return;
        Entity targetedEntity = player.getVehicle();
        Entity vehicle = player.getVehicle();
        boolean screenOpen = minecraft.screen != null;
        boolean hasVenom = player.hasEffect(OWEffects.VENOM_EFFECT.getDelegate()) || (vehicle != null && vehicle instanceof LivingEntity livingEntity && livingEntity.hasEffect(OWEffects.VENOM_EFFECT.getDelegate()));
        boolean canShowAttacksInformation = OWAttacksInformation.shouldRender();
        boolean questsAreUpdated = targetedEntity instanceof OWEntity owEntity && owEntity.questsAreUpdated()
                && !(targetedEntity instanceof KangarooEntity questKangaroo && questKangaroo.getDrownVictim() == player);
        boolean renderSeabug = targetedEntity instanceof SeaBugEntity;
        boolean renderKodiak = targetedEntity instanceof KodiakEntity;
        boolean renderCrocodile = targetedEntity instanceof CrocodileEntity;

        boolean isGrabByCrocodile = player.level().getEntitiesOfClass(CrocodileEntity.class, player.getBoundingBox().inflate(5.0)).stream().anyMatch(
                crocodile -> crocodile.isGrabbing() && crocodile.getGrabbedTarget() == player
        );

        boolean isGrabByTiger = player.level().getEntitiesOfClass(TigerEntity.class, player.getBoundingBox().inflate(5.0)).stream().anyMatch(
                tiger -> tiger.isGrabbing()
                        && tiger.getGrabbedTargetId() == player.getId()
                        && !tiger.isTame()
                        && tiger.getControllingPassenger() == null
        );

        boolean isGrabByBoa = player.level().getEntitiesOfClass(BoaEntity.class, player.getBoundingBox().inflate(5.0)).stream().anyMatch(
                boa -> boa.isGrabbing() && boa.getGrabbedTargetId() == player.getId()
        );

        boolean isGrabByKangaroo = player.getVehicle() instanceof KangarooEntity drowner
                && drowner.getDrownVictim() == player;

        boolean isGrabBySomething = isGrabByCrocodile || isGrabByTiger || isGrabByBoa || isGrabByKangaroo;

        // Jauge de sortie de combat, à l'emplacement de la barre écartée juste avant.
        if (hotbarPass) {
            net.tiew.operationWild.gui.OWCombatBarOverlay.render(event.getGuiGraphics(),
                    event.getGuiGraphics().guiWidth(),
                    event.getGuiGraphics().guiHeight());
            return;
        }

        if (player != null) {
            if (event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.BOSS_OVERLAY)) {
                PlantEmpressBossBar.render(event.getGuiGraphics(),
                        event.getGuiGraphics().guiWidth(),
                        event.getGuiGraphics().guiHeight(),
                        event.getPartialTick().getGameTimeDeltaPartialTick(true));
            }

            if (isGrabBySomething) {
                RightClickAlertOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
            }

            // Porter n'est pas chevaucher : le joueur qui transporte un panda roux n'a pas de
            // véhicule, il EN EST un. Sans ce second cas, ni ses jauges ni ses cartes n'atteignaient
            // jamais l'écran, la garde ci-dessous ne regardant que la monture.
            boolean ridingOwEntity = player.getVehicle() instanceof OWEntity && !(player.getVehicle() instanceof Submarine);
            boolean carryingRedPanda = player.getVehicle() == null
                    && (net.tiew.operationWild.entity.OWCarriedCompanions.getCarried(player) != null
                    || net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(player) != null);

            if (ridingOwEntity || carryingRedPanda) {
                if (player.getVehicle() instanceof TigerEntity tiger && tiger.getGrabbedTarget() == player) return;
                if (player.getVehicle() instanceof CrocodileEntity crocodile && crocodile.getGrabbedTarget() == player)
                    return;
                if (player.getVehicle() instanceof BoaEntity boa && boa.getGrabbedTarget() == player) return;
                if (player.getVehicle() instanceof KangarooEntity drowningKangaroo
                        && drowningKangaroo.getDrownVictim() == player) return;
                // Avalé par une orque : même cas que les prises du tigre, du crocodile et du boa
                // juste au-dessus. Le joueur est passager de la bête, donc toute l'interface de
                // monture se dressait — vie, énergie, attaques, indications — sur ce qui le dévore.
                if (OrcaEntity.isSwallowed(player)) return;
                OWEntityHud.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
                OWAttacksOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
                // Rendu de l'indication ICI, juste après le HUD de l'entité, pour passer au-dessus de
                // la barre de vie / énergie / cartes (même handler → ordre de dessin garanti).
                OWIndicationOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
                net.tiew.operationWild.gui.OWGorillaAimOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
                net.tiew.operationWild.gui.OWLionessHuntOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
                net.tiew.operationWild.gui.OWKomodoGazeOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
                net.tiew.operationWild.gui.OWOarfishCoilOverlay.render(event.getGuiGraphics(), event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight());
            } else if (!minecraft.options.hideGui) {
                OWEntityHud.renderCarrierAir(event.getGuiGraphics(), event.getGuiGraphics().guiWidth());
            }

            if (isNotifiedOWBook) {
                OWBookNotifyOverlay.render(event.getGuiGraphics(),
                        event.getGuiGraphics().guiWidth(),
                        event.getGuiGraphics().guiHeight());
            }

            if (renderSeabug) {
                SubmarineOverlay.render(event.getGuiGraphics(),
                        event.getGuiGraphics().guiWidth(),
                        event.getGuiGraphics().guiHeight());
            }

            if (canShowAttacksInformation && !(vehicle instanceof Submarine)) {
                OWAttacksInformation.render(event.getGuiGraphics(),
                        event.getGuiGraphics().guiWidth(),
                        event.getGuiGraphics().guiHeight());
            }


            OWUtilsOverlay.render(event.getGuiGraphics(),
                    event.getGuiGraphics().guiWidth(),
                    event.getGuiGraphics().guiHeight(),
                    questsAreUpdated);

            // Encart de nourriture retiré du HUD : ranger de la bouffe dans le slot n'a plus à
            // s'annoncer à l'écran. La monture y pioche d'elle-même hors combat, et c'est la jauge
            // de sortie de combat qui dit quand — le stock, lui, se consulte dans son inventaire.
        }
    }

    public static double getBlurPercentage() {
        return blurPercentage * 100;
    }

    public static void setBlurPercentage(double blurPercentage) {
        ClientEvents.blurPercentage = blurPercentage;
    }

    public static double blurPercentage = 0.0;

    private static int maxEffectDuration = 0;

    private static ResourceLocation currentVenomBlur = null;

    private static void applyMinecraftBlurShader(Player player) {
        if (player != null && player.hasEffect(OWEffects.VENOM_EFFECT.getDelegate())) {
            int duration = player.getEffect(OWEffects.VENOM_EFFECT.getDelegate()).getDuration();
            if (maxEffectDuration < duration) maxEffectDuration = duration;
            // 1) % ÉCOULÉ de l'effet = (durée max - durée actuelle) / durée max.
            //    Au début (durée pleine) → 0 % → blur faible ; en fin → ~100 % → blur fort.
            //    Ex. 12 % écoulé → fraction 0.12 → 12 % (via getBlurPercentage).
            double fraction = maxEffectDuration > 0
                    ? (double) (maxEffectDuration - duration) / maxEffectDuration : 0.0;
            setBlurPercentage(fraction);
        }

        ResourceLocation shader = pickBlurShader(getBlurPercentage());
        if (shader != null) {
            // On re-charge si le shader voulu a changé, MAIS aussi si l'effet actif du
            // GameRenderer n'est plus le nôtre (ex. il a été vidé par un changement de
            // perspective F5). Sans ce 2e cas, le cache currentVenomBlur empêchait toute
            // ré-application → plus aucun blur en vue tierce.
            PostChain active = Minecraft.getInstance().gameRenderer.currentEffect();
            boolean activeIsOurs = active != null && active.getName().equals(shader.toString());
            if (!shader.equals(currentVenomBlur) || !activeIsOurs) {
                Minecraft.getInstance().gameRenderer.loadEffect(shader);
                currentVenomBlur = shader;
            }
        }
    }

    // 2) Choix du shader selon le % : ≤10 % → blur1, ≤20 % → blur2, … ≤100 % → blur10.
    //    Soit n = arrondi supérieur de (% / 10), borné à [1, 10].
    private static ResourceLocation pickBlurShader(double bp) {
        if (bp <= 0) return null;
        int n = (int) Math.ceil(bp / 10.0);
        if (n < 1) n = 1;
        if (n > 10) n = 10;
        return ResourceLocation.parse("ow:shaders/blur_shader/blur" + n + ".json");
    }

    private static void removeMinecraftBlurShader() {
        Minecraft mc = Minecraft.getInstance();
        mc.gameRenderer.shutdownEffect();
        currentVenomBlur = null;
        maxEffectDuration = 0;
        setBlurPercentage(0);
    }

    public static boolean blinkSubmarineShader = false;
    private static int blinkTimer = 0;
    private static boolean blinkShaderOn = false;

    public static void tickBlinkShader(ResourceLocation shader) {
        if (blinkTimer <= 0) {
            blinkShaderOn = !blinkShaderOn;
            blinkTimer = 4 + (int) (Math.random() * 17);
            if (blinkShaderOn) {
                Minecraft.getInstance().gameRenderer.loadEffect(shader);
            } else {
                Minecraft.getInstance().gameRenderer.shutdownEffect();
            }
        }
        blinkTimer--;
    }

    public static void stopBlinkShader() {
        blinkTimer = 0;
        blinkShaderOn = false;
        Minecraft.getInstance().gameRenderer.shutdownEffect();
    }

    public static float getWaterPressure(int waterDepth) {
        return net.tiew.operationWild.core.OWUtils.getWaterPressure(waterDepth);
    }

    /**
     * Secousse de caméra du Tremblement de Terre de l'éléphant.
     *
     * <p>Elle vit ici plutôt que sur l'entité : l'ébranlement touche <b>tous</b> les joueurs à
     * portée, pas seulement le cavalier, et une entité commune n'a pas le droit de toucher au
     * client. La fenêtre et l'intensité sont lues sur des données synchronisées, donc aucun paquet
     * n'est nécessaire.</p>
     *
     * <p>L'atténuation est quadratique : la secousse doit être brutale au pied de la bête et à peine
     * perceptible au bord du rayon, là où une décroissance linéaire la rendrait encore gênante.</p>
     */
    private static void tickEarthquakeShake() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        double radius = OWAttacksConstants.Elephant.EARTHQUAKE_SHAKE_RADIUS;
        float strongest = 0f;

        for (ElephantEntity elephant : mc.level.getEntitiesOfClass(ElephantEntity.class,
                mc.player.getBoundingBox().inflate(radius))) {
            float intensity = elephant.getEarthquakeShakeIntensity();
            if (intensity <= 0f) continue;

            double distance = elephant.distanceTo(mc.player);
            if (distance > radius) continue;

            float falloff = (float) (1.0 - distance / radius);
            strongest = Math.max(strongest, intensity * falloff * falloff);
        }

        earthquakeShake = strongest;
    }

    /**
     * Intensité courante de la secousse du Tremblement de Terre, relevée une fois par tick et
     * appliquée à chaque image par {@link #onCameraSetup}.
     *
     * <p>Elle ne passe <b>pas</b> par {@code shakeCamera}, qui fait pivoter le joueur pour de bon :
     * sur les quinze secondes du séisme, cette marche aléatoire aurait fait dériver la visée de
     * plusieurs degrés sans qu'on puisse la rattraper. Les offsets d'angle de caméra, eux, secouent
     * la vue et rendent la visée intacte.</p>
     */
    private static float earthquakeShake = 0f;

    private static final double FOOTSTEP_SHAKE_RADIUS = 15.0;
    private static final float FOOTSTEP_SHAKE_PEAK = 0.75f;
    private static final float FOOTSTEP_SHAKE_DECAY = 0.55f;

    private static float footstepShake = 0f;

    public static void addGroundShake(Entity source, boolean skipPassengers) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || source == null) return;
        if (skipPassengers && mc.player.getRootVehicle() == source) return;

        double distance = source.distanceTo(mc.player);
        if (distance > FOOTSTEP_SHAKE_RADIUS) return;

        float falloff = (float) (1.0 - distance / FOOTSTEP_SHAKE_RADIUS);
        footstepShake = Math.max(footstepShake, FOOTSTEP_SHAKE_PEAK * falloff * falloff);
    }

    public static void addImpactShake(Entity source, float peak, double radius) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || source == null) return;
        double distance = mc.player.getRootVehicle() == source ? 0.0 : source.distanceTo(mc.player);
        if (distance > radius) return;
        float falloff = (float) (1.0 - distance / radius);
        footstepShake = Math.max(footstepShake, peak * falloff);
    }

    public static void shakeCamera(float frequency, Player player) {
        if (player != null && player == Minecraft.getInstance().player) {
            double pitchOffset = (Math.random() - 0.5) * frequency;
            double yawOffset = (Math.random() - 0.5) * frequency;

            player.setYRot((float) (player.getYRot() + yawOffset));
            player.setXRot((float) (player.getXRot() + pitchOffset));
        }
    }

    @SubscribeEvent
    public static void onRenderWindRush(RenderGuiEvent.Post event) {
        net.tiew.operationWild.gui.OWWindRushOverlay.render(event.getGuiGraphics());
    }

    /** Prisonnier d'un calamar colossal : aucun inventaire ne s'ouvre tant qu'il le tient. */
    @SubscribeEvent
    public static void onScreenOpeningWhileGrabbed(ScreenEvent.Opening event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getVehicle() instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid)
                || squid.getGrabbedTarget() != mc.player) return;
        if (event.getNewScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRenderColossalSquidGrabAim(RenderGuiEvent.Post event) {
        ColossalSquidGrabAim.renderHud(event.getGuiGraphics());
    }

    @SubscribeEvent
    public static void onRenderFear(RenderGuiEvent.Post event) {
        OWFearOverlay.render(event.getGuiGraphics(),
                event.getGuiGraphics().guiWidth(),
                event.getGuiGraphics().guiHeight());
    }

    @SubscribeEvent
    public static void renderBorders(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null) return;

        OWEntity piloted = net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(mc.player);
        OWEntity ridden = piloted != null ? piloted : mc.player.getVehicle() instanceof OWEntity ow && !(ow instanceof Submarine) ? ow : null;

        // Le panda roux pilote ses attaques SANS etre monte : il est passager du joueur, pas sa
        // monture. La bordure ne testait que le vehicule, elle ne pouvait donc jamais le voir.
        OWEntity controlled = ridden != null ? ridden : (mc.player.getVehicle() == null
                ? net.tiew.operationWild.entity.OWCarriedCompanions.getCarried(mc.player)
                : null);

        if (controlled == null) return;

        boolean isCrocodileReadyForTaming = controlled instanceof CrocodileEntity croc
                && croc.crocodileBehaviorHandler.isReadyForTaming() && !croc.isTame();

        if (controlled.getOwner() != mc.player && !isCrocodileReadyForTaming
                && !controlled.hasTribePermission(mc.player, net.tiew.operationWild.team.OWTribePermission.CONTROL)) {
            return;
        }

        if (mc.screen == null && !mc.options.hideGui) {
            net.tiew.operationWild.gui.OWMountAlertOverlay.renderAmbush(event.getGuiGraphics(),
                    ridden instanceof CrocodileEntity lurkingCroc ? lurkingCroc.getAmbushVignetteTarget() : 0f);
        }

        if (mc.screen != null || mc.options.hideGui || !net.tiew.operationWild.ClientConfig.get(net.tiew.operationWild.ClientConfig.MOUNT_ALERTS)) return;

        // Le lisere rouge reste reserve a la monture : un compagnon d'epaule blesse a deja sa barre
        // de vie et son signe d'alerte, un ecran rouge se lirait comme la sante du joueur.
        if (ridden != null && ridden.getHealth() / ridden.getMaxHealth() <= net.tiew.operationWild.gui.OWMountAlertOverlay.WOUND_THRESHOLD) {
            net.tiew.operationWild.gui.OWMountAlertOverlay.renderWound(event.getGuiGraphics(), ridden.getHealth() / ridden.getMaxHealth());
        }

        net.tiew.operationWild.gui.OWMountAlertOverlay.renderFatigue(event.getGuiGraphics(),
                net.tiew.operationWild.gui.OWMountHud.isEnergyLackFlashing(controlled.getId()));
    }

    @SubscribeEvent
    public static void onScreenOpen(ScreenEvent.Init.Post event) {
        if (MousePositionSaver.shouldRestore) {
            long window = Minecraft.getInstance().getWindow().getWindow();
            GLFW.glfwSetCursorPos(window, MousePositionSaver.savedX, MousePositionSaver.savedY);
            MousePositionSaver.clear();
        }
    }

    public static boolean isInSubmarine(LivingEntity entity) {
        return entity.getRootVehicle() instanceof Submarine;
    }

    private static float savedXRot = 0f;
    private static float savedXRotO = 0f;

    private record SavedRots(float xRot, float xRotO, float yBody, float yBodyO, float yHead, float yHeadO) {
    }

    private static final Map<UUID, SavedRots> SAVED_PLAYER_ROTS = new HashMap<>();

    @SubscribeEvent
    public static void onPlayerRenderPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();

        if (player == null || !(player.getVehicle() instanceof OWEntity owVehicle)) {
            shadowStrikeHiddenRiders.remove(player == null ? null : player.getId());
            if (player != null) {
                net.tiew.operationWild.client.OWRiderSmoothing.forget(player.getUUID());
                RIDER_ROTATION.remove(player.getUUID());
                RIDER_ROTATION_AT.remove(player.getUUID());
            }
            return;
        }

        // Shadow Strike : le cavalier est invisible, on annule son rendu — AVANT toute modification
        // de ses rotations. Annuler l'evenement empeche RenderPlayerEvent.Post d'etre emis, donc
        // rien ne serait restaure : les champs du joueur resteraient ecrases par le lacet de la
        // monture a chaque image, en concurrence avec la logique de rotation du tick.
        if (player.getRootVehicle() instanceof TigerEntity tiger && tiger.isShadowStrikeActive()) {
            event.setCanceled(true);
            shadowStrikeHiddenRiders.add(player.getId());
            return;
        }
        shadowStrikeHiddenRiders.remove(player.getId());

        SAVED_PLAYER_ROTS.put(player.getUUID(), new SavedRots(
                player.getXRot(), player.xRotO,
                player.yBodyRot, player.yBodyRotO,
                player.yHeadRot, player.yHeadRotO
        ));

        PoseStack poseStack = event.getPoseStack();
        Vec3 pivotPoint = new Vec3(0, 0, 0);

        // Rattrapage du retard du cavalier sur l'os qui le porte : sa place est calculée une fois par
        // tick sur une animation qui, elle, avance à chaque image. Appliqué AVANT les rotations qui
        // suivent, pour que leurs points de pivot suivent le modèle. Cf. OWRiderSmoothing.
        //
        // Calculé AVANT de fixer les rotations ci-dessous, et non après : il rejoue positionRider,
        // qui écrit lui-même dans yBodyRot du cavalier. Fait ensuite, il écrasait ce qu'on vient de
        // poser et rendait l'interpolation incohérente.
        Vec3 seatFix = net.tiew.operationWild.client.OWRiderSmoothing.seatCorrection(
                player, owVehicle, event.getPartialTick());
        if (seatFix != null) poseStack.translate(seatFix.x, seatFix.y, seatFix.z);

        boolean isKodiakPassenger = owVehicle instanceof KodiakEntity k
                && k.getPassengers().indexOf(player) != 0;

        boolean isOrcaPassenger = owVehicle instanceof OrcaEntity o
                && o.getPassengers().indexOf(player) != 0;

        boolean isHippopotamusPassenger = owVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity h
                && h.getPassengers().indexOf(player) != 0;

        // ATTENTION au choix du lacet source, c'est ici que se jouait la rotation en escalier.
        //
        // Le rendu ne lit pas ces champs tels quels : il interpole le couple (précédent, courant) sur
        // la fraction de tick écoulée. Or yRotO de la monture est délibérément écrasé à chaque tick
        // par OWEntity.smoothRotation (`this.yRotO = this.yBodyRot = this.yHeadRot = newYRot`), pour
        // que la bête ne balaie pas l'écart quand le regard du cavalier lui est appliqué d'un coup.
        // Le couple (yRotO, yRot) est donc PLAT dès que la monture avance : l'interpolation rend une
        // constante, et le cavalier tournait d'un cran par tick.
        //
        // Le lacet du CORPS, lui, garde l'instantané pris en début de tick par LivingEntity.baseTick,
        // que rien ne réécrit ensuite. C'est un vrai couple, et c'est en prime celui avec lequel le
        // modèle de la monture est dessiné : le cavalier est ainsi exactement en phase avec la selle.
        float vehicleYaw = owVehicle.yBodyRot;
        float vehicleYawO = owVehicle.yBodyRotO;

        if (isKodiakPassenger) {
            player.yBodyRot = ((KodiakEntity) owVehicle).yBodyRot;
            player.yBodyRotO = ((KodiakEntity) owVehicle).yBodyRotO;
        } else if (isOrcaPassenger) {
            player.yBodyRot = ((OrcaEntity) owVehicle).yBodyRot;
            player.yBodyRotO = ((OrcaEntity) owVehicle).yBodyRotO;
        } else if (isHippopotamusPassenger) {
            player.yBodyRot = vehicleYaw;
            player.yBodyRotO = vehicleYawO;
        } else {
            player.yBodyRot = vehicleYaw;
            player.yBodyRotO = vehicleYawO;
            player.setYHeadRot(vehicleYaw);
            player.yHeadRotO = vehicleYawO;
        }

        if (owVehicle instanceof CrocodileEntity croc && croc.isInWater()) {
            player.setXRot(0f);
            player.xRotO = 0f;
        }

        if (owVehicle instanceof SeaBugEntity seaBug) {
            poseStack.pushPose();
            float seaBugTick = event.getPartialTick();
            float seaBugYaw = seaBug.getViewYRot(seaBugTick);
            float seaBugPitch = seaBug.isOff() ? 0f
                    : seaBug.getControllingPassenger() == player ? seaBug.getViewXRot(seaBugTick) : seaBug.getLastPlayerPitch();
            pivotPoint = seaBug.getPosition(seaBugTick).add(0, SEABUG_HULL_PIVOT, 0)
                    .subtract(player.getPosition(seaBugTick))
                    .yRot(seaBugYaw * Mth.DEG_TO_RAD);

            poseStack.mulPose(Axis.YP.rotationDegrees(-seaBugYaw));
            Quaternionf rotation = Axis.XP.rotationDegrees(seaBugPitch);
            poseStack.rotateAround(rotation, (float) pivotPoint.x, (float) pivotPoint.y, (float) pivotPoint.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(seaBugYaw));

        } else if (owVehicle instanceof CrocodileEntity crocodile) {
            poseStack.pushPose();

            if (player == crocodile.getGrabbedTarget()) {
                // Orientation prise sur la chaîne des MÂCHOIRES et non sur le corps : la victime
                // est tenue par la gueule, elle doit donc basculer avec elle — cou qui se cabre,
                // secousse de tête, tonneau de la roulade.
                org.joml.Matrix4f jaws = crocodile.mouthMatrix;
                if (jaws != null) {
                    float jawYaw = crocodile.getPreciseBodyRotation(event.getPartialTick());
                    Quaternionf frame = Axis.YP.rotationDegrees(180f - jawYaw);
                    frame.mul(Axis.ZP.rotationDegrees(180f));
                    Quaternionf jawRotation = new Quaternionf(frame)
                            .mul(jaws.getNormalizedRotation(new Quaternionf()))
                            .mul(new Quaternionf(frame).invert());
                    poseStack.rotateAround(jawRotation, 0f, (float) crocodile.grabHang(player), 0f);
                }
            } else {
                poseStack.mulPose(riderBodyRotation(player, owVehicle, event.getPartialTick()));
            }
        } else if (owVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boaPose
                && boaPose.getGrabbedTargetId() != player.getId()
                && boaPose.getFirstTailPart() != null) {
            poseStack.pushPose();
            float pt = event.getPartialTick();
            Entity seg = boaPose.getFirstTailPart();
            float segYaw = Mth.rotLerp(pt, seg.yRotO, seg.getYRot());
            float bodyYaw = Mth.rotLerp(pt, player.yBodyRotO, player.yBodyRot);
            poseStack.mulPose(Axis.YP.rotationDegrees(Mth.wrapDegrees(bodyYaw - segYaw) * 0.5f));

            // Sous l'eau, la queue prend du tangage (xRot des segments via la vague de nage).
            // On incline aussi verticalement le rider pour qu'il suive le bone du siege (body_1),
            // dans le repere du yaw du corps (meme convention que crocodile/orca/kodiak).
            Entity seatSeg = boaPose.getSecondTailPart();
            if (boaPose.isInWater() && seatSeg != null) {
                // Intensite divisee par 2 pour un tangage plus discret du rider sous l'eau.
                float segPitch = Mth.rotLerp(pt, seatSeg.xRotO, seatSeg.getXRot()) * 0.5f;
                poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
                poseStack.mulPose(Axis.XP.rotationDegrees(-segPitch));
                poseStack.mulPose(Axis.YP.rotationDegrees(bodyYaw));
            }
        } else if (owVehicle instanceof KodiakEntity kodiak) {
            poseStack.pushPose();

            poseStack.mulPose(riderBodyRotation(player, owVehicle, event.getPartialTick()));
        } else if (owVehicle instanceof OrcaEntity orca) {
            poseStack.pushPose();
            poseStack.mulPose(riderBodyRotation(player, owVehicle, event.getPartialTick()));

            // Échouée, l'orque se couche sur le flanc : son cavalier bascule avec elle. Le roulis est
            // posé ici et non dans riderBodyRotation, que lit aussi la vue à la première personne —
            // un quart de tour y déplacerait la caméra d'un bloc et demi sur le côté.
            if (orca.isFlopping()) {
                float bodyYaw = orca.getPreciseBodyRotation(event.getPartialTick());
                Quaternionf flop = Axis.YP.rotationDegrees(-bodyYaw);
                flop.mul(Axis.ZP.rotationDegrees(-OrcaEntity.FLOP_BODY_ROLL));
                flop.mul(Axis.YP.rotationDegrees(bodyYaw));
                poseStack.mulPose(flop);
            }
        } else {
            poseStack.pushPose();
            Quaternionf riderRotation = riderBodyRotation(player, owVehicle, event.getPartialTick());
            if (riderRotation != null) poseStack.mulPose(riderRotation);
        }

        if (owVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
            net.tiew.operationWild.client.HippopotamusRiderBalance.steadyHead(player, hippo, event.getPartialTick());
            net.tiew.operationWild.client.HippopotamusRiderBalance.applyBodySway(poseStack, player, hippo, event.getPartialTick());
        }
    }

    @SubscribeEvent
    public static void onPlayerRenderPost(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();

        if (shadowStrikeHiddenRiders.contains(player.getId())) return;

        if (player == null || !(player.getVehicle() instanceof OWEntity)) {
            return;
        }

        PoseStack poseStack = event.getPoseStack();
        poseStack.popPose();

        SavedRots rots = SAVED_PLAYER_ROTS.remove(player.getUUID());
        if (rots != null) {
            player.setXRot(rots.xRot());
            player.xRotO = rots.xRotO();

            player.yBodyRot = rots.yBody();
            player.yBodyRotO = rots.yBodyO();

            player.setYHeadRot(rots.yHead());
            player.yHeadRotO = rots.yHeadO();
        }
    }

    /**
     * Orientation appliquée au modèle du cavalier, autour de ses pieds.
     *
     * <p>Rendue ici plutôt que composée sur la pile de matrices au fil des branches, parce qu'un
     * second lecteur en a besoin : la caméra à la première personne. Le modèle pivotant autour de
     * ses PIEDS, sa tête décrit un arc — près d'un bloc de côté au roulis maximal de l'orque — que la
     * vue, assise sur {@code position + hauteur d'œil}, ne suivait pas du tout. Il fallait donc que
     * les deux lisent la même rotation, et non deux copies vouées à diverger.
     *
     * <p>{@code null} pour les montures dont le cavalier tourne autrement : le scarabée et le boa
     * ont leur propre pivot, et le crocodile qui vous tient dans sa gueule aussi.
     */
    public static Quaternionf riderBodyRotation(Player player, OWEntity vehicle, float partialTick) {
        UUID id = player.getUUID();
        long frame = net.tiew.operationWild.client.OWRiderSmoothing.frame();
        Long computedAt = RIDER_ROTATION_AT.get(id);
        if (frame != 0L && computedAt != null && computedAt == frame) return RIDER_ROTATION.get(id);

        Quaternionf computed = applyBuckTilt(computeRiderBodyRotation(player, vehicle, partialTick), vehicle, partialTick);
        RIDER_ROTATION.put(id, computed);
        RIDER_ROTATION_AT.put(id, frame);
        return computed;
    }

    /**
     * Ajoute la ruade de panique à l'orientation du cavalier, dans le repère de la monture — même
     * conjugaison par le lacet du corps que le reste de la méthode, et mêmes angles que le modèle
     * (cf. {@code OWEntityRenderer}) : la bête se cabre et l'homme part avec, sans décalage.
     *
     * <p>Rien n'est ajouté quand la base est {@code null} : ces espèces-là (scarabée, boa, proie tenue
     * dans une gueule) refusent délibérément qu'on touche à l'assise de leur passager.</p>
     */
    private static Quaternionf applyBuckTilt(Quaternionf base, OWEntity vehicle, float partialTick) {
        if (base == null) return null;

        float buck = OWFearHandler.buckCurve(vehicle, partialTick);
        if (buck <= 0f) return base;

        float yaw = vehicle.getPreciseBodyRotation(partialTick);
        float pitch = -buck * OWFearHandler.BUCK_PITCH_DEGREES * 0.7f;
        float roll = buck * vehicle.getBuckSide() * OWFearHandler.BUCK_ROLL_DEGREES * 0.7f;

        base.mul(Axis.YP.rotationDegrees(-yaw));
        base.mul(Axis.ZP.rotationDegrees(roll));
        base.mul(Axis.XP.rotationDegrees(pitch));
        base.mul(Axis.YP.rotationDegrees(yaw));
        return base;
    }

    /**
     * Orientation du cavalier déjà calculée dans l'image courante, et le numéro d'image qui l'a
     * produite.
     *
     * <p>Elle se lit sur {@code getBodyZRot()} et consorts, relevés pendant le rendu de la MONTURE.
     * Or {@code entitiesForRendering()} parcourt une table de hachage que la moindre entité apparue
     * ou disparue réorganise : la monture passe donc tantôt avant son cavalier, tantôt après, et la
     * rotation lue sautait d'une génération une image sur deux. La position d'assise se protégeait
     * déjà de ce battement par une moyenne à deux prises ; la rotation, elle, n'avait rien, et les
     * amplitudes de l'orque l'ont rendu visible.</p>
     *
     * <p>La valeur est donc arrêtée une fois par image, au montage de la caméra — seul instant du
     * rendu qui précède toute entité, donc de phase garantie. Corps et vue lisent ensuite la même.</p>
     */
    private static final Map<UUID, Quaternionf> RIDER_ROTATION = new HashMap<>();
    private static final Map<UUID, Long> RIDER_ROTATION_AT = new HashMap<>();

    private static boolean isHeldCaptive(Player player, OWEntity vehicle) {
        if (vehicle instanceof TigerEntity tiger) return tiger.getGrabbedTargetId() == player.getId();
        if (vehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa) return boa.getGrabbedTargetId() == player.getId();
        if (vehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity kangaroo) return kangaroo.getDrownVictim() == player;
        return false;
    }

    private static Quaternionf computeRiderBodyRotation(Player player, OWEntity vehicle, float partialTick) {
        boolean isPassenger = vehicle.getPassengers().indexOf(player) != 0;

        // Lacet du CORPS de la monture, interpolé — et non sa valeur de tick.
        //
        // C'est lui qui oriente le plan dans lequel roulis et tangage penchent le cavalier. La
        // monture, elle, est DESSINÉE à un lacet interpolé : prendre ici la valeur de tick faisait
        // dériver l'axe d'inclinaison d'un tick entier de virage par rapport au corps visible, et
        // l'écart se refermait d'un coup à chaque frontière de tick. Une dent de scie à 20 Hz, dont
        // l'amplitude croît avec la vitesse de virage — exactement là où les saccades se voyaient.
        //
        // C'est la précaution que prend déjà OWRiderSmoothing pour l'assise, et pour la même raison.
        // On lit le couple du CORPS : yRotO est réécrit chaque tick par OWEntity.smoothRotation, donc
        // inutilisable, alors que yBodyRotO garde l'instantané pris en début de tick.
        float bodyYaw = vehicle.getPreciseBodyRotation(partialTick);

        // Voie exacte, quand la monture publie la matrice des os qui portent le cavalier.
        //
        // On ne rejoue pas les angles un par un : on RELÈVE l'orientation réellement composée par le
        // renderer, et on la ramène du repère du modèle vers celui du monde. Le modèle est dessiné
        // sous {@code Ry(180 − lacet) · Rz(180)} — le second facteur étant le {@code scale(-1,-1,1)}
        // de LivingEntityRenderer, qui est bien une rotation. Conjuguer la rotation des os par ce
        // même changement de repère donne, au degré près, ce qu'il faut appliquer au cavalier.
        //
        // Sur de petits angles le résultat rejoint exactement la somme d'Euler d'en dessous ; il s'en
        // écarte — et c'est tout l'intérêt — dès que la bête penche franchement, là où additionner
        // des rotations qui ne commutent pas cesse d'avoir un sens.
        // La gueule du crocodile garde sa pose à elle : on ne passe pas par les os du dos.
        boolean grabbed = vehicle instanceof CrocodileEntity croc && player == croc.getGrabbedTarget();
        if (isHeldCaptive(player, vehicle)) return null;

        org.joml.Matrix4f bones = vehicle.riderBoneMatrix();
        if (bones != null && !grabbed) {
            Quaternionf boneRotation = bones.getNormalizedRotation(new Quaternionf());

            Quaternionf frame = Axis.YP.rotationDegrees(180f - bodyYaw);
            frame.mul(Axis.ZP.rotationDegrees(180f));

            Quaternionf inverse = new Quaternionf(frame).invert();
            return new Quaternionf(frame).mul(boneRotation).mul(inverse);
        }

        float outerYaw;
        float zRot;
        float xRot;
        float innerYaw = 0f;

        if (vehicle instanceof SeaBugEntity) {
            return null;
        } else if (vehicle instanceof CrocodileEntity crocodile) {
            if (player == crocodile.getGrabbedTarget()) return null;
            outerYaw = bodyYaw;
            zRot = -crocodile.getBodyZRot();
            xRot = -crocodile.getBodyXRot() + crocodile.getRiderControlPitch();
        } else if (vehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa
                && boa.getGrabbedTargetId() != player.getId()
                && boa.getFirstTailPart() != null) {
            return null;
        } else if (vehicle instanceof KodiakEntity kodiak) {
            outerYaw = bodyYaw;
            zRot = isPassenger ? -kodiak.getBodyZRot_passenger() : -kodiak.getBodyZRot();
            xRot = isPassenger ? -kodiak.getBodyXRot_passenger() : -kodiak.getBodyXRot();
        } else if (vehicle instanceof OrcaEntity orca) {
            outerYaw = bodyYaw;
            zRot = isPassenger ? -orca.getBodyZRot_passenger() : -orca.getBodyZRot();
            xRot = isPassenger ? -orca.getBodyXRot_passenger() : -orca.getBodyXRot();
            innerYaw = isPassenger ? -orca.getBodyYRot_passenger() : -orca.getBodyYRot();
        } else if (vehicle instanceof ElephantEntity elephant) {
            outerYaw = bodyYaw;
            zRot = -elephant.getBodyZRot();
            xRot = -elephant.getBodyXRot();
        } else if (vehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla) {
            outerYaw = bodyYaw;
            zRot = -gorilla.getBodyZRot();
            xRot = -gorilla.getBodyXRot();
        } else if (vehicle instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
            outerYaw = bodyYaw;
            zRot = -hippo.getBodyZRot();
            xRot = -hippo.getBodyXRot();
            innerYaw = -hippo.getBodyYRot();
        } else if (vehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lion) {
            outerYaw = bodyYaw;
            zRot = -lion.getBodyZRot();
            xRot = -lion.getBodyXRot();
        } else if (vehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock) {
            outerYaw = bodyYaw;
            zRot = -peacock.getBodyZRot();
            xRot = -peacock.getBodyXRot();
        } else {
            outerYaw = player.getYRot();
            zRot = -vehicle.getBodyZRot();
            xRot = -vehicle.getBodyXRot();
        }

        Quaternionf rotation = Axis.YP.rotationDegrees(-outerYaw);
        if (innerYaw != 0f) rotation.mul(Axis.YP.rotationDegrees(innerYaw));
        rotation.mul(Axis.ZP.rotationDegrees(zRot));
        rotation.mul(Axis.XP.rotationDegrees(xRot));
        rotation.mul(Axis.YP.rotationDegrees(outerYaw));
        return rotation;
    }

    /**
     * Déplacement de l'œil du cavalier dû à l'inclinaison de son corps, à ajouter à la position de
     * la caméra. Nul quand la monture ne penche pas.
     */
    public static Vec3 riderEyeOffset(Player player, OWEntity vehicle, float eyeHeight, float partialTick) {
        Quaternionf rotation = riderBodyRotation(player, vehicle, partialTick);
        if (rotation == null) return Vec3.ZERO;

        org.joml.Vector3f eye = new org.joml.Vector3f(0f, eyeHeight, 0f);
        eye.rotate(rotation);
        return new Vec3(eye.x, eye.y - eyeHeight, eye.z);
    }

    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        Entity cameraEntity = event.getCamera().getEntity();
        if (cameraEntity != null) {
            Entity rootVehicle = cameraEntity.getRootVehicle();

            double intensity = ClientConfig.CAMERA_SHAKE_INTENSITY.get();

            // Le sol qui tremble sous tout le monde, cavalier de l'éléphant compris.
            if (earthquakeShake > 0f) {
                double quake = earthquakeShake * intensity;
                event.setRoll((float) (event.getRoll() + (Math.random() - 0.5) * quake));
                event.setPitch((float) (event.getPitch() + (Math.random() - 0.5) * quake));
                event.setYaw((float) (event.getYaw() + (Math.random() - 0.5) * quake));
            }

            if (footstepShake > 0f) {
                double step = footstepShake * intensity;
                event.setRoll((float) (event.getRoll() + (Math.random() - 0.5) * step));
                event.setPitch((float) (event.getPitch() + (Math.random() - 0.5) * step));
                event.setYaw((float) (event.getYaw() + (Math.random() - 0.5) * step));
            }

            // Peur primitive : le tremblement de fond dit la panique, la ruade donne le coup de reins.
            // Les deux passent par les angles de caméra et non par shakeCamera, qui ferait dériver la
            // visée pour de bon (même raison que le séisme de l'éléphant).
            if (rootVehicle instanceof OWEntity panicking && panicking.isPanicking()) {
                float panic = panicking.getPanicLevel();
                double tremor = 1.6 * panic * intensity;
                event.setRoll((float) (event.getRoll() + (Math.random() - 0.5) * tremor));
                event.setPitch((float) (event.getPitch() + (Math.random() - 0.5) * tremor));
                event.setYaw((float) (event.getYaw() + (Math.random() - 0.5) * tremor));

                float buck = OWFearHandler.buckCurve(panicking, (float) event.getPartialTick());
                if (buck != 0f) {
                    event.setPitch((float) (event.getPitch() - buck * OWFearHandler.BUCK_PITCH_DEGREES * 0.55 * intensity));
                    event.setRoll((float) (event.getRoll() + buck * panicking.getBuckSide()
                            * OWFearHandler.BUCK_ROLL_DEGREES * 0.8 * intensity));
                }
            }

            if (rootVehicle instanceof KodiakEntity kodiak) {
                event.setRoll((float) (event.getRoll() + (kodiak.bodyZRotCamera / (kodiak.isRunning() ? 3 : 2)) * intensity));
                event.setPitch((float) (event.getPitch() + (kodiak.bodyXRotCamera / (kodiak.isRunning() ? 3 : 2)) * intensity));
            } else if (rootVehicle instanceof TigerEntity tiger) {
                event.setRoll((float) (event.getRoll() + (tiger.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (tiger.getBodyXRot() / 6) * intensity));
            } else if (rootVehicle instanceof CrocodileEntity crocodile) {
                if (crocodile.isDeathRolling()) return;
                // Pas d'ajout du roulis de virage ici, contrairement à l'orque : getBodyZRot() somme
                // ALL2 + ALL + body, donc il le contient déjà. Chez l'orque, camZRot exclut ALL2 —
                // d'où l'apport explicite là-bas et son absence ici.
                event.setRoll((float) (event.getRoll() + (crocodile.getBodyZRot() / 4) * intensity));
                event.setPitch((float) (event.getPitch() + (crocodile.getBodyXRot() / 4) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity squid) {
                event.setRoll((float) (event.getRoll() + squid.getBankCameraRoll((float) event.getPartialTick()) * intensity));
            } else if (rootVehicle instanceof OrcaEntity orca) {
                // La camera epouse le corps sur les trois axes, au quart : elle n'attenuait
                // le mouvement qu'au sixieme, et ignorait le lacet. Ce sont ALL + body — le pique
                // commande au regard, porte par ALL2, est deja dans l'orientation du joueur.
                float bankRoll = orca.getBankCameraRoll((float) event.getPartialTick());
                event.setRoll((float)  (event.getRoll()  + (orca.camZRot / 4 + bankRoll) * intensity));
                event.setPitch((float) (event.getPitch() + (orca.camXRot / 4) * intensity));
                event.setYaw((float)   (event.getYaw()   + (orca.camYRot / 4) * intensity));
            } else if (rootVehicle instanceof KangarooEntity kangaroo) {
                event.setRoll((float) (event.getRoll() + (kangaroo.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (kangaroo.getBodyXRot() / 6) * intensity));
            } else if (rootVehicle instanceof ElephantEntity elephant) {
                // Atténuation au tiers seulement, contre un sixième chez le tigre : le roulis d'un
                // éléphant au pas est ample et lent, le diviser par six l'effaçait complètement.
                event.setRoll((float) (event.getRoll() + (elephant.getBodyZRot() / 3) * intensity));
                event.setPitch((float) (event.getPitch() + (elephant.getBodyXRot() / 3) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla) {
                event.setRoll((float) (event.getRoll() + (gorilla.getBodyZRot() / 4) * intensity));
                float climbTilt = gorilla.climbTilt((float) event.getPartialTick());
                event.setPitch((float) (event.getPitch() + ((gorilla.getBodyXRot() - climbTilt) / 4) * intensity));
                event.setPitch(event.getPitch() - climbTilt);
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.HippopotamusEntity hippo) {
                event.setRoll((float) (event.getRoll() + (hippo.getBodyZRot() / 4) * intensity));
                event.setPitch((float) (event.getPitch() + (hippo.getBodyXRot() / 4) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.LionEntity lion) {
                event.setRoll((float) (event.getRoll() + (lion.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (lion.getBodyXRot() / 6) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.PeacockEntity peacock) {
                event.setRoll((float) (event.getRoll() + (peacock.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (peacock.getBodyXRot() / 6) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.OrangutanEntity orangutan) {
                event.setRoll((float) (event.getRoll() + (orangutan.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (orangutan.getBodyXRot() / 8) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.RhinocerosEntity rhinoceros) {
                event.setRoll((float) (event.getRoll() + (rhinoceros.getBodyZRot() / 4) * intensity));
                event.setPitch((float) (event.getPitch() + (rhinoceros.getBodyXRot() / 4) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.WalrusEntity walrus) {
                event.setRoll((float) (event.getRoll() + (walrus.getBodyZRot() / 5) * intensity));
                event.setPitch((float) (event.getPitch() + (walrus.getBodyXRot() / 6) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.HammerheadSharkEntity shark) {
                float bank = shark.getBankCameraRoll((float) event.getPartialTick());
                event.setRoll((float) (event.getRoll() + (bank + shark.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (shark.getBodyXRot() / 8) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.aquatic.MantaEntity manta) {
                float bank = manta.getBankCameraRoll((float) event.getPartialTick());
                float body = manta.isRollingFigure() ? 0f : manta.getBodyZRot() / 6;
                event.setRoll((float) (event.getRoll() + (bank + body) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.animals.terrestrial.GiraffeEntity giraffe) {
                event.setRoll((float) (event.getRoll() + (giraffe.getBodyZRot() / 6) * intensity));
                event.setPitch((float) (event.getPitch() + (giraffe.getBodyXRot() / 6) * intensity));
            } else if (rootVehicle instanceof net.tiew.operationWild.entity.OWSemiFlyingEntity flyer) {
                event.setRoll((float) (event.getRoll() + flyer.getBankCameraRoll((float) event.getPartialTick()) * intensity));
            }
        }
    }

    private static final Set<Integer> shadowStrikeHiddenRiders = new HashSet<>();

    private static boolean hasProcessedThisFrame = false;
    private static int shaderLoadCooldown = 0;
    private static final Matrix4f cachedProj = new Matrix4f();
    private static final Map<UUID, WaypointState> waypointStates = new LinkedHashMap<>();
    private static final Map<UUID, Integer> currentEntityIds = new HashMap<>();
    private static final UUID VOYAGE_WAYPOINT = UUID.nameUUIDFromBytes("operationwild:whale_voyage_destination".getBytes(java.nio.charset.StandardCharsets.UTF_8));
    private static final String VOYAGE_WAYPOINT_TYPE = "operationwild:whale_voyage_destination";

    private static class WaypointState {
        UUID ownerUUID;
        Vec3 lastPos = null;
        String name = "";
        String entityTypeId = "";
        int fillColor = 0x1A8FFF, borderColor = 0xAADDFF, textColor = 0xFFFFFF;
        int entityColor = 0xFFFFFF;
        int iconSize = 7, maxDist = 2000;
        float minDist = 3.0f, minOpacity = 0.25f, fontScale = 1.0f;
        float visibility = 0f;
        float smoothedPop = 0f;
        boolean hasBeenSeen = false;
        boolean isEnabled = true;
    }

    private record ComputedWaypoint(
            float screenX, float screenY, int dist, float popFactor, float visibility,
            String name, String entityTypeId, int fillColor, int borderColor, int textColor,
            int iconSize, float minOpacity, float fontScale) {
    }

    private record ComputedCluster(
            float screenX, float screenY, int dist, float popFactor, float visibility,
            List<Integer> fillColors,
            String entityTypeName,
            String entityTypeId,
            int entityTypeColor,
            int borderColor, int textColor,
            int iconSize, float minOpacity, float fontScale,
            int totalCount) {
    }

    private static final Map<String, Float> clusterPopSmoothed = new HashMap<>();
    private static final Map<String, ComputedCluster> computedClusters = new LinkedHashMap<>();

    private static final Map<UUID, ComputedWaypoint> computedWaypoints = new LinkedHashMap<>();

    /**
     * Reconstruit la liste des repères à afficher à partir des deux seules sources légitimes.
     *
     * <ol>
     *   <li>Les entrées que le serveur a tirées de la sauvegarde du <b>monde courant</b> : ce sont
     *       elles qui survivent à la déconnexion, et elles seules. Celles d'une autre dimension sont
     *       écartées — un compagnon resté dans l'Overworld n'a rien à signaler depuis le Nether.</li>
     *   <li>Les créatures effectivement chargées chez le client, qui écrasent la position figée par
     *       une position interpolée image par image et rafraîchissent l'apparence.</li>
     * </ol>
     *
     * <p>Tout ce qui ne relève d'aucune des deux disparaît de la mémoire d'affichage : c'est ce qui
     * empêche un repère de survivre à ce qu'il désigne.</p>
     */
    private static void refreshWaypointStates(Player player, Minecraft mc, float pt) {
        String currentDimension = mc.level.dimension().location().toString();
        Set<UUID> present = new HashSet<>();
        Entity piloted = net.tiew.operationWild.entity.OWRemotePilots.pilotedBy(player);
        UUID pilotedUuid = piloted == null ? null : piloted.getUUID();

        for (net.tiew.operationWild.waypoint.OWWaypointEntry entry
                : net.tiew.operationWild.waypoint.OWClientWaypoints.all()) {
            if (!currentDimension.equals(entry.dimension())) continue;
            if (entry.entityUuid().equals(pilotedUuid)) continue;

            UUID uuid = entry.entityUuid();
            WaypointState state = waypointStates.computeIfAbsent(uuid, k -> new WaypointState());
            state.ownerUUID = player.getUUID();
            state.hasBeenSeen = true;
            state.lastPos = new Vec3(entry.x(), entry.y(), entry.z());
            state.name = net.tiew.operationWild.waypoint.OWClientWaypoints.displayName(entry);
            state.entityTypeId = entry.entityTypeId();
            state.fillColor = entry.fillColor();
            state.entityColor = entry.entityColor();
            state.borderColor = entry.borderColor();
            state.textColor = entry.textColor();
            state.iconSize = entry.iconSize();
            state.maxDist = entry.maxDist();
            state.minDist = entry.minDist();
            state.minOpacity = entry.minOpacity();
            state.fontScale = entry.fontScale();
            state.isEnabled = entry.enabled();
            present.add(uuid);
        }

        currentEntityIds.clear();
        for (Entity loaded : mc.level.entitiesForRendering()) {
            if (!(loaded instanceof OWEntity candidate)) continue;
            if (!(candidate instanceof IOWWaypointEntity w)) continue;
            if (candidate instanceof net.tiew.operationWild.entity.misc.Submarine) continue;
            if (candidate == piloted) continue;
            if (!player.getUUID().equals(candidate.getOwnerUUID())) continue;

            UUID uuid = candidate.getUUID();

            if (!candidate.isAlive()) {
                waypointStates.remove(uuid);
                present.remove(uuid);
                continue;
            }

            currentEntityIds.put(uuid, candidate.getId());
            WaypointState state = waypointStates.computeIfAbsent(uuid, k -> new WaypointState());

            state.lastPos = new Vec3(
                    Mth.lerp(pt, candidate.xOld, candidate.getX()),
                    Mth.lerp(pt, candidate.yOld, candidate.getY()) + candidate.getBbHeight() * 0.5,
                    Mth.lerp(pt, candidate.zOld, candidate.getZ()));
            state.ownerUUID = player.getUUID();
            state.hasBeenSeen = true;
            state.name = candidate.getCustomName() != null
                    ? candidate.getCustomName().getString() : w.getWaypointName();
            state.entityTypeId = net.tiew.operationWild.gui.OWWaypointHeads.typeId(candidate.getType());
            state.fillColor = w.getWaypointFillColor();
            state.entityColor = candidate.getEntityColor();
            state.borderColor = w.getWaypointBorderColor();
            state.textColor = w.getWaypointTextColor();
            state.iconSize = w.getWaypointIconSize();
            state.maxDist = w.getWaypointMaxDistance();
            state.minDist = w.getWaypointMinDistance();
            state.minOpacity = w.getWaypointMinOpacity();
            state.fontScale = w.getWaypointDistanceFontScale();
            // Une créature apprivoisée à l'instant n'est pas encore inscrite dans la sauvegarde :
            // elle s'affiche tout de suite, son tick serveur l'y inscrira dans la seconde.
            state.isEnabled = net.tiew.operationWild.waypoint.OWClientWaypoints.isEnabled(uuid);
            present.add(uuid);
        }

        net.tiew.operationWild.entity.animals.aquatic.WhaleEntity voyaging = net.tiew.operationWild.gui.OWWhaleVoyageOverlay.aboardVoyagingWhale(mc);
        if (voyaging != null) {
            WaypointState state = waypointStates.computeIfAbsent(VOYAGE_WAYPOINT, k -> new WaypointState());
            state.ownerUUID = player.getUUID();
            state.hasBeenSeen = true;
            state.lastPos = new Vec3(voyaging.getVoyageTargetX() + 0.5, Mth.lerp(pt, voyaging.yOld, voyaging.getY()) + voyaging.getBbHeight() * 0.5, voyaging.getVoyageTargetZ() + 0.5);
            state.name = net.minecraft.network.chat.Component.translatable("ow.whale.voyage.waypoint").getString();
            state.entityTypeId = VOYAGE_WAYPOINT_TYPE;
            state.fillColor = 0xD03030;
            state.borderColor = 0xFFFFFF;
            state.textColor = 0xFFD0D0;
            state.iconSize = 7;
            state.maxDist = 4000;
            state.minDist = 6f;
            state.minOpacity = 0.6f;
            state.fontScale = 1.0f;
            state.isEnabled = true;
            present.add(VOYAGE_WAYPOINT);
        }

        waypointStates.keySet().retainAll(present);
    }

    private static void computeWaypointScreenPositions(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        computedWaypoints.clear();
        if (player == null || mc.level == null) return;

        if (mc.options.hideGui) return;

        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(true);

        refreshWaypointStates(player, mc, pt);

        if (waypointStates.isEmpty()) {
            computedClusters.clear();
            clusterPopSmoothed.clear();
            return;
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int margin = 6;

        Camera cam = event.getCamera();
        Matrix4f projView = new Matrix4f(cachedProj)
                .rotate(new Quaternionf(cam.rotation()).conjugate());

        Map<UUID, Float> focusPerUUID = new LinkedHashMap<>();
        for (Map.Entry<UUID, WaypointState> entry : waypointStates.entrySet()) {
            WaypointState state = entry.getValue();
            if (!state.hasBeenSeen || state.lastPos == null) continue;
            if (!state.isEnabled) continue;
            if (!player.getUUID().equals(state.ownerUUID)) continue;

            Vec3 toTarget = state.lastPos.subtract(cam.getPosition());
            Vector4f clipPos = new Vector4f(
                    (float) toTarget.x, (float) toTarget.y, (float) toTarget.z, 1.0f);
            projView.transform(clipPos);
            if (Math.abs(clipPos.w) < 0.001f) {
                focusPerUUID.put(entry.getKey(), 0f);
                continue;
            }

            boolean isBehind = clipPos.w <= 0f;
            float ndcX = clipPos.x / clipPos.w;
            float ndcY = clipPos.y / clipPos.w;
            float angularDist = isBehind ? 2.0f : (float) Math.sqrt(ndcX * ndcX + ndcY * ndcY);
            float focus = Mth.clamp(1.0f - angularDist / 0.1f, 0.0f, 1.0f);
            focusPerUUID.put(entry.getKey(), focus);
        }

        UUID bestUUID = null;
        float bestFocus = 0f;
        for (Map.Entry<UUID, Float> e : focusPerUUID.entrySet()) {
            if (e.getValue() > bestFocus) {
                bestFocus = e.getValue();
                bestUUID = e.getKey();
            }
        }

        for (Map.Entry<UUID, WaypointState> entry : waypointStates.entrySet()) {
            WaypointState state = entry.getValue();
            if (!state.hasBeenSeen || state.lastPos == null) continue;
            if (!player.getUUID().equals(state.ownerUUID)) continue;
            if (!state.isEnabled) continue;

            Integer entityId = currentEntityIds.get(entry.getKey());
            Entity rawEntity = entityId != null ? mc.level.getEntity(entityId) : null;
            double dist = rawEntity != null
                    ? player.distanceTo(rawEntity)
                    : player.position().distanceTo(state.lastPos);

            float targetVisibility;
            float fadeZone = 1.5f;
            if (dist <= state.minDist || dist > state.maxDist) {
                targetVisibility = 0.0f;
            } else if (dist < state.minDist + fadeZone) {
                targetVisibility = (float) (dist - state.minDist) / fadeZone;
            } else {
                targetVisibility = 1.0f;
            }
            state.visibility = Mth.lerp(0.08f, state.visibility, targetVisibility);
            if (state.visibility < 0.01f) continue;

            boolean isChosen = entry.getKey().equals(bestUUID) && bestFocus > 0.3f;
            float targetPop = isChosen ? 1.0f : 0.0f;
            float lerpSpeed = state.smoothedPop < targetPop ? 0.11f : 0.07f;
            state.smoothedPop = Mth.lerp(lerpSpeed, state.smoothedPop, targetPop);

            Vec3 toTarget = state.lastPos.subtract(cam.getPosition());
            Vector4f clipPos = new Vector4f(
                    (float) toTarget.x, (float) toTarget.y, (float) toTarget.z, 1.0f);
            projView.transform(clipPos);
            if (Math.abs(clipPos.w) < 0.001f) continue;

            boolean isBehind = clipPos.w <= 0f;
            float ndcX = clipPos.x / clipPos.w;
            float ndcY = clipPos.y / clipPos.w;

            float screenX = (ndcX + 1f) * 0.5f * sw;
            float screenY = (1f - ndcY) * 0.5f * sh;
            float cx = sw * 0.5f, cy = sh * 0.5f;
            float dx = screenX - cx, dy = screenY - cy;

            boolean onScreen = !isBehind
                    && screenX > margin && screenX < sw - margin
                    && screenY > margin && screenY < sh - margin;
            if (!onScreen) {
                float scaleX = Math.abs(dx) > 0.001f ? (cx - margin) / Math.abs(dx) : Float.MAX_VALUE;
                float scaleY = Math.abs(dy) > 0.001f ? (cy - margin) / Math.abs(dy) : Float.MAX_VALUE;
                float scale = Math.min(scaleX, scaleY);
                screenX = cx + dx * scale;
                screenY = cy + dy * scale;
            }

            computedWaypoints.put(entry.getKey(), new ComputedWaypoint(
                    screenX, screenY, (int) dist, state.smoothedPop, state.visibility,
                    state.name, state.entityTypeId, state.fillColor, state.borderColor, state.textColor,
                    state.iconSize, state.minOpacity, state.fontScale));
        }

        computedClusters.clear();
        final double CLUSTER_START_DISTANCE = 32.0;
        final double CLUSTER_MIN_RADIUS = 4.0;
        final double CLUSTER_RADIUS_PER_BLOCK = 0.14;
        final int MIN_CLUSTER_SIZE = 2;
        Vec3 eye = player.position();

        List<UUID> allOwned = new ArrayList<>();
        for (Map.Entry<UUID, WaypointState> e : waypointStates.entrySet()) {
            WaypointState s = e.getValue();
            if (s.hasBeenSeen && s.lastPos != null && s.isEnabled
                    && player.getUUID().equals(s.ownerUUID) && !VOYAGE_WAYPOINT.equals(e.getKey()))
                allOwned.add(e.getKey());
        }

        Set<UUID> alreadyClustered = new HashSet<>();
        List<List<UUID>> groups = new ArrayList<>();
        List<String> groupKeys = new ArrayList<>();

        for (int i = 0; i < allOwned.size(); i++) {
            UUID seedUUID = allOwned.get(i);
            if (alreadyClustered.contains(seedUUID)) continue;

            WaypointState seedState = waypointStates.get(seedUUID);
            if (eye.distanceTo(seedState.lastPos) <= CLUSTER_START_DISTANCE) continue;

            List<UUID> group = new ArrayList<>();
            group.add(seedUUID);

            boolean grew = true;
            while (grew) {
                grew = false;
                for (int j = i + 1; j < allOwned.size(); j++) {
                    UUID candUUID = allOwned.get(j);
                    if (alreadyClustered.contains(candUUID) || group.contains(candUUID)) continue;
                    Vec3 candPos = waypointStates.get(candUUID).lastPos;
                    double candDist = eye.distanceTo(candPos);
                    if (candDist <= CLUSTER_START_DISTANCE) continue;
                    for (UUID memberUUID : group) {
                        Vec3 memberPos = waypointStates.get(memberUUID).lastPos;
                        double radius = Math.max(CLUSTER_MIN_RADIUS,
                                CLUSTER_RADIUS_PER_BLOCK * (candDist + eye.distanceTo(memberPos)) * 0.5);
                        if (memberPos.distanceTo(candPos) <= radius) {
                            group.add(candUUID);
                            grew = true;
                            break;
                        }
                    }
                }
            }

            if (group.size() < MIN_CLUSTER_SIZE) continue;

            alreadyClustered.addAll(group);
            String key = group.stream().map(UUID::toString).sorted()
                    .collect(java.util.stream.Collectors.joining(","));
            groups.add(group);
            groupKeys.add(key);
        }

        String bestClusterKey = null;
        float bestClusterFocus = 0f;

        for (int gi = 0; gi < groups.size(); gi++) {
            Vec3 avgPos = Vec3.ZERO;
            for (UUID u : groups.get(gi))
                avgPos = avgPos.add(waypointStates.get(u).lastPos);
            avgPos = avgPos.scale(1.0 / groups.get(gi).size());

            Vec3 toTarget = avgPos.subtract(cam.getPosition());
            Vector4f clip = new Vector4f((float) toTarget.x, (float) toTarget.y, (float) toTarget.z, 1f);
            projView.transform(clip);
            if (Math.abs(clip.w) < 0.001f) continue;

            boolean isBehind = clip.w <= 0f;
            float ndcX = clip.x / clip.w, ndcY = clip.y / clip.w;
            float angDist = isBehind ? 2f : (float) Math.sqrt(ndcX * ndcX + ndcY * ndcY);
            float focus = Mth.clamp(1f - angDist / 0.1f, 0f, 1f);
            if (focus > bestClusterFocus) {
                bestClusterFocus = focus;
                bestClusterKey = groupKeys.get(gi);
            }
        }

        Set<String> activeClusterKeys = new HashSet<>();
        Set<UUID> confirmedClusteredUUIDs = new HashSet<>();

        for (int gi = 0; gi < groups.size(); gi++) {
            List<UUID> group = groups.get(gi);
            String key = groupKeys.get(gi);
            activeClusterKeys.add(key);

            WaypointState seed = waypointStates.get(group.get(0));

            Vec3 avgPos = Vec3.ZERO;
            for (UUID u : group) avgPos = avgPos.add(waypointStates.get(u).lastPos);
            avgPos = avgPos.scale(1.0 / group.size());
            double avgDistD = player.position().distanceTo(avgPos);

            float fadeZone = 10f;
            float targetVis;
            if (avgDistD <= seed.minDist) targetVis = 0f;
            else if (avgDistD < seed.minDist + fadeZone) targetVis = (float) (avgDistD - seed.minDist) / fadeZone;
            else targetVis = 1f;

            String visKey = "v_" + key;
            float curVis = clusterPopSmoothed.getOrDefault(visKey, 0f);
            curVis = Mth.lerp(0.08f, curVis, targetVis);
            clusterPopSmoothed.put(visKey, curVis);
            if (curVis >= 0.01f) confirmedClusteredUUIDs.addAll(group);
            if (curVis < 0.01f) continue;

            boolean isChosen = key.equals(bestClusterKey) && bestClusterFocus > 0.3f;
            float curPop = clusterPopSmoothed.getOrDefault(key, 0f);
            curPop = Mth.lerp(curPop < (isChosen ? 1f : 0f) ? 0.11f : 0.07f, curPop, isChosen ? 1f : 0f);
            clusterPopSmoothed.put(key, curPop);

            Vec3 toTarget = avgPos.subtract(cam.getPosition());
            Vector4f clip = new Vector4f((float) toTarget.x, (float) toTarget.y, (float) toTarget.z, 1f);
            projView.transform(clip);
            if (Math.abs(clip.w) < 0.001f) continue;

            boolean isBehind = clip.w <= 0f;
            float ndcX = clip.x / clip.w, ndcY = clip.y / clip.w;
            float scrX = (ndcX + 1f) * 0.5f * sw;
            float scrY = (1f - ndcY) * 0.5f * sh;
            float cx = sw * 0.5f, cy = sh * 0.5f;
            float dx = scrX - cx, dy = scrY - cy;

            if (isBehind || scrX <= margin || scrX >= sw - margin || scrY <= margin || scrY >= sh - margin) {
                float sc = Math.min(
                        Math.abs(dx) > 0.001f ? (cx - margin) / Math.abs(dx) : Float.MAX_VALUE,
                        Math.abs(dy) > 0.001f ? (cy - margin) / Math.abs(dy) : Float.MAX_VALUE);
                scrX = cx + dx * sc;
                scrY = cy + dy * sc;
            }

            List<Integer> colors = new ArrayList<>();
            Map<String, long[]> nameData = new LinkedHashMap<>();
            Map<String, Integer> typeCounts = new LinkedHashMap<>();
            for (UUID u : group) {
                WaypointState st = waypointStates.get(u);
                if (colors.size() < 5) colors.add(st.fillColor);
                if (!st.name.isEmpty()) {
                    nameData.computeIfAbsent(st.name, k2 -> new long[]{0, st.entityColor})[0]++;
                }
                if (!st.entityTypeId.isEmpty()) typeCounts.merge(st.entityTypeId, 1, Integer::sum);
            }
            String mostCommonType = "";
            int bestTypeCount = 0;
            for (Map.Entry<String, Integer> e : typeCounts.entrySet()) {
                if (e.getValue() > bestTypeCount) {
                    bestTypeCount = e.getValue();
                    mostCommonType = e.getKey();
                }
            }

            String mostCommonName = "";
            int mostCommonColor = 0xFFFFFF;
            long bestCount = 0;
            for (Map.Entry<String, long[]> e : nameData.entrySet()) {
                if (e.getValue()[0] > bestCount) {
                    bestCount = e.getValue()[0];
                    mostCommonName = e.getKey();
                    mostCommonColor = (int) e.getValue()[1];
                }
            }

            computedClusters.put(key, new ComputedCluster(
                    scrX, scrY, (int) avgDistD, curPop, curVis,
                    colors, mostCommonName, mostCommonType, mostCommonColor,
                    seed.borderColor, seed.textColor,
                    seed.iconSize, seed.minOpacity, seed.fontScale,
                    group.size()));
        }

        for (UUID u : confirmedClusteredUUIDs) computedWaypoints.remove(u);

        clusterPopSmoothed.keySet().removeIf(k -> {
            String base = k.startsWith("v_") ? k.substring(2) : k;
            return !activeClusterKeys.contains(base);
        });
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            hasProcessedThisFrame = false;
            cachedProj.set(RenderSystem.getProjectionMatrix());
        }

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            renderPassiveEsp(event);
            ColossalSquidGrabAim.project(event);
            renderThermalHearts(event);
            renderRedPandaVitalSense(event);
            renderHealTargetOutline(event);
            net.tiew.operationWild.entity.client.render.misc.PeacockLifeLinkRenderer.render(event);
            net.tiew.operationWild.entity.client.render.misc.GiraffeSentinelRenderer.render(event);
            net.tiew.operationWild.entity.client.render.misc.OarfishCoilRenderer.render(event);
            net.tiew.operationWild.entity.client.render.misc.MoleTossAimPreview.render(event);
            net.tiew.operationWild.entity.client.render.misc.FennecPounceAimPreview.render(event);
            net.tiew.operationWild.entity.client.render.misc.MoleOreSenseRenderer.render(event);
            net.tiew.operationWild.entity.client.render.misc.MoleMoundRenderer.render(event);
            net.tiew.operationWild.entity.client.render.misc.OrangutanQuakeRenderer.render(event);
            computeWaypointScreenPositions(event);
        }

        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            net.tiew.operationWild.entity.client.render.misc.FennecHearingRenderer.render(event);
            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;

            if (player != null) {
                Entity vehicle = player.getVehicle();
                boolean hasVenom = player.hasEffect(OWEffects.VENOM_EFFECT.getDelegate())
                        || (vehicle instanceof LivingEntity le && le.hasEffect(OWEffects.VENOM_EFFECT.getDelegate()));
                boolean shouldApplyBlur = hasVenom && minecraft.screen == null;

                PostChain currentEffect = minecraft.gameRenderer.currentEffect();
                boolean isSubmarineEffect = currentEffect != null
                        && currentEffect.getName().equals("ow:shaders/post/submarine_light.json");

                if (!isSubmarineEffect) {
                    if (shouldApplyBlur) {
                        applyMinecraftBlurShader(player);
                    } else {
                        if (blurPercentage > 0 || currentVenomBlur != null) removeMinecraftBlurShader();
                    }
                }

                boolean isOurEffect = currentEffect != null
                        && currentEffect.getName().equals("ow:shaders/post/submarine_light.json");

                boolean shouldActivate = shouldActivateSubmarineEffect(player)
                        && (!blinkSubmarineShader || blinkShaderOn);

                if (minecraft.screen == null && shouldActivate) {
                    if (currentEffect == null && shaderLoadCooldown <= 0) {
                        try {
                            minecraft.gameRenderer.loadEffect(ResourceLocation.parse("ow:shaders/post/submarine_light.json"));
                            if (minecraft.gameRenderer.currentEffect() == null) {
                                shaderLoadCooldown = 12000;
                            }
                        } catch (Exception e) {
                            shaderLoadCooldown = 12000;
                        }
                    } else if (isOurEffect && !hasProcessedThisFrame) {
                        if (vehicle instanceof Submarine submarine) {
                            pushSubmarineShaderUniforms(currentEffect, submarine);
                        }
                        currentEffect.process(minecraft.getTimer().getGameTimeDeltaPartialTick(true));
                        hasProcessedThisFrame = true;
                    }
                } else if (isOurEffect) {
                    minecraft.gameRenderer.shutdownEffect();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRenderWaypoint(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || (computedWaypoints.isEmpty() && computedClusters.isEmpty()))
            return;

        event.getGuiGraphics().flush();
        RenderSystem.disableDepthTest();
        for (ComputedWaypoint wp : computedWaypoints.values()) {
            drawWaypoint(event.getGuiGraphics(), mc,
                    wp.screenX(), wp.screenY(), wp.dist(),
                    wp.popFactor(), wp.visibility(), wp.name(), wp.entityTypeId(),
                    wp.fillColor(), wp.borderColor(), wp.textColor(),
                    wp.iconSize(), wp.minOpacity(), wp.fontScale());
        }

        for (ComputedCluster cl : computedClusters.values()) {
            drawClusteredWaypoint(event.getGuiGraphics(), mc, cl);
        }
        event.getGuiGraphics().flush();
        RenderSystem.enableDepthTest();
    }

    private static final float WAYPOINT_HEAD_IDLE_SIZE = 9f;
    private static final float WAYPOINT_HEAD_FOCUS_SIZE = 19f;
    private static final float WAYPOINT_HEAD_IDLE_ALPHA = 0.30f;

    private static float waypointHeadScale(OWEntityHud.EntityIconData icon, float pop) {
        float natural = (float) Math.sqrt(icon.width * icon.height);
        return Mth.lerp(pop, WAYPOINT_HEAD_IDLE_SIZE, WAYPOINT_HEAD_FOCUS_SIZE) / natural;
    }

    private static float smoothFocus(float pop, float from) {
        float t = Mth.clamp((pop - from) / (1f - from), 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    @OnlyIn(Dist.CLIENT)
    private static void drawClusteredWaypoint(GuiGraphics gui, Minecraft mc, ComputedCluster cl) {
        float vis = cl.visibility();
        float pop = cl.popFactor();

        float baseOpacity = Math.min(cl.minOpacity() + 0.10f, 0.65f);
        int fillAlpha = (int) (Mth.lerp(pop, baseOpacity * 0xCC, 0xCC) * vis);
        int borderAlpha = (int) (Mth.lerp(pop, baseOpacity * 0xFF, 0xFF) * vis);
        int distAlpha = (int) (smoothFocus(pop, 0.25f) * 0xDD * vis);

        int nameAlpha = (int) (smoothFocus(pop, 0.6f) * 0xFE * vis);

        PoseStack pose = gui.pose();
        float scaledHalf;

        OWEntityHud.EntityIconData head = net.tiew.operationWild.gui.OWWaypointHeads.iconFor(cl.entityTypeId());
        if (head != null) {
            float headScale = waypointHeadScale(head, pop) * vis;
            net.tiew.operationWild.gui.OWWaypointHeads.draw(gui, head, cl.screenX(), cl.screenY(),
                    headScale, pop, Mth.lerp(pop, WAYPOINT_HEAD_IDLE_ALPHA, 1f) * vis);
            scaledHalf = head.height * headScale * 0.5f;
        } else {
            float totalScale = Mth.lerp(pop, 0.55f, 0.85f) * vis;
            int iconHalf = cl.iconSize() + 2;
            int border = (borderAlpha << 24) | cl.borderColor();

            List<Integer> colors = cl.fillColors();
            int n = colors.size();

            pose.pushPose();
            pose.translate(cl.screenX(), cl.screenY(), 300);
            pose.scale(totalScale, totalScale, 1f);
            pose.mulPose(Axis.ZP.rotationDegrees(45));

            int totalH = iconHalf * 2;
            for (int i = 0; i < n; i++) {
                int y1 = -iconHalf + (i * totalH / n);
                int y2 = -iconHalf + ((i + 1) * totalH / n);
                gui.fill(-iconHalf, y1, iconHalf, y2, (fillAlpha << 24) | colors.get(i));
            }
            int sepAlpha = Math.min(borderAlpha, 0x55);
            for (int i = 1; i < n; i++) {
                int sepY = -iconHalf + (i * totalH / n);
                gui.fill(-iconHalf, sepY, iconHalf, sepY + 1, (sepAlpha << 24) | 0xFFFFFF);
            }
            gui.fill(-iconHalf, -iconHalf, iconHalf, -iconHalf + 1, border);
            gui.fill(-iconHalf, iconHalf - 1, iconHalf, iconHalf, border);
            gui.fill(-iconHalf, -iconHalf, -iconHalf + 1, iconHalf, border);
            gui.fill(iconHalf - 1, -iconHalf, iconHalf, iconHalf, border);
            pose.popPose();
            scaledHalf = iconHalf * totalScale;
        }

        float effectiveFontSc = cl.fontScale() * (1.0f + 0.4f * pop);

        if (nameAlpha > 3 && !cl.entityTypeName().isEmpty()) {
            String prefix = Component.translatable("owwild.waypoint.group_of").getString() + " ";
            String typeName = cl.entityTypeName();

            int prefixW = mc.font.width(prefix);
            int nameW = mc.font.width(typeName) + 1;
            int totalW = prefixW + nameW;
            int startX = -totalW / 2;

            float nameY = cl.screenY() - scaledHalf - mc.font.lineHeight * effectiveFontSc - 2f;
            if (nameY < 2f) nameY = cl.screenY() + scaledHalf + mc.font.lineHeight * effectiveFontSc + 4f;

            pose.pushPose();
            pose.translate(cl.screenX(), nameY, 0);
            pose.scale(effectiveFontSc, effectiveFontSc, 1f);

            int prefixColor = (nameAlpha << 24) | (cl.textColor() & 0xFFFFFF);
            int entityColor = (nameAlpha << 24) | (cl.entityTypeColor() & 0xFFFFFF);

            gui.drawString(mc.font, prefix, startX, 0, prefixColor, true);
            gui.drawString(mc.font, typeName, startX + prefixW, 0, entityColor, true);
            gui.drawString(mc.font, typeName, startX + prefixW + 1, 0, entityColor, false);
            pose.popPose();
        }

        float baseTextY = cl.screenY() + scaledHalf + 3f;

        if (nameAlpha > 3) {
            String countLabel = "\u00d7" + cl.totalCount();
            pose.pushPose();
            pose.translate(cl.screenX(), baseTextY, 0);
            pose.scale(effectiveFontSc * 1.1f, effectiveFontSc * 1.1f, 1f);
            gui.drawString(mc.font, countLabel,
                    -mc.font.width(countLabel) / 2, 0,
                    (nameAlpha << 24) | cl.textColor(), true);
            pose.popPose();
            baseTextY += mc.font.lineHeight * effectiveFontSc * 1.1f + 1f;
        }

        if (distAlpha > 3) {
            String distLabel = cl.dist() >= 1000
                    ? String.format("%.1f km", cl.dist() / 1000f)
                    : cl.dist() + " m";
            pose.pushPose();
            pose.translate(cl.screenX(), baseTextY, 0);
            pose.scale(effectiveFontSc, effectiveFontSc, 1f);
            gui.drawString(mc.font, distLabel,
                    -mc.font.width(distLabel) / 2, 0,
                    (distAlpha << 24) | cl.textColor(), true);
            pose.popPose();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void drawWaypoint(GuiGraphics gui, Minecraft mc, float x, float y, int distance,
                                     float popFactor, float visibility, String name, String entityTypeId,
                                     int fillColor, int borderColor, int textColor, int iconSize,
                                     float minOpacity, float fontScale) {
        int distAlpha = (int) (smoothFocus(popFactor, 0.25f) * 0xDD * visibility);
        int nameAlpha = (int) (smoothFocus(popFactor, 0.6f) * 0xFE * visibility);

        PoseStack pose = gui.pose();
        float scaledHalf;

        OWEntityHud.EntityIconData head = VOYAGE_WAYPOINT_TYPE.equals(entityTypeId) ? null : net.tiew.operationWild.gui.OWWaypointHeads.iconFor(entityTypeId);
        if (VOYAGE_WAYPOINT_TYPE.equals(entityTypeId)) {
            float crossScale = Mth.lerp(popFactor, 0.85f, 1.45f) * visibility;
            int alpha = (int) (Mth.lerp(popFactor, 0.75f, 1f) * 0xFF * visibility);
            pose.pushPose();
            pose.translate(x, y, 300);
            pose.scale(crossScale, crossScale, 1f);
            pose.mulPose(Axis.ZP.rotationDegrees(45));
            gui.fill(-7, -2, 7, 2, (alpha << 24) | 0x1A1A1A);
            gui.fill(-2, -7, 2, 7, (alpha << 24) | 0x1A1A1A);
            gui.fill(-6, -1, 6, 1, (alpha << 24) | fillColor);
            gui.fill(-1, -6, 1, 6, (alpha << 24) | fillColor);
            pose.popPose();
            scaledHalf = 7f * crossScale;
        } else if (head != null) {
            float headScale = waypointHeadScale(head, popFactor) * visibility;
            net.tiew.operationWild.gui.OWWaypointHeads.draw(gui, head, x, y,
                    headScale, popFactor, Mth.lerp(popFactor, WAYPOINT_HEAD_IDLE_ALPHA, 1f) * visibility);
            scaledHalf = head.height * headScale * 0.5f;
        } else {
            float totalScale = Mth.lerp(popFactor, 0.55f, 1.35f) * visibility;
            float baseOpacity = Math.min(minOpacity + 0.10f, 0.65f);
            int fillAlpha = (int) (Mth.lerp(popFactor, baseOpacity * 0xCC, 0xCC) * visibility);
            int borderAlpha = (int) (Mth.lerp(popFactor, baseOpacity * 0xFF, 0xFF) * visibility);
            int fill = (fillAlpha << 24) | fillColor;
            int border = (borderAlpha << 24) | borderColor;

            pose.pushPose();
            pose.translate(x, y, 300);
            pose.scale(totalScale, totalScale, 1f);
            pose.mulPose(Axis.ZP.rotationDegrees(45));
            gui.fill(-iconSize, -iconSize, iconSize, iconSize, fill);
            gui.fill(-iconSize, -iconSize, iconSize, -iconSize + 1, border);
            gui.fill(-iconSize, iconSize - 1, iconSize, iconSize, border);
            gui.fill(-iconSize, -iconSize, -iconSize + 1, iconSize, border);
            gui.fill(iconSize - 1, -iconSize, iconSize, iconSize, border);
            pose.popPose();
            scaledHalf = iconSize * totalScale;
        }

        float effectiveFontScale = fontScale * (1.0f + 0.4f * popFactor);
        float distTextY = y + scaledHalf + 3f;

        if (distAlpha > 3) {
            String distLabel = distance >= 1000
                    ? String.format("%.1f km", distance / 1000f)
                    : distance + " m";
            pose.pushPose();
            pose.translate(x, distTextY, 300);
            pose.scale(effectiveFontScale, effectiveFontScale, 1f);
            gui.drawString(mc.font, distLabel, -mc.font.width(distLabel) / 2, 0, (distAlpha << 24) | textColor, true);
            pose.popPose();
        }

        if (nameAlpha > 3 && !name.isEmpty()) {
            float nameY = y - scaledHalf - mc.font.lineHeight - 2f;
            if (nameY < 2f) nameY = distTextY + mc.font.lineHeight * effectiveFontScale + 1f;
            pose.pushPose();
            pose.translate(x, nameY, 300);
            gui.drawString(mc.font, name, -mc.font.width(name) / 2, 0, (nameAlpha << 24) | textColor, true);
            pose.popPose();
        }
    }

    @OnlyIn(Dist.CLIENT)
    private static void pushSubmarineShaderUniforms(PostChain chain, Submarine submarine) {
        try {
            Field passesField = chain.getClass().getDeclaredField("passes");
            passesField.setAccessible(true);
            List<?> passes = (List<?>) passesField.get(chain);
            float[] color = submarine.getShaderLightColor();
            for (Object pass : passes) {
                Object effect = findShaderEffectInPass(pass);
                if (effect == null) continue;
                applyUniform1f(effect, "LightSeparation", submarine.getShaderLightSeparation());
                applyUniform1f(effect, "LightY", submarine.getShaderLightY());
                applyUniform1f(effect, "SpotRadius", submarine.getShaderSpotRadius());
                applyUniform1f(effect, "ContrastPow", submarine.getShaderContrastPow());
                applyUniform1f(effect, "AdditiveStrength", submarine.getShaderAdditiveStrength());
                applyUniform1f(effect, "MultiplicativeStrength", submarine.getShaderMultiplicativeStrength());
                applyUniform1f(effect, "ShadowFactor", submarine.getShaderShadowFactor());
                applyUniform3f(effect, "LightColor", color[0], color[1], color[2]);
                applyUniform1f(effect, "SingleBeam", submarine.isSingleBeam() ? 1.0f : 0.0f);
            }
        } catch (Exception ignored) {
        }
    }

    private static Object findShaderEffectInPass(Object pass) {
        for (Field f : pass.getClass().getDeclaredFields()) {
            try {
                f.setAccessible(true);
                Object val = f.get(pass);
                if (val != null) {
                    val.getClass().getMethod("safeGetUniform", String.class);
                    return val;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static void applyUniform1f(Object effect, String name, float value) {
        try {
            Method get = effect.getClass().getMethod("safeGetUniform", String.class);
            Object u = get.invoke(effect, name);
            if (u != null) u.getClass().getMethod("set", float.class).invoke(u, value);
        } catch (Exception ignored) {
        }
    }

    private static void applyUniform3f(Object effect, String name, float r, float g, float b) {
        try {
            Method get = effect.getClass().getMethod("safeGetUniform", String.class);
            Object u = get.invoke(effect, name);
            if (u != null) u.getClass().getMethod("set", float.class, float.class, float.class).invoke(u, r, g, b);
        } catch (Exception ignored) {
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        hasProcessedThisFrame = false;
        if (shaderLoadCooldown > 0) shaderLoadCooldown--;

        OWFeedingEffects.tick(Minecraft.getInstance());

        // Ouverture et verdict d'un duel : le chef reste planté face au champ de bataille le temps
        // de l'animation. Le blocage des commandes s'occupe des déplacements, ceci du regard — sans
        // quoi la souris ferait pivoter un spectateur censé être figé.
        OWArenaClashOverlay.holdPlayerStill();
        OWArenaVictoryOverlay.holdPlayerStill();

        if (blinkSubmarineShader) {
            if (blinkTimer <= 0) {
                blinkShaderOn = !blinkShaderOn;
                blinkTimer = 4 + (int) (Math.random() * 17);
            }
            blinkTimer--;
        } else {
            blinkTimer = 0;
            blinkShaderOn = false;
        }
        OWAttacksInformation.tick();
        tickSlideInput();
        net.tiew.operationWild.networking.packets.to_client.RiderLaunchPacket.guardFlight(Minecraft.getInstance().player);

        tickEarthquakeShake();
        footstepShake *= FOOTSTEP_SHAKE_DECAY;
        if (footstepShake < 0.01f) footstepShake = 0f;

        OWFearOverlay.tick();

        if (OWAttackLogic.isCrocTargeting) {
            Minecraft mcT = Minecraft.getInstance();
            if (mcT.player == null || mcT.level == null
                    || !(mcT.player.getRootVehicle() instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity crocT)
                    || System.currentTimeMillis() - OWAttackLogic.crocTargetingStartMs
                    >= OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGETING_MS) {
                OWAttackLogic.cancelCrocTargeting(OWAttacksHandler.PRIMAL_DIVE_ID);
            } else {
                updateCrocTargeting(crocT, mcT.player, mcT.level);
            }
        }

        ColossalSquidGrabAim.tick();

        if (OWAttackLogic.isBoaTargeting) {
            Minecraft mcB = Minecraft.getInstance();
            if (mcB.player == null || mcB.level == null
                    || !(mcB.player.getRootVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boaT)
                    || System.currentTimeMillis() - OWAttackLogic.boaTargetingStartMs
                    >= OWAttacksConstants.Boa.CONSTRICT_ULT_TARGETING_MS) {
                OWAttackLogic.cancelBoaTargeting(OWAttacksHandler.CONSTRICT_ULTIMATE_ID);
            } else {
                updateBoaTargeting(boaT, mcB.player, mcB.level);
            }
        }
    }

    private static void tickSlideInput() {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = false;
        while (OWKeysBinding.OW_SLIDE.consumeClick()) pressed = true;

        if (mc.player == null
                || !(mc.player.getVehicle() instanceof OWEntity mount)
                || !mount.canSlide()
                || mount.getControllingPassenger() != mc.player) {
            return;
        }

        if (OWKeysBinding.OW_SLIDE.same(mc.options.keySwapOffhand)) {
            while (mc.options.keySwapOffhand.consumeClick()) {
            }
        }

        if (pressed && mc.screen == null) mount.clientRequestSlide();
    }

    private static void updateBoaTargeting(
            net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa,
            Player player, net.minecraft.client.multiplayer.ClientLevel level) {

        Vec3 boaPos = boa.position();
        Vec3 lookVec = player.getLookAngle();
        double r = OWAttacksConstants.Boa.CONSTRICT_ULT_RANGE;

        AABB box = boa.getBoundingBox().inflate(r);
        LivingEntity best = null;
        double bestDot = Double.NEGATIVE_INFINITY;

        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && boa.canConstrict(e) && boa.distanceToSqr(e) <= r * r)) {
            Vec3 dir = candidate.getBoundingBox().getCenter().subtract(boaPos).normalize();
            double dot = lookVec.dot(dir);
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }

        if (best != null && bestDot > 0.3) {
            OWAttackLogic.boaTargetEntityId = best.getId();
        }

        if (OWAttackLogic.boaTargetEntityId != -1) {
            Entity cur = level.getEntity(OWAttackLogic.boaTargetEntityId);
            if (!(cur instanceof LivingEntity le) || !boa.canConstrict(le)
                    || boa.distanceToSqr(le) > r * r) {
                OWAttackLogic.boaTargetEntityId = -1;
            }
        }
    }

    private static void updateCrocTargeting(
            net.tiew.operationWild.entity.animals.aquatic.CrocodileEntity croc,
            Player player, net.minecraft.client.multiplayer.ClientLevel level) {

        Vec3 crocPos = croc.position();
        Vec3 lookVec = player.getLookAngle();
        double radius = OWAttacksConstants.Crocodile.PRIMAL_DIVE_TARGET_RANGE;

        AABB box = croc.getBoundingBox().inflate(radius);

        LivingEntity best = null;
        double bestDot = Double.NEGATIVE_INFINITY;

        // Filtre commun avec le réticule (canPrimalDiveTarget) : les deux listes divergeaient, et
        // des créatures marquées à l'écran n'étaient pas prises par la touche.
        for (LivingEntity candidate : level.getEntitiesOfClass(LivingEntity.class, box,
                e -> e != player && croc.canPrimalDiveTarget(e) && croc.distanceToSqr(e) <= radius * radius)) {
            Vec3 dir = candidate.getBoundingBox().getCenter().subtract(crocPos).normalize();
            double dot = lookVec.dot(dir);
            if (dot > bestDot) {
                bestDot = dot;
                best = candidate;
            }
        }

        // Cône élargi (0,2 ≈ 78° au lieu de 72°) : il ne s'agit pas de viser au pixel près mais de
        // désigner une proie dans l'eau, et un verrouillage qui refuse fait perdre l'ultime entier.
        if (best != null && bestDot > 0.2) {
            OWAttackLogic.crocTargetEntityId = best.getId();
        }

        if (OWAttackLogic.crocTargetEntityId != -1) {
            Entity cur = level.getEntity(OWAttackLogic.crocTargetEntityId);
            if (!(cur instanceof LivingEntity le) || !croc.canPrimalDiveTarget(le))
                OWAttackLogic.crocTargetEntityId = -1;
        }
    }

    private static boolean shouldActivateSubmarineEffect(Player player) {
        return Minecraft.getInstance().options.getCameraType().isFirstPerson() && player.getVehicle() instanceof Submarine submarine && submarine.isLightOn() && submarine.isInWater() && player.isInWater() && !submarine.isOff();
    }

    // --- Cache du surlignage de passif ---
    // getHighlightEntityIds fait une recherche d'entites dans une AABB : celle du Tigre couvre un
    // cube de 64 blocs de cote et n'a, contrairement aux autres passifs, aucune sortie anticipee.
    // Appelee depuis le rendu, elle tournait donc a la frequence d'images (100+ fois par seconde au
    // lieu de 20), en allouant un Set a chaque passage — d'ou des a-coups de ramasse-miettes en
    // plein combat, la ou il y a le plus d'entites a filtrer. Un rafraichissement par tick suffit
    // amplement : le surlignage ne bouge de toute facon qu'au rythme des ticks.
    private static long espCacheTime = Long.MIN_VALUE;
    private static int espCacheEntityId = -1;
    private static java.util.Set<Integer> espCachedIds = java.util.Set.of();

    private static java.util.Set<Integer> highlightIdsCached(OWEntity owEntity, net.minecraft.world.level.Level level) {
        long now = level.getGameTime();
        if (now != espCacheTime || owEntity.getId() != espCacheEntityId) {
            espCacheTime = now;
            espCacheEntityId = owEntity.getId();
            OWPassive passive = OWAttacksHandler.getPassive(owEntity.getClass());
            espCachedIds = passive == null ? java.util.Set.of() : passive.getHighlightEntityIds(owEntity, level);
        }
        return espCachedIds;
    }

    private static void renderPassiveEsp(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!(mc.player.getRootVehicle() instanceof OWEntity owEntity)) return;

        OWPassive passive = OWAttacksHandler.getPassive(owEntity.getClass());
        if (passive == null) return;

        java.util.Set<Integer> ids = highlightIdsCached(owEntity, mc.level);
        if (ids.isEmpty()) return;

        org.joml.Quaternionf camRot = event.getCamera().rotation();
        org.joml.Vector3f jRight = new org.joml.Vector3f(1f, 0f, 0f);
        org.joml.Vector3f jUp = new org.joml.Vector3f(0f, 1f, 0f);
        camRot.transform(jRight);
        camRot.transform(jUp);

        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Tesselator tes = Tesselator.getInstance();
        BufferBuilder buf = tes.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        boolean anyVertex = false;
        for (int id : ids) {
            if (!(mc.level.getEntity(id) instanceof LivingEntity le) || !le.isAlive()) continue;
            Vec3 center = le.getBoundingBox().getCenter();
            if (owEntity instanceof CrocodileEntity
                    || owEntity instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity) {
                // Verrouillé = la cible que la touche va réellement saisir. Le Boa marque tous les
                // candidats à portée : sans cette distinction, une poignée de points identiques
                // laissait le joueur deviner lequel serait pris.
                boolean locked = id == OWAttackLogic.crocTargetEntityId
                        || id == OWAttackLogic.boaTargetEntityId;
                addEspTargetMarker(buf, matrix, le, center, jRight, jUp, locked);
            } else {
                addEspGlowGradient(buf, matrix, center, jRight, jUp);
            }
            anyVertex = true;
        }

        if (anyVertex) {
            MeshData mesh = buf.build();
            if (mesh != null) BufferUploader.drawWithShader(mesh);
        }

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        pose.popPose();
    }

    private static final int[][] HEART_MASK = {
            {0, 1, 1, 0, 1, 1, 0},
            {1, 1, 1, 1, 1, 1, 1},
            {1, 1, 1, 1, 1, 1, 1},
            {0, 1, 1, 1, 1, 1, 0},
            {0, 0, 1, 1, 1, 0, 0},
            {0, 0, 0, 1, 0, 0, 0},
    };

    private static final java.util.Map<Integer, Long> heartHitTimes = new java.util.HashMap<>();
    private static final float HEART_HIT_DURATION_MS = 350f;

    public static void triggerHeartHit(int entityId) {
        heartHitTimes.put(entityId, System.currentTimeMillis());
    }

    private static void renderThermalHearts(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (OWAttackLogic.isBoaTargeting) return;
        if (!(mc.player.getRootVehicle() instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaEntity boa))
            return;
        if (boa.isGrabbing() && boa.getGrabbedTargetId() == mc.player.getId()) return;

        double range = OWAttacksConstants.Boa.THERMAL_RANGE;
        AABB box = boa.getBoundingBox().inflate(range);
        List<LivingEntity> targets = mc.level.getEntitiesOfClass(LivingEntity.class, box, boa::isThermalHeartTarget);
        if (targets.isEmpty()) return;

        org.joml.Quaternionf camRot = event.getCamera().rotation();
        Vector3f right = new Vector3f(1f, 0f, 0f);
        Vector3f up = new Vector3f(0f, 1f, 0f);
        camRot.transform(right);
        camRot.transform(up);

        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f matrix = pose.last().pose();

        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        Tesselator tes = Tesselator.getInstance();
        BufferBuilder buf = tes.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        boolean any = false;
        for (LivingEntity le : targets) {
            if (!le.isAlive()) continue;
            Vec3 c = net.tiew.operationWild.entity.animals.terrestrial.BoaEntity.thermalHeartCenter(le);
            net.minecraft.world.phys.BlockHitResult clip = mc.level.clip(new net.minecraft.world.level.ClipContext(
                    cam, c,
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
            if (clip.getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;

            float scale = 1f, gray = 0f;
            Long hit = heartHitTimes.get(le.getId());
            if (hit != null) {
                long el = System.currentTimeMillis() - hit;
                if (el >= 0 && el <= HEART_HIT_DURATION_MS) {
                    float pulse = (float) Math.sin((el / HEART_HIT_DURATION_MS) * Math.PI);
                    scale = 1f + 0.6f * pulse;
                    gray = pulse;
                } else if (el > HEART_HIT_DURATION_MS) {
                    heartHitTimes.remove(le.getId());
                }
            }

            float sizeScale = net.tiew.operationWild.entity.animals.terrestrial.BoaEntity.thermalSizeScale(le);
            addHeart(buf, matrix, c, right, up, scale * sizeScale, gray);
            any = true;
        }
        if (any) {
            MeshData mesh = buf.build();
            if (mesh != null) BufferUploader.drawWithShader(mesh);
        }

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        pose.popPose();
    }

    // --- Sens Vital du panda roux ---
    // La visibilité se calcule par un lancer de rayon et par cible : à trente-deux blocs, un pré
    // peuplé en aligne facilement une trentaine. Fait à la fréquence d'images, cela ferait plusieurs
    // milliers de lancers par seconde pour un résultat qui ne change qu'au tick. La liste est donc
    // établie une fois par tick ; seules les positions, elles, s'interpolent à chaque image.
    private static long vitalSenseCacheTime = Long.MIN_VALUE;
    private static java.util.List<Integer> vitalSenseVisibleIds = java.util.List.of();

    private static void renderRedPandaVitalSense(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;

        // En selle, l'écran appartient à la monture : ses cartes, ses jauges, sa conduite. Y ajouter
        // une barre de vie au-dessus de chaque bête à trente-deux blocs le rendrait illisible au
        // moment précis où il faut voir où l'on va.
        if (mc.player.getVehicle() != null) return;

        net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity panda =
                net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity.getShoulderPanda(mc.player);
        if (panda == null || !panda.isTame()) return;

        Vec3 cam = event.getCamera().getPosition();
        refreshVitalSenseTargets(mc, panda, cam);
        if (vitalSenseVisibleIds.isEmpty()) return;

        float pt = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        org.joml.Quaternionf camRot = event.getCamera().rotation();

        PoseStack pose = event.getPoseStack();
        net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();

        for (int id : vitalSenseVisibleIds) {
            if (!(mc.level.getEntity(id) instanceof LivingEntity le) || !le.isAlive()) continue;
            if (le.getMaxHealth() <= 0) continue;
            if (le.getHealth() / le.getMaxHealth() > OWAttacksConstants.RedPanda.VITAL_SENSE_WARNING_RATIO) continue;

            drawVitalSenseWarning(pose, buffers, camRot, cam, vitalSenseAnchor(le, pt));
        }

        buffers.endBatch();
    }

    /**
     * Marque verte autour de la créature que l'Orbe de Soin va chercher.
     *
     * <p>La désignation n'est pas refaite ici : c'est {@code RedPandaEntity.pickHealTarget} qui
     * répond, la même méthode que le serveur consulte au moment du tir. Une seconde implémentation
     * côté client aurait tôt ou tard entouré quelqu'un d'autre que le bénéficiaire réel.</p>
     *
     * <p>Rien ne s'affiche quand le geste ne partirait pas — accroupi, objet en main, curseur pris
     * ailleurs : la marque annonce un soin possible, pas une cible théorique.</p>
     */
    private static void renderHealTargetOutline(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) {
            markHealTarget(mc, null);
            return;
        }

        net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity panda =
                mc.player.getVehicle() != null ? null
                        : net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity.getShoulderPanda(mc.player);

        if (panda == null || !panda.isTame()
                || net.tiew.operationWild.entity.attacks.OWAttackLogic.isHealOrbBlocked(mc.player)) {
            markHealTarget(mc, null);
            return;
        }

        LivingEntity target = panda.pickHealTarget(mc.player);
        markHealTarget(mc, target != null && target.isAlive() ? target : null);
    }

    // --- Surbrillance de la cible du soin ---
    // Ni quads empilés ni boîte filaire : c'est le système de surbrillance de Minecraft qui est
    // sollicité, le seul qui suive la silhouette du MODÈLE. Le drapeau se pose sur la copie cliente
    // de l'entité — il ne quitte jamais cette machine et n'est visible que du porteur.
    private static final int SHARED_FLAG_GLOWING = 0x40;
    private static final net.minecraft.network.syncher.EntityDataAccessor<Byte> SHARED_FLAGS =
            new net.minecraft.network.syncher.EntityDataAccessor<>(
                    0, net.minecraft.network.syncher.EntityDataSerializers.BYTE);

    private static int healGlowTargetId = -1;

    private static void markHealTarget(Minecraft mc, @org.jetbrains.annotations.Nullable LivingEntity target) {
        int wanted = target == null ? -1 : target.getId();

        if (wanted != healGlowTargetId && healGlowTargetId != -1 && mc.level != null
                && mc.level.getEntity(healGlowTargetId) instanceof LivingEntity previous) {
            applyHealGlow(mc, previous, false);
        }
        healGlowTargetId = wanted;

        // Réappliqué à chaque image plutôt qu'une fois au changement : le serveur renvoie l'octet de
        // drapeaux dès qu'il change pour une tout autre raison, et la surbrillance s'éteindrait.
        if (target != null) applyHealGlow(mc, target, true);
    }

    private static void applyHealGlow(Minecraft mc, LivingEntity entity, boolean glowing) {
        setGlowFlag(entity, glowing);
        if (mc.level == null) return;

        if (!glowing) {
            // Extinction par la liste tenue a l'allumage, et non par un second balayage : un segment
            // qui a derive hors de la boite entre-temps resterait allume pour toujours.
            for (int id : healGlowPartIds) {
                if (mc.level.getEntity(id) != null) setGlowFlag(mc.level.getEntity(id), false);
            }
            healGlowPartIds.clear();
            return;
        }

        // Boa et crocodile ne sont pas d'un seul tenant : leur queue est faite d'entites separees.
        //
        // Elles sont retrouvees par BALAYAGE et non demandees a la tete. Le crocodile ne tient son
        // tableau de segments que cote serveur — il est vide ici —, et le boa n'expose que ses deux
        // premiers enfants alors que sa queue en compte davantage : d'où une queue eteinte chez l'un
        // et a moitie allumee chez l'autre. Chaque segment, lui, sait a qui il appartient.
        for (net.minecraft.world.entity.Entity part :
                mc.level.getEntities(entity, entity.getBoundingBox().inflate(BODY_PART_REACH),
                        candidate -> isBodyPartOf(candidate, entity))) {
            setGlowFlag(part, true);
            healGlowPartIds.add(part.getId());
        }
    }

    /** Portee du balayage : la plus longue queue du mod tient largement dedans. */
    private static final double BODY_PART_REACH = 24.0;
    private static final java.util.Set<Integer> healGlowPartIds = new java.util.HashSet<>();

    /** Vrai si {@code candidate} est un segment du corps de {@code target}. */
    private static boolean isBodyPartOf(net.minecraft.world.entity.Entity candidate,
                                        net.minecraft.world.entity.Entity target) {
        net.minecraft.world.entity.Entity parent = bodyPartParent(candidate);
        // La chaine est remontee plutot que testee d'un cran : rien ne garantit qu'un segment pointe
        // la tete directement, et une queue articulee peut se rattacher au maillon precedent.
        for (int depth = 0; parent != null && depth < 8; depth++) {
            if (parent == target) return true;
            parent = bodyPartParent(parent);
        }
        return false;
    }

    private static net.minecraft.world.entity.Entity bodyPartParent(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof net.tiew.operationWild.entity.animals.terrestrial.BoaTailPart boaPart) {
            return boaPart.getParentForRender();
        }
        if (entity instanceof net.tiew.operationWild.entity.animals.aquatic.CrocodileTailPart crocPart) {
            return crocPart.getParent();
        }
        return null;
    }

    private static void setGlowFlag(net.minecraft.world.entity.Entity entity, boolean glowing) {
        if (entity == null) return;
        byte flags = entity.getEntityData().get(SHARED_FLAGS);
        byte updated = glowing ? (byte) (flags | SHARED_FLAG_GLOWING) : (byte) (flags & ~SHARED_FLAG_GLOWING);
        if (flags != updated) entity.getEntityData().set(SHARED_FLAGS, updated);
    }

    /**
     * Teinte le liseré en vert, au seul moment où c'est possible.
     *
     * <p>Le rendu du niveau lit {@code getTeamColor()} juste avant de dessiner une créature qui
     * brille, et pose la couleur sur le tampon de contour. Passer par une équipe verte pour peser
     * sur cette lecture ne marchait pas : le mod réaffecte les bêtes à l'équipe de leur tribu, et la
     * mienne était écrasée dans le même souffle — d'où un liseré resté blanc.</p>
     *
     * <p>La couleur est donc réécrite <b>après</b> cette lecture et avant que le modèle ne demande
     * son tampon, ce que cet événement permet exactement. Plus d'équipe empruntée, plus de nom qui
     * change de couleur au passage.</p>
     */
    @SubscribeEvent
    public static void onRenderLivingPre(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        applyFeedingPose(event);

        if (healGlowTargetId == -1) return;
        if (!isHealGlowPart(event.getEntity())) return;
        Minecraft.getInstance().renderBuffers().outlineBufferSource().setColor(92, 255, 115, 255);
    }

    /**
     * Mastication : un tassement et un leger pique du nez, poses sur la pile du rendu.
     *
     * <p>Le geste porte sur la bete ENTIERE et non sur sa tete, faute de quoi il faudrait connaitre
     * le squelette de chaque espece — or le soin s'adresse a n'importe quoi de vivant, du poulet
     * vanilla au crocodile du mod. Un affaissement du corps se lit de la meme facon sur tous.</p>
     *
     * <p>La transformation ne fuit pas : le repartiteur de rendu empile et depile autour de l'appel
     * complet, cet evenement compris.</p>
     */
    private static void applyFeedingPose(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!OWFeedingEffects.isFeeding(entity)) return;

        float partial = event.getPartialTick();
        float dip = OWFeedingEffects.chewDip(entity, entity.tickCount + partial, partial);
        float lean = OWFeedingEffects.chewLean(entity, partial);
        if (dip <= 0f && lean <= 0f) return;

        com.mojang.blaze3d.vertex.PoseStack pose = event.getPoseStack();
        pose.translate(0, -dip, 0);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-entity.getYRot()));
        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(lean));
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(entity.getYRot()));
    }

    /**
     * Vrai pour la cible du soin comme pour les segments qui prolongent son corps.
     *
     * <p>Le parent est demande a {@code getParentForRender} et non a {@code getParent} : le second
     * est resolu cote serveur et rendrait toujours {@code null} ici.</p>
     */
    public static boolean isHealGlowPart(net.minecraft.world.entity.Entity entity) {
        if (healGlowTargetId == -1) return false;
        if (entity.getId() == healGlowTargetId) return true;
        return healGlowPartIds.contains(entity.getId());
    }

    /**
     * Teinte le liseré d'un segment de corps. Appelée par les rendus de queue qui ne passent pas par
     * {@code RenderLivingEvent} — celui du crocodile, dont les segments ne sont pas des êtres vivants.
     */
    public static void tintHealGlow(net.minecraft.world.entity.Entity entity) {
        if (!isHealGlowPart(entity)) return;
        Minecraft.getInstance().renderBuffers().outlineBufferSource().setColor(92, 255, 115, 255);
    }

    private static void refreshVitalSenseTargets(Minecraft mc,
                                                 net.tiew.operationWild.entity.animals.terrestrial.RedPandaEntity panda,
                                                 Vec3 cam) {
        long now = mc.level.getGameTime();
        if (now == vitalSenseCacheTime) return;
        vitalSenseCacheTime = now;

        double radius = OWAttacksConstants.RedPanda.VITAL_SENSE_RADIUS;
        java.util.List<Integer> visible = new java.util.ArrayList<>();

        for (LivingEntity le : mc.level.getEntitiesOfClass(LivingEntity.class,
                mc.player.getBoundingBox().inflate(radius))) {
            if (le == mc.player || le.getVehicle() == mc.player) continue;
            if (le instanceof net.minecraft.world.entity.decoration.ArmorStand) continue;
            // Le passif veille sur les siens, pas sur la faune : une alerte au-dessus de chaque
            // cochon blesse du voisinage aurait noye celle qui compte. Le cercle est celui que le
            // panda peut effectivement soigner — meme predicat que la designation de l'orbe, donc
            // rien ne peut clignoter sans qu'il y ait de quoi y repondre.
            if (!panda.isHealAlly(le)) continue;
            // Segment de corps et non créature : la queue du boa est faite d'entités blessables
            // indépendantes, qui alignaient chacune leur propre barre le long de l'animal. Le test
            // porte sur le contrat de multipart, pas sur la classe : toute chaîne future en hérite.
            if (le instanceof net.tiew.operationWild.entity.animals.terrestrial.IHurtableMultipart) continue;
            if (!le.isAlive() || le.isInvisible() || le.isSpectator()) continue;
            if (mc.player.distanceTo(le) > radius) continue;

            Vec3 anchor = new Vec3(le.getX(),
                    le.getY() + le.getBbHeight() + OWAttacksConstants.RedPanda.VITAL_SENSE_BAR_HEIGHT,
                    le.getZ());

            net.minecraft.world.phys.BlockHitResult clip = mc.level.clip(new net.minecraft.world.level.ClipContext(
                    cam, anchor,
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player));
            if (clip.getType() != net.minecraft.world.phys.HitResult.Type.MISS) continue;

            visible.add(le.getId());
        }

        vitalSenseVisibleIds = visible;
    }

    private static Vec3 vitalSenseAnchor(LivingEntity le, float partialTick) {
        double x = Mth.lerp(partialTick, le.xo, le.getX());
        double y = Mth.lerp(partialTick, le.yo, le.getY());
        double z = Mth.lerp(partialTick, le.zo, le.getZ());
        return new Vec3(x, y + le.getBbHeight() + OWAttacksConstants.RedPanda.VITAL_SENSE_BAR_HEIGHT, z);
    }

    /**
     * Points de vie en clair au-dessus de la bête, et souffle d'alerte quand elle est en danger.
     *
     * <p>La rangée de cœurs disait un rapport, pas un état : dix cœurs valaient autant sur une poule
     * que sur une orque, et il fallait les compter pour savoir où en était la bête. Le chiffre, lui,
     * se lit d'un coup — et sous le seuil d'alerte l'inscription se met à enfler et à rougir au
     * rythme d'un souffle court, ce qu'aucune barre statique n'aurait signalé.</p>
     *
     * <p>L'inscription grandit avec la distance pour garder à peu près la même taille à l'écran :
     * une taille fixe dans le monde devenait illisible bien avant les trente-deux blocs de portée.</p>
     */
    /** Texture blanche unie, teintée au sommet : c'est ainsi que le mod trace déjà ses jauges. */
    private static final ResourceLocation WARNING_SIGN_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "textures/misc/white.png");



    /**
     * Panneau d'alerte au-dessus des bêtes en danger, et rien d'autre.
     *
     * <p>Ni jauge ni chiffres : au-dessus du seuil, une créature en bonne santé n'a rien à signaler,
     * et couvrir le champ de vision d'états lisibles mais inutiles finit par masquer le seul qui
     * compte. Le passif ne parle que lorsqu'il y a lieu — c'est ce qui lui donne du poids.</p>
     */
    private static void drawVitalSenseWarning(PoseStack pose,
                                              net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers,
                                              org.joml.Quaternionf camRot, Vec3 cam, Vec3 anchor) {

        double distance = cam.distanceTo(anchor);
        float scale = OWAttacksConstants.RedPanda.VITAL_SENSE_SIGN_SCALE
                * (1f + (float) distance * OWAttacksConstants.RedPanda.VITAL_SENSE_SIGN_DISTANCE_GAIN);

        pose.pushPose();
        pose.translate(anchor.x - cam.x, anchor.y - cam.y, anchor.z - cam.z);
        pose.mulPose(camRot);
        // X POSITIF, Y négatif. Inverser aussi le X retournerait chaque quad, dos à la caméra, et
        // rien ne s'afficherait — c'est exactement ce qui masquait ce panneau au départ.
        pose.scale(scale, -scale, scale);

        addWarningSign(buffers.getBuffer(
                net.minecraft.client.renderer.RenderType.entityTranslucent(WARNING_SIGN_TEXTURE)),
                pose.last().pose());

        pose.popPose();
    }

    /**
     * Panneau d'alerte : triangle plein évidé d'un point d'exclamation.
     *
     * <p>Dessiné en masque de pixels plutôt qu'écrit avec la police : aucun caractère
     * d'avertissement n'est garanti par la fonte de Minecraft, et un {@code !} nu ne se lit pas
     * comme un panneau. Le masque rend le même dessin partout.</p>
     */
    private static final int[][] WARNING_MASK = {
            {0, 0, 0, 0, 1, 0, 0, 0, 0},
            {0, 0, 0, 1, 1, 1, 0, 0, 0},
            {0, 0, 0, 1, 0, 1, 0, 0, 0},
            {0, 0, 1, 1, 0, 1, 1, 0, 0},
            {0, 0, 1, 1, 0, 1, 1, 0, 0},
            {0, 1, 1, 1, 1, 1, 1, 1, 0},
            {0, 1, 1, 1, 0, 1, 1, 1, 0},
            {1, 1, 1, 1, 1, 1, 1, 1, 1},
    };

    private static final float WARNING_SIGN_CELL = 1.5f;
    private static final float WARNING_SIGN_SWELL = 0.75f;
    private static final float WARNING_SIGN_PERIOD_MS = 300f;

    /**
     * Souffle court et ample.
     *
     * <p>La racine appliquée au sinus écrase le sommet et creuse le passage par zéro : le panneau
     * reste gros presque tout le cycle puis se rétracte d'un coup, ce qui halète au lieu d'osciller.
     * Une sinusoïde nue donnait une respiration paisible, à l'opposé de ce qu'annonce une alerte.</p>
     */
    private static void addWarningSign(VertexConsumer consumer, Matrix4f matrix) {
        float phase = (System.currentTimeMillis() % (long) WARNING_SIGN_PERIOD_MS) / WARNING_SIGN_PERIOD_MS;
        float breath = (float) Math.pow(Math.abs(Mth.sin(phase * Mth.PI)), 0.55);

        float cell = WARNING_SIGN_CELL * (1f + WARNING_SIGN_SWELL * breath);
        int columns = WARNING_MASK[0].length, rows = WARNING_MASK.length;

        float width = columns * cell, height = rows * cell;
        float left = -width / 2f;
        float top = -height / 2f;

        // Du rouge sang au blanc incandescent au sommet du souffle.
        int flare = (int) (breath * 235f);
        int rgb = 0xC00000 | (flare << 8) | flare;
        int alpha = (int) (170f + breath * 85f);

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < columns; col++) {
                if (WARNING_MASK[row][col] == 0) continue;
                addPlateQuad(consumer, matrix,
                        left + col * cell, top + row * cell, cell, cell, rgb, alpha, 0f);
            }
        }
    }

    private static void addPlateQuad(VertexConsumer consumer, Matrix4f matrix,
                                     float x, float y, float width, float height, int rgb, int alpha, float z) {
        if (width <= 0f) return;

        int red = (rgb >> 16) & 0xFF, green = (rgb >> 8) & 0xFF, blue = rgb & 0xFF;
        int lightU = net.minecraft.client.renderer.LightTexture.FULL_BRIGHT & 0xFFFF;
        int lightV = (net.minecraft.client.renderer.LightTexture.FULL_BRIGHT >> 16) & 0xFFFF;

        consumer.addVertex(matrix, x, y, z).setColor(red, green, blue, alpha)
                .setUv(0f, 0f).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(lightU, lightV).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, x + width, y, z).setColor(red, green, blue, alpha)
                .setUv(1f, 0f).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(lightU, lightV).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, x + width, y + height, z).setColor(red, green, blue, alpha)
                .setUv(1f, 1f).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(lightU, lightV).setNormal(0f, 1f, 0f);
        consumer.addVertex(matrix, x, y + height, z).setColor(red, green, blue, alpha)
                .setUv(0f, 1f).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setUv2(lightU, lightV).setNormal(0f, 1f, 0f);
    }

    /** Vert au-dessus de la moitié, ambre en dessous, et bascule blanc/rouge sous le seuil d'alerte. */
    private static int vitalSenseColor(float ratio, boolean warning, boolean beat) {
        if (warning) return beat ? 0xFF6060 : 0xE01414;
        return ratio > 0.5f ? 0x4FE05A : 0xE8A33A;
    }

    private static int heartMaskAt(int r, int c) {
        if (r < 0 || r >= HEART_MASK.length || c < 0 || c >= HEART_MASK[0].length) return 0;
        return HEART_MASK[r][c];
    }

    private static void addHeart(BufferBuilder buf, Matrix4f m, Vec3 center, Vector3f right, Vector3f up,
                                 float scale, float gray) {
        final int rows = HEART_MASK.length, cols = HEART_MASK[0].length;
        final float p = 0.039f * scale;
        final float half = p * 0.5f;
        final float heartR = 0.85f + (0.5f - 0.85f) * gray;
        final float heartG = 0.05f + (0.5f - 0.05f) * gray;
        final float heartB = 0.05f + (0.5f - 0.05f) * gray;
        for (int r = -1; r <= rows; r++) {
            for (int col = -1; col <= cols; col++) {
                boolean lit = heartMaskAt(r, col) == 1;
                boolean outline = false;
                if (!lit) {
                    outline = heartMaskAt(r - 1, col) == 1 || heartMaskAt(r + 1, col) == 1
                            || heartMaskAt(r, col - 1) == 1 || heartMaskAt(r, col + 1) == 1;
                }
                if (!lit && !outline) continue;

                float rr, gg, bb;
                if (lit) {
                    rr = heartR;
                    gg = heartG;
                    bb = heartB;
                } else {
                    rr = 0.0f;
                    gg = 0.0f;
                    bb = 0.0f;
                }

                float xi = (col - (cols - 1) / 2f) * p;
                float yi = ((rows - 1) / 2f - r) * p;
                float cx = (float) center.x + right.x * xi + up.x * yi;
                float cy = (float) center.y + right.y * xi + up.y * yi;
                float cz = (float) center.z + right.z * xi + up.z * yi;
                float rx = right.x * half, ry = right.y * half, rz = right.z * half;
                float ux = up.x * half, uy = up.y * half, uz = up.z * half;
                buf.addVertex(m, cx - rx - ux, cy - ry - uy, cz - rz - uz).setColor(rr, gg, bb, 1f);
                buf.addVertex(m, cx + rx - ux, cy + ry - uy, cz + rz - uz).setColor(rr, gg, bb, 1f);
                buf.addVertex(m, cx + rx + ux, cy + ry + uy, cz + rz + uz).setColor(rr, gg, bb, 1f);
                buf.addVertex(m, cx - rx + ux, cy - ry + uy, cz - rz + uz).setColor(rr, gg, bb, 1f);
            }
        }
    }

    private static void addEspGlowGradient(BufferBuilder buf, Matrix4f matrix,
                                           Vec3 center, Vector3f right, Vector3f up) {
        float[][] layers = {
                {0.30f, 1.0f, 0.0f, 0.0f, 0.20f},
                {0.20f, 1.0f, 0.35f, 0.0f, 0.25f},
                {0.12f, 1.0f, 0.75f, 0.0f, 0.30f},
                {0.06f, 1.0f, 1.0f, 0.0f, 0.40f},
        };

        for (float[] l : layers) {
            float s = l[0], r = l[1], g = l[2], b = l[3], a = l[4];
            addQuad(buf, matrix, center, right, up, s, r, g, b, a);
        }
    }

    /**
     * Réticule de verrouillage des ultimes de saisie (Crocodile, Boa), en remplacement du point vert.
     *
     * <p>Le point unique ne disait ni <b>où</b> commence et finit la cible, ni — sur le Boa, qui
     * marque tous les candidats à portée — <b>laquelle</b> la touche allait réellement prendre. Le
     * réticule répond aux deux : ses quatre équerres épousent la boîte de la créature, donc son
     * gabarit se lit d'un coup d'œil, et seule la cible verrouillée reçoit le cadre complet avec son
     * chevron. Les autres candidats gardent des marques d'angle discrètes, deux fois plus petites et
     * ternes : présentes, mais impossibles à confondre avec la sélection.</p>
     */
    private static void addEspTargetMarker(BufferBuilder buf, Matrix4f matrix, LivingEntity target,
                                           Vec3 center, Vector3f right, Vector3f up, boolean locked) {
        float halfW = Math.max(target.getBbWidth(), 0.45f) * 0.62f;
        float halfH = Math.max(target.getBbHeight(), 0.55f) * 0.56f;

        long t = System.currentTimeMillis();

        if (!locked) {
            // Simple candidat : équerres courtes et sourdes, aucun mouvement pour ne pas attirer l'œil.
            addTargetBrackets(buf, matrix, center, right, up,
                    halfW, halfH, Math.min(halfW, halfH) * 0.30f, 0.020f,
                    0.10f, 0.55f, 0.22f, 0.32f);
            return;
        }

        // Verrouillé : le cadre respire vers l'intérieur, comme une prise qui se referme.
        float breath = 1.0f + 0.10f * (float) Math.sin(t / 260.0);
        float glow = 0.78f + 0.22f * (float) Math.abs(Math.sin(t / 340.0));

        addTargetBrackets(buf, matrix, center, right, up,
                halfW * breath, halfH * breath, Math.min(halfW, halfH) * 0.55f, 0.035f,
                0.15f, 1.0f, 0.35f, glow);

        // Chevron au-dessus de la tête : repère lisible même quand le cadre sort de l'écran.
        float hover = 0.09f * (float) Math.sin(t / 300.0);
        Vec3 above = center.add(up.x * (halfH + 0.34f + hover),
                up.y * (halfH + 0.34f + hover),
                up.z * (halfH + 0.34f + hover));
        addDiamond(buf, matrix, above, right, up, 0.11f, 0.15f, 1.0f, 0.35f, glow);
    }

    /** Quatre équerres d'angle épousant la boîte de la cible, dessinées en barres fines. */
    private static void addTargetBrackets(BufferBuilder buf, Matrix4f matrix,
                                          Vec3 center, Vector3f right, Vector3f up,
                                          float halfW, float halfH, float len, float thickness,
                                          float r, float g, float b, float a) {
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                float cornerX = sx * halfW;
                float cornerY = sy * halfH;

                addFlatQuad(buf, matrix, center, right, up,
                        cornerX, cornerY - sy * thickness,
                        cornerX - sx * len, cornerY + sy * thickness,
                        r, g, b, a);

                addFlatQuad(buf, matrix, center, right, up,
                        cornerX - sx * thickness, cornerY,
                        cornerX + sx * thickness, cornerY - sy * len,
                        r, g, b, a);
            }
        }
    }

    /** Rectangle plein défini par deux coins, exprimé dans le repère écran (right, up). */
    private static void addFlatQuad(BufferBuilder buf, Matrix4f matrix,
                                    Vec3 center, Vector3f right, Vector3f up,
                                    float x0, float y0, float x1, float y1,
                                    float r, float g, float b, float a) {
        float[][] pts = {{x0, y0}, {x1, y0}, {x1, y1}, {x0, y1}};
        for (float[] p : pts) {
            buf.addVertex(matrix,
                            (float) center.x + right.x * p[0] + up.x * p[1],
                            (float) center.y + right.y * p[0] + up.y * p[1],
                            (float) center.z + right.z * p[0] + up.z * p[1])
                    .setColor(r, g, b, a);
        }
    }

    /** Losange face caméra — le chevron de la cible verrouillée. */
    private static void addDiamond(BufferBuilder buf, Matrix4f matrix,
                                   Vec3 center, Vector3f right, Vector3f up,
                                   float size, float r, float g, float b, float a) {
        float[][] pts = {{0f, size}, {size, 0f}, {0f, -size}, {-size, 0f}};
        for (float[] p : pts) {
            buf.addVertex(matrix,
                            (float) center.x + right.x * p[0] + up.x * p[1],
                            (float) center.y + right.y * p[0] + up.y * p[1],
                            (float) center.z + right.z * p[0] + up.z * p[1])
                    .setColor(r, g, b, a);
        }
    }

    private static void addQuad(BufferBuilder buf, Matrix4f matrix,
                                Vec3 center, Vector3f right, Vector3f up,
                                float size, float r, float g, float b, float a) {
        float cx = (float) center.x;
        float cy = (float) center.y;
        float cz = (float) center.z;

        float[][] corners = {
                {cx + (-right.x - up.x) * size, cy + (-right.y - up.y) * size, cz + (-right.z - up.z) * size},
                {cx + (right.x - up.x) * size, cy + (right.y - up.y) * size, cz + (right.z - up.z) * size},
                {cx + (right.x + up.x) * size, cy + (right.y + up.y) * size, cz + (right.z + up.z) * size},
                {cx + (-right.x + up.x) * size, cy + (-right.y + up.y) * size, cz + (-right.z + up.z) * size},
        };

        for (float[] c : corners) {
            buf.addVertex(matrix, c[0], c[1], c[2]).setColor(r, g, b, a);
        }
    }

    private static void addEspGlow(BufferBuilder buf, Matrix4f matrix, Vec3 center,
                                   org.joml.Vector3f right, org.joml.Vector3f up, int rgb) {
        float br = ((rgb >> 16) & 0xFF) / 255f;
        float bg = ((rgb >> 8) & 0xFF) / 255f;
        float bb = (rgb & 0xFF) / 255f;
        long t = System.currentTimeMillis();
        float pulse = 0.70f + 0.30f * (float) Math.abs(Math.sin(t * Math.PI / 700.0));

        float[][] layers = {
                {0.44f, 0.10f * pulse},
                {0.30f, 0.20f * pulse},
                {0.19f, 0.36f * pulse},
                {0.11f, 0.58f * pulse},
                {0.06f, 0.82f * pulse},
        };
        float[] intensities = {0.45f, 0.80f, 1.00f, 1.00f, 1.00f};
        for (int i = 0; i < layers.length; i++) {
            float sz = layers[i][0], a = layers[i][1], f = intensities[i];
            espBillboard(buf, matrix, center, right, up, sz, br * f, bg * f, bb * f, a);
        }
    }

    private static void espBillboard(BufferBuilder buf, Matrix4f m, Vec3 center,
                                     org.joml.Vector3f right, org.joml.Vector3f up,
                                     float size, float r, float g, float b, float a) {
        float cx = (float) center.x, cy = (float) center.y, cz = (float) center.z;
        float rx = right.x * size, ry = right.y * size, rz = right.z * size;
        float ux = up.x * size, uy = up.y * size, uz = up.z * size;
        buf.addVertex(m, cx - rx - ux, cy - ry - uy, cz - rz - uz).setColor(r, g, b, a);
        buf.addVertex(m, cx + rx - ux, cy + ry - uy, cz + rz - uz).setColor(r, g, b, a);
        buf.addVertex(m, cx + rx + ux, cy + ry + uy, cz + rz + uz).setColor(r, g, b, a);
        buf.addVertex(m, cx - rx + ux, cy - ry + uy, cz - rz + uz).setColor(r, g, b, a);
    }
}
