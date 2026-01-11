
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

import java.io.*;
import java.util.Scanner;

/**
 * The main class of the Nightpass game simulation.
 *
 * This class acts as a command interpreter, reading game commands
 * from an input file and writing all results to an output file.
 *
 * Supported commands:
 *     draw_card ;name; ;attack; ;health;
 *     battle ;attack; ;health; ;heal;
 *     find_winning
 *     deck_count
 *     discard_pile_count
 *     steal_card ;attack; ;health;
 * Each command’s result is written as a line to the output file.
 *
 * Usage:
 *     java Main input.txt output.txt
 */
public class Main {
    public static void main(String[] args) {
        // --- Validate arguments ---
        if (args.length != 2) {
            System.out.println("Usage: java Main <input_file> <output_file>");
            return;
        }

        String inFile = args[0];
        String outFile = args[1];

        Scanner reader = null;
        FileWriter writer = null;

        try {
            reader = new Scanner(new File(inFile));
            writer = new FileWriter(outFile);

            Game nightpassGame = new Game();

            // --- Process commands line by line ---
            while (reader.hasNext()) {
                String line = reader.nextLine();
                if (line.trim().isEmpty()) continue; // skip blank lines

                Scanner scanner = new Scanner(line);
                String command = scanner.next();
                String out = "";
                switch (command) {
                    // Format: draw_card <name> <attack> <health>
                    case "draw_card": {
                        String name = scanner.next();
                        int att = scanner.nextInt();
                        int hp = scanner.nextInt();
                        out = nightpassGame.drawCard(name, att, hp);
                        break;
                    }
                    case "battle": {
                        // Format: battle <attack> <health> <heal>
                        int att = scanner.nextInt();
                        int hp = scanner.nextInt();
                        int heal = scanner.nextInt();
                        out = nightpassGame.battle(att, hp, heal);
                        break;
                    }

                    case "find_winning": {
                        // Outputs the current winner
                        out = nightpassGame.findWinning();
                        break;
                    }
                    case "deck_count": {
                        // Prints the current number of active cards in the deck
                        out = nightpassGame.getDeckCount();
                        break;
                    }

                    case "discard_pile_count": {
                        // Prints the number of cards currently in the discard pile
                        out = nightpassGame.getDiscardPileCount();
                        break;
                    }

                    case "steal_card": {
                        // Format: steal_card <attack> <health>
                        int att = scanner.nextInt();
                        int hp = scanner.nextInt();
                        out = nightpassGame.stealCard(att, hp);
                        break;
                    }
                    default: {
                        out = "Invalid command: " + command;
                        break;
                    }
                }

                scanner.close();
                writer.write(out);
                writer.write("\n");

            }

        } catch (Exception e) {
            System.out.println("Error processing commands: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // --- Ensure file resources are properly closed ---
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
    }
}