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