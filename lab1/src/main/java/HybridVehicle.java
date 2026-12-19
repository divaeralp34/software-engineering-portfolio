public class HybridVehicle implements Gasoline, Electric{
    private double costPerGallon;
    private double costPerKWh;
    public void setCostPerGallon(double cost){
        costPerGallon = cost;
}
public double getCostPerGallon() {
        return costPerGallon;
    }
    public void setCostPerKWh(double cost) {
        costPerKWh = cost;
    }
    public double getCostPerKWh() {
        return costPerKWh;
    }
    public double calculateMPG(double miles, double gallons) {
        return miles / gallons;
    }
    public double calculateMPGe(double miles, double kWh) {
        return (miles / kWh)* 33.7;
    }
}