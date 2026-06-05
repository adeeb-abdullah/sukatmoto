package com.a.sukatmoto;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "engine_builds")
public class EngineBuild {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    
    // Geometry
    public double bore;
    public double stroke;
    public double chamber;
    public double dome;
    public double thickness;
    public double deck;
    public double rodLength;
    
    // Timing
    public double intakeOpen;
    public double intakeClose;
    public double exhaustOpen;
    public double exhaustClose;

    // Results
    public double displacement;
    public double staticCR;
    public double dynamicCR;
    
    public long timestamp;

    public EngineBuild() {}

    public EngineBuild(String name, double bore, double stroke, double chamber, double dome, 
                       double thickness, double deck, double rodLength,
                       double intakeOpen, double intakeClose, double exhaustOpen, double exhaustClose,
                       double displacement, double staticCR, double dynamicCR) {
        this.name = name;
        this.bore = bore;
        this.stroke = stroke;
        this.chamber = chamber;
        this.dome = dome;
        this.thickness = thickness;
        this.deck = deck;
        this.rodLength = rodLength;
        this.intakeOpen = intakeOpen;
        this.intakeClose = intakeClose;
        this.exhaustOpen = exhaustOpen;
        this.exhaustClose = exhaustClose;
        this.displacement = displacement;
        this.staticCR = staticCR;
        this.dynamicCR = dynamicCR;
        this.timestamp = System.currentTimeMillis();
    }
}
