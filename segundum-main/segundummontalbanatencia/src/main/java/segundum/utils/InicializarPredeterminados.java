package segundum.utils;

import segundum.modelo.Estado;
import segundum.servicios.ServicioProductos;
import segundum.servicios.ServicioUsuarios;
import factoriaRepositorios.RepositorioException;
import java.time.LocalDate;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import segundum.modelo.Usuario;
import java.util.List;

public class InicializarPredeterminados {

    private final ServicioProductos servicioProductos = new ServicioProductos();

    public void cargarProductosDePrueba() {
                try {
                        // Crear usuarios (vendedores)
                        ServicioUsuarios servicioUsuarios = new ServicioUsuarios();

                        String idVendedor1;
                        try {
                                idVendedor1 = servicioUsuarios.altaUsuario("Juan", "Pérez", "juan@example.com", "clave123",
                                                LocalDate.of(1990, 1, 1), "123456789");
                        } catch (RepositorioException e) {
                                System.err.println("Usuario 'juan@example.com' ya existe: buscando id existente...");
                                Repositorio<Usuario, String> repo = FactoriaRepositorios.getRepositorio(Usuario.class);
                                List<Usuario> todos = repo.getAll();
                                Usuario encontrado = null;
                                for (Usuario u : todos) {
                                        if (u.getEmail() != null && u.getEmail().equals("juan@example.com")) {
                                                encontrado = u;
                                                break;
                                        }
                                }
                                if (encontrado != null) {
                                        idVendedor1 = encontrado.getId();
                                } else {
                                        throw e; // no se encontró, propagar
                                }
                        }

                        String idVendedor2;
                        try {
                                idVendedor2 = servicioUsuarios.altaUsuario("Ana", "García", "ana@example.com", "clave456",
                                                LocalDate.of(1995, 5, 15), "987654321");
                        } catch (RepositorioException e) {
                                System.err.println("Usuario 'ana@example.com' ya existe: buscando id existente...");
                                Repositorio<Usuario, String> repo = FactoriaRepositorios.getRepositorio(Usuario.class);
                                List<Usuario> todos = repo.getAll();
                                Usuario encontrado = null;
                                for (Usuario u : todos) {
                                        if (u.getEmail() != null && u.getEmail().equals("ana@example.com")) {
                                                encontrado = u;
                                                break;
                                        }
                                }
                                if (encontrado != null) {
                                        idVendedor2 = encontrado.getId();
                                } else {
                                        throw e;
                                }
                        }

                        String idVendedor3;
                        try {
                                idVendedor3 = servicioUsuarios.altaUsuario("Carlos", "López", "carlos@example.com", "clave789",
                                                LocalDate.of(1985, 10, 20), "555555555");
                        } catch (RepositorioException e) {
                                System.err.println("Usuario 'carlos@example.com' ya existe: buscando id existente...");
                                Repositorio<Usuario, String> repo = FactoriaRepositorios.getRepositorio(Usuario.class);
                                List<Usuario> todos = repo.getAll();
                                Usuario encontrado = null;
                                for (Usuario u : todos) {
                                        if (u.getEmail() != null && u.getEmail().equals("carlos@example.com")) {
                                                encontrado = u;
                                                break;
                                        }
                                }
                                if (encontrado != null) {
                                        idVendedor3 = encontrado.getId();
                                } else {
                                        throw e;
                                }
                        }

                        System.out.println("Usuarios creados o encontrados con IDs: " + idVendedor1 + ", " + idVendedor2 + ", " + idVendedor3);

                        // Crear productos usando los IDs de los vendedores creados
                        // Usamos una categoría que sabemos que existe (ID "8" del XML Arte y ocio)
                        String idCategoria = "8";

                        servicioProductos.altaProducto("Producto 1", "Descripción del producto 1", 10.0, Estado.NUEVO, idCategoria,
                                        true, idVendedor1);
                        servicioProductos.altaProducto("Producto 2", "Descripción del producto 2", 20.0, Estado.BUEN_ESTADO,
                                        idCategoria, false, idVendedor2);
                        servicioProductos.altaProducto("Producto 3", "Descripción del producto 3", 30.0, Estado.NUEVO, idCategoria,
                                        true, idVendedor3);

                        System.out.println("Productos de prueba cargados exitosamente.");

                } catch (RepositorioException e) {
                        System.err.println("Error al cargar productos de prueba: " + e.getMessage());
                }
    }

    public static void main(String[] args) {
        InicializarPredeterminados inicializador = new InicializarPredeterminados();
        inicializador.cargarProductosDePrueba();
    }
}