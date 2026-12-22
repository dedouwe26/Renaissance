package oxded.renaissance.advancement;

import net.minecraft.advancements.CriteriaTriggers;
import oxded.renaissance.Renaissance;

public final class Criteria {
    public static void initialize() {

    }

    public static final LifeCriterion LIFE = CriteriaTriggers.register(Renaissance.MOD_ID+":life", new LifeCriterion());
}
