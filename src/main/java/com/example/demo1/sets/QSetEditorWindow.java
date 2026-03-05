package com.example.demo1.sets;

import com.example.demo1.datas.QSetData;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;


// QSetEditorWindow.java
public class QSetEditorWindow extends Stage {
    private final QSetData data;
    // 定义图片存储目录
    private static final String IMAGE_DIR = System.getProperty("user.dir") + File.separator + "img";

    // 定义最大图片显示尺寸
    private static final double MAX_IMAGE_WIDTH = 500;
    private static final double MAX_IMAGE_HEIGHT = 400;

    private ImageView imageView;

    public QSetEditorWindow(QSetData data) {
        this.data = data;
        data.setWindow(this); // 设置反向引用
        ensureImageDirectoryExists(); // 确保img目录存在
        buildUI();
    }

    // 确保图片目录存在
    private void ensureImageDirectoryExists() {
        File dir = new File(IMAGE_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // 打开题目窗口
    private void buildUI() {
        setTitle(data.getName() + " - QSet 编辑器");
        setWidth(650);
        setHeight(850);

        // 设置窗口最小尺寸
        setMinWidth(400);
        setMinHeight(300);

        // 文本编辑区
        TextArea textArea = new TextArea(data.getText());
        textArea.setPromptText("输入说明内容...");
        textArea.setPrefRowCount(8); // 设置文本区域默认行数

        // 图片显示区 - 使用自定义的ImageView类
        imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(300); // 设置初始显示宽度
        imageView.setStyle("-fx-border-color: #ccc; -fx-border-width: 1px; -fx-background-color: #f5f5f5;");

        // 图片信息标签
        Label imageInfoLabel = new Label("未选择图片");
        imageInfoLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");

        // 如果已有图片，加载并调整大小
        if (data.getImagePath() != null) {
            try {
                String absolutePath = Paths.get(System.getProperty("user.dir"), data.getImagePath()).toString();
                loadAndResizeImage(new File(absolutePath).toURI().toString(), imageInfoLabel);
            } catch (Exception e) {
                System.err.println("图片加载失败: " + data.getImagePath());
                imageInfoLabel.setText("图片加载失败: " + e.getMessage());
            }
        }

        // 图片选择按钮
        Button btnSelectImage = new Button("选择图片");
        btnSelectImage.setOnAction(e -> selectImage(imageInfoLabel));

        // 清除图片按钮
        Button btnClearImage = new Button("清除图片");
        btnClearImage.setOnAction(e -> {
            imageView.setImage(null);
            data.setImagePath(null);
            imageInfoLabel.setText("已清除图片");
        });

        // 保存按钮
        Button btnSave = new Button("保存");
        btnSave.setOnAction(e -> saveContent(textArea.getText()));

        // 取消按钮
        Button btnCancel = new Button("取消");
        btnCancel.setOnAction(e -> close());

        // 按钮布局
        HBox imageButtons = new HBox(10, btnSelectImage, btnClearImage);
        imageButtons.setPadding(new Insets(5, 0, 5, 0));

        HBox actionButtons = new HBox(10, btnSave, btnCancel);
        actionButtons.setPadding(new Insets(10, 0, 0, 0));

        // 创建带滚动条的图片容器
        ScrollPane imageScrollPane = new ScrollPane(imageView);
        imageScrollPane.setFitToWidth(true); // 自动调整宽度
        imageScrollPane.setPrefHeight(350); // 设置滚动面板的初始高度
        imageScrollPane.setStyle("-fx-background-color: transparent;");

        // 图片信息区域
        VBox imageInfoBox = new VBox(5, new Label("关联图片:"), imageInfoLabel);
        imageInfoBox.setPadding(new Insets(0, 0, 5, 0));

        // 主布局
        VBox root = new VBox(10,
                new Label("文本内容:"),
                textArea,
                imageInfoBox,
                imageScrollPane,
                imageButtons,
                actionButtons
        );
        root.setPadding(new Insets(15));

        // 设置VBox尺寸约束
        VBox.setVgrow(textArea, Priority.ALWAYS);
        VBox.setVgrow(imageScrollPane, Priority.ALWAYS);

        Scene scene = new Scene(root);
        setScene(scene);
    }

    // 从文件选择图片
    private void selectImage(Label infoLabel) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择图片文件");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );

        File selectedFile = fileChooser.showOpenDialog(this);
        if (selectedFile != null) {
            try {
                // 复制文件到img目录
                String destPath = copyToImageDir(selectedFile);

                // 保存相对路径到数据结构
                data.setImagePath(getRelativePath(destPath));

                // 加载并调整图片大小
                loadAndResizeImage(new File(destPath).toURI().toString(), infoLabel);

            } catch (IOException e) {
                infoLabel.setText("图片复制失败: " + e.getMessage());
                e.printStackTrace();
            } catch (Exception e) {
                infoLabel.setText("图片加载失败: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // 加载并调整图片大小
    private void loadAndResizeImage(String imageUri, Label infoLabel) {
        try {
            // 加载图片
            Image image = new Image(imageUri);

            if (image.isError()) {
                infoLabel.setText("图片加载错误");
                return;
            }

            // 获取图片原始尺寸
            double originalWidth = image.getWidth();
            double originalHeight = image.getHeight();

            // 检查图片是否需要缩放
            if (originalWidth > MAX_IMAGE_WIDTH || originalHeight > MAX_IMAGE_HEIGHT) {
                // 计算缩放比例，取宽度和高度的最小缩放比
                double widthRatio = MAX_IMAGE_WIDTH / originalWidth;
                double heightRatio = MAX_IMAGE_HEIGHT / originalHeight;
                double scale = Math.min(widthRatio, heightRatio);

                // 设置缩放后的尺寸
                imageView.setFitWidth(originalWidth * scale);
                imageView.setFitHeight(originalHeight * scale);
            } else {
                // 图片小于最大限制，显示原始尺寸
                imageView.setFitWidth(originalWidth);
                imageView.setFitHeight(originalHeight);

                // 更新信息标签
                infoLabel.setText(String.format("图片尺寸: %.0fx%.0f", originalWidth, originalHeight));
            }

            // 设置图片
            imageView.setImage(image);

        } catch (Exception e) {
            infoLabel.setText("图片加载失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // 复制文件到img目录
    private String copyToImageDir(File sourceFile) throws IOException {
        String fileName = getUniqueFilename(sourceFile.getName());
        Path destPath = Paths.get(IMAGE_DIR, fileName);

        Files.copy(
                sourceFile.toPath(),
                destPath,
                StandardCopyOption.REPLACE_EXISTING
        );

        return destPath.toString();
    }

    // 生成唯一文件名（防止覆盖）
    private String getUniqueFilename(String originalName) {
        String baseName = originalName.replaceFirst("[.][^.]+$", "");
        String extension = originalName.substring(originalName.lastIndexOf('.'));

        File target = new File(IMAGE_DIR, originalName);
        int counter = 1;

        while (target.exists()) {
            String newName = baseName + "_" + counter + extension;
            target = new File(IMAGE_DIR, newName);
            counter++;
        }

        return target.getName();
    }

    // 获取相对路径（格式：img/filename.ext）
    private String getRelativePath(String absolutePath) {
        Path projectPath = Paths.get(System.getProperty("user.dir"));
        Path imagePath = Paths.get(absolutePath);
        return projectPath.relativize(imagePath).toString();
    }

    // 保存数据到数据结构
    private void saveContent(String text) {
        data.setText(text);
        close();
    }

    // 窗口名称设置
    public void updateTitle(String newName) {
        setTitle(newName + " - QSet 编辑器");
    }

}