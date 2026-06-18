package segundum.repositorios;

import factoriaRepositorios.RepositorioJPA;
import factoriaRepositorios.RepositorioException;
import segundum.modelo.Producto;
import utils.EntityManagerHelper;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.time.YearMonth;

public class RepositorioProductosJPA extends RepositorioJPA<Producto> {

	@Override
	public Class<Producto> getClase() {
		return Producto.class;
	}

	public List<Producto> getByVendedor(String idVendedor) throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			String jpql = "SELECT p FROM Producto p WHERE p.vendedor.id = :idVendedor";
			TypedQuery<Producto> query = em.createQuery(jpql, Producto.class);
			query.setParameter("idVendedor", idVendedor);
			return query.getResultList();
		} catch (RuntimeException e) {
			throw new RepositorioException("Error buscando productos por vendedor.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}


	public List<Producto> getTopMasVistos(int numero) throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			String jpql = "SELECT p FROM Producto p ORDER BY p.visualizaciones DESC";
			TypedQuery<Producto> query = em.createQuery(jpql, Producto.class);
			return query.setMaxResults(numero).getResultList(); // Devuelve los 10 más vistos
		} catch (RuntimeException e) {
			throw new RepositorioException("Error obteniendo productos más vistos.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	/**
	 * Obtiene productos publicados en un mes y año específicos
	 * Más eficiente que recuperar todos los productos e iterar
	 */
	public List<Producto> getHistorialMes(int mes, int año) throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			// Crear inicio y fin del mes
			LocalDateTime inicio = LocalDateTime.of(año, mes, 1, 0, 0, 0);
			LocalDateTime fin = inicio.plusMonths(1).minusSeconds(1);
			
			String jpql = "SELECT p FROM Producto p WHERE p.fechaPublicacion >= :inicio " +
					"AND p.fechaPublicacion <= :fin ORDER BY p.visualizaciones DESC";
			TypedQuery<Producto> query = em.createQuery(jpql, Producto.class);
			query.setParameter("inicio", inicio);
			query.setParameter("fin", fin);
			return query.getResultList();
		} catch (RuntimeException e) {
			throw new RepositorioException("Error obteniendo historial del mes.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}

	/**
	 * Obtiene productos filtrados por categoría, texto de búsqueda, estado y precio máximo
	 * Más eficiente que recuperar todos los productos e iterar
	 */
	public List<Producto> getProductosEnVenta(String idCategoria, String texto, String estado, double precioMaximo) 
			throws RepositorioException {
		EntityManager em = EntityManagerHelper.getEntityManager();
		try {
			StringBuilder jpql = new StringBuilder("SELECT p FROM Producto p WHERE 1=1");
			
			if (idCategoria != null && !idCategoria.trim().isEmpty()) {
				jpql.append(" AND p.categoria.id = :idCategoria");
			}
			
			if (texto != null && !texto.trim().isEmpty()) {
				jpql.append(" AND (LOWER(p.titulo) LIKE LOWER(:texto) OR LOWER(p.descripcion) LIKE LOWER(:texto))");
			}
			
			if (estado != null) {
				jpql.append(" AND p.estado = :estado");
			}
			
			if (precioMaximo >= 0.0) {
				jpql.append(" AND p.precio <= :precioMaximo");
			}
			
			TypedQuery<Producto> query = em.createQuery(jpql.toString(), Producto.class);
			
			if (idCategoria != null && !idCategoria.trim().isEmpty()) {
				query.setParameter("idCategoria", idCategoria);
			}
			
			if (texto != null && !texto.trim().isEmpty()) {
				query.setParameter("texto", "%" + texto + "%");
			}
			
			if (estado != null) {
				query.setParameter("estado", estado);
			}
			
			if (precioMaximo >= 0.0) {
				query.setParameter("precioMaximo", precioMaximo);
			}
			
			return query.getResultList();
		} catch (RuntimeException e) {
			throw new RepositorioException("Error filtrando productos en venta.", e);
		} finally {
			EntityManagerHelper.closeEntityManager();
		}
	}
}
