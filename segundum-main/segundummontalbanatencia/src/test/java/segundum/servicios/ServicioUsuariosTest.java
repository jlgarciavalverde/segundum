package segundum.servicios;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import factoriaRepositorios.EntidadNoEncontrada;
import factoriaRepositorios.FactoriaRepositorios;
import factoriaRepositorios.Repositorio;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Usuario;

class ServicioUsuariosTest {

	private ServicioUsuarios servicioUsuarios;
	private Repositorio<Usuario, String> repositorioUsuarios;

	private static final String ID_INICIAL = "user123";
	private static final String EMAIL_INICIAL = "test@example.com";
	private static final String NOMBRE_INICIAL = "Juan";
	private static final String APELLIDOS_INICIAL = "Pérez";
	private static final String CLAVE_INICIAL = "pass123";
	private static final LocalDate FECHA_INICIAL = LocalDate.of(1990, 1, 1);
	private static final String TELEFONO_INICIAL = "600112233";

	@BeforeEach
	void preparar() {
		TestDatabaseUtils.limpiarBaseDeDatos();

		servicioUsuarios = new ServicioUsuarios();
		repositorioUsuarios = FactoriaRepositorios.getRepositorio(Usuario.class);
	}

	@AfterEach
	void finalizar() {
		TestDatabaseUtils.limpiarBaseDeDatos();
	}

	private String crearUsuarioBase() throws RepositorioException {
		Usuario usuario = new Usuario();
		usuario.setEmail(EMAIL_INICIAL);
		usuario.setNombre(NOMBRE_INICIAL);
		usuario.setApellidos(APELLIDOS_INICIAL);
		usuario.setClave(CLAVE_INICIAL);
		usuario.setFechaNacimiento(FECHA_INICIAL);
		usuario.setTelefono(TELEFONO_INICIAL);
		usuario.setAdministrador(false);

		return repositorioUsuarios.add(usuario);
	}

	@Test
	void altaUsuario_creaUsuarioCorrectamenteYVerificaTodosCampos() throws RepositorioException, EntidadNoEncontrada {
		// Given: Datos completos de un nuevo usuario
		String nombre = "Carlos";
		String apellidos = "García López";
		String email = "carlos.garcia@example.com";
		String clave = "MiClave123!";
		LocalDate fechaNacimiento = LocalDate.of(1995, 5, 15);
		String telefono = "612345678";

		// When: Se da de alta el usuario
		String idUsuario = servicioUsuarios.altaUsuario(nombre, apellidos, email, clave, fechaNacimiento, telefono);

		// Then: El usuario se persiste correctamente con todos los campos
		assertThat(idUsuario).isNotNull().isNotEmpty();

		Usuario usuarioCreado = repositorioUsuarios.getById(idUsuario);
		assertThat(usuarioCreado).isNotNull();
		assertThat(usuarioCreado.getNombre()).isEqualTo(nombre);
		assertThat(usuarioCreado.getApellidos()).isEqualTo(apellidos);
		assertThat(usuarioCreado.getEmail()).isEqualTo(email);
		assertThat(usuarioCreado.getClave()).isEqualTo(clave);
		assertThat(usuarioCreado.getFechaNacimiento()).isEqualTo(fechaNacimiento);
		assertThat(usuarioCreado.getTelefono()).isEqualTo(telefono);
		assertThat(usuarioCreado.isAdministrador()).isFalse();

		// And: No se puede crear otro usuario con el mismo email
		assertThatThrownBy(() -> servicioUsuarios.altaUsuario("María", "Sánchez", email, "OtraClave",
				LocalDate.of(1992, 3, 10), "698765432"))
				.isInstanceOf(RepositorioException.class);
	}

