package org.example;

import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Box;
import javafx.scene.shape.DrawMode;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;

import java.util.*;

public class newVisual extends Application {

    static class Item {
        double x, y, z;
        double w, h, d;

        Item(double x, double y, double z, double w, double h, double d) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
        }
    }

    @Override
    public void start(Stage stage) {

        Group world = new Group();

        List<Item> items = List.of(
                new Item(0,0,0, 5,5,5),
                new Item(5,0,0, 5,5,5),
                new Item(0,5,0, 5,5,5),
                new Item(0,0,5, 5,5,5),
                new Item(5,5,0, 5,5,5),
                new Item(5,0,5, 1,1,1),
                new Item(0,5,5, 5,5,5),
                new Item(5,1,5, 5,5,5)
        );

        Random random = new Random();

        for (Item item : items) {
            Box box = createBox(item, random);
            world.getChildren().add(box);
        }

        // Контейнер (границы)
        Box container = new Box(10, 10, 10);
        container.setMaterial(new PhongMaterial(Color.color(1,1,1,0.1)));
        container.setDrawMode(DrawMode.LINE);

        container.setTranslateX(5);
        container.setTranslateY(-5);
        container.setTranslateZ(5);

        world.getChildren().add(container);

        // Камера
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setTranslateZ(-40);
        camera.setNearClip(0.1);
        camera.setFarClip(1000);

        // Поворот сцены
        world.getTransforms().addAll(
                new Rotate(-20, Rotate.X_AXIS),
                new Rotate(-20, Rotate.Y_AXIS)
        );

        Scene scene = new Scene(world, 800, 600, true);
        scene.setFill(Color.GRAY);
        scene.setCamera(camera);

        stage.setTitle("3D Packing");
        stage.setScene(scene);
        stage.show();
    }

    private Box createBox(Item item, Random random) {
        Box box = new Box(item.w, item.h, item.d);


        box.setTranslateX(item.x + item.w / 2);
        box.setTranslateY(-(item.y + item.h / 2));
        box.setTranslateZ(item.z + item.d / 2);


        Color color = Color.color(
                random.nextDouble(),
                random.nextDouble(),
                random.nextDouble()
        );

        box.setMaterial(new PhongMaterial(color));

        return box;
    }

//    public static void main(String[] args) {
//        launch();
//    }
}