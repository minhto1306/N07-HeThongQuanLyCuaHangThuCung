package e2e;

import utils.UserSession;

import java.awt.Window;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure-Java 17 E2E test suite runner for N07 Pet Shop Mio.
 * Args: --tier=1|2|3|4|all  --suite=<name>  --no-reset
 */
public final class E2ERunner {

    private static final List<String> SUITE_CLASSES = List.of(
            "e2e.F1StaticAndSchemaE2ETest",
            "e2e.F2AuthRbacSeqE2ETest",
            "e2e.F3PosMultiUnitE2ETest",
            "e2e.F4PaymentsAndQrE2ETest",
            "e2e.F5ReturnsAndLoyaltyE2ETest",
            "e2e.F6WarehouseE2ETest",
            "e2e.F7CustomerPetSpaPassE2ETest",
            "e2e.F8PetHotelE2ETest",
            "e2e.F9ShiftAndReportE2ETest",
            "e2e.Tier3PairwiseE2ETest",
            "e2e.Tier4RealWorldAndSwingE2ETest"
    );

    private E2ERunner() {}

    public static void main(String[] args) {
        String tierFilter = "all";
        String suiteFilter = "";
        boolean noReset = false;

        for (String arg : args) {
            if (arg.startsWith("--tier=")) {
                tierFilter = arg.substring("--tier=".length()).trim();
            } else if (arg.startsWith("--suite=")) {
                suiteFilter = arg.substring("--suite=".length()).trim();
            } else if ("--no-reset".equalsIgnoreCase(arg)) {
                noReset = true;
            }
        }

        String normalizedTier = normalizeTier(tierFilter);
        String dbName = TestDbHarness.verifyTestDatabaseTarget();
        System.out.println("===================================================================");
        System.out.println("  N07 PET SHOP MIO — E2E TEST SUITE");
        System.out.println("  Target DB : " + dbName);
        System.out.println("  Tier      : " + normalizedTier + (suiteFilter.isEmpty() ? "" : " | Suite: " + suiteFilter));
        System.out.println("===================================================================");

        if (!noReset) {
            long t0 = System.currentTimeMillis();
            System.out.println("[HARNESS] Resetting " + dbName + " to clean DEMO_DATA baseline...");
            TestDbHarness.resetToBaselineSeed();
            System.out.println("[HARNESS] Baseline reset completed in " + (System.currentTimeMillis() - t0) + " ms.");
        } else {
            System.out.println("[HARNESS] --no-reset active; skipping baseline DB reset.");
        }

        List<E2EAssertions.TestCase> allCases = discoverAllCases();
        List<E2EAssertions.TestCase> selected = new ArrayList<>();
        for (E2EAssertions.TestCase tc : allCases) {
            if (!"ALL".equals(normalizedTier) && !tc.tier().equalsIgnoreCase(normalizedTier)) {
                continue;
            }
            if (!suiteFilter.isEmpty() && !matchesSuite(tc, suiteFilter)) {
                continue;
            }
            selected.add(tc);
        }

        if (selected.isEmpty()) {
            System.err.println("[ERROR] No E2E test cases matched filters (tier=" + tierFilter + ", suite=" + suiteFilter + ").");
            System.exit(1);
        }

        int passed = 0;
        int failed = 0;
        Map<String, int[]> byTier = new LinkedHashMap<>();
        Map<String, int[]> byFeature = new LinkedHashMap<>();

        for (E2EAssertions.TestCase tc : selected) {
            UserSession.clearSession();
            long start = System.currentTimeMillis();
            Throwable error = null;
            try {
                tc.action().run();
            } catch (Throwable t) {
                error = t;
            } finally {
                UserSession.clearSession();
                if (hasAnyDisplayableWindow()) {
                    SwingEdtDriver.cleanupWindows();
                }
            }
            long elapsed = System.currentTimeMillis() - start;

            byTier.computeIfAbsent(tc.tier(), k -> new int[2]);
            byFeature.computeIfAbsent(tc.feature(), k -> new int[2]);

            if (error == null) {
                passed++;
                byTier.get(tc.tier())[0]++;
                byFeature.get(tc.feature())[0]++;
                System.out.printf("[PASS] %-10s (%s/%s/%s) [%d ms]: %s%n",
                        tc.id(), tc.tier(), tc.feature(), tc.issueId(), elapsed, tc.description());
            } else {
                failed++;
                byTier.get(tc.tier())[1]++;
                byFeature.get(tc.feature())[1]++;
                String detail = error.getMessage() != null ? error.getMessage() : error.getClass().getSimpleName();
                System.out.printf("[FAIL] %-10s (%s/%s/%s) [%d ms]: %s — %s%n",
                        tc.id(), tc.tier(), tc.feature(), tc.issueId(), elapsed, detail, tc.description());
                if (!(error instanceof E2EAssertions.AssertionFailedError)) {
                    error.printStackTrace(System.out);
                }
            }
        }

        System.out.println();
        System.out.println("-------------------------------------------------------------------");
        System.out.println("  SUMMARY BY TIER:");
        for (Map.Entry<String, int[]> e : byTier.entrySet()) {
            int p = e.getValue()[0];
            int f = e.getValue()[1];
            System.out.printf("    %-10s : %d passed, %d failed (total %d)%n", e.getKey(), p, f, p + f);
        }
        System.out.println("  SUMMARY BY FEATURE:");
        for (Map.Entry<String, int[]> e : byFeature.entrySet()) {
            int p = e.getValue()[0];
            int f = e.getValue()[1];
            System.out.printf("    %-10s : %d passed, %d failed (total %d)%n", e.getKey(), p, f, p + f);
        }
        System.out.println("-------------------------------------------------------------------");
        System.out.printf("  TOTAL: %d/%d PASSED, %d FAILED%n", passed, passed + failed, failed);
        System.out.println("===================================================================");

        System.exit(failed == 0 ? 0 : 1);
    }

