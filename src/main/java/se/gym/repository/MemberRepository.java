package se.gym.repository;

import jakarta.persistence.*;
import se.gym.JpaUtil;
import se.gym.entity.Member;
import se.gym.entity.WorkoutClass;
import java.util.List;

public class MemberRepository {

    public List<Member> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT m FROM Member m ORDER BY m.id", Member.class)
                    .getResultList();
        }
    }

    public void book(int memberId, int classId) {
        EntityManager em = JpaUtil.em();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Member m = em.find(Member.class, memberId);
            WorkoutClass w = em.find(WorkoutClass.class, classId);
            if (m == null || w == null) throw new IllegalArgumentException("Medlem eller pass saknas");
            m.getWorkoutClasses().add(w);
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<WorkoutClass> findClassesForMember(int memberId) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                            "SELECT w FROM Member m JOIN m.workoutClasses w JOIN FETCH w.instructor " +
                                    "WHERE m.id = :memberId ORDER BY w.id", WorkoutClass.class)
                    .setParameter("memberId", memberId)
                    .getResultList();
        }
    }
}