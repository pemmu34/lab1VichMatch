package org.example;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        // Чтение данных из файла
        float[][] coordinates = FileToFloatArray.readFileToFloatArray("default.txt");

        // Создаем список точек для интерполяции
        List<float[]> pointsList = new ArrayList<>();
        for (int i = 0; i < coordinates[0].length; i++) {
            pointsList.add(new float[]{coordinates[0][i], coordinates[1][i]});
        }

        // Создаем наборы данных
        XYSeries originalSeries = new XYSeries("Исходные точки");
        XYSeries interpolatedSeries = new XYSeries("Интерполяция Лагранжа");

        // Заполняем набор данных исходными точками
        for (int i = 0; i < coordinates[0].length; i++) {
            float x = coordinates[0][i];
            float y = coordinates[1][i];
            originalSeries.add(x, y);
        }

        // Определяем диапазон для интерполяции
        float minX = Float.MAX_VALUE;
        float maxX = Float.MIN_VALUE;
        for (float x : coordinates[0]) {
            if (x < minX) minX = x;
            if (x > maxX) maxX = x;
        }

        // Вычисляем интерполяцию с мелким шагом для плавного графика
        double step = (maxX - minX) / 100.0;
        for (double x = minX; x <= maxX; x += step) {
            try {
                double y = LagrangeInterpolator.interpolate(pointsList, x);
                interpolatedSeries.add(x, y);
            } catch (Exception e) {
                System.out.println("Ошибка интерполяции в точке x=" + x);
            }
        }

        // Добавляем наборы данных в коллекцию
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(interpolatedSeries);
        dataset.addSeries(originalSeries);

        // Создаем график
        JFreeChart chart = ChartFactory.createXYLineChart(
                "Интерполяция по Лагранжу", // Заголовок графика
                "Ось X", // Название оси X
                "Ось Y", // Название оси Y
                dataset, // Данные для графика
                PlotOrientation.VERTICAL,
                true, // Показывать легенду
                true, // Tooltips
                false // URLs
        );

        // Настраиваем отображение точек
        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        // Интерполированная кривая - линия без точек
        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, false);

        // Исходные точки - точки без линии
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShapesVisible(1, true);

        // Цвета: синяя кривая, красные точки
        renderer.setSeriesPaint(0, Color.BLUE);
        renderer.setSeriesPaint(1, Color.RED);

        plot.setRenderer(renderer);

        // Создаем панель для графика
        ChartPanel chartPanel = new ChartPanel(chart);

        // Создаем текстовое поле для информации
        JTextArea textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // Формируем информационную панель
        StringBuilder info = new StringBuilder();
        info.append("ИНТЕРПОЛЯЦИЯ ПО ЛАГРАНЖУ\n");
        info.append("=======================\n\n");

        info.append("Исходные данные:\n");
        info.append("+-----------------------------+\n");
        info.append("| Координаты X | Координаты Y |\n");
        info.append("+-----------------------------+\n");
        for (int i = 0; i < coordinates[0].length; i++) {
            info.append(String.format("| %12.2f | %12.2f |\n", coordinates[0][i], coordinates[1][i]));
        }
        info.append("+-----------------------------+\n\n");

        info.append("Формула интерполяционного многочлена:\n");
        info.append("P(x) = Σ [y_i * L_i(x)]\n");
        info.append("где L_i(x) = Π [(x - x_j)/(x_i - x_j)] для всех j ≠ i\n\n");

        info.append("Параметры интерполяции:\n");
        info.append("- Количество точек: ").append(coordinates[0].length).append("\n");
        info.append("- Диапазон X: [").append(minX).append(", ").append(maxX).append("]\n");
        info.append("- Шаг интерполяции: ").append(String.format("%.3f", step)).append("\n\n");

        // Вычисляем несколько значений для демонстрации
        info.append("Примеры вычисленных значений:\n");
        info.append("+---------------------+\n");
        info.append("|     X     |    Y    |\n");
        info.append("+---------------------+\n");

        // Вычисляем значения в нескольких точках
        double[] demoPoints = {minX, minX + (maxX-minX)/4, minX + (maxX-minX)/2, maxX - (maxX-minX)/4, maxX};
        for (double point : demoPoints) {
            try {
                double y = LagrangeInterpolator.interpolate(pointsList, point);
                info.append(String.format("| %9.2f | %7.2f |\n", point, y));
            } catch (Exception e) {
                info.append(String.format("| %9.2f |  ERROR  |\n", point));
            }
        }
        info.append("+---------------------+\n");

        textArea.setText(info.toString());

        // Создаем панель для текстового поля
        JScrollPane scrollPane = new JScrollPane(textArea);

        // Разделяем окно на две части: график и информация
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartPanel, scrollPane);
        splitPane.setResizeWeight(0.7);

        // Создаем основное окно
        JFrame frame = new JFrame("Интерполяция по Лагранжу - График и данные");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 800);
        frame.getContentPane().add(splitPane);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
