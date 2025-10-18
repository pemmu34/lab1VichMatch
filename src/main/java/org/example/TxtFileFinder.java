package org.example;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class TxtFileFinder {

    public static String[] findTxtFiles(String directoryPath) {
        File dir = new File(directoryPath);
        List<String> txtFiles = new ArrayList<>();

        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".txt"));

            if (files != null) {
                for (File file : files) {
                    txtFiles.add(file.getName());
                }
            }
        }

        return txtFiles.toArray(new String[0]);
    }
}
