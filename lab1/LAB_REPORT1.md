# Lab 1 Report - Java Inheritance and JUnit

## 1. Objective

The objective of this lab was to learn how Java interfaces can be used to define common behavior and how a class can implement multiple interfaces. The lab also introduced unit testing with JUnit 4.

I created a hybrid vehicle that supports both gasoline and electric operation. The program calculates gasoline MPG, electric MPGe, and the average MPG for hybrid operation.

## 2. Design and Architecture

The project contains two interfaces:

- `Gasoline` defines methods for setting and getting the cost per gallon.
- `Electric` defines methods for setting and getting the cost per kWh.

`HybridVehicle` implements both interfaces. It stores the gasoline and electricity costs and contains methods to calculate MPG and MPGe.

`CarRunner` creates a `HybridVehicle` object, sets the gasoline cost to $3.50 per gallon and electricity cost to $0.24 per kWh, and performs the required calculations.

The electric calculation uses the conversion:

1 gallon of gasoline = 33.7 kWh.

The project is organized into:
- `c/` for source code
- `u/` for unit tests

## 3. Unit Testing

JUnit 4.13.2 was used to test the `HybridVehicle` class.

The test suite checks:

1. Gasoline cost setter/getter
2. Electric cost setter/getter
3. MPG calculation
4. MPGe calculation

All four tests passed successfully.

The JUnit output was:

    OK (4 tests)

## 4. Results

The program produced the following results using the test values:

- Gasoline MPG: 30.0
- Electric MPGe: approximately 144.43
- Hybrid average MPG: approximately 87.21

These results demonstrate that the required calculations are working correctly.
