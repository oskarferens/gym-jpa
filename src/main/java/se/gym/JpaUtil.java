package se.gym;

import jakarta.persistence.*;
import java.util.Map;

public final class JpaUtil {
    private static final EntityManagerFactory EMF = Persistence.createEntityManagerFactory(
            "gymPU",
            Map.of("jakarta.persistence.jdbc.password",
                    System.getenv().getOrDefault("DB_PASSWORD", "")));

    private JpaUtil() {}
    public static EntityManager em() { return EMF.createEntityManager(); }
    public static void close() { EMF.close(); }
}