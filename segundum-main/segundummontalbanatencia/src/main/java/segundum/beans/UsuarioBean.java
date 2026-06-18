package segundum.beans;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import segundum.servicios.ServicioUsuarios;
import segundum.modelo.Usuario;
import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.RepositorioException;
import org.primefaces.PrimeFaces;

import java.io.Serializable;
import java.time.LocalDate;

@Named
@ViewScoped
public class UsuarioBean implements Serializable {

    private String email;
    private String password;
    private String nombre;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String telefono;
    private boolean logueado = false;

    private final ServicioUsuarios servicioUsuarios = new ServicioUsuarios();

    @PostConstruct
    public void init() {
        Usuario usuario = (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
        if (usuario != null) {
            this.nombre = usuario.getNombre();
            this.logueado = true;
        }
    }
    
    public Usuario getUsuarioActual() {
        return (Usuario) FacesContext.getCurrentInstance().getExternalContext().getSessionMap().get("usuario");
    }
    
    public boolean isUsuarioLogueado() {
        return getUsuarioActual() != null;
    }

    public String login() {
        try {
            Usuario usuario = servicioUsuarios.buscarUsuario(email, password);
            FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("usuario", usuario);
            this.nombre = usuario.getNombre(); // Inicializar el nombre del usuario
            logueado = true;
            // Mostrar notificación de login exitoso
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Bienvenido", "Login exitoso, " + usuario.getNombre()));
            return "home.xhtml?faces-redirect=true";
        } catch (EntidadNoEncontrada | RepositorioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error de Login", "Credenciales incorrectas"));
            return null;
        }
    }

    public String registrar() {
        try {
            servicioUsuarios.altaUsuario(nombre, apellidos, email, password, fechaNacimiento, telefono);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Registro Exitoso", "Usuario " + nombre + " registrado correctamente"));
            // Mostrar diálogo - no redirigir automáticamente
            PrimeFaces.current().executeScript("PF('registroExitoso').show()");
            logueado = false;
            return null;
        } catch (IllegalArgumentException | RepositorioException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error en Registro", e.getMessage()));
            return null;
        }
    }

    public boolean isLogueado()
    {
        return logueado;
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "login.xhtml?faces-redirect=true";
    }

    // Getters y Setters

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}