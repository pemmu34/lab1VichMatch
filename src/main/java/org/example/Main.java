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
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static JTextArea textArea;
    private static List<float[]> pointsList;
    private static float[][] coordinates;
    private static XYSeries calculatedPointSeries;
    private static JFreeChart chart;
    private static XYSeriesCollection dataset;
    private static XYSeries originalSeries;
    private static XYSeries interpolatedSeries;
    private static XYSeries connectedSeries;
    private static JComboBox<String> fileComboBox;
    private static JTextField textField;
    private static ChartPanel chartPanel;
    private static boolean isInterpolationCalculated = false;
    private static String initialInfoText = "";

    public static void main(String[] args) throws IOException {
        // Создаем главное окно
        JFrame frame = new JFrame("Интерполяция по Лагранжу - График и данные");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 800);

        // Получаем список txt файлов
        String[] txtFiles = TxtFileFinder.findTxtFiles(".");
        if (txtFiles.length == 0) {
            JOptionPane.showMessageDialog(frame, "Не найдено txt файлов в директории проекта!", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- СОЗДАЕМ ВЕРХНЮЮ ПАНЕЛЬ С ВЫБОРОМ ФАЙЛА ---
        JPanel filePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel fileLabel = new JLabel("Выберите файл:");
        fileComboBox = new JComboBox<>(txtFiles);
        filePanel.add(fileLabel);
        filePanel.add(fileComboBox);

        // --- СОЗДАЕМ НАБОРЫ ДАННЫХ ---
        originalSeries = new XYSeries("Исходные точки");
        interpolatedSeries = new XYSeries("Интерполяция Лагранжа");
        calculatedPointSeries = new XYSeries("Вычисленная точка");
        connectedSeries = new XYSeries("График заданных значений");

        dataset = new XYSeriesCollection();
        dataset.addSeries(connectedSeries);
        dataset.addSeries(originalSeries);
        dataset.addSeries(interpolatedSeries);
        dataset.addSeries(calculatedPointSeries);

        // --- СОЗДАЕМ ГРАФИК ---
        chart = createChart();
        chartPanel = new ChartPanel(chart);

        // --- СОЗДАЕМ НИЖНЮЮ ПАНЕЛЬ ВВОДА ---
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel label = new JLabel("Введите X:");
        textField = new JTextField(10);
        JButton button = new JButton("Рассчитать");
        inputPanel.add(label);
        inputPanel.add(textField);
        inputPanel.add(button);

        // --- СОЗДАЕМ ТЕКСТОВУЮ ОБЛАСТЬ ДЛЯ ИНФОРМАЦИИ ---
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // Инициализируем текст без данных
        textArea.setText("ИНТЕРПОЛЯЦИЯ ПО ЛАГРАНЖУ\n=======================\n\nВыберите файл для загрузки данных...");
        textArea.setCaretPosition(0);

        JScrollPane scrollPane = new JScrollPane(textArea);

        // --- СОЗДАЕМ ОБЩУЮ СТРУКТУРУ ОКНА ---
        JSplitPane chartAndTextSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartPanel, scrollPane);
        chartAndTextSplitPane.setResizeWeight(0.7);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(filePanel, BorderLayout.NORTH);
        mainPanel.add(chartAndTextSplitPane, BorderLayout.CENTER);
        mainPanel.add(inputPanel, BorderLayout.SOUTH);

        // --- ОБРАБОТЧИКИ СОБЫТИЙ ---
        // Обработчик для комбобокса файлов
        fileComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadSelectedFile();
            }
        });

        // Обработчик для кнопки расчета
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculatePoint();
            }
        });

        // Загружаем первый файл при запуске
        loadSelectedFile();

        frame.getContentPane().add(mainPanel);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JFreeChart createChart() {
        JFreeChart chart = ChartFactory.createXYLineChart(
                "График заданных значений",
                "Ось X",
                "Ось Y",
                dataset,
                PlotOrientation.VERTICAL,
                true,
                true,
                false
        );

        XYPlot plot = chart.getXYPlot();
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();

        // График заданных значений (соединенные линии)
        renderer.setSeriesLinesVisible(0, true);
        renderer.setSeriesShapesVisible(0, false);

        // Исходные точки
        renderer.setSeriesLinesVisible(1, false);
        renderer.setSeriesShapesVisible(1, true);

        // Интерполяция Лагранжа (изначально скрыта)
        renderer.setSeriesLinesVisible(2, true);
        renderer.setSeriesShapesVisible(2, false);

        // Вычисленная точка
        renderer.setSeriesLinesVisible(3, false);
        renderer.setSeriesShapesVisible(3, true);
        renderer.setSeriesShape(3, new java.awt.geom.Ellipse2D.Double(-4, -4, 8, 8));
        renderer.setSeriesStroke(3, new BasicStroke(2.0f));

        renderer.setSeriesPaint(0, Color.BLUE);
        renderer.setSeriesPaint(1, Color.RED);
        renderer.setSeriesPaint(2, Color.GREEN);
        renderer.setSeriesPaint(3, Color.MAGENTA);

        plot.setRenderer(renderer);
        return chart;
    }

    private static void loadSelectedFile() {
        String selectedFile = (String) fileComboBox.getSelectedItem();
        if (selectedFile != null) {
            try {
                // Очищаем старые данные
                originalSeries.clear();
                interpolatedSeries.clear();
                calculatedPointSeries.clear();
                connectedSeries.clear();
                textField.setText("");
                isInterpolationCalculated = false;

                // Загружаем новые данные
                coordinates = FileToFloatArray.readFileToFloatArray(selectedFile);

                // Обновляем список точек
                pointsList = new ArrayList<>();
                for (int i = 0; i < coordinates[0].length; i++) {
                    pointsList.add(new float[]{coordinates[0][i], coordinates[1][i]});
                    originalSeries.add(coordinates[0][i], coordinates[1][i]);
                    connectedSeries.add(coordinates[0][i], coordinates[1][i]);
                }

                // Сортируем точки для правильного соединения линиями
                java.util.Collections.sort(pointsList, (a, b) -> Float.compare(a[0], b[0]));
                connectedSeries.clear();
                for (float[] point : pointsList) {
                    connectedSeries.add(point[0], point[1]);
                }

                // Сохраняем исходную информацию
                updateInitialInfoText();

                // Обновляем интерфейс
                chart.setTitle("График заданных значений - " + selectedFile);
                chart.fireChartChanged();

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Ошибка загрузки файла: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static void calculatePoint() {
        String inputText = textField.getText().trim();
        try {
            double inputX = Double.parseDouble(inputText);
            double calculatedY = LagrangeInterpolator.interpolate(pointsList, inputX);

            calculatedPointSeries.clear();
            calculatedPointSeries.add(inputX, calculatedY);

            // Строим интерполяционный график
            buildInterpolationGraph(inputX, calculatedY);

            // Обновляем информацию с подставленными значениями (добавляем к исходной информации)
            updateInterpolationInfoText(inputX, calculatedY);
            chart.fireChartChanged();
            isInterpolationCalculated = true;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Ошибка! Введите числовое значение для X.", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
            textField.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Ошибка при расчете: " + ex.getMessage(), "Ошибка расчета", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void buildInterpolationGraph(double targetX, double targetY) {
        interpolatedSeries.clear();

        float minX = findMinX();
        float maxX = findMaxX();

        // Расширяем диапазон, если целевой X выходит за пределы
        if (targetX < minX) minX = (float) targetX;
        if (targetX > maxX) maxX = (float) targetX;

        // Добавляем небольшой запас по краям для лучшего отображения
        double range = maxX - minX;
        minX -= range * 0.1;
        maxX += range * 0.1;

        double step = (maxX - minX) / 200.0;

        for (double x = minX; x <= maxX; x += step) {
            try {
                double y = LagrangeInterpolator.interpolate(pointsList, x);
                interpolatedSeries.add(x, y);
            } catch (Exception e) {
                System.out.println("Ошибка интерполяции в точке x=" + x);
            }
        }

        // Добавляем вычисленную точку
        calculatedPointSeries.add(targetX, targetY);

        // Меняем заголовок графика
        chart.setTitle("Интерполяция по Лагранжу - " + fileComboBox.getSelectedItem());
    }

    private static void updateInitialInfoText() {
        if (coordinates == null) {
            initialInfoText = "ИНТЕРПОЛЯЦИЯ ПО ЛАГРАНЖУ\n=======================\n\nДанные не загружены...";
            textArea.setText(initialInfoText);
            return;
        }

        StringBuilder info = new StringBuilder();
        info.append("ГРАФИК ЗАДАННЫХ ЗНАЧЕНИЙ\n");
        info.append("========================\n\n");

        info.append("Текущий файл: ").append(fileComboBox.getSelectedItem()).append("\n\n");

        info.append("Исходные данные:\n");
        info.append("+-----------------------------+\n");
        info.append("| Координаты X | Координаты Y |\n");
        info.append("+-----------------------------+\n");
        for (int i = 0; i < coordinates[0].length; i++) {
            info.append(String.format("| %12.2f | %12.2f |\n", coordinates[0][i], coordinates[1][i]));
        }
        info.append("+-----------------------------+\n\n");

        info.append("Формула интерполяционного многочлена Лагранжа:\n");
        info.append("P(x) = Σ [y_i * L_i(x)]\n");
        info.append("где L_i(x) = Π [(x - x_j)/(x_i - x_j)] для всех j ≠ i\n\n");

        info.append("Параметры интерполяции:\n");
        info.append("- Количество точек: ").append(coordinates[0].length).append("\n");
        info.append("- Диапазон X: [").append(findMinX()).append(", ").append(findMaxX()).append("]\n\n");

        info.append("Введите значение X для расчета интерполяции:\n");

        initialInfoText = info.toString();
        textArea.setText(initialInfoText);
        textArea.setCaretPosition(0);
    }

    private static void updateInterpolationInfoText(double inputX, double calculatedY) {
        StringBuilder info = new StringBuilder();

        // Сохраняем исходную информацию
        info.append(initialInfoText);

        // Добавляем разделитель
        info.append("\n\n");
        for (int i = 0; i < 50; i++) info.append("=");
        info.append("\n\n");

        info.append("РЕЗУЛЬТАТ ИНТЕРПОЛЯЦИИ\n");
        info.append("=====================\n\n");

        info.append("Расчет для x = ").append(String.format("%.2f", inputX)).append(":\n");

        // Подробный расчет с подстановкой значений
        for (int i = 0; i < pointsList.size(); i++) {
            float xi = pointsList.get(i)[0];
            float yi = pointsList.get(i)[1];

            info.append("L_").append(i).append("(").append(String.format("%.2f", inputX)).append(") = ");

            // Вычисляем числитель и знаменатель для L_i(x)
            double numerator = 1.0;
            double denominator = 1.0;

            for (int j = 0; j < pointsList.size(); j++) {
                if (j != i) {
                    float xj = pointsList.get(j)[0];
                    numerator *= (inputX - xj);
                    denominator *= (xi - xj);

                    if (j > 0) info.append(" * ");
                    info.append("(").append(String.format("%.2f", inputX)).append(" - ").append(String.format("%.2f", xj)).append(")");
                }
            }

            double li = numerator / denominator;
            info.append(" / ");

            for (int j = 0; j < pointsList.size(); j++) {
                if (j != i) {
                    float xj = pointsList.get(j)[0];
                    if (j > 0) info.append(" * ");
                    info.append("(").append(String.format("%.2f", xi)).append(" - ").append(String.format("%.2f", xj)).append(")");
                }
            }

            info.append(" = ").append(String.format("%.6f", li)).append("\n");
        }

        info.append("\nP(").append(String.format("%.2f", inputX)).append(") = ");

        for (int i = 0; i < pointsList.size(); i++) {
            float yi = pointsList.get(i)[1];
            float xi = pointsList.get(i)[0];

            double li = 1.0;
            for (int j = 0; j < pointsList.size(); j++) {
                if (j != i) {
                    float xj = pointsList.get(j)[0];
                    li *= (inputX - xj) / (xi - xj);
                }
            }

            if (i > 0) info.append(" + ");
            info.append(String.format("%.2f", yi)).append(" * ").append(String.format("%.6f", li));
        }

        info.append(" = ").append(String.format("%.6f", calculatedY)).append("\n\n");

        info.append("РЕЗУЛЬТАТ РАСЧЕТА:\n");
        info.append("+---------------------+\n");
        info.append("|     X     |    Y    |\n");
        info.append("+---------------------+\n");
        info.append(String.format("| %9.2f | %7.2f |\n", inputX, calculatedY));
        info.append("+---------------------+\n");

        textArea.setText(info.toString());
        textArea.setCaretPosition(textArea.getText().length() - info.length());
    }

    private static float findMinX() {
        if (coordinates == null) return 0;
        float min = Float.MAX_VALUE;
        for (float x : coordinates[0]) {
            if (x < min) min = x;
        }
        return min;
    }

    private static float findMaxX() {
        if (coordinates == null) return 0;
        float max = Float.MIN_VALUE;
        for (float x : coordinates[0]) {
            if (x > max) max = x;
        }
        return max;
    }
}
