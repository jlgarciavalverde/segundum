package segundum.servicios;

import java.time.LocalDateTime;
import java.util.LinkedList;
import java.util.List;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Categoria;
import segundum.modelo.Estado;
import segundum.modelo.LugarDeRecogida;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;
import segundum.repositorios.RepositorioProductosJPA;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import segundum.servicios.ServicioCategorias;

public class ServicioProductos implements IServicioProductos {

    private Repositorio<Categoria, String> repositorioCategoria = FactoriaRepositorios.getRepositorio(Categoria.class);
    private Repositorio<Producto, String> repositorioProducto = FactoriaRepositorios.getRepositorio(Producto.class);
    private Repositorio<Usuario, String> repositorioUsuario = FactoriaRepositorios.getRepositorio(Usuario.class);
    private ServicioCategorias servicioCategorias = new ServicioCategorias();

    @Override
    public String altaProducto(String titutlo, String descripcion, double precio, Estado estado, String idCategoria,
            boolean envioDisponible, String idVendedor) throws RepositorioException {

        if (titutlo == null || titutlo.trim().isEmpty()) {
            throw new IllegalArgumentException("El título es obligatorio");
        } else if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria");
        } else if (precio < 0.0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        } else if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        } else if (idCategoria == null || idCategoria.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID de la categoría es obligatorio");
        } else if (idVendedor == null || idVendedor.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del vendedor es obligatorio");
        } else {
            Producto producto = new Producto();
            producto.setTitulo(titutlo.trim());
            producto.setDescripcion(descripcion.trim());
            producto.setPrecio(precio);
            producto.setEstado(estado);
            producto.setFechaPublicacion(LocalDateTime.now());
            // Obtener y asignar categoría (debe existir)
            try {
                Categoria categoria = repositorioCategoria.getById(idCategoria);
                producto.setCategoria(categoria);
            } catch (EntidadNoEncontrada enf) {
                throw new RepositorioException("Categoría no encontrada: " + idCategoria, enf);
            }

            // Obtener y asignar vendedor (debe existir)
            try {
                Usuario vendedor = repositorioUsuario.getById(idVendedor);
                producto.setVendedor(vendedor);
            } catch (EntidadNoEncontrada enf) {
                throw new RepositorioException("Vendedor no encontrado: " + idVendedor, enf);
            }
            producto.setVisualizaciones(0);
            producto.setEnvioDisponible(envioDisponible);

            // El producto crea su lugar de recogida con valores por defecto
            LugarDeRecogida lugar = new LugarDeRecogida();
            lugar.setDescripcion("");
            lugar.setLongitud(0.0);
            lugar.setLatitud(0.0);
            producto.setLugarDeRecogida(lugar);

            String idProducto = repositorioProducto.add(producto);

            return idProducto;
        }

    }

    @Override
    public boolean asignarLugarDeRecogida(String idProducto, double longitud, double latitud, String descripcion)
            throws RepositorioException, EntidadNoEncontrada {
        LugarDeRecogida lugar = new LugarDeRecogida();
        lugar.setLongitud(longitud);
        lugar.setLatitud(latitud);
        lugar.setDescripcion(descripcion);

        Producto producto = repositorioProducto.getById(idProducto);
        producto.setLugarDeRecogida(lugar);
        repositorioProducto.update(producto);
        return true;

    }

    @Override
    public void modificarProducto(String idProducto, double precio, String descripcion)
            throws RepositorioException, EntidadNoEncontrada {
        Producto producto = repositorioProducto.getById(idProducto);
        // Si se pasa precio negativo se interpretará como "no modificar precio"
        if (precio >= 0.0) {
            producto.setPrecio(precio);
        }
        // Si la descripción es nula o vacía, no la modificamos
        if (descripcion != null && !descripcion.trim().isEmpty()) {
            producto.setDescripcion(descripcion.trim());
        }
        repositorioProducto.update(producto);
    }

    @Override
    public void addVisualizacion(String idProducto) throws RepositorioException, EntidadNoEncontrada {
        Producto producto = repositorioProducto.getById(idProducto);
        producto.incrementarVisualizaciones();
        repositorioProducto.update(producto);
    }

    @Override
    public List<Producto> getHistorialMes(String mes, String año) throws RepositorioException, EntidadNoEncontrada {
        try {
            RepositorioProductosJPA repoJPA = (RepositorioProductosJPA) repositorioProducto;
            return repoJPA.getHistorialMes(Integer.parseInt(mes), Integer.parseInt(año));
        } catch (NumberFormatException e) {
            throw new RepositorioException("Mes o año inválidos", e);
        } catch (RuntimeException e) {
            throw new RepositorioException("Error al obtener el historial del mes", e);
        }
    }

    @Override
    public List<Producto> getProductosEnVenta(String idCategoria, String texto, Estado estado, double precioMaximo)
            throws RepositorioException, EntidadNoEncontrada {
        try {
            // Obtener descendientes si hay categoría
            final Set<String> categoriasAceptadas;
            if (idCategoria != null && !idCategoria.trim().isEmpty()) {
                List<String> descendientes = servicioCategorias.getDescendientes(idCategoria);
                categoriasAceptadas = new HashSet<>();
                categoriasAceptadas.add(idCategoria);
                if (descendientes != null) {
                    categoriasAceptadas.addAll(descendientes);
                }
            } else {
                categoriasAceptadas = null;
            }
            
            // Convertir estado a string si es necesario para la consulta
            String estadoStr = (estado != null) ? estado.toString() : null;
            
            RepositorioProductosJPA repoJPA = (RepositorioProductosJPA) repositorioProducto;
            List<Producto> productos = repoJPA.getProductosEnVenta(idCategoria, texto, estadoStr, precioMaximo);
            
            // Si hay filtro por categoría con descendientes, filtrar por el conjunto de categorías
            if (categoriasAceptadas != null) {
                productos = productos.stream()
                    .filter(p -> p.getCategoria() != null && categoriasAceptadas.contains(p.getCategoria().getId()))
                    .collect(java.util.stream.Collectors.toList());
            }
            
            return productos;
        } catch (RuntimeException e) {
            throw new RepositorioException("Error al obtener productos en venta", e);
        }
    }

    @Override
    public List<Producto> getProductosVendedor(String idVendedor) throws RepositorioException, EntidadNoEncontrada {
        // Cast to the specific implementation to access the custom method
        RepositorioProductosJPA repoJPA = (RepositorioProductosJPA) repositorioProducto;
        return repoJPA.getByVendedor(idVendedor);
    }

    /**
     * Recupera un producto por su id para usos de UI.
     */
    public Producto getProductoById(String idProducto) throws RepositorioException, EntidadNoEncontrada {
        return repositorioProducto.getById(idProducto);
    }

    @Override
    public List<Producto> getProductosMasVistos()
    {
        try {
            RepositorioProductosJPA repoJPA = (RepositorioProductosJPA) repositorioProducto;
            return repoJPA.getTopMasVistos(6);
        } catch (RepositorioException e) {
            return new LinkedList<Producto>();
        }
    }

}