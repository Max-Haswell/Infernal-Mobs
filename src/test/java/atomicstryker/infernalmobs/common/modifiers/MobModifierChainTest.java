package atomicstryker.infernalmobs.common.modifiers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import org.junit.jupiter.api.Test;

class MobModifierChainTest {

    private static class RecordingModifier extends MobModifier {

        private int hurtCalls;
        private int deathCalls;

        RecordingModifier() {
            super("Recording", null);
        }

        @Override
        public float onHurt(EntityLivingBase mob, DamageSource source, float amount) {
            hurtCalls++;
            return amount * 2F;
        }

        @Override
        public boolean onDeath() {
            deathCalls++;
            return true;
        }
    }

    @Test
    void chokePropagatesHurtToNextModifierInChain() {
        RecordingModifier recording = new RecordingModifier();
        MobModifier choke = new MM_Choke(recording);

        float result = choke.onHurt(null, new DamageSource("test"), 5F);

        assertEquals(10F, result, 0.0F);
        assertEquals(1, recording.hurtCalls);
    }

    @Test
    void chokePropagatesDeathToNextModifierInChain() {
        RecordingModifier recording = new RecordingModifier();
        MobModifier choke = new MM_Choke(recording);

        assertTrue(choke.onDeath());
        assertEquals(1, recording.deathCalls);
    }

    @Test
    void bansAreFoundAnywhereInChain() {
        MobModifier chain = new MM_Fiery(new MM_Webber(null));

        assertTrue(chain.bansModifier(MM_Gravity.class));
        assertTrue(chain.bansModifier(MM_Blastoff.class));
        assertFalse(chain.bansModifier(MM_Fiery.class));
        assertTrue(new MM_Gravity(null).bansModifier(MM_Webber.class));
        assertTrue(new MM_Blastoff(null).bansModifier(MM_Webber.class));
    }

    @Test
    void chainMembershipChecks() {
        MobModifier chain = new MM_Fiery(new MM_Webber(null));

        assertTrue(chain.containsModifierClass(MM_Webber.class));
        assertTrue(chain.containsModifierClass(MM_Fiery.class));
        assertFalse(chain.containsModifierClass(MM_Gravity.class));
    }

    @Test
    void equalsAndHashCodeAgree() {
        MobModifier first = new MM_Webber(null);
        MobModifier second = new MM_Webber(null);

        assertTrue(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(new MM_Gravity(null)));
    }
}