    @SuppressWarnings("unchecked")
    private static List<E2EAssertions.TestCase> discoverAllCases() {
        List<E2EAssertions.TestCase> all = new ArrayList<>();
        for (String clsName : SUITE_CLASSES) {
            try {
                Class<?> cls = Class.forName(clsName);
                Method m = cls.getMethod("getTests");
                Object res = m.invoke(null);
                if (res instanceof List<?> list) {
                    for (Object item : list) {
                        all.add((E2EAssertions.TestCase) item);
                    }
                }
            } catch (ClassNotFoundException notYetImplemented) {
                // Optional M2/M3 suite not present yet
            } catch (Exception e) {
                throw new IllegalStateException("Failed to load test suite " + clsName + ": " + e.getMessage(), e);
            }
        }
        return all;
    }

    private static String normalizeTier(String raw) {
        if (raw == null || raw.isEmpty() || "all".equalsIgnoreCase(raw)) return "ALL";
        String u = raw.trim().toUpperCase(Locale.ROOT);
        if ("1".equals(u) || "T1".equals(u) || "TIER1".equals(u)) return "Tier1";
        if ("2".equals(u) || "T2".equals(u) || "TIER2".equals(u)) return "Tier2";
        if ("3".equals(u) || "T3".equals(u) || "TIER3".equals(u)) return "Tier3";
        if ("4".equals(u) || "T4".equals(u) || "TIER4".equals(u)) return "Tier4";
        return raw;
    }

    private static boolean matchesSuite(E2EAssertions.TestCase tc, String suiteFilter) {
        String[] parts = suiteFilter.split(",");
        for (String p : parts) {
            String token = p.trim();
            if (token.isEmpty()) continue;
            if (tc.feature().equalsIgnoreCase(token)
                    || tc.tier().equalsIgnoreCase(token)
                    || tc.id().toUpperCase(Locale.ROOT).startsWith(token.toUpperCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyDisplayableWindow() {
        for (Window w : Window.getWindows()) {
            if (w != null && w.isDisplayable()) {
                return true;
            }
        }
        return false;
    }
}
