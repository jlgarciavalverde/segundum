package segundum.utils;

import segundum.servicios.ServicioCategorias;
import factoriaRepositorios.RepositorioException;

import java.io.File;

public class InicializarCategorias {

    private final ServicioCategorias servicioCategorias = new ServicioCategorias();

    public void cargarCategoriasDesdeXML(String rutaDirectorio) {
        File directorio = new File(rutaDirectorio);

        if (!directorio.exists() || !directorio.isDirectory()) {
            System.err.println("El directorio especificado no existe o no es un directorio: " + rutaDirectorio);
            return;
        }

        File[] archivos = directorio.listFiles((dir, name) -> name.endsWith(".xml"));

        if (archivos != null && archivos.length > 0) {
            for (File archivo : archivos) {
                try {
                    servicioCategorias.cargarJerarquiaCategorias(archivo.getAbsolutePath());
                } catch (RepositorioException e) {
                    System.err.println("Error al cargar categorías desde " + archivo.getName() + ": " + e.getMessage());
                    e.printStackTrace(); // Log detailed error for debugging
                }
            }
        } else {
            System.out.println("No se encontraron archivos XML en el directorio: " + rutaDirectorio);
        }
    }

    public static void main(String[] args) {
        String rutaDirectorio = args.length > 0 ? args[0] : "src/main/resources"; // Use argument or default path
        InicializarCategorias inicializador = new InicializarCategorias();
        inicializador.cargarCategoriasDesdeXML(rutaDirectorio);
    }
}