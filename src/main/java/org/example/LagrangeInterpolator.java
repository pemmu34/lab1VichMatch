package org.example;
import java.util.ArrayList;
import java.util.List;

public class LagrangeInterpolator {

    /**
     * Метод для вычисления значения интерполяционного многочлена Лагранжа в точке x
     * @param points список точек в формате [x, y]
     * @param x точка, в которой нужно вычислить значение
     * @return значение интерполяционного многочлена в точке x
     */
    public static double interpolate(List<float[]> points, double x) {
        // Проверка на пустой список точек
        if (points == null || points.isEmpty()) {
            throw new IllegalArgumentException("Список точек не может быть пустым");
        }

        double result = 0.0;
        int n = points.size(); // Количество точек

        // Основная формула Лагранжа: P(x) = Σ [y_i * L_i(x)]
        for (int i = 0; i < n; i++) {
            // Получаем координаты текущей точки
            double x_i = points.get(i)[0];
            double y_i = points.get(i)[1];

            // Вычисляем базисный полином Лагранжа L_i(x)
            double basisPolynomial = calculateBasisPolynomial(points, i, x);

            // Добавляем слагаемое к результату: y_i * L_i(x)
            result += y_i * basisPolynomial;
        }

        return result;
    }

    /**
     * Вычисляет значение базисного полинома Лагранжа L_i(x)
     * L_i(x) = Π [(x - x_j) / (x_i - x_j)] для всех j ≠ i
     * @param points список всех точек
     * @param currentIndex индекс текущей точки i
     * @param x точка, в которой вычисляется значение
     * @return значение базисного полинома L_i(x)
     */
    private static double calculateBasisPolynomial(List<float[]> points, int currentIndex, double x) {
        double result = 1.0;
        int n = points.size();

        // Получаем координаты текущей точки i
        double x_i = points.get(currentIndex)[0];

        // Перемножаем дроби для всех j ≠ i
        for (int j = 0; j < n; j++) {
            // Пропускаем текущую точку i
            if (j == currentIndex) {
                continue;
            }

            // Получаем координаты точки j
            double x_j = points.get(j)[0];

            // Вычисляем множитель: (x - x_j) / (x_i - x_j)
            double factor = (x - x_j) / (x_i - x_j);

            // Перемножаем все множители
            result *= factor;
        }

        return result;
    }

}
