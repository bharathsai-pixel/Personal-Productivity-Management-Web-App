import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TaskConsoleUI {
    private final Scanner sc = new Scanner(System.in);
    private final AuthHashTable users = new AuthHashTable(37);

    public void start() {
        while (true) {
            printHome();
            int choice = readInt("Choose option: ", 0, 2);
            if (choice == 1) {
                signUp();
            } else if (choice == 2) {
                User user = signIn();
                if (user != null) {
                    mainDashboard(user);
                }
            } else {
                System.out.println("Exiting application.");
                return;
            }
        }
    }

    private void printHome() {
        System.out.println("\n=======================================");
        System.out.println("      DSA TASK MANAGER - HOME");
        System.out.println("=======================================");
        System.out.println("1. Sign Up");
        System.out.println("2. Sign In");
        System.out.println("0. Exit");
    }

    private void signUp() {
        System.out.println("\n--- Sign Up Dashboard ---");
        String username = readNonEmpty("Enter username: ");
        if (users.contains(username)) {
            System.out.println("Username already exists.");
            return;
        }
        String password = readNonEmpty("Enter password: ");
        users.put(new User(username, password));
        System.out.println("Sign up successful.");
    }

    private User signIn() {
        System.out.println("\n--- Sign In Dashboard ---");
        String username = readNonEmpty("Enter username: ");
        String password = readNonEmpty("Enter password: ");

        User user = users.get(username);
        if (user == null || !user.password.equals(password)) {
            System.out.println("Invalid username or password.");
            return null;
        }
        System.out.println("Sign in successful. Welcome, " + user.username + ".");
        return user;
    }

    private void mainDashboard(User user) {
        while (true) {
            System.out.println("\n=======================================");
            System.out.println("      MAIN DASHBOARD (" + user.username + ")");
            System.out.println("=======================================");
            System.out.println("1. Manage Tasks");
            System.out.println("2. View Tasks");
            System.out.println("3. Progress");
            System.out.println("0. Back to Home");

            int choice = readInt("Choose option: ", 0, 3);
            if (choice == 1) {
                manageTasksDashboard(user);
            } else if (choice == 2) {
                viewTasksByPriority(user);
            } else if (choice == 3) {
                showProgressDashboard(user);
            } else {
                return;
            }
        }
    }

    private void manageTasksDashboard(User user) {
        while (true) {
            System.out.println("\n--- Manage Tasks Dashboard ---");
            System.out.println("1. Add Task");
            System.out.println("2. Edit Task");
            System.out.println("3. Delete Task");
            System.out.println("0. Back to Main Dashboard");

            int choice = readInt("Choose option: ", 0, 3);
            if (choice == 1) {
                addTask(user);
            } else if (choice == 2) {
                editTask(user);
            } else if (choice == 3) {
                deleteTask(user);
            } else {
                return;
            }
        }
    }

    private void addTask(User user) {
        System.out.println("\nAdd Task");
        String title = readNonEmpty("Title: ");
        String desc = readNonEmpty("Description: ");
        int priority = readInt("Priority (1-5, where 5 is highest): ", 1, 5);

        int id = user.nextTaskId++;
        Task t = new Task(id, title, desc, priority, false);
        user.tasks.addLast(t);
        System.out.println("Task added with ID: " + id);
    }

    private void editTask(User user) {
        if (user.tasks.size() == 0) {
            System.out.println("No tasks available.");
            return;
        }

        printTasksUnordered(user);
        int id = readInt("Enter task ID to edit: ", 1, Integer.MAX_VALUE);
        Task t = user.tasks.findById(id);
        if (t == null) {
            System.out.println("Task not found.");
            return;
        }

        System.out.print("New title (press Enter to keep same): ");
        String newTitle = sc.nextLine().trim();
        if (!newTitle.isEmpty()) t.title = newTitle;

        System.out.print("New description (press Enter to keep same): ");
        String newDesc = sc.nextLine().trim();
        if (!newDesc.isEmpty()) t.description = newDesc;

        System.out.print("New priority 1-5 (press Enter to keep same): ");
        String p = sc.nextLine().trim();
        if (!p.isEmpty()) {
            try {
                int pr = Integer.parseInt(p);
                if (pr >= 1 && pr <= 5) t.priority = pr;
                else System.out.println("Invalid priority. Kept old value.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid priority format. Kept old value.");
            }
        }

        System.out.print("Mark completed? (yes/no, Enter to keep same): ");
        String done = sc.nextLine().trim().toLowerCase();
        if ("yes".equals(done) || "y".equals(done)) t.completed = true;
        else if ("no".equals(done) || "n".equals(done)) t.completed = false;

        System.out.println("Task updated.");
    }

    private void deleteTask(User user) {
        if (user.tasks.size() == 0) {
            System.out.println("No tasks available.");
            return;
        }
        printTasksUnordered(user);
        int id = readInt("Enter task ID to delete: ", 1, Integer.MAX_VALUE);
        boolean removed = user.tasks.removeById(id);
        if (removed) System.out.println("Task deleted.");
        else System.out.println("Task not found.");
    }

    private void viewTasksByPriority(User user) {
        System.out.println("\n--- View Tasks Dashboard ---");
        if (user.tasks.size() == 0) {
            System.out.println("No tasks to display.");
            return;
        }

        PriorityMaxHeap heap = new PriorityMaxHeap(user.tasks.toList());
        System.out.println("Tasks ordered by priority (5 highest -> 1 lowest):");
        while (!heap.isEmpty()) {
            Task t = heap.pop();
            System.out.println(formatTask(t));
        }
    }

    private void showProgressDashboard(User user) {
        System.out.println("\n--- Progress Dashboard ---");
        int total = user.tasks.size();
        int completed = user.tasks.completedCount();
        double percent = total == 0 ? 0.0 : (completed * 100.0) / total;

        System.out.println("Total tasks     : " + total);
        System.out.println("Completed tasks : " + completed);
        System.out.printf("Completion      : %.2f%%\n", percent);
        System.out.println("Press Enter to go back to Main Dashboard...");
        sc.nextLine();
    }

    private void printTasksUnordered(User user) {
        System.out.println("Current tasks:");
        for (Task t : user.tasks.toList()) {
            System.out.println(formatTask(t));
        }
    }

    private String formatTask(Task t) {
        String status = t.completed ? "DONE" : "PENDING";
        return "ID=" + t.id + " | P=" + t.priority + " | " + status + " | " + t.title + " | " + t.description;
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Input cannot be empty.");
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(s);
                if (value < min || value > max) {
                    System.out.println("Enter value between " + min + " and " + max + ".");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    static class User {
        String username;
        String password;
        TaskDoublyLinkedList tasks = new TaskDoublyLinkedList();
        int nextTaskId = 1;

        User(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    static class Task {
        int id;
        String title;
        String description;
        int priority;
        boolean completed;

        Task(int id, String title, String description, int priority, boolean completed) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.priority = priority;
            this.completed = completed;
        }
    }

    static class AuthHashTable {
        private final UserNode[] buckets;

        AuthHashTable(int size) {
            this.buckets = new UserNode[size];
        }

        void put(User user) {
            int idx = hash(user.username);
            UserNode cur = buckets[idx];
            while (cur != null) {
                if (cur.user.username.equals(user.username)) {
                    cur.user = user;
                    return;
                }
                cur = cur.next;
            }
            UserNode n = new UserNode(user);
            n.next = buckets[idx];
            buckets[idx] = n;
        }

        User get(String username) {
            int idx = hash(username);
            UserNode cur = buckets[idx];
            while (cur != null) {
                if (cur.user.username.equals(username)) return cur.user;
                cur = cur.next;
            }
            return null;
        }

        boolean contains(String username) {
            return get(username) != null;
        }

        private int hash(String key) {
            int h = 0;
            for (int i = 0; i < key.length(); i++) h = (31 * h + key.charAt(i)) % buckets.length;
            return Math.abs(h);
        }

        static class UserNode {
            User user;
            UserNode next;
            UserNode(User user) { this.user = user; }
        }
    }

    static class TaskDoublyLinkedList {
        private TaskNode head;
        private TaskNode tail;
        private int size;

        void addLast(Task task) {
            TaskNode n = new TaskNode(task);
            if (head == null) {
                head = tail = n;
            } else {
                tail.next = n;
                n.prev = tail;
                tail = n;
            }
            size++;
        }

        Task findById(int id) {
            TaskNode cur = head;
            while (cur != null) {
                if (cur.task.id == id) return cur.task;
                cur = cur.next;
            }
            return null;
        }

        boolean removeById(int id) {
            TaskNode cur = head;
            while (cur != null && cur.task.id != id) cur = cur.next;
            if (cur == null) return false;

            if (cur.prev != null) cur.prev.next = cur.next;
            else head = cur.next;

            if (cur.next != null) cur.next.prev = cur.prev;
            else tail = cur.prev;

            size--;
            return true;
        }

        int size() {
            return size;
        }

        int completedCount() {
            int count = 0;
            TaskNode cur = head;
            while (cur != null) {
                if (cur.task.completed) count++;
                cur = cur.next;
            }
            return count;
        }

        List<Task> toList() {
            List<Task> list = new ArrayList<>();
            TaskNode cur = head;
            while (cur != null) {
                list.add(cur.task);
                cur = cur.next;
            }
            return list;
        }

        static class TaskNode {
            Task task;
            TaskNode prev;
            TaskNode next;
            TaskNode(Task task) { this.task = task; }
        }
    }

    static class PriorityMaxHeap {
        private final List<Task> heap;

        PriorityMaxHeap(List<Task> tasks) {
            heap = new ArrayList<>(tasks);
            for (int i = heap.size() / 2 - 1; i >= 0; i--) down(i);
        }

        boolean isEmpty() {
            return heap.isEmpty();
        }

        Task pop() {
            if (heap.isEmpty()) throw new RuntimeException("No tasks");
            Task top = heap.get(0);
            Task last = heap.remove(heap.size() - 1);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                down(0);
            }
            return top;
        }

        private void down(int i) {
            int n = heap.size();
            while (true) {
                int left = 2 * i + 1;
                int right = 2 * i + 2;
                int best = i;

                if (left < n && greater(heap.get(left), heap.get(best))) best = left;
                if (right < n && greater(heap.get(right), heap.get(best))) best = right;

                if (best == i) return;

                Task temp = heap.get(i);
                heap.set(i, heap.get(best));
                heap.set(best, temp);
                i = best;
            }
        }

        private boolean greater(Task a, Task b) {
            if (a.priority != b.priority) return a.priority > b.priority;
            return a.id < b.id;
        }
    }
}
