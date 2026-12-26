package application;

public class InfixToPostfix {

    public String convert(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "";
        }

        Stack stack = new Stack();
        String result = "";
        String token = "";

        for (int i = 0; i < expression.length(); i++) {
            char current = expression.charAt(i);

            if (Character.isWhitespace(current)) {
                if (!token.equals("")) {
                    result += token + " ";
                    token = "";
                }
                continue;
            }

            if (current == '(') {
                if (!token.equals("")) {
                    result += token + " ";
                    token = "";
                }
                stack.push("(");
            }
            else if (current == ')') {
                if (!token.equals("")) {
                    result += token + " ";
                    token = "";
                }

                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    result += stack.pop() + " ";
                }

                if (!stack.isEmpty() && stack.peek().equals("(")) {
                    stack.pop();
                }
            }
            else if (isOperator(current)) {
                if (!token.equals("")) {
                    result += token + " ";
                    token = "";
                }

                while (!stack.isEmpty()
                        && isOperator(stack.peek().charAt(0))
                        && precedence(stack.peek().charAt(0)) >= precedence(current)) {
                    result += stack.pop() + " ";
                }

                stack.push(String.valueOf(current));
            }
            else {
                token += current;
            }
        }

        if (!token.equals("")) {
            result += token + " ";
        }

        while (!stack.isEmpty()) {
            String top = stack.pop();
            if (!top.equals("(")) {
                result += top + " ";
            }
        }

        return result.trim();
    }

    private boolean isOperator(char op) {
        return op == '+' || op == '-' || op == '*' || op == '/' || op == '^';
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