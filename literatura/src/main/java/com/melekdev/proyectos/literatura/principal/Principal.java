package com.melekdev.proyectos.literatura.principal;
import com.melekdev.proyectos.literatura.service.MenuService;
import com.melekdev.proyectos.literatura.ui.Menu;

import java.util.InputMismatchException;
import java.util.Scanner;

public class Principal {

    private final MenuService menuService;

    public Principal(MenuService menuService) {
        this.menuService = menuService;
    }

    public void EjecutarAplicacion() {
        Menu menu = new Menu();
        Scanner teclado = new Scanner(System.in);
        System.out.println(menu.getBienvenida());
        int opcion;
        do {
            try {
                System.out.print(menu.getMenu() + " ");
                opcion = teclado.nextInt();
                teclado.nextLine();
                switch (opcion) {
                    case 1:
                        menuService.buscarLibroPorTitulo();
                        break;
                    case 2:
                        menuService.listarLibrosRegistrados();
                        break;
                    case 3:
                        menuService.listarAutoresRegistrados();
                        break;
                    case 4:
                        menuService.listarAutoresVivosEnAnio();
                        break;
                    case 5:
                        menuService.listarLibrosPorIdioma();
                        break;
                    case 6:
                        menuService.agregarLibroManual();
                        break;
                    case 7:
                        menuService.agregarAutorManual();
                        break;
                    case 8:
                        menuService.guardarLibro();
                        break;
                    case 9:
                        menuService.actualizarLibro();
                        break;
                    case 10:
                        menuService.eliminarLibro();
                        break;
                    case 11:
                        menuService.eliminarAutor();
                        break;
                    case 0:
                        System.out.println("¡Hasta luego!");
                        break;
                    default:
                        System.out.println("Opción no válida");
                }
            } catch (InputMismatchException e) {
                System.out.println("Error: ingrese un número");
                opcion = -1;
                teclado.nextLine();
            }
        } while (opcion != 0);
        // No cierres el Scanner aquí si lo usas en otros lados
        // teclado.close();
    }
}
