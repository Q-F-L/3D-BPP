package org.example;

import java.nio.charset.StandardCharsets;
import java.util.*;

public class Main {

    // Item
    static class Item {
        int id, l, w, h;

        Item(int id, int l, int w, int h) {
            this.id = id;
            this.l = l;
            this.w = w;
            this.h = h;
        }

        int volume() {
            return l * w * h;
        }

        List<int[]> getRotations() {
            return Arrays.asList(
                    new int[]{l, w, h},
                    new int[]{l, h, w},
                    new int[]{w, l, h},
                    new int[]{w, h, l},
                    new int[]{h, l, w},
                    new int[]{h, w, l}
            );
        }
    }

    // =========================
    // Geometry
    // =========================
    static class Point {
        int x, y, z;

        Point(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    static class PlacedItem {
        int x, y, z, l, w, h;

        PlacedItem(int x, int y, int z, int l, int w, int h) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.l = l;
            this.w = w;
            this.h = h;
        }

        boolean intersects(PlacedItem o) {
            return !(x + l <= o.x || o.x + o.l <= x ||
                    y + w <= o.y || o.y + o.w <= y ||
                    z + h <= o.z || o.z + o.h <= z);
        }
    }

    // Bin

    static class Bin {
        int L, W, H;

        List<PlacedItem> items = new ArrayList<>();
        List<Point> points = new ArrayList<>();

        Bin(int L, int W, int H) {
            this.L = L;
            this.W = W;
            this.H = H;
            points.add(new Point(0, 0, 0));
        }

        int getFreeVolume() {
            int totalVolume = L * W * H;
            int occupiedVolume = 0;

            for (PlacedItem item : items) {
                occupiedVolume += item.l * item.w * item.h;
            }

            return totalVolume - occupiedVolume;
        }

        void printContainerInfo(int containerNumber) {
            System.out.println("\n=== Контейнер " + containerNumber + " ===");
            System.out.println("Размеры: " + L + "x" + W + "x" + H);
            System.out.println("Общий объем: " + (L * W * H));
            System.out.println("Занятый объем: " + getOccupiedVolume());
            System.out.println("Свободный объем: " + getFreeVolume());
            System.out.println("Заполнено: " + String.format("%.2f", getFillPercentage()) + "%");

            if (!items.isEmpty()) {
                System.out.println("\nРазмещенные товары:");
                for (PlacedItem item : items) {
                    System.out.printf("  Товар: позиция(%d,%d,%d) размер(%d,%d,%d) объем=%d\n",
                            item.x, item.y, item.z, item.l, item.w, item.h,
                            item.l * item.w * item.h);
                }

            }
        }

        int getOccupiedVolume() {
            int occupiedVolume = 0;
            for (PlacedItem item : items) {
                occupiedVolume += item.l * item.w * item.h;
            }
            return occupiedVolume;
        }

        double getFillPercentage() {
            return (getOccupiedVolume() * 100.0) / (L * W * H);
        }

        boolean canPlace(int x, int y, int z, int l, int w, int h) {
            if (x + l > L || y + w > W || z + h > H) return false;

            PlacedItem newItem = new PlacedItem(x, y, z, l, w, h);

            for (PlacedItem it : items) {
                if (newItem.intersects(it)) return false;
            }
            return true;
        }

        void place(Point p, int l, int w, int h) {
            PlacedItem it = new PlacedItem(p.x, p.y, p.z, l, w, h);
            items.add(it);

            // новые точки
            points.add(new Point(p.x + l, p.y, p.z));
            points.add(new Point(p.x, p.y + w, p.z));
            points.add(new Point(p.x, p.y, p.z + h));

            cleanPoints();
            sortPoints();
        }

        void sortPoints() {
            points.sort(Comparator
                    .comparingInt((Point p) -> p.z)
                    .thenComparingInt(p -> p.y)
                    .thenComparingInt(p -> p.x));
        }

        void cleanPoints() {
            List<Point> valid = new ArrayList<>();

            for (Point p : points) {
                if (p.x >= L || p.y >= W || p.z >= H) continue;

                boolean inside = false;
                for (PlacedItem it : items) {
                    if (p.x >= it.x && p.x < it.x + it.l &&
                            p.y >= it.y && p.y < it.y + it.w &&
                            p.z >= it.z && p.z < it.z + it.h) {
                        inside = true;
                        break;
                    }
                }

                if (!inside) valid.add(p);
            }

            // удаление доминируемых
            List<Point> filtered = new ArrayList<>();
            for (Point a : valid) {
                boolean dominated = false;
                for (Point b : valid) {
                    if (b != a &&
                            b.x <= a.x && b.y <= a.y && b.z <= a.z &&
                            (b.x < a.x || b.y < a.y || b.z < a.z)) {
                        dominated = true;
                        break;
                    }
                }
                if (!dominated) filtered.add(a);
            }

            points = filtered;
        }
    }

