package cn.nukkit.test;

import cn.nukkit.potion.Effect;
import cn.nukkit.potion.Potion;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TurtleMasterPotionTest {

    @BeforeAll
    static void initPotions() {
        Effect.init();
        Potion.init();
    }

    @Test
    void onlyTheExtendedPotionLastsFortySeconds() {
        assertDuration(Potion.TURTLE_MASTER, 400);
        assertDuration(Potion.TURTLE_MASTER_LONG, 800);
        assertDuration(Potion.TURTLE_MASTER_II, 400);
    }

    private static void assertDuration(int type, int ticks) {
        Effect[] effects = Potion.getPotion(type).getEffects();
        assertEquals(2, effects.length);
        for (Effect effect : effects) {
            assertEquals(ticks, effect.getDuration());
        }
    }
}
