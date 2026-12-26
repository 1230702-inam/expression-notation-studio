package application;

public class CustomValidator {

    private SyntaxValidator syntaxValidator;
    private DomainTable domainTable;
    private PrecedenceTable precedenceTable;

    public CustomValidator(DomainTable domainTable, PrecedenceTable precedenceTable) {
        this.syntaxValidator = new SyntaxValidator();
        this.domainTable = domainTable;
        this.precedenceTable = precedenceTable;
    }

    public String validateInfix(String expression) {
        if (syntaxValidator.isEmptyExpression(expression)) {
            return "Empty expression";
        }

        CursorLinkedList tokens = tokenize(expression);
        if (tokens.isEmpty()) {
            return "Empty expression";
        }

        int balance = 0;
        boolean expectOperand = true;

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            String token = tokens.getCursorData();

            if ("(".equals(token)) {
                if (!expectOperand) {
                    return "Missing operator before '('";
                }
                balance++;
                expectOperand = true;
            } else if (")".equals(token)) {
                if (expectOperand) {
                    return "Missing operand before ')'";
                }
                balance--;
                if (balance < 0) {
                    return "Mismatched parentheses";
                }
                expectOperand = false;
            } else if (precedenceTable.contains(token)) {
                if (expectOperand) {
                    return "Missing operand before operator: " + token;
                }
                expectOperand = true;
            } else {
                if (!domainTable.contains(token)) {
                    return "Invalid operand: " + token;
                }
                if (!expectOperand) {
                    return "Missing operator before operand: " + token;
                }
                expectOperand = false;
            }

            tokens.moveCursorNext();
        }

        if (balance != 0) {
            return "Mismatched parentheses";
        }

        if (expectOperand) {
            return "Expression ends with operator";
        }

        return null;
    }

    public String validatePostfix(String expression) {
        if (syntaxValidator.isEmptyExpression(expression)) {
            return "Empty expression";
        }

        CursorLinkedList tokens = tokenize(expression);
        if (tokens.isEmpty()) {
            return "Empty expression";
        }

        int depth = 0;

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            String token = tokens.getCursorData();

            if (precedenceTable.contains(token)) {
                if (depth < 2) {
                    return "Invalid postfix expression";
                }
                depth--;
            } else {
                if (!domainTable.contains(token)) {
                    return "Invalid operand: " + token;
                }
                depth++;
            }

            tokens.moveCursorNext();
        }

        if (depth != 1) {
            return "Invalid postfix expression";
        }

        return null;
    }

    public String validatePrefix(String expression) {
        if (syntaxValidator.isEmptyExpression(expression)) {
            return "Empty expression";
        }

        CursorLinkedList tokens = tokenize(expression);
        if (tokens.isEmpty()) {
            return "Empty expression";
        }

        Stack reverse = new Stack();
        tokens.resetCursor();

        while (tokens.hasCursor()) {
            reverse.push(tokens.getCursorData());
            tokens.moveCursorNext();
        }

        int depth = 0;

        while (!reverse.isEmpty()) {
            String token = reverse.pop();

            if (precedenceTable.contains(token)) {
                if (depth < 2) {
                    return "Invalid prefix expression";
                }
                depth--;
            } else {
                if (!domainTable.contains(token)) {
                    return "Invalid operand: " + token;
                }
                depth++;
            }
        }

        if (depth != 1) {
            return "Invalid prefix expression";
        }

        return null;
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
            } else if (ch == '(' || ch == ')' || isSymbolOperator(ch)) {
                if (!token.equals("")) {
                    tokens.insertLast(token);
                    token = "";
                }
                tokens.insertLast(String.valueOf(ch));
            } else {
                token += ch;
            }
        }

        if (!token.equals("")) {
            tokens.insertLast(token);
        }

        return tokens;
    }

    private boolean isSymbolOperator(char ch) {
        if (Character.isLetterOrDigit(ch)) {
            return false;
        }

        if (ch == '(' || ch == ')' || ch == '_' || ch == '.') {
            return false;
        }

        return !Character.isWhitespace(ch);
    }
}