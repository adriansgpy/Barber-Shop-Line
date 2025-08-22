package com.at.barbershop.Models;

public class ItemBarberVQ {

    String number;
    String status;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    String name;

    boolean inService = false;

    public boolean isInService() {
        return inService;
    }

    public void setInService(boolean inService) {
        this.inService = inService;
    }

    public String getCkt() {
        return ckt;
    }

    public void setCkt(String ckt) {
        this.ckt = ckt;
    }

    String ckt = "---";



    boolean isOnline, gotNotified, hasChecked, sawNotification;

    public void setOnline(boolean online) {
        isOnline = online;
    }

    public void setGotNotified(boolean gotNotified) {
        this.gotNotified = gotNotified;
    }

    public void setSawNotification(boolean sawNotification) {
        this.sawNotification = sawNotification;
    }

    public void setHasChecked(boolean hasChecked) {
        this.hasChecked = hasChecked;
    }

    public boolean isOnline() {
        return isOnline;
    }

    public boolean isGotNotified() {
        return gotNotified;
    }

    public boolean isHasChecked() {
        return hasChecked;
    }

    public boolean isSawNotification() {
        return sawNotification;
    }

    public long getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(long remainingTime) {
        this.remainingTime = remainingTime;
    }

    private long remainingTime;

    public ItemBarberVQ(String n, String s, String t, boolean online, boolean hasChecked, boolean hasSeen, boolean hasNotified, String ct){
        this.number = n;
        this.status = s;
        this.ckt = ct;
        this.timer = t;
        this.sawNotification = hasSeen;
        this.isOnline = online;
        this.hasChecked = hasChecked;
        this.gotNotified= hasNotified;
    }


    private boolean isTimerRunning;

    public boolean isTimerRunningCkt() {
        return isTimerRunningCkt;
    }

    public void setTimerRunningCkt(boolean timerRunningCkt) {
        isTimerRunningCkt = timerRunningCkt;
    }

    private boolean isTimerRunningCkt;

    public boolean isTimerRunning() {
        return isTimerRunning;
    }

    public void setTimerRunning(boolean timerRunning) {
        isTimerRunning = timerRunning;
    }

    public ItemBarberVQ(){}

    public String getTimer() {
        return timer;
    }

    public void setTimer(String timer) {
        this.timer = timer;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    String timer;
    String id;
}
