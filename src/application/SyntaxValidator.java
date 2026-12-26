package application;

public class SyntaxValidator {

    // التحقق إذا كان التعبير فارغ
    public boolean isEmptyExpression(String expression) {
        return expression == null || expression.trim().isEmpty();
    }

    // التحقق من توازن الأقواس
    public boolean hasBalancedParentheses(String expression) {
        if (isEmptyExpression(expression)) {
            return false;
        }

        Stack stack = new Stack();

        for (int i = 0; i < expression.length(); i++) {
            char ch = expression.charAt(i);

            if (ch == '(') {
                stack.push("(");
            } else if (ch == ')') {
                if (stack.isEmpty()) {
                    return false;
                }
                stack.pop();
            }
        }

        return stack.isEmpty();
    }
}