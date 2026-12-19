import static org.junit.Assert.*;
import org.junit.Test;

public class HybridVehicleTest {
      @Test
    public void testGasolineCost() {
        HybridVehicle car = new HybridVehicle();

        car.setCostPerGallon(3.50);

        assertEquals(3.50, car.getCostPerGallon(), 0.001);
    }

    @Test
    public void testElectricCost() {
        HybridVehicle car = new HybridVehicle();

        car.setCostPerKWh(0.24);

        assertEquals(0.24, car.getCostPerKWh(), 0.001);
    }

    @Test
    public void testMPG() {
        HybridVehicle car = new HybridVehicle();

        double result = car.calculateMPG(300, 10);

        assertEquals(30.0, result, 0.001);
    }

    @Test
    public void testMPGe() {
        HybridVehicle car = new HybridVehicle();

        double result = car.calculateMPGe(300, 70);

        assertEquals(144.4286, result, 0.001);
    }
}
