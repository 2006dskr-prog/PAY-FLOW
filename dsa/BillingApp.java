// Advanced Billing Software - Complete DSA Integration (Indian Currency)
// WITH SALES ANALYTICS, REPORTS, CHARTS & PARKED BILLS FEATURE
// Save as: BillingApp.java
// Compile: javac BillingApp.java
// Run: java BillingApp

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import java.text.*;
import java.time.*;
import java.time.format.*;
import java.io.*;
import javax.swing.filechooser.*;

// ============================================================
//  DATA CLASS: Parked Bill (for storage)
// ============================================================
class ParkedBill {
    String parkId;
    String customerName;
    String customerPhone;
    String paymentMethod;
    List<BillItem> items;
    LocalDateTime parkedAt;

    public ParkedBill(String id, String name, String phone, String method, List<BillItem> billItems) {
        this.parkId = id;
        this.customerName = name;
        this.customerPhone = phone;
        this.paymentMethod = method;
        this.items = new ArrayList<>(billItems);
        this.parkedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        double total = items.stream().mapToDouble(BillItem::getLineTotal).sum() * 1.18;
        return String.format("ID: %s | %s | Rs.%.2f | %s", parkId, customerName, total,
                parkedAt.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }
}

// ============================================================
//  DSA LAYER 1: NODE for Doubly Linked List
// ============================================================
class DNode<T> {
    T data;
    DNode<T> prev, next;
    DNode(T data) { this.data = data; }
}

// ============================================================
//  DSA LAYER 2: Doubly Linked List - Transaction History
// ============================================================
class TransactionHistory<T> {
    private DNode<T> head, tail;
    private int size;

    public void addFirst(T data) {
        DNode<T> node = new DNode<>(data);
        if (head == null) { head = tail = node; }
        else { node.next = head; head.prev = node; head = node; }
        size++;
    }

    public void addLast(T data) {
        DNode<T> node = new DNode<>(data);
        if (tail == null) { head = tail = node; }
        else { tail.next = node; node.prev = tail; tail = node; }
        size++;
    }

    public T removeFirst() {
        if (head == null) return null;
        T data = head.data;
        head = head.next;
        if (head != null) head.prev = null;
        else tail = null;
        size--;
        return data;
    }

    public List<T> toList() {
        List<T> list = new ArrayList<>();
        DNode<T> cur = head;
        while (cur != null) { list.add(cur.data); cur = cur.next; }
        return list;
    }

    public List<T> toReversedList() {
        List<T> list = new ArrayList<>();
        DNode<T> cur = tail;
        while (cur != null) { list.add(cur.data); cur = cur.prev; }
        return list;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
}

// ============================================================
//  DSA LAYER 3: Stack ADT - Undo/Redo Operations
// ============================================================
class UndoStack<T> {
    private Object[] data;
    private int top = -1;
    private static final int MAX = 50;

    public UndoStack() { data = new Object[MAX]; }

    public void push(T item) {
        if (top < MAX - 1) data[++top] = item;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (isEmpty()) return null;
        return (T) data[top--];
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (isEmpty()) return null;
        return (T) data[top];
    }

    public boolean isEmpty() { return top == -1; }
    public int size() { return top + 1; }
}

// ============================================================
//  DSA LAYER 4: Circular Queue - Recent Transactions
// ============================================================
class CircularQueue<T> {
    private Object[] data;
    private int front, rear, size, capacity;

    public CircularQueue(int capacity) {
        this.capacity = capacity;
        data = new Object[capacity];
        front = rear = 0; size = 0;
    }

    public void enqueue(T item) {
        if (size == capacity) dequeue();
        data[rear] = item;
        rear = (rear + 1) % capacity;
        size++;
    }

    @SuppressWarnings("unchecked")
    public T dequeue() {
        if (isEmpty()) return null;
        T item = (T) data[front];
        front = (front + 1) % capacity;
        size--;
        return item;
    }

    @SuppressWarnings("unchecked")
    public List<T> toList() {
        List<T> list = new ArrayList<>();
        for (int i = 0; i < size; i++)
            list.add((T) data[(front + i) % capacity]);
        return list;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}

// ============================================================
//  DSA LAYER 5: Min-Heap - Low Stock Priority Alerts
// ============================================================
class MinHeap<T extends Comparable<T>> {
    private List<T> heap = new ArrayList<>();

    public void insert(T item) {
        heap.add(item);
        heapifyUp(heap.size() - 1);
    }

    public T extractMin() {
        if (heap.isEmpty()) return null;
        T min = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) { heap.set(0, last); heapifyDown(0); }
        return min;
    }

    public T peek() { return heap.isEmpty() ? null : heap.get(0); }
    public int size() { return heap.size(); }
    public boolean isEmpty() { return heap.isEmpty(); }
    public List<T> getAll() { return new ArrayList<>(heap); }

    private void heapifyUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap.get(i).compareTo(heap.get(parent)) < 0) {
                Collections.swap(heap, i, parent);
                i = parent;
            } else break;
        }
    }

    private void heapifyDown(int i) {
        int n = heap.size();
        while (true) {
            int smallest = i, left = 2*i+1, right = 2*i+2;
            if (left < n && heap.get(left).compareTo(heap.get(smallest)) < 0) smallest = left;
            if (right < n && heap.get(right).compareTo(heap.get(smallest)) < 0) smallest = right;
            if (smallest != i) { Collections.swap(heap, i, smallest); i = smallest; }
            else break;
        }
    }
}

// ============================================================
//  DSA LAYER 6: Priority Queue - Order Processing
// ============================================================
class OrderPriority implements Comparable<OrderPriority> {
    String orderId, description;
    int priority;
    double amount;
    LocalDateTime timestamp;

    public OrderPriority(String id, String desc, int priority, double amount) {
        this.orderId = id; this.description = desc;
        this.priority = priority; this.amount = amount;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public int compareTo(OrderPriority other) { return Integer.compare(this.priority, other.priority); }

    public String getPriorityLabel() {
        return priority == 1 ? "HIGH" : priority == 2 ? "MEDIUM" : "LOW";
    }
}

// ============================================================
//  DSA LAYER 7: Product ADT
// ============================================================
class Product implements Comparable<Product> {
    String id, name, category;
    double price, cost;
    int quantity;
    int lowStockThreshold;

    public Product(String id, String name, String category, double price, double cost, int qty, int threshold) {
        this.id = id; this.name = name; this.category = category;
        this.price = price; this.cost = cost;
        this.quantity = qty; this.lowStockThreshold = threshold;
    }

    public boolean isLowStock() { return quantity <= lowStockThreshold; }
    public double getMargin() { return ((price - cost) / price) * 100; }

    @Override
    public int compareTo(Product other) { return this.name.compareTo(other.name); }

    @Override
    public String toString() {
        return String.format("[%s] %s - Rs.%.2f (Qty:%d)", id, name, price, quantity);
    }
}

// ============================================================
//  DSA LAYER 8: Hash Table with Chaining - Product Catalog
// ============================================================
class ProductHashTable {
    private static final int BUCKETS = 64;
    private LinkedList<Product>[] table;
    private int size;

    @SuppressWarnings("unchecked")
    public ProductHashTable() {
        table = new LinkedList[BUCKETS];
        for (int i = 0; i < BUCKETS; i++) table[i] = new LinkedList<>();
    }

    private int hash(String key) {
        int h = 0;
        for (char c : key.toCharArray()) h = (h * 31 + c) % BUCKETS;
        return Math.abs(h);
    }

    public void put(Product p) {
        int idx = hash(p.id);
        for (Product existing : table[idx]) {
            if (existing.id.equals(p.id)) { table[idx].remove(existing); size--; break; }
        }
        table[idx].add(p);
        size++;
    }

    public Product get(String id) {
        int idx = hash(id);
        for (Product p : table[idx]) if (p.id.equals(id)) return p;
        return null;
    }

    public boolean remove(String id) {
        int idx = hash(id);
        Iterator<Product> it = table[idx].iterator();
        while (it.hasNext()) {
            if (it.next().id.equals(id)) { it.remove(); size--; return true; }
        }
        return false;
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        for (LinkedList<Product> bucket : table) list.addAll(bucket);
        return list;
    }

    public int size() { return size; }
    public double loadFactor() { return (double) size / BUCKETS; }
}

// ============================================================
//  DSA LAYER 9: Sorting Algorithms Suite
// ============================================================
class SortingEngine {

    public static void mergeSort(List<Product> list, Comparator<Product> cmp, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(list, cmp, left, mid);
        mergeSort(list, cmp, mid + 1, right);
        merge(list, cmp, left, mid, right);
    }

    private static void merge(List<Product> list, Comparator<Product> cmp, int l, int m, int r) {
        List<Product> temp = new ArrayList<>(list.subList(l, r + 1));
        int i = 0, j = m - l + 1, k = l;
        while (i <= m - l && j <= r - l) {
            if (cmp.compare(temp.get(i), temp.get(j)) <= 0) list.set(k++, temp.get(i++));
            else list.set(k++, temp.get(j++));
        }
        while (i <= m - l) list.set(k++, temp.get(i++));
        while (j <= r - l) list.set(k++, temp.get(j++));
    }

    public static void quickSort(List<Product> list, Comparator<Product> cmp, int low, int high) {
        if (low >= high) return;
        int pivot = partition(list, cmp, low, high);
        quickSort(list, cmp, low, pivot - 1);
        quickSort(list, cmp, pivot + 1, high);
    }

    private static int partition(List<Product> list, Comparator<Product> cmp, int low, int high) {
        Product pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (cmp.compare(list.get(j), pivot) <= 0) {
                i++;
                Collections.swap(list, i, j);
            }
        }
        Collections.swap(list, i + 1, high);
        return i + 1;
    }

    public static int binarySearch(List<Product> list, String targetName) {
        int low = 0, high = list.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            int cmp = list.get(mid).name.compareToIgnoreCase(targetName);
            if (cmp == 0) return mid;
            else if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }

    public static List<Product> linearSearch(List<Product> list, String query) {
        List<Product> results = new ArrayList<>();
        String q = query.toLowerCase();
        for (Product p : list) {
            if (p.name.toLowerCase().contains(q) || p.id.toLowerCase().contains(q)
                    || p.category.toLowerCase().contains(q))
                results.add(p);
        }
        return results;
    }
}

// ============================================================
//  DSA LAYER 10: Bill/Invoice ADT
// ============================================================
class BillItem {
    String productId, productName;
    double unitPrice;
    int qty;
    double discount;

    public BillItem(String id, String name, double price, int qty, double discount) {
        this.productId = id; this.productName = name;
        this.unitPrice = price; this.qty = qty; this.discount = discount;
    }

    public double getLineTotal() { return unitPrice * qty * (1 - discount / 100); }
}

class Invoice {
    String invoiceId, customerName, customerPhone;
    List<BillItem> items;
    double tax, subtotal, total;
    LocalDateTime createdAt;
    String paymentMethod;
    double cashReceived, changeReturned;

