package application;

public class PostfixToInfix {

    public String convert(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "";
        }

        Stack stack = new Stack();
        String token = "";

        for (int i = 0; i < expression.length(); i++) {
            char current = expression.charAt(i);

            if (current == ' ') {
                if (!token.equals("")) {
                    stack.push(token);
                    token = "";
                }
                continue;
            }

            if (isOperator(current)) {
                if (!token.equals("")) {
                    stack.push(token);
                    token = "";
                }

                String right = stack.pop();
                String left = stack.pop();

                if (left == null || right == null) {
                    return "Error: Invalid postfix expression";
                }

                String newExpr = "( " + left + " " + current + " " + right + " )";
                stack.push(newExpr);
            } else {
                token += current;
            }
        }

        if (!token.equals("")) {
            stack.push(token);
        }

        if (stack.size() != 1) {
            return "Error: Invalid postfix expression";
        }

        return stack.pop();
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^';
    }
}