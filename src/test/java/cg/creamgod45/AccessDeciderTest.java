package cg.creamgod45;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static cg.creamgod45.AccessDecider.Decision.*;
import static cg.creamgod45.AccessDecider.PlotStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AccessDeciderTest {

    private static AccessDecider.Settings settings(boolean plots, boolean fastDeny) {
        return new AccessDecider.Settings(Set.of("off"), plots, Set.of("plotworld"), fastDeny, Set.of("world", "spawn"));
    }

    private static AccessDecider.Actor player(String world) {
        return new AccessDecider.Actor(world, false, true);
    }

    @Test
    void disabledWorldIsIgnoredEvenForAdmins() {
        assertEquals(IGNORE, AccessDecider.decide(settings(true, true), new AccessDecider.Actor("off", true, true), () -> OWNER));
    }

    @Test
    void fastDenyBlocksListedWorldOnce() {
        assertEquals(DENY_WORLD, AccessDecider.decide(settings(false, true), player("world"), () -> OWNER));
        assertEquals(DENY_WORLD, AccessDecider.decide(settings(false, true), player("spawn"), () -> OWNER));
    }

    @Test
    void fastDenyAllowsOtherWorldsWithUsePermission() {
        // 舊版這裡會對清單裡每個「不是目前世界」的項目各執行一次，兩個世界就切換兩次
        assertEquals(ALLOW, AccessDecider.decide(settings(false, true), player("wild"), () -> OWNER));
    }

    @Test
    void adminBypassesFastDeny() {
        assertEquals(ALLOW, AccessDecider.decide(settings(false, true), new AccessDecider.Actor("world", true, false), () -> OWNER));
    }

    @Test
    void fastDenyOffMeansListedWorldIsAllowed() {
        assertEquals(ALLOW, AccessDecider.decide(settings(false, false), player("world"), () -> OWNER));
    }

    @Test
    void noUsePermissionIsDenied() {
        assertEquals(DENY_PERMISSION, AccessDecider.decide(settings(false, false), new AccessDecider.Actor("wild", false, false), () -> OWNER));
    }

    @Test
    void plotRules() {
        AccessDecider.Settings s = settings(true, false);
        assertEquals(DENY_ROAD, AccessDecider.decide(s, player("plotworld"), () -> ROAD));
        assertEquals(ALLOW, AccessDecider.decide(s, new AccessDecider.Actor("plotworld", true, false), () -> ROAD));
        assertEquals(ALLOW, AccessDecider.decide(s, player("plotworld"), () -> OWNER));
        assertEquals(ALLOW, AccessDecider.decide(s, player("plotworld"), () -> TRUSTED));
        assertEquals(DENY_PERMISSION, AccessDecider.decide(s, new AccessDecider.Actor("plotworld", false, false), () -> OWNER));
        assertEquals(DENY_PLOT, AccessDecider.decide(s, player("plotworld"), () -> STRANGER));
        assertEquals(ALLOW, AccessDecider.decide(s, new AccessDecider.Actor("plotworld", true, false), () -> STRANGER));
    }

    @Test
    void outsidePlotAreaFallsBackToNormalRules() {
        assertEquals(ALLOW, AccessDecider.decide(settings(true, false), player("plotworld"), () -> OUTSIDE_PLOT_AREA));
        assertEquals(ALLOW, AccessDecider.decide(settings(true, false), player("plotworld"), () -> null));
    }

    @Test
    void plotLookupOnlyRunsInPlotWorldsWithPlotSquared() {
        AtomicInteger calls = new AtomicInteger();
        AccessDecider.decide(settings(true, false), player("wild"), () -> { calls.incrementAndGet(); return OWNER; });
        AccessDecider.decide(settings(false, false), player("plotworld"), () -> { calls.incrementAndGet(); return OWNER; });
        assertEquals(0, calls.get());
        AccessDecider.decide(settings(true, false), player("plotworld"), () -> { calls.incrementAndGet(); return OWNER; });
        assertEquals(1, calls.get());
    }
}
