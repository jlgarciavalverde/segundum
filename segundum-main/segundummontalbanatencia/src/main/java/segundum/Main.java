package segundum;

import segundum.utils.InicializarCategorias;
import segundum.utils.InicializarPredeterminados;

public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("Ejecutando InicializarCategorias...");
            InicializarCategorias.main(new String[]{"src/main/resources"});

            System.out.println("Ejecutando InicializarPredeterminados...");
            InicializarPredeterminados.main(args);

            System.out.println("Inicialización completada exitosamente.");
        } catch (Exception e) {
            System.err.println("Error durante la inicialización: " + e.getMessage());
            e.printStackTrace();
        }
    }
}