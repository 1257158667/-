//  题目集列表管理

package com.example.demo1.sets;

import com.example.demo1.datas.QSetData;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// QSetManager.java
public class QSetManager {
    public String flowChartId = "";
    private final Map<String, QSetData> qsetMap = new HashMap<>();
    private final VBox buttonContainer = new VBox(5);

    // 文件存储&读取：：：各 QSetData 数据整合
    private List<String> names;
    private List<String> texts;
    private List<String> imagePaths;

    public QSetManager(String flowChartId) {
        this.flowChartId = flowChartId;
    }

    // 文件读取：：：重建题目列表
    public QSetManager(String flowChartId, List<String> names, List<String> texts, List<String> imagePaths) {
        this.flowChartId = flowChartId;
        this.names = names;
        this.texts = texts;
        this.imagePaths = imagePaths;
        rebuildQSet();
    }

    // getters and setters
    public String getFlowChartId() {
        if (qsetMap.isEmpty()) {
            return "";
        } else {
            return flowChartId;
        }
    }

    public void setFlowChartId(String flowChartId) {
        this.flowChartId = flowChartId;
    }

    // 文件存储：：：返回以 $ 分隔的字符串
    public String getNames_2FlowChart() {
        this.names = new ArrayList<>();
        qsetMap.forEach((name, qset) -> this.names.add(qset.getName()));

        return String.join("$", names);
    }

    public void setNames_fromQSetData(String name) {
        this.names.add(name);
    }

    // 文件存储：：：返回以 $ 分隔的字符串
    public String getTexts_2FlowChart() {
        this.texts = new ArrayList<>();
        qsetMap.forEach((name, qset) -> this.texts.add(qset.getText()));

        return String.join("$", texts);
    }

    public void setTexts_fromQSetData(String text) {
        this.texts.add(text);
    }

    // 文件存储：：：返回以 $ 分隔的字符串
    public String getImagePaths_2FlowChart() {
        this.imagePaths = new ArrayList<>();
        qsetMap.forEach((name, qset) -> this.imagePaths.add(qset.getImagePath()));

        return String.join("$", imagePaths);
    }

    public void setImagePaths_fromQSetData(String imagePath) {
        this.imagePaths.add(imagePath);
    }

    // 新建题目按钮
    public VBox getQSetMenuContent() {
        return buttonContainer;
    }

    // 新建题目数据结构
    public void createNewQSet(String name) {
        QSetData data = new QSetData(name);
        qsetMap.put(name, data);

        Button btn = createQSetButton(name, data);
        buttonContainer.getChildren().add(btn);
    }

    // 新建题目按钮及对应窗口
    private Button createQSetButton(String name, QSetData data) {
        Button btn = new Button(name);

        // 右键菜单
        ContextMenu contextMenu = new ContextMenu();
        MenuItem renameItem = new MenuItem("重命名");
        MenuItem deleteItem = new MenuItem("删除");

        // 重命名功能
        renameItem.setOnAction(e -> renameQSet(btn, data));

        // 删除功能
        deleteItem.setOnAction(e -> deleteQSet(btn, data));

        contextMenu.getItems().addAll(renameItem, deleteItem);
        btn.setContextMenu(contextMenu);

        // 点击打开窗口
        btn.setOnAction(e -> openQSetEditor(data));
        return btn;
    }

    // 题目重命名
    private void renameQSet(Button btn, QSetData data) {
        TextInputDialog dialog = new TextInputDialog(data.getName());
        dialog.setHeaderText("输入新名称");
        dialog.showAndWait().ifPresent(newName -> {
            if (!newName.isEmpty() && !qsetMap.containsKey(newName)) {
                // 更新数据结构
                qsetMap.remove(data.getName());
                data.setName(newName);
                qsetMap.put(newName, data);

                // 更新UI
                btn.setText(newName);
                data.updateWindowTitle(newName);
            }
        });
    }

    // 删除题目
    private void deleteQSet(Button btn, QSetData data) {
        // 关闭窗口
        if (data.getWindow() != null) {
            data.getWindow().close();
        }
        // 移除数据
        qsetMap.remove(data.getName());
        // 移除按钮
        buttonContainer.getChildren().remove(btn);
    }

    // 打开题目窗口
    private void openQSetEditor(QSetData data) {
        if (data.getWindow() == null || !data.getWindow().isShowing()) {
            QSetEditorWindow window = new QSetEditorWindow(data);
            data.setWindow(window);
            window.showAndWait();
        }
    }

    // 文件读取：：：重建题目
    public void rebuildQSet() {
        for (int i = 0; i < names.size(); i++) {
            QSetData data = new QSetData(names.get(i), texts.get(i), imagePaths.get(i));
            qsetMap.put(names.get(i), data);

            Button btn = createQSetButton(names.get(i), data);
            buttonContainer.getChildren().add(btn);
        }
    }
}