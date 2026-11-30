package org.project.ui;

import org.project.Token;
import org.project.parser.ParseException;
import org.project.parser.ScannerBridge;
import org.project.parser.SyntaxNode;
import org.project.parser.TinyParser;
import org.project.parser.TokenListReader;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;

public class MainWindow extends JFrame {
    public static final String MODE_TOKEN_LIST = "Token List (value, TYPE)";
    public static final String MODE_RAW_TINY = "Raw TINY Source";

    private static final String FACTORIAL_TOKEN_SAMPLE = """
            read, READ
            x, IDENTIFIER
            ;, SEMICOLON
            if, IF
            0, NUMBER
            <, LESSTHAN
            x, IDENTIFIER
            then, THEN
            fact, IDENTIFIER
            :=, ASSIGN
            1, NUMBER
            ;, SEMICOLON
            repeat, REPEAT
            fact, IDENTIFIER
            :=, ASSIGN
            fact, IDENTIFIER
            *, MULT
            x, IDENTIFIER
            ;, SEMICOLON
            x, IDENTIFIER
            :=, ASSIGN
            x, IDENTIFIER
            -, MINUS
            1, NUMBER
            until, UNTIL
            x, IDENTIFIER
            =, EQUAL
            0, NUMBER
            ;, SEMICOLON
            write, WRITE
            fact, IDENTIFIER
            else, ELSE
            write, WRITE
            0, NUMBER
            end, END
            """;

    private static final String FACTORIAL_RAW_SAMPLE = """
            { Sample 1: Factorial with IF-THEN-ELSE }
            read x;
            if 0 < x then
              fact := 1;
              repeat
                fact := fact * x;
                x := x - 1
              until x = 0;
              write fact
            else
              write 0
            end
            """;

    private final JTextArea inputArea = new JTextArea();
    private final TreeCanvasPanel canvasPanel = new TreeCanvasPanel();
    private final JLabel statusLabel = new JLabel("Ready. Load a token file or paste (tokenvalue, tokentype) lines.");
    private final JComboBox<String> inputModeCombo = new JComboBox<>(new String[]{MODE_TOKEN_LIST, MODE_RAW_TINY});

    private JToolBar toolBar;
    private JSplitPane splitPane;
    private SyntaxNode currentRoot;
    private boolean showErrorDialogs = true;

    public MainWindow() {
        super("TINY Language Recursive-Descent Parser & Syntax Tree Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        initLayout();
    }

    private void initLayout() {
        setLayout(new BorderLayout());

        toolBar = new JToolBar();
        toolBar.setFloatable(false);

        JButton loadFileBtn = new JButton("Load File...");
        loadFileBtn.addActionListener(e -> onLoadFile());

        JButton loadSampleBtn = new JButton("Load Factorial Sample");
        loadSampleBtn.addActionListener(e -> onLoadFactorialSample());

        inputModeCombo.setMaximumSize(inputModeCombo.getPreferredSize());
        inputModeCombo.setToolTipText("Select whether the editor contains a token list or raw TINY source code.");

        JButton parseBtn = new JButton("Parse & Draw Tree");
        parseBtn.addActionListener(e -> onParse());

        JButton fitTreeBtn = new JButton("Fit Tree");
        fitTreeBtn.addActionListener(e -> onFitTree());

        JButton resetZoomBtn = new JButton("Reset Zoom");
        resetZoomBtn.addActionListener(e -> canvasPanel.resetView());

        JButton exportPngBtn = new JButton("Export PNG...");
        exportPngBtn.addActionListener(e -> onExportPng());

        toolBar.add(loadFileBtn);
        toolBar.add(loadSampleBtn);
        toolBar.addSeparator();
        toolBar.add(new JLabel(" Mode: "));
        toolBar.add(inputModeCombo);
        toolBar.addSeparator();
        toolBar.add(parseBtn);
        toolBar.add(fitTreeBtn);
        toolBar.add(resetZoomBtn);
        toolBar.add(exportPngBtn);

        add(toolBar, BorderLayout.NORTH);

        inputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(inputArea), canvasPanel);
        splitPane.setDividerLocation(320);
        add(splitPane, BorderLayout.CENTER);

        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        statusPanel.add(statusLabel, BorderLayout.CENTER);
        add(statusPanel, BorderLayout.SOUTH);
    }

