import ControlCenter.ElevatorController;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of floors (N): ");
        int n = readInt(scanner);

        System.out.print("Enter number of elevators  (M): ");
        int m = readInt(scanner);

        System.out.println();

        ElevatorController controller = ElevatorController.getInstance(m, n);
        controller.start();
        Thread.sleep(30_000);
        controller.shutdown();
    }
    private static int readInt(Scanner scanner) {
        while (true) {
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input. Please enter an integer.");
                scanner.next();
                continue;
            }
            int value = scanner.nextInt();
            if (value < 2 ) {
                System.out.println("number must be greater than one.");
                continue;
            }
            return value;
        }
    }
 }
