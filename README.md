# Scientific Calculator (Java)

A scientific calculator with a desktop GUI, built with Java Swing in NetBeans.

## Features

- Basic arithmetic with brackets, evaluated with a stack
- Trigonometric and hyperbolic functions: sin, cos, tan, sinh, cosh, tanh
- Powers, reciprocal, absolute value, square root, factorial, exp, mod and log
- Permutations (xPy) and the constants π and e
- Memory keys: MC, M+-, MR, MS
- Clear and delete

## Running

Run the prebuilt jar:

```bash
java -jar dist/Calculator.jar
```

Or open the project in NetBeans and run `calculator.Calculator`.

## Structure

- `src/calculator/Calculator.java`: entry point
- `src/calculator/MainFrame.java`: the window
- `src/calculator/CalcPanel.java`: the buttons, display and evaluation logic
