# CardGame – Nightpass Survival Card Game

This repository contains a Java implementation of a Project: Nightpass.
The project simulates a turn-based survival card game where The Survivor battles
The Stranger using a dynamically managed deck of cards.

The implementation strictly follows the project specification, including:
- battle priority rules
- score calculation
- deck and discard pile management
- healing and revival mechanics
- performance constraints for large test cases

--------------------------------------------------

PROJECT STRUCTURE

CardGame/
|
|-- src/
|   |-- Main.java
|   |-- Game.java
|   |-- Card.java
|   |-- AttackTree.java
|   |-- HealthTree.java
|   |-- DiscardPile.java
|
|-- testcase_inputs/
|-- testcase_outputs/
|-- output/
|-- test_runner.py
|-- README.md

--------------------------------------------------

COMPILATION

All source files are located inside the src/ directory.

cd src
javac *.java

--------------------------------------------------

EXECUTION

Run the program using:

java Main <input_file> <output_file>

Example:

java Main ../testcase_inputs/type1_demo.txt ../output/my_output.txt

The program reads commands from the input file and writes all outputs
to the specified output file.

--------------------------------------------------

TESTING WITH test_runner.py

The project includes the official Python-based test runner.

Run all tests:
python test_runner.py

Run only Type-1 tests:
python test_runner.py --type type1

Run only Type-2 tests:
python test_runner.py --type type2

Show detailed output differences:
python test_runner.py --verbose

Benchmark mode (performance only):
python test_runner.py --benchmark

--------------------------------------------------

GAME LOGIC OVERVIEW

- Cards are stored in a two-level tree-based structure:
  - Primary level indexed by attack value
  - Secondary level indexed by health value
- Card selection during battle strictly follows the priority rules:
  1. Survive and kill
  2. Survive but not kill
  3. Cannot survive
  4. FIFO tie-breaking
- Battle damage dynamically updates current attack values using proportional scaling.
- Scores are updated exactly according to the specification.
- In Type-2 mode, dead cards are stored in a discard pile and may be revived using
  healing pools, with permanent attack penalties applied.

--------------------------------------------------

CONSTRAINTS AND RULES

- Only ArrayList and custom data structures are used.
- HashMap, TreeMap, PriorityQueue and similar structures are not used.
- Output formatting strictly matches the specification.
- No external libraries are used.

--------------------------------------------------

Damla Demirok
