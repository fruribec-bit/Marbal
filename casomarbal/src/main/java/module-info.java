module cl.duoc.casomarbal {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.casomarbal to javafx.fxml;
    opens cl.duoc.casomarbal.controller to javafx.fxml;
    opens cl.duoc.casomarbal.model to javafx.base;

    exports cl.duoc.casomarbal;
}