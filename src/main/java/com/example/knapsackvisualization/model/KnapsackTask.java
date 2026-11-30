package com.example.knapsackvisualization.model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class KnapsackTask {
    private final int        capacity;
    private final List<Item> itsItems;

    public KnapsackTask(int capacity, List<Item> items) {
        if (capacity <= 0)
            throw new IllegalArgumentException("Місткість повинна бути > 0");
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Список предметів не може бути порожнім");
        this.capacity = capacity;
        this.itsItems = new ArrayList<>(items); // захисна копія
    }

    public int getCapacity()   { return capacity; }
    public int getItemCount()  { return itsItems.size(); }
    public List<Item> getItsItems() {
        return Collections.unmodifiableList(itsItems);
    }
}