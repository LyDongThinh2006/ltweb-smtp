package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import model.User;
import org.hibernate.exception.ConstraintViolationException;
import util.DBUtil;

import java.util.function.ToIntFunction;

public class UserDB {
    public static int insert(User user) {
        try {
            return inTransaction(em -> {
                em.persist(user);
                return 1;
            });
        } catch (PersistenceException e) {
            // PostgreSQL reports a duplicate email as a unique constraint violation.
            for (Throwable cause = e; cause != null; cause = cause.getCause()) {
                if (cause instanceof ConstraintViolationException violation
                        && "23505".equals(violation.getSQLState())) {
                    return 0;
                }
            }
            throw e;
        }
    }

    public static int update(User user) {
        return inTransaction(em -> em.createQuery("""
                        UPDATE User u SET u.firstName = :firstName, u.lastName = :lastName
                        WHERE u.email = :email
                        """)
                .setParameter("firstName", user.getFirstName())
                .setParameter("lastName", user.getLastName())
                .setParameter("email", user.getEmail())
                .executeUpdate());
    }

    public static int delete(User user) {
        return inTransaction(em -> em.createQuery("DELETE FROM User u WHERE u.email = :email")
                .setParameter("email", user.getEmail())
                .executeUpdate());
    }

    public static boolean emailExists(String email) {
        return selectUser(email) != null;
    }

    public static User selectUser(String email) {
        if (email == null) {
            return null;
        }
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            return em.find(User.class, email);
        }
    }

    private static int inTransaction(ToIntFunction<EntityManager> operation) {
        try (EntityManager em = DBUtil.getEmFactory().createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();
            try {
                transaction.begin();
                int result = operation.applyAsInt(em);
                transaction.commit();
                return result;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }
}
