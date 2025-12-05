package Strategy;

import Models.Participant;
import Models.Team;

import java.util.List;

//from teams according to the given participants and the team size
public interface TeamFormationStrategy {
    List<Team> formTeams(List<Participant> participants, int teamSize) //seq 2.2.1
    throws Exception;
}
