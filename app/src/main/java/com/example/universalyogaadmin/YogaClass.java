package com.example.universalyogaadmin;

public class YogaClass {
    private String id;
    private String className;
    private String dayOfWeek;
    private String time;
    private int capacity;
    private int duration;
    private double price;
    private String type;
    private String difficulty;
    private String equipment;
    private String description;

    public YogaClass(String id, String className, String dayOfWeek, String time, int capacity, int duration,
                     double price, String type, String difficulty, String equipment, String description) {
        this.id = id;
        this.className = className;
        this.dayOfWeek = dayOfWeek;
        this.time = time;
        this.capacity = capacity;
        this.duration = duration;
        this.price = price;
        this.type = type;
        this.difficulty = difficulty;
        this.equipment = equipment;
        this.description = description;
    }

    public String getId() { return id; }
    public String getClassName() { return className; }
    public String getDayOfWeek() { return dayOfWeek; }
    public String getTime() { return time; }
    public int getCapacity() { return capacity; }
    public int getDuration() { return duration; }
    public double getPrice() { return price; }
    public String getType() { return type; }
    public String getDifficulty() { return difficulty; }
    public String getEquipment() { return equipment; }
    public String getDescription() { return description; }
}