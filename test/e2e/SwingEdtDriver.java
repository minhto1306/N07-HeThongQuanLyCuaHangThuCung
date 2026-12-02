package e2e;

import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.text.JTextComponent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Rectangle;
import java.awt.Window;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Non-intrusive Swing EDT driver (zero physical cursor/keyboard automation).
 * Drives components strictly on the Event Dispatch Thread and handles modal JDialogs/JOptionPanes
 * via a javax.swing.Timer watcher.
 */
public final class SwingEdtDriver {

    private SwingEdtDriver() {}

    public static void runOnEdt(E2EAssertions.ThrowingRunnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            try {
                action.run();
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
            return;
        }
        AtomicReference<Throwable> err = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    action.run();
                } catch (Throwable t) {
                    err.set(t);
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted waiting for EDT", e);
        } catch (InvocationTargetException e) {
            throw new RuntimeException("EDT invocation failed", e.getCause());
        }
        if (err.get() != null) {
            Throwable t = err.get();
            if (t instanceof RuntimeException re) throw re;
            if (t instanceof Error er) throw er;
            throw new RuntimeException(t);
        }
    }

    public static <T> T evalOnEdt(Callable<T> supplier) {
        if (SwingUtilities.isEventDispatchThread()) {
            try {
                return supplier.call();
            } catch (RuntimeException | Error e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> err = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    result.set(supplier.call());
                } catch (Throwable t) {
                    err.set(t);
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted waiting for EDT", e);
        } catch (InvocationTargetException e) {
            throw new RuntimeException("EDT eval failed", e.getCause());
        }
        if (err.get() != null) {
            Throwable t = err.get();
            if (t instanceof RuntimeException re) throw re;
            if (t instanceof Error er) throw er;
            throw new RuntimeException(t);
        }
        return result.get();
    }

    public static void flushEdt() {
        runOnEdt(() -> {
            // Drain pending EDT events
        });
    }

    public static boolean waitForCondition(BooleanSupplier condition, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (condition.getAsBoolean()) {
                return true;
            }
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return condition.getAsBoolean();
    }

    public static void forceDisposeOnClose(Window window) {
        if (window == null) return;
        runOnEdt(() -> {
            if (window instanceof JFrame frame) {
                frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            } else if (window instanceof JDialog dialog) {
                dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            }
        });
    }

    public static void cleanupWindows() {
        runOnEdt(() -> {
            Window[] windows = Window.getWindows();
            // Dispose dialogs first, then frames
            for (Window w : windows) {
                if (w instanceof JDialog && w.isDisplayable()) {
                    w.setVisible(false);
                    w.dispose();
                }
            }
            for (Window w : windows) {
                if (w != null && w.isDisplayable()) {
                    if (w instanceof JFrame f) {
                        f.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                    }
                    w.setVisible(false);
                    w.dispose();
                }
            }
        });
    }

    // ==================== COMPONENT TREE SEARCH ====================

    public static <T extends Component> List<T> findComponentsByType(Container root, Class<T> type) {
        List<T> out = new ArrayList<>();
        if (root == null || type == null) return out;
        collectByType(root, type, out);
        return out;
    }

    private static <T extends Component> void collectByType(Container parent, Class<T> type, List<T> out) {
        if (type.isInstance(parent)) {
            out.add(type.cast(parent));
        }
        for (Component c : parent.getComponents()) {
            if (type.isInstance(c) && c != parent) {
                out.add(type.cast(c));
            }
            if (c instanceof Container childContainer) {
                if (childContainer != parent) {
                    collectSubtree(childContainer, type, out);
                }
            }
        }
    }

    private static <T extends Component> void collectSubtree(Container container, Class<T> type, List<T> out) {
        for (Component c : container.getComponents()) {
            if (type.isInstance(c)) {
                out.add(type.cast(c));
            }
            if (c instanceof Container child) {
                collectSubtree(child, type, out);
            }
        }
    }

    public static JButton findButtonByText(Container root, String exactText) {
        String target = exactText == null ? "" : exactText.trim();
        for (JButton btn : findComponentsByType(root, JButton.class)) {
            String txt = btn.getText() == null ? "" : btn.getText().trim();
            if (txt.equalsIgnoreCase(target)) {
                return btn;
            }
        }
        return null;
    }

    public static JButton findButtonContaining(Container root, String substring) {
        String target = substring == null ? "" : substring.toLowerCase();
        for (JButton btn : findComponentsByType(root, JButton.class)) {
            String txt = btn.getText() == null ? "" : btn.getText().toLowerCase();
            if (txt.contains(target)) {
                return btn;
            }
        }
        return null;
    }

    public static JTextField findTextFieldByPlaceholderOrLabel(Container root, String hint) {
        if (root == null) {
            return null;
        }
        String needle = hint == null ? "" : hint.trim().toLowerCase(Locale.ROOT);
        List<JTextField> fields = findComponentsByType(root, JTextField.class);

        // Priority 1: field's own placeholderText, toolTipText, or name
        for (JTextField tf : fields) {
            Object ph = tf.getClientProperty("JTextField.placeholderText");
            if (ph != null && ph.toString().toLowerCase(Locale.ROOT).contains(needle)) {
                return tf;
            }
            String tip = tf.getToolTipText();
            if (tip != null && tip.toLowerCase(Locale.ROOT).contains(needle)) {
                return tf;
            }
            String name = tf.getName();
            if (name != null && name.toLowerCase(Locale.ROOT).contains(needle)) {
                return tf;
            }
        }

        // Priority 2: explicit JLabel.getLabelFor() == tf in subtree
        for (JLabel lbl : findComponentsByType(root, JLabel.class)) {
            if (labelMatches(lbl, needle) && lbl.getLabelFor() instanceof JTextField tf) {
                if (tf == root || SwingUtilities.isDescendingFrom(tf, root)) {
                    return tf;
                }
            }
        }

        // Priority 3: paired sibling JLabel in tf.getParent() (spatial when laid out, component-order otherwise)
        for (JTextField tf : fields) {
            Container parent = tf.getParent();
            if (parent != null && isPairedSiblingLabelMatch(parent, tf, needle)) {
                return tf;
            }
        }
        return null;
    }

    private static boolean labelMatches(JLabel lbl, String needle) {
        String txt = lbl.getText();
        return txt != null && txt.toLowerCase(Locale.ROOT).contains(needle);
    }

    private static boolean isPairedSiblingLabelMatch(Container parent, JTextField tf, String needle) {
        Component[] comps = parent.getComponents();
        if (hasLayoutBounds(comps, tf)) {
            for (Component c : comps) {
                if (c instanceof JLabel lbl && labelMatches(lbl, needle)) {
                    Component target = lbl.getLabelFor();
                    if (target != null && target != tf) {
                        continue;
                    }
                    JTextComponent paired = findSpatiallyPairedField(comps, lbl);
                    if (paired == tf) {
                        return true;
                    }
                }
            }
            return false;
        }

        int tfIdx = -1;
        int textCount = 0;
        int labelCount = 0;
        JLabel soleLabel = null;
        for (int i = 0; i < comps.length; i++) {
            Component c = comps[i];
            if (c == tf) {
                tfIdx = i;
            }
            if (c instanceof JTextComponent) {
                textCount++;
            } else if (c instanceof JLabel lbl) {
                labelCount++;
                soleLabel = lbl;
            }
        }

        if (tfIdx > 0) {
            for (int j = tfIdx - 1; j >= 0; j--) {
                Component prev = comps[j];
                if (prev instanceof JLabel lbl) {
                    if (lbl.getLabelFor() != null && lbl.getLabelFor() != tf) {
                        return false;
                    }
                    return labelMatches(lbl, needle);
                }
                if (isControlBoundary(prev)) {
                    break;
                }
            }
        }

        // Single-field + single-label parent fallback (e.g. BorderLayout with CENTER added before WEST/NORTH)
        if (textCount == 1 && labelCount == 1 && soleLabel != null) {
            Component target = soleLabel.getLabelFor();
            if ((target == null || target == tf) && labelMatches(soleLabel, needle)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isControlBoundary(Component c) {
        return c instanceof JTextComponent
                || c instanceof JComboBox<?>
                || c instanceof JSpinner
                || c instanceof AbstractButton
                || c instanceof JTable
                || c instanceof JList<?>;
    }

    private static boolean hasLayoutBounds(Component[] comps, JTextField tf) {
        if (tf.getWidth() <= 0 || tf.getHeight() <= 0) {
            return false;
        }
        for (Component c : comps) {
            if (c instanceof JLabel && c.getWidth() > 0 && c.getHeight() > 0) {
                return true;
            }
        }
        return false;
    }

    private static JTextComponent findSpatiallyPairedField(Component[] comps, JLabel lbl) {
        Rectangle lb = lbl.getBounds();
        int lblRight = lb.x + lb.width;
        int lblBottom = lb.y + lb.height;
        int lblCenterY = lb.y + lb.height / 2;

        JTextComponent bestField = null;
        long bestScore = Long.MAX_VALUE;
        for (Component c : comps) {
            if (!(c instanceof JTextComponent tc) || tc.getWidth() <= 0 || tc.getHeight() <= 0) {
                continue;
            }
            Rectangle fb = tc.getBounds();
            int fbRight = fb.x + fb.width;
            int fbBottom = fb.y + fb.height;
            int fbCenterY = fb.y + fb.height / 2;

            boolean vertOverlap = Math.min(lblBottom, fbBottom) > Math.max(lb.y, fb.y)
                    || Math.abs(lblCenterY - fbCenterY) <= Math.max(lb.height, fb.height) / 2;
            boolean leftOf = lblRight <= fb.x + 4 && vertOverlap;
            boolean horizOverlap = Math.min(lblRight, fbRight) > Math.max(lb.x, fb.x);
            boolean above = lblBottom <= fb.y + 4 && horizOverlap;

            if (leftOf) {
                long score = (long) Math.max(0, fb.x - lblRight) + 2L * Math.abs(lblCenterY - fbCenterY);
                if (score < bestScore) {
                    bestScore = score;
                    bestField = tc;
                }
            } else if (above) {
                long score = (long) Math.max(0, fb.y - lblBottom) + 2L * Math.abs(lb.x - fb.x);
                if (score < bestScore) {
                    bestScore = score;
                    bestField = tc;
                }
            }
        }
        return bestField;
    }

    public static JTable findTable(Container root) {
        List<JTable> tables = findComponentsByType(root, JTable.class);
        return tables.isEmpty() ? null : tables.get(0);
    }

    public static List<JTable> findTables(Container root) {
        return findComponentsByType(root, JTable.class);
    }

    public static JComboBox<?> findComboBox(Container root) {
        List<JComboBox<?>> combos = findComboBoxes(root);
        return combos.isEmpty() ? null : combos.get(0);
    }

    public static List<JComboBox<?>> findComboBoxes(Container root) {
        List<JComboBox<?>> out = new ArrayList<>();
        for (Component c : findComponentsByType(root, Component.class)) {
            if (c instanceof JComboBox<?> cb) {
                out.add(cb);
            }
        }
        return out;
    }

    public static JTabbedPane findTabbedPane(Container root) {
        List<JTabbedPane> tabs = findComponentsByType(root, JTabbedPane.class);
        return tabs.isEmpty() ? null : tabs.get(0);
    }

    public static JLabel findLabelContaining(Container root, String substring) {
        String needle = substring == null ? "" : substring.toLowerCase();
        for (JLabel lbl : findComponentsByType(root, JLabel.class)) {
            String text = lbl.getText();
            if (text != null && text.toLowerCase().contains(needle)) {
                return lbl;
            }
        }
        return null;
    }

    public static Window findShowingWindow(Predicate<Window> filter) {
        return evalOnEdt(() -> {
            for (Window w : Window.getWindows()) {
                if (w != null && w.isShowing() && filter.test(w)) {
                    return w;
                }
            }
            return null;
        });
    }

    // ==================== MODAL DIALOG WATCHER ====================

    public record ObservedModal(String title, String messageText, String clickedButton) {}

    public static final class ModalRule {
        private final Predicate<JDialog> matcher;
        private final Consumer<JDialog> handler;
        private final String actionLabel;

        public ModalRule(Predicate<JDialog> matcher, String actionLabel, Consumer<JDialog> handler) {
            this.matcher = matcher;
            this.actionLabel = actionLabel;
            this.handler = handler;
        }
    }

    public static final class ModalDialogWatcher implements AutoCloseable {
        private final Timer timer;
        private final List<ObservedModal> observed = Collections.synchronizedList(new ArrayList<>());
        private final Set<Integer> handledDialogIds = Collections.synchronizedSet(new HashSet<>());
        private final List<ModalRule> rules;
        private final List<String> defaultButtons;

        private ModalDialogWatcher(List<ModalRule> rules, List<String> defaultButtons) {
            this.rules = new ArrayList<>(rules);
            this.defaultButtons = new ArrayList<>(defaultButtons);
            this.timer = new Timer(40, e -> scanModalsOnEdt());
            this.timer.setRepeats(true);
            runOnEdt(this.timer::start);
        }

        private void scanModalsOnEdt() {
            for (Window w : Window.getWindows()) {
                if (!(w instanceof JDialog dlg)) continue;
                if (!dlg.isShowing()) continue;
                if (!dlg.isModal() && dlg.getModalityType() == Dialog.ModalityType.MODELESS) continue;

                int id = System.identityHashCode(dlg);
                if (handledDialogIds.contains(id)) continue;

                String title = dlg.getTitle() != null ? dlg.getTitle() : "";
                String msg = extractDialogMessageText(dlg);

                boolean matched = false;
                for (ModalRule rule : rules) {
                    if (rule.matcher.test(dlg)) {
                        handledDialogIds.add(id);
                        rule.handler.accept(dlg);
                        observed.add(new ObservedModal(title, msg, rule.actionLabel));
                        matched = true;
                        break;
                    }
                }
                if (!matched && !defaultButtons.isEmpty()) {
                    JButton btn = findMatchingButton(dlg, defaultButtons);
                    if (btn != null) {
                        handledDialogIds.add(id);
                        String label = btn.getText();
                        btn.doClick();
                        observed.add(new ObservedModal(title, msg, label));
                    }
                }
            }
        }

        public List<ObservedModal> getObservedModals() {
            synchronized (observed) {
                return new ArrayList<>(observed);
            }
        }

        @Override
        public void close() {
            runOnEdt(timer::stop);
        }
    }

    public static ModalDialogWatcher watchModals(String... defaultButtonOrder) {
        List<String> defaults = defaultButtonOrder == null || defaultButtonOrder.length == 0
                ? Arrays.asList("OK", "Có", "Yes", "Xác nhận", "Đóng", "Đóng (ESC)", "Hủy", "Hủy bỏ")
                : Arrays.asList(defaultButtonOrder);
        return new ModalDialogWatcher(Collections.emptyList(), defaults);
    }

    public static ModalDialogWatcher watchModals(List<ModalRule> rules, String... defaultButtonOrder) {
        List<String> defaults = defaultButtonOrder == null ? Collections.emptyList() : Arrays.asList(defaultButtonOrder);
        return new ModalDialogWatcher(rules, defaults);
    }

    public static ModalRule clickButtonOnTitle(String titleSubstring, String buttonText) {
        String tNeed = titleSubstring.toLowerCase();
        return new ModalRule(
                dlg -> dlg.getTitle() != null && dlg.getTitle().toLowerCase().contains(tNeed),
                buttonText,
                dlg -> {
                    JButton btn = findButtonByText(dlg, buttonText);
                    if (btn == null) btn = findButtonContaining(dlg, buttonText);
                    if (btn != null) btn.doClick();
                });
    }

    public static ModalRule fillInputAndConfirm(String titleOrMsgSubstring, String inputText, String confirmButtonText) {
        String need = titleOrMsgSubstring.toLowerCase();
        return new ModalRule(
                dlg -> {
                    String title = dlg.getTitle() != null ? dlg.getTitle().toLowerCase() : "";
                    String msg = extractDialogMessageText(dlg).toLowerCase();
                    return title.contains(need) || msg.contains(need);
                },
                "fill(" + inputText + ")+" + confirmButtonText,
                dlg -> {
                    List<JTextField> fields = findComponentsByType(dlg, JTextField.class);
                    if (!fields.isEmpty()) {
                        fields.get(0).setText(inputText);
                    }
                    JButton btn = findButtonByText(dlg, confirmButtonText);
                    if (btn == null) btn = findButtonContaining(dlg, confirmButtonText);
                    if (btn != null) btn.doClick();
                });
    }

    public static String extractDialogMessageText(Container root) {
        StringBuilder sb = new StringBuilder();
        for (JOptionPane op : findComponentsByType(root, JOptionPane.class)) {
            Object msg = op.getMessage();
            if (msg != null) {
                if (msg instanceof Component c) {
                    if (c instanceof Container cont) {
                        sb.append(collectTextComponents(cont)).append(" ");
                    }
                } else {
                    sb.append(Objects.toString(msg, "")).append(" ");
                }
            }
        }
        String extra = collectTextComponents(root);
        if (!extra.isEmpty()) {
            sb.append(extra);
        }
        return sb.toString().trim();
    }

    private static String collectTextComponents(Container root) {
        StringBuilder sb = new StringBuilder();
        for (JLabel lbl : findComponentsByType(root, JLabel.class)) {
            if (lbl.getText() != null && !lbl.getText().isBlank()) {
                sb.append(lbl.getText().trim()).append(" ");
            }
        }
        for (JTextArea ta : findComponentsByType(root, JTextArea.class)) {
            if (ta.getText() != null && !ta.getText().isBlank()) {
                sb.append(ta.getText().trim()).append(" ");
            }
        }
        for (JTextComponent tc : findComponentsByType(root, JTextComponent.class)) {
            if (!(tc instanceof JTextArea) && tc.getText() != null && !tc.getText().isBlank()) {
                sb.append(tc.getText().trim()).append(" ");
            }
        }
        return sb.toString().trim();
    }

    private static JButton findMatchingButton(Container root, List<String> candidates) {
        List<JButton> buttons = findComponentsByType(root, JButton.class);
        for (String cand : candidates) {
            for (JButton b : buttons) {
                if (!b.isShowing() || !b.isEnabled()) continue;
                String txt = b.getText() != null ? b.getText().trim() : "";
                if (txt.equalsIgnoreCase(cand)) {
                    return b;
                }
            }
        }
        for (String cand : candidates) {
            for (JButton b : buttons) {
                if (!b.isShowing() || !b.isEnabled()) continue;
                String txt = b.getText() != null ? b.getText().trim().toLowerCase() : "";
                if (txt.contains(cand.toLowerCase())) {
                    return b;
                }
            }
        }
        return null;
    }
}
