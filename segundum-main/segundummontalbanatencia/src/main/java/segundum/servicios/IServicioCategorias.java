package segundum.servicios;

import java.util.List;
import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.RepositorioException;

public interface IServicioCategorias {
    
    void cargarJerarquiaCategorias(String urlFichero)
        throws RepositorioException;

    void modificarCategoria(String idCategoria, String nuevaDescripcion)
        throws RepositorioException, EntidadNoEncontrada;

    // Devuelve una listado con los ids de la categorías
    List<String> getCategoriasRaiz() 
        throws RepositorioException, EntidadNoEncontrada;

    // Devuelve una listado con los ids de la categorías que son subcategoria de la pasada como parámetro
    List<String> getDescendientes(String idCategoria)
        throws RepositorioException, EntidadNoEncontrada;
        
}
