package se.gym.repository;

import jakarta.persistence.*;
import se.gym.JpaUtil;
import se.gym.entity.Instructor;
import se.gym.entity.WorkoutClass;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class WorkoutClassRepository {

    private <T> T inTransaction(Function<EntityManager, T> work) {
        EntityManager em = JpaUtil.em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public WorkoutClass create(WorkoutClass wc, int instructorId) {
        return inTransaction(em -> {
            Instructor i = em.find(Instructor.class, instructorId);
            if (i == null) throw new IllegalArgumentException("Instruktör saknas: " + instructorId);
            wc.setInstructor(i);
            em.persist(wc);
            return wc;
        });
    }

    public Optional<WorkoutClass> findById(int id) {
        try (EntityManager em = JpaUtil.em()) {
            return Optional.ofNullable(em.find(WorkoutClass.class, id));
        }
    }

    public List<WorkoutClass> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT w FROM WorkoutClass w JOIN FETCH w.instructor ORDER BY w.id",
                    WorkoutClass.class).getResultList();
        }
    }

    public WorkoutClass update(WorkoutClass wc) {
        return inTransaction(em -> em.merge(wc));
    }

    public boolean delete(int id) {
        return inTransaction(em -> {
            WorkoutClass w = em.find(WorkoutClass.class, id);
            if (w == null) return false;
            em.remove(w);
            return true;
        });
    }

    public List<WorkoutClass> findByWeekday(String weekday) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT w FROM WorkoutClass w JOIN FETCH w.instructor " +
                                    "WHERE w.weekday = :weekday ORDER BY w.startTime", WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }
}