import static org.junit.Assert.*;
import org.junit.Test;

public class PizzaStoreTest {

    @Test
    public void testCheesePizza() {
        PizzaFactory factory = new PizzaFactory();
        Pizza pizza = factory.createPizza("CHEESE");

        assertTrue(pizza instanceof CheesePizza);
    }

    @Test
    public void testGreekPizza() {
        PizzaFactory factory = new PizzaFactory();
        Pizza pizza = factory.createPizza("GREEK");

        assertTrue(pizza instanceof GreekPizza);
    }

    @Test
    public void testPepperoniPizza() {
        PizzaFactory factory = new PizzaFactory();
        Pizza pizza = factory.createPizza("PEPPERONI");

        assertTrue(pizza instanceof PepperoniPizza);
    }

    @Test
    public void testGlutenFreePizza() {
        PizzaFactory factory = new PizzaFactory();
        Pizza pizza = factory.createPizza("GLUTENFREE");

        assertTrue(pizza instanceof GlutenFreePizza);
    }

    @Test
    public void testPizzaStoreOrdersPizza() {
        PizzaStore store = new PizzaStore();
        Pizza pizza = store.orderPizza("CHEESE");

        assertTrue(pizza instanceof CheesePizza);
    }

    @Test
    public void testInvalidPizza() {
        try {
            PizzaFactory factory = new PizzaFactory();
            factory.createPizza("BURGER");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }
}
//I made this file with the help of Chatgpt