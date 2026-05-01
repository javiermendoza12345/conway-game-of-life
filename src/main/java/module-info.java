module com.conway {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.conway         to javafx.graphics;
    opens com.conway.view    to javafx.graphics, javafx.fxml;
    opens com.conway.controller to javafx.graphics;

    exports com.conway;
    exports com.conway.model;
    exports com.conway.view;
    exports com.conway.controller;
    exports com.conway.patterns;
    exports com.conway.util;
}
