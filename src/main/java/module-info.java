module cl.duocuc.ecoprint {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.mysql.cj;

    exports cl.duocuc.ecoprint;
    opens cl.duocuc.ecoprint.controller to javafx.fxml;
}
