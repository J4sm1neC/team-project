package InterfaceAdapter.FillQuestionnaire;

import InterfaceAdapter.State;

public class FillQuestionnaireState implements State{
    private String workHabit = "";
    private String favDrink = "";
    private String eveningHabit = "";
    private String favConvo = "";
    private String favDestination = "";
    private String sleepHabit = "";
    private String milkCereal = "";
    private String fillQuestionnaireError;

    public String getWorkHabit() {
        return workHabit;
    }

    public void setWorkHabit(String workHabit) {
        this.workHabit = workHabit;
    }

    public String getFavDrink() {
        return favDrink;
    }

    public void setFavDrink(String favDrink) {
        this.favDrink = favDrink;
    }

    public String getEveningHabit() {
        return eveningHabit;
    }

    public void setEveningHabit(String eveningHabit) {
        this.eveningHabit = eveningHabit;
    }

    public String getFavConvo() {
        return favConvo;
    }

    public void setFavConvo(String favConvo) {
        this.favConvo = favConvo;
    }

    public String getFavDestination() {
        return favDestination;
    }

    public void setFavDestination(String favDestination) {
        this.favDestination = favDestination;
    }

    public String getSleepHabit() {
        return sleepHabit;
    }

    public void setSleepHabit(String sleepHabit) {
        this.sleepHabit = sleepHabit;
    }

    public String getMilkCereal() {
        return milkCereal;
    }

    public void setMilkCereal(String milkCereal) {
        this.milkCereal = milkCereal;
    }

    public String getFillQuestionnaireError() {
        return fillQuestionnaireError;
    }

    public void setFillQuestionnaireError(String fillQuestionnaireError) {
        this.fillQuestionnaireError = fillQuestionnaireError;
    }
}
