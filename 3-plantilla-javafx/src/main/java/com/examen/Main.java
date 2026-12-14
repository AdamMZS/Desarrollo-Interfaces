package com.examen;

import com.examen.ui.App;
import javafx.application.Application;

/**
 * Clase con main que NO hereda de Application (como en Cursus).
 * Ejecuta ESTA desde IntelliJ: así no sale "JavaFX runtime components are missing".
 */
public class Main {

    public static void main(String[] args) {
        Application.launch(App.class, args);
    }
}
