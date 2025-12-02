package Controllers;

import Models.Participant;
import Threads.SurveyThread;
import Utils.CsvUtil;
import Utils.DataStore;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Pattern;

public class ParticipantController {
    static Scanner scanner = new Scanner(System.in);
    private static Set<String> Participant_roles = new HashSet<>(Arrays.asList("Strategist","Attacker","Defender","Supporter","Coordinator"));
    private static final Pattern email_pattern = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    //handle the survey and personality questions get from the participant
    public static void ParticipantFlow(){

        System.out.println("==== Welcome to the Participant Registration! ==== \n Please fill all the details below \n");

        //check if CSV is uploaded first
        if (DataStore.loadCSVPath == null) {
            System.out.println("Please make sure Organizer has uploaded a CSV before adding participants!");
            return;
        }

        //get inputs for the registration from the participant
        try{
            String name = promptNonEmpty("\nName: ");
            String email = promptValidEmail("Email: ");
            String pref_game = promptNonEmpty("Preferred game: ");
            int skill_level = IntInRange("Skill Level (1-10): ", 1, 10);
            String role = promptRole("Preferred Role (Strategist, Attacker, Defender, Supporter, Coordinator: ");

            //get answers for the personality questions
            System.out.println("\n Please answer the below 5 personality questions");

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

            int score = st.getScoreCalc(); //get calculated score

            //if thread exceed time, fallback to a default value
            if (score == -1) {
                System.out.println("Survey processing took too long! default score to 50");
                score = 50;
            }

            //determine which type the participant is based on the score
            String type = (score >= 90) ? "Leader"
                    : (score >= 70 ? "Balanced"
                    : "Thinker");

            //create new participant object with collected data
            Participant p = new Participant(name, email, pref_game, skill_level, role, score, type);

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
            }catch(Exception ioe){
                System.out.println("Failed to append participant to CSV!");
            }

        } catch (Exception e) {
            System.out.println("Error during participant registration: " + e.getMessage());
        }
    }

    //check for validations
    private static String promptNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) return s;{
                System.out.println("Answer cannot be empty!");
            }
        }
    }

    //validate Integers (public since organizerController class also uses it)
    public static int IntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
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

    //validate participant roles
    private static String promptRole (String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
            if (Participant_roles.contains(s)) return s;
            System.out.println("Invalid Role! Please enter Valid roles only");

        }
    }

    //validate the email
    private static String promptValidEmail(String prompt) {
        while (true) {
            System.out.print(prompt + " ");
            String s = scanner.nextLine().trim();
            if (email_pattern.matcher(s).matches()) return s;
            System.out.println("Invalid email format.");
        }
    }
}
