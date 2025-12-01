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

        //create empty team objects
        List<Team> teams = new ArrayList<>();
        for (int i = 0; i < numOfTeams; i++)
            teams.add(new Team(i + 1));

        //teams with minimum leaser and relative participants for teams
        int numOfTeams = Math.min(leaders.size(), participants.size() / teamSize);

        //if not in a group add them to unassigned participants
        if (numOfTeams <= 0) {
            DataStore.unassignedParticipants.addAll(participants);
            return new ArrayList<>();
        }

        //--make sure each team has exactly 1 leader
        for (int i = 0; i < numOfTeams; i++) {
            teams.get(i).add(leaders.get(i));
        }

        //--assign thinkers 1-2 per team
        int teamIndex = 0; //start from team 1 (ind 0)
        List<Participant> remainingThinkers = new ArrayList<>(); //arrayList to store remaining thinkers

        //loop through each thinker in participants
        for (Participant th : thinkers) {
            Team t = teams.get(teamIndex); //pick the current team

            //check how many thinker are already in current team
            long currentTeam = t.personalityCount().getOrDefault("Thinker", 0L);

            //check if thinkers are < 2 and has space
            if (currentTeam < 2 && t.getMembers().size() < teamSize) {
                t.add(th);
            } else {
                remainingThinkers.add(th); //save thinkers for later in array
            }
            teamIndex = (teamIndex + 1) % numOfTeams; //move to next team
        }

        //build balanced (pool) teams to maintain average players
        balanced.addAll(remainingThinkers);

        balanced.sort((a,b) -> b.getSkillLevel() - a.getSkillLevel());
        List<Participant> remainingBalanced = new ArrayList<>();

        //declare pointers: left and right
        int left = 0, right = balanced.size() - 1;
        while (left <= right) {
            if (left == right) remainingBalanced.add(balanced.get(left));
            else {
                remainingBalanced.add(balanced.get(left));
                remainingBalanced.add(balanced.get(right));
            }
            //move pointers inward
            left++;
            right--;
        }
        balanced = remainingBalanced;





    }

}
