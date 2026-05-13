import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class Experiment {
    private static final int ARRAY_SIZE = 10_000;
    private static final int SEARCH_COUNT = 100;
    private static final int DELETE_COUNT = 1_000;
    private static final int MAX_RANDOM_VALUE = 1_000_000;
    private static final long SEED = 20240513L;

    private record Average(double timeNs, double operations) {
    }

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.US);
        Path resultsDir = Path.of("results");
        Files.createDirectories(resultsDir);

        int[] values = generateValues();
        writeArray(resultsDir.resolve("random_values.csv"), values);

        TwoThreeTree tree = new TwoThreeTree();
        Average insertAverage = runInsertions(tree, values, resultsDir.resolve("insertions.csv"));

        List<Integer> searchIndexes = sampleIndexes(ARRAY_SIZE, SEARCH_COUNT, SEED + 1);
        Average searchAverage = runSearches(tree, values, searchIndexes, resultsDir.resolve("searches.csv"));

        List<Integer> deleteIndexes = sampleIndexes(ARRAY_SIZE, DELETE_COUNT, SEED + 2);
        Average deleteAverage = runDeletions(tree, values, deleteIndexes, resultsDir.resolve("deletions.csv"));

        writeSummary(resultsDir.resolve("summary.txt"), insertAverage, searchAverage, deleteAverage, tree.height());
        printSummary(insertAverage, searchAverage, deleteAverage, tree.height());
    }

    private static int[] generateValues() {
        Random random = new Random(SEED);
        int[] values = new int[ARRAY_SIZE];
        for (int i = 0; i < values.length; i++) {
            values[i] = random.nextInt(MAX_RANDOM_VALUE);
        }
        return values;
    }

    private static void writeArray(Path path, int[] values) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("index,value\n");
            for (int i = 0; i < values.length; i++) {
                writer.write(i + "," + values[i] + "\n");
            }
        }
    }

    private static Average runInsertions(TwoThreeTree tree, int[] values, Path path) throws IOException {
        long totalTime = 0;
        long totalOperations = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("step,value,successful,time_ns,operations\n");
            for (int i = 0; i < values.length; i++) {
                OperationResult result = tree.add(values[i]);
                totalTime += result.getTimeNs();
                totalOperations += result.getOperations();
                writer.write((i + 1) + "," + values[i] + "," + result.isSuccessful() + ","
                        + result.getTimeNs() + "," + result.getOperations() + "\n");
            }
        }
        return new Average(totalTime / (double) values.length, totalOperations / (double) values.length);
    }

    private static Average runSearches(TwoThreeTree tree, int[] values, List<Integer> indexes, Path path)
            throws IOException {
        long totalTime = 0;
        long totalOperations = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("step,array_index,value,found,time_ns,operations\n");
            for (int i = 0; i < indexes.size(); i++) {
                int index = indexes.get(i);
                OperationResult result = tree.search(values[index]);
                totalTime += result.getTimeNs();
                totalOperations += result.getOperations();
                writer.write((i + 1) + "," + index + "," + values[index] + "," + result.isSuccessful()
                        + "," + result.getTimeNs() + "," + result.getOperations() + "\n");
            }
        }
        return new Average(totalTime / (double) indexes.size(), totalOperations / (double) indexes.size());
    }

    private static Average runDeletions(TwoThreeTree tree, int[] values, List<Integer> indexes, Path path)
            throws IOException {
        long totalTime = 0;
        long totalOperations = 0;
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("step,array_index,value,deleted,time_ns,operations\n");
            for (int i = 0; i < indexes.size(); i++) {
                int index = indexes.get(i);
                OperationResult result = tree.delete(values[index]);
                totalTime += result.getTimeNs();
                totalOperations += result.getOperations();
                writer.write((i + 1) + "," + index + "," + values[index] + "," + result.isSuccessful()
                        + "," + result.getTimeNs() + "," + result.getOperations() + "\n");
            }
        }
        return new Average(totalTime / (double) indexes.size(), totalOperations / (double) indexes.size());
    }

    private static List<Integer> sampleIndexes(int size, int count, long seed) {
        List<Integer> indexes = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            indexes.add(i);
        }
        Collections.shuffle(indexes, new Random(seed));
        return indexes.subList(0, count);
    }

    private static void writeSummary(Path path, Average insertAverage, Average searchAverage, Average deleteAverage,
            int heightAfterDeletions) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("Итоги эксперимента для 2-3 дерева\n");
            writer.write("Размер исходного массива: " + ARRAY_SIZE + "\n");
            writer.write("Количество поисков: " + SEARCH_COUNT + "\n");
            writer.write("Количество удалений: " + DELETE_COUNT + "\n");
            writer.write("Seed генератора: " + SEED + "\n\n");
            writer.write(formatAverage("Средняя вставка", insertAverage));
            writer.write(formatAverage("Средний поиск", searchAverage));
            writer.write(formatAverage("Среднее удаление", deleteAverage));
            writer.write("Высота дерева после удалений: " + heightAfterDeletions + "\n");
        }
    }

    private static void printSummary(Average insertAverage, Average searchAverage, Average deleteAverage,
            int heightAfterDeletions) {
        System.out.println("Итоги эксперимента для 2-3 дерева");
        System.out.print(formatAverage("Средняя вставка", insertAverage));
        System.out.print(formatAverage("Средний поиск", searchAverage));
        System.out.print(formatAverage("Среднее удаление", deleteAverage));
        System.out.println("Высота дерева после удалений: " + heightAfterDeletions);
    }

    private static String formatAverage(String title, Average average) {
        return String.format("%s: %.2f нс, %.2f условных операций%n",
                title, average.timeNs(), average.operations());
    }
}
