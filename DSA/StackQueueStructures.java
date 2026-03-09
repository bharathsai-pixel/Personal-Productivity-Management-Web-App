import java.util.Stack;

public class StackQueueStructures {

    public static void demo() {
        System.out.println("\n--- Stacks and Queues ---");

        ArrayStack st = new ArrayStack(10);
        st.push(10); st.push(20); st.push(30);
        System.out.println("Stack pop: " + st.pop());

        String infix = "(3+4)*(5-2)";
        String postfix = infixToPostfix(infix);
        int val = evalPostfix(postfix);
        System.out.println("Infix: " + infix);
        System.out.println("Postfix: " + postfix);
        System.out.println("Postfix Evaluation: " + val);
        System.out.println("Balanced Symbols for '{[()]}': " + isBalanced("{[()]}") );

        ArrayQueue q = new ArrayQueue(5);
        q.enqueue(1); q.enqueue(2); q.enqueue(3);
        System.out.println("Queue dequeue: " + q.dequeue());

        CircularQueue cq = new CircularQueue(5);
        cq.enqueue(11); cq.enqueue(22); cq.enqueue(33);
        System.out.println("CircularQueue dequeue: " + cq.dequeue());

        DequeArray dq = new DequeArray(6);
        dq.addFront(100); dq.addRear(200); dq.addFront(50);
        System.out.println("Deque removeRear: " + dq.removeRear());

        LinkedStack ls = new LinkedStack();
        ls.push(9); ls.push(8);
        System.out.println("LinkedStack pop: " + ls.pop());

        LinkedQueue lq = new LinkedQueue();
        lq.enqueue(7); lq.enqueue(6);
        System.out.println("LinkedQueue dequeue: " + lq.dequeue());
    }

    static class ArrayStack {
        int[] a;
        int top = -1;
        ArrayStack(int cap) { a = new int[cap]; }
        void push(int x) { if (top == a.length - 1) throw new RuntimeException("Overflow"); a[++top] = x; }
        int pop() { if (top == -1) throw new RuntimeException("Underflow"); return a[top--]; }
    }

    static class ArrayQueue {
        int[] a;
        int front = 0, rear = -1, size = 0;
        ArrayQueue(int cap) { a = new int[cap]; }
        void enqueue(int x) { if (size == a.length) throw new RuntimeException("Full"); a[++rear] = x; size++; }
        int dequeue() { if (size == 0) throw new RuntimeException("Empty"); int v = a[front++]; size--; return v; }
    }

    static class CircularQueue {
        int[] a;
        int front = 0, rear = -1, size = 0;
        CircularQueue(int cap) { a = new int[cap]; }
        void enqueue(int x) {
            if (size == a.length) throw new RuntimeException("Full");
            rear = (rear + 1) % a.length;
            a[rear] = x;
            size++;
        }
        int dequeue() {
            if (size == 0) throw new RuntimeException("Empty");
            int v = a[front];
            front = (front + 1) % a.length;
            size--;
            return v;
        }
    }

    static class DequeArray {
        int[] a;
        int front = -1, rear = -1, size = 0;
        DequeArray(int cap) { a = new int[cap]; }

        void addFront(int x) {
            if (size == a.length) throw new RuntimeException("Full");
            if (size == 0) front = rear = 0;
            else front = (front - 1 + a.length) % a.length;
            a[front] = x;
            size++;
        }

        void addRear(int x) {
            if (size == a.length) throw new RuntimeException("Full");
            if (size == 0) front = rear = 0;
            else rear = (rear + 1) % a.length;
            a[rear] = x;
            size++;
        }

        int removeFront() {
            if (size == 0) throw new RuntimeException("Empty");
            int v = a[front];
            if (size == 1) front = rear = -1;
            else front = (front + 1) % a.length;
            size--;
            return v;
        }

        int removeRear() {
            if (size == 0) throw new RuntimeException("Empty");
            int v = a[rear];
            if (size == 1) front = rear = -1;
            else rear = (rear - 1 + a.length) % a.length;
            size--;
            return v;
        }
    }

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    static class LinkedStack {
        Node head;
        void push(int x) { Node n = new Node(x); n.next = head; head = n; }
        int pop() {
            if (head == null) throw new RuntimeException("Underflow");
            int v = head.val;
            head = head.next;
            return v;
        }
    }

    static class LinkedQueue {
        Node front, rear;
        void enqueue(int x) {
            Node n = new Node(x);
            if (rear == null) front = rear = n;
            else { rear.next = n; rear = n; }
        }
        int dequeue() {
            if (front == null) throw new RuntimeException("Empty");
            int v = front.val;
            front = front.next;
            if (front == null) rear = null;
            return v;
        }
    }

    public static boolean isBalanced(String s) {
        Stack<Character> st = new Stack<>();
        for (char ch : s.toCharArray()) {
            if (ch == '(' || ch == '{' || ch == '[') st.push(ch);
            else if (ch == ')' || ch == '}' || ch == ']') {
                if (st.isEmpty()) return false;
                char t = st.pop();
                if ((ch == ')' && t != '(') || (ch == '}' && t != '{') || (ch == ']' && t != '[')) return false;
            }
        }
        return st.isEmpty();
    }

    public static String infixToPostfix(String exp) {
        StringBuilder out = new StringBuilder();
        Stack<Character> st = new Stack<>();

        for (char ch : exp.toCharArray()) {
            if (Character.isDigit(ch)) out.append(ch);
            else if (ch == '(') st.push(ch);
            else if (ch == ')') {
                while (!st.isEmpty() && st.peek() != '(') out.append(st.pop());
                if (!st.isEmpty()) st.pop();
            } else if (isOp(ch)) {
                while (!st.isEmpty() && prec(st.peek()) >= prec(ch)) out.append(st.pop());
                st.push(ch);
            }
        }
        while (!st.isEmpty()) out.append(st.pop());
        return out.toString();
    }

    public static int evalPostfix(String p) {
        Stack<Integer> st = new Stack<>();
        for (char ch : p.toCharArray()) {
            if (Character.isDigit(ch)) st.push(ch - '0');
            else {
                int b = st.pop(), a = st.pop();
                switch (ch) {
                    case '+': st.push(a + b); break;
                    case '-': st.push(a - b); break;
                    case '*': st.push(a * b); break;
                    case '/': st.push(a / b); break;
                    default: throw new IllegalArgumentException("Invalid op: " + ch);
                }
            }
        }
        return st.pop();
    }

    private static boolean isOp(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    private static int prec(char c) {
        if (c == '+' || c == '-') return 1;
        if (c == '*' || c == '/') return 2;
        return 0;
    }
}
