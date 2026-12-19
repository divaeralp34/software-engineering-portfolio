# Lab 1 — Hybrid Vehicle

## What it does
A small Java model of a hybrid vehicle. `HybridVehicle` implements separate `Gasoline` and `Electric` interfaces, stores fuel/energy costs, and calculates gasoline MPG and electric MPGe. `CarRunner` demonstrates sample calculations.

## Architecture

```mermaid
classDiagram
  class Gasoline { +setCostPerGallon(double) +getCostPerGallon() }
  class Electric { +setCostPerKWh(double) +getCostPerKWh() }
  class HybridVehicle { -costPerGallon double -costPerKWh double +calculateMPG(miles,gallons) +calculateMPGe(miles,kWh) }
  class CarRunner { +main(args) }
  Gasoline <|.. HybridVehicle
  Electric <|.. HybridVehicle
  CarRunner ..> HybridVehicle : uses
  HybridVehicleTest ..> HybridVehicle : tests
```

`HybridVehicle` is the concrete domain model. The two interfaces define capability contracts; `CarRunner` is a small command-line entry point and the JUnit test class verifies model behavior.

## Design discussion
The main design idea is **interface-based programming and polymorphism**: the class promises both gasoline and electric capabilities through separate contracts. This is not a GoF creational pattern; the project is best described as a small object-oriented model using interface segregation.

## Requirements
- JDK 8 or newer
- Maven 3.6 or newer

## Build, run, and test
From this directory:

```bash
mvn clean test
mvn package
java -cp target/classes CarRunner
```

The JUnit 4 tests are in `src/test/java/HybridVehicleTest.java`.

## Structure
- `src/main/java/` — interfaces, model, and demo runner
- `src/test/java/` — JUnit unit tests
- `pom.xml` — Maven build and JUnit dependency
