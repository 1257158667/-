module com.example.demo1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires com.google.gson;

    // 导出 com.example.demo1 包
    opens com.example.demo1 to javafx.fxml;
    exports com.example.demo1;

    // 导出 com.example.demo1.controllers 包
    opens com.example.demo1.controllers to javafx.fxml;
    exports com.example.demo1.controllers;

    // 允许 Gson 访问你的数据类
    opens com.example.demo1.datas to com.google.gson;
}