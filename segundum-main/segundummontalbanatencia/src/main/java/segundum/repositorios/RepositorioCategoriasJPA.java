package segundum.repositorios;

import segundum.modelo.Categoria;
import segundum.modelo.Usuario;
import factoriaRepositorios.RepositorioJPA;
import factoriaRepositorios.RepositorioException;
import utils.EntityManagerHelper;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

public class RepositorioCategoriasJPA extends RepositorioJPA<Categoria> {

	@Override

	public Class<Categoria> getClase() {

		return Categoria.class;

	}

	/**
	 * Obtiene todas las categorías raíz (aquellas sin padre)
	 */
	public List<Categoria> getCategoriasRaiz() throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			String jpql = "SELECT c FROM Categoria c WHERE c.padre IS NULL";
			TypedQuery<Categoria> query = em.createQuery(jpql, Categoria.class);
			return query.getResultList();
		} catch (RuntimeException e) {
			throw new RepositorioException("Error obteniendo categorías raíz.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	/**
	 * Obtiene los descendientes de una categoría usando la ruta
	 * La ruta tiene formato como "|8|5709|408|" y busca aquellas categorías
	 * que empiezan con esa ruta
	 */
	public List<Categoria> getDescendientes(String ruta) throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			String jpql = "SELECT c FROM Categoria c WHERE c.ruta LIKE :rutaPattern AND c.ruta != :ruta";
			TypedQuery<Categoria> query = em.createQuery(jpql, Categoria.class);
			query.setParameter("rutaPattern", ruta + "%");
			query.setParameter("ruta", ruta);
			return query.getResultList();
		} catch (RuntimeException e) {
			throw new RepositorioException("Error obteniendo descendientes.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}
}