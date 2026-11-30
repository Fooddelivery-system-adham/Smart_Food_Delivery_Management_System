package SWProject;

public class NormalDeliveryFeeStrategy implements DeliveryFeeStrategy {

    @Override
    public double calculateFee(double distanceKm) {
        return DeliveryFeeCalculator.calculate(distanceKm);
    }
}
