package com.example.guideskint;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

/** Невидимое сиденье (как лодка или вагонетка, но без самой лодки). Исчезает, когда игрок встал. */
public class SeatEntity extends Entity {
    private static final double SIT_DEPTH = 0.58D;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > 2 && getPassengers().isEmpty()) {
            discard();
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        // ноги игрока оказываются на ~0.58 ниже сиденья: он сидит прямо на земле.
        // Если сидит слишком низко/высоко, меняй SIT_DEPTH (больше = ниже).
        return -SIT_DEPTH + 0.35D;
    }
}
