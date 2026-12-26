package application;

public class OperatorRule {

    // لتخزين رمز الـ operator
    private String operator;
    // لتخزين الأولوية تبعته
    private int priority;

    public OperatorRule() {
        this.operator = "";
        this.priority = 0;
    }

    public OperatorRule(String operator, int priority) {
        this.operator = operator;
        this.priority = priority;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }
}