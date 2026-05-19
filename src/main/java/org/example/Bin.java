package org.example;

import java.util.ArrayList;
import java.util.List;

public class Bin {
    private int id;
    private int length;
    private int width;
    private int height;
    private List<Item> items = new ArrayList<>();

    public Bin(int i, int binLength, int binWidth, int binHeight) {
    }

    // Методы для работы с предметами
    public boolean canPlaceItem(Item item) {
        // Логика проверки возможности размещения
        return true;
    }

    public void placeItem(Item item) {
        items.add(item);
    }

    public List<Item> getItems() {
        return items;
    }

    public int getId() {
        return id;
    }
}