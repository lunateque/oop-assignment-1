# Gym Locker Allocation — CS 2155 OOP Assignment 1

Console program in Java for assigning university gym lockers to students using fixed-size arrays (`Locker[]`), strict encapsulation, and best-fit allocation rules.

- **Course:** CS 2155 Object-Oriented Programming (Astana IT University)
- **Group:** MCS-2601
- **Student Barcode:** 260974
- **Instructor:** Alexey Fedenko

## Project Structure

```text
src/
  Student.java      # Student entity (private name, bagSize 1-100 l)
  Locker.java       # Single locker (private number, size 1-100 l, owner)
  LockerRoom.java   # Fixed Locker[] storage, best-fit allocation, lookup, report
  Main.java         # Interactive console CLI and Task 4 barcode simulation
  TestRunner.java   # Standalone 17-case test suite (no external libraries)
uml_class_diagram.svg
```

## Build & Run

Requires JDK 17+ (tested on JDK 21). No external libraries or Java Collections are used.

```bash
# Compile
javac -d out src/*.java

# Interactive CLI (Tasks 1-3)
java -cp out Main

# Task 4 barcode day simulation
java -cp out Main --day 260974

# Automated test suite (Task 5)
java -cp out TestRunner
```

## Interactive Commands

First enter the number of lockers on line 1, then their sizes in liters (1–100) separated by spaces on line 2. After initial locker status is printed, the following commands are available:

| Command | Description |
|---|---|
| `put <name> <bagSize>` | Assign the smallest free fitting locker (smaller number on ties) |
| `take <name>` | Free the locker occupied by `<name>` |
| `where <name>` | Show which locker `<name>` occupies |
| `status` | Print all lockers and current owners |
| `report` | Print all lockers with empty space and volume summary |
| `day <6-digit-barcode>` | Run Task 4 day simulation for the given barcode |
| `exit` | Exit the program |

Invalid inputs and domain rule violations print `Error: <reason>` without terminating the session.

## Class Diagram

![UML Class Diagram](uml_class_diagram.svg)
