package com.melekdev.proyectos.literatura.ui;

public class Menu {
    private final String menu = """
        1-Buscar libro por título
        2-Listar libros registrados
        3-Listar autores registrados
        4-Listar autores vivos en un determinado año
        5-Listar libros por idioma
        6-Agregar libro manualmente
        7-Agregar autor manualmente
        8-Agregar libro desde API y guardar en BD
        9-Actualizar libro
        10-Eliminar libro
        11-Eliminar autor
        0-Salir

        Elija su opción deseada: """;

    private final String bienvenida = "Bienvenidos a literAlura";

    public String getMenu() {
        return menu;
    }

    public String getBienvenida() {
        return bienvenida;
    }
}
