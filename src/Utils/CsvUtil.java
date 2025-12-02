package Utils;

import Models.Participant;
import Models.Team;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;


public class CsvUtil {

    //method used to load participants from CSV
    public static List<Participant> loadParticipantsFrmCSV(String path) throws IOException {

        //create a list to store participants from the CSV
        List<Participant> list = new ArrayList<>();
        Path p = Paths.get(path);

        if (!Files.exists(p))
            throw new FileNotFoundException("sorry! CSV file not found: " + path);

        try (BufferedReader br = Files.newBufferedReader(p)){
            String header = br.readLine();
            if (header == null)
                return list;

            String line;
            //read each row in the CSV
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; //ignore blank lines

                //convert each CSV row to Participant objects
                Participant parsed = parseLine(line);

                if (parsed != null) {
                    Participant.updateIdCounter(parsed.getId()); //update ID counter
                    list.add(parsed);//add participant to list
                }
            }
        }
        return list;
    }

    //---Parse one CSV row into Participant object
    private static Participant parseLine(String line){

        //split the row into columns
        List<String> columns = splitCsvLine(line);

        //check if every row has 8 columns, if not ignore
        if (columns.size() <8) {
            System.out.println("Skipping invalid row (not enough columns): " + line);
            return null;
        }

        //extract each field from CSV
        String id = columns.get(0).trim();
        String name = columns.get(1).trim();
        String email = columns.get(2).trim();
        String preferredGame = columns.get(3).trim();
        String skillLevel = columns.get(4).trim();
        String preferredRole = columns.get(5).trim();
        String PersonalityScore = columns.get(6).trim();
        String personalityType = columns.get(7).trim();

        //VARIABLE VALIDATION---
        //validate ID format
        if (!id.matches("P\\d+")) {
            System.out.println("Skipping invalid row: " + line);
            return null;
        }

        //validate name (check if field is empty)
        if (name.isEmpty()) {
            System.out.println("Skipping invalid row: " + line);
        }

        //validate email format
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            System.out.println("Skipping invalid row because of invalid email: " + line);
            return null;
        }

        //check if field is empty
        if (preferredGame.isEmpty()) {
            System.out.println("Skipping invalid row: " + line);
            return null;
        }

        //check if skill level is an integer and within 1-10 range
        int skill;
        try{
            skill =Integer.parseInt(skillLevel);
            if (skill <1 || skill >10) throw new Exception();
        } catch (Exception e){
            System.out.println("Skipping invalid row...skill level not in range: " + line);
            return null;
        }

        //check if the role is valid
        Set<String> validRoles = new HashSet<>(Arrays.asList("Strategist", "Attacker", "Defender", "Supporter", "Coordinator"));
        if (!validRoles.contains(preferredRole)){
            System.out.println("Skipping invalid row: " + line);
            return null;
        }

        //validate PersonalityScore if it's an integer and within range
        int score;
        try{
            score =Integer.parseInt(PersonalityScore);
            if (score < 0 || score >100) throw new Exception();
        } catch (Exception e){
            System.out.println("Skipping row because of invalid personality score: " + line);
            return null;
        }

        //validate personality type
        if (!personalityType.equals("Leader") && !personalityType.equals("Balanced") && !personalityType.equals("Thinker")){
            System.out.println("Skipping row because of invalid personality type: " + line);
            return null;
        }

        //create whole participant
        return new Participant(id, name, email, preferredGame, skill, preferredRole,score, personalityType);
    }



    //---split CSV row into fields using quotes (")
    private static List<String> splitCsvLine(String line){

        //declare list
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder(); //store current field characters
        boolean inQuotes = false;  //not inside quoted text

        //loop over every character in a row
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            //check if quotes are there
            if (c == '"') {
                inQuotes = !inQuotes;
                continue;
            }

            //if there is a comma outside quotes, mark as the end of the current field
            if (c == ',' && !inQuotes) {
                parts.add(current.toString());
                current.setLength(0); //reset

            } else {
                current.append(c); //else build the current field
            }
        }
        //add the last field
        parts.add(current.toString());
        return parts;
    }

    //---Append participant to CSV
    public static void appendParticipantToCSV(String path, Participant p) throws IOException {
        boolean exists = Files.exists(Paths.get(path));
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, true))) {

            if (!exists) {
                bw.write("ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType\n");
            }
            //write participant row
            bw.write(p.toCsvLine());
            bw.write("\n");
            bw.flush();
        }
    }

    //---Save teams to CSV
    public static void saveTeamsToCsv(String path, List<Team> teams) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(path, true))) {

            //write the header
            bw.write("TeamID,ID,Name,Email,PreferredGame,SkillLevel,PreferredRole,PersonalityScore,PersonalityType\n");
            for (Team t : teams) {
                bw.write(t.toCsvLine());
            }
        }
    }
}
