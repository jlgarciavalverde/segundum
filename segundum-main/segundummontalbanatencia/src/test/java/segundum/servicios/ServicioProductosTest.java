package segundum.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Categoria;
import segundum.modelo.Estado;
import segundum.modelo.LugarDeRecogida;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;

class ServicioProductosTest {

    private ServicioProductos servicioProductos;
    private Repositorio<Producto, String> repositorioProductos;
    private Repositorio<Categoria, String> repositorioCategorias;
    private Repositorio<Usuario, String> repositorioUsuarios;

    private static final String ID_PRODUCTO = "P123";
    private static final String ID_CATEGORIA = "CAT_A";
    private static final String ID_CATEGORIA_HIJA = "CAT_H";
    private static final String ID_VENDEDOR = "VEND_1";
    private static final double PRECIO_OK = 100.0;
    private static final Estado ESTADO_INICIAL = Estado.ACEPTABLE;
    private static final String TITULO_OK = "Tablet Samsung";
    private static final String DESCRIPCION_OK = "Tablet poco usada.";

    @BeforeEach
    void preparar() throws RepositorioException {
        TestDatabaseUtils.limpiarBaseDeDatos();

        servicioProductos = new ServicioProductos();
        repositorioProductos = FactoriaRepositorios.getRepositorio(Producto.class);
        repositorioCategorias = FactoriaRepositorios.getRepositorio(Categoria.class);
        repositorioUsuarios = FactoriaRepositorios.getRepositorio(Usuario.class);

        crearDependenciasBase();
    }

    @AfterEach
    void finalizar() {
        TestDatabaseUtils.limpiarBaseDeDatos();
    }

    private void crearDependenciasBase() throws RepositorioException {
        Categoria cat = new Categoria();
        cat.setId(ID_CATEGORIA);
        cat.setNombre("Electrónica");
        repositorioCategorias.add(cat);

        Usuario vend = new Usuario();
        vend.setId(ID_VENDEDOR);
        vend.setEmail("vendedor@test.com");
        vend.setNombre("Vendedor Base");
        vend.setApellidos("V. Base");
        vend.setClave("pass");
        vend.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        repositorioUsuarios.add(vend);
    }

    private String crearProductoBase(String idReferencia, String titulo, double precio, Estado estado)
            throws RepositorioException {
        return servicioProductos.altaProducto(
                titulo, DESCRIPCION_OK, precio, estado, ID_CATEGORIA, true, ID_VENDEDOR);
    }

    @Test
    void altaProducto_persisteProductoCorrectamente() throws RepositorioException, EntidadNoEncontrada {
        String idRetornado = crearProductoBase(ID_PRODUCTO, TITULO_OK, PRECIO_OK, ESTADO_INICIAL);

        Producto productoPersistido = repositorioProductos.getById(idRetornado);

        assertThat(productoPersistido).isNotNull();
        assertThat(productoPersistido.getTitulo()).isEqualTo(TITULO_OK);
        assertThat(productoPersistido.getPrecio()).isEqualTo(PRECIO_OK);
        assertThat(productoPersistido.getCategoria().getId()).isEqualTo(ID_CATEGORIA);
    }

    @Test
    void altaProducto_conEstadoNulo_lanzaIllegalArgumentException() {
        assertThatThrownBy(() -> servicioProductos.altaProducto(TITULO_OK, DESCRIPCION_OK, PRECIO_OK, null,
                ID_CATEGORIA, true, ID_VENDEDOR))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("El estado es obligatorio");
    }

    @Test
    void altaProducto_conPrecioNegativo_lanzaIllegalArgumentException() {
        assertThatThrownBy(() -> servicioProductos.altaProducto(TITULO_OK, DESCRIPCION_OK, -5.0, ESTADO_INICIAL,
                ID_CATEGORIA, true, ID_VENDEDOR))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("El precio no puede ser negativo");
    }

    @Test
    void modificarProducto_actualizaPrecioYDescripcion() throws RepositorioException, EntidadNoEncontrada {
        String idProducto = crearProductoBase(ID_PRODUCTO, TITULO_OK, PRECIO_OK, ESTADO_INICIAL);

        final double nuevoPrecio = 150.0;
        final String nuevaDescripcion = "Descripción muy mejorada";

        servicioProductos.modificarProducto(idProducto, nuevoPrecio, nuevaDescripcion);

        Producto productoModificado = repositorioProductos.getById(idProducto);

        assertThat(productoModificado.getPrecio()).isEqualTo(nuevoPrecio);
        assertThat(productoModificado.getDescripcion()).isEqualTo(nuevaDescripcion);
        assertThat(productoModificado.getTitulo()).isEqualTo(TITULO_OK);
    }

    @Test
    void modificarProducto_ignoraPrecioNegativo() throws RepositorioException, EntidadNoEncontrada {
        String idProducto = crearProductoBase(ID_PRODUCTO, TITULO_OK, PRECIO_OK, ESTADO_INICIAL);

        servicioProductos.modificarProducto(idProducto, -10.0, null);

        Producto productoModificado = repositorioProductos.getById(idProducto);
        assertThat(productoModificado.getPrecio()).isEqualTo(PRECIO_OK);
    }

