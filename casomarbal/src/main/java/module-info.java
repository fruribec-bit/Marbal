module cl.duoc.casomarbal {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.casomarbal to javafx.fxml;
    exports cl.duoc.casomarbal;
}