package Threads;

//Thread responsible for processing participant survey answers and
//calculate personality score

public class SurveyThread extends Thread{

    //store answers
    private final int[] surveyAnswers;

    //variable to calculate the score
    private int scoreCalc = -1;   //-1 = not calculated yet

    //create new survey thread with the provided answers
    public SurveyThread(int[] surveyAnswers) {
        this.surveyAnswers = surveyAnswers;
    }

    //run survey processing
    @Override
    public void run() {  //seq 5.1
        try {
            Thread.sleep(200); //simulate processing time
            int total = 0;

            //add all the answers in a loop
            for (int answer : surveyAnswers) total += answer;
            scoreCalc = total * 4;
        } catch (Exception ignored) {}
    }

    //return score after thread completes
    public int getScoreCalc() {
        return scoreCalc;
    } //seq 5.2
}
