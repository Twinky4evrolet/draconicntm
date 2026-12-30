package com.draconicntm.addon.compat;

import com.hbm.extprop.HbmLivingProps;
import com.hbm.handler.radiation.RadiationSystemNT;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

/**
 * Thin wrapper around the NTM (hbm) APIs used by this addon. NTM is a hard dependency,
 * so the classes are always present when this class is loaded.
 */
public final class NtmCompat {
    private NtmCompat() {}

    /** NTM chunk radiation dose (RAD/s) at the given position (includes ambient). */
    public static double doseAt(ServerLevel level, BlockPos pos) {
        return RadiationSystemNT.doseAt(level, pos);
    }

    /** The player's buffered incoming radiation (RAD/s) as computed by NTM. */
    public static double playerRadBuffer(LivingEntity entity) {
        return HbmLivingProps.getRadBuf(entity);
    }
}
