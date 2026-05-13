import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class TreeSelfCheck {
    public static void main(String[] args) {
        checkUniqueValues();
        checkDuplicates();
        System.out.println("Self-check passed");
    }

    private static void checkUniqueValues() {
        TwoThreeTree tree = new TwoThreeTree();
        List<Integer> values = new ArrayList<>();
        for (int i = 0; i < 2_000; i++) {
            values.add(i);
        }
        Collections.shuffle(values, new Random(42));
        for (int value : values) {
            tree.add(value);
        }
        for (int value = 0; value < 2_000; value++) {
            if (!tree.search(value).isSuccessful()) {
                throw new IllegalStateException("Missing value after insertion: " + value);
            }
        }
        Collections.shuffle(values, new Random(43));
        for (int i = 0; i < values.size(); i++) {
            int value = values.get(i);
            if (!tree.delete(value).isSuccessful()) {
                throw new IllegalStateException("Could not delete: " + value);
            }
            if (tree.search(value).isSuccessful()) {
                throw new IllegalStateException("Found deleted value: " + value);
            }
        }
    }

    private static void checkDuplicates() {
        TwoThreeTree tree = new TwoThreeTree();
        tree.add(7);
        tree.add(7);
        tree.add(7);
        tree.delete(7);
        if (!tree.search(7).isSuccessful()) {
            throw new IllegalStateException("Duplicate counter was removed too early");
        }
        tree.delete(7);
        tree.delete(7);
        if (tree.search(7).isSuccessful()) {
            throw new IllegalStateException("Duplicate key remained after all deletions");
        }
    }
}
