package ControlCenter;

public class WeightControl {

    private final double limitKg;
    private double totalKg;

    public WeightControl(double LimitKg) {
        this.limitKg = LimitKg;
        this.totalKg = 0;
    }
    public synchronized boolean tryBoard(double passengerWeightKg) {
        boolean printed = false;
        while (totalKg + passengerWeightKg > limitKg) {
            if (!printed) {
                System.out.println("[WEIGHT] Limit reached. Waiting...");
                printed = true;
            }
            try {
                wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        totalKg += passengerWeightKg;
        /*System.out.println("[WEIGHT] Boarded +" + passengerWeightKg + "kg → total=" + totalKg + "/" + limitKg + "kg");*/
        return true;
    }
    public synchronized void releaseWeight(double passengerWeightKg) {
        totalKg = Math.max(0, totalKg - passengerWeightKg);
        notifyAll();
    }
}

