package Strategy;

import Controllers.ParticipantController;
import Models.Participant;
import Models.Team;
import Utils.DataStore;

import java.util.*;

public class TeamFormation implements TeamFormationStrategy {

    //declare max no. of members allowed from the same game in 1 team
    private static final int maxPerGame = 2;

    @Override
    public List<Team> formTeams(List<Participant> participants, int teamSize) throws Exception {

        DataStore.unassignedParticipants = new ArrayList<>();

        //validate participant list
        if (participants == null || participants.isEmpty()) return Collections.emptyList();

        //shuffle participants in order to keep fairness
        Collections.shuffle(participants);


        //separate personality types
        List<Participant> leaders = new ArrayList<>();
        List<Participant> thinkers = new ArrayList<>();
        List<Participant> balanced = new ArrayList<>();

        //loop through every participant and add them to related array
        for (Participant p : participants) {
            switch (p.getPersonalityType()) {
                case "Leader": leaders.add(p); break;
                case "Thinker": thinkers.add(p); break;
                default: balanced.add(p); break;
            }
        }





    }

}
