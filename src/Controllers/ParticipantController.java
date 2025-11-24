package Controllers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Pattern;

public class ParticipantController {
    static Scanner scanner = new Scanner(System.in);
    private static Set<String> Partcpnt_roles = new HashSet<>(Arrays.asList("Strategist","Attacker","Defender","Supporter","Coordinator"));
    private static final Pattern email_pattern = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    //handle the survey and personality questions get from the participant
    public static void ParticipantFlow(){

        System.out.println("Welcome to the Participant Registration! \n Please fill all the details below \n");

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

    //validate Integers (public since organizerController class also uses it))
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
            if (Partcpnt_roles.contains(s)) return s;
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
