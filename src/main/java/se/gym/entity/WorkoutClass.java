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