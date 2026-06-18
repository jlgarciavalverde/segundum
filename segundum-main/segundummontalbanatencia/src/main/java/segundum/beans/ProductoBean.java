package segundum.beans;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import javax.inject.Inject;
import segundum.servicios.ServicioProductos;
import segundum.servicios.ServicioCategorias;
import segundum.modelo.Categoria;
import segundum.modelo.Estado;
import segundum.modelo.Producto;
import segundum.modelo.Usuario;
import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import factoriaRepositorios.RepositorioException;
import org.primefaces.PrimeFaces;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;

@Named
@ViewScoped
public class ProductoBean implements Serializable {

    @Inject
    private SessionBean sessionBean;

    private String titulo;
    private String descripcion;
    private double precio;
    private Estado estado = Estado.NUEVO;
    private String idCategoria;
    private boolean envioDisponible;
    private double lugarLongitud;
    private double lugarLatitud;
    private String lugarDescripcion;

    private List<Categoria> categorias;

    private final ServicioProductos servicioProductos = new ServicioProductos();
    private final ServicioCategorias servicioCategorias = new ServicioCategorias();

    // --- Campos para edición ---
    private String editarIdProducto;
    private boolean editMode = false;
    // If non-null, indicates where to return after creating a product (e.g. "mis")
    private String returnTo;
    // --- Campos para búsqueda ---
    private String textoBusqueda;
    private double precioMaximoBusqueda = -1.0;
    private Estado estadoFiltro;
    private List<Producto> resultadosBusqueda = new ArrayList<>();
    
    /**
     * Verifica si hay un usuario logueado. Muestra popup si no.
     * @return true si está logueado, false si no
     */
    private boolean verificarSesion() {
        Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
        if (usuario == null) {
            PrimeFaces.current().executeScript("PF('dlgRequiereLogin').show();");
            return false;
        }
        return true;
    }
    
    /**
     * Navega a la página de crear producto (solo si está logueado)
     */
    public String irACrearProducto() {
        if (!verificarSesion()) {
            return null;
        }
        return "crearProducto.xhtml?faces-redirect=true";
    }
    
    /**
     * Navega a la página de mis productos (solo si está logueado)
     */
    public String irAMisProductos() {
        if (!verificarSesion()) {
            return null;
        }
        return "misProductos.xhtml?faces-redirect=true";
    }
    
    /**
     * Verifica sesión y redirige a login si no está autenticado (para usar en preRenderView)
     */
    public void verificarYRedirigirLogin() {
        Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
        if (usuario == null) {
            try {
                FacesContext.getCurrentInstance().getExternalContext().redirect(
                    FacesContext.getCurrentInstance().getExternalContext().getRequestContextPath() + "/login.xhtml"
                );
            } catch (Exception e) {
                // Log error
            }
        }
    }

    @PostConstruct
    public void init() {
        try {
            List<String> idsRaiz = servicioCategorias.getCategoriasRaiz();
            categorias = new ArrayList<>();
            Repositorio<Categoria, String> repoCat = FactoriaRepositorios.getRepositorio(Categoria.class);
            for (String id : idsRaiz) {
                try {
                    categorias.add(repoCat.getById(id));
                } catch (EntidadNoEncontrada enf) {
                    // Skip missing category but log
                    System.err.println("Categoría raíz no encontrada: " + id);
                }
            }
        } catch (RepositorioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar las categorías"));
        }
    }

    public List<Producto> getProductosMasVistos() {
        return servicioProductos.getProductosMasVistos();
    }

    public List<Producto> getMisProductos() {
        // Verificar sesión
        if (!verificarSesion()) {
            return new ArrayList<>();
        }
        
        Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
        try {
            return servicioProductos.getProductosVendedor(usuario.getId());
        } catch (RepositorioException | EntidadNoEncontrada e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudieron cargar sus productos"));
            return new ArrayList<>();
        }
    }

