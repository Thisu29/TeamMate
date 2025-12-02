import java.util.Scanner;

import static Controllers.OrganizerController.OrganizerFlow;
import static Controllers.ParticipantController.ParticipantFlow;

public class Main {
    static Scanner scanner = new Scanner(System.in);

    //Initiate main class
    public static void main(String[] args) {
        System.out.println("\n========== WELCOME TO TEAMMATE =========== \n   An intelligent Team formation system");

        //Initiate mainLoop
        mainLoop:
        while (true) {
            System.out.println("\n   Let us know if you are \n  * PARTICIPANT (P) \n  * ORGANIZER (O) \n  * or enter 'Q' to exit: ");

            String choice = scanner.nextLine().trim().toUpperCase();
            //get user inputs
            switch (choice) {
                case "P":
                    ParticipantFlow();
                    break;
                case "O":
                    OrganizerFlow();
                    break;
                case "Q":
                    break mainLoop;
                default:
                    System.out.println("Invalid choice. Please choose again.");
            }
        }
        exit();
    }

    private static void exit(){
        System.out.println("Exiting.....");
        System.out.println("Thank you for using Teammate!");
    }
}
