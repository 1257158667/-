package com.example.demo1;

import javafx.application.Application;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

import java.io.IOException;

import com.example.demo1.controllers.TopBarController;

public class KnowledgeGraphApplication extends Application {

    // 控制画面缩放：：：缩放倍率
    private double currentScale = 1.0;

    private Scale scaleTransform = new Scale(currentScale, currentScale);
    private Group contentGroup = new Group(); // 声明为成员变量以便控制器访问

    // 控制画面移动：：：每次按键移动20像素
    private static final double SCROLL_SPEED = 20;

    @Override
    public void start(Stage stage) throws IOException {

        // 加载顶部栏
        FXMLLoader topBarLoader = new FXMLLoader(KnowledgeGraphApplication.class.getResource("/fxml/top_bar.fxml"));
        BorderPane root = new BorderPane();
        root.setTop(topBarLoader.load());

        // 配置可缩放内容容器
        ScrollPane scrollPane = new ScrollPane(contentGroup);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        root.setCenter(scrollPane);

        contentGroup.setPickOnBounds(true); // 添加此行：允许点击空白区域

        // 应用缩放变换
        contentGroup.getTransforms().add(scaleTransform);

        // 初始化控制器并传递必要参数
        TopBarController controller = topBarLoader.getController();
        controller.setMainContent(contentGroup, scrollPane); // 修改控制器接口

        // 设置缩放事件监听
        contentGroup.setOnScroll(event -> {
            double zoomFactor = event.getDeltaY() > 0 ? 1.1 : 0.9;
            double newScale = currentScale * zoomFactor;

            if (newScale < 0.5) newScale = 0.5;
            if (newScale > 3.0) newScale = 3.0;

            scaleTransform.setPivotX(event.getX());
            scaleTransform.setPivotY(event.getY());
            scaleTransform.setX(newScale);
            scaleTransform.setY(newScale);
            currentScale = newScale;
            event.consume();
        });

        // 设置平移事件监听
        final DoubleProperty startX = new SimpleDoubleProperty();
        final DoubleProperty startY = new SimpleDoubleProperty();
        contentGroup.setOnMousePressed(event -> {
            startX.set(event.getSceneX());
            startY.set(event.getSceneY());
        });
        contentGroup.setOnMouseDragged(event -> {
            double deltaX = event.getSceneX() - startX.get();
            double deltaY = event.getSceneY() - startY.get();
            scrollPane.setHvalue(scrollPane.getHvalue() - deltaX / contentGroup.getBoundsInLocal().getWidth() / 50);
            scrollPane.setVvalue(scrollPane.getVvalue() - deltaY / contentGroup.getBoundsInLocal().getHeight() / 50);
        });

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Node Builder");

        setupKeyboardScroll(scene, scrollPane); // 添加键盘监听
        stage.setScene(scene);
        stage.show();
    }

    // 键盘方向键控制滚动
    private void setupKeyboardScroll(Scene scene, ScrollPane scrollPane) {
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP:
                    scrollPane.setVvalue(scrollPane.getVvalue() - calculateDelta(scrollPane, true));
                    break;
                case DOWN:
                    scrollPane.setVvalue(scrollPane.getVvalue() + calculateDelta(scrollPane, true));
                    break;
                case LEFT:
                    scrollPane.setHvalue(scrollPane.getHvalue() - calculateDelta(scrollPane, false));
                    break;
                case RIGHT:
                    scrollPane.setHvalue(scrollPane.getHvalue() + calculateDelta(scrollPane, false));
                    break;
                default:
                    break;
            }
        });
    }

    // 计算滚动步长比例
    private double calculateDelta(ScrollPane scrollPane, boolean isVertical) {
        double viewportSize = isVertical ?
                scrollPane.getViewportBounds().getHeight() :
                scrollPane.getViewportBounds().getWidth();
        double contentSize = isVertical ?
                scrollPane.getContent().getBoundsInLocal().getHeight() :
                scrollPane.getContent().getBoundsInLocal().getWidth();
        return SCROLL_SPEED / (contentSize - viewportSize);
    }

    public static void main(String[] args) {
        launch();
    }
}