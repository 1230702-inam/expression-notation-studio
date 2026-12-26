package application;

public class CustomNotationManager {

    private CustomDataManager dataManager;
    private CustomValidator validator;
    private CustomConverter converter;

    public CustomNotationManager() {
        dataManager = new CustomDataManager();
        validator = new CustomValidator(dataManager.getDomainTable(), dataManager.getPrecedenceTable());
        converter = new CustomConverter(dataManager.getDomainTable(), dataManager.getPrecedenceTable());
    }

    public CustomDataManager getDataManager() {
        return dataManager;
    }

    public String validateInfix(String expression) {
        return validator.validateInfix(expression);
    }

    public String validatePostfix(String expression) {
        return validator.validatePostfix(expression);
    }

    public String validatePrefix(String expression) {
        return validator.validatePrefix(expression);
    }

    public String infixToPostfix(String expression) {
        return converter.infixToPostfix(expression);
    }

    public String infixToPrefix(String expression) {
        return converter.infixToPrefix(expression);
    }

    public String postfixToInfix(String expression) {
        return converter.postfixToInfix(expression);
    }

    public String prefixToInfix(String expression) {
        return converter.prefixToInfix(expression);
    }

    public boolean loadDomainFromFile(String path) {
        return dataManager.loadDomainFromFile(path);
    }

    public boolean loadPrecedenceFromFile(String path) {
        return dataManager.loadPrecedenceFromFile(path);
    }

    public void applyDomainFromText(String text) {
        dataManager.applyDomainFromText(text);
    }

    public void applyPrecedenceFromText(String text) {
        dataManager.applyPrecedenceFromText(text);
    }

    public void addOperand(String operand) {
        dataManager.addOperand(operand);
    }

    public boolean removeOperand(String operand) {
        return dataManager.removeOperand(operand);
    }

    public void addOrUpdateRule(String operator, int priority) {
        dataManager.addOrUpdateRule(operator, priority);
    }

    public boolean removeRule(String operator) {
        return dataManager.removeRule(operator);
    }

    public void clearAll() {
        dataManager.clearAll();
    }
}