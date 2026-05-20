package SortingStrategyDemo1;

import java.util.Arrays;

interface SortStrategy {
    void sort(int[] data);
}

class BubbleSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] data) {
        System.out.println("Using BubbleSortStrategy");
        int n = data.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (data[j] > data[j + 1]) {
                    int tmp = data[j];
                    data[j] = data[j + 1];
                    data[j + 1] = tmp;
                }
            }
        }
        System.out.println("Result: " + Arrays.toString(data));
    }
}

class QuickSortStrategy implements SortStrategy {
    @Override
    public void sort(int[] data) {
        System.out.println("Using QuickSortStrategy (simple)");
        Arrays.sort(data);
        System.out.println("Result: " + Arrays.toString(data));
    }
}

class SortContext {
    private SortStrategy strategy;

    public SortContext(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void executeSort(int[] data) {
        strategy.sort(data);
    }
}

public class SortingStrategyDemo1 {
    public static void main(String[] args) {
        int[] arr1 = {5, 3, 8, 1};
        int[] arr2 = {10, 7, 2, 9};

        SortContext context = new SortContext(new BubbleSortStrategy());
        context.executeSort(arr1);

        context.setStrategy(new QuickSortStrategy());
        context.executeSort(arr2);
    }
}