    // --- Búsqueda de productos ---
    public String buscarProductos() {
        // La búsqueda es PÚBLICA - no requiere autenticación
        String categoriaId = this.idCategoria; // use selected category from bean
        try {
            double precio = this.precioMaximoBusqueda;
            Estado estado = this.estadoFiltro;
            this.resultadosBusqueda = servicioProductos.getProductosEnVenta(categoriaId, textoBusqueda, estado, precio);
        } catch (RepositorioException | EntidadNoEncontrada e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Error al buscar productos"));
            this.resultadosBusqueda = new ArrayList<>();
        }
        return null; // stay on same page
    }

    // --- Detalle de producto (vista pública para usuario autenticado) ---
    private String detalleIdProducto;
    private Producto detalleProducto;

    public String getDetalleIdProducto() {
        return detalleIdProducto;
    }

    public void setDetalleIdProducto(String detalleIdProducto) {
        this.detalleIdProducto = detalleIdProducto;
    }

    public Producto getDetalleProducto() {
        return detalleProducto;
    }

    /**
     * Carga los datos del producto para la vista de detalle.
     * Se usa desde preRenderView en la página JSF.
     */
    public void cargarDetalleProducto() {
        try {
            String idToLoad = this.detalleIdProducto;
            if (idToLoad == null || idToLoad.isEmpty()) {
                idToLoad = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("idProducto");
            }
            if (idToLoad == null || idToLoad.isEmpty()) {
                return;
            }

            // Comprobar que hay un usuario autenticado
            Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
            if (usuario == null) {
                try {
                    FacesContext.getCurrentInstance().getExternalContext().redirect("/login.xhtml");
                } catch (Exception ex) {
                    // ignore
                }
                return;
            }

            // Incrementar visualizaciones y recargar el producto para mostrar el nuevo valor
            try {
                servicioProductos.addVisualizacion(idToLoad);
            } catch (RepositorioException | EntidadNoEncontrada e) {
                // No bloqueamos la vista si no se puede incrementar
                System.err.println("No se pudo incrementar visualizaciones: " + e.getMessage());
            }

            this.detalleProducto = servicioProductos.getProductoById(idToLoad);

        } catch (RepositorioException | EntidadNoEncontrada e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cargar el detalle del producto"));
        }
    }

    /**
     * Preparar y cargar detalle para apertura en un diálogo/modal.
     * Llamado desde AJAX cuando se pulsa "Ver".
     */
    public void abrirDetalle(String idProducto) {
        this.detalleIdProducto = idProducto;
        cargarDetalleProducto();
    }

    /**
     * Versión sin parámetros: usar con <f:setPropertyActionListener> desde la vista
     */
    public void abrirDetalle() {
        cargarDetalleProducto();
    }

    public List<Producto> getResultadosBusqueda() {
        return resultadosBusqueda;
    }

    public String getTextoBusqueda() {
        return textoBusqueda;
    }

    public void setTextoBusqueda(String textoBusqueda) {
        this.textoBusqueda = textoBusqueda;
    }

    public double getPrecioMaximoBusqueda() {
        return precioMaximoBusqueda;
    }

    public void setPrecioMaximoBusqueda(double precioMaximoBusqueda) {
        this.precioMaximoBusqueda = precioMaximoBusqueda;
    }

    public Estado getEstadoFiltro() {
        return estadoFiltro;
    }

    public void setEstadoFiltro(Estado estadoFiltro) {
        this.estadoFiltro = estadoFiltro;
    }

