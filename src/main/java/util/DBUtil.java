package util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DBUtil implements ServletContextListener {
    private static EntityManagerFactory emFactory;

    public static EntityManagerFactory getEmFactory() {
        return emFactory;
    }

    @Override
    public void contextInitialized(ServletContextEvent event) {
        emFactory = Persistence.createEntityManagerFactory("emailListPU");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (emFactory != null) {
            emFactory.close();
            emFactory = null;
        }
    }
}