    @Test
    void modificarProducto_ignoraDescripcionNulaOVacia() throws RepositorioException, EntidadNoEncontrada {
        String idProducto = crearProductoBase(ID_PRODUCTO, TITULO_OK, PRECIO_OK, ESTADO_INICIAL);

        servicioProductos.modificarProducto(idProducto, PRECIO_OK, " ");

        Producto productoModificado = repositorioProductos.getById(idProducto);
        assertThat(productoModificado.getDescripcion()).isEqualTo(DESCRIPCION_OK);
    }

    @Test
    void addVisualizacion_incrementaContadorCorrectamente() throws RepositorioException, EntidadNoEncontrada {
        String idProducto = crearProductoBase(ID_PRODUCTO, TITULO_OK, PRECIO_OK, ESTADO_INICIAL);

        servicioProductos.addVisualizacion(idProducto);
        servicioProductos.addVisualizacion(idProducto);

        Producto productoActualizado = repositorioProductos.getById(idProducto);
        assertThat(productoActualizado.getVisualizaciones()).isEqualTo(2);
    }

    @Test
    void getHistorialMes_devuelveProductosOrdenadosPorVisualizaciones()
            throws RepositorioException, EntidadNoEncontrada {
        final int MES = LocalDateTime.now().getMonthValue();
        final int ANIO = LocalDateTime.now().getYear();

        String id1 = crearProductoYSetearVisualizaciones("P1", 5, MES, ANIO);
        String id2 = crearProductoYSetearVisualizaciones("P2", 15, MES, ANIO);
        String id3 = crearProductoYSetearVisualizaciones("P3", 10, MES, ANIO);

        crearProductoYSetearVisualizaciones("P_OTRO", 50, MES % 12 + 1, ANIO);

        List<Producto> historial = servicioProductos.getHistorialMes(String.valueOf(MES), String.valueOf(ANIO));

        assertThat(historial).hasSize(3);
        assertThat(historial.get(0).getId()).isEqualTo(id2);
        assertThat(historial.get(1).getId()).isEqualTo(id3);
        assertThat(historial.get(2).getId()).isEqualTo(id1);
    }

    private String crearProductoYSetearVisualizaciones(String id, int visualizaciones, int mes, int anio)
            throws RepositorioException, EntidadNoEncontrada {
        String idReal = servicioProductos.altaProducto(
                "Prod " + id, "Desc", 10.0, ESTADO_INICIAL, ID_CATEGORIA, false, ID_VENDEDOR);

        Producto producto = repositorioProductos.getById(idReal);
        producto.setVisualizaciones(visualizaciones);
        producto.setFechaPublicacion(LocalDateTime.of(anio, mes, 1, 10, 0));

        repositorioProductos.update(producto);

        return idReal;
    }

    @Test
    void getProductosEnVenta_filtraPorEstadoIgualOMejorYPrecioMaximo()
            throws RepositorioException, EntidadNoEncontrada {
        Categoria catH = new Categoria();
        catH.setId(ID_CATEGORIA_HIJA);
        catH.setNombre("Smartphones");
        repositorioCategorias.add(catH);

        String idPOK = crearProductoBase("P_OK", "Samsung A", 90.0, Estado.BUEN_ESTADO);
        crearProductoBase("P_MAL", "Motorola Z", 50.0, Estado.PARA_PIEZAS_O_REPARAR);
        crearProductoBase("P_CARO", "Apple X", 1500.0, Estado.NUEVO);

        String idPMEJOR = servicioProductos.altaProducto(
                "Google P", DESCRIPCION_OK, 90.0, Estado.COMO_NUEVO, ID_CATEGORIA, true, ID_VENDEDOR);

        List<Producto> resultados = servicioProductos.getProductosEnVenta(
                null, null, Estado.BUEN_ESTADO, 100.0);

        assertThat(resultados).hasSize(2);
        assertThat(resultados).extracting(Producto::getId).containsExactlyInAnyOrder(idPOK, idPMEJOR);
    }

    @Test
    void getProductosVendedor_devuelveSoloProductosDelVendedor() throws RepositorioException, EntidadNoEncontrada {
        // Given: Otro vendedor con sus propios productos
        String idVendedor2 = "VEND_2";
        Usuario vendedor2 = new Usuario();
        vendedor2.setId(idVendedor2);
        vendedor2.setEmail("vendedor2@test.com");
        vendedor2.setNombre("Vendedor 2");
        vendedor2.setApellidos("V. Dos");
        vendedor2.setClave("pass");
        vendedor2.setFechaNacimiento(LocalDate.of(1995, 5, 5));
        repositorioUsuarios.add(vendedor2);

        // Given: Productos del vendedor principal
        String idP1 = crearProductoBase("P1", "Producto 1 V1", 10.0, Estado.BUEN_ESTADO);
        String idP2 = crearProductoBase("P2", "Producto 2 V1", 20.0, Estado.NUEVO);

        // Given: Producto del vendedor 2
        servicioProductos.altaProducto(
                "Producto V2", "Desc V2", 30.0, Estado.ACEPTABLE, ID_CATEGORIA, true, idVendedor2);

        // When: Solicitamos productos del vendedor principal
        List<Producto> productosVendedor1 = servicioProductos.getProductosVendedor(ID_VENDEDOR);

        // Then: Solo obtenemos los 2 productos del vendedor principal
        assertThat(productosVendedor1).hasSize(2);
        assertThat(productosVendedor1).extracting(Producto::getId).containsExactlyInAnyOrder(idP1, idP2);
    }
}