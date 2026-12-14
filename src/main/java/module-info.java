/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/module-info.java to edit this template
 */

module com.mycompany.arriendovehiculos {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.mycompany.arriendovehiculos to javafx.fxml;
    opens com.mycompany.arriendovehiculos.controller to javafx.fxml;
    opens com.mycompany.arriendovehiculos.model to javafx.base;

    exports com.mycompany.arriendovehiculos;
    //exports com.mycompany.arriendovehiculos.controller;
    exports com.mycompany.arriendovehiculos.model;
}