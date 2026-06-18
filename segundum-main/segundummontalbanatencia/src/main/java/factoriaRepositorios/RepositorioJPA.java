package factoriaRepositorios;

import java.lang.reflect.Method;
import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.Query;
import org.eclipse.persistence.config.HintValues;
import org.eclipse.persistence.config.QueryHints;
import utils.EntityManagerHelper;

public abstract class RepositorioJPA<T> implements RepositorioString<T> {

    public abstract Class<T> getClase();

    /**
     * Método auxiliar para obtener el ID de una entidad mediante reflexión.
     */
    private String getEntityId(T entity) throws RepositorioException {
        try {
            Method getIdMethod = entity.getClass().getMethod("getId");
            Object idValue = getIdMethod.invoke(entity);
            return idValue != null ? idValue.toString() : null;
        } catch (Exception e) {
            throw new RepositorioException(
                    "No se pudo obtener el ID de la entidad " + entity.getClass().getSimpleName(), e);
        }
    }

    @Override
    public String add(T entity) throws RepositorioException {
        EntityManager em = EntityManagerHelper.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(entity);
            em.getTransaction().commit();
            return getEntityId(entity);
        } catch (Exception e) {
            throw new RepositorioException("Error al guardar la entidad", e);
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            EntityManagerHelper.closeEntityManager();
        }
    }

    @Override
    public void update(T entity) throws RepositorioException, EntidadNoEncontrada {
        EntityManager em = EntityManagerHelper.getEntityManager();
        try {
            em.getTransaction().begin();

            String id = getEntityId(entity);
            T instancia = em.find(getClase(), id);

            if (instancia == null) {
                throw new EntidadNoEncontrada(id + " no existe en el repositorio");
            }

            em.merge(entity);
            em.getTransaction().commit();

        } catch (RuntimeException e) {
            throw new RepositorioException("Error al actualizar la entidad con id " + getEntityId(entity), e);
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            EntityManagerHelper.closeEntityManager();
        }
    }

    @Override
    public void delete(T entity) throws RepositorioException, EntidadNoEncontrada {
        EntityManager em = EntityManagerHelper.getEntityManager();
        try {
            em.getTransaction().begin();

            String id = getEntityId(entity);
            T instancia = em.find(getClase(), id);

            if (instancia == null) {
                throw new EntidadNoEncontrada(id + " no existe en el repositorio");
            }

            em.remove(instancia);
            em.getTransaction().commit();

        } catch (RuntimeException e) {
            throw new RepositorioException("Error al borrar la entidad con id " + getEntityId(entity), e);
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            EntityManagerHelper.closeEntityManager();
        }
    }

    @Override
    public T getById(String id) throws EntidadNoEncontrada, RepositorioException {
        try {
            EntityManager em = EntityManagerHelper.getEntityManager();
            T instancia = em.find(getClase(), id);
            if (instancia == null) {
                throw new EntidadNoEncontrada(id + " no existe en el repositorio");
            } else {
                em.refresh(instancia);
            }
            return instancia;
        } catch (RuntimeException e) {
            throw new RepositorioException("Error al recuperar la entidad con id " + id, e);
        } finally {
            EntityManagerHelper.closeEntityManager();
        }
    }

    @Override
    public List<T> getAll() throws RepositorioException {
        try {
            EntityManager em = EntityManagerHelper.getEntityManager();
            final String queryString = "SELECT t FROM " + getClase().getSimpleName() + " t";
            Query query = em.createQuery(queryString);
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new RepositorioException("Error buscando todas las entidades de " + getClase().getSimpleName(), e);
        } finally {
            EntityManagerHelper.closeEntityManager();
        }
    }

    @Override
    public List<String> getIds() throws RepositorioException {
        EntityManager em = EntityManagerHelper.getEntityManager();
        try {
            final String queryString = "SELECT t.id FROM " + getClase().getSimpleName() + " t";
            Query query = em.createQuery(queryString);
            query.setHint(QueryHints.REFRESH, HintValues.TRUE);
            return query.getResultList();
        } catch (RuntimeException e) {
            throw new RepositorioException("Error buscando todos los ids de " + getClase().getSimpleName(), e);
        } finally {
            EntityManagerHelper.closeEntityManager();
        }
    }
}
