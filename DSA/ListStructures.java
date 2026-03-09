public class ListStructures {

    public static void demo() {
        System.out.println("\n--- List ADT + Linked List Implementations ---");

        SinglyLinkedList<Integer> s = new SinglyLinkedList<>();
        s.addLast(10); s.addLast(20); s.addLast(30);
        s.remove(20);
        System.out.println("Singly Linked List: " + s);

        DoublyLinkedList<Integer> d = new DoublyLinkedList<>();
        d.addLast(1); d.addLast(2); d.addFirst(0);
        d.remove(1);
        System.out.println("Doubly Linked List: " + d);

        CircularSinglyLinkedList<Integer> c = new CircularSinglyLinkedList<>();
        c.add(5); c.add(6); c.add(7);
        c.remove(6);
        System.out.println("Circular Singly Linked List: " + c);

        Polynomial p1 = new Polynomial();
        p1.addTerm(3, 2); p1.addTerm(2, 1); p1.addTerm(1, 0);

        Polynomial p2 = new Polynomial();
        p2.addTerm(1, 2); p2.addTerm(4, 1); p2.addTerm(4, 0);

        Polynomial sum = p1.add(p2);
        System.out.println("Polynomial p1: " + p1);
        System.out.println("Polynomial p2: " + p2);
        System.out.println("p1 + p2: " + sum);
        System.out.println("p1(2) = " + p1.evaluate(2));
    }

    static class SinglyLinkedList<T> {
        private Node<T> head;

        static class Node<T> {
            T val;
            Node<T> next;
            Node(T v) { val = v; }
        }

        void addLast(T v) {
            Node<T> n = new Node<>(v);
            if (head == null) { head = n; return; }
            Node<T> cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = n;
        }

        boolean remove(T v) {
            if (head == null) return false;
            if (head.val.equals(v)) { head = head.next; return true; }
            Node<T> cur = head;
            while (cur.next != null && !cur.next.val.equals(v)) cur = cur.next;
            if (cur.next == null) return false;
            cur.next = cur.next.next;
            return true;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            Node<T> cur = head;
            while (cur != null) {
                sb.append(cur.val);
                if (cur.next != null) sb.append(" -> ");
                cur = cur.next;
            }
            return sb.append("]").toString();
        }
    }

    static class DoublyLinkedList<T> {
        private Node<T> head, tail;

        static class Node<T> {
            T val;
            Node<T> prev, next;
            Node(T v) { val = v; }
        }

        void addFirst(T v) {
            Node<T> n = new Node<>(v);
            if (head == null) head = tail = n;
            else {
                n.next = head;
                head.prev = n;
                head = n;
            }
        }

        void addLast(T v) {
            Node<T> n = new Node<>(v);
            if (tail == null) head = tail = n;
            else {
                tail.next = n;
                n.prev = tail;
                tail = n;
            }
        }

        boolean remove(T v) {
            Node<T> cur = head;
            while (cur != null && !cur.val.equals(v)) cur = cur.next;
            if (cur == null) return false;

            if (cur.prev != null) cur.prev.next = cur.next;
            else head = cur.next;

            if (cur.next != null) cur.next.prev = cur.prev;
            else tail = cur.prev;

            return true;
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            Node<T> cur = head;
            while (cur != null) {
                sb.append(cur.val);
                if (cur.next != null) sb.append(" <-> ");
                cur = cur.next;
            }
            return sb.append("]").toString();
        }
    }

    static class CircularSinglyLinkedList<T> {
        private Node<T> tail;

        static class Node<T> {
            T val;
            Node<T> next;
            Node(T v) { val = v; }
        }

        void add(T v) {
            Node<T> n = new Node<>(v);
            if (tail == null) {
                tail = n;
                tail.next = tail;
            } else {
                n.next = tail.next;
                tail.next = n;
                tail = n;
            }
        }

        boolean remove(T v) {
            if (tail == null) return false;
            Node<T> prev = tail, cur = tail.next;
            do {
                if (cur.val.equals(v)) {
                    if (cur == tail && cur == tail.next) tail = null;
                    else {
                        prev.next = cur.next;
                        if (cur == tail) tail = prev;
                    }
                    return true;
                }
                prev = cur;
                cur = cur.next;
            } while (cur != tail.next);
            return false;
        }

        public String toString() {
            if (tail == null) return "[]";
            StringBuilder sb = new StringBuilder("[");
            Node<T> cur = tail.next;
            do {
                sb.append(cur.val);
                cur = cur.next;
                if (cur != tail.next) sb.append(" -> ");
            } while (cur != tail.next);
            return sb.append("] (circular)").toString();
        }
    }

    static class Polynomial {
        private Term head;

        static class Term {
            int coeff, exp;
            Term next;
            Term(int c, int e) { coeff = c; exp = e; }
        }

        void addTerm(int coeff, int exp) {
            if (coeff == 0) return;
            Term n = new Term(coeff, exp);
            if (head == null || exp > head.exp) {
                n.next = head;
                head = n;
                return;
            }
            Term cur = head;
            while (cur.next != null && cur.next.exp >= exp) cur = cur.next;
            if (cur.exp == exp) {
                cur.coeff += coeff;
            } else if (cur.next != null && cur.next.exp == exp) {
                cur.next.coeff += coeff;
            } else {
                n.next = cur.next;
                cur.next = n;
            }
        }

        Polynomial add(Polynomial other) {
            Polynomial res = new Polynomial();
            Term a = this.head, b = other.head;
            while (a != null || b != null) {
                if (b == null || (a != null && a.exp > b.exp)) {
                    res.addTerm(a.coeff, a.exp); a = a.next;
                } else if (a == null || b.exp > a.exp) {
                    res.addTerm(b.coeff, b.exp); b = b.next;
                } else {
                    res.addTerm(a.coeff + b.coeff, a.exp);
                    a = a.next; b = b.next;
                }
            }
            return res;
        }

        int evaluate(int x) {
            int sum = 0;
            Term cur = head;
            while (cur != null) {
                sum += cur.coeff * pow(x, cur.exp);
                cur = cur.next;
            }
            return sum;
        }

        private int pow(int x, int e) {
            int res = 1;
            for (int i = 0; i < e; i++) res *= x;
            return res;
        }

        public String toString() {
            if (head == null) return "0";
            StringBuilder sb = new StringBuilder();
            Term cur = head;
            while (cur != null) {
                if (sb.length() > 0 && cur.coeff >= 0) sb.append("+");
                sb.append(cur.coeff);
                if (cur.exp > 0) sb.append("x^").append(cur.exp);
                cur = cur.next;
            }
            return sb.toString();
        }
    }
}
