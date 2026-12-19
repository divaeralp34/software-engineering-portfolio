public class PizzaFactory {
    public Pizza createPizza(String type) {
        if (type == null || type.isEmpty())
            return null;

        switch (type) {
        case "CHEESE":
            return new CheesePizza();
        case "GREEK":
            return new GreekPizza();
        case "PEPPERONI":
            return new PepperoniPizza();
        case "GLUTENFREE":
            return new GlutenFreePizza();
        default:
            throw new IllegalArgumentException("Unknown pizza type " + type);
        }
    }
}