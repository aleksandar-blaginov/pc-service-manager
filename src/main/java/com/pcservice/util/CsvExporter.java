package com.pcservice.util;

import com.pcservice.model.RepairOrder;
import com.pcservice.ui.MainFrame;

import javax.swing.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvExporter extends SwingWorker<Integer, Integer> {

    private final MainFrame mainFrame;
    private final List<RepairOrder> orders;
    private final File outputFile;

    public CsvExporter(MainFrame mainFrame, List<RepairOrder> orders, File outputFile) {
        this.mainFrame = mainFrame;
        this.orders = orders;
        this.outputFile = outputFile;
    }

    @Override
    protected Integer doInBackground() throws Exception {
        int total = orders.size();

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(outputFile), StandardCharsets.UTF_8))) {
            // UTF-8 BOM за коректно отваряне на кирилица в MS Excel
            writer.write('\uFEFF');
            writer.write("ID,Клиент,Тип,Модел,Описание на проблема,Статус,Цена (лв.),Дата");
            writer.newLine();

            for (int i = 0; i < total; i++) {
                RepairOrder order = orders.get(i);
                String line = String.join(",",
                        String.valueOf(order.getId()),
                        escapeCsv(order.getClientName()),
                        escapeCsv(order.getDeviceType()),
                        escapeCsv(order.getDeviceModel()),
                        escapeCsv(order.getProblemDescription()),
                        escapeCsv(order.getStatus().getLabel()),
                        String.format("%.2f", order.getPrice()).replace(',', '.'),
                        order.getCreatedDate().toString()
                );
                writer.write(line);
                writer.newLine();

                int percent = (int) (((i + 1) * 100.0) / Math.max(1, total));
                publish(percent);
                Thread.sleep(60); // Кратка пауза, за да се вижда плавното движение на JProgressBar
            }
        }
        return total;
    }

    @Override
    protected void process(List<Integer> chunks) {
        int latest = chunks.get(chunks.size() - 1);
        mainFrame.getProgressBar().setValue(latest);
    }

    @Override
    protected void done() {
        mainFrame.getProgressBar().setVisible(false);
        mainFrame.getProgressBar().setValue(0);
        try {
            int exportedCount = get();
            mainFrame.setStatusText("Успешно експортирани " + exportedCount + " поръчки в " + outputFile.getName());
            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Експортирани са " + exportedCount + " поръчки във файл:\n" + outputFile.getAbsolutePath(),
                    "CSV експорт",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            mainFrame.setStatusText("Грешка при експорт в CSV.");
            JOptionPane.showMessageDialog(
                    mainFrame,
                    "Възникна грешка при експорта: " + e.getMessage(),
                    "Грешка",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