    public Invoice(String id, String customer, String phone) {
        this.invoiceId = id; this.customerName = customer; this.customerPhone = phone;
        this.items = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.cashReceived = 0;
        this.changeReturned = 0;
    }

    public void calculate(double taxRate) {
        subtotal = items.stream().mapToDouble(BillItem::getLineTotal).sum();
        tax = subtotal * taxRate / 100;
        total = subtotal + tax;
    }

    @Override
    public String toString() {
        return String.format("INV-%s | %s | Rs.%.2f | %s",
                invoiceId, customerName, total,
                createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }
}

// ============================================================
//  CUSTOM CHART PANELS (unchanged from previous)
// ============================================================
class SalesChartPanel extends JPanel {
    private Map<LocalDate, Double> salesByDate;
    private Color chartColor = new Color(64, 156, 255);

    public SalesChartPanel(Map<LocalDate, Double> data) {
        this.salesByDate = data;
        setPreferredSize(new Dimension(0, 240));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (salesByDate.isEmpty()) {
            g2.setColor(new Color(120, 135, 165));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.drawString("No data to display", getWidth() / 2 - 60, getHeight() / 2);
            return;
        }

        int margin = 40;
        int chartWidth = getWidth() - 2 * margin;
        int chartHeight = getHeight() - 2 * margin;

        g2.setColor(new Color(18, 24, 42));
        g2.fillRect(margin, margin, chartWidth, chartHeight);
        g2.setColor(new Color(30, 40, 65));
        g2.drawRect(margin, margin, chartWidth, chartHeight);

        List<LocalDate> dates = new ArrayList<>(salesByDate.keySet());
        Collections.sort(dates);

        if (dates.isEmpty()) return;

        double maxSales = salesByDate.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);
        int points = dates.size();

        g2.setColor(new Color(40, 50, 80));
        for (int i = 0; i <= 5; i++) {
            int y = margin + (chartHeight * i) / 5;
            g2.drawLine(margin, y, margin + chartWidth, y);
        }

        g2.setColor(new Color(100, 120, 160));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(margin, margin + chartHeight, margin + chartWidth, margin + chartHeight);
        g2.drawLine(margin, margin, margin, margin + chartHeight);

        g2.setColor(chartColor);
        g2.setStroke(new BasicStroke(2));
        for (int i = 0; i < points - 1; i++) {
            int x1 = margin + (i * chartWidth) / (points - 1);
            int y1 = margin + chartHeight - (int) ((salesByDate.get(dates.get(i)) / maxSales) * chartHeight);
            int x2 = margin + ((i + 1) * chartWidth) / (points - 1);
            int y2 = margin + chartHeight - (int) ((salesByDate.get(dates.get(i + 1)) / maxSales) * chartHeight);
            g2.drawLine(x1, y1, x2, y2);
        }

        g2.fillOval(margin - 3, margin + chartHeight - 3, 6, 6);
        for (int i = 0; i < points; i++) {
            int x = margin + (i * chartWidth) / (points - 1);
            int y = margin + chartHeight - (int) ((salesByDate.get(dates.get(i)) / maxSales) * chartHeight);
            g2.fillOval(x - 3, y - 3, 6, 6);
        }

        g2.setColor(new Color(230, 236, 255));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int i = 0; i < Math.min(5, points); i++) {
            int idx = (i * (points - 1)) / 4;
            int x = margin + (idx * chartWidth) / (points - 1);
            g2.drawString(dates.get(idx).format(DateTimeFormatter.ofPattern("dd-MMM")), x - 15, margin + chartHeight + 20);
        }

        for (int i = 0; i <= 5; i++) {
            int y = margin + (chartHeight * i) / 5;
            double val = maxSales * (5 - i) / 5;
            g2.drawString(String.format("Rs.%.0f", val), 5, y + 5);
        }
    }
}

class PieChartPanel extends JPanel {
    private Map<String, Integer> paymentCounts;

    public PieChartPanel(Map<String, Integer> data) {
        this.paymentCounts = data;
        setPreferredSize(new Dimension(0, 240));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (paymentCounts.isEmpty() || paymentCounts.values().stream().mapToInt(Integer::intValue).sum() == 0) {
            g2.setColor(new Color(120, 135, 165));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.drawString("No data to display", getWidth() / 2 - 60, getHeight() / 2);
            return;
        }

        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int radius = Math.min(getWidth(), getHeight()) / 3;

        Color[] colors = {
            new Color(64, 156, 255),
            new Color(39, 211, 136),
            new Color(255, 149, 0),
            new Color(255, 69, 90)
        };

        int totalCount = paymentCounts.values().stream().mapToInt(Integer::intValue).sum();
        double startAngle = 0;
        int colorIdx = 0;

        for (Map.Entry<String, Integer> entry : paymentCounts.entrySet()) {
            double percentage = (double) entry.getValue() / totalCount;
            double arcAngle = percentage * 360;

            g2.setColor(colors[colorIdx % colors.length]);
            g2.fillArc(centerX - radius, centerY - radius, 2 * radius, 2 * radius,
                    (int) startAngle, (int) arcAngle);

            double labelAngle = Math.toRadians(startAngle + arcAngle / 2);
            int labelX = centerX + (int) (radius * 0.7 * Math.cos(labelAngle));
            int labelY = centerY + (int) (radius * 0.7 * Math.sin(labelAngle));
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            String label = String.format("%s\n%.0f%%", entry.getKey(), percentage * 100);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, labelX - fm.stringWidth(entry.getKey()) / 2, labelY);

            startAngle += arcAngle;
            colorIdx++;
        }
    }
}

class BarChartPanel extends JPanel {
    private Map<String, Double> categoryRevenue;

    public BarChartPanel(Map<String, Double> data) {
        this.categoryRevenue = data;
        setPreferredSize(new Dimension(0, 240));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (categoryRevenue.isEmpty()) {
            g2.setColor(new Color(120, 135, 165));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g2.drawString("No data to display", getWidth() / 2 - 60, getHeight() / 2);
            return;
        }

        int margin = 40;
        int chartWidth = getWidth() - 2 * margin;
        int chartHeight = getHeight() - 2 * margin;

        g2.setColor(new Color(18, 24, 42));
        g2.fillRect(margin, margin, chartWidth, chartHeight);
        g2.setColor(new Color(30, 40, 65));
        g2.drawRect(margin, margin, chartWidth, chartHeight);

        List<String> categories = new ArrayList<>(categoryRevenue.keySet());
        double maxRevenue = categoryRevenue.values().stream().mapToDouble(Double::doubleValue).max().orElse(1);

        int barCount = categories.size();
        int barWidth = chartWidth / (barCount * 2);

        Color[] colors = { new Color(39, 211, 136), new Color(64, 156, 255), new Color(151, 95, 255), new Color(255, 149, 0) };

        g2.setColor(new Color(100, 120, 160));
        g2.setStroke(new BasicStroke(1));
        for (int i = 0; i <= 5; i++) {
            int y = margin + chartHeight - (chartHeight * i) / 5;
            g2.drawLine(margin, y, margin + chartWidth, y);
        }

        g2.setColor(new Color(100, 120, 160));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(margin, margin + chartHeight, margin + chartWidth, margin + chartHeight);
        g2.drawLine(margin, margin, margin, margin + chartHeight);

        for (int i = 0; i < barCount; i++) {
            String category = categories.get(i);
            double revenue = categoryRevenue.get(category);
            int barHeight = (int) ((revenue / maxRevenue) * chartHeight);

            int x = margin + (i * chartWidth) / barCount + (chartWidth / (barCount * 2)) / 2;
            int y = margin + chartHeight - barHeight;

            g2.setColor(colors[i % colors.length]);
            g2.fillRect(x - barWidth / 2, y, barWidth, barHeight);

            g2.setColor(new Color(230, 236, 255));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 9));
            g2.drawString(category, x - 20, margin + chartHeight + 15);

            g2.setColor(colors[i % colors.length]);
            g2.drawString(String.format("Rs.%.0f", revenue), x - 15, y - 5);
        }

        g2.setColor(new Color(230, 236, 255));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        for (int i = 0; i <= 5; i++) {
            int y = margin + chartHeight - (chartHeight * i) / 5;
            double val = maxRevenue * i / 5;
            g2.drawString(String.format("Rs.%.0f", val), 5, y + 5);
        }
    }
}

// ============================================================
//  MAIN APPLICATION - Java Swing UI
// ============================================================
public class BillingApp extends JFrame {

    // ---- Color Palette ----
    static final Color BG_DARK       = new Color(10, 14, 26);
    static final Color BG_CARD       = new Color(18, 24, 42);
    static final Color BG_SIDEBAR    = new Color(14, 19, 34);
    static final Color ACCENT_BLUE   = new Color(64, 156, 255);
    static final Color ACCENT_GREEN  = new Color(39, 211, 136);
    static final Color ACCENT_ORANGE = new Color(255, 149, 0);
    static final Color ACCENT_RED    = new Color(255, 69, 90);
    static final Color ACCENT_PURPLE = new Color(151, 95, 255);
    static final Color TEXT_PRIMARY  = new Color(230, 236, 255);
    static final Color TEXT_SECONDARY= new Color(120, 135, 165);
    static final Color BORDER_COLOR  = new Color(30, 40, 65);
    static final Color INPUT_BG      = new Color(22, 30, 52);

    // ---- DSA Data Structures ----
    private final ProductHashTable productCatalog = new ProductHashTable();
    private final TransactionHistory<Invoice> txHistory = new TransactionHistory<>();
    private final CircularQueue<Invoice> recentBills = new CircularQueue<>(10);
    private final UndoStack<List<BillItem>> billUndoStack = new UndoStack<>();
    private final PriorityQueue<OrderPriority> orderQueue = new PriorityQueue<>();
    private final MinHeap<String> lowStockAlerts = new MinHeap<>();
    private final HashMap<String, Invoice> invoiceMap = new HashMap<>();
    
    // ===== NEW: HashMap for Parked Bills (key=parkId, value=ParkedBill) =====
    private final HashMap<String, ParkedBill> parkedBillsMap = new HashMap<>();
    private int parkCounter = 1;

    // ---- UI State ----
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private String currentUser = "";
    private List<BillItem> currentBillItems = new ArrayList<>();
    private int invoiceCounter = 1001;

    // ---- Table Models ----
    private DefaultTableModel inventoryTableModel;
    private DefaultTableModel billTableModel;
    private DefaultTableModel txTableModel;

    // ---- Dashboard Labels ----
    private JLabel lblTotalRevenue, lblTotalInvoices, lblLowStock, lblTodaySales;

    // ---- Current bill reference for CSV export ----
    private JLabel[] currentTotalLabels;
    
    // ===== NEW: UI references for billing panel =====
    private JTextField custNameField;
    private JTextField custPhoneField;
    private JComboBox<String> payComboRef;

