public class CarRunner {
    public static void main(String[] args){
     HybridVehicle car = new HybridVehicle();    
     car.setCostPerGallon(3.50);
     car.setCostPerKWh(0.24);
     double mpg = car.calculateMPG(300, 10);
     System.out.println("Gasoline MPG: " + mpg);
     double mpge = car.calculateMPGe(300, 70);
     System.out.println("Electric MPGe: " + mpge);
     double averageMpg = (mpg + mpge) / 2;
     System.out.println("Hybrid average MPG: " + averageMpg);
    }
}
