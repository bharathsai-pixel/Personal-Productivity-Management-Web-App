import java.util.Arrays;

public class SearchingSorting {

    public static void demo() {
        int[] arr = {42, 7, 19, 3, 25, 12, 8};
        int target = 25;

        System.out.println("\n--- Searching and Sorting ---");
        System.out.println("Input: " + Arrays.toString(arr));

        int li = linearSearch(arr, target);
        System.out.println("Linear Search target=" + target + " at index=" + li + " | Time: O(n)");

        int[] sorted = Arrays.copyOf(arr, arr.length);
        mergeSort(sorted);
        int bi = binarySearch(sorted, target);
        System.out.println("Sorted for Binary Search: " + Arrays.toString(sorted));
        System.out.println("Binary Search target=" + target + " at index=" + bi + " | Time: O(log n)");

        analyzeSorting(arr);
    }

    public static int linearSearch(int[] arr, int target) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == target) return i;
        }
        return -1;
    }

    public static int binarySearch(int[] arr, int target) {
        int l = 0, r = arr.length - 1;
        while (l <= r) {
            int m = l + (r - l) / 2;
            if (arr[m] == target) return m;
            if (arr[m] < target) l = m + 1;
            else r = m - 1;
        }
        return -1;
    }

    public static void bubbleSort(int[] arr) {
        for (int i = 0; i < arr.length - 1; i++) {
            for (int j = 0; j < arr.length - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    int t = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = t;
                }
            }
        }
    }

    public static void insertionSort(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i], j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    public static void selectionSort(int[] arr) {
        for (int i = 0; i < arr.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < arr.length; j++) {
                if (arr[j] < arr[min]) min = j;
            }
            int t = arr[i];
            arr[i] = arr[min];
            arr[min] = t;
        }
    }

    public static void mergeSort(int[] arr) {
        if (arr.length < 2) return;
        int mid = arr.length / 2;
        int[] left = Arrays.copyOfRange(arr, 0, mid);
        int[] right = Arrays.copyOfRange(arr, mid, arr.length);
        mergeSort(left);
        mergeSort(right);
        merge(arr, left, right);
    }

    private static void merge(int[] arr, int[] left, int[] right) {
        int i = 0, j = 0, k = 0;
        while (i < left.length && j < right.length) {
            arr[k++] = (left[i] <= right[j]) ? left[i++] : right[j++];
        }
        while (i < left.length) arr[k++] = left[i++];
        while (j < right.length) arr[k++] = right[j++];
    }

    public static void quickSort(int[] arr) {
        quickSort(arr, 0, arr.length - 1);
    }

    private static void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int p = partition(arr, low, high);
            quickSort(arr, low, p - 1);
            quickSort(arr, p + 1, high);
        }
    }

    private static int partition(int[] arr, int low, int high) {
        int pivot = arr[high], i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] <= pivot) {
                i++;
                int t = arr[i];
                arr[i] = arr[j];
                arr[j] = t;
            }
        }
        int t = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = t;
        return i + 1;
    }

    public static void analyzeSorting(int[] input) {
        System.out.println("\nSorting Analysis (Model + Runtime):");
        runAndPrint("Bubble", input, SearchingSorting::bubbleSort, "Best O(n), Avg/Worst O(n^2)");
        runAndPrint("Insertion", input, SearchingSorting::insertionSort, "Best O(n), Avg/Worst O(n^2)");
        runAndPrint("Selection", input, SearchingSorting::selectionSort, "Best/Avg/Worst O(n^2)");
        runAndPrint("Merge", input, SearchingSorting::mergeSort, "Best/Avg/Worst O(n log n)");
        runAndPrint("Quick", input, SearchingSorting::quickSort, "Best/Avg O(n log n), Worst O(n^2)");
    }

    private static void runAndPrint(String name, int[] input, Sorter sorter, String complexity) {
        int[] a = Arrays.copyOf(input, input.length);
        long start = System.nanoTime();
        sorter.sort(a);
        long end = System.nanoTime();
        System.out.println(name + " -> " + Arrays.toString(a) + " | " + complexity + " | Time(ns): " + (end - start));
    }

    interface Sorter {
        void sort(int[] arr);
    }
}
