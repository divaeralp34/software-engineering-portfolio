# Lab 2: Factory Pattern — Lab Report

## 1. Objective

The objective of this lab was to build a Connecticut pizza factory using the Factory Pattern in Java. The factory creates four types of pizza: Cheese, Greek, Pepperoni, and Gluten-Free.

The project also demonstrates the Liskov Substitution Principle (LSP) and uses JUnit 4 to test the pizza factory.

---

## 2. Design / Architecture

The project uses a `Pizza` interface that defines the common methods shared by all pizza types:

- `prepare()`
- `bake()`
- `cut()`
- `box()`

Four concrete classes implement the `Pizza` interface:

- `CheesePizza`
- `GreekPizza`
- `PepperoniPizza`
- `GlutenFreePizza`

The `PizzaFactory` is responsible for creating the appropriate pizza object based on the requested pizza type. This separates object construction from the code that uses the objects.

The `PizzaStore` contains a `PizzaFactory`. When a customer orders a pizza, the PizzaStore asks the factory to create the requested pizza and then calls the pizza's methods.

The design follows the Factory Pattern shown in class:

```text
Pizza interface
       |
       +-- CheesePizza
       +-- GreekPizza
       +-- PepperoniPizza
       +-- GlutenFreePizza
       
PizzaFactory
       |
       +-- creates Pizza objects

PizzaStore
       |
       +-- contains PizzaFactory
       +-- orders and processes pizzas

AI PROMPTS

"Explain the Factory Pattern."

"Create a pizza factory." -- I didn't use the answer for this directly, I asked to learn.

"Create JUnit 4 tests for the pizza factory." -- Test, Lab Report and README are from CHATGPT.

"Help me create the README and LAB REPORT."    