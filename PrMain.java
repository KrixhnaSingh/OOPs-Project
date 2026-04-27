import java.util.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.io.FileWriter;

public class PrMain {

    // Subject Class
    static class Subject {
        String name;
        LocalDate deadline;
        String priority;

        public Subject(String name, LocalDate deadline) {
            this.name = name;
            this.deadline = deadline;
        }
    }

    // Planner Class
    static class Planner {

        public static void assignPriority(List<Subject> list) {
            LocalDate today = LocalDate.now();

            for (Subject s : list) {
                long days = ChronoUnit.DAYS.between(today, s.deadline);

                if (days <= 2)
                    s.priority = "HIGH";
                else if (days <= 5)
                    s.priority = "MEDIUM";
                else
                    s.priority = "LOW";
            }
        }

        public static String generateTimetable(List<Subject> list, int hoursPerDay) {

            StringBuilder result = new StringBuilder();
            result.append("\n--- Daily Study Plan ---\n");

            int totalWeight = 0;

            // Step 1: Calculate total weight
            for (Subject s : list) {
                if (s.priority.equals("HIGH"))
                    totalWeight += 3;
                else if (s.priority.equals("MEDIUM"))
                    totalWeight += 2;
                else
                    totalWeight += 1;
            }

            int[] hoursArr = new int[list.size()];
            int remaining = hoursPerDay;

            // Step 2: Initial distribution
            for (int i = 0; i < list.size(); i++) {
                Subject s = list.get(i);

                int weight = s.priority.equals("HIGH") ? 3 :
                             s.priority.equals("MEDIUM") ? 2 : 1;

                int hours = (weight * hoursPerDay) / totalWeight;

                hours = Math.max(1, hours);

                hoursArr[i] = hours;
                remaining -= hours;
            }

            // Step 3: Distribute remaining hours (HIGH → MEDIUM → LOW)
            while (remaining > 0) {

                for (int i = 0; i < list.size() && remaining > 0; i++) {
                    if (list.get(i).priority.equals("HIGH")) {
                        hoursArr[i]++;
                        remaining--;
                    }
                }

                for (int i = 0; i < list.size() && remaining > 0; i++) {
                    if (list.get(i).priority.equals("MEDIUM")) {
                        hoursArr[i]++;
                        remaining--;
                    }
                }

                for (int i = 0; i < list.size() && remaining > 0; i++) {
                    if (list.get(i).priority.equals("LOW")) {
                        hoursArr[i]++;
                        remaining--;
                    }
                }
            }

            // Step 4: Output
            for (int i = 0; i < list.size(); i++) {
                Subject s = list.get(i);
                result.append(s.name + " - " + hoursArr[i] + " hrs (" + s.priority + ")\n");
            }

            return result.toString();
        }
    }

    // Main Method
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        List<Subject> list = new ArrayList<>();

        // Number input
        int n;
        while (true) {
            try {
                System.out.print("Enter number of subjects: ");
                n = sc.nextInt();
                sc.nextLine();

                if (n <= 0) {
                    System.out.println("Enter a positive number.");
                    continue;
                }
                break;

            } catch (Exception e) {
                System.out.println("Invalid input! Enter a number.");
                sc.nextLine();
            }
        }

        // Subject input
        for (int i = 0; i < n; i++) {

            System.out.print("\nEnter subject name: ");
            String name = sc.nextLine();

            LocalDate deadline = null;

            while (true) {
                try {
                    System.out.print("Enter deadline (YYYY-MM-DD): ");
                    String date = sc.nextLine();

                    deadline = LocalDate.parse(date);

                    if (deadline.isAfter(LocalDate.now().plusYears(1))) {
                        System.out.println("Deadline too far! Enter within 1 year.");
                        continue;
                    }

                    if (deadline.isBefore(LocalDate.now())) {
                        System.out.println("Deadline cannot be in the past!");
                        continue;
                    }

                    break;

                } catch (Exception e) {
                    System.out.println("Invalid date format! Use YYYY-MM-DD.");
                }
            }

            list.add(new Subject(name, deadline));
        }

        // Hours input
        int hoursPerDay;
        while (true) {
            try {
                System.out.print("\nEnter study hours per day: ");
                hoursPerDay = sc.nextInt();

                if (hoursPerDay <= 0) {
                    System.out.println("Enter valid hours (>0)");
                    continue;
                }

                break;

            } catch (Exception e) {
                System.out.println("Invalid input! Enter a number.");
                sc.nextLine();
            }
        }

        // Process
        Planner.assignPriority(list);
        String timetable = Planner.generateTimetable(list, hoursPerDay);

        // Output
        System.out.println(timetable);

        // Save file
        try {
            FileWriter fw = new FileWriter("timetable.txt", true);

            fw.write("\n==============================\n");
            fw.write("Date: " + LocalDate.now() + "\n");
            fw.write(timetable);

            fw.close();

            System.out.println("Timetable saved to file!");

        } catch (Exception e) {
            System.out.println("Error saving file: " + e);
        }

        sc.close();
    }
}