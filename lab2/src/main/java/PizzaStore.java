public class PizzaStore {

    private PizzaFactory pizzaFactory;
    public PizzaStore() {
        pizzaFactory = new PizzaFactory();
    }
    public Pizza orderPizza(String type) {

        Pizza pizza = pizzaFactory.createPizza(type);

        if (pizza != null) {
            pizza.prepare();
            pizza.bake();
            pizza.cut();
            pizza.box();
        }
        return pizza;
    }
    public static void main(String[] args) {
        PizzaStore pizzaStore = new PizzaStore();
        pizzaStore.orderPizza("CHEESE");
        pizzaStore.orderPizza("GREEK");
        pizzaStore.orderPizza("PEPPERONI");
        pizzaStore.orderPizza("GLUTENFREE");
    }
}