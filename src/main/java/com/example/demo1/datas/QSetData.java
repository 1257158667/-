//  题目数据结构

package com.example.demo1.datas;

import com.example.demo1.sets.QSetEditorWindow;

public class QSetData {
    private String name;
    private String text;
    private String imagePath;
    private QSetEditorWindow window; // 新增窗口引用

    public QSetData(String name) {
        this.name = name;
    }

    public QSetData(String name, String text, String imagePath) {
        this.name = name;
        this.text = text;
        this.imagePath = imagePath;
    }

    // getters and setters
    public void setImagePath(String absolutePath) {
        imagePath = absolutePath;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setWindow(QSetEditorWindow window) {
        this.window = window;
    }

    public QSetEditorWindow getWindow() {
        return window;
    }

    // 更新题目及窗口名
    public void updateWindowTitle(String newName) {
        if (window != null) {
            window.updateTitle(newName);
        }
    }
}