	@Test
	void modificarUsuario_actualizaSoloNombreYClave() throws RepositorioException, EntidadNoEncontrada {
		String idUsuario = crearUsuarioBase();

		final String nuevoNombre = "Pepe";
		final String nuevaClave = "nuevaClave123";

		servicioUsuarios.modificarUsuario(idUsuario, nuevoNombre, null, nuevaClave, null, null);

		Usuario usuarioModificado = repositorioUsuarios.getById(idUsuario);

		assertThat(usuarioModificado.getNombre()).isEqualTo(nuevoNombre);
		assertThat(usuarioModificado.getClave()).isEqualTo(nuevaClave);

		assertThat(usuarioModificado.getApellidos()).isEqualTo(APELLIDOS_INICIAL);
		assertThat(usuarioModificado.getFechaNacimiento()).isEqualTo(FECHA_INICIAL);
		assertThat(usuarioModificado.getEmail()).isEqualTo(EMAIL_INICIAL);
	}

	@Test
	void modificarUsuario_eliminaTelefonoAlPasarNull() throws RepositorioException, EntidadNoEncontrada {
		String idUsuario = crearUsuarioBase();

		servicioUsuarios.modificarUsuario(idUsuario, null, null, null, null, null);

		Usuario usuarioModificado = repositorioUsuarios.getById(idUsuario);

		assertThat(usuarioModificado.getTelefono()).isNull();
	}

	@Test
	void modificarUsuario_noActualizaSiLosCamposSonVaciosONulos() throws RepositorioException, EntidadNoEncontrada {
		String idUsuario = crearUsuarioBase();

		servicioUsuarios.modificarUsuario(idUsuario, " ", " ", " ", null, TELEFONO_INICIAL);

		Usuario usuarioDespues = repositorioUsuarios.getById(idUsuario);

		assertThat(usuarioDespues.getNombre()).isEqualTo(NOMBRE_INICIAL);
	}

	@Test
	void modificarUsuario_conIdInexistente_lanzaEntidadNoEncontrada() {
		assertThatThrownBy(
				() -> servicioUsuarios.modificarUsuario("id_inexistente", NOMBRE_INICIAL, null, null, null, null))
				.isInstanceOf(EntidadNoEncontrada.class);
	}

	@Test
	void modificarUsuario_conIdNulo_lanzaIllegalArgumentException() {
		assertThatThrownBy(() -> servicioUsuarios.modificarUsuario(null, NOMBRE_INICIAL, null, null, null, null))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("ID del usuario es obligatorio");
	}

	@Test
	void buscarUsuario_validaBusquedaYCasosDeError() throws RepositorioException, EntidadNoEncontrada {
		// Given: Un usuario creado en la base de datos
		crearUsuarioBase();

		// When/Then: Se busca con credenciales correctas, se encuentra el usuario
		Usuario usuarioEncontrado = servicioUsuarios.buscarUsuario(EMAIL_INICIAL, CLAVE_INICIAL);
		assertThat(usuarioEncontrado).isNotNull();
		assertThat(usuarioEncontrado.getEmail()).isEqualTo(EMAIL_INICIAL);
		assertThat(usuarioEncontrado.getClave()).isEqualTo(CLAVE_INICIAL);
		assertThat(usuarioEncontrado.getNombre()).isEqualTo(NOMBRE_INICIAL);
		assertThat(usuarioEncontrado.getApellidos()).isEqualTo(APELLIDOS_INICIAL);

		// And: Con clave incorrecta lanza EntidadNoEncontrada
		assertThatThrownBy(() -> servicioUsuarios.buscarUsuario(EMAIL_INICIAL, "claveIncorrecta"))
				.isInstanceOf(EntidadNoEncontrada.class);

		// And: Con email inexistente lanza EntidadNoEncontrada
		assertThatThrownBy(() -> servicioUsuarios.buscarUsuario("noexiste@example.com", CLAVE_INICIAL))
				.isInstanceOf(EntidadNoEncontrada.class);

		// And: Con email nulo lanza IllegalArgumentException
		assertThatThrownBy(() -> servicioUsuarios.buscarUsuario(null, CLAVE_INICIAL))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("El email es obligatorio");

		// And: Con clave nula lanza IllegalArgumentException
		assertThatThrownBy(() -> servicioUsuarios.buscarUsuario(EMAIL_INICIAL, null))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("La clave es obligatoria");

		// And: Con email y clave vacíos lanza IllegalArgumentException (falla en el
		// primero)
		assertThatThrownBy(() -> servicioUsuarios.buscarUsuario("", ""))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("El email es obligatorio");
	}

}