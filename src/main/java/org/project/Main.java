package org.project;

import org.project.ui.MainWindow;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Default mode (no CLI args / double-clicking .exe): launch Desktop Parser GUI
        if (args.length == 0) {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) { }
                new MainWindow().setVisible(true);
            });
            return;
        }

        // Legacy Part 1 CLI Scanner mode: TinyParser <input_file> [output_file]
        runCliScanner(args);
    }

    private static void runCliScanner(String[] args) {
        Path inputPath = Paths.get(args[0]);
        Path outputPath = Paths.get(args.length > 1 ? args[1] : "output.txt");

        if (!Files.exists(inputPath)) {
            System.err.println("Error: The file '" + inputPath.toAbsolutePath() + "' does not exist.");
            return;
        }

        try {
            String code = Files.readString(inputPath);
            TinyScanner scanner = new TinyScanner(code);
            List<String> fileLines = new ArrayList<>();

            System.out.println("TINY Scanner Started...");
            System.out.println("-------------------------------------------------");

            while (true) {
                Token token = scanner.getToken();
                System.out.println(token);

                if (token.getType() != TokenType.ENDFILE) {
                    fileLines.add(token.toFileOutput());
                }
                if (token.getType() == TokenType.ERROR) {
                    System.err.println("SCANNER ABORTED DUE TO LEXICAL ERROR.");
                    break;
                }
                if (token.getType() == TokenType.ENDFILE) {
                    break;
                }
            }

            Files.write(outputPath, fileLines);
            System.out.println("-------------------------------------------------");
            System.out.println("Tokens saved to: " + outputPath.toAbsolutePath());

        } catch (IOException e) {
            System.err.println("File processing error: " + e.getMessage());
        }
    }
}