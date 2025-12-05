package Models;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

//represent a single team in the system
public class Team {
    private int teamId;

    //list of participants in the team
    private final List<Participant> members = new ArrayList<>();

    //constructor declaration
    public Team(int teamId) {this.teamId = teamId; }
    public List<Participant> getMembers() {
        return members;
    }

    //add a participant to the team
    public void add(Participant p) {
        members.add(p);
    }

    //setter
    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    //calculate average skill level of all participants in the team
    public double averageSkill() {
        if (members.isEmpty()) return 0.0;
        return members.stream() //convert list to a stream
                .mapToInt(Participant::getSkillLevel)//convert each participant to int value
                .average()
                .orElse(0.0); //if team is empty return 0.0
    }

    //count how many participants belong to each preferred role
    public Map<String, Long> prefRoleCount() {
        return members.stream()
                .collect(Collectors.groupingBy(Participant::getPreferredRole, //group by role
                Collectors.counting())
        );
    }

    //count how many participants prefer each game
    public Map<String, Long> prefGameCount() {
        return members.stream()
                .collect(Collectors.groupingBy(Participant::getPreferredGame, //group by game
                Collectors.counting())
        );
    }

    //count how many participants belong to each personality type
    public Map<String, Long> personalityCount() {
        return members.stream()
                .collect(Collectors.groupingBy(Participant::getPersonalityType, //group by personality type
                Collectors.counting()))
        ;
    }

    //show teams after formation including each members details
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Team: ").append(teamId).append("\n Average skill:").append(String.format("%.2f", averageSkill()))
                .append("\n\n");

        //print for each member
        for (Participant p : members) {
            sb.append(" ")
                    .append(p.getId()).append(" | ").append(p.getName())
                    .append(" | Skill level: ").append(p.getSkillLevel())
                    .append(" | Game type: ").append(p.getPreferredGame())
                    .append(" | Role: ").append(p.getPreferredRole())
                    .append(" | ").append(p.getPersonalityType())
                    .append(" (").append(p.getPersonalityScore()).append(")\n")
            ;
        }
        return sb.toString();
    }

    public String toCsvLine() {
        StringBuilder sb = new StringBuilder();
        for (Participant p : members) {
            sb.append(teamId).append(",")
                    .append(p.toCsvLine()).append("\n");
        }
        return sb.toString();
    }
}

