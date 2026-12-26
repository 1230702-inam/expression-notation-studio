package application;
//Anaam hamayel
public class Stack {
    private final CursorLinkedList list;

    public Stack() {
        list = new CursorLinkedList();
    }

    // التحقق إذا كانت الستاك فاضية
    public boolean isEmpty() {
        return list.isEmpty();
    }

    // إضافة عنصر جديد على قمة الستاك
    public void push(String data) {
        list.insertFirst(data);
    }

    // إزالة ورجاع العنصر الموجود على القمة
    public String pop() {
        return list.removeFirst();
    }

    // عرض العنصر الموجود على القمة بدون حذفه
    public String peek() {
        if (isEmpty()) {
            return null;
        }

        list.resetCursor();
        return list.getCursorData();
    }

    // عدد العناصر داخل الستاك
    public int size() {
        return list.size();
    }

    // تفريغ الستاك بالكامل
    public void clear() {
        list.clear();
    }
}