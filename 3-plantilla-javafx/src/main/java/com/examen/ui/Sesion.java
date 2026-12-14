package com.examen.ui;

/**
 * Datos comunes a toda la aplicación (el "SessionData" del tema 2): otra forma de pasar datos entre
 * ventanas, guardándolos en una clase estática. Aquí, el usuario que ha iniciado sesión.
 */
public final class Sesion {

    private static String usuario;

    private Sesion() {
    }

    public static String getUsuario() {
        return usuario;
    }

    public static void setUsuario(String usuario) {
        Sesion.usuario = usuario;
    }
}