    /**
     * Carga el producto cuando se accede a la página de edición.
     * Llama desde preRenderView en la página JSF.
     */
    public void cargarProducto() {
        // Verificar sesión
        if (!verificarSesion()) {
            return;
        }
        
        try {
            String idToLoad = this.editarIdProducto;
            if (idToLoad == null || idToLoad.isEmpty()) {
                idToLoad = FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("idProducto");
            }
            if (idToLoad == null || idToLoad.isEmpty()) {
                return;
            }
            Producto p = servicioProductos.getProductoById(idToLoad);
            Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
            if (usuario == null || p.getVendedor() == null || !usuario.getId().equals(p.getVendedor().getId())) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No tiene permisos para editar este producto"));
                return;
            }
            // Poblar campos del bean para edición
            this.editarIdProducto = p.getId();
            this.titulo = p.getTitulo();
            this.descripcion = p.getDescripcion();
            this.precio = p.getPrecio();
            this.estado = p.getEstado();
            this.idCategoria = (p.getCategoria() != null) ? p.getCategoria().getId() : null;
            this.editMode = true;
        } catch (EntidadNoEncontrada | RepositorioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cargar el producto"));
        }
    }

    public String actualizarProducto() {
        // Verificar sesión
        if (!verificarSesion()) {
            return null;
        }
        
        if (!editMode || editarIdProducto == null) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Ningún producto cargado para editar"));
            return null;
        }
        try {
            servicioProductos.modificarProducto(editarIdProducto, precio, descripcion);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto \"" + titulo + "\" actualizado correctamente"));
            // Mostrar diálogo - no redirigir automáticamente
            PrimeFaces.current().executeScript("PF('productoActualizado').show()");
            return null;
        } catch (EntidadNoEncontrada | RepositorioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al actualizar", e.getMessage()));
            return null;
        }
    }

    public String crearProducto() {
        // Verificar sesión
        if (!verificarSesion()) {
            return null;
        }
        
        Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");

        try {
            String idProducto = servicioProductos.altaProducto(titulo, descripcion, precio, estado, idCategoria, envioDisponible, usuario.getId());
            // Asignar lugar de recogida (puede lanzar EntidadNoEncontrada)
            try {
                servicioProductos.asignarLugarDeRecogida(idProducto, lugarLongitud, lugarLatitud, lugarDescripcion);
            } catch (EntidadNoEncontrada enf) {
                // Si no se puede asignar lugar, registramos y continuamos
                System.err.println("No se pudo asignar lugar de recogida: " + enf.getMessage());
            }
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Éxito", "Producto \"" + titulo + "\" creado correctamente"));
            // Mostrar diálogo - no redirigir automáticamente
            PrimeFaces.current().executeScript("PF('productoCreado').show()");
            return null;
        } catch (IllegalArgumentException | RepositorioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error al crear producto", e.getMessage()));
            return null;
        }
    }

    public String getReturnTo() {
        return returnTo;
    }

    public void setReturnTo(String returnTo) {
        this.returnTo = returnTo;
    }

    // Getters and Setters

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(String idCategoria) {
        this.idCategoria = idCategoria;
    }

    public boolean isEnvioDisponible() {
        return envioDisponible;
    }

    public void setEnvioDisponible(boolean envioDisponible) {
        this.envioDisponible = envioDisponible;
    }

    public double getLugarLongitud() {
        return lugarLongitud;
    }

    public void setLugarLongitud(double lugarLongitud) {
        this.lugarLongitud = lugarLongitud;
    }

    public double getLugarLatitud() {
        return lugarLatitud;
    }

    public void setLugarLatitud(double lugarLatitud) {
        this.lugarLatitud = lugarLatitud;
    }

    public String getLugarDescripcion() {
        return lugarDescripcion;
    }

    public void setLugarDescripcion(String lugarDescripcion) {
        this.lugarDescripcion = lugarDescripcion;
    }

    public List<Categoria> getCategorias() {
        return categorias;
    }

    public Estado[] getEstados() {
        return Estado.values();
    }

    // Getters/Setters for edit flow
    public String getEditarIdProducto() {
        return editarIdProducto;
    }

    public void setEditarIdProducto(String editarIdProducto) {
        this.editarIdProducto = editarIdProducto;
    }

    public boolean isEditMode() {
        return editMode;
    }

    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
    }
}