package application;

public class CustomDataManager {

    private DomainTable domainTable;
    private PrecedenceTable precedenceTable;
    private FileManager fileManager;

    public CustomDataManager() {
        domainTable = new DomainTable();
        precedenceTable = new PrecedenceTable();
        fileManager = new FileManager();
    }

    public DomainTable getDomainTable() {
        return domainTable;
    }

    public PrecedenceTable getPrecedenceTable() {
        return precedenceTable;
    }

    public void clearAll() {
        domainTable.clear();
        precedenceTable.clear();
    }

    public boolean loadDomainFromFile(String path) {
        String content = fileManager.readFile(path);
        if (content == null) {
            return false;
        }

        domainTable.clear();
        parseDomainText(content);
        return true;
    }

    public boolean loadPrecedenceFromFile(String path) {
        String content = fileManager.readFile(path);
        if (content == null) {
            return false;
        }

        precedenceTable.clear();
        parsePrecedenceText(content);
        return true;
    }

    public void applyDomainFromText(String text) {
        domainTable.clear();
        parseDomainText(text);
    }

    public void applyPrecedenceFromText(String text) {
        precedenceTable.clear();
        parsePrecedenceText(text);
    }

    public void addOperand(String operand) {
        domainTable.add(operand);
    }

    public boolean removeOperand(String operand) {
        return domainTable.remove(operand);
    }

    public void addOrUpdateRule(String operator, int priority) {
        precedenceTable.addOrUpdate(operator, priority);
    }

    public boolean removeRule(String operator) {
        return precedenceTable.remove(operator);
    }

    private void parseDomainText(String text) {
        if (text == null) {
            return;
        }

        String token = "";

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (Character.isWhitespace(ch)) {
                if (!token.equals("")) {
                    domainTable.add(token);
                    token = "";
                }
            } else {
                token += ch;
            }
        }

        if (!token.equals("")) {
            domainTable.add(token);
        }
    }

    private void parsePrecedenceText(String text) {
        if (text == null) {
            return;
        }

        String line = "";

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (ch == '\n') {
                handlePrecedenceLine(line);
                line = "";
            } else if (ch != '\r') {
                line += ch;
            }
        }

        if (!line.equals("")) {
            handlePrecedenceLine(line);
        }
    }

    private void handlePrecedenceLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return;
        }

        CursorLinkedList tokens = tokenize(line);
        if (tokens.size() < 2) {
            return;
        }

        String lastToken = null;
        tokens.resetCursor();

        while (tokens.hasCursor()) {
            lastToken = tokens.getCursorData();
            tokens.moveCursorNext();
        }

        if (lastToken == null || !isInteger(lastToken)) {
            return;
        }

        int priority = Integer.parseInt(lastToken);

        tokens.resetCursor();
        int index = 0;
        int count = tokens.size();

        while (tokens.hasCursor()) {
            String token = tokens.getCursorData();
            if (index < count - 1) {
                precedenceTable.addOrUpdate(token, priority);
            }
            index++;
            tokens.moveCursorNext();
        }
    }

    private CursorLinkedList tokenize(String expression) {
        CursorLinkedList tokens = new CursorLinkedList();

        if (expression == null) {
            return tokens;
        }

        String token = "";

        for (int i = 0; i < expression.length(); i++) {
            char ch = expression.charAt(i);

            if (Character.isWhitespace(ch)) {
                if (!token.equals("")) {
                    tokens.insertLast(token);
                    token = "";
                }
            } else {
                token += ch;
            }
        }

        if (!token.equals("")) {
            tokens.insertLast(token);
        }

        return tokens;
    }

    private boolean isInteger(String text) {
        if (text == null || text.trim().isEmpty()) {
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