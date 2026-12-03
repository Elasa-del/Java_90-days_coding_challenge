package edu.haramaya.cosc3053.day13;

import java.util.HashMap;
import java.util.Map;

public class HashMapDemo {
    public static void main(String[] args) {
        Map<String, Integer> scores = new HashMap<>();
        scores.put("S101", 95);
        scores.put("S102", 88);

        // TODO 13.1: Demonstrate O(1) key retrieval
        // HashMap computes hashCode("S101"), maps it to a bucket index, and accesses the value directly.
        Integer s101Score = scores.get("S101");
        System.out.println("S101 Score: " + s101Score);

        // TODO 13.2: Explain treeification threshold (8 bucket collisions convert linked list to Red-Black tree)
        /*
         * EXPLANATION OF TREEIFICATION (Java 8+):
         * 1. Bucket Structure: Internally, a HashMap stores entries in an array of buckets (nodes).
         *    When multiple keys produce the same bucket index (a hash collision), they are stored
         *    together in a singly linked list within that bucket.
         * 2. Worst-Case Degradation: If too many keys collide in the same bucket, lookup time
         *    degrades from O(1) to O(n) because the map must traverse the entire linked list.
         * 3. Treeification Threshold (TREEIFY_THRESHOLD = 8): When a single bucket reaches 8 nodes
         *    (and the overall map capacity is at least MIN_TREEIFY_CAPACITY = 64), Java converts
         *    that bucket's linked list into a balanced Red-Black tree (TreeNode).
         * 4. Performance Benefit: Converting to a Red-Black tree improves the worst-case lookup,
         *    insertion, and deletion time complexity for heavily collided buckets from O(n) to O(log n).
         * 5. Untreeify Threshold (UNTREEIFY_THRESHOLD = 6): If elements are removed and the bucket
         *    shrinks to 6 or fewer nodes, it converts back to a standard linked list to save memory.
         */
        System.out.println("Treeification threshold is 8 collisions (requires table capacity >= 64).");
    }
}
