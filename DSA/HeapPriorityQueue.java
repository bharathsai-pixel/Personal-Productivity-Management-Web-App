import java.util.ArrayList;
import java.util.List;

public class HeapPriorityQueue {

    public static void demo() {
        System.out.println("\n--- Priority Queue / Heap ---");

        MinBinaryHeap heap = new MinBinaryHeap();
        heap.insert(40);
        heap.insert(10);
        heap.insert(30);
        heap.insert(5);

        System.out.println("Heap array: " + heap);
        System.out.println("Extract min: " + heap.extractMin());
        System.out.println("Heap after extract: " + heap);

        TaskPriorityQueue tasks = new TaskPriorityQueue();
        tasks.addTask("Submit assignment", 2);
        tasks.addTask("Pay fee", 1);
        tasks.addTask("Watch movie", 5);

        System.out.println("Highest priority task: " + tasks.pollTask());
        System.out.println("Next task: " + tasks.pollTask());
    }

    static class MinBinaryHeap {
        private final List<Integer> a = new ArrayList<>();

        void insert(int x) {
            a.add(x);
            heapifyUp(a.size() - 1);
        }

        int extractMin() {
            if (a.isEmpty()) throw new RuntimeException("Heap empty");
            int min = a.get(0);
            int last = a.remove(a.size() - 1);
            if (!a.isEmpty()) {
                a.set(0, last);
                heapifyDown(0);
            }
            return min;
        }

        private void heapifyUp(int i) {
            while (i > 0) {
                int p = (i - 1) / 2;
                if (a.get(p) <= a.get(i)) break;
                swap(i, p);
                i = p;
            }
        }

        private void heapifyDown(int i) {
            int n = a.size();
            while (true) {
                int l = 2 * i + 1, r = 2 * i + 2, smallest = i;
                if (l < n && a.get(l) < a.get(smallest)) smallest = l;
                if (r < n && a.get(r) < a.get(smallest)) smallest = r;
                if (smallest == i) break;
                swap(i, smallest);
                i = smallest;
            }
        }

        private void swap(int i, int j) {
            int t = a.get(i);
            a.set(i, a.get(j));
            a.set(j, t);
        }

        public String toString() { return a.toString(); }
    }

    static class TaskPriorityQueue {
        static class Task {
            String name;
            int priority;
            Task(String n, int p) { name = n; priority = p; }
            public String toString() { return name + "(p=" + priority + ")"; }
        }

        private final List<Task> heap = new ArrayList<>();

        void addTask(String name, int priority) {
            heap.add(new Task(name, priority));
            up(heap.size() - 1);
        }

        Task pollTask() {
            if (heap.isEmpty()) throw new RuntimeException("No tasks");
            Task top = heap.get(0);
            Task last = heap.remove(heap.size() - 1);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                down(0);
            }
            return top;
        }

        private void up(int i) {
            while (i > 0) {
                int p = (i - 1) / 2;
                if (heap.get(p).priority <= heap.get(i).priority) break;
                swap(i, p);
                i = p;
            }
        }

        private void down(int i) {
            int n = heap.size();
            while (true) {
                int l = 2 * i + 1, r = 2 * i + 2, best = i;
                if (l < n && heap.get(l).priority < heap.get(best).priority) best = l;
                if (r < n && heap.get(r).priority < heap.get(best).priority) best = r;
                if (best == i) break;
                swap(i, best);
                i = best;
            }
        }

        private void swap(int i, int j) {
            Task t = heap.get(i);
            heap.set(i, heap.get(j));
            heap.set(j, t);
        }
    }
}
