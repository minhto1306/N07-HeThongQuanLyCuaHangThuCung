package e2e;

import java.util.Objects;

/**
 * Pure-Java 17 assertion and test-case primitives for the E2E suite.
 * Zero external test framework dependencies.
 */
public final class E2EAssertions {

    private E2EAssertions() {}

    public static final class AssertionFailedError extends AssertionError {
        private static final long serialVersionUID = 1L;

        public AssertionFailedError(String message) {
            super(message);
        }

        public AssertionFailedError(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Throwable;
    }

    public record TestCase(
            String id,
            String tier,
            String feature,
            String issueId,
            String description,
            ThrowingRunnable action
    ) {}

    public static void fail(String message) {
        throw new AssertionFailedError(message);
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionFailedError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionFailedError(message);
        }
    }

    public static void assertNotNull(Object obj, String message) {
        if (obj == null) {
            throw new AssertionFailedError(message + " (was null)");
        }
    }

    public static void assertNull(Object obj, String message) {
        if (obj != null) {
            throw new AssertionFailedError(message + " (expected null, got: " + obj + ")");
        }
    }

    public static void assertEquals(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionFailedError(message + " [expected=" + expected + ", actual=" + actual + "]");
        }
    }

    public static void assertEquals(long expected, long actual, String message) {
        if (expected != actual) {
            throw new AssertionFailedError(message + " [expected=" + expected + ", actual=" + actual + "]");
        }
    }

    public static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionFailedError(message + " [expected=" + expected + ", actual=" + actual + "]");
        }
    }

    public static void assertContains(String haystack, String needle, String message) {
        if (haystack == null || !haystack.contains(needle)) {
            throw new AssertionFailedError(message + " (missing '" + needle + "')");
        }
    }

    public static void assertNotContains(String haystack, String needle, String message) {
        if (haystack != null && haystack.contains(needle)) {
            throw new AssertionFailedError(message + " (unexpectedly contained '" + needle + "')");
        }
    }

    public static <T extends Throwable> T assertThrows(
            Class<T> expectedType, ThrowingRunnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return expectedType.cast(t);
            }
            throw new AssertionFailedError(
                    message + " (expected " + expectedType.getSimpleName()
                            + ", threw " + t.getClass().getSimpleName() + ": " + t.getMessage() + ")",
                    t);
        }
        throw new AssertionFailedError(
                message + " (expected " + expectedType.getSimpleName() + " to be thrown, but nothing was thrown)");
    }
}
