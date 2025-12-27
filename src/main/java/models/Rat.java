package models;

import screens.dialogs.EventLog;

import java.util.ArrayList;
import java.util.List;

public class Rat {

    private int hungerLevel = 5;
    private int happinessLevel = 5;
    private int cleannessLevel = 5;
    private int energyLevel = 5;
    private Clothes clothes = Clothes.NONE;
    private final List<Clothes> boughtClothes = new ArrayList<>(List.of(Clothes.NONE));

    public int getHungerLevel() {
        return hungerLevel;
    }

    public int getHappinessLevel() {
        return happinessLevel;
    }

    public int getCleannessLevel() {
        return cleannessLevel;
    }

    public int getEnergyLevel() {
        return energyLevel;
    }

    public Clothes getClothes() {
        return clothes;
    }

    public void setHungerLevel(int hungerLevel) {
        if (hungerLevel >= 0) this.hungerLevel = hungerLevel;
    }

    public void setHappinessLevel(int happinessLevel) {
        if (happinessLevel >= 0) this.happinessLevel = happinessLevel;
    }

    public void setCleannessLevel(int cleannessLevel) {
        if (cleannessLevel >= 0) this.cleannessLevel = cleannessLevel;
    }

    public void setEnergyLevel(int energyLevel) {
        if (energyLevel >= 0) this.energyLevel = energyLevel;
    }

    public void setClothes(Clothes clothes) {
        this.clothes = clothes;
    }

    public void decreaseHungerLevel() {
        if (hungerLevel >= 1) {
            hungerLevel--;
            System.out.println(hungerLevel);
            EventLog.addEventLog("Уровень сытости крысы понижен! Текущий: " + getHungerLevel() + " \n");
        }
    }

    public void decreaseHappinessLevel() {
        if (happinessLevel >= 1) {
            happinessLevel--;
            System.out.println(happinessLevel);
            EventLog.addEventLog("Уровень счастья крысы понижен! Текущий: " + getHappinessLevel() + " \n");
        }
    }

    public void decreaseCleannessLevel() {
        if (cleannessLevel >= 1) {
            cleannessLevel--;
            System.out.println(cleannessLevel);
            EventLog.addEventLog("Уровень чистоты крысы понижен! Текущий: " + getCleannessLevel() + " \n");
        }
    }

    public void decreaseEnergyLevel() {
        if (energyLevel >= 1) {
            energyLevel--;
            System.out.println(energyLevel);
            EventLog.addEventLog("Уровень энергии крысы понижен! Текущий: " + getEnergyLevel() + " \n");
        }
    }

    public String getRatPath() {
        String path;
        if (hungerLevel <= 1) {
            path = "hungry_rat";
        } else if (energyLevel <= 1) {
            path = "sleepy_rat";
        } else if (cleannessLevel <= 1) {
            path = "dirty_rat";
        } else if (happinessLevel <= 1) {
            path = "sad_rat";
        } else {
            path = "happy_rat";
        }

        if (clothes != Clothes.NONE) {
            path += "_in_" + clothes.getValue();
        }
        path += ".png";
        return path;
    }

    public void addClothes(Clothes clothes) {
        if (clothes != Clothes.NONE) {
            boughtClothes.add(clothes);
        }
    }

    public List<Clothes> getClothesList() {
        return boughtClothes;
    }
}
