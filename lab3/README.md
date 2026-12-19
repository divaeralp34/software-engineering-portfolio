# Lab 3 — Maven Pizza Factory

## What it does
This project is the Maven-managed version of the Connecticut Pizza Factory. It creates four pizza types through `PizzaFactory`, processes them through `PizzaStore`, and runs automated JUnit 4 tests with Maven.

## Architecture

```mermaid
classDiagram
  class Pizza { <<interface>> }
  class CheesePizza
  class GreekPizza
  class PepperoniPizza
  class GlutenFreePizza
  class PizzaFactory { +createPizza(type) }
  class PizzaStore { +orderPizza(type) }
  Pizza <|.. CheesePizza
  Pizza <|.. GreekPizza
  Pizza <|.. PepperoniPizza
  Pizza <|.. GlutenFreePizza
  PizzaFactory ..> Pizza : creates
  PizzaStore --> PizzaFactory
```

Maven manages the project lifecycle and JUnit dependency; the application architecture remains the factory/store design from Lab 2.

## Design discussion
The application uses the **Simple Factory** pattern to centralize pizza creation. Maven is the build/dependency-management tool, not an application design pattern. The common `Pizza` interface enables substitution of concrete pizza types.

## Requirements
- JDK 8 or newer
- Maven 3.6 or newer
- Internet access for the first Maven dependency/plugin download

## Build, run, and test
```bash
mvn clean compile
mvn test
mvn package
java -cp target/classes PizzaStore
```

## Structure
- `src/main/java/` — application classes
- `src/test/java/` — JUnit 4 tests
- `pom.xml` — compiler and test configuration
- `LAB_REPORT.md` — original course report
