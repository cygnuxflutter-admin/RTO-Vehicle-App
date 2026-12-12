package com.vehicle.information.trending.rtoexam.rto.Task_utils;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Task_FestivalIconManagerTest {

    private static final String[] ALL_14_FESTIVALS = {
            Task_FestivalIconManager.FESTIVAL_DEFAULT,
            Task_FestivalIconManager.FESTIVAL_CHRISTMAS,
            Task_FestivalIconManager.FESTIVAL_NEWYEAR,
            Task_FestivalIconManager.FESTIVAL_UTTARAYAN,
            Task_FestivalIconManager.FESTIVAL_HOLI,
            Task_FestivalIconManager.FESTIVAL_REPUBLIC_DAY,
            Task_FestivalIconManager.FESTIVAL_INDEPENDENCE_DAY,
            Task_FestivalIconManager.FESTIVAL_MAHA_SHIVARATRI,
            Task_FestivalIconManager.FESTIVAL_RAKSHA_BANDHAN,
            Task_FestivalIconManager.FESTIVAL_KRISHNA_JANMASHTAMI,
            Task_FestivalIconManager.FESTIVAL_NAVRATRI,
            Task_FestivalIconManager.FESTIVAL_DUSSEHRA,
            Task_FestivalIconManager.FESTIVAL_DHANTERAS,
            Task_FestivalIconManager.FESTIVAL_KALI_CHAUDAS,
            Task_FestivalIconManager.FESTIVAL_DIWALI
    };

    @Test
    public void testAll14FestivalsResolveAndSwitchSingleAliasWithoutDuplicates() {
        assertEquals(15, Task_FestivalIconManager.getSupportedFestivalAliases().size());
        FakeComponentController controller = new FakeComponentController();

        // Initially only LauncherDefault is enabled
        assertEquals(1, controller.countEnabledAliases());
        assertTrue(controller.isAliasEnabled(Task_FestivalIconManager.ALIAS_DEFAULT));

        for (String festival : ALL_14_FESTIVALS) {
            String json = "{\"enabled\":true,\"festival\":\"" + festival
                    + "\",\"start_date\":\"2026-12-10\",\"end_date\":\"2026-12-20\"}";
            String resolved = Task_FestivalIconManager.resolveActiveFestival(json, "2026-12-15");
            assertEquals(festival, resolved);

            Task_FestivalIconManager.switchToFestival(resolved, controller);

            String expectedAlias = Task_FestivalIconManager.getAliasForFestival(festival);
            assertTrue("Expected enabled: " + expectedAlias, controller.isAliasEnabled(expectedAlias));
            assertEquals("Exactly 1 launcher icon must be enabled for " + festival, 1, controller.countEnabledAliases());
        }
    }

    @Test
    public void testDateBoundsAndAutomaticDefaultRestoration() {
        String christmasJson = "{\"enabled\":true,\"festival\":\"christmas\","
                + "\"start_date\":\"2026-12-20\",\"end_date\":\"2026-12-27\"}";

        // Before start_date -> default
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(christmasJson, "2026-12-19"));

        // On start_date (inclusive) -> christmas
        assertEquals(Task_FestivalIconManager.FESTIVAL_CHRISTMAS,
                Task_FestivalIconManager.resolveActiveFestival(christmasJson, "2026-12-20"));

        // On end_date (inclusive) -> christmas
        assertEquals(Task_FestivalIconManager.FESTIVAL_CHRISTMAS,
                Task_FestivalIconManager.resolveActiveFestival(christmasJson, "2026-12-27"));

        // After end_date -> expired, restores default
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(christmasJson, "2026-12-28"));

        // Simulate live switch to Christmas then expiration restoring Default
        FakeComponentController controller = new FakeComponentController();
        assertTrue(Task_FestivalIconManager.switchToFestival(Task_FestivalIconManager.FESTIVAL_CHRISTMAS, controller));
        assertTrue(controller.isAliasEnabled(Task_FestivalIconManager.getAliasForFestival("christmas")));
        assertEquals(1, controller.countEnabledAliases());

        // App restarts after Dec 27 -> expired -> restores default
        String afterExpiry = Task_FestivalIconManager.resolveActiveFestival(christmasJson, "2026-12-28");
        assertTrue(Task_FestivalIconManager.switchToFestival(afterExpiry, controller));
        assertTrue(controller.isAliasEnabled(Task_FestivalIconManager.ALIAS_DEFAULT));
        assertFalse(controller.isAliasEnabled(Task_FestivalIconManager.getAliasForFestival("christmas")));
        assertEquals(1, controller.countEnabledAliases());
    }

    @Test
    public void testDisabledInvalidAndUnavailableConfigsFallbackToDefault() {
        // enabled = false
        String disabled = "{\"enabled\":false,\"festival\":\"diwali\",\"start_date\":\"2026-12-01\",\"end_date\":\"2026-12-31\"}";
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(disabled, "2026-12-10"));

        // Null / empty (Firebase unavailable)
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(null, "2026-12-10"));
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival("", "2026-12-10"));

        // Malformed JSON
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival("{not_valid_json", "2026-12-10"));

        // Unknown festival name
        String unknown = "{\"enabled\":true,\"festival\":\"pongal\",\"start_date\":\"2026-12-01\",\"end_date\":\"2026-12-31\"}";
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(unknown, "2026-12-10"));

        // Invalid calendar date (Feb 30) & reversed range
        String badDate = "{\"enabled\":true,\"festival\":\"holi\",\"start_date\":\"2026-02-30\",\"end_date\":\"2026-03-05\"}";
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(badDate, "2026-03-01"));

        String reversed = "{\"enabled\":true,\"festival\":\"holi\",\"start_date\":\"2026-03-10\",\"end_date\":\"2026-03-05\"}";
        assertEquals(Task_FestivalIconManager.FESTIVAL_DEFAULT,
                Task_FestivalIconManager.resolveActiveFestival(reversed, "2026-03-07"));
    }

    @Test
    public void testIdempotentSwitchAndEnableBeforeDisableOrdering() {
        FakeComponentController controller = new FakeComponentController();

        // Repeated check for default icon makes 0 mutations
        assertFalse(Task_FestivalIconManager.switchToFestival(Task_FestivalIconManager.FESTIVAL_DEFAULT, controller));
        assertEquals(0, controller.mutationLog.size());

        // Switching to diwali enables LauncherDiwali BEFORE disabling LauncherDefault
        assertTrue(Task_FestivalIconManager.switchToFestival(Task_FestivalIconManager.FESTIVAL_DIWALI, controller));
        assertEquals(2, controller.mutationLog.size());
        assertEquals("ENABLE:" + Task_FestivalIconManager.getAliasForFestival("diwali"), controller.mutationLog.get(0));
        assertEquals("DISABLE:" + Task_FestivalIconManager.ALIAS_DEFAULT, controller.mutationLog.get(1));

        // Restart / re-fetch with same diwali config -> 0 mutations
        controller.mutationLog.clear();
        assertFalse(Task_FestivalIconManager.switchToFestival(Task_FestivalIconManager.FESTIVAL_DIWALI, controller));
        assertEquals(0, controller.mutationLog.size());
    }

    @Test
    public void testFull2027ScheduleJsonResolutionAndOverrides() {
        String cfg = Task_FestivalIconManager.DEFAULT_CONFIG_JSON;

        // Non-festival day (today Dec 10, 2026) -> default
        assertEquals("default", Task_FestivalIconManager.resolveActiveFestival(cfg, "2026-12-10"));

        // Every scheduled 2026-2027 festival resolves on its peak date
        assertEquals("christmas", Task_FestivalIconManager.resolveActiveFestival(cfg, "2026-12-25"));
        assertEquals("newyear", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-01-01"));
        assertEquals("uttarayan", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-01-14"));
        assertEquals("republic_day", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-01-26"));
        assertEquals("maha_shivaratri", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-03-06"));
        assertEquals("holi", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-03-22"));
        assertEquals("independence_day", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-08-15"));
        assertEquals("raksha_bandhan", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-08-17"));
        assertEquals("krishna_janmashtami", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-08-25"));
        assertEquals("navratri", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-10-03"));
        assertEquals("dussehra", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-10-09"));
        assertEquals("dhanteras", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-10-27"));
        assertEquals("kali_chaudas", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-10-28"));
        assertEquals("diwali", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-10-29"));
        assertEquals("christmas", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-12-25"));

        // Day right after Diwali window ends -> default
        assertEquals("default", Task_FestivalIconManager.resolveActiveFestival(cfg, "2027-11-03"));

        // Global enabled=false disables the whole schedule
        String globallyOff = cfg.replaceFirst("\"enabled\":true", "\"enabled\":false");
        assertEquals("default", Task_FestivalIconManager.resolveActiveFestival(globallyOff, "2027-10-29"));

        // Per-item enabled=false skips only that entry
        String itemOff = "{\"enabled\":true,\"festivals\":[{\"enabled\":false,\"festival\":\"diwali\",\"start_date\":\"2027-10-28\",\"end_date\":\"2027-11-02\"}]}";
        assertEquals("default", Task_FestivalIconManager.resolveActiveFestival(itemOff, "2027-10-29"));
    }

    @Test
    public void testDeferredBackgroundSwitchPreventsForegroundKill() {
        Task_FestivalIconManager.clearPendingForTests();
        FakeComponentController controller = new FakeComponentController();

        // Scheduling while in foreground does NOT mutate components immediately
        assertTrue(Task_FestivalIconManager.scheduleSwitchIfNeeded("christmas", controller));
        assertEquals("christmas", Task_FestivalIconManager.getPendingFestivalIdForTests());
        assertEquals(0, controller.mutationLog.size());
        assertTrue(controller.isAliasEnabled(Task_FestivalIconManager.ALIAS_DEFAULT));

        // If config reverts to default before ON_STOP, pending switch is cancelled
        assertFalse(Task_FestivalIconManager.scheduleSwitchIfNeeded("default", controller));
        assertEquals(null, Task_FestivalIconManager.getPendingFestivalIdForTests());
        assertFalse(Task_FestivalIconManager.applyPendingSwitch(controller));

        // Schedule Diwali and simulate ON_STOP (app backgrounded) -> switches cleanly
        assertTrue(Task_FestivalIconManager.scheduleSwitchIfNeeded("diwali", controller));
        assertTrue(Task_FestivalIconManager.applyPendingSwitch(controller));
        assertEquals(null, Task_FestivalIconManager.getPendingFestivalIdForTests());
        assertTrue(controller.isAliasEnabled(Task_FestivalIconManager.getAliasForFestival("diwali")));
        assertEquals(1, controller.countEnabledAliases());

        // Background trigger (app closed, isAppInForeground=false) restores default immediately!
        assertTrue(Task_FestivalIconManager.applyOrDeferSwitch("default", false, controller));
        assertTrue(controller.isAliasEnabled(Task_FestivalIconManager.ALIAS_DEFAULT));
        assertEquals(1, controller.countEnabledAliases());
    }

    @Test
    public void testComputeNextMidnightTriggerMillisTargets0001NextDay() {
        Calendar now = Calendar.getInstance();
        now.set(2026, Calendar.DECEMBER, 29, 23, 59, 45);
        now.set(Calendar.MILLISECOND, 500);

        long nextTrigger = Task_FestivalIconManager.computeNextMidnightTriggerMillis(now.getTimeInMillis());
        Calendar actual = Calendar.getInstance();
        actual.setTimeInMillis(nextTrigger);

        assertEquals(2026, actual.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, actual.get(Calendar.MONTH));
        assertEquals(30, actual.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, actual.get(Calendar.HOUR_OF_DAY));
        assertEquals(1, actual.get(Calendar.MINUTE));
        assertEquals(0, actual.get(Calendar.SECOND));
        assertEquals(0, actual.get(Calendar.MILLISECOND));
    }

    private static final class FakeComponentController implements Task_FestivalIconManager.ComponentController {
        private final Map<String, Boolean> states = new HashMap<>();
        final List<String> mutationLog = new ArrayList<>();

        FakeComponentController() {
            for (String alias : Task_FestivalIconManager.getSupportedFestivalAliases().values()) {
                states.put(alias, Task_FestivalIconManager.ALIAS_DEFAULT.equals(alias));
            }
        }

        @Override
        public boolean isAliasEnabled(String aliasName) {
            Boolean v = states.get(aliasName);
            return v != null && v;
        }

        @Override
        public void setAliasEnabled(String aliasName, boolean enabled) {
            states.put(aliasName, enabled);
            mutationLog.add((enabled ? "ENABLE:" : "DISABLE:") + aliasName);
        }

        int countEnabledAliases() {
            int count = 0;
            for (Boolean b : states.values()) {
                if (Boolean.TRUE.equals(b)) count++;
            }
            return count;
        }
    }
}
