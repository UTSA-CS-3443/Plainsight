module edu.utsa.cs3443.plainsight {
    requires javafx.controls;
    requires javafx.fxml;
    exports edu.utsa.cs3443.plainsight.mason;
    opens edu.utsa.cs3443.plainsight.mason to javafx.fxml;
    opens edu.utsa.cs3443.plainsight.brandon to javafx.fxml;
    opens edu.utsa.cs3443.plainsight.santiago.controller to javafx.fxml;
}
