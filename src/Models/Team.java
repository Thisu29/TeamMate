package Models;


import java.util.ArrayList;
import java.util.List;

//represent a single team in the system

public class Team {
    //variable declaration
    private final int teamId;

    //list of participants in the team
    private final List<Participant> members = new ArrayList<>();

    //constructor declaration
    public Team(int teamId) {this.teamId = teamId; }

    public int getTeamId() {
        return teamId;
    }

    public List<Participant> getMembers() {
        return members;
    }

    //getters declaration
    public void addParticipant(Participant p) {
        members.add(p);
    }





}

