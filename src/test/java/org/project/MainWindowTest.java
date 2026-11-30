package org.project;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.project.ui.MainWindow;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MainWindowTest {

    private MainWindow window;

    @BeforeEach
    void setUp() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            window = new MainWindow();
            window.setShowErrorDialogs(false);
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        if (window != null) {
            SwingUtilities.invokeAndWait(() -> window.dispose());
        }
    }

    @Test
    void initializesToolbarModeComboSplitPaneAndStatusLabel() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JToolBar toolBar = window.getToolBar();
            assertNotNull(toolBar, "Toolbar should be initialized");

            Set<String> buttonTexts = new HashSet<>();
            for (Component comp : toolBar.getComponents()) {
                if (comp instanceof AbstractButton btn) {
                    buttonTexts.add(btn.getText());
                }
            }

            assertTrue(buttonTexts.contains("Load File..."));
            assertTrue(buttonTexts.contains("Load Factorial Sample"));
            assertTrue(buttonTexts.contains("Parse & Draw Tree"));
            assertTrue(buttonTexts.contains("Fit Tree"));
            assertTrue(buttonTexts.contains("Reset Zoom"));
            assertTrue(buttonTexts.contains("Export PNG..."));

            JComboBox<String> combo = window.getInputModeCombo();
            assertEquals(2, combo.getItemCount());
            assertEquals(MainWindow.MODE_TOKEN_LIST, combo.getItemAt(0));
            assertEquals(MainWindow.MODE_RAW_TINY, combo.getItemAt(1));

            JSplitPane splitPane = window.getSplitPane();
            assertNotNull(splitPane, "Split pane should be initialized");
            assertEquals(JSplitPane.HORIZONTAL_SPLIT, splitPane.getOrientation());
            assertEquals(320, splitPane.getDividerLocation());
            assertInstanceOf(JScrollPane.class, splitPane.getLeftComponent());
            assertSame(window.getCanvasPanel(), splitPane.getRightComponent());

            assertNotNull(window.getStatusLabel());
            assertFalse(window.getStatusLabel().getText().isBlank());
        });
    }

    @Test
    void loadFactorialSamplePopulatesInputAreaForBothModes() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            window.getInputModeCombo().setSelectedItem(MainWindow.MODE_TOKEN_LIST);
            findButton("Load Factorial Sample").doClick();
            String tokenSample = window.getInputArea().getText();
            assertTrue(tokenSample.contains("read, READ"));
            assertTrue(tokenSample.contains("repeat, REPEAT"));
            assertTrue(tokenSample.contains("end, END"));

            window.getInputModeCombo().setSelectedItem(MainWindow.MODE_RAW_TINY);
            findButton("Load Factorial Sample").doClick();
            String rawSample = window.getInputArea().getText();
            assertTrue(rawSample.contains("read x;"));
            assertTrue(rawSample.contains("if 0 < x then"));
            assertTrue(rawSample.contains("until x = 0;"));
        });
    }

    @Test
    void loadFileRejectsMissingDirectoryAndEmptyFilesAndLoadsValidFile(@TempDir Path tempDir) throws Exception {
        File missingFile = tempDir.resolve("does_not_exist.txt").toFile();
        File emptyFile = tempDir.resolve("empty.txt").toFile();
        Files.writeString(emptyFile.toPath(), "   \n  ");
        File validTest1 = Path.of("test_files", "test1.txt").toFile();
        assertTrue(validTest1.exists(), "Expected test_files/test1.txt to exist in workspace");

        SwingUtilities.invokeAndWait(() -> {
            assertFalse(window.loadFile(null));
            assertEquals(Color.RED, window.getStatusLabel().getForeground());

            assertFalse(window.loadFile(missingFile));
            assertTrue(window.getStatusLabel().getText().contains("does not exist"));
            assertEquals(Color.RED, window.getStatusLabel().getForeground());

            assertFalse(window.loadFile(tempDir.toFile()));
            assertTrue(window.getStatusLabel().getText().contains("directory"));
            assertEquals(Color.RED, window.getStatusLabel().getForeground());

            assertFalse(window.loadFile(emptyFile));
            assertTrue(window.getStatusLabel().getText().contains("empty"));
            assertEquals(Color.RED, window.getStatusLabel().getForeground());

            assertTrue(window.loadFile(validTest1));
            assertTrue(window.getInputArea().getText().contains("read x;"));
            assertTrue(window.getStatusLabel().getText().contains("Loaded file: test1.txt"));
        });
    }

    @Test
    void modeSwitcherRoutesToScannerBridgeAndHandlesLexicalErrorsCleanly() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            window.getInputModeCombo().setSelectedItem(MainWindow.MODE_RAW_TINY);
            assertTrue(window.isRawTinyMode());

            // Valid raw TINY source
            window.getInputArea().setText("read x; write x");
            assertTrue(window.onParse());
            assertNotNull(window.getCurrentRoot());
            assertTrue(window.getStatusLabel().getText().startsWith("ACCEPTED:"));

            // Invalid character '$' should be caught by ScannerBridge without crashing
            window.getInputArea().setText("read $;");
            assertFalse(window.onParse());
            assertNull(window.getCurrentRoot());
            assertTrue(window.getStatusLabel().getText().startsWith("NOT ACCEPTED -"));
            assertTrue(window.getStatusLabel().getText().contains("Lexical Error"));
            assertEquals(Color.RED, window.getStatusLabel().getForeground());
        });
    }

    @Test
    void exportPngRejectsWhenNoTreeLoadedAndAutoAppendsPngExtension(@TempDir Path tempDir) throws Exception {
        File withoutExt = tempDir.resolve("syntax_tree").toFile();
        File withUppercaseExt = tempDir.resolve("already_has.PNG").toFile();

        SwingUtilities.invokeAndWait(() -> {
            assertNull(window.getCurrentRoot());
            assertNull(window.exportPng(withoutExt));
            assertTrue(window.getStatusLabel().getText().contains("No syntax tree to export"));
            assertEquals(Color.RED, window.getStatusLabel().getForeground());

            // Parse valid token list so currentRoot is populated
            window.getInputModeCombo().setSelectedItem(MainWindow.MODE_TOKEN_LIST);
            window.getInputArea().setText("""
                    read, READ
                    x, IDENTIFIER
                    """);
            assertTrue(window.onParse());
            assertNotNull(window.getCurrentRoot());

            File exported1 = window.exportPng(withoutExt);
            assertNotNull(exported1);
            assertEquals("syntax_tree.png", exported1.getName());

            File exported2 = window.exportPng(withUppercaseExt);
            assertNotNull(exported2);
            assertEquals("already_has.PNG", exported2.getName());
        });
    }

    private JButton findButton(String text) {
        for (Component comp : window.getToolBar().getComponents()) {
            if (comp instanceof JButton btn && text.equals(btn.getText())) {
                return btn;
            }
        }
        fail("Toolbar button not found: " + text);
        return null;
    }
}
