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