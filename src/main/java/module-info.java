module ca.ucalgary.cpsc219.a3.memorygame3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;


    opens ca.ucalgary.cpsc219.a3.memorygame3 to javafx.fxml;
    exports ca.ucalgary.cpsc219.a3.memorygame3;
}