
/**
 * CMPE 250 Project 1 - Nightpass Survivor Card Game
 *
 * This skeleton provides file I/O infrastructure. Implement your game logic
 * as you wish. There are some import that is suggested to use written below.
 * You can use them freely and create as manys classes as you want. However,
 * you cannot import any other java.util packages with data structures, you
 * need to implement them yourself. For other imports, ask through Moodle before
 * using.
 *
 * TESTING YOUR SOLUTION:
 * ======================
 *
 * Use the Python test runner for automated testing:
 *
 * python test_runner.py              # Test all cases
 * python test_runner.py --type type1 # Test only type1
 * python test_runner.py --type type2 # Test only type2
 * python test_runner.py --verbose    # Show detailed diffs
 * python test_runner.py --benchmark  # Performance testing (no comparison)
 *
 * Flags can be combined, e.g.:
 * python test_runner.py -bv              # benchmark + verbose
 * python test_runner.py -bv --type type1 # benchmark + verbose + type1
 * python test_runner.py -b --type type2  # benchmark + type2
 *
 * MANUAL TESTING (For Individual Runs):
 * ======================================
 *
 * 1. Compile: cd src/ && javac *.java
 * 2. Run: java Main ../testcase_inputs/test.txt ../output/test.txt
 * 3. Compare output with expected results
 *
 * PROJECT STRUCTURE:
 * ==================
 *
 * project_root/
 * ├── src/                     # Your Java files (Main.java, etc.)
 * ├── testcase_inputs/         # Input test files
 * ├── testcase_outputs/        # Expected output files
 * ├── output/                  # Generated outputs (auto-created)
 * └── test_runner.py           # Automated test runner
 *
 * REQUIREMENTS:
 * =============
 * - Java SDK 8+ (javac, java commands)
 * - Python 3.6+ (for test runner)
 *
 * @author CMPE250 Student (replace with your name)
 */

// Main.java

import java.io.*;
import java.util.Scanner;
// 'ArrayList' ve 'Math' importları artık 'Game' veya 'Card' gibi
// ilgili sınıflarda olmalı, burada gereksiz.
// import java.util.ArrayList;
// import java.math.*;

public class Main {
    public static void main(String[] args) {
        // Argümanları kontrol et
        if (args.length != 2) {
            System.out.println("Usage: java Main <input_file> <output_file>");
            return;
        }

        String inFile = args[0];
        String outFile = args[1];

        // Okuyucu ve Yazıcıyı try-with-resources ile açmak daha güvenlidir,
        // ama orijinal iskelete sadık kalıyoruz.
        Scanner reader = null;
        FileWriter writer = null;

        try {
            reader = new Scanner(new File(inFile));
            writer = new FileWriter(outFile);

            // ==========================================================
            // DEĞİŞİKLİK: Oyunun bir örneğini (instance) oluştur
            // ==========================================================
            Game nightpassGame = new Game();
            // ==========================================================

            while (reader.hasNext()) {
                String line = reader.nextLine();
                if (line.trim().isEmpty()) continue; // Güvenlik için boş satırları atla

                Scanner scanner = new Scanner(line);
                String command = scanner.next();
                String out = ""; // Game sınıfından dönecek çıktı

                switch (command) {
                    case "draw_card": {
                        String name = scanner.next();
                        int att = scanner.nextInt();
                        int hp = scanner.nextInt();
                        // Mantığı 'Game' nesnesine devret
                        out = nightpassGame.drawCard(name, att, hp);
                        break;
                    }
                    case "battle": {
                        int att = scanner.nextInt();
                        int hp = scanner.nextInt();
                        int heal = scanner.nextInt();
                        // Mantığı 'Game' nesnesine devret
                        out = nightpassGame.battle(att, hp, heal);
                        break;
                    }
                    case "find_winning": {
                        // Mantığı 'Game' nesnesine devret
                        out = nightpassGame.findWinning();
                        break;
                    }
                    case "deck_count": {
                        // Mantığı 'Game' nesnesine devret
                        out = nightpassGame.getDeckCount();
                        break;
                    }
                    case "discard_pile_count": {
                        // Mantığı 'Game' nesnesine devret
                        out = nightpassGame.getDiscardPileCount();
                        break;
                    }
                    case "steal_card": {
                        int att = scanner.nextInt();
                        int hp = scanner.nextInt();
                        // Mantığı 'Game' nesnesine devret
                        out = nightpassGame.stealCard(att, hp);
                        break;
                    }
                    default: {
                        // Geçersiz komut
                        out = "Invalid command: " + command;
                        break; // Programı durdurmak yerine sadece satırı loglayabiliriz
                    }
                }

                scanner.close();

                // Çıktıyı yaz ve YENİ SATIR EKLE
                // Bu, Game sınıfındaki metotların '\n' eklemesine gerek kalmamasını sağlar.
                writer.write(out);
                writer.write("\n");

            }

        } catch (Exception e) {
            System.out.println("Error processing commands: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Kaynakları güvenli bir şekilde kapat
            try {
                if (writer != null) {
                    writer.close();
                }
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e2) {
                System.out.println("Error closing file resources: " + e2.getMessage());
                e2.printStackTrace();
            }
        }

        // System.out.println("end"); // Test runner'ı bozabilir, kaldırıldı.
    }
}