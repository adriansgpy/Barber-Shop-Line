package com.at.barbershop.Models;

import java.util.ArrayList;

public class BarberShopModel {

    String barbershopName;
    String address;
    boolean online = true;

    public int getQueueCount() {
        return queueCount;
    }

    public void setQueueCount(int queueCount) {
        this.queueCount = queueCount;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    int queueCount = 0;
    int maxCount = 0;


    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        this.open = open;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    boolean open = true;

    String barbershopDescription;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    String password;

    String pix;

    public String getPix() {
        return pix;
    }

    public void setPix(String pix) {
        this.pix = pix;
    }

    String barberDescription;

    public String getBarberName() {
        return barberName;
    }

    public void setBarberName(String barberName) {
        this.barberName = barberName;
    }

    public String getBarberEmail() {
        return barberEmail;
    }

    public void setBarberEmail(String barberEmail) {
        this.barberEmail = barberEmail;
    }

    public ArrayList<WorkWeekDay> getWorkDays() {
        return workDays;
    }

    public void setWorkDays(ArrayList<WorkWeekDay> workDays) {
        this.workDays = workDays;
    }

    public String getBarbershopDescription() {
        return barbershopDescription;
    }

    public void setBarbershopDescription(String barbershopDescription) {
        this.barbershopDescription = barbershopDescription;
    }

    public String getBarberDescription() {
        return barberDescription;
    }

    public void setBarberDescription(String barberDescription) {
        this.barberDescription = barberDescription;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBarbershopName() {
        return barbershopName;
    }

    public void setBarbershopName(String barbershopName) {
        this.barbershopName = barbershopName;
    }

    String barberName;
    String barberEmail;


    ArrayList<WorkWeekDay> workDays;

}
