package segundum.servicios;

import java.util.List;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Categoria;
import segundum.modelo.Estado;
import segundum.modelo.Producto;

public interface IServicioProductos {

    String altaProducto(String titutlo, String descripcion, double precio, Estado estado, String idCategoria,
            boolean envioDisponible, String idVendedor)
            throws RepositorioException;

    boolean asignarLugarDeRecogida(String idProducto, double longitud, double latitud, String descripcion)
            throws RepositorioException, EntidadNoEncontrada;

    void modificarProducto(String idProducto, double precio, String descripcion)
            throws RepositorioException, EntidadNoEncontrada;

    void addVisualizacion(String idProducto)
            throws RepositorioException, EntidadNoEncontrada;

    List<Producto> getHistorialMes(String mes, String año)
            throws RepositorioException, EntidadNoEncontrada;

    List<Producto> getProductosEnVenta(String idCategoria, String texto, Estado estado, double precioMaximo)
            throws RepositorioException, EntidadNoEncontrada;

    List<Producto> getProductosVendedor(String idVendedor)
            throws RepositorioException, EntidadNoEncontrada;

    List<Producto> getProductosMasVistos()
            throws RepositorioException, EntidadNoEncontrada;

}
