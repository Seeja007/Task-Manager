package app;

// ✅ EXPLICIT MODEL IMPORTS (IMPORTANT)
import app.models.Category;
import app.models.Task;
import app.models.Priority;
import app.models.Status;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Initialize Database & Tables
        DBInit.init();

        Scanner sc = new Scanner(System.in);
        TaskManager manager = new TaskManager();

        while (true) {

            System.out.println("\n=== TASK MANAGER ===");
            System.out.println("1. Add Category");
            System.out.println("2. Add Task");
            System.out.println("3. View Tasks");
            System.out.println("4. Delete Task");
            System.out.println("5. Search Task by Title");
            System.out.println("6. Sort Tasks by Due Date");
            System.out.println("7. Sort Tasks by Priority");
            System.out.println("8. Update Task Status");
            System.out.println("9. Export Tasks to CSV");
            System.out.println("0. Exit");

            System.out.print("Choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("❌ Enter a valid number");
                continue;
            }

            switch (choice) {

                case 1:
                    System.out.print("Enter category name: ");
                    manager.addCategory(sc.nextLine());
                    System.out.println("✅ Category added");
                    break;

                case 2:
                    List<Category> categories = manager.getCategories();
                    if (categories.isEmpty()) {
                        System.out.println("❌ Add a category first");
                        break;
                    }

                    System.out.print("Title: ");
                    String title = sc.nextLine();

                    System.out.print("Description: ");
                    String desc = sc.nextLine();

                    System.out.print("Due date (YYYY-MM-DD or YYYY/MM/DD): ");
                    LocalDate date;
                    try {
                        date = LocalDate.parse(sc.nextLine().replace("/", "-"));
                    } catch (Exception e) {
                        System.out.println("❌ Invalid date format");
                        break;
                    }

                    System.out.print("Priority (LOW / MEDIUM / HIGH): ");
                    Priority priority;
                    try {
                        priority = Priority.valueOf(sc.nextLine().toUpperCase());
                    } catch (Exception e) {
                        System.out.println("❌ Invalid priority");
                        break;
                    }

                    System.out.println("Available Categories:");
                    for (Category c : categories) {
                        System.out.println(c.getId() + " - " + c.getName());
                    }

                    System.out.print("Enter Category ID: ");
                    int cid;
                    try {
                        cid = Integer.parseInt(sc.nextLine());
                    } catch (Exception e) {
                        System.out.println("❌ Invalid category ID");
                        break;
                    }

                    manager.addTask(title, desc, date, priority, cid);
                    System.out.println("✅ Task added");
                    break;

                case 3:
                    List<Task> tasks = manager.getTasks();
                    if (tasks.isEmpty()) {
                        System.out.println("📭 No tasks found");
                    } else {
                        for (Task t : tasks) {
                            System.out.println(t);
                        }
                    }
                    break;

                case 4:
                    System.out.print("Enter Task ID: ");
                    int did;
                    try {
                        did = Integer.parseInt(sc.nextLine());
                    } catch (Exception e) {
                        System.out.println("❌ Invalid task ID");
                        break;
                    }

                    System.out.println(manager.deleteTask(did)
                            ? "✅ Task deleted"
                            : "❌ Task not found");
                    break;

                case 5:
                    System.out.print("Enter keyword: ");
                    String key = sc.nextLine();

                    List<Task> result = manager.searchByTitle(key);
                    if (result.isEmpty()) {
                        System.out.println("❌ No matching tasks");
                    } else {
                        for (Task t : result) {
                            System.out.println(t);
                        }
                    }
                    break;

                case 6:
                    List<Task> byDate = manager.getTasksSortedByDate();
                    for (Task t : byDate) {
                        System.out.println(t);
                    }
                    break;

                case 7:
                    List<Task> byPriority = manager.getTasksSortedByPriority();
                    for (Task t : byPriority) {
                        System.out.println(t);
                    }
                    break;

                case 8:
                    System.out.print("Enter Task ID: ");
                    int uid;
                    try {
                        uid = Integer.parseInt(sc.nextLine());
                    } catch (Exception e) {
                        System.out.println("❌ Invalid task ID");
                        break;
                    }

                    System.out.print("New Status (TODO / IN_PROGRESS / DONE): ");
                    Status status;
                    try {
                        status = Status.valueOf(sc.nextLine().toUpperCase());
                    } catch (Exception e) {
                        System.out.println("❌ Invalid status");
                        break;
                    }

                    System.out.println(manager.updateTaskStatus(uid, status)
                            ? "✅ Status updated"
                            : "❌ Task not found");
                    break;

                case 9:
                    manager.exportTasksToCSV();
                    System.out.println("✅ Tasks exported to CSV");
                    break;

                case 0:
                    System.out.println("👋 Exiting...");
                    sc.close();
                    System.exit(0);

                default:
                    System.out.println("❌ Invalid choice");
            }
        }
    }
}
