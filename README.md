# Inlämning 3 – JPA-CRUD Gym

Maven - projekt med Hibernate 7, jakarta.persistence, MySQL och HikariCP.
Ett gym har instruktörer och pass. En instruktör leder många pass.
För VG finns även medlemmar som kan boka pass.

Lösenordet till databasen finns inte i koden. Det läses från miljövariabeln `DB_PASSWORD`.

## SQL – sql/create.sql

```sql
DROP DATABASE IF EXISTS gymdb;
CREATE DATABASE gymdb;
USE gymdb;

CREATE TABLE instructor (
                            id    INT AUTO_INCREMENT PRIMARY KEY,
                            name  VARCHAR(100) NOT NULL,
                            phone VARCHAR(20)
);

CREATE TABLE workout_class (
                               id            INT AUTO_INCREMENT PRIMARY KEY,
                               name          VARCHAR(100) NOT NULL,
                               weekday       VARCHAR(10)  NOT NULL,
                               start_time    TIME         NOT NULL,
                               max_spots     INT          NOT NULL CHECK (max_spots > 0),
                               instructor_id INT          NOT NULL,
                               FOREIGN KEY (instructor_id) REFERENCES instructor(id)
);

-- VG
CREATE TABLE member (
                        id    INT AUTO_INCREMENT PRIMARY KEY,
                        name  VARCHAR(100) NOT NULL,
                        email VARCHAR(150) NOT NULL UNIQUE
);

CREATE TABLE booking (
                         member_id        INT NOT NULL,
                         workout_class_id INT NOT NULL,
                         PRIMARY KEY (member_id, workout_class_id),
                         FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,
                         FOREIGN KEY (workout_class_id) REFERENCES workout_class(id) ON DELETE CASCADE
);

-- Testdata
INSERT INTO instructor (name, phone) VALUES
                                         ('Anna Berg', '070-1111111'),
                                         ('Erik Lund', '070-2222222'),
                                         ('Sara Holm', '070-3333333');

INSERT INTO workout_class (name, weekday, start_time, max_spots, instructor_id) VALUES
                                                                                    ('Yoga',     'MONDAY',    '07:00', 20, 1),
                                                                                    ('Spinning', 'MONDAY',    '18:00', 15, 2),
                                                                                    ('Pilates',  'WEDNESDAY', '12:00', 12, 1),
                                                                                    ('Boxning',  'FRIDAY',    '17:30', 10, 2);

INSERT INTO member (name, email) VALUES
                                     ('Lisa Ek',   'lisa@mail.se'),
                                     ('Omar Ali',  'omar@mail.se'),
                                     ('Karin Sjo', 'karin@mail.se');

INSERT INTO booking (member_id, workout_class_id) VALUES
                                                      (1,1),(1,2),(2,1),(2,3),(3,1),(3,4);
```

## SQL-frågor och svar

**1. Pass på måndag, sorterade på starttid**
```sql
SELECT name, start_time FROM workout_class
WHERE weekday = 'MONDAY'
ORDER BY start_time;
```
Svar: Yoga 07:00, Spinning 18:00

**2. Pass med instruktörens namn (JOIN)**
```sql
SELECT w.name, w.weekday, w.start_time, i.name AS instructor
FROM workout_class w
         JOIN instructor i ON i.id = w.instructor_id;
```
Svar: Yoga - Anna Berg, Spinning - Erik Lund, Pilates - Anna Berg, Boxning - Erik Lund

**3. Antal pass per instruktör (GROUP BY)**
```sql
SELECT i.name, COUNT(w.id) AS antal_pass
FROM instructor i
         LEFT JOIN workout_class w ON w.instructor_id = i.id
GROUP BY i.id, i.name;
```
Svar: Anna Berg 2, Erik Lund 2, Sara Holm 0

**4. Instruktörer utan pass (LEFT JOIN)**
```sql
SELECT i.name FROM instructor i
                       LEFT JOIN workout_class w ON w.instructor_id = i.id
WHERE w.id IS NULL;
```
Svar: Sara Holm

**5. VG – Antal bokningar per pass**
```sql
SELECT w.name, COUNT(b.member_id) AS antal_bokningar
FROM workout_class w
         LEFT JOIN booking b ON b.workout_class_id = w.id
GROUP BY w.id, w.name;
```
Svar: Yoga 3, Spinning 1, Pilates 1, Boxning 1

## Java-kod

