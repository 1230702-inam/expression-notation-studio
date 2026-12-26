package application;

//anaam hamaye
public class ExpressionEvaluator {

    public String evaluatePostfix(String expression) {
    	
        if (expression == null || expression.trim().isEmpty()) {
            return "Error: Empty expression";
        }
        Stack stack = new Stack();
        StringBuilder token = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char current = expression.charAt(i);

            if (Character.isWhitespace(current)) {
                if (!flushToken(stack, token)) {
                    return "Error: Invalid numeric value: " + token.toString();
                }
                continue;
            }
            if (isOperator(current)) {
                if (!flushToken(stack, token)) {
                    return "Error: Invalid numeric value: " + token.toString();
                }

                String rightText = stack.pop();
                String leftText = stack.pop();

                if (leftText == null || rightText == null) {
                    return "Error: Invalid postfix expression";
                }

                double left;
                double right;

                try {
                    left = Double.parseDouble(leftText);
                    right = Double.parseDouble(rightText);
                } catch (Exception e) {
                    return "Error: Invalid numeric value";
                }

                double result = applyOperator(left, right, current);
                if (Double.isNaN(result)) {
                    return "Error: Division by zero";
                }

                stack.push(formatNumber(result));
            } else {
                token.append(current);
            }
        }

        if (!flushToken(stack, token)) {
            return "Error: Invalid numeric value: " + token.toString();
        }

        if (stack.size() != 1) {
            return "Error: Invalid postfix expression";
        }

        return stack.pop();
    }

    // فحص إذا كانت الإشارة operator
    private boolean isOperator(char ch) {
        return ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '^';
    }

    // تفريغ token إلى الستاك إذا كان رقم صحيح
    private boolean flushToken(Stack stack, StringBuilder token) {
        if (token.length() == 0) {
            return true;
        }

        String value = token.toString();
        token.setLength(0);

        if (!isNumeric(value)) {
            return false;
        }

        stack.push(value);
        return true;
    }

    // تطبيق العملية الحسابية
    private double applyOperator(double left, double right, char operator) {
        if (operator == '+') {
            return left + right;
        }
        else if (operator == '-') {
            return left - right;
        } 
        else if (operator == '*') {
            return left * right;
        } 
        else if (operator == '/') {
            if (right == 0) {
                return Double.NaN;
            }
            return left / right;
        } 
        else {
            return Math.pow(left, right);
        }
    }

    // التأكد أن القيمة رقمية
    private boolean isNumeric(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // إزالة .0 إذا كان الرقم صحيح
    private String formatNumber(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}