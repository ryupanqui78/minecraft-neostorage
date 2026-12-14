package com.ryu.minecraft.mod.neoforge.neostorage.helpers;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Maps a click on the front of a storage block to the slot drawn there. Coordinates are in pixels of the face, with the origin at the bottom left corner as
 * seen by the player.
 */
public class SlotCalculationHelper {
    
    public static final int NO_SLOT = -1;
    
    private static final double MIN_SIDE = 1.5;
    private static final double MAX_SIDE = 14.5;
    private static final double MIN_BOTTOM = 2.0;
    private static final double MAX_TOP = 14.5;
    private static final double LOWER_ROW_END = 8.0;
    private static final double UPPER_ROW_START = 8.5;
    private static final double LEFT_COLUMN_END = 7.5;
    private static final double RIGHT_COLUMN_START = 8.5;
    
    private static int getLevelSlot(int pLevelSlots, boolean upper, boolean lower, boolean left, boolean right) {
        return switch (pLevelSlots) {
        case 1 -> 0;
        case 2 -> SlotCalculationHelper.getLevelSlot2(upper, lower);
        case 3 -> SlotCalculationHelper.getLevelSlot3(upper, lower, left, right);
        case 4 -> SlotCalculationHelper.getLevelSlot4(upper, lower, left, right);
        default -> SlotCalculationHelper.NO_SLOT;
        };
    }
    
    private static int getLevelSlot2(boolean upper, boolean lower) {
        if (upper) {
            return 0;
        } else {
            return lower ? 1 : SlotCalculationHelper.NO_SLOT;
        }
    }
    
    private static int getLevelSlot3(boolean upper, boolean lower, boolean left, boolean right) {
        if (upper) {
            return 0;
        } else if (lower && left) {
            return 1;
        } else {
            return (lower && right) ? 2 : SlotCalculationHelper.NO_SLOT;
        }
    }
    
    private static int getLevelSlot4(boolean upper, boolean lower, boolean left, boolean right) {
        if ((upper || lower) && (left || right)) {
            return (upper ? 0 : 2) + (left ? 0 : 1);
        } else {
            return SlotCalculationHelper.NO_SLOT;
        }
    }
    
    /**
     * @return the index of the clicked slot, in the order the renderer draws them, or {@link #NO_SLOT}
     */
    public static int getSlotClicked(BlockHitResult pHitResult, int pLevelSlots, Direction pFacing) {
        final Vec3 local = pHitResult.getLocation().subtract(Vec3.atLowerCornerOf(pHitResult.getBlockPos()));
        final double u = 16 * switch (pFacing) {
        case NORTH -> 1 - local.x();
        case SOUTH -> local.x();
        case EAST -> 1 - local.z();
        default -> local.z();
        };
        final double v = 16 * local.y();
        
        if ((u <= SlotCalculationHelper.MIN_SIDE) || (u >= SlotCalculationHelper.MAX_SIDE)
                || (v <= SlotCalculationHelper.MIN_BOTTOM) || (v >= SlotCalculationHelper.MAX_TOP)) {
            return SlotCalculationHelper.NO_SLOT;
        }
        
        final boolean upper = v > SlotCalculationHelper.UPPER_ROW_START;
        final boolean lower = v < SlotCalculationHelper.LOWER_ROW_END;
        final boolean left = u < SlotCalculationHelper.LEFT_COLUMN_END;
        final boolean right = u > SlotCalculationHelper.RIGHT_COLUMN_START;
        
        return SlotCalculationHelper.getLevelSlot(pLevelSlots, upper, lower, left, right);
    }
    
    private SlotCalculationHelper() {
    }
    
}
