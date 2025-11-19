package Controllers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.regex.Pattern;

public class ParticipantController {
    static Scanner scanner = new Scanner(System.in);
    private static Set<String> P_roles = new HashSet<>(Arrays.asList("Strategist","Attacker","Defender","Supporter","Coordinator"));
    private static final Pattern email_pattern = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    //handle the survey and personality questions get from the participant
    public static void ParticipantFlow(){

        System.out.println("Welcome to the Participant Registration! \n Please fill all the details below \n");
        
        //get inputs for the registration from the participant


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

    //validate Integers
    private static int IntInRange(String prompt, int min, int max) {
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
            if (P_roles.contains(s)) return s;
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
