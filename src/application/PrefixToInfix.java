package application;

public class PrefixToInfix {

    public String convert(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return "";
        }

        Stack stack = new Stack();
        String token = "";

        for (int i = expression.length() - 1; i >= 0; i--) {
            char current = expression.charAt(i);

            if (current == ' ') {
                if (!token.equals("")) {
                    stack.push(reverseWord(token));
                    token = "";
                }
                continue;
            }

            if (isOperator(current)) {
                if (!token.equals("")) {
                    stack.push(reverseWord(token));
                    token = "";
                }

                String left = stack.pop();
                String right = stack.pop();

                if (left == null || right == null) {
                    return "Error: Invalid prefix expression";
                }

                String newExpr = "( " + left + " " + current + " " + right + " )";
                stack.push(newExpr);
            } else {
                token = current + token;
            }
        }

        if (!token.equals("")) {
            stack.push(reverseWord(token));
        }

        if (stack.size() != 1) {
            return "Error: Invalid prefix expression";
        }

        return stack.pop();
    }

    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^';
    }

    private String reverseWord(String word) {
        String result = "";

        for (int i = word.length() - 1; i >= 0; i--) {
            result += word.charAt(i);
        }

        return result;
    }
}