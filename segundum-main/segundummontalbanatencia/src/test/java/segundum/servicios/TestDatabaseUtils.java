package segundum.servicios;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import utils.EntityManagerHelper;

/**
 * Utilidad para limpiar la base de datos entre tests.
 */
final class TestDatabaseUtils {

    private TestDatabaseUtils() {
        // Clase utilitaria, no instanciable
    }

    /**
     * Limpia todas las tablas de la base de datos de forma transaccional.
     * Esto resuelve el error 1062 (Clave primaria duplicada) al garantizar
     * que la DB esté vacía antes de cada test.
     */
    static void limpiarBaseDeDatos() {
        EntityManager entityManager = null;
        EntityTransaction transaction = null;

        try {
            entityManager = EntityManagerHelper.getEntityManager();
            transaction = entityManager.getTransaction();

            // 1. Rollback de cualquier transacción activa para asegurar un estado limpio
            if (transaction.isActive()) {
                transaction.rollback();
            }
            transaction.begin();

            // 2. Desactivar restricciones de claves foráneas (MySQL)
            entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();
            
            // 3. Limpiar las tablas usando TRUNCATE (más eficiente)
            entityManager.createNativeQuery("TRUNCATE TABLE producto").executeUpdate();
            entityManager.createNativeQuery("TRUNCATE TABLE categoria").executeUpdate();
            entityManager.createNativeQuery("TRUNCATE TABLE usuarios").executeUpdate();

            // 4. Reactivar restricciones
            entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();

            transaction.commit();

        } catch (RuntimeException ex) {
            // Manejo de errores en la limpieza
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            // Intentar restaurar restricciones por si falló antes de reactivarlas
            restaurarRestricciones(entityManager); 
            // Lanzar la excepción para que el test sepa que la limpieza falló
            throw new RuntimeException("Fallo al limpiar la base de datos", ex);
        } finally {
            // Asegurarse de cerrar el EntityManager
            if (entityManager != null) {
                EntityManagerHelper.closeEntityManager();
            }
        }
    }

    /**
     * Restaura las restricciones de claves foráneas en caso de error.
     */
    private static void restaurarRestricciones(EntityManager entityManager) {
        if (entityManager == null) return;
        EntityTransaction tx = null;
        try {
            tx = entityManager.getTransaction();
            // Asegurarse de que al menos la reactivación se ejecuta
            if (tx == null) return; 
            if (tx.isActive()) {
                tx.rollback();
            }
            tx.begin();
            entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();
            tx.commit();
        } catch (RuntimeException ignored) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
        }
    }
}