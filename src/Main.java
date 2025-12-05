import java.util.Scanner;

import static Controllers.OrganizerController.OrganizerFlow;
import static Controllers.ParticipantController.ParticipantFlow;

import java.util.logging.Logger;


public class Main {
    static Scanner sc = new Scanner(System.in);
    private static final Logger logger = Logger.getLogger(Main.class.getName());


    //Initiate main class
    public static void main(String[] args) {
        logger.info("System started. Launching TEAMMATE...");

        //Initiate main Loop
        mainLoop:
        while (true) {
            System.out.println("\n========== WELCOME TO TEAMMATE =========== \n   An intelligent Team formation system");
            System.out.println("\n*NOTE: Organizer must upload the CSV first");

            System.out.println("\n   Let us know if you are \n  * PARTICIPANT (P) \n  * ORGANIZER (O) \n  * or enter 'Q' to exit: ");

            String choice = sc.nextLine().trim().toUpperCase();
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
        logger.info("System shutting down...");

        System.out.println("Exiting.....");
        System.out.println("Thank you for using Teammate!");
    }
}
