package Controllers;

import java.util.Scanner;

public class OrganizerController {

    static Scanner scanner = new Scanner(System.in);

    //print organizer menu
    public static void OrganizerFlow(){
        while(true){
            System.out.println("\nWelcome!!");
            System.out.println("1. Upload CSV");
            System.out.println("2. Form Teams");
            System.out.println("3. View Formed Teams");
            System.out.println("4. Save formed teams to CSV");
            System.out.println("5. Go back to main");
            String option = scanner.nextLine().trim();
        }
    }
}
