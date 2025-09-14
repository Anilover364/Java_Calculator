package com.example.javacalculator;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.MenuItem;
import java.util.Stack;

public class HelloController {
    @FXML
    private TextField Zadacha;
    @FXML
    private TextField Otvet;

    private StringBuilder expressionBuilder = new StringBuilder();
    private boolean wasEqualsPressed = false;

    @FXML
    protected void ClickOnAction(javafx.event.ActionEvent actionEvent) {
        Button target = (Button) actionEvent.getTarget();
        String buttonText = target.getText();

        if (wasEqualsPressed && !buttonText.equals("=") && !buttonText.equals("C")) {
            expressionBuilder.setLength(0);
            Zadacha.setText("");
            wasEqualsPressed = false;
        }

        switch (buttonText) {
            case "=":
                calculateExpression();
                break;

            case "C":
                expressionBuilder.setLength(0);
                Zadacha.setText("");
                Otvet.setText("");
                wasEqualsPressed = false;
                break;

            case "√":
                expressionBuilder.append("√");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case "SIN":
                expressionBuilder.append("sin(");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case "(":
                expressionBuilder.append("(");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case ")":
                expressionBuilder.append(")");
                Zadacha.setText(expressionBuilder.toString());
                break;

            case ",":
                expressionBuilder.append(".");
                Zadacha.setText(expressionBuilder.toString());
                break;

            default:
                expressionBuilder.append(buttonText);
                Zadacha.setText(expressionBuilder.toString());
                break;
        }
    }

    @FXML
    protected void ClickOnNumber(javafx.event.ActionEvent actionEvent) {
        Button target = (Button) actionEvent.getTarget();
        String number = target.getText();

        if (wasEqualsPressed) {
            expressionBuilder.setLength(0);
            Zadacha.setText("");
            wasEqualsPressed = false;
        }

        expressionBuilder.append(number);
        Zadacha.setText(expressionBuilder.toString());
    }

    private void calculateExpression() {
        try {
            String expression = expressionBuilder.toString();

            // Проверка 1: Пустое выражение
            if (expression.isEmpty()) {
                showError("Введите выражение!");
                return;
            }

            // Проверка 2: Несбалансированные скобки
            if (!areParenthesesBalanced(expression)) {
                showError("Несбалансированные скобки! Проверьте ( и )");
                return;
            }

            // Проверка 3: Скобка после числа без оператора
            if (hasInvalidParentheses(expression)) {
                showError("Перед скобкой должен быть оператор (+, -, *, /)!\nПример: 2*(3+4) вместо 2(3+4)");
                return;
            }

            double result = evaluateExpression(expression);
            Otvet.setText(String.valueOf(result));
            wasEqualsPressed = true;

        } catch (Exception e) {
            showError("Ошибка в выражении: " + e.getMessage());
        }
    }

    // Проверка на несбалансированные скобки
    private boolean areParenthesesBalanced(String expression) {
        int balance = 0;
        for (char c : expression.toCharArray()) {
            if (c == '(') balance++;
            if (c == ')') balance--;
            if (balance < 0) return false; // Закрывающих больше чем открывающих
        }
        return balance == 0; // Все скобки должны быть закрыты
    }

    // Проверка на неправильное использование скобок
    private boolean hasInvalidParentheses(String expression) {
        expression = expression.replaceAll("\\s+", "");

        for (int i = 0; i < expression.length() - 1; i++) {
            char currentChar = expression.charAt(i);
            char nextChar = expression.charAt(i + 1);

            // Если после цифры идет открывающая скобка без оператора
            if (Character.isDigit(currentChar) && nextChar == '(') {
                return true;
            }

            // Если после точки идет открывающая скобка без оператора
            if (currentChar == '.' && nextChar == '(') {
                return true;
            }

            // Если после закрывающей скобки идет открывающая без оператора
            if (currentChar == ')' && nextChar == '(') {
                return true;
            }
        }

        return false;
    }

    private double evaluateExpression(String expression) {
        expression = expression.replaceAll("\\s+", "");
        Stack<Double> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                StringBuilder numBuilder = new StringBuilder();
                while (i < expression.length() &&
                        (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    numBuilder.append(expression.charAt(i++));
                }
                i--;
                numbers.push(Double.parseDouble(numBuilder.toString()));
            }
            else if (c == '(') {
                operators.push(c);
            }
            else if (c == ')') {
                while (operators.peek() != '(') {
                    numbers.push(applyOperation(operators.pop(), numbers.pop(), numbers.pop()));
                }
                operators.pop();
            }
            else if (c == '√') {
                // Обработка корня
                i++; // пропускаем символ √
                StringBuilder numBuilder = new StringBuilder();
                while (i < expression.length() &&
                        (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    numBuilder.append(expression.charAt(i++));
                }
                i--;

                double number = Double.parseDouble(numBuilder.toString());
                numbers.push(Math.sqrt(number));
            }
            else if (isOperator(c)) {
                while (!operators.isEmpty() && getPriority(operators.peek()) >= getPriority(c)) {
                    numbers.push(applyOperation(operators.pop(), numbers.pop(), numbers.pop()));
                }
                operators.push(c);
            }
            // Обработка синуса
            else if (i + 3 < expression.length() && expression.startsWith("sin(", i)) {
                i += 3; // Пропускаем "sin"

                StringBuilder argBuilder = new StringBuilder();
                i++; // Пропускаем "("
                int parenthesesCount = 1;

                while (i < expression.length() && parenthesesCount > 0) {
                    if (expression.charAt(i) == '(') parenthesesCount++;
                    else if (expression.charAt(i) == ')') parenthesesCount--;

                    if (parenthesesCount > 0) {
                        argBuilder.append(expression.charAt(i));
                    }
                    i++;
                }
                i--;

                double argument = evaluateExpression(argBuilder.toString());
                numbers.push(Math.sin(Math.toRadians(argument)));
            }
        }

        while (!operators.isEmpty()) {
            numbers.push(applyOperation(operators.pop(), numbers.pop(), numbers.pop()));
        }

        return numbers.pop();
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/' || c == '^';
    }

    private int getPriority(char operator) {
        switch (operator) {
            case '+': case '-': return 1;
            case '*': case '/': return 2;
            case '^': return 3;
            default: return 0;
        }
    }

    private double applyOperation(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/':
                if (b == 0) throw new ArithmeticException("Деление на ноль");
                return a / b;
            case '^': return Math.pow(a, b);
            default: throw new IllegalArgumentException("Неизвестный оператор: " + op);
        }
    }

    @FXML
    protected void ClickOnMenu(javafx.event.ActionEvent actionEvent) {
        MenuItem target = (MenuItem) actionEvent.getTarget();
        switch (target.getText()) {
            case "Close":
                System.exit(0);
                break;
            case "Delete":
                expressionBuilder.setLength(0);
                Zadacha.setText("");
                Otvet.setText("");
                wasEqualsPressed = false;
                break;
            case "About":
                aboutMe("Меня зовут Тимурчик и это моя самая лучшая программа\nкоторая рассчитывает всякую ерунду");
                break;
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void aboutMe(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Обо мне");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}