package SortingStrategyDemo;
/*
 * Strategy Pattern Example: Sorting Strategies in Java
 *
 * Includes:
 * - Strategy interface (SortStrategy)
 * - Concrete strategies: BubbleSort, QuickSort, MergeSort
 * - Context: SortContext
 * - Demo main method
 */

import java.util.*;

// Strategy interface
interface SortStrategy {
    void sort(int[] arr);
}

// Concrete Strategy 1: Bubble Sort
class BubbleSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
    }
}

// Concrete Strategy 2: QuickSort
class QuickSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] arr) {
        quickSort(arr, 0, arr.length - 1);
    }

    private void quickSort(int[] arr, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high);
            quickSort(arr, low, pivotIndex - 1);
            quickSort(arr, pivotIndex + 1, high);
        }
    }

    private int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j] < pivot) {
                i++;
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;
        return i + 1;
    }
}

// Concrete Strategy 3: MergeSort
class MergeSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] arr) {
        mergeSort(arr, 0, arr.length - 1);
    }

    private void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(arr, left, mid, right);
        }
    }

    private void merge(int[] arr, int left, int mid, int right) {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        int[] L = new int[n1];
        int[] R = new int[n2];

        System.arraycopy(arr, left, L, 0, n1);
        System.arraycopy(arr, mid + 1, R, 0, n2);

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            if (L[i] <= R[j]) arr[k++] = L[i++];
            else arr[k++] = R[j++];
        }
        while (i < n1) arr[k++] = L[i++];
        while (j < n2) arr[k++] = R[j++];
    }
}

// Context
class SortContext {
    private SortStrategy strategy;

    public SortContext(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void executeStrategy(int[] arr) {
        strategy.sort(arr);
    }
}

// Demo
public class SortingStrategyDemo {
    public static void main(String[] args) {
        int[] arr = { 9, 3, 5, 1, 8, 2 };

        SortContext context = new SortContext(new BubbleSortStrategy());
        context.executeStrategy(arr);
        System.out.println("Bubble Sort: " + Arrays.toString(arr));

        arr = new int[]{ 9, 3, 5, 1, 8, 2 };
        context.setStrategy(new QuickSortStrategy());
        context.executeStrategy(arr);
        System.out.println("Quick Sort: " + Arrays.toString(arr));

        arr = new int[]{ 9, 3, 5, 1, 8, 2 };
        context.setStrategy(new MergeSortStrategy());
        context.executeStrategy(arr);
        System.out.println("Merge Sort: " + Arrays.toString(arr));

        // Lambda strategy example (reverse sort)
        context.setStrategy((a) -> Arrays.sort(a));
        arr = new int[]{ 9, 3, 5, 1, 8, 2 };
        context.executeStrategy(arr);
        System.out.println("Lambda Sort (default ascending): " + Arrays.toString(arr));
    }
}
