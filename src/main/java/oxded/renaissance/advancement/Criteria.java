package oxded.renaissance.advancement;

import net.minecraft.advancements.CriteriaTriggers;
import oxded.renaissance.Renaissance;

public final class Criteria {
    public static void initialize() {

    }

    public static final LimboCriterion LIMBO = CriteriaTriggers.register(Renaissance.MOD_ID+":enter_limbo", new LimboCriterion());
}
