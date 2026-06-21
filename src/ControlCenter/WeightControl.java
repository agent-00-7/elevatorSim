package ControlCenter;

public class WeightControl {

    private final double limitKg;
    private double totalKg;

    public WeightControl(double LimitKg) {
        this.limitKg = LimitKg;
        this.totalKg = 0;
    }
    public synchronized boolean tryBoard(double passengerWeightKg) {
        while (totalKg + passengerWeightKg > limitKg) {
            System.out.println("[WEIGHT] Limit reached (" + totalKg + "/" + limitKg + "kg). Waiting...");
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        totalKg += passengerWeightKg;
        System.out.println("[GLOBAL_WEIGHT] Boarded +" + passengerWeightKg + "kg → total=" + totalKg + "/" + limitKg + "kg");
        return true;
    }
    public synchronized void releaseWeight(double passengerWeightKg) {
        totalKg = Math.max(0, totalKg - passengerWeightKg);
        /*System.out.println("[GLOBAL_WEIGHT] Released " + passengerWeightKg + "kg → total=" + totalKg + "/" + limitKg + "kg");*/
        notifyAll();
    }
}

