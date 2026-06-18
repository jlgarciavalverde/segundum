package segundum.servicios;

import java.time.LocalDate;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Usuario;

public interface IServicioUsuarios {

        String altaUsuario(String nombre, String apellidos, String email, String clave, LocalDate fechaNacimiento,
                        String telefono)
                        throws RepositorioException;

        void modificarUsuario(String id, String nombre, String apellidos, String clave, LocalDate fechaNacimiento,
                        String telefono)
                        throws RepositorioException, EntidadNoEncontrada;

        Usuario buscarUsuario(String email, String clave) throws RepositorioException, EntidadNoEncontrada;
}