    public void onLoadFactorialSample() {
        if (isRawTinyMode()) {
            inputArea.setText(FACTORIAL_RAW_SAMPLE);
            statusLabel.setText("Loaded Factorial sample (" + MODE_RAW_TINY + ").");
        } else {
            inputArea.setText(FACTORIAL_TOKEN_SAMPLE);
            statusLabel.setText("Loaded Factorial sample (" + MODE_TOKEN_LIST + ").");
        }
        inputArea.setCaretPosition(0);
        statusLabel.setForeground(Color.DARK_GRAY);
    }

    private void onLoadFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION || chooser.getSelectedFile() == null) {
            showError("File selection cancelled.");
            return;
        }
        loadFile(chooser.getSelectedFile());
    }

    public boolean loadFile(File file) {
        if (file == null) {
            showError("No file selected.");
            return false;
        }
        if (!file.exists()) {
            showError("File does not exist: " + file.getAbsolutePath());
            return false;
        }
        if (file.isDirectory()) {
            showError("Selected path is a directory, not a file: " + file.getAbsolutePath());
            return false;
        }
        if (!file.canRead()) {
            showError("File is not readable: " + file.getAbsolutePath());
            return false;
        }

        try {
            String content = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (content.isBlank()) {
                showError("Selected file is empty: " + file.getName());
                return false;
            }
            inputArea.setText(content);
            inputArea.setCaretPosition(0);
            showSuccess("Loaded file: " + file.getName());
            return true;
        } catch (IOException ex) {
            showError("Failed to read file: " + ex.getMessage());
            return false;
        }
    }

    public boolean onParse() {
        try {
            String text = inputArea.getText();
            List<Token> tokens = isRawTinyMode()
                    ? ScannerBridge.scanSource(text)
                    : TokenListReader.parseLines(text);

            TinyParser parser = new TinyParser(tokens);
            SyntaxNode root = parser.parse();

            this.currentRoot = root;
            try {
                canvasPanel.setRoot(root);
            } catch (UnsupportedOperationException ignored) {
                // Allow parsing & status updates even before TreeLayoutEngine is implemented.
            }
            showSuccess("ACCEPTED: Input is syntactically valid in TINY.");
            System.out.println(root.toIndentedString());
            return true;
        } catch (ParseException ex) {
            this.currentRoot = null;
            canvasPanel.setRoot(null);
            showError("NOT ACCEPTED - " + ex.getMessage());
            return false;
        }
    }

    private void onFitTree() {
        try {
            TreeCanvasPanel.class.getMethod("fitToView").invoke(canvasPanel);
        } catch (NoSuchMethodException ex) {
            canvasPanel.resetView();
        } catch (ReflectiveOperationException ex) {
            showError("Unable to fit tree: " + ex.getMessage());
        }
    }

    private void onExportPng() {
        if (currentRoot == null) {
            showError("No syntax tree to export. Parse a valid program first.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Images (*.png)", "png"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION || chooser.getSelectedFile() == null) {
            return;
        }
        exportPng(chooser.getSelectedFile());
    }

    public File exportPng(File file) {
        if (currentRoot == null) {
            showError("No syntax tree to export. Parse a valid program first.");
            return null;
        }
        if (file == null) {
            showError("No export file specified.");
            return null;
        }

        File targetFile = ensurePngExtension(file);
        try {
            canvasPanel.exportToPng(targetFile);
            showSuccess("Exported tree PNG to: " + targetFile.getName());
            return targetFile;
        } catch (IOException ex) {
            showError("Failed to export PNG: " + ex.getMessage());
            return null;
        }
    }

    public static File ensurePngExtension(File file) {
        if (!file.getName().toLowerCase(Locale.ROOT).endsWith(".png")) {
            return new File(file.getParentFile(), file.getName() + ".png");
        }
        return file;
    }

    public boolean isRawTinyMode() {
        return MODE_RAW_TINY.equals(inputModeCombo.getSelectedItem());
    }

    private void showSuccess(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(new Color(0, 128, 0));
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(Color.RED);
        if (showErrorDialogs && !GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(this, msg, "Parser Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public JTextArea getInputArea() {
        return inputArea;
    }

    public TreeCanvasPanel getCanvasPanel() {
        return canvasPanel;
    }

    public JLabel getStatusLabel() {
        return statusLabel;
    }

    public JComboBox<String> getInputModeCombo() {
        return inputModeCombo;
    }

    public JToolBar getToolBar() {
        return toolBar;
    }

    public JSplitPane getSplitPane() {
        return splitPane;
    }

    public SyntaxNode getCurrentRoot() {
        return currentRoot;
    }

    public void setShowErrorDialogs(boolean showErrorDialogs) {
        this.showErrorDialogs = showErrorDialogs;
    }
}
