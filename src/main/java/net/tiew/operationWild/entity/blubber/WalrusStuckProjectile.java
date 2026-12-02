package net.tiew.operationWild.entity.blubber;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public final class WalrusStuckProjectile {

    private static final StreamCodec<RegistryFriendlyByteBuf, EntityType<?>> TYPE_CODEC = ByteBufCodecs.registry(Registries.ENTITY_TYPE);

    private final EntityType<?> type;
    private final List<SynchedEntityData.DataValue<?>> data;
    private final boolean chest;
    private final Vector3f point;
    private final Vector3f direction;

    private @Nullable Entity display;
    private boolean broken = false;
    private int age = 0;

    public WalrusStuckProjectile(EntityType<?> type, List<SynchedEntityData.DataValue<?>> data, boolean chest, Vector3f point, Vector3f direction) {
        this.type = type;
        this.data = data;
        this.chest = chest;
        this.point = point;
        this.direction = direction;
    }

    public static WalrusStuckProjectile read(RegistryFriendlyByteBuf buf) {
        EntityType<?> type = TYPE_CODEC.decode(buf);
        int size = buf.readVarInt();
        List<SynchedEntityData.DataValue<?>> data = new ArrayList<>(size);
        for (int i = 0; i < size; i++) data.add(SynchedEntityData.DataValue.read(buf, buf.readUnsignedByte()));
        return new WalrusStuckProjectile(type, data, buf.readBoolean(), readVector(buf), readVector(buf));
    }

    public void write(RegistryFriendlyByteBuf buf) {
        TYPE_CODEC.encode(buf, type);
        buf.writeVarInt(data.size());
        for (SynchedEntityData.DataValue<?> value : data) value.write(buf);
        buf.writeBoolean(chest);
        writeVector(buf, point);
        writeVector(buf, direction);
    }

    private static Vector3f readVector(RegistryFriendlyByteBuf buf) {
        return new Vector3f(buf.readFloat(), buf.readFloat(), buf.readFloat());
    }

    private static void writeVector(RegistryFriendlyByteBuf buf, Vector3f vector) {
        buf.writeFloat(vector.x);
        buf.writeFloat(vector.y);
        buf.writeFloat(vector.z);
    }

    public EntityType<?> type() { return type; }

    public List<SynchedEntityData.DataValue<?>> data() { return data; }

    public boolean isOnChest() { return chest; }

    public Vector3f point() { return point; }

    public Vector3f direction() { return direction; }

    public @Nullable Entity display() { return display; }

    public void setDisplay(@Nullable Entity display) { this.display = display; }

    public boolean isBroken() { return broken; }

    public void markBroken() {
        this.broken = true;
        this.display = null;
    }

    public int age() { return age; }

    public void tick() { age++; }
}
