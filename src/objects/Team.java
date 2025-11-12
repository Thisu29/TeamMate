package objects;


import java.util.LinkedList;
import java.util.List;

//represent a single team in the system

public class Team {
    //variable declaration
    private String teamId;
    private List<Participant> participants;

    //constructor declaration
    public Team(String teamId) {
        this.teamId = teamId;
        this.participants = new LinkedList<>();
    }

    //getters declaration
    public void addParticipant(Participant p) {
        participants.add(p);
    }

    public String getTeamId() {
        return teamId;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

}

