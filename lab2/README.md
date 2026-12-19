# Lab 2 — Connecticut Pizza Factory

## What it does
Creates Cheese, Greek, Pepperoni, and Gluten-Free pizza objects and processes each order through a common `Pizza` interface. `PizzaStore` delegates object creation to `PizzaFactory`.

## Architecture

```mermaid
classDiagram
  class Pizza { <<interface>> +prepare() +bake() +cut() +box() }
  class CheesePizza
  class GreekPizza
  class PepperoniPizza
  class GlutenFreePizza
  class PizzaFactory { +createPizza(type) }
  class PizzaStore { -pizzaFactory PizzaFactory +orderPizza(type) }
  Pizza <|.. CheesePizza
  Pizza <|.. GreekPizza
  Pizza <|.. PepperoniPizza
  Pizza <|.. GlutenFreePizza
  PizzaFactory ..> Pizza : creates
  PizzaStore --> PizzaFactory : delegates to
  PizzaStore ..> Pizza : returns
```

The factory selects a concrete pizza implementation. The store uses the returned interface and invokes the standard preparation steps.

## Design discussion
This is a **Simple Factory**: creation logic is centralized in `PizzaFactory`, separating object construction from order processing. `PizzaStore` depends on the `Pizza` abstraction rather than a particular concrete pizza, supporting polymorphism and the Liskov Substitution Principle.

## Requirements
- JDK 8 or newer
- Maven 3.6 or newer

## Build, run, and test
```bash
mvn clean test
mvn package
java -cp target/classes PizzaStore
```

JUnit 4 tests are in `src/test/java/PizzaStoreTest.java`.

## Structure
- `src/main/java/` — pizza interface, implementations, factory, and store
- `src/test/java/` — JUnit tests
- `pom.xml` — Maven configuration