    public BillingApp() {
        setTitle("BillPro Advanced - DSA Billing System with Analytics & Parked Bills");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1400, 900);
        setMinimumSize(new Dimension(1200, 800));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(BG_DARK);

        mainPanel.add(buildLoginPanel(), "LOGIN");
        mainPanel.add(buildMainAppPanel(), "APP");

        add(mainPanel);
        cardLayout.show(mainPanel, "LOGIN");
        setVisible(true);
    }

    // ============================================================
    //  LOGIN PANEL
    // ============================================================
    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(10, 14, 26), getWidth(), getHeight(), new Color(20, 30, 60));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(64, 156, 255, 20));
                g2.fillOval(-100, -100, 400, 400);
                g2.fillOval(getWidth() - 200, getHeight() - 200, 400, 400);
                g2.setColor(new Color(151, 95, 255, 15));
                g2.fillOval(getWidth() / 2 - 150, getHeight() - 100, 300, 200);
            }
        };
        panel.setOpaque(false);

        JPanel formCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
            }
        };
        formCard.setOpaque(false);
        formCard.setPreferredSize(new Dimension(420, 520));
        formCard.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 30, 8, 30);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setOpaque(false);
        JLabel logoIcon = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_BLUE);
                g2.fillRoundRect(0, 0, 56, 56, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Monospaced", Font.BOLD, 24));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("BP", (56 - fm.stringWidth("BP")) / 2, 38);
            }
        };
        logoIcon.setPreferredSize(new Dimension(56, 56));
        logoPanel.add(logoIcon);

        JLabel titleLabel = new JLabel("BillPro Advanced", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 26));
        titleLabel.setForeground(TEXT_PRIMARY);

        JLabel subLabel = new JLabel("DSA-Powered Billing & Analytics", SwingConstants.CENTER);
        subLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subLabel.setForeground(TEXT_SECONDARY);

        JLabel userLabel = createFieldLabel("Username");
        JTextField userField = createStyledTextField("admin");

        JLabel passLabel = createFieldLabel("Password");
        JPasswordField passField = new JPasswordField("admin123");
        stylePasswordField(passField);

        JLabel roleLabel = createFieldLabel("Role");
        String[] roles = {"Administrator", "Cashier", "Manager", "Inventory Clerk"};
        JComboBox<String> roleCombo = new JComboBox<>(roles);
        styleComboBox(roleCombo);

        JButton loginBtn = createPrimaryButton("Sign In", ACCENT_BLUE);
        loginBtn.setPreferredSize(new Dimension(360, 48));

        JLabel errorLabel = new JLabel("", SwingConstants.CENTER);
        errorLabel.setForeground(ACCENT_RED);
        errorLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel demoLabel = new JLabel("Demo: admin / admin123", SwingConstants.CENTER);
        demoLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        demoLabel.setForeground(TEXT_SECONDARY);

        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(30, 30, 5, 30);
        formCard.add(logoPanel, gbc);
        gbc.gridy = 1; gbc.insets = new Insets(5, 30, 2, 30);
        formCard.add(titleLabel, gbc);
        gbc.gridy = 2; gbc.insets = new Insets(0, 30, 20, 30);
        formCard.add(subLabel, gbc);
        gbc.gridy = 3; gbc.insets = new Insets(8, 30, 4, 30);
        formCard.add(userLabel, gbc);
        gbc.gridy = 4; gbc.insets = new Insets(0, 30, 8, 30);
        formCard.add(userField, gbc);
        gbc.gridy = 5; gbc.insets = new Insets(8, 30, 4, 30);
        formCard.add(passLabel, gbc);
        gbc.gridy = 6; gbc.insets = new Insets(0, 30, 8, 30);
        formCard.add(passField, gbc);
        gbc.gridy = 7; gbc.insets = new Insets(8, 30, 4, 30);
        formCard.add(roleLabel, gbc);
        gbc.gridy = 8; gbc.insets = new Insets(0, 30, 16, 30);
        formCard.add(roleCombo, gbc);
        gbc.gridy = 9; gbc.insets = new Insets(0, 30, 4, 30);
        formCard.add(loginBtn, gbc);
        gbc.gridy = 10;
        formCard.add(errorLabel, gbc);
        gbc.gridy = 11; gbc.insets = new Insets(8, 30, 24, 30);
        formCard.add(demoLabel, gbc);

        loginBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (user.equals("admin") && pass.equals("admin123")) {
                currentUser = user + " (" + roleCombo.getSelectedItem() + ")";
                cardLayout.show(mainPanel, "APP");
                refreshDashboard();
            } else {
                errorLabel.setText("Invalid credentials. Try admin / admin123");
                passField.setText("");
            }
        });

        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setOpaque(false);
        wrapper.add(formCard);
        panel.add(wrapper, BorderLayout.CENTER);

        return panel;
    }

    // ============================================================
    //  MAIN APP PANEL
    // ============================================================
    private JPanel buildMainAppPanel() {
        JPanel appPanel = new JPanel(new BorderLayout());
        appPanel.setBackground(BG_DARK);

        JPanel sidebar = buildSidebar();
        CardLayout contentLayout = new CardLayout();
        JPanel contentArea = new JPanel(contentLayout);
        contentArea.setBackground(BG_DARK);

        contentArea.add(buildDashboardPanel(), "DASHBOARD");
        contentArea.add(buildBillingPanel(), "BILLING");
        contentArea.add(buildInventoryPanel(), "INVENTORY");
        contentArea.add(buildTransactionsPanel(), "TRANSACTIONS");
        contentArea.add(buildReportsPanel(), "REPORTS");

        String[] pages = {"DASHBOARD", "BILLING", "INVENTORY", "TRANSACTIONS", "REPORTS"};
        String[] labels = {"Dashboard", "New Bill", "Inventory", "Transactions", "Reports"};
        JButton[] navBtns = new JButton[5];

        JPanel navSection = (JPanel) ((BorderLayout) sidebar.getLayout()).getLayoutComponent(BorderLayout.CENTER);

        for (int i = 0; i < navBtns.length; i++) {
            final String page = pages[i];
            navBtns[i] = createNavButton(labels[i], i == 0);
            final JButton btn = navBtns[i];
            btn.addActionListener(e -> {
                contentLayout.show(contentArea, page);
                for (JButton b : navBtns) b.setBackground(BG_SIDEBAR);
                btn.setBackground(new Color(30, 44, 76));
                if (page.equals("DASHBOARD")) refreshDashboard();
                if (page.equals("TRANSACTIONS")) refreshTransactionTable();
                if (page.equals("INVENTORY")) refreshInventoryTable();
                if (page.equals("REPORTS")) refreshReportsPanel();
            });
            navSection.add(btn);
        }
        navBtns[0].setBackground(new Color(30, 44, 76));

        appPanel.add(sidebar, BorderLayout.WEST);
        appPanel.add(contentArea, BorderLayout.CENTER);
        return appPanel;
    }

    // ============================================================
    //  SIDEBAR
    // ============================================================
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        JPanel brand = new JPanel(new GridBagLayout());
        brand.setBackground(BG_SIDEBAR);
        brand.setBorder(new EmptyBorder(20, 16, 20, 16));
        JLabel brandLabel = new JLabel("BillPro");
        brandLabel.setFont(new Font("Serif", Font.BOLD, 22));
        brandLabel.setForeground(ACCENT_BLUE);
        JLabel brandSub = new JLabel("Advanced");
        brandSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        brandSub.setForeground(TEXT_SECONDARY);
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.add(brandLabel);
        brandText.add(brandSub);
        brand.add(brandText);

        JPanel navSection = new JPanel();
        navSection.setBackground(BG_SIDEBAR);
        navSection.setLayout(new BoxLayout(navSection, BoxLayout.Y_AXIS));
        navSection.setBorder(new EmptyBorder(8, 0, 8, 0));

        JPanel userPanel = new JPanel();
        userPanel.setBackground(new Color(12, 17, 30));
        userPanel.setBorder(new EmptyBorder(14, 16, 14, 16));
        userPanel.setLayout(new BoxLayout(userPanel, BoxLayout.Y_AXIS));

        JLabel userLbl = new JLabel("Logged In");
        userLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));
        userLbl.setForeground(TEXT_SECONDARY);
        JLabel userNameLbl = new JLabel(currentUser.isEmpty() ? "admin" : currentUser);
        userNameLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        userNameLbl.setForeground(TEXT_PRIMARY);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.PLAIN, 11));
        logoutBtn.setForeground(ACCENT_RED);
        logoutBtn.setBackground(BG_SIDEBAR);
        logoutBtn.setBorder(new EmptyBorder(4, 0, 0, 0));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "LOGIN"));

        userPanel.add(userLbl);
        userPanel.add(Box.createVerticalStrut(4));
        userPanel.add(userNameLbl);
        userPanel.add(logoutBtn);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navSection, BorderLayout.CENTER);
        sidebar.add(userPanel, BorderLayout.SOUTH);

        return sidebar;
    }

    // ============================================================
    //  DASHBOARD PANEL
    // ============================================================
    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard Overview");
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setForeground(TEXT_PRIMARY);
        JLabel subtitle = new JLabel("Real-time business metrics");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(TEXT_SECONDARY);
        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));
        titleStack.add(title);
        titleStack.add(Box.createVerticalStrut(4));
        titleStack.add(subtitle);
        header.add(titleStack, BorderLayout.WEST);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);

        lblTotalRevenue  = new JLabel("Rs.0.00");
        lblTotalInvoices = new JLabel("0");
        lblLowStock      = new JLabel("0");
        lblTodaySales    = new JLabel("Rs.0.00");

        statsRow.add(buildStatCard("Total Revenue",   lblTotalRevenue,  ACCENT_GREEN));
        statsRow.add(buildStatCard("Total Invoices",  lblTotalInvoices, ACCENT_BLUE));
        statsRow.add(buildStatCard("Low Stock Items", lblLowStock,      ACCENT_ORANGE));
        statsRow.add(buildStatCard("Today Sales",     lblTodaySales,    ACCENT_PURPLE));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(header);
        content.add(Box.createVerticalStrut(20));
        content.add(statsRow);
        content.add(Box.createVerticalStrut(20));
        content.add(new JLabel("Go to 'Reports' section for detailed analytics, charts & sales reports"));

        panel.add(content, BorderLayout.NORTH);
        return panel;
    }

    private JPanel buildStatCard(String label, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
                g2.fillRect(0, getHeight() - 4, getWidth(), 4);
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(22, 20, 22, 20));
        card.setPreferredSize(new Dimension(0, 110));

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lbl.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(new Font("Serif", Font.BOLD, 30));
        valueLabel.setForeground(accent);

        card.add(lbl);
        card.add(Box.createVerticalStrut(10));
        card.add(valueLabel);
        return card;
    }

    private void refreshDashboard() {
        List<Invoice> allInvoices = txHistory.toList();
        double totalRevenue = allInvoices.stream().mapToDouble(inv -> inv.total).sum();
        lblTotalRevenue.setText(String.format("Rs.%.2f", totalRevenue));
        lblTotalInvoices.setText(String.valueOf(allInvoices.size()));

        List<Product> products = productCatalog.getAllProducts();
        long lowStockCount = products.stream().filter(Product::isLowStock).count();
        lblLowStock.setText(String.valueOf(lowStockCount));

        List<Invoice> recent = recentBills.toList();
        double todaySales = recent.stream().mapToDouble(inv -> inv.total).sum();
        lblTodaySales.setText(String.format("Rs.%.2f", todaySales));
    }

    // ============================================================
    //  BILLING PANEL  (with Hold & Resume Bill buttons)
    // ============================================================
    private JPanel buildBillingPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setOpaque(false);

        JPanel searchCard = createCard("Product Search");
        searchCard.setLayout(new BoxLayout(searchCard, BoxLayout.Y_AXIS));

        JPanel quickAddPanel = new JPanel(new BorderLayout(8, 0));
        quickAddPanel.setOpaque(false);
        quickAddPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        JLabel quickAddLabel = new JLabel("Quick Add by Code:");
        quickAddLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        quickAddLabel.setForeground(ACCENT_GREEN);
        JTextField quickAddField = createStyledTextField("Enter Product Code + Press Enter");
        quickAddField.setPreferredSize(new Dimension(0, 40));
        quickAddField.setFont(new Font("Monospaced", Font.BOLD, 14));
        JPanel quickAddLabelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        quickAddLabelPanel.setOpaque(false);
        quickAddLabelPanel.add(quickAddLabel);
        quickAddPanel.add(quickAddLabelPanel, BorderLayout.NORTH);
        quickAddPanel.add(quickAddField, BorderLayout.CENTER);

        JPanel searchRow = new JPanel(new BorderLayout(8, 0));
        searchRow.setOpaque(false);
        JTextField searchField = createStyledTextField("Search products...");
        JButton searchBtn = createPrimaryButton("Search", ACCENT_BLUE);
        searchBtn.setPreferredSize(new Dimension(100, 36));
        searchRow.add(searchField, BorderLayout.CENTER);
        searchRow.add(searchBtn, BorderLayout.EAST);

        String[] prodCols = {"ID", "Name", "Category", "Price", "Stock"};
        DefaultTableModel prodModel = new DefaultTableModel(prodCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable prodTable = createStyledTable(prodModel);
        JScrollPane prodScroll = createStyledScrollPane(prodTable);

        populateProductTable(prodModel, productCatalog.getAllProducts());

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            List<Product> results = query.isEmpty()
                    ? productCatalog.getAllProducts()
                    : SortingEngine.linearSearch(productCatalog.getAllProducts(), query);
            populateProductTable(prodModel, results);
        });

        searchCard.add(quickAddPanel);
        searchCard.add(searchRow);
        searchCard.add(Box.createVerticalStrut(10));
        searchCard.add(prodScroll);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addRow.setOpaque(false);
        JLabel qtyLbl = createFieldLabel("Qty:");
        JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        qtySpinner.setPreferredSize(new Dimension(70, 36));
        styleSpinner(qtySpinner);
        JLabel discLbl = createFieldLabel("Disc%:");
        JSpinner discSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100.0, 0.5));
        discSpinner.setPreferredSize(new Dimension(80, 36));
        styleSpinner(discSpinner);
        JButton addBtn = createPrimaryButton("Add to Bill", ACCENT_GREEN);

        addRow.add(qtyLbl);
        addRow.add(qtySpinner);
        addRow.add(discLbl);
        addRow.add(discSpinner);
        addRow.add(addBtn);

        leftPanel.add(searchCard, BorderLayout.CENTER);
        leftPanel.add(addRow, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(0, 12));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(480, 0));

        JPanel billCard = createCard("Current Invoice");
        billCard.setLayout(new BoxLayout(billCard, BoxLayout.Y_AXIS));

        JPanel custRow = new JPanel(new GridLayout(1, 2, 8, 0));
        custRow.setOpaque(false);
        custNameField = createStyledTextField("Customer Name");
        custPhoneField = createStyledTextField("Phone Number");
        custRow.add(custNameField);
        custRow.add(custPhoneField);

        String[] billCols = {"Product", "Qty", "Unit Price", "Disc%", "Total"};
        billTableModel = new DefaultTableModel(billCols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable billTable = createStyledTable(billTableModel);
        JScrollPane billScroll = createStyledScrollPane(billTable);
        billScroll.setPreferredSize(new Dimension(0, 140));

        JPanel totalsPanel = new JPanel(new GridLayout(4, 2, 4, 4));
        totalsPanel.setOpaque(false);
        totalsPanel.setBorder(new EmptyBorder(8, 0, 8, 0));
        JLabel[] totalLabels = {
            createFieldLabel("Subtotal:"), new JLabel("Rs.0.00"),
            createFieldLabel("GST (18%):"), new JLabel("Rs.0.00"),
            createFieldLabel("Discount:"),  new JLabel("Rs.0.00"),
            createFieldLabel("TOTAL:"),     new JLabel("Rs.0.00"),
        };
        totalLabels[7].setFont(new Font("Serif", Font.BOLD, 20));
        totalLabels[7].setForeground(ACCENT_GREEN);
        for (JLabel l : totalLabels) {
            if (l.getForeground() == null || l.getForeground().equals(Color.BLACK))
                l.setForeground(TEXT_PRIMARY);
            totalsPanel.add(l);
        }
        currentTotalLabels = totalLabels;

        JPanel cashPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        cashPanel.setOpaque(false);
        cashPanel.setBorder(new EmptyBorder(8, 0, 8, 0));
        JLabel cashReceivedLabel = createFieldLabel("Cash Received:");
        JTextField cashReceivedField = createStyledTextField("0.00");
        cashReceivedField.setPreferredSize(new Dimension(0, 36));
        JLabel changeLabel = createFieldLabel("Change to Return:");
        JLabel changeValueLabel = new JLabel("Rs.0.00");
        changeValueLabel.setFont(new Font("Serif", Font.BOLD, 18));
        changeValueLabel.setForeground(ACCENT_ORANGE);
        cashPanel.add(cashReceivedLabel);
        cashPanel.add(cashReceivedField);
        cashPanel.add(changeLabel);
        cashPanel.add(changeValueLabel);
        cashPanel.setVisible(false);

        JPanel payRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        payRow.setOpaque(false);
        String[] payMethods = {"Cash", "Card", "UPI", "Net Banking"};
        payComboRef = new JComboBox<>(payMethods);
        styleComboBox(payComboRef);
        payComboRef.setPreferredSize(new Dimension(140, 36));

        payComboRef.addActionListener(e -> {
            if ("Cash".equals(payComboRef.getSelectedItem())) {
                cashPanel.setVisible(true);
                cashReceivedField.setText("0.00");
                changeValueLabel.setText("Rs.0.00");
            } else {
                cashPanel.setVisible(false);
            }
            billCard.revalidate();
            billCard.repaint();
        });

        cashReceivedField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                try {
                    double received = Double.parseDouble(cashReceivedField.getText().trim());
                    double total = Double.parseDouble(totalLabels[7].getText().replace("Rs.", "").trim());
                    double change = received - total;
                    if (change >= 0) {
                        changeValueLabel.setText(String.format("Rs.%.2f", change));
                        changeValueLabel.setForeground(ACCENT_GREEN);
                    } else {
                        changeValueLabel.setText(String.format("Rs.%.2f (Short)", change));
                        changeValueLabel.setForeground(ACCENT_RED);
                    }
                } catch (NumberFormatException ex) {
                    changeValueLabel.setText("Rs.0.00");
                    changeValueLabel.setForeground(ACCENT_ORANGE);
                }
            }
        });

        // ===== NEW: Hold Bill Button =====
        JButton holdBillBtn = createPrimaryButton("Hold Bill", ACCENT_ORANGE);
        holdBillBtn.setPreferredSize(new Dimension(100, 40));
        
        // ===== NEW: Resume Bill Button =====
        JButton resumeBillBtn = createPrimaryButton("Resume Bill", ACCENT_PURPLE);
        resumeBillBtn.setPreferredSize(new Dimension(120, 40));

        JButton undoBtn  = createPrimaryButton("Undo",  ACCENT_ORANGE);
        JButton clearBtn = createPrimaryButton("Clear", ACCENT_RED);
        JButton genBtn   = createPrimaryButton("Generate Invoice", ACCENT_GREEN);
        genBtn.setPreferredSize(new Dimension(160, 40));
        JButton exportBillCsvBtn = createPrimaryButton("Export Bill CSV", ACCENT_PURPLE);
        exportBillCsvBtn.setPreferredSize(new Dimension(150, 40));

        payRow.add(new JLabel("Payment:") {{ setForeground(TEXT_SECONDARY); }});
        payRow.add(payComboRef);
        payRow.add(undoBtn);
        payRow.add(clearBtn);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionRow.setOpaque(false);
        actionRow.add(holdBillBtn);
        actionRow.add(resumeBillBtn);
        actionRow.add(Box.createHorizontalStrut(8));
        actionRow.add(genBtn);
        actionRow.add(exportBillCsvBtn);

        billCard.add(custRow);
        billCard.add(Box.createVerticalStrut(8));
        billCard.add(billScroll);
        billCard.add(totalsPanel);
        billCard.add(cashPanel);
        billCard.add(payRow);
        billCard.add(Box.createVerticalStrut(8));
        billCard.add(actionRow);

        rightPanel.add(billCard, BorderLayout.CENTER);

        panel.add(leftPanel, BorderLayout.CENTER);
        panel.add(rightPanel, BorderLayout.EAST);

        quickAddField.addActionListener(e -> {
            String code = quickAddField.getText().trim().toUpperCase();
            if (code.isEmpty() || code.equals("ENTER PRODUCT CODE + PRESS ENTER")) return;
            Product p = productCatalog.get(code);
            if (p == null) {
                showMessage("Product code '" + code + "' not found!", "Invalid Code", JOptionPane.ERROR_MESSAGE);
                quickAddField.selectAll();
                return;
            }
            int qty = (Integer) qtySpinner.getValue();
            double disc = (Double) discSpinner.getValue();
            if (qty > p.quantity) {
                showMessage("Insufficient stock! Available: " + p.quantity, "Stock Error", JOptionPane.ERROR_MESSAGE);
                quickAddField.selectAll();
                return;
            }
            billUndoStack.push(new ArrayList<>(currentBillItems));
            boolean found = false;
            for (BillItem item : currentBillItems) {
                if (item.productId.equals(code)) { item.qty += qty; found = true; break; }
            }
            if (!found) currentBillItems.add(new BillItem(code, p.name, p.price, qty, disc));
            refreshBillTable(billTableModel, totalLabels);
            quickAddField.setText("");
            quickAddField.requestFocus();
            Toolkit.getDefaultToolkit().beep();
        });

        addBtn.addActionListener(e -> {
            int row = prodTable.getSelectedRow();
            if (row < 0) { showMessage("Select a product first.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
            String pid = prodModel.getValueAt(row, 0).toString();
            Product p = productCatalog.get(pid);
            if (p == null) return;
            int qty = (Integer) qtySpinner.getValue();
            double disc = (Double) discSpinner.getValue();
            if (qty > p.quantity) {
                showMessage("Insufficient stock! Available: " + p.quantity, "Stock Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            billUndoStack.push(new ArrayList<>(currentBillItems));
            boolean found = false;
            for (BillItem item : currentBillItems) {
                if (item.productId.equals(pid)) { item.qty += qty; found = true; break; }
            }
            if (!found) currentBillItems.add(new BillItem(pid, p.name, p.price, qty, disc));
            refreshBillTable(billTableModel, totalLabels);
        });

        undoBtn.addActionListener(e -> {
            List<BillItem> prev = billUndoStack.pop();
            if (prev != null) {
                currentBillItems = prev;
                refreshBillTable(billTableModel, totalLabels);
            } else {
                showMessage("Nothing to undo.", "Undo", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        clearBtn.addActionListener(e -> {
            billUndoStack.push(new ArrayList<>(currentBillItems));
            currentBillItems.clear();
            refreshBillTable(billTableModel, totalLabels);
        });

        // ===== NEW: Hold Bill Action =====
        holdBillBtn.addActionListener(e -> {
            if (currentBillItems.isEmpty()) {
                showMessage("Add items to bill first.", "Empty Bill", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String custName = custNameField.getText().trim();
            if (custName.isEmpty()) {
                showMessage("Enter customer name to hold bill.", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String parkId = "PARK_" + parkCounter++;
            String custPhone = custPhoneField.getText().trim();
            String payment = (String) payComboRef.getSelectedItem();
            
            ParkedBill parked = new ParkedBill(parkId, custName, custPhone, payment, currentBillItems);
            parkedBillsMap.put(parkId, parked);
            
            showMessage(String.format("Bill held successfully!\nPark ID: %s", parkId), 
                       "Bill Held", JOptionPane.INFORMATION_MESSAGE);
            
            // Clear the screen
            currentBillItems.clear();
            custNameField.setText("");
            custPhoneField.setText("");
            payComboRef.setSelectedIndex(0);
            cashReceivedField.setText("0.00");
            changeValueLabel.setText("Rs.0.00");
            refreshBillTable(billTableModel, totalLabels);
            quickAddField.requestFocus();
        });

        // ===== NEW: Resume Bill Action =====
        resumeBillBtn.addActionListener(e -> {
            if (parkedBillsMap.isEmpty()) {
                showMessage("No held bills available.", "No Parked Bills", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            showResumeBillDialog();
        });

        genBtn.addActionListener(e -> {
            if (currentBillItems.isEmpty()) {
                showMessage("Add items to bill first.", "Empty Bill", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String customer = custNameField.getText().trim();
            String phone    = custPhoneField.getText().trim();
            if (customer.isEmpty()) {
                showMessage("Enter customer name.", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if ("Cash".equals(payComboRef.getSelectedItem())) {
                try {
                    double received = Double.parseDouble(cashReceivedField.getText().trim());
                    double total    = Double.parseDouble(totalLabels[7].getText().replace("Rs.", "").trim());
                    if (received < total) {
                        showMessage(String.format("Insufficient cash! Need Rs.%.2f more", total - received),
                                "Payment Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    showMessage("Enter valid cash amount received.", "Invalid Amount", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            String invId = String.valueOf(invoiceCounter++);
            Invoice inv = new Invoice(invId, customer, phone);
            inv.items.addAll(currentBillItems);
            inv.calculate(18.0);
            inv.paymentMethod = payComboRef.getSelectedItem().toString();
            if ("Cash".equals(inv.paymentMethod)) {
                inv.cashReceived   = Double.parseDouble(cashReceivedField.getText().trim());
                inv.changeReturned = inv.cashReceived - inv.total;
            }
            for (BillItem item : currentBillItems) {
                Product p = productCatalog.get(item.productId);
                if (p != null) p.quantity -= item.qty;
            }
            txHistory.addFirst(inv);
            recentBills.enqueue(inv);
            invoiceMap.put(inv.invoiceId, inv);
            for (BillItem item : currentBillItems) {
                Product p = productCatalog.get(item.productId);
                if (p != null && p.isLowStock())
                    lowStockAlerts.insert(p.name + " (Qty:" + p.quantity + ")");
            }
            showInvoiceDialog(inv);
            currentBillItems.clear();
            billUndoStack.push(new ArrayList<>());
            refreshBillTable(billTableModel, totalLabels);
            custNameField.setText("");
            custPhoneField.setText("");
            cashReceivedField.setText("0.00");
            changeValueLabel.setText("Rs.0.00");
            quickAddField.requestFocus();
            refreshDashboard();
        });

        exportBillCsvBtn.addActionListener(e -> {
            if (currentBillItems.isEmpty()) {
                showMessage("No items in the current bill to export.", "Empty Bill", JOptionPane.WARNING_MESSAGE);
                return;
            }
            exportBillToCSV(currentBillItems, totalLabels);
        });

        return panel;
    }

    // ===== NEW: Resume Bill Dialog =====
    private void showResumeBillDialog() {
        JDialog dialog = new JDialog(this, "Resume Parked Bill", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_CARD);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG_CARD);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Select a Parked Bill to Resume:");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(TEXT_PRIMARY);

        // Build table of parked bills
        String[] cols = {"Park ID", "Customer", "Phone", "Payment", "Total (Rs.)", "Parked At"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (ParkedBill pb : parkedBillsMap.values()) {
            double total = pb.items.stream().mapToDouble(BillItem::getLineTotal).sum() * 1.18;
            model.addRow(new Object[]{
                pb.parkId,
                pb.customerName,
                pb.customerPhone,
                pb.paymentMethod,
                String.format("Rs.%.2f", total),
                pb.parkedAt.format(DateTimeFormatter.ofPattern("HH:mm:ss"))
            });
        }

        JTable table = createStyledTable(model);
        table.setRowHeight(28);
        JScrollPane scroll = createStyledScrollPane(table);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);

        JButton resumeBtn = createPrimaryButton("Resume Selected", ACCENT_GREEN);
        JButton deleteBtn = createPrimaryButton("Delete Bill", ACCENT_RED);
        JButton cancelBtn = createPrimaryButton("Cancel", ACCENT_BLUE);

        resumeBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showMessage("Select a bill to resume.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String parkId = model.getValueAt(row, 0).toString();
            ParkedBill pb = parkedBillsMap.get(parkId);

            if (pb != null) {
                // Restore the bill
                currentBillItems = new ArrayList<>(pb.items);
                custNameField.setText(pb.customerName);
                custPhoneField.setText(pb.customerPhone);
                payComboRef.setSelectedItem(pb.paymentMethod);

                // Remove from parked bills
                parkedBillsMap.remove(parkId);

                refreshBillTable(billTableModel, currentTotalLabels);
                showMessage("Bill resumed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                showMessage("Select a bill to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String parkId = model.getValueAt(row, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(dialog, "Delete this parked bill?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                parkedBillsMap.remove(parkId);
                model.removeRow(row);
                showMessage("Bill deleted.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(resumeBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(cancelBtn);

        content.add(title, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(content);
        dialog.setVisible(true);
    }

    private void exportBillToCSV(List<BillItem> items, JLabel[] totalLabels) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save Bill as CSV");
        fc.setSelectedFile(new File("bill_export_" + System.currentTimeMillis() + ".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        int result = fc.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().endsWith(".csv")) file = new File(file.getAbsolutePath() + ".csv");

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("Product ID,Product Name,Unit Price (Rs.),Qty,Discount (%),Line Total (Rs.)");
            for (BillItem item : items) {
                pw.printf("\"%s\",\"%s\",%.2f,%d,%.1f,%.2f%n",
                        item.productId, item.productName,
                        item.unitPrice, item.qty,
                        item.discount, item.getLineTotal());
            }
            pw.println();
            pw.println(",,,,Subtotal (Rs.)," + totalLabels[1].getText().replace("Rs.", ""));
            pw.println(",,,,GST 18% (Rs.)," + totalLabels[3].getText().replace("Rs.", ""));
            pw.println(",,,,TOTAL (Rs.)," + totalLabels[7].getText().replace("Rs.", ""));
            pw.println();
            pw.println("Exported on," + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            showMessage("Bill exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showMessage("Failed to export CSV: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populateProductTable(DefaultTableModel model, List<Product> products) {
        model.setRowCount(0);
        List<Product> sorted = new ArrayList<>(products);
        if (!sorted.isEmpty())
            SortingEngine.mergeSort(sorted, Comparator.comparing(p -> p.name), 0, sorted.size() - 1);
        for (Product p : sorted) {
            model.addRow(new Object[]{p.id, p.name, p.category,
                    String.format("Rs.%.2f", p.price), p.quantity});
        }
    }

    private void refreshBillTable(DefaultTableModel model, JLabel[] totalLabels) {
        model.setRowCount(0);
        double subtotal = 0;
        for (BillItem item : currentBillItems) {
            double lineTotal = item.getLineTotal();
            subtotal += lineTotal;
            model.addRow(new Object[]{item.productName, item.qty,
                    String.format("Rs.%.2f", item.unitPrice),
                    String.format("%.0f%%", item.discount),
                    String.format("Rs.%.2f", lineTotal)});
        }
        double tax   = subtotal * 0.18;
        double total = subtotal + tax;
        totalLabels[1].setText(String.format("Rs.%.2f", subtotal));
        totalLabels[3].setText(String.format("Rs.%.2f", tax));
        totalLabels[5].setText("Rs.0.00");
        totalLabels[7].setText(String.format("Rs.%.2f", total));
        totalLabels[1].setForeground(TEXT_PRIMARY);
        totalLabels[3].setForeground(ACCENT_ORANGE);
        totalLabels[7].setForeground(ACCENT_GREEN);
    }

    private void showInvoiceDialog(Invoice inv) {
        JDialog dialog = new JDialog(this, "Invoice Generated - #" + inv.invoiceId, true);
        dialog.setSize(480, 560);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(BG_CARD);

        JPanel content = new JPanel();
        content.setBackground(BG_CARD);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel successLbl = new JLabel("Invoice Created Successfully!", SwingConstants.CENTER);
        successLbl.setFont(new Font("Serif", Font.BOLD, 20));
        successLbl.setForeground(ACCENT_GREEN);
        successLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea receiptArea = new JTextArea();
        receiptArea.setEditable(false);
        receiptArea.setBackground(BG_DARK);
        receiptArea.setForeground(TEXT_PRIMARY);
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setBorder(new EmptyBorder(12, 12, 12, 12));

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         BillPro Advanced Receipt\n");
        sb.append("========================================\n");
        sb.append(String.format("Invoice #: %s\n", inv.invoiceId));
        sb.append(String.format("Customer : %s\n", inv.customerName));
        sb.append(String.format("Phone    : %s\n", inv.customerPhone));
        sb.append(String.format("Date     : %s\n", inv.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        sb.append(String.format("Payment  : %s\n", inv.paymentMethod));
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-20s %4s %10s\n", "Item", "Qty", "Amount"));
        sb.append("----------------------------------------\n");
        for (BillItem item : inv.items) {
            sb.append(String.format("%-20s %4d %10.2f\n",
                    item.productName.substring(0, Math.min(20, item.productName.length())),
                    item.qty, item.getLineTotal()));
        }
        sb.append("----------------------------------------\n");
        sb.append(String.format("Subtotal :                  Rs.%7.2f\n", inv.subtotal));
        sb.append(String.format("GST(18%%):                  Rs.%7.2f\n", inv.tax));
        sb.append(String.format("TOTAL    :                  Rs.%7.2f\n", inv.total));
        if ("Cash".equals(inv.paymentMethod) && inv.cashReceived > 0) {
            sb.append("========================================\n");
            sb.append(String.format("Cash Received :          Rs.%7.2f\n", inv.cashReceived));
            sb.append(String.format("Change Returned :        Rs.%7.2f\n", inv.changeReturned));
        }
        sb.append("========================================\n");
        sb.append("      Thank you for your purchase!\n");
        sb.append("========================================\n");
        receiptArea.setText(sb.toString());

        JButton closeBtn = createPrimaryButton("Close", ACCENT_BLUE);
        closeBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        closeBtn.addActionListener(e -> dialog.dispose());

        content.add(successLbl);
        content.add(Box.createVerticalStrut(16));
        content.add(new JScrollPane(receiptArea));
        content.add(Box.createVerticalStrut(16));
        content.add(closeBtn);

        dialog.add(content);
        dialog.setVisible(true);
    }

    // ============================================================
    //  REPORTS PANEL (unchanged - see previous implementation)
    // ============================================================
    private JPanel buildReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Sales Analytics & Reports");
        title.setFont(new Font("Serif", Font.BOLD, 26));
        title.setForeground(TEXT_PRIMARY);

        JPanel filterPanel = buildFilterPanel();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(BG_DARK);
        tabs.setForeground(TEXT_PRIMARY);
        
        tabs.addTab("Charts", buildChartsPanel());
        tabs.addTab("Top Products", buildTopProductsPanel());
        tabs.addTab("Sales Report", buildSalesReportPanel());

        JPanel mid = new JPanel(new BorderLayout(0, 12));
        mid.setOpaque(false);
        mid.add(filterPanel, BorderLayout.NORTH);
        mid.add(tabs, BorderLayout.CENTER);

        panel.add(title, BorderLayout.NORTH);
        panel.add(mid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFilterPanel() {
        JPanel panel = createCard("Report Filters");
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 8));
        panel.setPreferredSize(new Dimension(0, 80));

        JLabel dateRangeLabel = createFieldLabel("Date Range:");
        String[] ranges = {"Today", "Last 7 Days", "Last 30 Days", "All Time"};
        JComboBox<String> dateRangeCombo = new JComboBox<>(ranges);
        styleComboBox(dateRangeCombo);
        dateRangeCombo.setPreferredSize(new Dimension(150, 36));

        JLabel paymentLabel = createFieldLabel("Payment Method:");
        String[] methods = {"All", "Cash", "Card", "UPI", "Net Banking"};
        JComboBox<String> paymentCombo = new JComboBox<>(methods);
        styleComboBox(paymentCombo);
        paymentCombo.setPreferredSize(new Dimension(140, 36));

        JLabel categoryLabel = createFieldLabel("Category:");
        JComboBox<String> categoryCombo = buildCategoryCombo();
        categoryCombo.setPreferredSize(new Dimension(140, 36));

        JButton refreshBtn = createPrimaryButton("Refresh", ACCENT_BLUE);

        panel.add(dateRangeLabel);
        panel.add(dateRangeCombo);
        panel.add(paymentLabel);
        panel.add(paymentCombo);
        panel.add(categoryLabel);
        panel.add(categoryCombo);
        panel.add(refreshBtn);

        panel.putClientProperty("dateRange", dateRangeCombo);
        panel.putClientProperty("payment", paymentCombo);
        panel.putClientProperty("category", categoryCombo);

        return panel;
    }

    private JComboBox<String> buildCategoryCombo() {
        Set<String> categories = new HashSet<>();
        categories.add("All");
        for (Product p : productCatalog.getAllProducts()) {
            if (p.category != null && !p.category.isEmpty())
                categories.add(p.category);
        }
        JComboBox<String> combo = new JComboBox<>(new Vector<>(categories));
        styleComboBox(combo);
        return combo;
    }

    private JPanel buildChartsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setOpaque(false);

        JPanel salesChart = createCard("Sales Over Time");
        Map<LocalDate, Double> salesByDate = calculateSalesByDate();
        SalesChartPanel chartPanel1 = new SalesChartPanel(salesByDate);
        salesChart.add(chartPanel1);
        salesChart.setPreferredSize(new Dimension(0, 260));

        JPanel paymentChart = createCard("Payment Method Distribution");
        Map<String, Integer> paymentCounts = calculatePaymentCounts();
        PieChartPanel chartPanel2 = new PieChartPanel(paymentCounts);
        paymentChart.add(chartPanel2);
        paymentChart.setPreferredSize(new Dimension(0, 260));

        JPanel categoryChart = createCard("Revenue by Category");
        Map<String, Double> categoryRevenue = calculateCategoryRevenue();
        BarChartPanel chartPanel3 = new BarChartPanel(categoryRevenue);
        categoryChart.add(chartPanel3);
        categoryChart.setPreferredSize(new Dimension(0, 260));

        panel.add(salesChart, BorderLayout.NORTH);
        panel.add(paymentChart, BorderLayout.CENTER);
        panel.add(categoryChart, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildTopProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setOpaque(false);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setBackground(BG_DARK);
        subTabs.setForeground(TEXT_PRIMARY);

        JPanel topQtyPanel = createCard("Top 10 Products by Quantity Sold");
        List<Map.Entry<String, Integer>> topQty = getTopProductsByQuantity(10);
        DefaultTableModel qtyModel = new DefaultTableModel(new String[]{"Rank", "Product", "Qty Sold"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < topQty.size(); i++) {
            qtyModel.addRow(new Object[]{i + 1, topQty.get(i).getKey(), topQty.get(i).getValue()});
        }
        JTable qtyTable = createStyledTable(qtyModel);
        topQtyPanel.add(new JScrollPane(qtyTable));
        subTabs.addTab("By Quantity", topQtyPanel);

        JPanel topRevPanel = createCard("Top 10 Products by Revenue");
        List<Map.Entry<String, Double>> topRev = getTopProductsByRevenue(10);
        DefaultTableModel revModel = new DefaultTableModel(new String[]{"Rank", "Product", "Revenue (Rs.)"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < topRev.size(); i++) {
            revModel.addRow(new Object[]{i + 1, topRev.get(i).getKey(), String.format("Rs.%.2f", topRev.get(i).getValue())});
        }
        JTable revTable = createStyledTable(revModel);
        topRevPanel.add(new JScrollPane(revTable));
        subTabs.addTab("By Revenue", topRevPanel);

        JPanel slowPanel = createCard("Slow-Moving Items (Low Sales)");
        List<Map.Entry<String, Integer>> slowMoving = getSlowMovingItems(10);
        DefaultTableModel slowModel = new DefaultTableModel(new String[]{"Rank", "Product", "Units Sold"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < slowMoving.size(); i++) {
            slowModel.addRow(new Object[]{i + 1, slowMoving.get(i).getKey(), slowMoving.get(i).getValue()});
        }
        JTable slowTable = createStyledTable(slowModel);
        slowPanel.add(new JScrollPane(slowTable));
        subTabs.addTab("Slow-Moving", slowPanel);

        JPanel profitPanel = createCard("Profit Per Product");
        List<Map.Entry<String, Double>> profit = getProfitAnalysis();
        DefaultTableModel profitModel = new DefaultTableModel(new String[]{"Rank", "Product", "Total Profit (Rs.)", "Margin %"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (int i = 0; i < Math.min(10, profit.size()); i++) {
            String key = profit.get(i).getKey();
            Double val = profit.get(i).getValue();
            Product p = productCatalog.get(key.split("\\|")[0].trim());
            profitModel.addRow(new Object[]{
                i + 1, 
                key.split("\\|")[1].trim(), 
                String.format("Rs.%.2f", val),
                p != null ? String.format("%.1f%%", p.getMargin()) : "N/A"
            });
        }
        JTable profitTable = createStyledTable(profitModel);
        profitPanel.add(new JScrollPane(profitTable));
        subTabs.addTab("Profit Analysis", profitPanel);

        panel.add(subTabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSalesReportPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setOpaque(false);

        String[] cols = {"Date", "Invoice #", "Customer", "Payment", "Subtotal", "GST", "Total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStyledTable(model);
        JScrollPane scroll = createStyledScrollPane(table);

        JButton exportReportBtn = createPrimaryButton("Export to CSV", ACCENT_GREEN);
        exportReportBtn.addActionListener(e -> {
            List<Invoice> allInvoices = txHistory.toList();
            exportSalesReportToCSV(allInvoices);
        });

        JPanel summaryPanel = createCard("Summary");
        summaryPanel.setLayout(new GridLayout(2, 3, 12, 8));
        summaryPanel.setPreferredSize(new Dimension(0, 100));

        List<Invoice> invoices = txHistory.toList();
        double totalSales = invoices.stream().mapToDouble(i -> i.total).sum();
        double totalCost = calculateTotalCost();
        double totalProfit = totalSales - totalCost;

        summaryPanel.add(makeSummaryLabelSmall("Total Sales (Rs.)", String.format("%.2f", totalSales), ACCENT_GREEN));
        summaryPanel.add(makeSummaryLabelSmall("Total Cost (Rs.)", String.format("%.2f", totalCost), ACCENT_ORANGE));
        summaryPanel.add(makeSummaryLabelSmall("Total Profit (Rs.)", String.format("%.2f", totalProfit), ACCENT_BLUE));
        summaryPanel.add(makeSummaryLabelSmall("Avg Invoice (Rs.)", invoices.isEmpty() ? "0.00" : String.format("%.2f", totalSales / invoices.size()), ACCENT_PURPLE));
        summaryPanel.add(makeSummaryLabelSmall("Profit Margin %", invoices.isEmpty() ? "0.00" : String.format("%.1f", (totalProfit / totalSales) * 100), ACCENT_GREEN));
        summaryPanel.add(makeSummaryLabelSmall("Total Invoices", String.valueOf(invoices.size()), ACCENT_BLUE));

        for (Invoice inv : invoices) {
            model.addRow(new Object[]{
                inv.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                inv.invoiceId,
                inv.customerName,
                inv.paymentMethod,
                String.format("Rs.%.2f", inv.subtotal),
                String.format("Rs.%.2f", inv.tax),
                String.format("Rs.%.2f", inv.total)
            });
        }

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(summaryPanel, BorderLayout.CENTER);
        topPanel.add(exportReportBtn, BorderLayout.EAST);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ---- Helper Analytics Methods ----
    private Map<LocalDate, Double> calculateSalesByDate() {
        Map<LocalDate, Double> map = new TreeMap<>();
        for (Invoice inv : txHistory.toList()) {
            LocalDate date = inv.createdAt.toLocalDate();
            map.put(date, map.getOrDefault(date, 0.0) + inv.total);
        }
        return map;
    }

    private Map<String, Integer> calculatePaymentCounts() {
        Map<String, Integer> map = new HashMap<>();
        for (Invoice inv : txHistory.toList()) {
            map.put(inv.paymentMethod, map.getOrDefault(inv.paymentMethod, 0) + 1);
        }
        return map;
    }

    private Map<String, Double> calculateCategoryRevenue() {
        Map<String, Double> map = new HashMap<>();
        for (Invoice inv : txHistory.toList()) {
            for (BillItem item : inv.items) {
                Product p = productCatalog.get(item.productId);
                if (p != null) {
                    String cat = p.category != null && !p.category.isEmpty() ? p.category : "Uncategorized";
                    map.put(cat, map.getOrDefault(cat, 0.0) + item.getLineTotal());
                }
            }
        }
        return map;
    }

    private List<Map.Entry<String, Integer>> getTopProductsByQuantity(int n) {
        Map<String, Integer> qtyMap = new HashMap<>();
        for (Invoice inv : txHistory.toList()) {
            for (BillItem item : inv.items) {
                qtyMap.put(item.productName, qtyMap.getOrDefault(item.productName, 0) + item.qty);
            }
        }
        return qtyMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(n)
                .toList();
    }

    private List<Map.Entry<String, Double>> getTopProductsByRevenue(int n) {
        Map<String, Double> revMap = new HashMap<>();
        for (Invoice inv : txHistory.toList()) {
            for (BillItem item : inv.items) {
                revMap.put(item.productName, revMap.getOrDefault(item.productName, 0.0) + item.getLineTotal());
            }
        }
        return revMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(n)
                .toList();
    }

    private List<Map.Entry<String, Integer>> getSlowMovingItems(int n) {
        Map<String, Integer> qtyMap = new HashMap<>();
        for (Invoice inv : txHistory.toList()) {
            for (BillItem item : inv.items) {
                qtyMap.put(item.productName, qtyMap.getOrDefault(item.productName, 0) + item.qty);
            }
        }
        return qtyMap.entrySet().stream()
                .sorted((a, b) -> a.getValue().compareTo(b.getValue()))
                .limit(n)
                .toList();
    }

    private List<Map.Entry<String, Double>> getProfitAnalysis() {
        Map<String, Double> profitMap = new HashMap<>();
        for (Invoice inv : txHistory.toList()) {
            for (BillItem item : inv.items) {
                Product p = productCatalog.get(item.productId);
                if (p != null) {
                    double profit = (item.unitPrice - p.cost) * item.qty;
                    String key = item.productId + " | " + item.productName;
                    profitMap.put(key, profitMap.getOrDefault(key, 0.0) + profit);
                }
            }
        }
        return profitMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .toList();
    }

    private double calculateTotalCost() {
        double totalCost = 0;
        for (Invoice inv : txHistory.toList()) {
            for (BillItem item : inv.items) {
                Product p = productCatalog.get(item.productId);
                if (p != null) {
                    totalCost += p.cost * item.qty;
                }
            }
        }
        return totalCost;
    }

    private void refreshReportsPanel() {
        // Auto-refresh when switching tabs
    }

    private JLabel makeSummaryLabelSmall(String title, String value, Color color) {
        JLabel lbl = new JLabel(title + ": " + value);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbl.setForeground(color);
        lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
        return lbl;
    }

    private void exportSalesReportToCSV(List<Invoice> invoices) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save Sales Report as CSV");
        fc.setSelectedFile(new File("sales_report_" + LocalDate.now() + ".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        int result = fc.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().endsWith(".csv")) file = new File(file.getAbsolutePath() + ".csv");

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("Date,Invoice ID,Customer,Payment Method,Subtotal (Rs.),GST (Rs.),Total (Rs.)");
            for (Invoice inv : invoices) {
                pw.printf("%s,%s,%s,%s,%.2f,%.2f,%.2f%n",
                        inv.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        inv.invoiceId, inv.customerName, inv.paymentMethod,
                        inv.subtotal, inv.tax, inv.total);
            }
            showMessage("Sales report exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showMessage("Failed to export: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    //  INVENTORY PANEL (unchanged)
    // ============================================================
    private JPanel buildInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Inventory Management");
        title.setFont(new Font("Serif", Font.BOLD, 26));
        title.setForeground(TEXT_PRIMARY);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        JTextField invSearch = createStyledTextField("Search inventory...");
        invSearch.setPreferredSize(new Dimension(220, 36));
        JButton searchInvBtn  = createPrimaryButton("Search",        ACCENT_BLUE);
        JButton sortNameBtn   = createPrimaryButton("Sort: Name",    ACCENT_PURPLE);
        JButton sortPriceBtn  = createPrimaryButton("Sort: Price",   ACCENT_ORANGE);
        JButton sortQtyBtn    = createPrimaryButton("Sort: Stock",   ACCENT_GREEN);
        JButton addProdBtn    = createPrimaryButton("+ Add Product", ACCENT_GREEN);
        JButton delBtn        = createPrimaryButton("Delete",        ACCENT_RED);
        JButton exportInvCsvBtn = createPrimaryButton("Export CSV",  ACCENT_PURPLE);

        toolbar.add(invSearch);
        toolbar.add(searchInvBtn);
        toolbar.add(sortNameBtn);
        toolbar.add(sortPriceBtn);
        toolbar.add(sortQtyBtn);
        toolbar.add(addProdBtn);
        toolbar.add(delBtn);
        toolbar.add(exportInvCsvBtn);

        String[] cols = {"ID", "Name", "Category", "Cost", "Price", "Margin%", "Stock", "Threshold", "Status"};
        inventoryTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStyledTable(inventoryTableModel);
        table.setRowHeight(32);

        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                lbl.setOpaque(true);
                String val = v != null ? v.toString() : "";
                lbl.setBackground(sel ? new Color(30, 44, 76) : BG_CARD);
                lbl.setForeground(val.equals("OK") ? ACCENT_GREEN : val.equals("LOW") ? ACCENT_ORANGE : ACCENT_RED);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
                return lbl;
            }
        });

        JScrollPane scroll = createStyledScrollPane(table);
        refreshInventoryTable();

        sortNameBtn.addActionListener(e -> {
            List<Product> products = productCatalog.getAllProducts();
            SortingEngine.mergeSort(products, Comparator.comparing(p -> p.name), 0, products.size() - 1);
            populateInventoryTable(products);
        });

        sortPriceBtn.addActionListener(e -> {
            List<Product> products = productCatalog.getAllProducts();
            SortingEngine.quickSort(products, Comparator.comparingDouble(p -> p.price), 0, products.size() - 1);
            populateInventoryTable(products);
        });

        sortQtyBtn.addActionListener(e -> {
            List<Product> products = productCatalog.getAllProducts();
            SortingEngine.quickSort(products, Comparator.comparingInt(p -> p.quantity), 0, products.size() - 1);
            populateInventoryTable(products);
        });

        searchInvBtn.addActionListener(e -> {
            String q = invSearch.getText().trim();
            List<Product> products = productCatalog.getAllProducts();
            if (!q.isEmpty()) {
                SortingEngine.mergeSort(products, Comparator.comparing(p -> p.name), 0, products.size() - 1);
                int idx = SortingEngine.binarySearch(products, q);
                if (idx >= 0) populateInventoryTable(List.of(products.get(idx)));
                else populateInventoryTable(SortingEngine.linearSearch(products, q));
            } else {
                refreshInventoryTable();
            }
        });

        addProdBtn.addActionListener(e -> showAddProductDialog());

        delBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { showMessage("Select a product to delete.", "Warning", JOptionPane.WARNING_MESSAGE); return; }
            String pid = inventoryTableModel.getValueAt(row, 0).toString();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete product " + pid + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                productCatalog.remove(pid);
                refreshInventoryTable();
            }
        });

        exportInvCsvBtn.addActionListener(e -> {
            if (productCatalog.size() == 0) {
                showMessage("No products in inventory to export.", "Empty Inventory", JOptionPane.WARNING_MESSAGE);
                return;
            }
            exportInventoryToCSV();
        });

        JPanel alertPanel = createCard("Low Stock Alerts");
        alertPanel.setPreferredSize(new Dimension(0, 90));
        alertPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        List<Product> products = productCatalog.getAllProducts();
        boolean hasAlert = false;
        for (Product p : products) {
            if (p.isLowStock()) {
                hasAlert = true;
                JLabel alert = new JLabel("[!] " + p.name + ": " + p.quantity + " left");
                alert.setForeground(ACCENT_ORANGE);
                alert.setFont(new Font("Monospaced", Font.BOLD, 11));
                alert.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT_ORANGE, 1),
                        new EmptyBorder(4, 8, 4, 8)));
                alertPanel.add(alert);
            }
        }
        if (!hasAlert) {
            JLabel ok = new JLabel("All stock levels are healthy");
            ok.setForeground(ACCENT_GREEN);
            alertPanel.add(ok);
        }

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(title, BorderLayout.WEST);

        panel.add(titleRow, BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(toolbar, BorderLayout.NORTH);
        mid.add(scroll, BorderLayout.CENTER);
        mid.add(alertPanel, BorderLayout.SOUTH);
        panel.add(mid, BorderLayout.CENTER);

        return panel;
    }

    private void refreshInventoryTable() {
        List<Product> products = productCatalog.getAllProducts();
        SortingEngine.mergeSort(products, Comparator.comparing(p -> p.name), 0, products.size() - 1);
        populateInventoryTable(products);
    }

    private void populateInventoryTable(List<Product> products) {
        if (inventoryTableModel == null) return;
        inventoryTableModel.setRowCount(0);
        for (Product p : products) {
            String status = p.quantity == 0 ? "OUT" : p.isLowStock() ? "LOW" : "OK";
            inventoryTableModel.addRow(new Object[]{
                p.id, p.name, p.category,
                String.format("Rs.%.2f", p.cost),
                String.format("Rs.%.2f", p.price),
                String.format("%.1f%%", p.getMargin()),
                p.quantity, p.lowStockThreshold, status
            });
        }
    }

    private void showAddProductDialog() {
        JDialog dlg = new JDialog(this, "Add New Product", true);
        dlg.setSize(400, 460);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(BG_CARD);

        JPanel content = new JPanel();
        content.setBackground(BG_CARD);
        content.setBorder(new EmptyBorder(20, 24, 20, 24));
        content.setLayout(new GridLayout(9, 2, 8, 8));

        JTextField fId    = createStyledTextField("P0XX");
        JTextField fName  = createStyledTextField("Product Name");
        JTextField fCat   = createStyledTextField("Category");
        JTextField fPrice = createStyledTextField("0.00");
        JTextField fCost  = createStyledTextField("0.00");
        JSpinner fQty     = new JSpinner(new SpinnerNumberModel(0, 0, 9999, 1));
        JSpinner fThresh  = new JSpinner(new SpinnerNumberModel(5, 0, 999, 1));
        styleSpinner(fQty); styleSpinner(fThresh);

        content.add(createFieldLabel("Product ID:"));   content.add(fId);
        content.add(createFieldLabel("Name:"));          content.add(fName);
        content.add(createFieldLabel("Category:"));      content.add(fCat);
        content.add(createFieldLabel("Sale Price:"));    content.add(fPrice);
        content.add(createFieldLabel("Cost Price:"));    content.add(fCost);
        content.add(createFieldLabel("Quantity:"));      content.add(fQty);
        content.add(createFieldLabel("Low Stock At:"));  content.add(fThresh);

        JButton saveBtn   = createPrimaryButton("Save Product", ACCENT_GREEN);
        JButton cancelBtn = createPrimaryButton("Cancel",       ACCENT_RED);
        content.add(cancelBtn);
        content.add(saveBtn);

        saveBtn.addActionListener(e -> {
            try {
                String pid   = fId.getText().trim().toUpperCase();
                String name  = fName.getText().trim();
                String cat   = fCat.getText().trim();
                double price = Double.parseDouble(fPrice.getText().trim());
                double cost  = Double.parseDouble(fCost.getText().trim());
                int qty      = (Integer) fQty.getValue();
                int thresh   = (Integer) fThresh.getValue();
                if (pid.isEmpty() || name.isEmpty()) {
                    showMessage("Fill all fields.", "Error", JOptionPane.ERROR_MESSAGE); return;
                }
                productCatalog.put(new Product(pid, name, cat, price, cost, qty, thresh));
                refreshInventoryTable();
                dlg.dispose();
            } catch (NumberFormatException ex) {
                showMessage("Invalid price/cost values.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dlg.dispose());

        dlg.add(content);
        dlg.setVisible(true);
    }

    private void exportInventoryToCSV() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save Inventory as CSV");
        fc.setSelectedFile(new File("inventory_export_" + System.currentTimeMillis() + ".csv"));
        fc.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        int result = fc.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = fc.getSelectedFile();
        if (!file.getName().endsWith(".csv")) file = new File(file.getAbsolutePath() + ".csv");

        List<Product> products = productCatalog.getAllProducts();
        SortingEngine.mergeSort(products, Comparator.comparing(p -> p.name), 0, products.size() - 1);

        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("Product ID,Name,Category,Cost Price (Rs.),Sale Price (Rs.),Margin (%),Stock Qty,Low Stock Threshold,Status");
            for (Product p : products) {
                String status = p.quantity == 0 ? "OUT" : p.isLowStock() ? "LOW" : "OK";
                pw.printf("\"%s\",\"%s\",\"%s\",%.2f,%.2f,%.1f,%d,%d,%s%n",
                        p.id, p.name, p.category,
                        p.cost, p.price, p.getMargin(),
                        p.quantity, p.lowStockThreshold, status);
            }
            pw.println();
            pw.println("Exported on," + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pw.println("Total Products," + products.size());
            showMessage("Inventory exported successfully to:\n" + file.getAbsolutePath(),
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showMessage("Failed to export CSV: " + ex.getMessage(), "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================================================
    //  TRANSACTIONS PANEL (unchanged)
    // ============================================================
    private JPanel buildTransactionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(BG_DARK);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Transaction History");
        title.setFont(new Font("Serif", Font.BOLD, 26));
        title.setForeground(TEXT_PRIMARY);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        JButton refreshBtn = createPrimaryButton("Refresh",       ACCENT_BLUE);
        JButton viewLatest = createPrimaryButton("Latest First",  ACCENT_GREEN);
        JButton viewOldest = createPrimaryButton("Oldest First",  ACCENT_PURPLE);
        toolbar.add(refreshBtn);
        toolbar.add(viewLatest);
        toolbar.add(viewOldest);

        String[] cols = {"Invoice ID", "Customer", "Phone", "Items", "Subtotal", "GST", "Total", "Payment", "Date/Time"};
        txTableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = createStyledTable(txTableModel);
        table.setRowHeight(30);
        JScrollPane scroll = createStyledScrollPane(table);

        refreshTransactionTable();

        viewLatest.addActionListener(e -> {
            txTableModel.setRowCount(0);
            for (Invoice inv : txHistory.toList()) addTxRow(inv);
        });

        viewOldest.addActionListener(e -> {
            txTableModel.setRowCount(0);
            for (Invoice inv : txHistory.toReversedList()) addTxRow(inv);
        });

        refreshBtn.addActionListener(e -> refreshTransactionTable());

        JPanel summaryCard = createCard("Transaction Summary");
        summaryCard.setLayout(new FlowLayout(FlowLayout.LEFT, 24, 8));
        summaryCard.setPreferredSize(new Dimension(0, 80));

        List<Invoice> all   = txHistory.toList();
        double totalRev     = all.stream().mapToDouble(i -> i.total).sum();
        long cardCount      = all.stream().filter(i -> "Card".equals(i.paymentMethod)).count();
        long cashCount      = all.stream().filter(i -> "Cash".equals(i.paymentMethod)).count();
        long upiCount       = all.stream().filter(i -> "UPI".equals(i.paymentMethod)).count();

        summaryCard.add(makeSummaryLabel("Total Transactions: " + all.size(), ACCENT_BLUE));
        summaryCard.add(makeSummaryLabel(String.format("Total Revenue: Rs.%.2f", totalRev), ACCENT_GREEN));
        summaryCard.add(makeSummaryLabel("Card: " + cardCount,  ACCENT_PURPLE));
        summaryCard.add(makeSummaryLabel("Cash: " + cashCount,  ACCENT_ORANGE));
        summaryCard.add(makeSummaryLabel("UPI: "  + upiCount,   ACCENT_BLUE));

        JPanel mid = new JPanel(new BorderLayout(0, 8));
        mid.setOpaque(false);
        mid.add(toolbar,     BorderLayout.NORTH);
        mid.add(scroll,      BorderLayout.CENTER);
        mid.add(summaryCard, BorderLayout.SOUTH);

        panel.add(title, BorderLayout.NORTH);
        panel.add(mid,   BorderLayout.CENTER);
        return panel;
    }

    private void refreshTransactionTable() {
        if (txTableModel == null) return;
        txTableModel.setRowCount(0);
        for (Invoice inv : txHistory.toList()) addTxRow(inv);
    }

    private void addTxRow(Invoice inv) {
        txTableModel.addRow(new Object[]{
            inv.invoiceId, inv.customerName, inv.customerPhone,
            inv.items.size(),
            String.format("Rs.%.2f", inv.subtotal),
            String.format("Rs.%.2f", inv.tax),
            String.format("Rs.%.2f", inv.total),
            inv.paymentMethod,
            inv.createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
        });
    }

    private JLabel makeSummaryLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(color);
        return lbl;
    }

    // ============================================================
    //  UI HELPERS
    // ============================================================
    private JPanel createCard(String headerText) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        if (headerText != null && !headerText.isEmpty()) {
            JLabel header = new JLabel(headerText);
            header.setFont(new Font("SansSerif", Font.BOLD, 12));
            header.setForeground(ACCENT_BLUE);
            header.setBorder(new EmptyBorder(0, 0, 10, 0));
            card.add(header);
        }
        return card;
    }

    private JButton createNavButton(String text, boolean active) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(active ? TEXT_PRIMARY : TEXT_SECONDARY);
        btn.setBackground(active ? new Color(30, 44, 76) : BG_SIDEBAR);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setForeground(TEXT_PRIMARY); }
            @Override public void mouseExited(MouseEvent e)  { btn.setForeground(TEXT_SECONDARY); }
        });
        return btn;
    }

    private JButton createPrimaryButton(String text, Color color) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())       g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 50));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(color);
        btn.setBackground(new Color(0,0,0,0));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setPreferredSize(new Dimension(120, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(placeholder) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                super.paintComponent(g);
            }
        };
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_BLUE);
        field.setBackground(INPUT_BG);
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(8, 12, 8, 12));
        field.setPreferredSize(new Dimension(0, 38));
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) field.setText("");
            }
        });
        return field;
    }

    private void stylePasswordField(JPasswordField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(ACCENT_BLUE);
        field.setBackground(INPUT_BG);
        field.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 12, 8, 12)));
        field.setPreferredSize(new Dimension(0, 42));
    }

    private void styleComboBox(JComboBox<?> combo) {
        combo.setBackground(INPUT_BG);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        combo.setPreferredSize(new Dimension(0, 38));
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setBackground(INPUT_BG);
        spinner.setForeground(TEXT_PRIMARY);
        spinner.getEditor().getComponent(0).setBackground(INPUT_BG);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setForeground(TEXT_PRIMARY);
        ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField().setCaretColor(ACCENT_BLUE);
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int col) {
                Component c = super.prepareRenderer(renderer, row, col);
                if (isRowSelected(row)) c.setBackground(new Color(30, 50, 90));
                else c.setBackground(row % 2 == 0 ? BG_CARD : new Color(16, 22, 38));
                c.setForeground(TEXT_PRIMARY);
                return c;
            }
        };
        table.setBackground(BG_CARD);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_COLOR);
        table.setRowHeight(28);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setSelectionBackground(new Color(30, 50, 90));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(20, 30, 55));
        header.setForeground(ACCENT_BLUE);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        return table;
    }

    private JScrollPane createStyledScrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(BG_CARD);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        scroll.getVerticalScrollBar().setBackground(BG_CARD);
        scroll.getHorizontalScrollBar().setBackground(BG_CARD);
        return scroll;
    }

    private void showMessage(String msg, String title, int type) {
        JOptionPane.showMessageDialog(this, msg, title, type);
    }

    // ============================================================
    //  ENTRY POINT
    // ============================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("OptionPane.background",        new Color(18, 24, 42));
            UIManager.put("Panel.background",             new Color(18, 24, 42));
            UIManager.put("OptionPane.messageForeground", new Color(230, 236, 255));
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(BillingApp::new);
    }
}
