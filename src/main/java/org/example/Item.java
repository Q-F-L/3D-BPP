package org.example;

public class Item {
    private int id;
    private int length;
    private int width;
    private int height;
    private int orientation; // 0-5 для 6 возможных ориентаций

    public Item(int i, int i1, int i2, int i3) {
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getLength() { return length; }
    public void setLength(int length) { this.length = length; }
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public int getOrientation() { return orientation; }
    public void setOrientation(int orientation) { this.orientation = orientation; }
}