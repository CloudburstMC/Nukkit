package cn.nukkit.test;

import cn.nukkit.item.Item;
import cn.nukkit.item.ItemFirework;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.utils.DyeColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemFireworkTest {

    @Test
    void clearingExplosionsSurvivesCloning() {
        ItemFirework rocket = new ItemFirework();
        rocket.clearExplosions();

        assertEquals(0, explosions(rocket.clone()).size());
    }

    @Test
    void addedExplosionIsStoredAlongsideExistingOnes() {
        ItemFirework rocket = new ItemFirework();
        int originalSize = explosions(rocket).size();
        rocket.addExplosion(new ItemFirework.FireworkExplosion().addColor(DyeColor.RED));

        ListTag<CompoundTag> saved = explosions(rocket.clone());
        assertEquals(originalSize + 1, saved.size());
        assertArrayEquals(new byte[]{(byte) DyeColor.RED.getDyeData()}, saved.get(originalSize).getByteArray("FireworkColor"));
    }

    @Test
    void addsExplosionAfterRemovingItemData() {
        ItemFirework rocket = new ItemFirework();
        rocket.clearNamedTag();
        rocket.clearExplosions();
        rocket.addExplosion(new ItemFirework.FireworkExplosion().addColor(DyeColor.RED));

        assertEquals(1, explosions(rocket.clone()).size());
    }

    @Test
    void addsFirstExplosionToFlightOnlyRocket() {
        ItemFirework rocket = new ItemFirework();
        rocket.setNamedTag(new CompoundTag().putCompound("Fireworks", new CompoundTag().putByte("Flight", 3)));
        rocket.addExplosion(new ItemFirework.FireworkExplosion().addColor(DyeColor.BLUE));

        Item saved = rocket.clone();
        assertEquals(1, explosions(saved).size());
        assertEquals(3, saved.getNamedTag().getCompound("Fireworks").getByte("Flight"));
    }

    private static ListTag<CompoundTag> explosions(Item item) {
        return item.getNamedTag().getCompound("Fireworks").getList("Explosions", CompoundTag.class);
    }
}
