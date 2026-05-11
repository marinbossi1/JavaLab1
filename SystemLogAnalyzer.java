import java.io.*;
import java.util.*;

enum LogStatus {
    INFO, WARNING, ERROR, CRITICAL
}

class LogEntry {
    private String timestamp;
    private String serverId;
    private LogStatus status;
    private int responseTime;

    public LogEntry(String timestamp, String serverId, LogStatus status, int responseTime) {
        this.timestamp = timestamp;
        this.serverId = serverId;
        this.status = status;
        this.responseTime = responseTime;
    }

    public LogStatus getStatus() { return status; }
    public int getResponseTime() { return responseTime; }
    public String getServerId() { return serverId; }
}

public class SystemLogAnalyzer {
    public static void main(String[] args) {
        // Încercăm ambele locații posibile pentru a fi siguri
        File file = new File("logs.txt");
        if (!file.exists()) {
            file = new File("src/logs.txt");
        }

        String outputFileName = "incident_report.txt";
        List<LogEntry> logs = new ArrayList<>();

        if (!file.exists()) {
            System.err.println("EROARE CRITICĂ: Fișierul logs.txt NU a fost găsit!");
            System.err.println("Locație căutată: " + file.getAbsolutePath());
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    logs.add(new LogEntry(
                        parts[0].trim(),
                        parts[1].trim(),
                        LogStatus.valueOf(parts[2].trim()),
                        Integer.parseInt(parts[3].trim())
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Eroare la procesare: " + e.getMessage());
            return;
        }

        double sum = 0;
        int count = 0;
        List<String> warnings = new ArrayList<>();

        for (LogEntry log : logs) {
            if (log.getStatus() == LogStatus.WARNING && log.getResponseTime() <= 320) {
                warnings.add(log.getServerId() + " (" + log.getResponseTime() + "ms)");
            }
            if (log.getStatus() == LogStatus.ERROR || log.getStatus() == LogStatus.CRITICAL) {
                sum += log.getResponseTime();
                count++;
            }
        }

        double avg = (count > 0) ? sum / count : 0;
        String msg = (avg > 600) ? "ALERTĂ: Latență critică detectată!" : "STATUS: Latență normală.";

        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFileName))) {
            writer.println("--- SERVERE WARNING (<=320ms) ---");
            for (String s : warnings) writer.println(s);
            writer.println("\n--- CONCLUZII ---");
            writer.printf("Media: %.2f ms\n%s\n", avg, msg);
            System.out.println("SUCCES! Raportul a fost creat: " + outputFileName);
        } catch (IOException e) {
            System.err.println("Eroare la scriere.");
        }
    }
}