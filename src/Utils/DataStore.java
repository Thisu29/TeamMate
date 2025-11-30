package Utils;

import Models.Participant;
import Models.Team;

import java.util.ArrayList;
import java.util.List;

//store all the Lists used in Controllers
public class DataStore {

    //store the participant list loaded from CSV
    public static List<Participant>loadParticipants = null;

    //store the recently formed teams
    public static List<Team> loadFormedTeams = null;

    //store the file path of the CSV used when loading participants
    public static String loadCSVPath = null;

    //store all the unassigned participants
    public static List<Participant> unassignedParticipants = new ArrayList<>();

}
