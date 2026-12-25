package io.github.mcoriax.mcidentity.bukkit.util;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The marks of one chunk, over persistent data that is kept in a map. */
class BlockMarkTest {

    private final Map<Object, int[]> saved = new HashMap<>();
    private final Chunk chunk = mock(Chunk.class);

    BlockMarkTest() {
        PersistentDataContainer data = mock(PersistentDataContainer.class);
        when(chunk.getPersistentDataContainer()).thenReturn(data);
        when(data.getOrDefault(any(), any(), any())).thenAnswer(call -> saved.getOrDefault(call.getArgument(0), call.getArgument(2)));
        doAnswer(call -> saved.put(call.getArgument(0), call.getArgument(2))).when(data).set(any(), any(), any());
        doAnswer(call -> saved.remove(call.getArgument(0))).when(data).remove(any());
    }

    private Block block(int x) {
        Block block = mock(Block.class);
        when(block.getX()).thenReturn(x);
        when(block.getY()).thenReturn(-60);
        when(block.getZ()).thenReturn(-1);
        when(block.getChunk()).thenReturn(chunk);
        return block;
    }

    @Test
    void everyPlaceOfAChunkHasItsOwnNumber() {
        Set<Integer> positions = new HashSet<>();
        for (int y = -64; y < 320; y += 383) {
            for (int x = -16; x < 0; x++) {
                for (int z = 32; z < 48; z++) {
                    positions.add(BlockMark.position(x, y, z));
                }
            }
        }
        assertEquals(2 * 16 * 16, positions.size());
    }

    @Test
    void theOldestMarkGivesWay() {
        int[] full = new int[BlockMark.LIMIT];
        full[0] = 7;
        int[] next = BlockMark.with(full, 9);
        assertEquals(BlockMark.LIMIT, next.length);
        assertEquals(0, next[0]);
        assertEquals(9, next[next.length - 1]);
        assertArrayEquals(new int[]{1, 3}, BlockMark.without(new int[]{1, 2, 3}, 1));
    }

    @Test
    void aPlacePaysOnceAndOnlyAPaidPlaceIsMarked() {
        BlockMark.BUILT.payOnce(block(1), () -> false);
        assertFalse(BlockMark.BUILT.isOn(block(1)));
        BlockMark.BUILT.payOnce(block(1), () -> true);
        BlockMark.BUILT.payOnce(block(1), () -> fail("paid twice"));
        assertFalse(BlockMark.PLACED.isOn(block(1)));
        assertTrue(BlockMark.BUILT.takeOff(block(1)));
        assertFalse(BlockMark.BUILT.takeOff(block(1)));
        assertTrue(saved.isEmpty());
    }

    @Test
    void aPistonMovesTheMarksOfARow() {
        List<Block> row = List.of(block(1), block(2), block(3));
        for (int i = 0; i < row.size(); i++) {
            Block next = block(i + 2);
            when(row.get(i).getRelative(BlockFace.EAST)).thenReturn(next);
        }
        BlockMark.PLACED.putOn(row.get(0));
        BlockMark.PLACED.putOn(row.get(1));

        BlockMark.PLACED.move(row, BlockFace.EAST);

        assertFalse(BlockMark.PLACED.isOn(block(1)));
        assertTrue(BlockMark.PLACED.isOn(block(2)));
        assertTrue(BlockMark.PLACED.isOn(block(3)));
        assertFalse(BlockMark.PLACED.isOn(block(4)));
    }
}
