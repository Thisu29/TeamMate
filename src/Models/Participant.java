package Models;

public class Participant implements Comparable<Participant> {

    //declare idCounter
    private static int idCounter = 0;

    //declare attributes
    private String id;
    private String name;
    private String email;
    private String preferredGame;
    private int skillLevel;
    private String preferredRole;
    private int personalityScore;
    private String personalityType;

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

        //update ID counter
        updateIdCounter(id);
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

    public String getEmail() {
        return email;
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

    //Initialize setters
    public void setId(String id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPreferredGame(String preferredGame) {
        this.preferredGame = preferredGame;
    }
    public void setSkillLevel(int skillLevel) {
        this.skillLevel = skillLevel;
    }
    public void setPreferredRole(String preferredRole) {
        this.preferredRole = preferredRole;
    }
    public void setPersonalityScore(int personalityScore) {
        this.personalityScore = personalityScore;
    }
    public void setPersonalityType(String personalityType) {
        this.personalityType = personalityType;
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
