package Threads;

import Models.Participant;
import Models.Team;
import Strategy.TeamFormationStrategy;

import java.util.List;

public class TeamFormationThread extends Thread{


    private final List<Participant> participants;
    private final TeamFormationStrategy strategy;
    private final int teamSize; // team size according to use
    private List<Team> finalResult;  //final list of teams

    //constructor declaration
    public TeamFormationThread(List<Participant> participants, int teamSize, TeamFormationStrategy strategy) {
        this.participants = participants;
        this.teamSize = teamSize;
        this.strategy = strategy;
    }

    //execute team formation logic
    @Override
    public void run() {
        try {
            finalResult = strategy.formTeams(participants, teamSize);
        } catch (Exception e) {
            System.out.println("Error when forming teams: " + e.getMessage());
        }
    }

    //get final result after thread finish
    public List<Team> getFinalResult() {

        return finalResult;
    }




}
