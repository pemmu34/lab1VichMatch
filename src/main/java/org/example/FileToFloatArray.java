package org.example;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileToFloatArray {
    public static float[][] readFileToFloatArray(String fileName) throws IOException {
        List<float[]> rows = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(fileName));
        String line;

        // Читаем файл построчно
        while ((line = reader.readLine()) != null) {
            // Разделяем строку по пробелам
            String[] stringValues = line.trim().split("\\s+");
            List<Float> floatList = new ArrayList<>();

            // Обрабатываем каждое значение в строке
            for (String value : stringValues) {
                // Пропускаем значения "x" и "y"
                if (value.equalsIgnoreCase("x") || value.equalsIgnoreCase("y")) {
                    continue;
                }
                // Преобразуем строку в число типа float
                try {
                    floatList.add(Float.parseFloat(value));
                } catch (NumberFormatException e) {
                    // Игнорируем некорректные значения
                }
            }

            // Преобразуем список чисел в массив float
            float[] floatValues = new float[floatList.size()];
            for (int i = 0; i < floatList.size(); i++) {
                floatValues[i] = floatList.get(i);
            }
            rows.add(floatValues); // Добавляем строку чисел в список
        }
        reader.close();

        // Преобразуем список в двумерный массив
        float[][] result = new float[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            result[i] = rows.get(i);
        }
        return result;
    }
}