    // =========================
    // Packing
    // =========================
    static List<Bin> packWithBins(List<Item> items, int L, int W, int H) {
        List<Bin> bins = new ArrayList<>();

        for (Item item : items) {
            boolean placed = false;

            for (Bin bin : bins) {
                Placement best = findBestPlacement(bin, item);

                if (best != null) {
                    bin.place(best.p, best.l, best.w, best.h);
                    placed = true;
                    break;
                }
            }

            if (!placed) {
                Bin newBin = new Bin(L, W, H);
                int[] r = item.getRotations().getFirst();
                newBin.place(new Point(0,0,0), r[0], r[1], r[2]);
                bins.add(newBin);
            }
        }

        return bins;
    }

    static int pack(List<Item> items, int L, int W, int H) {
        return packWithBins(items, L, W, H).size();
    }


    static class Placement {
        Point p;
        int l, w, h;
        int score;

        Placement(Point p, int l, int w, int h, int score) {
            this.p = p;
            this.l = l;
            this.w = w;
            this.h = h;
            this.score = score;
        }
    }

    static Placement findBestPlacement(Bin bin, Item item) {
        Placement best = null;

        for (Point p : bin.points) {
            for (int[] r : item.getRotations()) {

                if (!bin.canPlace(p.x, p.y, p.z, r[0], r[1], r[2]))
                    continue;

                int score = p.x + p.y + p.z;

                if (best == null || score < best.score) {
                    best = new Placement(p, r[0], r[1], r[2], score);
                }
            }
        }

        return best;
    }

    // Genetic Algorithm
    static class GA {
        int populationSize = 40;
        int generations = 80;
        int L, W, H;

        List<List<Item>> population = new ArrayList<>();

        GA(int L, int W, int H) {
            this.L = L;
            this.W = W;
            this.H = H;
        }

        List<Item> solve(List<Item> items) {
            initPopulation(items);

            for (int g = 0; g < generations; g++) {
                List<List<Item>> newPop = new ArrayList<>();

                while (newPop.size() < populationSize) {
                    List<Item> p1 = select();
                    List<Item> p2 = select();

                    List<Item> child = crossover(p1, p2);
                    mutate(child);

                    newPop.add(child);
                }

                population = newPop;
            }

            return best();
        }

        void initPopulation(List<Item> items) {
            for (int i = 0; i < populationSize; i++) {
                List<Item> shuffled = new ArrayList<>(items);
                Collections.shuffle(shuffled);
                population.add(shuffled);
            }
        }

        List<Item> select() {
            List<Item> a = population.get(rand());
            List<Item> b = population.get(rand());

            return fitness(a) < fitness(b) ? a : b;
        }

        int fitness(List<Item> order) {
            return packWithBins(order, L, W, H).size();
        }

        List<Item> best() {
            return population.stream()
                    .min(Comparator.comparingInt(this::fitness))
                    .get();
        }

        List<Item> crossover(List<Item> p1, List<Item> p2) {
            int n = p1.size();
            List<Item> child = new ArrayList<>(Collections.nCopies(n, null));

            int a = rand(n), b = rand(n);
            if (a > b) { int t = a; a = b; b = t; }

            for (int i = a; i <= b; i++) child.set(i, p1.get(i));

            int idx = (b + 1) % n;

            for (Item it : p2) {
                if (!child.contains(it)) {
                    child.set(idx, it);
                    idx = (idx + 1) % n;
                }
            }

            return child;
        }

        void mutate(List<Item> c) {
            if (Math.random() < 0.15) {
                int i = rand(c.size());
                int j = rand(c.size());
                Collections.swap(c, i, j);
            }
        }

        int rand() {
            return (int)(Math.random() * population.size());
        }

        int rand(int n) {
            return (int)(Math.random() * n);
        }
    }

    // =========================
    // MAIN
    // =========================
    public static void main(String[] args) {
        int L = 100, W = 100, H = 100;

        List<Item> items = Arrays.asList(
                new Item(1,90,90,50),
                new Item(2,90,90,50),
                new Item(3,100,11,11)
        );

        // сортировка по объему (база)
        items.sort((a,b) -> b.volume() - a.volume());

        GA ga = new GA(L, W, H);

        List<Item> bestOrder = ga.solve(items);
        List<Bin> bins = packWithBins(bestOrder, L, W, H);

        System.out.println("Всего использовано контейнеров: " + bins.size());

        int totalFreeVolume = 0;
        int totalOccupiedVolume = 0;

        for (int i = 0; i < bins.size(); i++) {
            Bin bin = bins.get(i);
            bin.printContainerInfo(i + 1);
            totalFreeVolume += bin.getFreeVolume();
            totalOccupiedVolume += bin.getOccupiedVolume();
        }
        System.out.println("\n=== ИТОГО ===");
        System.out.println("Общий объем всех контейнеров: " + (L * W * H * bins.size()));
        System.out.println("Общий занятый объем: " + totalOccupiedVolume);
        System.out.println("Общий свободный объем: " + totalFreeVolume);
        System.out.println("Общая заполненность: " +
                String.format("%.2f", (totalOccupiedVolume * 100.0) / (L * W * H * bins.size())) + "%");
    }
}