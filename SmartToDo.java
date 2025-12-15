import javax.swing.*;
import java.io.*;
import java.util.*;
import java.time.*;

public class SmartToDoApp {

    static final Scanner sc = new Scanner(System.in);

    // Helper popup methods
    static String ask(String msg) {
        return JOptionPane.showInputDialog(null, msg);
    }

    static void info(String msg) {
        JOptionPane.showMessageDialog(null, msg);
    }

    // ===================== USER SESSION =====================
    static class UserSession {
        String user;

        String start() {
            greet();

            user = ask("Enter username:");

            File f = new File("tasks_" + user + ".txt");

            if (f.exists()) {
                info("Welcome back, " + user + "! 😎");
                showTasks(f);
            } else {
                info("Welcome " + user + "! 🎉 New user created.");
            }

            String viewDate = ask("View today's date? (yes/no)");
            if (viewDate != null && viewDate.equalsIgnoreCase("yes"))
                info("📅 " + LocalDate.now());

            return user;
        }

        void greet() {
            int h = LocalTime.now().getHour();
            info(h < 12 ? "Good Morning 🌞" :
                    h < 18 ? "Good Afternoon ☀️" :
                            "Good Evening 🌙");
        }

        void showTasks(File f) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                StringBuilder sb = new StringBuilder("📌 Previous Tasks:\n");
                String line;
                int c = 0;
                while ((line = br.readLine()) != null) {
                    sb.append(" - ").append(line).append("\n");
                    c++;
                }
                sb.append("\nPending: ").append(c);
                info(sb.toString());
            } catch (Exception ignored) { }
        }
    }

    // ===================== TASK MANAGER =====================
    static class TaskManager {
        String user;
        ArrayList<String> tasks = new ArrayList<>();

        TaskManager(String u) {
            user = u;
            load();
        }

        void load() {
            File f = new File("tasks_" + user + ".txt");
            if (!f.exists()) return;
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String s;
                while ((s = br.readLine()) != null) tasks.add(s);
            } catch (Exception ignored) { }
        }

        void add() {
            String n = ask("Task name:");
            String c = ask("Category:");
            int p;

            try {
                p = Integer.parseInt(ask("Priority (1-3):"));
            } catch (Exception e) {
                p = 3;
            }

            tasks.add(n + " | " + c + " | Priority-" + p);
            save();
            info("Task Added ✨");
        }

        void view() {
            if (tasks.isEmpty()) {
                info("No tasks!");
                return;
            }

            StringBuilder sb = new StringBuilder("📌 Tasks:\n");
            for (int i = 0; i < tasks.size(); i++)
                sb.append(i + 1).append(". ").append(tasks.get(i)).append("\n");

            info(sb.toString());
        }

        void del() {
            if (tasks.isEmpty()) {
                info("No tasks to delete!");
                return;
            }

            view();
            try {
                int i = Integer.parseInt(ask("Delete task #:"));
                if (i > 0 && i <= tasks.size()) {
                    tasks.remove(i - 1);
                    save();
                    info("Deleted.");
                } else info("Invalid number.");
            } catch (Exception e) {
                info("Invalid input.");
            }
        }

        void edit() {
            if (tasks.isEmpty()) {
                info("No tasks to edit!");
                return;
            }

            view();
            try {
                int i = Integer.parseInt(ask("Edit task #:"));
                if (i > 0 && i <= tasks.size()) {
                    String newText = ask("New text:");
                    tasks.set(i - 1, newText);
                    save();
                    info("Updated.");
                } else info("Invalid number.");
            } catch (Exception e) {
                info("Invalid input.");
            }
        }

        void save() {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter("tasks_" + user + ".txt"))) {
                for (String t : tasks) bw.write(t + "\n");
            } catch (Exception ignored) { }
        }
    }

    // ===================== MIN AI =====================
    static class MinAI {
        int pts = 0;

        void chat(String user) {
            greet();

            info("Hey " + user + "! I'm Min 👋");
            ask("How was your day?");  // just to trigger popup input

            motivate();
            schedule();
            pts += 10;

            info("You earned 10 points 🎁\nTotal: " + pts);
        }

        void greet() {
            int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            info(h < 12 ? "Min: Morning vibes 🌄" :
                    h < 18 ? "Min: Afternoon energy 🔆" :
                            "Min: Night grind mode 🌙");
        }

        void motivate() {
            String[] q = {
                    "You're doing amazing!",
                    "Small steps matter ✨",
                    "Stay consistent 🔥"
            };
            info("Min: " + q[new Random().nextInt(q.length)]);
        }

        void schedule() {
            int n;
            try {
                n = Integer.parseInt(ask("How many tasks today?"));
            } catch (Exception e) {
                n = 1;
            }
            int br = Math.max(1, n / 2);

            info("Mini break after every " + br + " tasks!");
            progress();
        }

        void progress() {
            info("Updating progress... (check console)");
            // keep your OG animation in console
            for (int i = 0; i <= 20; i++) {
                String bar = "█".repeat(i) + " ".repeat(20 - i);
                System.out.print("[" + bar + "]\r");
                try {
                    Thread.sleep(60);
                } catch (InterruptedException ignored) { }
            }
            System.out.println("\nDone!");
        }
    }

    // ===================== MAIN =====================
    public static void main(String[] args) {

        UserSession us = new UserSession();
        String user = us.start();

        TaskManager tm = new TaskManager(user);
        MinAI ai = new MinAI();

        while (true) {
            String menu = """
                    ===== MENU =====
                    1. Add Task
                    2. View Tasks
                    3. Edit Task
                    4. Delete Task
                    5. Chat with Min 🤖
                    6. Exit
                    """;

            int op;
            try {
                op = Integer.parseInt(ask(menu + "\nChoose:"));
            } catch (Exception e) {
                info("Invalid choice.");
                continue;
            }

            switch (op) {
                case 1 -> tm.add();
                case 2 -> tm.view();
                case 3 -> tm.edit();
                case 4 -> tm.del();
                case 5 -> ai.chat(user);
                case 6 -> {
                    info("Bye!");
                    return;
                }
                default -> info("Invalid!");
            }
        }
    }
}