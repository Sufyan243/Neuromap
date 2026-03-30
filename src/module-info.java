module Neuromap2 {
    requires com.google.gson;
    requires javafx.swt;
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.media;
    requires javafx.swing;
    requires javafx.web;
    requires java.sql;

    exports app;
    exports ui;
    exports db;
    exports utils;

    opens controllers to javafx.fxml;
}