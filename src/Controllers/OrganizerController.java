package Controllers;

import Models.Participant;
import Utils.CsvUtil;
import Utils.DataStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class OrganizerController {

    static Scanner scanner = new Scanner(System.in);

    //Handle the organizer menu
    public static void OrganizerFlow(){
        while(true){
            System.out.println("\nWelcome!!");
            System.out.println("1. Upload CSV");
            System.out.println("2. Form Teams");
            System.out.println("3. View Formed Teams");
            System.out.println("4. Save formed teams to CSV");
            System.out.println("5. Go back to main");
            System.out.println("Enter your choice: ");
            String option = scanner.nextLine().trim();

            switch (option){

                //OPTION 01: Load participants from CSV
                case "1":
                    System.out.println("Enter CSV file path to load participants: ");
                    String file_path = scanner.nextLine().trim();

                    try{
                        //load participants using the CSV utility
                        List<Participant> loaded = CsvUtil.loadParticipantsFrmCSV(file_path);

                        //store participants (in an array list) and the file path
                        DataStore.loadParticipants = new ArrayList<>(loaded);
                        DataStore.loadCSVPath = file_path;

                        System.out.println("Loaded participants from CSV " + DataStore.loadParticipants.size());
                    } catch (IOException ioe) {
                        System.out.println("Error when loading CSV, please try again" + ioe.getMessage());
                    }
                    break;
            }
        }
    }
}
