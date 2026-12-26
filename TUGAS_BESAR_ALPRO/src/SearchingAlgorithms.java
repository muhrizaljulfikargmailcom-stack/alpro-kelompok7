public class SearchingAlgorithms {
    public static long perbandingan = 0;

    private static boolean cek(boolean hasil) {
        perbandingan++;
        return hasil;
    }

    public static int interpolationSearch(int[] a, int target) {
        int low = 0, high = a.length - 1;
        while (low <= high && cek(target >= a[low]) && cek(target <= a[high])) {
            if (a[low] == a[high]) {
                return cek(a[low] == target) ? low : -1;
            }
            // long mencegah overflow pada perkalian
            int pos = low + (int) (((long) (target - a[low]) * (high - low))
                    / (a[high] - a[low]));
            if (cek(a[pos] == target)) return pos;
            if (cek(a[pos] < target)) low = pos + 1;
            else high = pos - 1;
        }
        return -1;
    }

    public static int fibonacciSearch(int[] a, int target) {
        int n = a.length;
        int f2 = 0, f1 = 1, f = 1;
        while (f < n) {
            f2 = f1;
            f1 = f;
            f = f1 + f2;
        }
        int offset = -1;
        while (f > 1) {
            int i = Math.min(offset + f2, n - 1);
            if (cek(a[i] < target)) {
                f = f1;
                f1 = f2;
                f2 = f - f1;
                offset = i;
            } else if (cek(a[i] > target)) {
                f = f2;
                f1 = f1 - f2;
                f2 = f - f1;
            } else {
                return i;
            }
        }
        if (f1 == 1 && offset + 1 < n && cek(a[offset + 1] == target)) {
            return offset + 1;
        }
        return -1;
    }
}