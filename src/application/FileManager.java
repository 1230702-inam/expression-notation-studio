package application;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FileManager {

    public String readFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            return null;
        }

        BufferedReader reader = null;
        StringBuilder content = new StringBuilder();

        try {
            reader = new BufferedReader(new FileReader(path));
            String line;

            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }

            return content.toString();
        } catch (IOException e) {
            return null;
        } finally {
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (IOException e) {
                // ignore
            }
        }
    }

    public boolean writeFile(String path, String content) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }

        if (content == null) {
            content = "";
        }

        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(path));
            writer.write(content);
            return true;
        } catch (IOException e) {
            return false;
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                // ignore
            }
        }
    }

    public boolean appendFile(String path, String content) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }

        if (content == null) {
            content = "";
        }

        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(path, true));
            writer.write(content);
            return true;
        } catch (IOException e) {
            return false;
        } finally {
            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
            }
        }
    }
}