package org.example;

import java.util.ArrayList;
import java.util.List;

public class BinPackSolver {
    private List<Item> items;
    private List<Bin> bins;
    private int binLength;
    private int binWidth;
    private int binHeight;

    public BinPackSolver(List<Item> items, int binLength, int binWidth, int binHeight) {
        this.items = items;
        this.binLength = binLength;
        this.binWidth = binWidth;
        this.binHeight = binHeight;
        bins = new ArrayList<>();
    }

    // Основной метод решения
    public void solve() {
        // Инициализация первого контейнера
        bins.add(new Bin(1, binLength, binWidth, binHeight));

        // Сортировка предметов по убыванию объема
        items.sort((i1, i2) ->
                Integer.compare(i2.getLength() * i2.getWidth() * i2.getHeight(),
                        i1.getLength() * i1.getWidth() * i1.getHeight()));

        // Размещение предметов
        for (Item item : items) {
            boolean placed = false;

            // Поиск подходящего контейнера
            for (Bin bin : bins) {
                if (tryPlaceItem(bin, item)) {
                    placed = true;
                    break;
                }
            }

            // Если не удалось разместить - создаем новый контейнер
            if (!placed) {
                Bin newBin = new Bin(bins.size() + 1, binLength, binWidth, binHeight);
                newBin.placeItem(item);
                bins.add(newBin);
            }
        }
    }

    // Метод попытки размещения предмета
    private boolean tryPlaceItem(Bin bin, Item item) {
        // Проверка всех возможных ориентаций
        for (int o = 0; o < 6; o++) {
            item.setOrientation(o);
            if (bin.canPlaceItem(item)) {
                bin.placeItem(item);
                return true;
            }
        }
        return false;
    }

    // Метод получения результата
    public List<Bin> getSolution() {
        return bins;
    }
}
