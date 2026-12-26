package application;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

public class ReportWriter {

    public boolean writeReport(String filePath, String reportText) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }

        if (reportText == null) {
            reportText = "";
        }

        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(filePath));
            writer.write(reportText);
            writer.newLine();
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

    public boolean appendReport(String filePath, String reportText) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }

        if (reportText == null) {
            reportText = "";
        }

        BufferedWriter writer = null;

        try {
            writer = new BufferedWriter(new FileWriter(filePath, true));
            writer.write(reportText);
            writer.newLine();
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
}