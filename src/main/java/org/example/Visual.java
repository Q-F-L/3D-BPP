package org.example;

import javafx.application.Application;
import javafx.scene.*;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Visual extends Application {

    private double camX = 0;  // Смотрим вдоль оси X
    private double camY = 200;
    private double camZ = 20;

    private double rotateX = 90;
    private double rotateY = -180;  // Поворот на 90 градусов

    private static List<Box> boxs = new ArrayList<>();

//    public static void TEST() {
//
//        Random rand = new Random();
//
//        boxs.clear();
//
//        Box platform = new Box(100, 100, 1);
//
//        PhongMaterial materialPlatform = new PhongMaterial();
//        materialPlatform.setDiffuseColor(Color.color(0.6, 0.9, 0.5));
//        materialPlatform.diffuseColorProperty();
//        platform.setMaterial(materialPlatform);
//
//        platform.setTranslateX(0);
//        platform.setTranslateY(0);
//        platform.setTranslateZ(-1);
//
//        boxs.add(platform);
//
//
//        for (int i = 0; i < 5; i++) {
//            for (int j = 0; j < 5; j++) {
//                Box box = new Box(10, 10, 10);
//
//                PhongMaterial material = new PhongMaterial();
//                material.setDiffuseColor(Color.color(
//                        0.2 + rand.nextDouble() * 0.8,
//                        0.2 + rand.nextDouble() * 0.8,
//                        0.2 + rand.nextDouble() * 0.8
//                ));
//
//                box.setMaterial(material);
//
//                // позиционирование
//                box.setTranslateX(0 + i*j*10);
//                box.setTranslateY(0 + i*j*10);
//                box.setTranslateZ(0 + i*j*10);
//
//                boxs.add(box);
//            }
//        }
//
//    }


    public static void visualContainerWithItems(List<Main.PlacedItem> items, int L, int W, int H) {
        Random rand = new Random();

        boxs.clear();

        Box platform = new Box(W, L, 0.5);

        PhongMaterial materialPlatform = new PhongMaterial();
        materialPlatform.setDiffuseColor(Color.color(
                0.6,
                 0.8,
                0.8
        ));
        platform.setMaterial(materialPlatform);

        platform.setTranslateX(5);
        platform.setTranslateY(2);
        platform.setTranslateZ(-2);

        boxs.add(platform);

        Group world = new Group();



        for (int i = 0; i < items.size(); i++) {
            Box box = new Box(items.get(i).w, items.get(i).h, items.get(i).l);

            PhongMaterial material = new PhongMaterial();
            material.setDiffuseColor(Color.color(
                    0.2 + rand.nextDouble() * 0.8,
                    0.2 + rand.nextDouble() * 0.8,
                    0.2 + rand.nextDouble() * 0.8
            ));

            box.setMaterial(material);

            // позиционирование
            box.setTranslateX(items.get(i).x + items.get(i).w/2);
            box.setTranslateY(items.get(i).y+ items.get(i).l/2);
            box.setTranslateZ(items.get(i).z+1);
            System.out.println(items.get(i).z+1);
            boxs.add(box);

        }
    }

    @Override
    public void start(Stage stage) {

        Group root = new Group();
        // ===== СВЕТ =====
        PointLight light = new PointLight(Color.WHITE);
        light.setTranslateY(400);
        light.setTranslateZ(200);

        AmbientLight ambient = new AmbientLight(Color.color(0.3, 0.3, 0.3));

        root.getChildren().addAll(light, ambient);
        root.getChildren().addAll(boxs);


        // ===== КАМЕРА =====
        PerspectiveCamera camera = new PerspectiveCamera(true);
        camera.setNearClip(0.1);
        camera.setFarClip(5000);

        camera.setTranslateX(camX);
        camera.setTranslateY(camY);
        camera.setTranslateZ(camZ);

        Rotate rotateXObj = new Rotate(rotateX, Rotate.X_AXIS);
        Rotate rotateYObj = new Rotate(rotateY, Rotate.Y_AXIS);
        camera.getTransforms().addAll(rotateYObj, rotateXObj);

        // ===== СЦЕНА =====
        Scene scene = new Scene(root, 1000, 1000, true, SceneAntialiasing.BALANCED);
        scene.setFill(Color.GRAY);
        scene.setCamera(camera);

        // ===== УПРАВЛЕНИЕ =====
        scene.setOnKeyPressed(e -> {

            double moveStep = 1;
            double rotStep = 5;

            if (e.getCode() == KeyCode.W) camZ += moveStep;
            if (e.getCode() == KeyCode.S) camZ -= moveStep;
            if (e.getCode() == KeyCode.A) camX -= moveStep;
            if (e.getCode() == KeyCode.D) camX += moveStep;
            if (e.getCode() == KeyCode.Q) camY -= moveStep;
            if (e.getCode() == KeyCode.E) camY += moveStep;

            if (e.getCode() == KeyCode.LEFT) rotateY -= rotStep;
            if (e.getCode() == KeyCode.RIGHT) rotateY += rotStep;
            if (e.getCode() == KeyCode.UP) rotateX -= rotStep;
            if (e.getCode() == KeyCode.DOWN) rotateX += rotStep;

            updateCamera(camera, rotateXObj, rotateYObj);
        });

        stage.setTitle("3D Blocks Array");
        stage.setScene(scene);
        stage.show();

    }

    private void updateCamera(PerspectiveCamera camera, Rotate rx, Rotate ry) {
        camera.setTranslateX(camX);
        camera.setTranslateY(camY);
        camera.setTranslateZ(camZ);

        rx.setAngle(rotateX);
        ry.setAngle(rotateY);
    }

    public static void letsGo() {
        launch();
    }
}