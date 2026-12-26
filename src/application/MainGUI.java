package application;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.StringReader;

public class MainGUI extends Application {

    private final ExpressionConverter conventionalConverter = new ExpressionConverter();
    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();
    private final ReportWriter reportWriter = new ReportWriter();
    private final SyntaxValidator syntaxValidator = new SyntaxValidator();
    private final CustomNotationManager customManager = new CustomNotationManager();
    private final FileManager fileManager = new FileManager();

    private final StringBuilder reportLog = new StringBuilder();

    private Stage primaryStage;

    private TextArea expressionArea;
    private TextArea infixOut;
    private TextArea postfixOut;
    private TextArea prefixOut;
    private TextArea evalOut;

    private TextArea domainArea;
    private TextArea precedenceArea;
    private TextArea reportPreview;

    private Label statusLabel;

    private RadioButton customModeBtn;
    private RadioButton conventionalModeBtn;
    private ChoiceBox<String> notationChoice;

    private TextField operandField;
    private TextField operatorField;
    private TextField priorityField;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Notation Conversion System");

        BorderPane root = new BorderPane();
        root.setTop(createHeader());
        root.setCenter(createTabs());
        root.setBottom(createStatusBar());

        Scene scene = new Scene(root, 1220, 860);
        stage.setScene(scene);
        stage.show();

