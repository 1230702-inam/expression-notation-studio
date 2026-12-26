package application;
//anaam hamayel 
public class CursorLinkedList {
    private Node head;
    private Node cursor;
    private int size;

    public CursorLinkedList() {
        head = null;
        cursor = null;
        size = 0;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    public void clear() {
        head = null;
        cursor = null;
        size = 0;
    }

    // إدخال عنصر في بداية القائمة
    public void insertFirst(String data) {
        Node newNode = new Node(data);

        newNode.setNext(head);
        head = newNode;

        // إذا كانت القائمة فاضية قبل الإضافة، نخلي المؤشر على أول عنصر
        if (cursor == null) {
            cursor = head;
        }
        size++;
    }

    // إدخال عنصر في نهاية القائمة
    public void insertLast(String data) {
        Node newNode = new Node(data);

        if (head == null) {
            head = newNode;
            cursor = head;
        } else {
            Node temp = head;
            while (temp.getNext() != null) {
                temp = temp.getNext();
            }
            temp.setNext(newNode);
        }
        size++;
    }

    // حذف أول عنصر وإرجاعه
    public String removeFirst() {
        if (isEmpty()) {
            return null;
        }

        String removedData = head.getData();
        head = head.getNext();
        size--;
        // إذا كانت القائمة صارت فاضية بعد الحذف
        if (head == null) {
            cursor = null;
        } else if (cursor == null) {
            cursor = head;
        }
        return removedData;
    }

    // حذف عنصر معين من القائمة
    public boolean remove(String data) {
        if (isEmpty() || data == null) {
            return false;
        }
        if (head.getData() != null && head.getData().equals(data)) {
            removeFirst();
            return true;
        }
        Node previous = head;
        Node current = head.getNext();

        while (current != null) {
            if (current.getData() != null && current.getData().equals(data)) {
                previous.setNext(current.getNext());
                size--;
                return true;
            }
            previous = current;
            current = current.getNext();
        }

        return false;
    }

    // إعادة المؤشر إلى بداية القائمة
    public void resetCursor() {
        cursor = head;
    }

    public boolean hasCursor() {
        return cursor != null;
    }

    public String getCursorData() {
        if (cursor == null) {
            return null;
        }
        return cursor.getData();
    }

    
    // نقل المؤشر إلى العقدة التالية
    public void moveCursorNext() {
        if (cursor != null) {
            cursor = cursor.getNext();
        }
    }

    
    // إدخال عنصر بعد موقع المؤشر
    public void insertAfterCursor(String data) {
        if (cursor == null) {
            insertFirst(data);
            return;
        }

        Node newNode = new Node(data);
        newNode.setNext(cursor.getNext());
        cursor.setNext(newNode);
        size++;
    }

    // حذف العنصر الذي يأتي بعد المؤشر
    public String removeAfterCursor() {
        if (cursor == null || cursor.getNext() == null) {
            return null;
        }
        Node temp = cursor.getNext();
        String removedData = temp.getData();
        cursor.setNext(temp.getNext());
        size--;
        return removedData;
    }

    // التحقق هل العنصر موجود أم لا
    public boolean contains(String data) {
        Node temp = head;
        while (temp != null) {
            if (temp.getData() != null && temp.getData().equals(data)) {
                return true;
            }
            temp = temp.getNext();
        }
        return false;
    }
}