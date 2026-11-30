package com.example.knapsackvisualization.model;
public class Item {
    private final int    weight;
    private final int    value;
    private final String name;

    public Item(String name, int weight, int value) {
        if (weight <= 0) throw new IllegalArgumentException("Вага повинна бути > 0");
        if (value  <= 0) throw new IllegalArgumentException("Вартість повинна бути > 0");
        this.name   = name;
        this.weight = weight;
        this.value  = value;
    }

    public int    getWeight() { return weight; }
    public int    getValue()  { return value;  }
    public String getName()   { return name;   }

    @Override
    public String toString() {
        return String.format("%s (w=%d, v=%d)", name, weight, value);
    }
}