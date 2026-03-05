package com.example.demo1.nodes;

import javafx.beans.value.ObservableValue;
import javafx.scene.control.ScrollPane;
import javafx.scene.paint.Color;

public class KnowledgeNode extends Node {


    public KnowledgeNode(ScrollPane scrollPane) {
        super(scrollPane, "KnowledgeNode");
        setFill(Color.WHITE); // 初始为空心白色
        setStroke(Color.BLACK); // 边框颜色
        label.setFill(Color.BLACK); // 字体颜色

        // 首次计算尺寸
        updateNodeSize();

        // 监听文本变化
        label.textProperty().addListener((ObservableValue<? extends String> obs, String oldVal, String newVal) -> {
            updateNodeSize();
        });
    }

    public KnowledgeNode(ScrollPane scrollPane, double x, double y) {
        super(scrollPane, "KnowledgeNode");
        setFill(Color.WHITE); // 初始为空心白色
        setStroke(Color.BLACK); // 边框颜色
        label.setFill(Color.BLACK); // 字体颜色

        // 首次计算尺寸
        updateNodeSize();

        // 监听文本变化
        label.textProperty().addListener((ObservableValue<? extends String> obs, String oldVal, String newVal) -> {
            updateNodeSize();
        });

        // 设置坐标
        this.setTranslateX(x);
        this.setTranslateY(y);
        label.setTranslateX(x);
        label.setTranslateY(y);
    }

    @Override
    protected void updateStyle() {
        if (isDownNodeVisible) {
            setFill(Color.WHITE);
            setStroke(Color.BLACK);
            label.setFill(Color.BLACK);
        } else {
            setFill(Color.BLACK);
            setStroke(Color.BLACK);
            label.setFill(Color.WHITE);
        }
    }

    @Override
    protected void setAllVisible(boolean visible) {
        this.setVisible(visible);
        this.label.setVisible(visible);
    }
    // 特有方法（例如知识点节点的特殊逻辑）
}