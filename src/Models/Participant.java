package Models;

public class Participant implements Comparable<Participant> {

    //declare idCounter
    private static int idCounter = 0;

    //declare attributes
    private final String id;
    private final String name;
    private final String email;
    private final String preferredGame;
    private final int skillLevel;
    private final String preferredRole;
    private final int personalityScore;
    private final String personalityType;

    //declare constructor
    public Participant(String id, String name, String email, String preferredGame,
                       int skillLevel, String preferredRole, int personalityScore, String personalityType) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.preferredGame = preferredGame;
        this.skillLevel = skillLevel;
        this.preferredRole = preferredRole;
        this.personalityScore = personalityScore;
        this.personalityType = personalityType;

        updateIdCounter(id); //update ID counter
    }

    //declare constructor when new participants are added
    public Participant(String name, String email, String preferredGame,
                       int skillLevel, String preferredRole,
                       int personalityScore, String personalityType) {

        //Generate new ID
        this(generateNewId(), name, email, preferredGame, skillLevel,preferredRole, personalityScore, personalityType);
    }


    //method to generate new ID
    private static String generateNewId() {
        idCounter++;
        return String.format("P%03d", idCounter);
    }


    //Update static counter when reading older IDs from CSV
    public static void updateIdCounter(String id) {
        if (id != null && id.startsWith("P")) {
            try{
                int i = Integer.parseInt(id.substring(1));

                if (i > idCounter) {
                    idCounter = i;
                }
            } catch (NumberFormatException ignored) {}
        }
    }

    //initialize getters
    public String getId() {
        return id;
    }
    public String getName() {
        return name;
    }

    public String getPreferredGame() {
        return preferredGame;
    }
    public int getSkillLevel() {
        return skillLevel;
    }
    public String getPreferredRole() {
        return preferredRole;
    }
    public int getPersonalityScore() {
        return personalityScore;
    }
    public String getPersonalityType() {
        return personalityType;
    }

    //to string method
    @Override
    public String toString() {
        return String.format("%s\t%s\t%s\t%s\t%d\t%s\t%d\t%s", id, name, email, preferredGame, skillLevel, preferredRole, personalityScore, personalityType);
    }

    //declare CompareTo method
    @Override
    public int compareTo(Participant o) {

        //first compare by skill level (higher skill appear first)
        int cmp = Integer.compare(this.skillLevel, o.skillLevel);
        if (cmp != 0) return cmp;

        //check if skill level is equal, if yes compare personality score
        cmp = Integer.compare(this.personalityScore, o.personalityScore);
        if (cmp != 0) return cmp;

        //if both are equal compare ID
        return this.id.compareTo(o.id);
    }

    public String toCsvLine() {
        return String.join(",",
                id,
                escapeCsv(name),
                escapeCsv(email),
                escapeCsv(preferredGame),
                String.valueOf(skillLevel),
                escapeCsv(preferredRole),
                String.valueOf(personalityScore),
                escapeCsv(personalityType)
        );
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
}
