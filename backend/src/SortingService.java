import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SortingService {

    private static final int MAX_VALUE = 320;

    public static SortResult runSort(String algorithm, int size) {
        SortState state = new SortState(size);
        return runSortInternal(algorithm, state, state.array.length);
    }

    public static SortResult runSort(String algorithm, int[] input) {
        SortState state = new SortState(input);
        return runSortInternal(algorithm, state, input.length);
    }

    private static SortResult runSortInternal(String algorithm, SortState state, int size) {
        switch (algorithm.toLowerCase()) {
            case "selection" -> selectionSort(state);
            case "insertion" -> insertionSort(state);
            case "merge" -> mergeSort(state, 0, state.array.length - 1);
            case "quick" -> quickSort(state, 0, state.array.length - 1);
            case "heap" -> heapSort(state);
            default -> bubbleSort(state);
        }

        state.capture(-1, -1, true);
        return new SortResult(algorithm, size, state.comparisons, state.swaps, state.frames);
    }

    private static void bubbleSort(SortState state) {
        int[] array = state.array;
        for (int i = 0; i < array.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < array.length - i - 1; j++) {
                state.comparisons++;
                state.capture(j, j + 1, false);
                if (array[j] > array[j + 1]) {
                    swap(array, j, j + 1);
                    state.swaps++;
                    swapped = true;
                    state.capture(j, j + 1, false);
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    private static void selectionSort(SortState state) {
        int[] array = state.array;
        for (int i = 0; i < array.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < array.length; j++) {
                state.comparisons++;
                state.capture(min, j, false);
                if (array[j] < array[min]) {
                    min = j;
                    state.capture(min, j, false);
                }
            }
            if (min != i) {
                swap(array, min, i);
                state.swaps++;
                state.capture(i, min, false);
            }
        }
    }

    private static void insertionSort(SortState state) {
        int[] array = state.array;
        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;

            while (j >= 0) {
                state.comparisons++;
                if (array[j] <= key) {
                    break;
                }
                array[j + 1] = array[j];
                state.swaps++;
                state.capture(j, j + 1, false);
                j--;
            }

            array[j + 1] = key;
            state.swaps++;
            state.capture(j + 1, i, false);
        }
    }

    private static void mergeSort(SortState state, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(state, left, mid);
        mergeSort(state, mid + 1, right);
        merge(state, left, mid, right);
    }

    private static void merge(SortState state, int left, int mid, int right) {
        int[] leftPart = new int[mid - left + 1];
        int[] rightPart = new int[right - mid];

        System.arraycopy(state.array, left, leftPart, 0, leftPart.length);
        System.arraycopy(state.array, mid + 1, rightPart, 0, rightPart.length);

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftPart.length && j < rightPart.length) {
            state.comparisons++;
            if (leftPart[i] <= rightPart[j]) {
                state.array[k] = leftPart[i++];
            } else {
                state.array[k] = rightPart[j++];
            }
            state.swaps++;
            state.capture(k, k, false);
            k++;
        }

        while (i < leftPart.length) {
            state.array[k] = leftPart[i++];
            state.swaps++;
            state.capture(k, k, false);
            k++;
        }

        while (j < rightPart.length) {
            state.array[k] = rightPart[j++];
            state.swaps++;
            state.capture(k, k, false);
            k++;
        }
    }

    private static void quickSort(SortState state, int low, int high) {
        if (low >= high) {
            return;
        }
        int pivot = partition(state, low, high);
        quickSort(state, low, pivot - 1);
        quickSort(state, pivot + 1, high);
    }

    private static int partition(SortState state, int low, int high) {
        int pivot = state.array[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            state.comparisons++;
            state.capture(j, high, false);
            if (state.array[j] <= pivot) {
                i++;
                swap(state.array, i, j);
                state.swaps++;
                state.capture(i, j, false);
            }
        }

        swap(state.array, i + 1, high);
        state.swaps++;
        state.capture(i + 1, high, false);
        return i + 1;
    }

    private static void heapSort(SortState state) {
        int n = state.array.length;

        for (int i = n / 2 - 1; i >= 0; i--) {
            heapify(state, n, i);
        }

        for (int i = n - 1; i > 0; i--) {
            swap(state.array, 0, i);
            state.swaps++;
            state.capture(0, i, false);
            heapify(state, i, 0);
        }
    }

    private static void heapify(SortState state, int size, int root) {
        int largest = root;
        int left = (2 * root) + 1;
        int right = (2 * root) + 2;

        if (left < size) {
            state.comparisons++;
            state.capture(root, left, false);
            if (state.array[left] > state.array[largest]) {
                largest = left;
            }
        }

        if (right < size) {
            state.comparisons++;
            state.capture(largest, right, false);
            if (state.array[right] > state.array[largest]) {
                largest = right;
            }
        }

        if (largest != root) {
            swap(state.array, root, largest);
            state.swaps++;
            state.capture(root, largest, false);
            heapify(state, size, largest);
        }
    }

    private static void swap(int[] array, int first, int second) {
        int temp = array[first];
        array[first] = array[second];
        array[second] = temp;
    }

    private static class SortState {
        private final int[] array;
        private final List<Frame> frames = new ArrayList<>();
        private long comparisons = 0;
        private long swaps = 0;

        private SortState(int size) {
            this.array = new int[size];
            Random random = new Random();
            for (int i = 0; i < size; i++) {
                array[i] = 20 + random.nextInt(MAX_VALUE);
            }
            capture(-1, -1, false);
        }

        private SortState(int[] input) {
            this.array = input.clone();
            capture(-1, -1, false);
        }

        private void capture(int first, int second, boolean sorted) {
            frames.add(new Frame(array.clone(), first, second, sorted, comparisons, swaps));
        }
    }
}
