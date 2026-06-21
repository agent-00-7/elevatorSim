import ControlCenter.ElevatorController;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of floors (N): ");
        int n = scanner.nextInt();

        System.out.print("Enter number of elevators  (M): ");
        int m = scanner.nextInt();

        System.out.println();

        ElevatorController controller = ElevatorController.getInstance(m, n);
        controller.start();
        Thread.sleep(30_000);
        controller.shutdown();
    }
 }
