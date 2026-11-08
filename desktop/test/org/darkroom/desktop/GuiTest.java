/* Darkroom - GPL-2.0-or-later. */
package org.darkroom.desktop;

import java.awt.Component;
import java.awt.Container;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;
import javax.imageio.ImageIO;
import javax.swing.*;
import org.darkroom.FilmStock;

public class GuiTest {
    private static Object field(Object o, String name) throws Exception {
        Field f = o.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(o);
    }
    private static JButton button(Container c, String name) {
        for (Component component : c.getComponents()) {
            if (component instanceof JButton && ((JButton) component).getText().equals(name)) return (JButton) component;
            if (component instanceof Container) {
                JButton result = button((Container) component, name);
                if (result != null) return result;
            }
        }
        return null;
    }
    private static void collectSliders(Container c, List<JSlider> sliders) {
        for (Component component : c.getComponents()) {
            if (component instanceof JSlider) sliders.add((JSlider) component);
            if (component instanceof Container) collectSliders((Container) component, sliders);
        }
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("darkroom-gui-test-");
        Preferences preferences = Preferences.userRoot().node("darkroom-test-" + java.util.UUID.randomUUID());
        try {
            Path photo = dir.resolve("photo.jpg");
            ImageIO.write(new BufferedImage(100, 80, BufferedImage.TYPE_INT_RGB), "jpeg", photo.toFile());
            final Object[] app = new Object[1];
            SwingUtilities.invokeAndWait(() -> {
                try {
                    DarkroomDesktop frame = new DarkroomDesktop(preferences);
                    if (frame.getIconImages().size() != 7) throw new AssertionError("application window icon sizes missing");
                    if (frame.getIconImages().get(0).getWidth(null) != 16
                            || frame.getIconImages().get(6).getWidth(null) != 256)
                        throw new AssertionError("application window icon dimensions");
                    app[0] = frame;
                    Method add = frame.getClass().getDeclaredMethod("addFiles", java.util.List.class);
                    add.setAccessible(true);
                    add.invoke(frame, Arrays.asList(photo.toFile()));
                    JTable table = (JTable) field(frame, "table");
                    if (table.getRowCount() != 1) throw new AssertionError("photo not queued");
                    JComboBox<?> combo = (JComboBox<?>) field(frame, "batchFilm");
                    for (String id : new String[] {"hp5plus400", "ultramax400"}) {
                        boolean found = false;
                        for (int i = 0; i < combo.getItemCount(); i++) {
                            FilmStock stock = (FilmStock) combo.getItemAt(i);
                            if (!stock.id.equals(id)) continue;
                            combo.setSelectedIndex(i);
                            button(frame, "Apply to all").doClick();
                            if (table.getValueAt(0, 1) != stock) throw new AssertionError("film not applied: " + id);
                            found = true;
                            break;
                        }
                        if (!found) throw new AssertionError("film missing from picker: " + id);
                    }
                    combo.setSelectedIndex(1);
                    button(frame, "Apply to all").doClick();
                    if (table.getValueAt(0, 1) != combo.getSelectedItem()) throw new AssertionError("batch film not applied");
                    combo.setSelectedIndex(0);
                    table.setValueAt(combo.getSelectedItem(), 0, 1);
                    if (table.getValueAt(0, 1) != combo.getSelectedItem()) throw new AssertionError("per-photo film not applied");
                    ((JTextField) field(frame, "output")).setText(dir.toString());
                    frame.setVisible(true);
                    table.setRowSelectionInterval(0, 0);
                    Timer timer = new Timer(300, event -> {
                        for (Window window : Window.getWindows()) {
                            if (!(window instanceof JDialog) || !window.isShowing()) continue;
                            List<JSlider> sliders = new ArrayList<>();
                            collectSliders((Container) window, sliders);
                            if (sliders.size() != 8) throw new AssertionError("expected eight settings sliders");
                            sliders.get(5).setValue(0);
                            JButton ok = button((Container) window, "OK");
                            if (ok == null) throw new AssertionError("settings confirmation missing");
                            ok.doClick();
                            ((Timer) event.getSource()).stop();
                            return;
                        }
                    });
                    timer.start();
                    button(frame, "Film settings").doClick();
                    if (!"Custom".equals(table.getValueAt(0, 2))) throw new AssertionError("slider setting not applied");
                    FilmStock selectedFilm = (FilmStock) combo.getSelectedItem();
                    FilmStock rowFilm = (FilmStock) table.getValueAt(0, 1);
                    Field filmsField = frame.getClass().getDeclaredField("films");
                    filmsField.setAccessible(true);
                    filmsField.set(frame, Profiles.load(null));
                    Method refresh = frame.getClass().getDeclaredMethod("updateFilms");
                    refresh.setAccessible(true);
                    refresh.invoke(frame);
                    if (!((FilmStock) combo.getSelectedItem()).id.equals(selectedFilm.id))
                        throw new AssertionError("batch film selection not preserved");
                    if (!((FilmStock) table.getValueAt(0, 1)).id.equals(rowFilm.id)
                            || !"Custom".equals(table.getValueAt(0, 2)))
                        throw new AssertionError("photo film or settings not preserved");
                    JComboBox<?> editor = (JComboBox<?>) ((DefaultCellEditor) table.getColumnModel()
                        .getColumn(1).getCellEditor()).getComponent();
                    for (int i = 0; i < combo.getItemCount(); i++) {
                        if (!((FilmStock) combo.getItemAt(i)).id.equals(((FilmStock) editor.getItemAt(i)).id))
                            throw new AssertionError("photo and batch pickers have different ordering");
                    }
                    button(frame, "Develop").doClick();
                } catch (Exception e) { throw new RuntimeException(e); }
            });
            boolean finished = false;
            for (int i = 0; i < 200; i++) {
                final String[] text = new String[1];
                SwingUtilities.invokeAndWait(() -> {
                    try { text[0] = ((JLabel) field(app[0], "status")).getText(); }
                    catch (Exception e) { throw new RuntimeException(e); }
                });
                if (text[0].startsWith("Finished.")) { finished = true; break; }
                Thread.sleep(100);
            }
            if (!finished) throw new AssertionError("batch did not finish");
            long outputs;
            try (java.util.stream.Stream<Path> files = Files.list(dir)) {
                outputs = files.filter(p -> p.getFileName().toString().startsWith("photo-")).count();
            }
            if (outputs != 1) throw new AssertionError("developed JPEG missing");
            SwingUtilities.invokeAndWait(() -> ((JFrame) app[0]).dispose());
            System.out.println("Desktop GUI batch test passed.");
        } finally {
            preferences.removeNode();
            try (java.util.stream.Stream<Path> files = Files.walk(dir)) {
                files.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                    try { Files.delete(p); } catch (Exception e) { throw new RuntimeException(e); }
                });
            }
        }
    }
}
