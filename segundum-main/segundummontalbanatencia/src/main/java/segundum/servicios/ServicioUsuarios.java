package segundum.servicios;

import java.time.LocalDate;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Usuario;
import segundum.repositorios.RepositorioUsuariosJPA;

public class ServicioUsuarios implements IServicioUsuarios {
	private RepositorioUsuariosJPA repositorio = FactoriaRepositorios.getRepositorio(Usuario.class);

	@Override
	public String altaUsuario(String nombre, String apellidos, String email, String clave, LocalDate fechaNacimiento,
			String telefono) throws RepositorioException {

		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre es obligatorio");
		}
		if (apellidos == null || apellidos.trim().isEmpty()) {
			throw new IllegalArgumentException("Los apellidos son obligatorios");
		}
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("El email es obligatorio");
		}
		if (clave == null || clave.trim().isEmpty()) {
			throw new IllegalArgumentException("La clave es obligatoria");
		}
		if (fechaNacimiento == null) {
			throw new IllegalArgumentException("La fecha de nacimiento es obligatoria");
		}

		// Comprobar que el email no existe ya
		try {
			Usuario usuarioExistente = repositorio.getByEmail(email.trim());
			if (usuarioExistente != null) {
				throw new RepositorioException("El email ya está registrado en el sistema");
			}
		} catch (RepositorioException e) {
			// Si hay un error buscando el email, la lanzamos
			throw e;
		}

		Usuario usuario = new Usuario();
		usuario.setNombre(nombre.trim());
		usuario.setApellidos(apellidos.trim());
		usuario.setEmail(email.trim());
		usuario.setClave(clave);
		usuario.setFechaNacimiento(fechaNacimiento);
		usuario.setAdministrador(false);

		if (telefono != null && !telefono.trim().isEmpty()) {
			usuario.setTelefono(telefono.trim());
		}

		return repositorio.add(usuario);
	}

	@Override
	public void modificarUsuario(String id, String nombre, String apellidos, String clave, LocalDate fechaNacimiento,
			String telefono) throws RepositorioException, EntidadNoEncontrada {
		if (id == null || id.trim().isEmpty()) {
			throw new IllegalArgumentException("El ID del usuario es obligatorio");
		}

		Usuario usuario = repositorio.getById(id);
		boolean modificado = false;

		if (nombre != null && !nombre.trim().isEmpty()) {
			usuario.setNombre(nombre.trim());
			modificado = true;
		}
		if (apellidos != null && !apellidos.trim().isEmpty()) {
			usuario.setApellidos(apellidos.trim());
			modificado = true;
		}
		if (clave != null && !clave.trim().isEmpty()) {
			usuario.setClave(clave);
			modificado = true;
		}
		if (fechaNacimiento != null) {
			usuario.setFechaNacimiento(fechaNacimiento);
			modificado = true;
		}

		// CORRECCIÓN: El teléfono se actualiza incluso si se pasa 'null' (para
		// borrarlo)
		if (telefono != null) {
			usuario.setTelefono(telefono.trim());
			modificado = true;
		} else {
			usuario.setTelefono(null);
			modificado = true;
		}

		if (modificado) {
			repositorio.update(usuario);
		}
	}

	public Usuario buscarUsuario(String email, String clave) throws RepositorioException, EntidadNoEncontrada {
		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("El email es obligatorio");
		}
		if (clave == null || clave.trim().isEmpty()) {
			throw new IllegalArgumentException("La clave es obligatoria");
		}

		Usuario usuario = repositorio.getByEmail(email);
		if (usuario == null) {
			throw new EntidadNoEncontrada("Usuario no encontrado con las credenciales proporcionadas");
		}
		// Verificar que la clave coincide
		if (!usuario.getClave().equals(clave)) {
			throw new EntidadNoEncontrada("Usuario no encontrado con las credenciales proporcionadas");
		}
		return usuario;
	}
}