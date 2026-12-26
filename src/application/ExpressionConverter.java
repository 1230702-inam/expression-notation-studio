package application;

public class ExpressionConverter {

    private InfixToPostfix infixToPostfix;
    private InfixToPrefix infixToPrefix;
    private PostfixToInfix postfixToInfix;
    private PrefixToInfix prefixToInfix;

    public ExpressionConverter() {
        infixToPostfix = new InfixToPostfix();
        infixToPrefix = new InfixToPrefix();
        postfixToInfix = new PostfixToInfix();
        prefixToInfix = new PrefixToInfix();
    }

    public String convertInfixToPostfix(String expression) {
        return infixToPostfix.convert(expression);
    }

    public String convertInfixToPrefix(String expression) {
        return infixToPrefix.convert(expression);
    }

    public String convertPostfixToInfix(String expression) {
        return postfixToInfix.convert(expression);
    }

    public String convertPrefixToInfix(String expression) {
        return prefixToInfix.convert(expression);
    }

    public String convert(String expression, String inputType, String outputType) {

        if (expression == null || expression.trim().isEmpty()) {
            return "Error: Empty expression";
        }

        if (inputType == null || outputType == null) {
            return "Error: Invalid conversion request";
        }

        inputType = inputType.trim().toLowerCase();
        outputType = outputType.trim().toLowerCase();

        if (inputType.equals(outputType)) {
            return expression;
        }

        if (inputType.equals("infix") && outputType.equals("postfix")) {
            return convertInfixToPostfix(expression);
        }

        if (inputType.equals("infix") && outputType.equals("prefix")) {
            return convertInfixToPrefix(expression);
        }

        if (inputType.equals("postfix") && outputType.equals("infix")) {
            return convertPostfixToInfix(expression);
        }

        if (inputType.equals("prefix") && outputType.equals("infix")) {
            return convertPrefixToInfix(expression);
        }

        if (inputType.equals("postfix") && outputType.equals("prefix")) {
            return convertPostfixToPrefix(expression);
        }

        if (inputType.equals("prefix") && outputType.equals("postfix")) {
            return convertPrefixToPostfix(expression);
        }

        return "Error: Unsupported conversion";
    }
 // تحويل من postfix إلى prefix
    public String convertPostfixToPrefix(String expression) {
        String infix = convertPostfixToInfix(expression);

        if (infix.startsWith("Error")) {
            return infix;
        }

        return convertInfixToPrefix(infix);
    }

    // تحويل من prefix إلى postfix
    public String convertPrefixToPostfix(String expression) {
        String infix = convertPrefixToInfix(expression);

        if (infix.startsWith("Error")) {
            return infix;
        }

        return convertInfixToPostfix(infix);
    }
}