import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

class FileLogger {
    private static FileLogger instance;
    private static final String FILE_NAME = "sorting_results.txt";

    // Приватний конструктор 
    private FileLogger() {
        try (PrintWriter writer = new PrintWriter(FILE_NAME)) {
            writer.print("");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static synchronized FileLogger getInstance() {
        if (instance == null) {
            instance = new FileLogger();
            System.out.println("LOG: Ініціалізовано Singleton логер.");
        }
        return instance;
    }

    // Метод запису у файл (synchronized, щоб потоки не писали одночасно)
    public synchronized void writeResult(String algorithmName, long timeNano) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true);
             PrintWriter out = new PrintWriter(fw)) {
            
            String timeMsg = String.format("Алгоритм: %-20s | Час: %10d нс", algorithmName, timeNano);
            out.println(timeMsg);
            System.out.println("Записано у файл -> " + timeMsg);
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}


// Сортування Бульбашкою
class BubbleSort implements Runnable {
    private int[] arr;

    public BubbleSort(int[] arr) {
        this.arr = arr.clone(); 
    }

    @Override
    public void run() {
        long startTime = System.nanoTime();
        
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
        
        long endTime = System.nanoTime();
        FileLogger.getInstance().writeResult("Bubble Sort", (endTime - startTime));
    }
}

// Сортування Шелла
class ShellSort implements Runnable {
    private int[] arr;

    public ShellSort(int[] arr) {
        this.arr = arr.clone();
    }

    @Override
    public void run() {
        long startTime = System.nanoTime();
        
        int n = arr.length;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                int temp = arr[i];
                int j;
                for (j = i; j >= gap && arr[j - gap] > temp; j -= gap) {
                    arr[j] = arr[j - gap];
                }
                arr[j] = temp;
            }
        }
        
        long endTime = System.nanoTime();
        FileLogger.getInstance().writeResult("Shell Sort", (endTime - startTime));
    }
}

// Швидке сортування (Quick Sort)
class QuickSort implements Runnable {
    private int[] arr;

    public QuickSort(int[] arr) {
        this.arr = arr.clone();
    }

    @Override
    public void run() {
        long startTime = System.nanoTime();
        sort(arr, 0, arr.length - 1);
        long endTime = System.nanoTime();
        FileLogger.getInstance().writeResult("Quick Sort", (endTime - startTime));
    }

    private void sort(int[] array, int low, int high) {
        if (low < high) {
            int pi = partition(array, low, high);
            sort(array, low, pi - 1);
            sort(array, pi + 1, high);
        }
    }

    private int partition(int[] array, int low, int high) {
        int pivot = array[high];
        int i = (low - 1);
        for (int j = low; j < high; j++) {
            if (array[j] <= pivot) {
                i++;
                int temp = array[i];
                array[i] = array[j];
                array[j] = temp;
            }
        }
        int temp = array[i + 1];
        array[i + 1] = array[high];
        array[high] = temp;
        return i + 1;
    }
}

public class project3 {
    public static void main(String[] args) {
        int[] originalArray = generateRandomArray(10000); 
        
        System.out.println("Масив згенеровано. Запуск потоків...");

        Thread t1 = new Thread(new BubbleSort(originalArray));
        Thread t2 = new Thread(new ShellSort(originalArray));
        Thread t3 = new Thread(new QuickSort(originalArray));

        t1.start();
        t2.start();
        t3.start();
        
        try {
            t1.join();
            t2.join();
            t3.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Всі сортування завершено. Перевірте файл 'sorting_results.txt'.");
    }

    private static int[] generateRandomArray(int size) {
        Random rand = new Random();
        int[] arr = new int[size];
        for (int i = 0; i < size; i++) {
            arr[i] = rand.nextInt(10000);
        }
        return arr;
    }
}