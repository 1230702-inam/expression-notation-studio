package application;

public class InfixToPrefix {

    public String convert(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "";
        }

        Stack operators = new Stack();
        Stack operands = new Stack();
        StringBuilder token = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char current = expression.charAt(i);

            if (Character.isWhitespace(current)) {
                flushTokenAsOperand(operands, token);
                continue;
            }

            if (current == '(') {
                flushTokenAsOperand(operands, token);
                operators.push("(");
            } else if (current == ')') {
                flushTokenAsOperand(operands, token);

                while (!operators.isEmpty() && !"(".equals(operators.peek())) {
                    if (!reduce(operators, operands)) {
                        return "Error: Invalid infix expression";
                    }
                }

                if (operators.isEmpty() || !"(".equals(operators.peek())) {
                    return "Error: Mismatched parentheses";
                }

                operators.pop();
            } else if (isOperator(current)) {
                flushTokenAsOperand(operands, token);

                while (!operators.isEmpty()
                        && isOperator(operators.peek().charAt(0))
                        && shouldReduceBeforePushing(operators.peek().charAt(0), current)) {
                    if (!reduce(operators, operands)) {
                        return "Error: Invalid infix expression";
                    }
                }

                operators.push(String.valueOf(current));
            } else {
                token.append(current);
            }
        }

        flushTokenAsOperand(operands, token);

        while (!operators.isEmpty()) {
            if ("(".equals(operators.peek())) {
                return "Error: Mismatched parentheses";
            }

            if (!reduce(operators, operands)) {
                return "Error: Invalid infix expression";
            }
        }

        if (operands.size() != 1) {
            return "Error: Invalid infix expression";
        }

        return operands.pop();
    }

    private void flushTokenAsOperand(Stack operands, StringBuilder token) {
        if (token.length() > 0) {
            operands.push(token.toString());
            token.setLength(0);
        }
    }

    private boolean reduce(Stack operators, Stack operands) {
        if (operators.isEmpty() || operands.size() < 2) {
            return false;
        }

        String opText = operators.pop();
        String right = operands.pop();
        String left = operands.pop();

        if (opText == null || right == null || left == null || opText.length() == 0) {
            return false;
        }

        char op = opText.charAt(0);
        String combined = op + " " + left + " " + right;
        operands.push(combined);
        return true;
    }

    private boolean shouldReduceBeforePushing(char topOp, char currentOp) {
        int topPrecedence = precedence(topOp);
        int currentPrecedence = precedence(currentOp);

        if (topPrecedence > currentPrecedence) {
            return true;
        }

        if (topPrecedence < currentPrecedence) {
            return false;
        }

        // عند نفس الأولوية:
        // ^ right-associative، فبنخليها ما تنزل إلا لو كانت أعلى فقط
        if (currentOp == '^') {
            return false;
        }

        // باقي العمليات left-associative
        return true;
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^';
    }

    private int precedence(char op) {
        if (op == '+' || op == '-') {
            return 1;
        }
        if (op == '*' || op == '/') {
            return 2;
        }
        if (op == '^') {
            return 3;
        }
        return 0;
    }
}