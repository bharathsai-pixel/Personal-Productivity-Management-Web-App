import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class HashingStructures {

    public static void demo() {
        System.out.println("\n--- Hashing ---");

        ChainingHashTable chain = new ChainingHashTable(5);
        chain.put(10, "A");
        chain.put(15, "B");
        chain.put(20, "C");
        System.out.println("Separate Chaining get(15): " + chain.get(15));

        OpenAddressHashTable open = new OpenAddressHashTable(7);
        open.put(21, "X");
        open.put(28, "Y");
        open.put(35, "Z");
        System.out.println("Open Addressing get(28): " + open.get(28));
        open.rehash();
        System.out.println("After rehash get(35): " + open.get(35));

        ExtendibleHash ex = new ExtendibleHash();
        ex.insert(5, "Five");
        ex.insert(9, "Nine");
        ex.insert(13, "Thirteen");
        ex.insert(1, "One");
        System.out.println("ExtendibleHash get(13): " + ex.get(13));
        System.out.println("Extendible Hash structure:\n" + ex);
    }

    static class Entry {
        int key;
        String val;
        Entry(int k, String v) { key = k; val = v; }
    }

    static class ChainingHashTable {
        private final List<List<Entry>> table;

        ChainingHashTable(int size) {
            table = new ArrayList<>();
            for (int i = 0; i < size; i++) table.add(new LinkedList<>());
        }

        private int hash(int key) { return Math.abs(key) % table.size(); }

        void put(int key, String val) {
            List<Entry> bucket = table.get(hash(key));
            for (Entry e : bucket) {
                if (e.key == key) { e.val = val; return; }
            }
            bucket.add(new Entry(key, val));
        }

        String get(int key) {
            for (Entry e : table.get(hash(key))) if (e.key == key) return e.val;
            return null;
        }
    }

    static class OpenAddressHashTable {
        private Entry[] table;
        private int size;

        OpenAddressHashTable(int cap) {
            table = new Entry[cap];
            size = 0;
        }

        private int hash(int key) { return Math.abs(key) % table.length; }

        void put(int key, String val) {
            if ((double) size / table.length > 0.7) rehash();
            int i = hash(key);
            while (table[i] != null && table[i].key != key) i = (i + 1) % table.length;
            if (table[i] == null) size++;
            table[i] = new Entry(key, val);
        }

        String get(int key) {
            int i = hash(key), start = i;
            while (table[i] != null) {
                if (table[i].key == key) return table[i].val;
                i = (i + 1) % table.length;
                if (i == start) break;
            }
            return null;
        }

        void rehash() {
            Entry[] old = table;
            table = new Entry[old.length * 2 + 1];
            size = 0;
            for (Entry e : old) {
                if (e != null) put(e.key, e.val);
            }
        }
    }

    static class ExtendibleHash {
        private int globalDepth = 1;
        private Bucket[] dir = {new Bucket(1), new Bucket(1)};

        static class Bucket {
            int localDepth;
            List<Entry> entries = new ArrayList<>();
            Bucket(int d) { localDepth = d; }
        }

        private int index(int key) {
            int mask = (1 << globalDepth) - 1;
            return key & mask;
        }

        void insert(int key, String val) {
            while (true) {
                int idx = index(key);
                Bucket b = dir[idx];
                for (Entry e : b.entries) {
                    if (e.key == key) { e.val = val; return; }
                }
                if (b.entries.size() < 2) {
                    b.entries.add(new Entry(key, val));
                    return;
                }
                splitBucket(idx);
            }
        }

        String get(int key) {
            Bucket b = dir[index(key)];
            for (Entry e : b.entries) if (e.key == key) return e.val;
            return null;
        }

        private void splitBucket(int idx) {
            Bucket old = dir[idx];
            if (old.localDepth == globalDepth) {
                Bucket[] newDir = new Bucket[dir.length * 2];
                for (int i = 0; i < dir.length; i++) {
                    newDir[i] = dir[i];
                    newDir[i + dir.length] = dir[i];
                }
                dir = newDir;
                globalDepth++;
            }

            Bucket b0 = new Bucket(old.localDepth + 1);
            Bucket b1 = new Bucket(old.localDepth + 1);

            for (int i = 0; i < dir.length; i++) {
                if (dir[i] == old) {
                    if (((i >> old.localDepth) & 1) == 0) dir[i] = b0;
                    else dir[i] = b1;
                }
            }

            for (Entry e : old.entries) {
                Bucket target = dir[index(e.key)];
                target.entries.add(e);
            }
        }

        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("GlobalDepth=").append(globalDepth).append("\n");
            for (int i = 0; i < dir.length; i++) {
                sb.append(i).append(": [");
                Bucket b = dir[i];
                for (int j = 0; j < b.entries.size(); j++) {
                    Entry e = b.entries.get(j);
                    sb.append(e.key).append("->").append(e.val);
                    if (j + 1 < b.entries.size()) sb.append(", ");
                }
                sb.append("] ld=").append(b.localDepth).append("\n");
            }
            return sb.toString();
        }
    }
}
