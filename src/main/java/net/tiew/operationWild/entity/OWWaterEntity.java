package net.tiew.operationWild.entity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWDamageSources;
import net.tiew.operationWild.event.ClientEvents;

public abstract class OWWaterEntity extends OWEntity implements net.tiew.operationWild.entity.config.IOWDiver {

    /** Créature d'eau : elle n'a rien à faire sur la terre ferme. */
    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.AQUATIC.bit();
    }

    private static final EntityDataAccessor<Float> TARGET_PITCH =
            SynchedEntityData.defineId(OWWaterEntity.class, EntityDataSerializers.FLOAT);

    private static final double OWNER_TELEPORT_DISTANCE = 24.0;
    private static final int OWNER_TELEPORT_ATTEMPTS = 16;
    private static final int OWNER_TELEPORT_SPREAD = 6;
    private static final int OWNER_TELEPORT_DEPTH = 4;

    public float damageTimer = 0;
    public boolean firstTimeToDeep = true;

    public OWWaterEntity(EntityType<? extends TamableAnimal> entityType, Level level,
                         float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TARGET_PITCH, 0.0f);
    }

    @Override
    public abstract int getMaxDepth();
    public abstract float getSwimSpeed();

    public float getTargetPitch() { return this.entityData.get(TARGET_PITCH); }
    public void setTargetPitch(float pitch) { this.entityData.set(TARGET_PITCH, pitch); }

    @Override
    protected boolean canLean() {
        return this.isInWater() && !this.isSitting() && !this.isSleeping();
    }

    private static final double SIT_SINK_ACCEL = 0.006D;
    private static final double SIT_SINK_SPEED = 0.07D;

    private static final double WILD_SWIM_EXPONENT = 0.6;
    private static final double WILD_SWIM_DRAG = 0.92;
    private static final double WILD_NEUTRAL_BUOYANCY = -0.003;
    private static final double WILD_SURFACE_SINK = -0.008;

    protected double wildCruiseSpeed() {
        return 0.0;
    }

    protected double wildMaxSpeed() {
        return wildCruiseSpeed();
    }

    private void wildSwim(Vec3 input) {
        double attribute = this.getAttributeValue(Attributes.MOVEMENT_SPEED);
        double length = input.length();
        if (length > 1.0E-4 && attribute > 1.0E-4) {
            double cruise = Math.min(wildCruiseSpeed() * Math.pow(length / attribute, WILD_SWIM_EXPONENT), wildMaxSpeed());
            this.moveRelative((float) (cruise * (1.0 - WILD_SWIM_DRAG)), input.scale(1.0 / length));
        }
        boolean covered = this.level().getFluidState(BlockPos.containing(this.getX(), this.getBoundingBox().maxY, this.getZ())).is(FluidTags.WATER);
        this.setDeltaMovement(this.getDeltaMovement().add(0.0, covered ? WILD_NEUTRAL_BUOYANCY : WILD_SURFACE_SINK, 0.0));
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(WILD_SWIM_DRAG));
        this.calculateEntityAnimation(false);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (wildCruiseSpeed() > 0.0 && this.isInWater() && this.isEffectiveAi() && this.getControllingPassenger() == null && !this.isSitting()) {
            wildSwim(travelVector);
            return;
        }
        if (this.isInWater() && (this.isEffectiveAi() || this.isControlledByLocalInstance())) {
            if (this.isSitting() && !this.onGround()) {
                // Assise : la bête se laisse couler jusqu'au fond, sans à-coup, au lieu de rester
                // suspendue entre deux eaux.
                Vec3 motion = this.getDeltaMovement();
                this.setDeltaMovement(motion.x * 0.8, Math.max(motion.y - SIT_SINK_ACCEL, -SIT_SINK_SPEED), motion.z * 0.8);
                travelVector = Vec3.ZERO;
            }
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            // Le cycle de nage se lit sur walkAnimation, que seul calculateEntityAnimation fait
            // avancer — et il vit tout au bout de LivingEntity#travel, qu'on ne traverse pas ici.
            // Tant que cette branche ne servait qu'au serveur, le client passait par la voie vanilla
            // et l'animation suivait ; maintenant qu'elle sert aussi au cavalier, il faut la tenir
            // à jour nous-mêmes, sans quoi la bête glisse dans l'eau parfaitement immobile.
            this.calculateEntityAnimation(false);
        } else {
            super.travel(travelVector);
        }
    }

    /** Une créature entièrement aquatique tient sa profondeur : regard à l'horizontale, elle ne coule pas. */
    @Override
    protected double riddenBuoyancy() {
        return 0.0D;
    }

    /**
     * Remontée à la touche de saut, comme sur le submersible : de quoi regagner la surface sans
     * avoir à piquer du nez vers le haut, ce qui fait perdre le cap et la vitesse d'avance.
     */
    @Override
    protected double riddenAscendSpeed() {
        return 0.12D;
    }

    @Override
    protected double breachLaunch() {
        return BREACH_LAUNCH;
    }

    private static final double BREACH_LAUNCH = 1.5D;

    /**
     * Inertie de nage : la bete met du temps a lancer, et bien plus a s'arreter.
     * Hors de l'eau, elle retrouve la reponse vive d'une monture terrestre.
     */
    @Override
    protected float riddenSpeedResponse(boolean accelerating) {
        if (!this.isInWater()) return super.riddenSpeedResponse(accelerating);
        return accelerating ? RIDDEN_SWIM_ACCEL_RESPONSE : RIDDEN_SWIM_BRAKE_RESPONSE;
    }

    @Override
    public boolean canFollowOwner(LivingEntity owner) {
        return this.isInWater() && isAtSea(owner);
    }

    @Override
    public boolean shouldTryTeleportToOwner() {
        LivingEntity owner = this.getOwner();
        return owner != null && isAtSea(owner)
                && this.distanceToSqr(owner) >= OWNER_TELEPORT_DISTANCE * OWNER_TELEPORT_DISTANCE;
    }

    @Override
    public void tryToTeleportToOwner() {
        LivingEntity owner = this.getOwner();
        if (owner == null || !isAtSea(owner)) return;

        BlockPos center = owner.getRootVehicle().blockPosition();
        for (int attempt = 0; attempt < OWNER_TELEPORT_ATTEMPTS; attempt++) {
            int dx = this.random.nextIntBetweenInclusive(-OWNER_TELEPORT_SPREAD, OWNER_TELEPORT_SPREAD);
            int dz = this.random.nextIntBetweenInclusive(-OWNER_TELEPORT_SPREAD, OWNER_TELEPORT_SPREAD);
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue;

            BlockPos spot = center.offset(dx, this.random.nextIntBetweenInclusive(-OWNER_TELEPORT_DEPTH, 0), dz);
            if (!isSubmergedSpot(spot)) continue;

            this.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, this.getYRot(), this.getXRot());
            this.getNavigation().stop();
            return;
        }
    }

    private boolean isAtSea(LivingEntity owner) {
        Entity carrier = owner.getRootVehicle();
        BlockPos pos = carrier.blockPosition();
        return carrier.isInWater()
                || this.level().getFluidState(pos).is(FluidTags.WATER)
                || this.level().getFluidState(pos.below()).is(FluidTags.WATER);
    }

    private boolean isSubmergedSpot(BlockPos feet) {
        AABB body = this.getDimensions(this.getPose()).makeBoundingBox(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
        if (!this.level().noCollision(this, body)) return false;
        return BlockPos.betweenClosedStream(body.deflate(1.0E-3))
                .allMatch(pos -> this.level().getFluidState(pos).is(FluidTags.WATER));
    }

    @Override
    public boolean isPushedByFluid() { return false; }

    @Override
    public float getWaterSlowDown() { return 0.98F; }

    /**
     * Envol volontaire en cours : la bride de sortie d'eau doit alors se taire.
     * Faux par défaut — seule une espèce qui sait sauter la relève.
     */
    protected boolean isBreaching() {
        return false;
    }

    /**
     * Vrai quand la bête vient de se donner elle-même une impulsion verticale hors de l'eau, à
     * laisser passer telle quelle : la bride ci-dessous ne doit brider que l'élan de nage.
     */
    protected boolean keepsVerticalImpulseOutOfWater() {
        return false;
    }

    /**
     * Immergée, une créature entièrement aquatique ne perd pas son souffle : c'est son élément.
     *
     * <p>La réserve ne baisse qu'à l'air libre, et c'est {@link #tick()} qui s'en charge — pas cette
     * méthode, que le moteur n'appelle justement que sous l'eau.</p>
     */
    @Override
    protected int decreaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public void tick() {
        super.tick();

        // Bride de sortie d'eau : sans elle, la moindre poussée de nage catapultait la bête en
        // l'air. Elle est levée pendant un envol volontaire, sinon un saut hors de l'eau serait
        // écrêté à trois dixièmes de bloc par tick et l'animal ne décollerait jamais vraiment.
        if (!this.isInWater() && !this.isBreaching() && !this.keepsVerticalImpulseOutOfWater()
                && this.getControllingPassenger() == null) {
            Vec3 mv = this.getDeltaMovement();
            if (mv.y > 0.3) {
                this.setDeltaMovement(mv.x, 0.3, mv.z);
            }
        }

        if (!this.level().isClientSide()) {
            if (!this.isInWater()) {
                float p = this.getTargetPitch();
                if (Math.abs(p) > 0.1f) this.setTargetPitch(p * 0.85f);
                else if (p != 0f) this.setTargetPitch(0f);
            }
        }

        int depth = (int) (this.level().getSeaLevel() - this.getY());
        if (depth >= this.getMaxDepth()) {
            LivingEntity rider = this.getControllingPassenger();
            if (rider instanceof Player player) {
                if (!player.isCreative()) applyWaterPressureDamage(depth, player);
            } else {
                applyWaterPressureDamage(depth, null);
            }
        } else {
            damageTimer = 0.0f;
            firstTimeToDeep = true;
        }
    }

    public void applyWaterPressureDamage(int depth, Player player) {
        if (!this.isTame() || !this.isInWater()) return;
        int waterPressure = (int) net.tiew.operationWild.core.OWUtils.getWaterPressure(depth);
        float damageInterval = (Math.max((-1.25f * waterPressure + 65) / 30.0f, 0.1f));
        float normalizedPressure = waterPressure / 4.0f;
        float intensity = 0.05f * (float) Math.pow(normalizedPressure, 2f);

        if (this.level().isClientSide && player != null) ClientEvents.shakeCamera(intensity, player);

        if (this.level().isClientSide) return;

        damageTimer += 0.05f;
        if (damageTimer >= damageInterval) {
            this.invulnerableTime = 0;
            DamageSource src = OWDamageSources.createWaterPressureDamage((ServerLevel) this.level());
            this.hurt(src, 4);
            this.invulnerableTime = 0;
            damageTimer = 0.0f;
        }

        if (this.tickCount % 100 == 0 || firstTimeToDeep) {
            Component message = Component.translatable("tooHighPressure")
                    .setStyle(Style.EMPTY.withColor(ChatFormatting.YELLOW));
            firstTimeToDeep = false;
        }
    }

    protected boolean isAtSurface() {
        BlockPos posAbove = this.blockPosition().above();
        return this.level().isEmptyBlock(posAbove) || !this.level().getFluidState(posAbove).isEmpty() == false;
    }


    public static class OWSwimMoveControl extends MoveControl {

        /**
         * Écart horizontal en dessous duquel la destination est jugée à l'aplomb, et son cap
         * inexploitable. Un tiers de bloc : en deçà, l'angle n'est plus que du bruit.
         */
        private static final double YAW_DEAD_ZONE = 0.1;

        /**
         * Hystérésis du cap : on ne se remet à virer qu'au-delà du seuil haut, et on ne s'arrête
         * qu'en deçà du seuil bas.
         *
         * <p>Avec un seuil unique, une destination proche de l'aplomb faisait osciller {@code
         * horizontalSq} d'un tick à l'autre autour de la valeur de garde : le cap était recalculé
         * une trame sur deux et la bête tressautait. Deux seuils distincts suppriment ce
         * battement — c'est la même raison qui fait qu'un thermostat n'a pas un seul point de
         * consigne.</p>
         */
        private static final double YAW_ENGAGE = 0.16;
        private static final double YAW_RELEASE = 0.04;

        /** Lissage du terme vertical : le tangage demandé par le chemin peut sauter d'un tick à l'autre. */
        private static final float PITCH_SMOOTHING = 0.25f;

        private final OWWaterEntity entity;

        private boolean yawEngaged = false;
        private float smoothedPitch = 0f;

        public OWSwimMoveControl(OWWaterEntity entity) {
            super(entity);
            this.entity = entity;
        }

        @Override
        public void tick() {
            // Sortie de l'eau en plein bond : le pilotage se tait.
            //
            // La navigation ne trace ses chemins que dans l'eau, si bien que la destination retenue
            // reste un point immergé pendant tout le vol. Hors de l'eau, la branche MOVE_TO
            // continuait pourtant d'orienter la bête vers ce point et de la pousser en avant : le
            // dash était constamment ramené vers la surface au lieu de décrire son arc. On laisse
            // donc la balistique faire son travail tant que le bond dure.
            if (this.entity.getControllingPassenger() instanceof Player
                    || (this.entity.isBreaching() && !this.entity.isInWater())) {
                this.entity.setXxa(0.0F);
                this.entity.setYya(0.0F);
                this.entity.setZza(0.0F);
                this.yawEngaged = false;
                return;
            }

            if (this.entity.isInWater()) {
                this.entity.setDeltaMovement(this.entity.getDeltaMovement().add(0.0D, 0.003D, 0.0D));
            }

            if (this.operation == Operation.MOVE_TO && this.entity.wildCruiseSpeed() > 0.0 && this.entity.isInWater() && this.entity.getNavigation().isDone()) {
                this.operation = Operation.WAIT;
            }

            if (this.operation == Operation.MOVE_TO) {
                double dx = this.wantedX - this.entity.getX();
                double dy = this.wantedY - this.entity.getY();
                double dz = this.wantedZ - this.entity.getZ();
                double distSq = dx * dx + dy * dy + dz * dz;

                if (distSq < 2.5E-7F) {
                    this.mob.setZza(0.0F);
                    return;
                }

                // Le cap n'est recalculé que si la destination a une direction horizontale DIGNE DE
                // CE NOM.
                //
                // C'est l'origine de la bête qui tourne sur elle-même sans fin. Le garde ci-dessus
                // ne teste que la distance totale, verticale comprise : une destination située à
                // l'aplomb — même dix blocs plus haut — le franchit sans peine alors que {@code dx}
                // et {@code dz} n'y valent plus que du bruit d'arrondi. L'{@code atan2} en tirait un
                // cap différent à chaque tick, et l'orque pivotait indéfiniment sur place au lieu
                // de monter. Sans direction horizontale exploitable, on garde simplement le cap
                // courant : la poussée verticale plus bas fait tout le travail.
                double horizontalSq = dx * dx + dz * dz;
                if (horizontalSq > YAW_ENGAGE) yawEngaged = true;
                else if (horizontalSq < YAW_RELEASE) yawEngaged = false;

                if (yawEngaged) {
                    // Virage confié à la bête, et non plus plafonné ici à dix degrés par tick.
                    //
                    // C'est ce contrôle qui conduit dès qu'un chemin existe, et il s'exécute APRÈS
                    // les goals : le cap qu'ils venaient de poser était réécrit dans la foulée avec
                    // cette allure fixe. Régler {@code getRotationSpeed()} sur l'espèce ne changeait
                    // donc rigoureusement rien tant qu'elle nageait vers quelque chose — le seul
                    // réglage qui comptait était celui-ci, en dur, et invisible depuis l'entité.
                    this.entity.turnTowards(new Vec3(dx, 0.0, dz));
                }

                float speed = (float) (this.speedModifier *
                        this.entity.getAttributeValue(Attributes.MOVEMENT_SPEED));

                if (this.entity.isInWater()) {
                    this.entity.setSpeed(speed * 0.02F);

                    // Pente réellement demandée par le chemin, et non l'assiette de la bête.
                    //
                    // Le terme vertical se déduisait du tangage de l'entité — or celui-ci est remis à
                    // zéro à chaque tick tant qu'elle est dans l'eau : le tangage VISIBLE est
                    // procédural (cf. leanPitch) et ne passe jamais par l'entité elle-même. La
                    // poussée verticale valait donc sin(0), c'est-à-dire rien du tout. La bête ne
                    // pouvait remonter que par la flottabilité de trois millièmes ajoutée plus haut,
                    // et n'atteignait jamais une cible restée en surface.
                    double horizontal = Math.sqrt(dx * dx + dz * dz);
                    float pitch = (float) Mth.atan2(dy, Math.max(horizontal, 1.0E-4));
                    smoothedPitch += (pitch - smoothedPitch) * PITCH_SMOOTHING;
                    this.entity.zza = Mth.cos(smoothedPitch) * speed;
                    this.entity.yya = Mth.sin(smoothedPitch) * speed;
                } else {
                    this.entity.setSpeed(speed * 0.1F);
                }
            } else {
                this.entity.setSpeed(0.0F);
                this.entity.setXxa(0.0F);
                this.entity.setYya(0.0F);
                this.entity.setZza(0.0F);
                this.yawEngaged = false;
                this.smoothedPitch = 0f;

                if (!this.entity.level().isClientSide()) {
                    float p = this.entity.getTargetPitch();
                    if (Math.abs(p) > 0.1f) this.entity.setTargetPitch(p * 0.88f);
                    else if (p != 0f) this.entity.setTargetPitch(0f);
                }
            }
        }
    }

    @Override
    public boolean checkSpawnObstruction(net.minecraft.world.level.LevelReader level) {
        return level.isUnobstructed(this);
    }

    public static boolean isOpenWaterSpawn(net.minecraft.world.level.ServerLevelAccessor level, BlockPos pos, int minDepth, int chunkOneIn, long salt) {
        net.minecraft.world.level.ChunkPos chunk = new net.minecraft.world.level.ChunkPos(pos);
        if (chunkOneIn > 1 && net.minecraft.world.level.levelgen.WorldgenRandom.seedSlimeChunk(chunk.x, chunk.z, level.getLevel().getSeed(), salt).nextInt(chunkOneIn) != 0) {
            return false;
        }
        for (int depth = 0; depth <= minDepth; depth++) {
            if (!level.getFluidState(pos.above(depth)).is(FluidTags.WATER)) return false;
        }
        return true;
    }
}
