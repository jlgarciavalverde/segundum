package segundum.servicios;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Categoria;
import segundum.repositorios.RepositorioCategoriasJPA;
import utils.LectorXML;
import utils.LectorXML.CategoriaWrapper;

public class ServicioCategorias implements IServicioCategorias {

    private RepositorioCategoriasJPA repositorio = FactoriaRepositorios.getRepositorio(Categoria.class);

    @Override
    public void cargarJerarquiaCategorias(String urlFichero) throws RepositorioException {
        try {
            File xmlFile = new File(urlFichero);
            if (!xmlFile.exists()) {
                throw new RepositorioException("El fichero XML no existe: " + urlFichero);
            }

            LectorXML lector = new LectorXML();
            List<Categoria> categoriasRaiz = lector.parse(xmlFile);

            for (Categoria c : categoriasRaiz) {
                try {
                    // Si existe, saltamos la categoría.
                    repositorio.getById(c.getId());
                    continue;
                } catch (EntidadNoEncontrada e) {
                    // Si no existe, guardamos la raíz.
                    guardarRecursivo(c);
                }
            }
        } catch (Exception e) {
            throw new RepositorioException("Error al cargar jerarquía de categorías desde el fichero XML", e);
        }
    }

    private void guardarRecursivo(Categoria categoria) throws RepositorioException {
        try {
            // CORRECCIÓN: Se inserta solo el padre.
            // Se asume que la entidad Categoria tiene CascadeType.ALL en la lista de subcategorías
            // para que JPA maneje la inserción recursiva de subcategorías automáticamente.
            repositorio.add(categoria);
            
            // Se eliminó la recursión explícita que causaba la doble inserción (Error 1062).
        } catch (RepositorioException e) {
            throw new RepositorioException("Error al guardar la categoría " + categoria.getId(), e);
        }
    }

    @Override
    public void modificarCategoria(String idCategoria, String nuevaDescripcion)
            throws RepositorioException, EntidadNoEncontrada {
        if (idCategoria == null || nuevaDescripcion == null) {
            throw new IllegalArgumentException("El ID de categoría y la descripción no pueden ser nulos");
        }

        Categoria categoria = repositorio.getById(idCategoria);
        categoria.setDescripcion(nuevaDescripcion);
        
        // Se asume que RepositorioJPA.update maneja el merge/commit necesario.
        repositorio.update(categoria);
    }

    @Override
    public List<String> getCategoriasRaiz() throws RepositorioException {
        List<String> resultado = new ArrayList<>();
        try {
            // Se utiliza una consulta JPQL eficiente en lugar de recuperar todas
            // las categorías e iterar
            List<Categoria> categorias = repositorio.getCategoriasRaiz();
            for (Categoria categoria : categorias) {
                resultado.add(categoria.getId());
            }
        } catch (Exception e) {
            throw new RepositorioException("Error al obtener las categorías raíz", e);
        }
        return resultado;
    }

    @Override
    public List<String> getDescendientes(String idCategoria) throws RepositorioException, EntidadNoEncontrada {
        if (idCategoria == null) {
            throw new IllegalArgumentException("El ID de categoría no puede ser nulo");
        }

        List<String> descendientes = new ArrayList<>();
        Categoria categoria = repositorio.getById(idCategoria);
        
        // Obtener recursivamente todos los descendientes usando la ruta
        // Esta consulta es más eficiente que iterar recursivamente
        List<Categoria> descendientesRecuperados = repositorio.getDescendientes(categoria.getRuta());
        for (Categoria desc : descendientesRecuperados) {
            descendientes.add(desc.getId());
        }
        
        return descendientes;
    }
}