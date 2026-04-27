import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.io.FileWriter;

public class PrMainGUI {

    static class Subject {
        String name;
        LocalDate deadline;
        String priority;

        Subject(String name, LocalDate deadline) {
            this.name = name;
            this.deadline = deadline;
        }
    }

    static java.util.List<Subject> list = new ArrayList<>();

    public static void main(String[] args) {

        JFrame frame = new JFrame("Smart Study Planner");
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("AI-Based Study Planner", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        frame.add(title, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JTextField subjectField = new JTextField();
        JTextField dateField = new JTextField();
        JTextField hoursField = new JTextField();

        inputPanel.add(new JLabel("Subject:"));
        inputPanel.add(subjectField);

        inputPanel.add(new JLabel("Deadline (YYYY-MM-DD):"));
        inputPanel.add(dateField);

        inputPanel.add(new JLabel("Hours per day:"));
        inputPanel.add(hoursField);

        JButton addBtn = new JButton("Add Subject");
        JButton generateBtn = new JButton("Generate Timetable");

        inputPanel.add(addBtn);
        inputPanel.add(generateBtn);

        frame.add(inputPanel, BorderLayout.CENTER);

        // Output Area
        JTextArea output = new JTextArea();
        output.setFont(new Font("Monospaced", Font.PLAIN, 14));
        output.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(output);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Output"));

        frame.add(scrollPane, BorderLayout.SOUTH);

        // Add Subject Button
        addBtn.addActionListener(e -> {
            try {
                String name = subjectField.getText().trim();
                LocalDate date = LocalDate.parse(dateField.getText().trim());

                if (name.isEmpty()) {
                    output.setText("Enter subject name!");
                    return;
                }

                if (date.isBefore(LocalDate.now())) {
                    output.setText("Deadline cannot be in past!");
                    return;
                }

                list.add(new Subject(name, date));
                output.setText("Subject added!");

                subjectField.setText("");
                dateField.setText("");

            } catch (Exception ex) {
                output.setText("Invalid input!");
            }
        });

        // Generate Button
        generateBtn.addActionListener(e -> {
            try {
                int hours = Integer.parseInt(hoursField.getText().trim());

                if (list.isEmpty()) {
                    output.setText("Add subjects first!");
                    return;
                }

                assignPriority(list);
                String timetable = generateTimetable(list, hours);

                output.setText(timetable);

                // Save to file
                FileWriter fw = new FileWriter("timetable.txt", true);
                fw.write("\n=================\n");
                fw.write("Date: " + LocalDate.now() + "\n");
                fw.write(timetable);
                fw.close();

            } catch (Exception ex) {
                output.setText("Enter valid hours!");
            }
        });

        frame.setVisible(true);
    }

    // Priority Logic
    static void assignPriority(java.util.List<Subject> list) {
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

    // Smart Timetable Logic
    static String generateTimetable(java.util.List<Subject> list, int hoursPerDay) {

        StringBuilder result = new StringBuilder("\n--- Daily Study Plan ---\n");

        int totalWeight = 0;

        for (Subject s : list) {
            totalWeight += s.priority.equals("HIGH") ? 3 :
                           s.priority.equals("MEDIUM") ? 2 : 1;
        }

        int[] hoursArr = new int[list.size()];
        int remaining = hoursPerDay;

        for (int i = 0; i < list.size(); i++) {
            int weight = list.get(i).priority.equals("HIGH") ? 3 :
                         list.get(i).priority.equals("MEDIUM") ? 2 : 1;

            int h = Math.max(1, (weight * hoursPerDay) / totalWeight);
            hoursArr[i] = h;
            remaining -= h;
        }

        while (remaining > 0) {
            for (int i = 0; i < list.size() && remaining > 0; i++) {
                hoursArr[i]++;
                remaining--;
            }
        }

        for (int i = 0; i < list.size(); i++) {
            Subject s = list.get(i);
            result.append(s.name + " - " + hoursArr[i] + " hrs (" + s.priority + ")\n");
        }

        return result.toString();
    }
}