### persistence.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence" version="3.2">
    <persistence-unit name="gymPU">
        <class>se.gym.entity.Instructor</class>
        <class>se.gym.entity.WorkoutClass</class>
        <class>se.gym.entity.Member</class>
        <properties>
            <property name="jakarta.persistence.jdbc.driver" value="com.mysql.cj.jdbc.Driver"/>
            <property name="jakarta.persistence.jdbc.url" value="jdbc:mysql://localhost:3306/gymdb"/>
            <property name="jakarta.persistence.jdbc.user" value="root"/>
            <property name="hibernate.connection.provider_class"
                      value="org.hibernate.hikaricp.internal.HikariCPConnectionProvider"/>
            <property name="hibernate.hikari.maximumPoolSize" value="5"/>
            <property name="jakarta.persistence.schema-generation.database.action" value="none"/>
            <property name="hibernate.show_sql" value="true"/>
        </properties>
    </persistence-unit>
</persistence>
```

### JpaUtil.java
```java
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
```

### Instructor.java
```java
package se.gym.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private String name;
    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    protected Instructor() {}

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public List<WorkoutClass> getWorkoutClasses() { return workoutClasses; }

    @Override public String toString() { return name + " (" + phone + ")"; }
}
```

### WorkoutClass.java
```java
package se.gym.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String weekday;
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;
    @Column(name = "max_spots", nullable = false)
    private int maxSpots;

    @ManyToOne(optional = false)
    @JoinColumn(name = "instructor_id")
    private Instructor instructor;

    @ManyToMany(mappedBy = "workoutClasses")
    private Set<Member> members = new HashSet<>();

    protected WorkoutClass() {}

    public WorkoutClass(String name, String weekday, LocalTime startTime, int maxSpots) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getWeekday() { return weekday; }
    public LocalTime getStartTime() { return startTime; }
    public int getMaxSpots() { return maxSpots; }
    public void setMaxSpots(int maxSpots) { this.maxSpots = maxSpots; }
    public Instructor getInstructor() { return instructor; }
    public void setInstructor(Instructor instructor) { this.instructor = instructor; }
    public Set<Member> getMembers() { return members; }

    @Override
    public String toString() {
        return "#" + id + " " + name + " " + weekday + " " + startTime +
                " platser=" + maxSpots + " instruktör=" + instructor.getName();
    }
}
```

### Member.java (VG)
```java
package se.gym.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;

    @ManyToMany
    @JoinTable(name = "booking",
            joinColumns = @JoinColumn(name = "member_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_class_id"))
    private Set<WorkoutClass> workoutClasses = new HashSet<>();

    protected Member() {}

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Set<WorkoutClass> getWorkoutClasses() { return workoutClasses; }

    @Override public String toString() { return "#" + id + " " + name + " <" + email + ">"; }
}
```

### WorkoutClassRepository.java
```java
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
```

### MemberRepository.java (VG)
```java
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
```

### Main.java
```java
package se.gym;

import se.gym.entity.WorkoutClass;
import se.gym.repository.MemberRepository;
import se.gym.repository.WorkoutClassRepository;
import java.time.LocalTime;

public class Main {
    public static void main(String[] args) {
        WorkoutClassRepository repo = new WorkoutClassRepository();
        MemberRepository memberRepo = new MemberRepository();
        try {
            System.out.println("\n== findAll ==");
            repo.findAll().forEach(System.out::println);

            System.out.println("\n== findByWeekday(MONDAY) ==");
            repo.findByWeekday("MONDAY").forEach(System.out::println);

            System.out.println("\n== create ==");
            WorkoutClass ny = repo.create(new WorkoutClass("HIIT", "TUESDAY", LocalTime.of(19, 0), 8), 1);
            System.out.println("Skapad: " + ny);

            System.out.println("\n== findById ==");
            repo.findById(ny.getId()).ifPresent(System.out::println);

            System.out.println("\n== update ==");
            ny.setMaxSpots(25);
            System.out.println("Uppdaterad: " + repo.update(ny));

            System.out.println("\n== delete ==");
            System.out.println("Borttagen: " + repo.delete(ny.getId()));
            repo.findAll().forEach(System.out::println);

            // VG
            System.out.println("\n== Medlemmar ==");
            memberRepo.findAll().forEach(System.out::println);

            System.out.println("\n== Boka Karin (3) på Spinning (2) ==");
            memberRepo.book(3, 2);
            memberRepo.findClassesForMember(3).forEach(System.out::println);
        } finally {
            JpaUtil.close();
        }
    }
}
```