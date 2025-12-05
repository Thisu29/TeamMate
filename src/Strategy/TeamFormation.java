package Strategy;

import Models.Participant;
import Models.Team;
import Utils.DataStore;

import java.util.*;

public class TeamFormation implements TeamFormationStrategy {

    //declare max no. of members allowed from the same game in 1 team
    private static final int maxPerGame = 2;

    @Override
    public List<Team> formTeams(List<Participant> participants, int teamSize) {  //seq 2.2.1

        DataStore.unassignedParticipants = new ArrayList<>();

        //validate participant list
        if (participants == null || participants.isEmpty()) return Collections.emptyList();

        //shuffle participants in order to keep fairness
        Collections.shuffle(participants);
        participants.sort(Collections.reverseOrder());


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


        //teams with minimum leaser and relative participants for teams
        int numOfTeams = Math.min(leaders.size(), participants.size() / teamSize);

        //if not in a group add them to unassigned participants
        if (numOfTeams <= 0) {
            DataStore.unassignedParticipants.addAll(participants);
            return new ArrayList<>();
        }

        //create empty team objects
        List<Team> teams = new ArrayList<>();
        for (int i = 0; i < numOfTeams; i++)
            teams.add(new Team(i + 1));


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


        //fill remaining slots
        List<Participant> remaining = new ArrayList<>();

        for (Participant p : balanced) {
            boolean isPlaced = false;

            teams.sort(Comparator.comparingDouble(Team :: averageSkill));

            for (Team t : teams) {
                if (t.getMembers().size() < teamSize && passCondition(t, p)) {
                    t.add(p);
                    isPlaced = true;
                    break;
                }
            }
            if (!isPlaced) remaining.add(p);
        }
        DataStore.unassignedParticipants.addAll(remaining);

        //check and keep fully valid teams only
        List <Team> finalTeams = new ArrayList<>();

        for (Team t : teams) {
            if (isValidTeam(t, teamSize)) {
                finalTeams.add(t);
            }else{
                DataStore.unassignedParticipants.addAll(t.getMembers());
            }
        }

        //number final team IDS correctly
        for (int i = 0; i < finalTeams.size(); i++) {
            finalTeams.get(i).setTeamId(i + 1);
        }

        for (int i = numOfTeams; i < leaders.size(); i++)
            DataStore.unassignedParticipants.add(leaders.get(i));

        return finalTeams;
    }

    //CHECK CONDITIONS
    private boolean passCondition(Team t, Participant p) {
        Map<String, Long> games = t.prefGameCount();

        if (p.getPersonalityType().equals("Thinker")) {
            long th = t.personalityCount().getOrDefault("Thinker", 0L);
            if (th >=2) return false;
        }

        if (games.getOrDefault(p.getPreferredGame(), 0L) >= maxPerGame)
            return false;

        return true;
    }

    //===STRUCTURE VALIDATIONS
    private boolean isValidTeam(Team t, int teamSize) {

        //team must be full (user given size)
        if(t.getMembers().size() != teamSize) return false;

        //must have exactly one leader
        long leaders = t.personalityCount().getOrDefault("Leader", 0L);
        if (leaders != 1) return false;

        //must have 2 or less than thinkers
        long thinkers = t.personalityCount().getOrDefault("Thinker", 0L);
        if (thinkers > 2) return false;

        //must have 2 different preferred roles
        Map<String, Long> roles = t.prefRoleCount();
        if (roles.size() <2) return false;

        //roles cannot dominate whole team
        for (long x : roles.values()) {
            if (x > teamSize - 1) return false;
        }
        return true;
    }
}
