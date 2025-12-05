package Controllers;

import Models.Participant;
import Threads.SurveyThread;
import Utils.CsvUtil;
import Utils.DataStore;

import java.io.IOException;
import java.util.Scanner;
import java.util.regex.Pattern;

import java.util.logging.Logger;


public class ParticipantController {
    static Scanner sc = new Scanner(System.in);
    private static final Pattern emailPattern = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private static final String[] defaultRoles = {"Strategist", "Attacker", "Defender", "Supporter", "Coordinator"};

    private static final String[] defaultGames = {"Chess", "FIFA", "Basketball", "CS:GO", "DOTA 2", "Valorant"};


    private static final Logger logger = Logger.getLogger(ParticipantController.class.getName());


    //handle the survey and personality questions get from the participant
    public static void ParticipantFlow(){

        logger.info("Participant registration flow started.");

        System.out.println("==== Welcome to the Participant Registration! ==== \n Please fill all the details below \n");

        //check if CSV is uploaded first
        if (DataStore.loadCSVPath == null) {
            System.out.println("Please make sure Organizer has uploaded a CSV before adding participants!");
            return;
        }

        //get inputs for the registration from the participant
        try{
            String name = getNonEmpty("\nName: ");
            String email = getValidEmail("Email: ");
            String pref_game = getPreferredGame();
            int skill_level = IntInRange("Skill Level (1-10): ", 1, 10);
            String role = getRole();


            //get answers for the personality questions
            System.out.println("\n Please answer the below 5 personality questions from 1 being [strongly disagree] and 5 being [strongly agree]\n");

            int[] answers = new int[5];
            answers[0] = IntInRange("Q1: I enjoy taking the lead and guiding others during group activities: ",1,5);
            answers[1] = IntInRange("Q2: I prefer analyzing situations and coming up with strategic solutions: ",1,5);
            answers[2] = IntInRange("Q3: I work well with others and enjoy collaborative teamwork: ",1,5);
            answers[3] = IntInRange("Q4: I am calm under pressure and can help maintain team morale: ",1,5);
            answers[4] = IntInRange("Q5: I like making quick decisions and adapting in dynamic situations.: ",1,5);

            //SURVEY PROCESSING USING THREADS

            //create threat
            SurveyThread st = new SurveyThread(answers);
            st.start(); //start

            try{
                st.join(2000); //wait 2 sec to finish the thread
            } catch (InterruptedException ignored) {}

            int score = st.getScoreCalc(); //get calculated score   **seq 7.2.2

            //if thread exceed time, fallback to a default value
            if (score == -1) {
                System.out.println("Survey processing took too long! default score to 50");
                score = 50;
            }

            logger.info("Survey completed. personality score = " + score);

            //determine which type the participant is based on the score
            String type = (score >= 90) ? "Leader"
                    : (score >= 70 ? "Balanced"
                    : "Thinker");

            //create new participant object with collected data
            Participant p = new Participant(name, email, pref_game, skill_level, role, score, type);

            logger.info("Generated participant type: " + type);

            String CSVPath = DataStore.loadCSVPath; //get CSV path

            //append new participant to CSV
            try {
                CsvUtil.appendParticipantToCSV(CSVPath, p);
                System.out.println("Participant " + p.getName() + " has been successfully saved to CSV!");

                //update loaded list
                if(DataStore.loadParticipants != null) {
                    DataStore.loadParticipants.add(p);
                }

            //error handling
            }catch(IOException ioe){
                System.out.println("Failed to append participant to CSV!" + ioe.getMessage());
            }

        } catch (Exception e) {
            logger.severe("Unexpected error during participant registration: " + e.getMessage());
        }
    }

    //check for validations
    private static String getNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (!s.isEmpty() && s.matches("[A-Za-z ]+")) {
                return s;

            }
            System.out.println("Answer cannot be empty and should be a letter!");
        }
    }

    //validate Integers (public since organizerController class also uses it)
    private static int IntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            try{
                int i = Integer.parseInt(s);
                if (i < min || i > max){
                    System.out.println("Invalid Answer! value must be between " + min + " and " + max);
                } else return i;
            } catch (NumberFormatException e){
                System.out.println("Enter again");
            }
        }
    }

    //validate the email
    private static String getValidEmail(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = sc.nextLine().trim();
            if (emailPattern.matcher(s).matches()) return s;
            System.out.println("Invalid email format.");
        }
    }

    private static String getRole() {
        while (true) {
            System.out.println("\nChoose Preferred Role:");
            for (int i = 0; i < defaultRoles.length; i++) {
                System.out.println((i + 1) + ". " + defaultRoles[i]);
            }
            System.out.print("Enter choice (1–5): ");

            String input = sc.nextLine().trim();

            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= defaultRoles.length) {
                    return defaultRoles[choice - 1];
                }
            } catch (NumberFormatException ignored) {}

            System.out.println("Invalid choice! Please enter a number between 1–5.");
        }
    }


    private static String getPreferredGame() {
        while (true) {
            System.out.println("\nChoose Preferred Game:");
            for (int i = 0; i < defaultGames.length; i++) {
                System.out.println((i + 1) + ". " + defaultGames[i]);
            }
            System.out.print("Enter choice (1–6): ");

            String input = sc.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= defaultGames.length) {
                    return defaultGames[choice - 1];
                }
            } catch (NumberFormatException ignored) {}

            System.out.println("Invalid choice! Please enter a number between 1–6.");
        }
    }


}
