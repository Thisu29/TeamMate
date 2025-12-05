package Controllers;

import Models.Participant;
import Models.Team;
import Strategy.TeamFormation;
import Threads.TeamFormationThread;
import Utils.CsvUtil;
import Utils.DataStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import java.util.logging.Logger;



public class OrganizerController {

    static Scanner sc = new Scanner(System.in);
    private static final Logger logger = Logger.getLogger(OrganizerController.class.getName());


    //Handle the organizer menu
    public static void OrganizerFlow(){ //seq 1
        while(true){
            System.out.println("\nWelcome!! \n");
            System.out.println("1. Upload CSV");
            System.out.println("2. Form Teams");
            System.out.println("3. View Formed Teams");  //seq 2
            System.out.println("4. Save formed teams to CSV");
            System.out.println("5. View unassigned participants");
            System.out.println("\n6. Go back to main \n");
            System.out.println("Enter your choice: ");
            String option = sc.nextLine().trim();

            switch (option){

                //OPTION 01: Load participants from CSV
                case "1":
                    logger.info("CSV upload initiated by user.");

                    while (true){
                        System.out.println("Enter CSV file path to load participants: ");
                        String file_path = sc.nextLine().trim();

                        try{
                            //load participants using the CSV utility
                            List<Participant> loaded = CsvUtil.loadParticipantsFrmCSV(file_path); // seq 2.1
                            //store participants (in an array list) and the file path
                            DataStore.loadParticipants = new ArrayList<>(loaded); //seq 2.2
                            DataStore.loadCSVPath = file_path; //seq 2.3

                            logger.info("CSV upload successful. Loaded ");

                            System.out.println("Loaded participants from CSV: " + DataStore.loadParticipants.size());
                            break;
                        } catch (IOException ioe) {
                            logger.warning("CSV upload failed. Path: " + file_path + ". Error: " + ioe.getMessage());
                            System.out.println("Error when loading CSV, please try again" + ioe.getMessage());
                        }
                    }
                    break;

                //OPTION 02: Form Teams using CSV
                case "2":
                    //first check if the CSV is loaded
                    if (DataStore.loadParticipants == null || DataStore.loadParticipants.isEmpty()){  //seq 2.1
                        System.out.println("No participants to load! Upload CSV first"); //seq 2.2
                        break;
                    }

                    //get team size from the user with validations
                    int teamSize = IntInRange("Enter the team size: ", 1,100); //seq 2.3
                    System.out.println("Forming Teams....");

                    //create a new thread to handle team formation process
                    TeamFormationThread tft = new TeamFormationThread(  //seq 2.4
                            new ArrayList<>(DataStore.loadParticipants), teamSize,
                            new TeamFormation()
                    );

                    tft.start(); //seq 2.5

                    try {
                        tft.join(10000); //wait 10 seconds max for thread to finish
                    } catch (InterruptedException ignored) {}

                    //get final from the thread
                    DataStore.loadFormedTeams =tft.getFinalResult();

                    //check if teams were formed and let the user know
                    if (DataStore.loadFormedTeams == null) {
                        logger.warning("Team formation failed or timed out.");
                        System.out.println("Team formation failed or timed out.");
                    }else {
                        logger.info("Team formation completed successfully. Total teams: " + DataStore.loadFormedTeams.size());
                        System.out.println(DataStore.loadFormedTeams.size() + " Teams formed successfully");
                    }
                    break;

                    //OPTION 03: VIEW FORMED TEAMS
                case "3":
                //check if teams are formed to view
                    if (DataStore.loadFormedTeams == null){ //seq 2.1
                        System.out.println("No teams formed yet. Use option 2 to form teams!");
                    } else {
                        for (Team t : DataStore.loadFormedTeams) {
                            System.out.println(t); //print each team
                        }
                    }
                    break;

                //OPTION 04: SAVE FORMED TEAMS TO CSV
                case "4":
                    //check if teams are formed to save
                    if (DataStore.loadFormedTeams == null){
                        System.out.println("No teams to save yet. Use option 2 to form teams!");
                    } else {
                        //get user desired path to save CSV
                        System.out.println("Enter path for formed teams CSV to save: ");
                        String out = sc.nextLine().trim();

                        //validate file path
                        if(out.isEmpty()){
                            System.out.println("Invalid path! try again");
                            break;
                        }
                        try {
                            logger.info("Saving formed teams to CSV at: " + out);

                            //call CSV Util method to save CSV
                            CsvUtil.saveTeamsToCsv(out, DataStore.loadFormedTeams);
                            System.out.println("\nTeams saved successfully to " + out);
                        } catch (IOException ioe){
                            logger.severe("Error saving teams to CSV: " + ioe.getMessage());

                            System.out.println("\nError when saving teams to CSV: " + ioe.getMessage());
                        }
                    }
                    break;

                //OPTION 05: VIEW PARTICIPANT WHO WERE NOT ASSIGNED
                case "5":
                    if (DataStore.loadFormedTeams == null){
                        System.out.println("No teams  were formed yet. Use option 2 to form teams!");
                    } else {
                        if (DataStore.unassignedParticipants.isEmpty())
                            System.out.println("No assigned participants to view!");
                        else {
                            //show unassigned participants
                            logger.info("Displaying " + DataStore.unassignedParticipants.size() + " unassigned participants.");

                            System.out.println("\n UNASSIGNED PARTICIPANTS: ");
                            for (Participant p : DataStore.unassignedParticipants) {
                                System.out.println(p);
                            }
                        }
                    }
                    break;

                //OPTION 06: EXIT ORGANIZER MENU AND GO BACK
                case "6":
                    return; //exit

                default:
                    System.out.println("Invalid choice! please try again");

            }
        }
    }

    //helper method to validate user prompt
    private static int IntInRange(String prompt, int min, int max){
        while (true){
            System.out.println(prompt + " ");
            String s = sc.nextLine().trim();

            try{
                int num = Integer.parseInt(s);

                //check if entered value is within range
                if (num < min || num > max) {
                    System.out.println("sorry! value must be between" + min + " and " + max);
                } else return num;
            } catch (NumberFormatException e){
                System.out.println("Enter again: ");
            }
        }
    }
}
