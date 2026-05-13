public class TwoThreeTree {
    private Node root;

    private static class Node {
        int size;
        int leftKey;
        int rightKey;
        int leftCount;
        int rightCount;
        Node left;
        Node middle;
        Node right;

        boolean isLeaf() {
            return left == null;
        }
    }

    private static class Split {
        int key;
        int count;
        Node left;
        Node right;

        Split(int key, int count, Node left, Node right) {
            this.key = key;
            this.count = count;
            this.left = left;
            this.right = right;
        }
    }

    private static class DeletedKey {
        int key;
        int count;

        DeletedKey(int key, int count) {
            this.key = key;
            this.count = count;
        }
    }

    private static class Counter {
        long value;

        void step() {
            value++;
        }

        void add(long operations) {
            value += operations;
        }
    }

    public OperationResult add(int value) {
        Counter counter = new Counter();
        long start = System.nanoTime();
        addValue(value, counter);
        long end = System.nanoTime();
        return new OperationResult(true, counter.value, end - start);
    }

    public OperationResult search(int value) {
        Counter counter = new Counter();
        long start = System.nanoTime();
        boolean found = contains(value, counter);
        long end = System.nanoTime();
        return new OperationResult(found, counter.value, end - start);
    }

    public OperationResult delete(int value) {
        Counter counter = new Counter();
        long start = System.nanoTime();
        boolean deleted = deleteValue(root, value, counter);

        if (root != null && root.size == 0) {
            root = root.left;
        }

        long end = System.nanoTime();
        return new OperationResult(deleted, counter.value, end - start);
    }

    public int height() {
        int height = 0;
        Node current = root;
        while (current != null) {
            height++;
            current = current.left;
        }
        return height;
    }

    private void addValue(int value, Counter counter) {
        if (root == null) {
            root = newNode(value, 1);
            counter.step();
            return;
        }

        Split split = insert(root, value, counter);
        if (split != null) {
            root = newNode(split.key, split.count);
            root.left = split.left;
            root.middle = split.right;
        }
    }

    private Split insert(Node node, int value, Counter counter) {
        counter.step();

        if (value == node.leftKey) {
            node.leftCount++;
            return null;
        }
        if (node.size == 2 && value == node.rightKey) {
            node.rightCount++;
            return null;
        }

        if (node.isLeaf()) {
            return insertIntoLeaf(node, value, counter);
        }

        int place = childPlace(node, value, counter);
        Split split = insert(getChild(node, place), value, counter);
        if (split == null) {
            return null;
        }
        return insertSplit(node, place, split, counter);
    }

    private Split insertIntoLeaf(Node node, int value, Counter counter) {
        if (node.size == 1) {
            addSecondKey(node, value, 1);
            counter.add(2);
            return null;
        }

        int a = node.leftKey;
        int b = node.rightKey;
        int c = value;
        int ca = node.leftCount;
        int cb = node.rightCount;
        int cc = 1;

        if (a > b) {
            int t = a;
            a = b;
            b = t;
            t = ca;
            ca = cb;
            cb = t;
        }
        if (b > c) {
            int t = b;
            b = c;
            c = t;
            t = cb;
            cb = cc;
            cc = t;
        }
        if (a > b) {
            int t = a;
            a = b;
            b = t;
            t = ca;
            ca = cb;
            cb = t;
        }

        counter.add(3);
        return new Split(b, cb, newNode(a, ca), newNode(c, cc));
    }

    private Split insertSplit(Node node, int place, Split split, Counter counter) {
        if (node.size == 1) {
            if (place == 0) {
                node.rightKey = node.leftKey;
                node.rightCount = node.leftCount;
                node.leftKey = split.key;
                node.leftCount = split.count;
                node.right = node.middle;
                node.left = split.left;
                node.middle = split.right;
            } else {
                node.rightKey = split.key;
                node.rightCount = split.count;
                node.middle = split.left;
                node.right = split.right;
            }
            node.size = 2;
            counter.add(3);
            return null;
        }

        int a;
        int b;
        int c;
        int ca;
        int cb;
        int cc;
        Node child0;
        Node child1;
        Node child2;
        Node child3;

        if (place == 0) {
            a = split.key;
            b = node.leftKey;
            c = node.rightKey;
            ca = split.count;
            cb = node.leftCount;
            cc = node.rightCount;
            child0 = split.left;
            child1 = split.right;
            child2 = node.middle;
            child3 = node.right;
        } else if (place == 1) {
            a = node.leftKey;
            b = split.key;
            c = node.rightKey;
            ca = node.leftCount;
            cb = split.count;
            cc = node.rightCount;
            child0 = node.left;
            child1 = split.left;
            child2 = split.right;
            child3 = node.right;
        } else {
            a = node.leftKey;
            b = node.rightKey;
            c = split.key;
            ca = node.leftCount;
            cb = node.rightCount;
            cc = split.count;
            child0 = node.left;
            child1 = node.middle;
            child2 = split.left;
            child3 = split.right;
        }

        Node leftNode = newNode(a, ca);
        Node rightNode = newNode(c, cc);
        leftNode.left = child0;
        leftNode.middle = child1;
        rightNode.left = child2;
        rightNode.middle = child3;
        counter.add(4);
        return new Split(b, cb, leftNode, rightNode);
    }

    private boolean contains(int value, Counter counter) {
        Node current = root;
        while (current != null) {
            counter.step();
            if (value == current.leftKey) {
                return true;
            }
            if (current.size == 2 && value == current.rightKey) {
                return true;
            }
            current = getChild(current, childPlace(current, value, counter));
        }
        return false;
    }

    private boolean deleteValue(Node node, int value, Counter counter) {
        if (node == null) {
            return false;
        }

        counter.step();
        if (value == node.leftKey) {
            return deleteFromNode(node, 0, counter);
        }
        if (node.size == 2 && value == node.rightKey) {
            return deleteFromNode(node, 1, counter);
        }
        if (node.isLeaf()) {
            return false;
        }

        int place = childPlace(node, value, counter);
        boolean deleted = deleteValue(getChild(node, place), value, counter);
        if (deleted && getChild(node, place).size == 0) {
            fixEmptyChild(node, place, counter);
        }
        return deleted;
    }

    private boolean deleteFromNode(Node node, int keyPlace, Counter counter) {
        if (keyPlace == 0 && node.leftCount > 1) {
            node.leftCount--;
            return true;
        }
        if (keyPlace == 1 && node.rightCount > 1) {
            node.rightCount--;
            return true;
        }

        if (node.isLeaf()) {
            removeKey(node, keyPlace, counter);
            return true;
        }

        DeletedKey replacement = deleteMax(getChild(node, keyPlace), counter);
        if (keyPlace == 0) {
            node.leftKey = replacement.key;
            node.leftCount = replacement.count;
        } else {
            node.rightKey = replacement.key;
            node.rightCount = replacement.count;
        }

        if (getChild(node, keyPlace).size == 0) {
            fixEmptyChild(node, keyPlace, counter);
        }
        return true;
    }

    private DeletedKey deleteMax(Node node, Counter counter) {
        counter.step();
        if (node.isLeaf()) {
            int place = node.size - 1;
            DeletedKey result = place == 0
                    ? new DeletedKey(node.leftKey, node.leftCount)
                    : new DeletedKey(node.rightKey, node.rightCount);
            removeKey(node, place, counter);
            return result;
        }

        int place = node.size;
        DeletedKey result = deleteMax(getChild(node, place), counter);
        if (getChild(node, place).size == 0) {
            fixEmptyChild(node, place, counter);
        }
        return result;
    }

    private void removeKey(Node node, int keyPlace, Counter counter) {
        if (node.size == 2 && keyPlace == 0) {
            node.leftKey = node.rightKey;
            node.leftCount = node.rightCount;
        }
        node.size--;
        counter.step();
    }

    private void fixEmptyChild(Node parent, int place, Counter counter) {
        Node leftBrother = place > 0 ? getChild(parent, place - 1) : null;
        Node rightBrother = place < parent.size ? getChild(parent, place + 1) : null;

        if (leftBrother != null && leftBrother.size == 2) {
            borrowFromLeft(parent, place, counter);
        } else if (rightBrother != null && rightBrother.size == 2) {
            borrowFromRight(parent, place, counter);
        } else if (leftBrother != null) {
            mergeWithLeft(parent, place, counter);
        } else {
            mergeWithRight(parent, place, counter);
        }
    }

    private void borrowFromLeft(Node parent, int place, Counter counter) {
        Node brother = getChild(parent, place - 1);
        Node child = getChild(parent, place);

        child.leftKey = keyAt(parent, place - 1);
        child.leftCount = countAt(parent, place - 1);
        child.middle = child.left;
        child.left = brother.right;
        child.size = 1;

        setKey(parent, place - 1, brother.rightKey, brother.rightCount);
        brother.right = null;
        brother.size = 1;
        counter.add(4);
    }

    private void borrowFromRight(Node parent, int place, Counter counter) {
        Node brother = getChild(parent, place + 1);
        Node child = getChild(parent, place);

        child.leftKey = keyAt(parent, place);
        child.leftCount = countAt(parent, place);
        child.middle = brother.left;
        child.size = 1;

        setKey(parent, place, brother.leftKey, brother.leftCount);
        brother.leftKey = brother.rightKey;
        brother.leftCount = brother.rightCount;
        brother.left = brother.middle;
        brother.middle = brother.right;
        brother.right = null;
        brother.size = 1;
        counter.add(4);
    }

    private void mergeWithLeft(Node parent, int place, Counter counter) {
        Node brother = getChild(parent, place - 1);
        Node child = getChild(parent, place);

        brother.rightKey = keyAt(parent, place - 1);
        brother.rightCount = countAt(parent, place - 1);
        brother.right = child.left;
        brother.size = 2;
        removeParentKey(parent, place - 1, place, counter);
    }

    private void mergeWithRight(Node parent, int place, Counter counter) {
        Node child = getChild(parent, place);
        Node brother = getChild(parent, place + 1);

        child.leftKey = keyAt(parent, place);
        child.leftCount = countAt(parent, place);
        child.rightKey = brother.leftKey;
        child.rightCount = brother.leftCount;
        child.middle = brother.left;
        child.right = brother.middle;
        child.size = 2;
        removeParentKey(parent, place, place + 1, counter);
    }

    private void removeParentKey(Node parent, int keyPlace, int childPlace, Counter counter) {
        if (parent.size == 2 && keyPlace == 0) {
            parent.leftKey = parent.rightKey;
            parent.leftCount = parent.rightCount;
        }

        if (parent.size == 1) {
            if (childPlace == 0) {
                parent.left = parent.middle;
            }
            parent.middle = null;
        } else if (childPlace == 1) {
            parent.middle = parent.right;
            parent.right = null;
        } else {
            parent.right = null;
        }

        parent.size--;
        counter.add(3);
    }

    private int childPlace(Node node, int value, Counter counter) {
        counter.step();
        if (value < node.leftKey) {
            return 0;
        }
        if (node.size == 1 || value < node.rightKey) {
            return 1;
        }
        return 2;
    }

    private Node getChild(Node node, int place) {
        if (place == 0) {
            return node.left;
        }
        if (place == 1) {
            return node.middle;
        }
        return node.right;
    }

    private int keyAt(Node node, int place) {
        return place == 0 ? node.leftKey : node.rightKey;
    }

    private int countAt(Node node, int place) {
        return place == 0 ? node.leftCount : node.rightCount;
    }

    private void setKey(Node node, int place, int key, int count) {
        if (place == 0) {
            node.leftKey = key;
            node.leftCount = count;
        } else {
            node.rightKey = key;
            node.rightCount = count;
        }
    }

    private void addSecondKey(Node node, int key, int count) {
        if (key < node.leftKey) {
            node.rightKey = node.leftKey;
            node.rightCount = node.leftCount;
            node.leftKey = key;
            node.leftCount = count;
        } else {
            node.rightKey = key;
            node.rightCount = count;
        }
        node.size = 2;
    }

    private Node newNode(int key, int count) {
        Node node = new Node();
        node.size = 1;
        node.leftKey = key;
        node.leftCount = count;
        return node;
    }
}
