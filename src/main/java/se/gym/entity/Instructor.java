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