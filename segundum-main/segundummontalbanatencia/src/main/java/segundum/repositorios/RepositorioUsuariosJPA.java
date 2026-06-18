package segundum.repositorios;

import segundum.modelo.Usuario;
import factoriaRepositorios.RepositorioJPA;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import utils.EntityManagerHelper;
import factoriaRepositorios.RepositorioException;

public class RepositorioUsuariosJPA extends RepositorioJPA<Usuario> {

	@Override

	public Class<Usuario> getClase() {

		return Usuario.class;

	}

	public Usuario getByEmail(String email) throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			final String queryString = "SELECT t FROM " + getClase().getSimpleName() +
					" t WHERE t.email = :email";

			Query query = em.createQuery(queryString);

			query.setParameter("email", email);

			return (Usuario) query.getSingleResult();

		} catch (javax.persistence.NoResultException e) {
			return null;
		} catch (RuntimeException e) {
			throw new RepositorioException("Error buscando usuario por email.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}
}
