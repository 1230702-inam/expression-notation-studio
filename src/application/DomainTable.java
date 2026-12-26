package application;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DomainTable {
    private CursorLinkedList domainList;

    public DomainTable() {
        domainList = new CursorLinkedList();
    }

    public void clear() {
        domainList.clear();
    }

    public boolean isEmpty() {
        return domainList.isEmpty();
    }

    public int size() {
        return domainList.size();
    }

    public void add(String item) {
        if (item == null) {
            return;
        }

        item = item.trim();
        if (item.length() == 0) {
            return;
        }

        if (!contains(item)) {
            domainList.insertLast(item);
        }
    }

    public boolean remove(String item) {
        if (item == null) {
            return false;
        }

        return domainList.remove(item.trim());
    }

    public boolean contains(String item) {
        if (item == null) {
            return false;
        }

        item = item.trim();

        domainList.resetCursor();
        while (domainList.hasCursor()) {
            String current = domainList.getCursorData();
            if (current != null && current.equals(item)) {
                return true;
            }
            domainList.moveCursorNext();
        }

        return false;
    }

    public boolean loadFromFile(String filePath) {
        clear();

        BufferedReader reader = null;

        try {
            reader = new BufferedReader(new FileReader(filePath));
            String line;

            while ((line = reader.readLine()) != null) {
                readLineItems(line);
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

    private void readLineItems(String line) {
        if (line == null) {
            return;
        }

        String token = "";

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (Character.isWhitespace(ch)) {
                if (!token.equals("")) {
                    add(token);
                    token = "";
                }
            } else {
                token += ch;
            }
        }

        if (!token.equals("")) {
            add(token);
        }
    }
}