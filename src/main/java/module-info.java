module com.example.desktopapp {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.net.http;
    requires io.github.cdimascio.dotenv.java;
    requires org.json;

    opens com.example.desktopapp to javafx.fxml;
    exports com.example.desktopapp;
}