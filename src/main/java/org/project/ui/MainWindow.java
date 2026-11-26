package org.project.ui;

import org.project.Token;
import org.project.parser.ParseException;
import org.project.parser.SyntaxNode;
import org.project.parser.TinyParser;
import org.project.parser.TokenListReader;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class MainWindow extends JFrame {
    private final JTextArea inputArea = new JTextArea();
    private final TreeCanvasPanel canvasPanel = new TreeCanvasPanel();
    private final JLabel statusLabel = new JLabel("Ready. Load a token file or paste (tokenvalue, tokentype) lines.");

    public MainWindow() {
        super("TINY Language Recursive-Descent Parser & Syntax Tree Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 760);
        setLocationRelativeTo(null);
        initLayout();
    }

    private void initLayout() {
        // TODO 1: Build top JToolBar with buttons:
        //         - "Load File..." -> calls onLoadFile()
        //         - "Load Factorial Sample" -> loads Section IV sample tokens into inputArea
        //         - "Parse & Draw Tree" -> calls onParse()
        //         - "Export PNG..." -> calls onExportPng()
        //         - "Reset Zoom" -> calls canvasPanel.resetView()
        // TODO 2: Create JSplitPane(HORIZONTAL_SPLIT, new JScrollPane(inputArea), canvasPanel) with divider at 320px
        // TODO 3: Add statusLabel panel at BorderLayout.SOUTH to display ACCEPTED / error messages
    }

    private void onLoadFile() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        // TODO 1: Handle cancel/no file chosen gracefully without crashing:
        //         if (result != JFileChooser.APPROVE_OPTION || chooser.getSelectedFile() == null) {
        //             showError("File selection cancelled.");
        //             return;
        //         }
        // TODO 2: Validate file exists and is readable; load content into inputArea (catch IOException -> showError)
    }

    private void onParse() {
        try {
            List<Token> tokens = TokenListReader.parseLines(inputArea.getText());
            TinyParser parser = new TinyParser(tokens);
            SyntaxNode root = parser.parse();

            canvasPanel.setRoot(root);
            showSuccess("ACCEPTED: Input is syntactically valid in TINY.");
            System.out.println(root.toIndentedString()); // Console tree output
        } catch (ParseException ex) {
            canvasPanel.setRoot(null);
            showError("NOT ACCEPTED - " + ex.getMessage());
        }
    }

    private void onExportPng() {
        // TODO: Open JFileChooser.showSaveDialog(this), validate selection, and call canvasPanel.exportToPng(file)
    }

    private void showSuccess(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(new Color(0, 128, 0));
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(Color.RED);
        JOptionPane.showMessageDialog(this, msg, "Parser Error", JOptionPane.ERROR_MESSAGE);
    }
}