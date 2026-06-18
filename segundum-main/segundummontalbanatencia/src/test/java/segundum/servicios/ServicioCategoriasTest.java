package segundum.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Categoria;

class ServicioCategoriasTest {

    private ServicioCategorias servicioCategorias;
    private Repositorio<Categoria, String> repositorioCategorias;
    private String rutaXml;

    @BeforeEach
    void preparar() throws URISyntaxException {
        // Inicialización del recurso XML
        rutaXml = obtenerRutaRecurso("categorias-test.xml");
        
        // Limpieza de la Base de Datos: CRÍTICO
        TestDatabaseUtils.limpiarBaseDeDatos(); 
        
        servicioCategorias = new ServicioCategorias();
        repositorioCategorias = FactoriaRepositorios.getRepositorio(Categoria.class);
    }
    
    @AfterEach
    void finalizar() {
        TestDatabaseUtils.limpiarBaseDeDatos();
    }
    

    @Test
    void cargarJerarquiaCategorias_persisteEstructuraCompleta() throws RepositorioException, EntidadNoEncontrada {
        servicioCategorias.cargarJerarquiaCategorias(rutaXml);

        List<String> categoriasRaiz = servicioCategorias.getCategoriasRaiz();
        
        assertThat(categoriasRaiz).containsExactly("cat-raiz"); 

        List<String> descendientes = servicioCategorias.getDescendientes("cat-raiz");
        assertThat(descendientes).containsExactly("cat-hija"); 
    }

    @Test
    void cargarJerarquiaCategorias_verificaRelacionPadreHijo() throws RepositorioException, EntidadNoEncontrada {
        servicioCategorias.cargarJerarquiaCategorias(rutaXml);

        Categoria categoriaRaiz = repositorioCategorias.getById("cat-raiz");
        Categoria categoriaHija = repositorioCategorias.getById("cat-hija");

        assertThat(categoriaRaiz).isNotNull();
        assertThat(categoriaHija).isNotNull();
        
        assertThat(categoriaHija.getPadre()).isNotNull();
        assertThat(categoriaHija.getPadre().getId()).isEqualTo("cat-raiz");
        
        assertThat(categoriaRaiz.getSubcategorias()).extracting(Categoria::getId).contains("cat-hija");
    }

    @Test
    void modificarCategoria_actualizaLaDescripcion() throws RepositorioException, EntidadNoEncontrada {
        servicioCategorias.cargarJerarquiaCategorias(rutaXml);

        final String nuevaDescripcion = "Descripción actualizada";
        servicioCategorias.modificarCategoria("cat-raiz", nuevaDescripcion);

        Categoria categoriaModificada = repositorioCategorias.getById("cat-raiz");
        assertThat(categoriaModificada.getDescripcion()).isEqualTo(nuevaDescripcion);
    }

    @Test
    void getCategoriasRaiz_devuelveSoloCategoriasSinPadre() throws RepositorioException {
        servicioCategorias.cargarJerarquiaCategorias(rutaXml);

        List<String> categoriasRaiz = servicioCategorias.getCategoriasRaiz();

        assertThat(categoriasRaiz).isNotEmpty();
        assertThat(categoriasRaiz).containsExactly("cat-raiz");
        assertThat(categoriasRaiz).doesNotContain("cat-hija");
    }

    @Test
    void getDescendientes_devuelveTodosLosDescendientes() throws RepositorioException, EntidadNoEncontrada {
        servicioCategorias.cargarJerarquiaCategorias(rutaXml);

        List<String> descendientes = servicioCategorias.getDescendientes("cat-raiz");

        assertThat(descendientes).containsExactly("cat-hija"); 
    }

    @Test
    void modificarCategoria_conIdInexistente_lanzaExcepcion() {
        assertThatThrownBy(() -> servicioCategorias.modificarCategoria(
                "id-inexistente",
                "Nueva descripción"))
                .isInstanceOf(EntidadNoEncontrada.class)
                // CORRECCIÓN: Soluciona el 'Unresolved compilation problem'
                .hasMessageContaining("id-inexistente"); 
    }

    @Test
    void getDescendientes_conIdInexistente_lanzaExcepcion() {
        assertThatThrownBy(() -> servicioCategorias.getDescendientes("id-inexistente"))
                .isInstanceOf(EntidadNoEncontrada.class)
                // CORRECCIÓN: Soluciona el 'Unresolved compilation problem'
                .hasMessageContaining("id-inexistente"); 
    }

    @Test
    void cargarJerarquiaCategorias_conFicheroInexistente_lanzaExcepcion() {
        assertThatThrownBy(() -> servicioCategorias.cargarJerarquiaCategorias(
                "/ruta/inexistente/archivo.xml"))
                .isInstanceOf(RepositorioException.class); 
    }

    private String obtenerRutaRecurso(String nombreArchivo) throws URISyntaxException {
        URL recurso = ClassLoader.getSystemResource(nombreArchivo);
        if (recurso == null) {
            throw new IllegalStateException("No se encontró el recurso " + nombreArchivo);
        }
        return new File(recurso.toURI()).getAbsolutePath(); 
    }
}