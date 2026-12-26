
public class QuickSort {

    public static long sort(int[] data) {

        long[] comparisons = {0};

        quickSort(data, 0, data.length - 1, comparisons);

        return comparisons[0];
    }

    private static void quickSort(
            int[] data, int low, int high, long[] comparisons) {

        if (low >= high) {
            return;
        }

        int pivot = data[low + (high - low) / 2];

        int i = low;
        int j = high;

        while (i <= j) {

            while (i <= high) {
                comparisons[0]++;

                if (data[i] >= pivot) break;
                i++;
            }

            while (j >= low) {
                comparisons[0]++;

                if (data[j] <= pivot) break;
                j--;
            }

            if (i <= j) {
                int temp = data[i];
                data[i] = data[j];
                data[j] = temp;

                i++;
                j--;
            }
        }

        if (low < j) {
            quickSort(data, low, j, comparisons);
        }

        if (i < high) {
            quickSort(data, i, high, comparisons);
        }
    }
}
