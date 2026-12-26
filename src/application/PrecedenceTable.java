package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class PrecedenceTable {

    private class RuleNode {
        OperatorRule rule;
        RuleNode next;

        RuleNode(OperatorRule rule) {
            this.rule = rule;
            this.next = null;
        }
    }

    private RuleNode head;

    public PrecedenceTable() {
        head = null;
    }

    public void clear() {
        head = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void addOrUpdate(String operator, int priority) {
        if (operator == null) {
            return;
        }

        operator = operator.trim();
        if (operator.length() == 0) {
            return;
        }

        RuleNode temp = head;

        while (temp != null) {
            if (temp.rule.getOperator().equals(operator)) {
                temp.rule.setPriority(priority);
                return;
            }
            temp = temp.next;
        }

        OperatorRule newRule = new OperatorRule(operator, priority);
        RuleNode newNode = new RuleNode(newRule);

        if (head == null) {
            head = newNode;
        } else {
            RuleNode last = head;
            while (last.next != null) {
                last = last.next;
            }
            last.next = newNode;
        }
    }

    public boolean remove(String operator) {
        if (operator == null || head == null) {
            return false;
        }

        operator = operator.trim();

        if (head.rule.getOperator().equals(operator)) {
            head = head.next;
            return true;
        }

        RuleNode prev = head;
        RuleNode current = head.next;

        while (current != null) {
            if (current.rule.getOperator().equals(operator)) {
                prev.next = current.next;
                return true;
            }
            prev = current;
            current = current.next;
        }

        return false;
    }

    public int getPriority(String operator) {
        if (operator == null) {
            return -1;
        }

        operator = operator.trim();
        RuleNode temp = head;

        while (temp != null) {
            if (temp.rule.getOperator().equals(operator)) {
                return temp.rule.getPriority();
            }
            temp = temp.next;
        }

        return -1;
    }

    public boolean contains(String operator) {
        return getPriority(operator) != -1;
    }

    public boolean loadFromFile(String filePath) {
        clear();

        BufferedReader reader = null;

        try {
            reader = new BufferedReader(new FileReader(filePath));
            String line;

            while ((line = reader.readLine()) != null) {
                parseRuleLine(line);
            }

            return true;
        } catch (IOException e) {
            return false;
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                // ignore
            }
        }
    }

    private void parseRuleLine(String line) {
        if (line == null || line.trim().length() == 0) {
            return;
        }

        String token = "";
        CursorLinkedList items = new CursorLinkedList();

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (Character.isWhitespace(ch)) {
                if (!token.equals("")) {
                    items.insertLast(token);
                    token = "";
                }
            } else {
                token += ch;
            }
        }

        if (!token.equals("")) {
            items.insertLast(token);
        }

        if (items.size() < 2) {
            return;
        }

        String priorityToken = null;
        items.resetCursor();
        while (items.hasCursor()) {
            priorityToken = items.getCursorData();
            items.moveCursorNext();
        }

        if (priorityToken == null || !isInteger(priorityToken)) {
            return;
        }

        int priority = Integer.parseInt(priorityToken);

        items.resetCursor();
        int count = items.size();
        int index = 0;

        while (items.hasCursor()) {
            String current = items.getCursorData();

            if (index < count - 1) {
                addOrUpdate(current, priority);
            }

            index++;
            items.moveCursorNext();
        }
    }

    private boolean isInteger(String text) {
        if (text == null || text.length() == 0) {
            return false;
        }

        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }

        return true;
    }
}