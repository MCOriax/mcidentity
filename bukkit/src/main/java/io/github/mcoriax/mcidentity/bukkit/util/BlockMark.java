package io.github.mcoriax.mcidentity.bukkit.util;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * Remembers places in the world, so an EXP listener pays for each only once.
 *
 * <p>Every kind of mark is a list of positions in the persistent data of the
 * chunk. It survives a restart and leaves memory together with the chunk. Call
 * it on the thread that owns the block.</p>
 */
public enum BlockMark {

    /** An ore or a log that a player placed. It moves and goes with the block. */
    PLACED,
    /** A place that already paid for a placed block. */
    BUILT,
    /** A place that already paid for a redstone component. */
    REDSTONE,
    /** A place that already paid for a conduit. */
    CONDUIT,
    /** A place that already paid for a planted crop, until a grown crop is harvested there. */
    PLANTED,
    /** A place that already paid for a planted flower. */
    FLOWER,
    /** A flower pot that already paid. */
    POTTED,
    /** A log that already paid for its stripping. */
    STRIPPED,
    /** A pumpkin that already paid for its carving. */
    CARVED,
    /** A suspicious block that already paid. */
    BRUSHED,
    /** An end portal frame that already paid. */
    ENDER_EYE,
    /** A brewing stand whose first bottle was brewed and not collected. */
    BREWED_0,
    /** A brewing stand whose second bottle was brewed and not collected. */
    BREWED_1,
    /** A brewing stand whose third bottle was brewed and not collected. */
    BREWED_2;

    /** The most marks of one kind in one chunk. The oldest gives way. */
    static final int LIMIT = 4096;

    private final NamespacedKey key = new NamespacedKey("mcidentity", "mark_" + name().toLowerCase(Locale.ROOT));

    /**
     * Returns the mark of one bottle of a brewing stand.
     * @param slot The slot, from 0 to 2.
     * @return The mark.
     */
    public static BlockMark brewed(int slot) {
        return List.of(BREWED_0, BREWED_1, BREWED_2).get(slot);
    }

    /**
     * Checks a place.
     * @param block The block at the place.
     * @return True when the place carries this mark.
     */
    public boolean isOn(Block block) {
        return indexOf(read(block), position(block)) >= 0;
    }

    /**
     * Marks a place.
     * @param block The block at the place.
     */
    public void putOn(Block block) {
        int[] marks = read(block);
        if (indexOf(marks, position(block)) < 0) {
            write(block, with(marks, position(block)));
        }
    }

    /**
     * Takes the mark off a place.
     * @param block The block at the place.
     * @return True when the place carried it.
     */
    public boolean takeOff(Block block) {
        int[] marks = read(block);
        int index = indexOf(marks, position(block));
        if (index >= 0) {
            write(block, without(marks, index));
        }
        return index >= 0;
    }

    /**
     * Pays for a place that does not carry the mark, and marks it when that gave EXP.
     * @param block The block at the place.
     * @param award Awards the EXP and tells whether there was any.
     */
    public void payOnce(Block block, BooleanSupplier award) {
        if (!isOn(block) && award.getAsBoolean()) {
            putOn(block);
        }
    }

    /**
     * Moves the mark together with blocks that a piston moves by one.
     * @param blocks The blocks, where they are before the move.
     * @param direction The direction of the move.
     */
    public void move(List<Block> blocks, BlockFace direction) {
        // Take all off first: the next place of one block is the old place of another.
        blocks.stream().filter(this::takeOff).toList()
            .forEach(block -> putOn(block.getRelative(direction)));
    }

    private int[] read(Block block) {
        return block.getChunk().getPersistentDataContainer().getOrDefault(key, PersistentDataType.INTEGER_ARRAY, new int[0]);
    }

    private void write(Block block, int[] marks) {
        PersistentDataContainer data = block.getChunk().getPersistentDataContainer();
        if (marks.length == 0) {
            data.remove(key);
        } else {
            data.set(key, PersistentDataType.INTEGER_ARRAY, marks);
        }
    }

    private static int position(Block block) {
        return position(block.getX(), block.getY(), block.getZ());
    }

    /** Packs a place into one number that is unique inside its chunk. */
    static int position(int x, int y, int z) {
        return y << 8 | (z & 15) << 4 | x & 15;
    }

    static int[] with(int[] marks, int position) {
        int skipped = Math.max(0, marks.length + 1 - LIMIT);
        int[] result = Arrays.copyOfRange(marks, skipped, marks.length + 1);
        result[result.length - 1] = position;
        return result;
    }

    static int[] without(int[] marks, int index) {
        int[] result = Arrays.copyOf(marks, marks.length - 1);
        System.arraycopy(marks, index + 1, result, index, result.length - index);
        return result;
    }

    private static int indexOf(int[] marks, int position) {
        for (int i = 0; i < marks.length; i++) {
            if (marks[i] == position) {
                return i;
            }
        }
        return -1;
    }
}