        setStatus("Ready.");
    }

    private VBox createHeader() {
        Label title = new Label("Notation Conversion System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Custom and Conventional Notation Converter");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #e8eefc;");

        VBox header = new VBox(4, title, subtitle);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18));
        header.setStyle(
                "-fx-background-color: linear-gradient(to right, #1f3c88, #2e5aac);" +
                "-fx-border-color: #17306a;" +
                "-fx-border-width: 0 0 2 0;"
        );
        return header;
    }

    private TabPane createTabs() {
        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                createConvertTab(),
                createCustomDataTab(),
                createReportTab()
        );
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        return tabPane;
    }

    private Tab createConvertTab() {
        VBox box = new VBox(16);
        box.setPadding(new Insets(18));
        box.setStyle("-fx-background-color: #f7f9fc;");

        Label sectionTitle = new Label("Conversion");
        sectionTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        customModeBtn = new RadioButton("Custom Notation");
        conventionalModeBtn = new RadioButton("Conventional Notation");

        ToggleGroup modeGroup = new ToggleGroup();
        customModeBtn.setToggleGroup(modeGroup);
        conventionalModeBtn.setToggleGroup(modeGroup);
        conventionalModeBtn.setSelected(true);

        HBox modeBox = new HBox(15, new Label("Mode:"), customModeBtn, conventionalModeBtn);
        modeBox.setAlignment(Pos.CENTER_LEFT);

        notationChoice = new ChoiceBox<>();
        notationChoice.getItems().addAll("Infix", "Postfix", "Prefix");
        notationChoice.setValue("Infix");

        HBox notationBox = new HBox(15, new Label("Input Notation:"), notationChoice);
        notationBox.setAlignment(Pos.CENTER_LEFT);

        expressionArea = new TextArea();
        expressionArea.setPromptText("Enter expression here or load it from a file.");
        expressionArea.setPrefRowCount(4);
        expressionArea.setWrapText(true);

        Button loadExpressionBtn = new Button("Load Expression File");
        Button convertBtn = new Button("Convert");
        Button clearBtn = new Button("Clear");

        styleButton(loadExpressionBtn);
        styleButton(convertBtn);
        styleButton(clearBtn);

        loadExpressionBtn.setOnAction(e -> loadTextFromFileIntoArea(expressionArea));
        convertBtn.setOnAction(e -> handleConvert());
        clearBtn.setOnAction(e -> {
            expressionArea.clear();
            infixOut.clear();
            postfixOut.clear();
            prefixOut.clear();
            evalOut.clear();
            setStatus("Cleared.");
        });

        HBox actions = new HBox(10, loadExpressionBtn, convertBtn, clearBtn);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox inputCard = UiFactory.card("Expression Input", expressionArea);
        inputCard.getChildren().add(actions);

        GridPane outputs = buildOutputsGrid();
        VBox outputCard = UiFactory.card("Results", outputs);

        box.getChildren().addAll(sectionTitle, modeBox, notationBox, inputCard, outputCard);

        return new Tab("Converter", box);
    }

    private Tab createCustomDataTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f7f9fc;");

        Label sectionTitle = new Label("Custom Data");
        sectionTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        domainArea = new TextArea();
        domainArea.setPromptText("Language domain: A B C D ...");
        domainArea.setPrefRowCount(7);
        domainArea.setWrapText(true);

        precedenceArea = new TextArea();
        precedenceArea.setPromptText("Precedence rules:\n+ - 1\n* / 2\n$ 3");
        precedenceArea.setPrefRowCount(7);
        precedenceArea.setWrapText(true);

        operandField = new TextField();
        operandField.setPromptText("Operand");

        operatorField = new TextField();
        operatorField.setPromptText("Operator");

        priorityField = new TextField();
        priorityField.setPromptText("Priority");

        Button loadDomainBtn = new Button("Load Domain File");
        Button applyDomainBtn = new Button("Apply Domain");
        Button addOperandBtn = new Button("Add Operand");
        Button removeOperandBtn = new Button("Remove Operand");
        Button clearDomainBtn = new Button("Clear Domain");

        Button loadPrecBtn = new Button("Load Precedence File");
        Button applyPrecBtn = new Button("Apply Precedence");
        Button addRuleBtn = new Button("Add / Update Rule");
        Button removeRuleBtn = new Button("Remove Rule");
        Button clearPrecBtn = new Button("Clear Rules");

        for (Button b : new Button[]{loadDomainBtn, applyDomainBtn, addOperandBtn, removeOperandBtn, clearDomainBtn,
                loadPrecBtn, applyPrecBtn, addRuleBtn, removeRuleBtn, clearPrecBtn}) {
            styleButton(b);
        }

        loadDomainBtn.setOnAction(e -> loadDomainFromFile());
        applyDomainBtn.setOnAction(e -> applyDomainText());
        addOperandBtn.setOnAction(e -> addOperand());
        removeOperandBtn.setOnAction(e -> removeOperand());
        clearDomainBtn.setOnAction(e -> {
            domainArea.clear();
            customManager.getDataManager().getDomainTable().clear();
            setStatus("Domain cleared.");
        });

        loadPrecBtn.setOnAction(e -> loadPrecedenceFromFile());
        applyPrecBtn.setOnAction(e -> applyPrecedenceText());
        addRuleBtn.setOnAction(e -> addOrUpdateRule());
        removeRuleBtn.setOnAction(e -> removeRule());
        clearPrecBtn.setOnAction(e -> {
            precedenceArea.clear();
            customManager.getDataManager().getPrecedenceTable().clear();
            setStatus("Precedence rules cleared.");
        });

        HBox operandControls = new HBox(10, operandField, addOperandBtn, removeOperandBtn);
        operandControls.setAlignment(Pos.CENTER_LEFT);

        HBox ruleControls = new HBox(10, operatorField, priorityField, addRuleBtn, removeRuleBtn);
        ruleControls.setAlignment(Pos.CENTER_LEFT);

        HBox domainButtons = new HBox(10, loadDomainBtn, applyDomainBtn, clearDomainBtn);
        domainButtons.setAlignment(Pos.CENTER_LEFT);

        HBox precButtons = new HBox(10, loadPrecBtn, applyPrecBtn, clearPrecBtn);
        precButtons.setAlignment(Pos.CENTER_LEFT);

        VBox domainCard = UiFactory.card("Language Domain", domainArea, operandControls, domainButtons);
        VBox precedenceCard = UiFactory.card("Precedence Rules", precedenceArea, ruleControls, precButtons);

        root.getChildren().addAll(sectionTitle, domainCard, precedenceCard);

        return new Tab("Custom Data", root);
    }

    private Tab createReportTab() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(18));
        root.setStyle("-fx-background-color: #f7f9fc;");

        Label sectionTitle = new Label("Report");
        sectionTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        reportPreview = new TextArea();
        reportPreview.setEditable(false);
        reportPreview.setWrapText(true);
        reportPreview.setPrefRowCount(20);

        Button generateBtn = new Button("Generate Report");
        Button clearReportBtn = new Button("Clear Report");
        Button savePreviewBtn = new Button("Save Preview");
        styleButton(generateBtn);
        styleButton(clearReportBtn);
        styleButton(savePreviewBtn);

        generateBtn.setOnAction(e -> generateReport());
        clearReportBtn.setOnAction(e -> {
            reportLog.setLength(0);
            reportPreview.clear();
            setStatus("Report cleared.");
        });
        savePreviewBtn.setOnAction(e -> saveReportPreview());

        HBox buttons = new HBox(10, generateBtn, savePreviewBtn, clearReportBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox card = UiFactory.card("Report Preview", reportPreview, buttons);
        root.getChildren().addAll(sectionTitle, card);

        return new Tab("Report", root);
    }

    private GridPane buildOutputsGrid() {
        infixOut = createOutputArea();
        postfixOut = createOutputArea();
        prefixOut = createOutputArea();
        evalOut = createOutputArea();

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);

        grid.add(labelFor("Infix"), 0, 0);
        grid.add(infixOut, 1, 0);

        grid.add(labelFor("Postfix"), 0, 1);
        grid.add(postfixOut, 1, 1);

        grid.add(labelFor("Prefix"), 0, 2);
        grid.add(prefixOut, 1, 2);

        grid.add(labelFor("Evaluation"), 0, 3);
        grid.add(evalOut, 1, 3);

        ColumnConstraints c1 = new ColumnConstraints();
        c1.setMinWidth(110);
        ColumnConstraints c2 = new ColumnConstraints();
        c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        return grid;
    }

    private TextArea createOutputArea() {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefRowCount(2);
        return area;
    }

    private Label labelFor(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-weight: bold;");
        return label;
    }

    private VBox createStatusBar() {
        statusLabel = new Label("Ready.");
        statusLabel.setStyle("-fx-text-fill: white; -fx-font-size: 13px;");

        HBox bar = new HBox(statusLabel);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 14, 10, 14));
        bar.setStyle("-fx-background-color: #1f3c88;");

        return new VBox(bar);
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    private void styleButton(Button button) {
        button.setStyle(
                "-fx-background-color: #2e5aac;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 10;" +
                "-fx-padding: 8 14 8 14;"
        );
    }


    private void handleConvert() {
        String expression = expressionArea.getText();

        if (syntaxValidator.isEmptyExpression(expression)) {
            showError("Expression is empty.");
            return;
        }

        if (customModeBtn.isSelected()) {
            syncCustomDataFromTextAreas();

            if (customManager.getDataManager().getDomainTable().isEmpty()) {
                showError("Domain is empty.");
                return;
            }

            if (customManager.getDataManager().getPrecedenceTable().isEmpty()) {
                showError("Precedence rules are empty.");
                return;
            }

            handleCustomConversion(expression, notationChoice.getValue());
        } else {
            handleConventionalConversion(expression, notationChoice.getValue());
        }
    }

    private void handleCustomConversion(String expression, String notation) {
        StringBuilder infixResults = new StringBuilder();
        StringBuilder postfixResults = new StringBuilder();
        StringBuilder prefixResults = new StringBuilder();
        StringBuilder evalResults = new StringBuilder();

        boolean foundExpression = false;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new StringReader(expression))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.isEmpty()) {
                    continue;
                }

                foundExpression = true;
                lineNumber++;

                ConversionResult result = convertCustomLine(trimmed, notation);

                appendResultLine(infixResults, lineNumber, result.infix);
                appendResultLine(postfixResults, lineNumber, result.postfix);
                appendResultLine(prefixResults, lineNumber, result.prefix);
                appendResultLine(evalResults, lineNumber, result.evaluation);

                appendReport("Custom", trimmed, result.infix, result.postfix, result.prefix, result.evaluation,
                        result.error == null ? "None" : result.error);
            }
        } catch (IOException e) {
            showError("Could not read expression input.");
            return;
        }

        if (!foundExpression) {
            showError("Expression is empty.");
            return;
        }

        infixOut.setText(infixResults.toString().trim());
        postfixOut.setText(postfixResults.toString().trim());
        prefixOut.setText(prefixResults.toString().trim());
        evalOut.setText(evalResults.toString().trim());

        setStatus("Custom conversion completed.");
    }

    private void handleConventionalConversion(String expression, String notation) {
        StringBuilder infixResults = new StringBuilder();
        StringBuilder postfixResults = new StringBuilder();
        StringBuilder prefixResults = new StringBuilder();
        StringBuilder evalResults = new StringBuilder();

        boolean foundExpression = false;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(new StringReader(expression))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.isEmpty()) {
                    continue;
                }

                foundExpression = true;
                lineNumber++;

                ConversionResult result = convertConventionalLine(trimmed, notation);

                appendResultLine(infixResults, lineNumber, result.infix);
                appendResultLine(postfixResults, lineNumber, result.postfix);
                appendResultLine(prefixResults, lineNumber, result.prefix);
                appendResultLine(evalResults, lineNumber, result.evaluation);

                appendReport("Conventional", trimmed, result.infix, result.postfix, result.prefix, result.evaluation,
                        result.error == null ? "None" : result.error);
            }
        } catch (IOException e) {
            showError("Could not read expression input.");
            return;
        }

        if (!foundExpression) {
            showError("Expression is empty.");
            return;
        }

        infixOut.setText(infixResults.toString().trim());
        postfixOut.setText(postfixResults.toString().trim());
        prefixOut.setText(prefixResults.toString().trim());
        evalOut.setText(evalResults.toString().trim());

        setStatus("Conversion and evaluation completed.");
    }

    private ConversionResult convertCustomLine(String expression, String notation) {
        ConversionResult result = new ConversionResult();

        if ("Infix".equals(notation)) {
            String error = customManager.validateInfix(expression);
            if (error != null) {
                result.error = error;
                result.infix = expression;
                result.postfix = "Error: " + error;
                result.prefix = "Error: " + error;
                result.evaluation = "N/A";
                return result;
            }

            result.infix = expression.trim();
            result.postfix = customManager.infixToPostfix(expression);
            if (isErrorText(result.postfix)) {
                result.error = result.postfix;
                result.prefix = result.postfix;
                result.evaluation = "N/A";
                return result;
            }

            result.prefix = customManager.infixToPrefix(expression);
            if (isErrorText(result.prefix)) {
                result.error = result.prefix;
                result.evaluation = "N/A";
                return result;
            }

            result.evaluation = "N/A";
            return result;
        }

        if ("Postfix".equals(notation)) {
            String error = customManager.validatePostfix(expression);
            if (error != null) {
                result.error = error;
                result.postfix = expression;
                result.infix = "Error: " + error;
                result.prefix = "Error: " + error;
                result.evaluation = "N/A";
                return result;
            }

            result.postfix = expression.trim();
            result.infix = customManager.postfixToInfix(expression);
            if (isErrorText(result.infix)) {
                result.error = result.infix;
                result.prefix = result.infix;
                result.evaluation = "N/A";
                return result;
            }

            result.prefix = customManager.infixToPrefix(result.infix);
            if (isErrorText(result.prefix)) {
                result.error = result.prefix;
                result.evaluation = "N/A";
                return result;
            }

            result.evaluation = "N/A";
            return result;
        }

        String error = customManager.validatePrefix(expression);
        if (error != null) {
            result.error = error;
            result.prefix = expression;
            result.infix = "Error: " + error;
            result.postfix = "Error: " + error;
            result.evaluation = "N/A";
            return result;
        }

        result.prefix = expression.trim();
        result.infix = customManager.prefixToInfix(expression);
        if (isErrorText(result.infix)) {
            result.error = result.infix;
            result.postfix = result.infix;
            result.evaluation = "N/A";
            return result;
        }

        result.postfix = customManager.infixToPostfix(result.infix);
        if (isErrorText(result.postfix)) {
            result.error = result.postfix;
            result.evaluation = "N/A";
            return result;
        }

        result.evaluation = "N/A";
        return result;
    }

    private ConversionResult convertConventionalLine(String expression, String notation) {
        ConversionResult result = new ConversionResult();

        if ("Infix".equals(notation)) {
            if (!syntaxValidator.hasBalancedParentheses(expression)) {
                result.error = "Mismatched parentheses";
                result.infix = expression;
                result.postfix = "Error: Mismatched parentheses";
                result.prefix = "Error: Mismatched parentheses";
                result.evaluation = "Error: Mismatched parentheses";
                return result;
            }

            result.infix = expression.trim();
            result.postfix = conventionalConverter.convertInfixToPostfix(expression);
            if (isErrorText(result.postfix)) {
                result.error = result.postfix;
                result.prefix = result.postfix;
                result.evaluation = result.postfix;
                return result;
            }

            result.prefix = conventionalConverter.convertInfixToPrefix(expression);
            if (isErrorText(result.prefix)) {
                result.error = result.prefix;
                result.evaluation = result.prefix;
                return result;
            }

            result.evaluation = evaluator.evaluatePostfix(result.postfix);
            if (isErrorText(result.evaluation)) {
                result.error = result.evaluation;
            }

            return result;
        }

        if ("Postfix".equals(notation)) {
            result.postfix = expression.trim();
            result.infix = conventionalConverter.convertPostfixToInfix(expression);
            if (isErrorText(result.infix)) {
                result.error = result.infix;
                result.prefix = result.infix;
                result.evaluation = result.infix;
                return result;
            }

            result.prefix = conventionalConverter.convertInfixToPrefix(result.infix);
            if (isErrorText(result.prefix)) {
                result.error = result.prefix;
                result.evaluation = result.prefix;
                return result;
            }

            result.evaluation = evaluator.evaluatePostfix(expression);
            if (isErrorText(result.evaluation)) {
                result.error = result.evaluation;
            }

            return result;
        }

        result.prefix = expression.trim();
        result.infix = conventionalConverter.convertPrefixToInfix(expression);
        if (isErrorText(result.infix)) {
            result.error = result.infix;
            result.postfix = result.infix;
            result.evaluation = result.infix;
            return result;
        }

        result.postfix = conventionalConverter.convertInfixToPostfix(result.infix);
        if (isErrorText(result.postfix)) {
            result.error = result.postfix;
            result.evaluation = result.postfix;
            return result;
        }

        result.evaluation = evaluator.evaluatePostfix(result.postfix);
        if (isErrorText(result.evaluation)) {
            result.error = result.evaluation;
        }

        return result;
    }

    private void appendResultLine(StringBuilder builder, int lineNumber, String value) {
        if (builder.length() > 0) {
            builder.append('\n');
        }

        builder.append('[').append(lineNumber).append("] ").append(safe(value));
    }

    private boolean isErrorText(String text) {
        return text != null && text.trim().startsWith("Error:");
    }

    private static final class ConversionResult {
        private String infix = "";
        private String postfix = "";
        private String prefix = "";
        private String evaluation = "";
        private String error = null;
    }

    private void syncCustomDataFromTextAreas() {
        customManager.applyDomainFromText(domainArea.getText());
        customManager.applyPrecedenceFromText(precedenceArea.getText());
    }

    private void loadDomainFromFile() {
        File file = chooseTextFile();
        if (file == null) {
            return;
        }

        boolean ok = customManager.loadDomainFromFile(file.getAbsolutePath());
        if (!ok) {
            showError("Could not load domain file.");
            return;
        }

        domainArea.setText(fileManager.readFile(file.getAbsolutePath()));
        setStatus("Domain file loaded.");
    }

    private void loadPrecedenceFromFile() {
        File file = chooseTextFile();
        if (file == null) {
            return;
        }

        boolean ok = customManager.loadPrecedenceFromFile(file.getAbsolutePath());
        if (!ok) {
            showError("Could not load precedence file.");
            return;
        }

        precedenceArea.setText(fileManager.readFile(file.getAbsolutePath()));
        setStatus("Precedence file loaded.");
    }

    private void applyDomainText() {
        customManager.applyDomainFromText(domainArea.getText());
        setStatus("Domain applied.");
    }

    private void applyPrecedenceText() {
        customManager.applyPrecedenceFromText(precedenceArea.getText());
        setStatus("Precedence applied.");
    }

    private void addOperand() {
        String operand = operandField.getText() == null ? "" : operandField.getText().trim();
        if (operand.isEmpty()) {
            showError("Enter an operand.");
            return;
        }

        appendTokenToWhitespaceTextArea(domainArea, operand);
        applyDomainText();
        setStatus("Operand added.");
    }

    private void removeOperand() {
        String operand = operandField.getText() == null ? "" : operandField.getText().trim();
        if (operand.isEmpty()) {
            showError("Enter an operand.");
            return;
        }

        domainArea.setText(removeTokenFromWhitespaceText(domainArea.getText(), operand));
        applyDomainText();
        setStatus("Operand removed.");
    }

    private void addOrUpdateRule() {
        String operator = operatorField.getText() == null ? "" : operatorField.getText().trim();
        String priority = priorityField.getText() == null ? "" : priorityField.getText().trim();

        if (operator.isEmpty() || priority.isEmpty()) {
            showError("Enter operator and priority.");
            return;
        }

        if (!isInteger(priority)) {
            showError("Priority must be a number.");
            return;
        }

        precedenceArea.setText(mergeRuleLine(precedenceArea.getText(), operator, priority));
        applyPrecedenceText();
        setStatus("Rule added or updated.");
    }

    private void removeRule() {
        String operator = operatorField.getText() == null ? "" : operatorField.getText().trim();
        if (operator.isEmpty()) {
            showError("Enter an operator.");
            return;
        }

        precedenceArea.setText(removeRuleLine(precedenceArea.getText(), operator));
        applyPrecedenceText();
        setStatus("Rule removed.");
    }

    private void appendTokenToWhitespaceTextArea(TextArea area, String token) {
        String current = area.getText();
        if (current == null || current.trim().isEmpty()) {
            area.setText(token);
        } else {
            area.setText(current.trim() + " " + token);
        }
    }

    private String removeTokenFromWhitespaceText(String text, String token) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();
        String current = "";

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);

            if (Character.isWhitespace(ch)) {
                if (!current.isEmpty()) {
                    if (!current.equals(token)) {
                        if (result.length() > 0) {
                            result.append(' ');
                        }
                        result.append(current);
                    }
                    current = "";
                }
            } else {
                current += ch;
            }
        }

        if (!current.isEmpty() && !current.equals(token)) {
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(current);
        }

        return result.toString();
    }

    private String mergeRuleLine(String text, String operator, String priority) {
        StringBuilder result = new StringBuilder();
        boolean replaced = false;

        try {
            BufferedReader reader = new BufferedReader(new StringReader(text == null ? "" : text));
            String line;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                if (!replaced && lineContainsToken(trimmed, operator)) {
                    result.append(operator).append(" ").append(priority).append('\n');
                    replaced = true;
                } else {
                    result.append(trimmed).append('\n');
                }
            }
        } catch (IOException e) {
            // ignore
        }

        if (!replaced) {
            result.append(operator).append(" ").append(priority).append('\n');
        }

        return result.toString().trim();
    }

    private String removeRuleLine(String text, String operator) {
        StringBuilder result = new StringBuilder();

        try {
            BufferedReader reader = new BufferedReader(new StringReader(text == null ? "" : text));
            String line;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                if (!lineContainsToken(trimmed, operator)) {
                    result.append(trimmed).append('\n');
                }
            }
        } catch (IOException e) {
            // ignore
        }

        return result.toString().trim();
    }

    private boolean lineContainsToken(String line, String token) {
        String current = "";

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);

            if (Character.isWhitespace(ch)) {
                if (!current.isEmpty()) {
                    if (current.equals(token)) {
                        return true;
                    }
                    current = "";
                }
            } else {
                current += ch;
            }
        }

        return !current.isEmpty() && current.equals(token);
    }

    private void loadTextFromFileIntoArea(TextArea area) {
        File file = chooseTextFile();
        if (file == null) {
            return;
        }

        String content = fileManager.readFile(file.getAbsolutePath());
        if (content == null) {
            showError("Could not load file.");
            return;
        }

        area.setText(content.trim());
        setStatus("File loaded.");
    }

    private File chooseTextFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Text File");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));
        return chooser.showOpenDialog(primaryStage);
    }

    private void generateReport() {
        reportPreview.setText(reportLog.toString());
        setStatus("Report generated.");
    }

    private void saveReportPreview() {
        if (reportLog.length() == 0) {
            showError("No report to save.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Report");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

        File file = chooser.showSaveDialog(primaryStage);
        if (file == null) {
            return;
        }

        boolean ok = reportWriter.writeReport(file.getAbsolutePath(), reportLog.toString());
        if (ok) {
            setStatus("Report saved successfully.");
        } else {
            showError("Could not save report.");
        }
    }
    private void appendReport(String mode, String original, String infix, String postfix, String prefix, String evaluation, String error) {
        reportLog.append("Mode: ").append(mode).append('\n');
        reportLog.append("Original Expression: ").append(safe(original)).append('\n');
        reportLog.append("Infix: ").append(safe(infix)).append('\n');
        reportLog.append("Postfix: ").append(safe(postfix)).append('\n');
        reportLog.append("Prefix: ").append(safe(prefix)).append('\n');
        reportLog.append("Evaluation: ").append(safe(evaluation)).append('\n');
        reportLog.append("Error: ").append(safe(error)).append('\n');
        reportLog.append("----------------------------------------").append('\n');

        if (reportPreview != null) {
            reportPreview.setText(reportLog.toString());
        }
    }

    private boolean isInteger(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }

        for (int i = 0; i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    private String safe(String text) {
        return text == null ? "" : text;
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        setStatus(message);
    }

    public static void main(String[] args) {
        launch(args);
    }
}