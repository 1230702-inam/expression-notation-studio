package application;

public class CustomConverter {

    private DomainTable domainTable;
    private PrecedenceTable precedenceTable;
    private CustomValidator validator;

    public CustomConverter(DomainTable domainTable, PrecedenceTable precedenceTable) {
        this.domainTable = domainTable;
        this.precedenceTable = precedenceTable;
        this.validator = new CustomValidator(domainTable, precedenceTable);
    }

    public String infixToPostfix(String expression) {
        String error = validator.validateInfix(expression);
        if (error != null) {
            return "Error: " + error;
        }

        CursorLinkedList tokens = tokenize(expression);
        Stack stack = new Stack();
        StringBuilder result = new StringBuilder();

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            String token = tokens.getCursorData();

            if (domainTable.contains(token)) {
                result.append(token).append(' ');
            } else if ("(".equals(token)) {
                stack.push(token);
            } else if (")".equals(token)) {
                while (!stack.isEmpty() && !"(".equals(stack.peek())) {
                    result.append(stack.pop()).append(' ');
                }
                if (!stack.isEmpty() && "(".equals(stack.peek())) {
                    stack.pop();
                }
            } else if (precedenceTable.contains(token)) {
                while (!stack.isEmpty()
                        && precedenceTable.contains(stack.peek())
                        && precedenceTable.getPriority(stack.peek()) >= precedenceTable.getPriority(token)) {
                    result.append(stack.pop()).append(' ');
                }
                stack.push(token);
            } else {
                return "Error: Invalid token: " + token;
            }

            tokens.moveCursorNext();
        }

        while (!stack.isEmpty()) {
            String top = stack.pop();
            if ("(".equals(top) || ")".equals(top)) {
                return "Error: Mismatched parentheses";
            }
            result.append(top).append(' ');
        }

        return result.toString().trim();
    }

    public String infixToPrefix(String expression) {
        String reversed = reverseInfix(expression);
        String postfix = infixToPostfix(reversed);

        if (postfix.startsWith("Error:")) {
            return postfix;
        }

        return reverseTokenString(postfix);
    }

    public String postfixToInfix(String expression) {
        String error = validator.validatePostfix(expression);
        if (error != null) {
            return "Error: " + error;
        }

        CursorLinkedList tokens = tokenize(expression);
        Stack stack = new Stack();

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            String token = tokens.getCursorData();

            if (domainTable.contains(token)) {
                stack.push(token);
            } else if (precedenceTable.contains(token)) {
                String right = stack.pop();
                String left = stack.pop();

                if (left == null || right == null) {
                    return "Error: Invalid postfix expression";
                }

                stack.push("( " + left + " " + token + " " + right + " )");
            } else {
                return "Error: Invalid token: " + token;
            }

            tokens.moveCursorNext();
        }

        if (stack.size() != 1) {
            return "Error: Invalid postfix expression";
        }

        return stack.pop();
    }

    public String prefixToInfix(String expression) {
        String error = validator.validatePrefix(expression);
        if (error != null) {
            return "Error: " + error;
        }

        CursorLinkedList tokens = tokenize(expression);
        Stack reverse = new Stack();

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            reverse.push(tokens.getCursorData());
            tokens.moveCursorNext();
        }

        Stack stack = new Stack();

        while (!reverse.isEmpty()) {
            String token = reverse.pop();

            if (domainTable.contains(token)) {
                stack.push(token);
            } else if (precedenceTable.contains(token)) {
                String left = stack.pop();
                String right = stack.pop();

                if (left == null || right == null) {
                    return "Error: Invalid prefix expression";
                }

                stack.push("( " + left + " " + token + " " + right + " )");
            } else {
                return "Error: Invalid token: " + token;
            }
        }

        if (stack.size() != 1) {
            return "Error: Invalid prefix expression";
        }

        return stack.pop();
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

    private String reverseInfix(String expression) {
        CursorLinkedList tokens = tokenize(expression);
        Stack stack = new Stack();

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            String token = tokens.getCursorData();

            if ("(".equals(token)) {
                stack.push(")");
            } else if (")".equals(token)) {
                stack.push("(");
            } else {
                stack.push(token);
            }

            tokens.moveCursorNext();
        }

        StringBuilder reversed = new StringBuilder();

        while (!stack.isEmpty()) {
            reversed.append(stack.pop()).append(' ');
        }

        return reversed.toString().trim();
    }

    private String reverseTokenString(String expression) {
        CursorLinkedList tokens = tokenize(expression);
        Stack stack = new Stack();

        tokens.resetCursor();
        while (tokens.hasCursor()) {
            stack.push(tokens.getCursorData());
            tokens.moveCursorNext();
        }

        StringBuilder result = new StringBuilder();

        while (!stack.isEmpty()) {
            result.append(stack.pop()).append(' ');
        }

        return result.toString().trim();
    }
}