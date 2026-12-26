import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Main {
    static final int[] UKURAN = {100, 1000, 5000, 10000};
    static final int ULANG = 5;
    static final int PANGGILAN = 100000; // pencarian terlalu cepat jika diukur sekali
    static long penampung = 0;           // mencegah JVM menghapus pemanggilan

    public static void main(String[] args) throws FileNotFoundException {
        int[] data = buatData(10000);

        System.out.println("20 data awal   : " + Arrays.toString(Arrays.copyOf(data, 20)));
        int[] urut = data.clone();
        QuickSort.sort(urut);
        System.out.println("20 data terurut: " + Arrays.toString(Arrays.copyOf(urut, 20)));

        pemanasan(data);
        ujiSorting(data);
        ujiSearching(data);
        cariManual(urut);
    }

    // Sama dengan DataGenerator untuk studi kasus 1: Random(42), IPK x 100 = 0..400
    static int[] buatData(int jumlah) {
        Random rand = new Random(42);
        int[] data = new int[jumlah];
        for (int i = 0; i < jumlah; i++) data[i] = rand.nextInt(401);
        return data;
    }

    // Mengurutkan array dan mengembalikan jumlah perbandingan
    static long sortir(String algoritma, int[] a) {
        if (algoritma.equals("Selection Sort")) return SelectionSort.sort(a);
        return QuickSort.sort(a);
    }

    static int cari(String algoritma, int[] a, int target) {
        if (algoritma.equals("Interpolation Search")) return SearchingAlgorithms.interpolationSearch(a, target);
        return SearchingAlgorithms.fibonacciSearch(a, target);
    }

    // Menjalankan algoritma beberapa kali dulu agar waktu lebih stabil (JIT)
    static void pemanasan(int[] data) {
        for (int r = 0; r < 200; r++) {
            int[] a = Arrays.copyOf(data, 1000);
            sortir("Selection Sort", a.clone());
            sortir("Quick Sort", a);
            for (int t = 0; t <= 401; t++) {
                penampung += cari("Interpolation Search", a, t);
                penampung += cari("Fibonacci Search", a, t);
            }
        }
    }

    static void ujiSorting(int[] data) throws FileNotFoundException {
        try (PrintWriter file = new PrintWriter("hasil_sorting.csv")) {
            cetak(file, "Algoritma;Ukuran;Kondisi;Waktu (ns);Perbandingan");
            for (String algoritma : new String[]{"Selection Sort", "Quick Sort"}) {
                for (int n : UKURAN) {
                    int[] random = Arrays.copyOf(data, n);
                    int[] asc = random.clone();
                    Arrays.sort(asc);
                    int[] desc = new int[n];
                    for (int i = 0; i < n; i++) desc[i] = asc[n - 1 - i];

                    int[][] kondisi = {random, asc, desc};
                    String[] nama = {"Random", "Ascending", "Descending"};
                    for (int k = 0; k < 3; k++) {
                        long total = 0;
                        long perbandingan = 0;
                        for (int r = 0; r < ULANG; r++) {
                            int[] salinan = kondisi[k].clone();
                            long mulai = System.nanoTime();
                            perbandingan = sortir(algoritma, salinan);
                            total += System.nanoTime() - mulai;
                            if (!Arrays.equals(salinan, asc)) {
                                throw new IllegalStateException("Hasil sorting salah");
                            }
                        }
                        cetak(file, algoritma + ";" + n + ";" + nama[k] + ";"
                                + total / ULANG + ";" + perbandingan);
                    }
                }
            }
        }
    }

    static void ujiSearching(int[] data) throws FileNotFoundException {
        try (PrintWriter file = new PrintWriter("hasil_searching.csv")) {
            cetak(file, "Algoritma;Ukuran;Posisi target;Target;Indeks;Waktu (ns);Perbandingan");
            for (String algoritma : new String[]{"Interpolation Search", "Fibonacci Search"}) {
                for (int n : UKURAN) {
                    int[] a = Arrays.copyOf(data, n);
                    Arrays.sort(a);
                    // 401 di luar rentang IPK, jadi pasti tidak ditemukan
                    int[] target = {a[0], a[n / 2], a[n - 1], 401};
                    String[] posisi = {"Awal", "Tengah", "Akhir", "Tidak ditemukan"};
                    for (int p = 0; p < 4; p++) {
                        long total = 0;
                        for (int r = 0; r < ULANG; r++) {
                            long mulai = System.nanoTime();
                            for (int c = 0; c < PANGGILAN; c++) {
                                penampung += cari(algoritma, a, target[p]);
                            }
                            total += System.nanoTime() - mulai;
                        }
                        SearchingAlgorithms.perbandingan = 0;
                        int indeks = cari(algoritma, a, target[p]);
                        cetak(file, algoritma + ";" + n + ";" + posisi[p] + ";" + target[p] + ";"
                                + indeks + ";" + total / (ULANG * PANGGILAN) + ";"
                                + SearchingAlgorithms.perbandingan);
                    }
                }
            }
        }
    }

    static void cariManual(int[] urut) {
        Scanner input = new Scanner(System.in);
        System.out.print("\nMasukkan IPK x 100 yang dicari (contoh 375): ");
        if (!input.hasNextInt()) return;
        int target = input.nextInt();
        for (String algoritma : new String[]{"Interpolation Search", "Fibonacci Search"}) {
            SearchingAlgorithms.perbandingan = 0;
            long mulai = System.nanoTime();
            int indeks = cari(algoritma, urut, target);
            long waktu = System.nanoTime() - mulai;
            String hasil = indeks >= 0 ? "ditemukan di indeks " + indeks : "tidak ditemukan";
            System.out.println(algoritma + ": " + hasil + " | " + waktu + " ns | "
                    + SearchingAlgorithms.perbandingan + " perbandingan");
        }
    }

    static void cetak(PrintWriter file, String baris) {
        file.println(baris);
        System.out.println(baris);
    }
}