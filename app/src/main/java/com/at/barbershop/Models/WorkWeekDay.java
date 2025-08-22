package com.at.barbershop.Models;

public class WorkWeekDay {

    public WorkWeekDay(String weekDay, String opening, String st_bt, String end_bt,String closing){
        this.weekDay = weekDay;
        this.opening = opening;
        this.st_bt = st_bt;
        this.end_bt = end_bt;
        this.closing = closing;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    private boolean isSelected = false;

    private String weekDay;

    private String opening;

    public boolean isBreakTime() {
        return breakTime;
    }

    public void setBreakTime(boolean breakTime) {
        this.breakTime = breakTime;
    }

    boolean breakTime = false;

    public String getClosing() {
        return closing;
    }

    public void setClosing(String closing) {
        this.closing = closing;
    }

    public String getOpening() {
        return opening;
    }

    public void setOpening(String opening) {
        this.opening = opening;
    }

    public String getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(String weekDay) {
        this.weekDay = weekDay;
    }

    public String getEnd_bt() {
        return end_bt;
    }

    public void setEnd_bt(String end_bt) {
        this.end_bt = end_bt;
    }

    public String getSt_bt() {
        return st_bt;
    }

    public void setSt_bt(String st_bt) {
        this.st_bt = st_bt;
    }

    String st_bt;
    String end_bt;
    String closing;

}
