import static org.junit.Assert.*;
import org.junit.Test;

public class PizzaStoreTest {

    @Test
    public void testCheesePizza() {
        Pizza pizza = new PizzaFactory().createPizza("CHEESE");
        assertTrue(pizza instanceof CheesePizza);
    }

    @Test
    public void testGreekPizza() {
        Pizza pizza = new PizzaFactory().createPizza("GREEK");
        assertTrue(pizza instanceof GreekPizza);
    }

    @Test
    public void testPepperoniPizza() {
        Pizza pizza = new PizzaFactory().createPizza("PEPPERONI");
        assertTrue(pizza instanceof PepperoniPizza);
    }

    @Test
    public void testGlutenFreePizza() {
        Pizza pizza = new PizzaFactory().createPizza("GLUTENFREE");
        assertTrue(pizza instanceof GlutenFreePizza);
    }

    @Test
    public void testPizzaStoreOrdersPizza() {
        Pizza pizza = new PizzaStore().orderPizza("CHEESE");
        assertTrue(pizza instanceof CheesePizza);
    }

    @Test
    public void testInvalidPizzaTypeThrowsException() {
        try {
            new PizzaFactory().createPizza("BURGER");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertEquals("Unknown pizza type BURGER", expected.getMessage());
        }
    }

    @Test
    public void testNullTypeReturnsNull() {
        assertNull(new PizzaFactory().createPizza(null));
    }

    @Test
    public void testEmptyTypeReturnsNull() {
        assertNull(new PizzaFactory().createPizza(""));
    }

    @Test
    public void testAllPizzaTypesCanBeUsedThroughPizzaInterface() {
        Pizza[] pizzas = {
            new PizzaFactory().createPizza("CHEESE"),
            new PizzaFactory().createPizza("GREEK"),
            new PizzaFactory().createPizza("PEPPERONI"),
            new PizzaFactory().createPizza("GLUTENFREE")
        };

        for (Pizza pizza : pizzas) {
            assertNotNull(pizza);
            pizza.prepare();
            pizza.bake();
            pizza.cut();
            pizza.box();
        }
    }
}
