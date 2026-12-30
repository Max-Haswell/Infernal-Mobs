package atomicstryker.infernalmobs.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ConfigClampTest {

    @Test
    void rarityIsAtLeastOne() {
        assertEquals(1, InfernalMobsCore.clampRarity(0));
        assertEquals(1, InfernalMobsCore.clampRarity(-5));
        assertEquals(15, InfernalMobsCore.clampRarity(15));
    }

    @Test
    void modifierCountIsNotNegative() {
        assertEquals(0, InfernalMobsCore.clampModifierCount(-3));
        assertEquals(0, InfernalMobsCore.clampModifierCount(0));
        assertEquals(5, InfernalMobsCore.clampModifierCount(5));
    }

    @Test
    void healthFactorMustBePositiveAndFinite() {
        assertEquals(1.0D, InfernalMobsCore.clampHealthFactor(1.0D), 0.0D);
        assertEquals(2.5D, InfernalMobsCore.clampHealthFactor(2.5D), 0.0D);
        assertEquals(1.0D, InfernalMobsCore.clampHealthFactor(0.0D), 0.0D);
        assertEquals(1.0D, InfernalMobsCore.clampHealthFactor(-2.0D), 0.0D);
        assertEquals(1.0D, InfernalMobsCore.clampHealthFactor(Double.NaN), 0.0D);
        assertEquals(1.0D, InfernalMobsCore.clampHealthFactor(Double.POSITIVE_INFINITY), 0.0D);
    }
}
