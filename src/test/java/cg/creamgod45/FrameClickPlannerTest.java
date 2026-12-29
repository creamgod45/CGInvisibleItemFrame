package cg.creamgod45;

import cg.creamgod45.FrameClickPlanner.Click;
import cg.creamgod45.FrameClickPlanner.Plan;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FrameClickPlannerTest {

    @Test
    void protectedBlockBehindBlocksEverything() {
        assertEquals(new Plan(true, false, false), FrameClickPlanner.plan(new Click(true, true, true, false, true)));
    }

    @Test
    void sneakWithItemTogglesVisibilityWithoutRotating() {
        assertEquals(new Plan(true, true, false), FrameClickPlanner.plan(new Click(false, true, true, true, false)));
        assertEquals(new Plan(true, true, false), FrameClickPlanner.plan(new Click(false, true, true, false, true)));
    }

    @Test
    void sneakOnEmptyFrameDoesNotToggle() {
        assertEquals(Plan.VANILLA, FrameClickPlanner.plan(new Click(false, true, false, true, false)));
    }

    @Test
    void visibleFrameIsVanilla() {
        assertEquals(Plan.VANILLA, FrameClickPlanner.plan(new Click(false, false, true, true, true)));
    }

    @Test
    void invisibleFrameOpensContainerAndDoesNotRotate() {
        assertEquals(new Plan(true, false, true), FrameClickPlanner.plan(new Click(false, false, true, false, true)));
        assertEquals(new Plan(true, false, false), FrameClickPlanner.plan(new Click(false, false, true, false, false)));
    }

    @Test
    void emptyInvisibleFrameStillAcceptsItems() {
        assertEquals(new Plan(false, false, true), FrameClickPlanner.plan(new Click(false, false, false, false, true)));
    }
}
