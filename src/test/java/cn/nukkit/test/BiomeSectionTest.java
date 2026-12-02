package cn.nukkit.test;

import cn.nukkit.block.Block;
import cn.nukkit.level.GlobalBlockPalette;
import cn.nukkit.level.format.leveldb.serializer.Data3dSerializer;
import cn.nukkit.level.format.leveldb.structure.LevelDBChunk;
import cn.nukkit.level.format.leveldb.structure.LevelDBChunkSection;
import cn.nukkit.level.util.BitArrayVersion;
import cn.nukkit.level.util.PalettedBlockStorage;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BiomeSectionTest {

    static final int SECTIONS = 24;
    static final int OFFSET = 4; // overworld: lowest section is y -64

    @BeforeAll
    static void initPalettes() {
        // chunk sections need the block palettes, init may only run once per JVM
        Block.init();
        if (GlobalBlockPalette.getCurrentBlockPalette().getLegacyToRuntimeIdMap().isEmpty()) {
            GlobalBlockPalette.init();
        }
    }

    @Test
    void storedBiomePalettesKeepTheirHeight() {
        LevelDBChunk chunk = overworldChunk();
        for (int section = -OFFSET; section < SECTIONS - OFFSET; section++) {
            chunk.setBiomeId(3, section * 16 + 5, 7, biomeFor(section));
        }

        ByteBuf buffer = Unpooled.buffer();
        Data3dSerializer.writeBiomePalettes(buffer, chunk, SECTIONS);
        PalettedBlockStorage[] palettes = Data3dSerializer.readBiomePalettes(buffer, SECTIONS);

        LevelDBChunk loaded = overworldChunk();
        loaded.setBiomes3d(palettes);
        for (int section = -OFFSET; section < SECTIONS - OFFSET; section++) {
            assertEquals(biomeFor(section), loaded.getBiomeId(3, section * 16 + 5, 7), "section " + section);
        }
    }

    @Test
    void lowestPaletteIsWrittenFirst() {
        LevelDBChunk chunk = overworldChunk();
        chunk.setBiomes3d(sectionPalettes());

        ByteBuf buffer = Unpooled.buffer();
        Data3dSerializer.writeBiomePalettes(buffer, chunk, SECTIONS);
        PalettedBlockStorage[] palettes = Data3dSerializer.readBiomePalettes(buffer, SECTIONS);

        for (int i = 0; i < SECTIONS; i++) {
            assertEquals(i + 1, palettes[i].getBlock(0, 0, 0), "palette " + i);
        }
    }

    static int biomeFor(int section) {
        return section + OFFSET + 1;
    }

    /**
     * @return one single-biome palette per section, biome id = index + 1
     */
    static PalettedBlockStorage[] sectionPalettes() {
        PalettedBlockStorage[] palettes = new PalettedBlockStorage[SECTIONS];
        for (int i = 0; i < SECTIONS; i++) {
            palettes[i] = PalettedBlockStorage.createWithDefaultState(BitArrayVersion.V0, i + 1);
        }
        return palettes;
    }

    /**
     * A chunk without provider uses the legacy dimension, the offset matches the overworld here.
     */
    static LevelDBChunk overworldChunk() {
        return new LevelDBChunk(null, new LevelDBChunkSection[0]) {
            @Override
            public int getSectionOffset() {
                return OFFSET;
            }
        };
    }
}
