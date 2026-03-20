package org.ankush.util;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.ankush.exception.DataAccessException;
import org.ankush.model.Employee;
import org.ankush.service.PayrollService;

public class BackupTask implements Runnable {
    private static final long BACKUP_INTERVAL_MILLIS = 30000L;
    private static final Path BACKUP_FILE = Path.of("payroll_backup.csv");

    private final PayrollService service;
    private volatile boolean backupEnabled = false;

    public BackupTask(PayrollService service) {
        if (service == null) {
            throw new IllegalArgumentException("PayrollService can not be null");
        }
        this.service = service;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(BACKUP_INTERVAL_MILLIS);

                if (!backupEnabled) {
                    continue;
                }

                List<Employee> snapshot;
                synchronized (service) {
                    snapshot = new ArrayList<>(service.getAllEmployees());
                }

                try (BufferedWriter writer = Files.newBufferedWriter(BACKUP_FILE, StandardCharsets.UTF_8)) {
                    for (Employee e : snapshot) {
                        writer.write(String.format(Locale.US, "%s,%s,%.2f%n", e.getEid(), e.getName(), e.calculatePay()));
                    }
                    System.out.println("\n[SYSTEM] Background backup completed successfully.");
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                System.out.println("\n[SYSTEM] Backup thread stopped.");
                break;
            } catch (IOException | DataAccessException ex) {
                System.err.println("Backup failed: " + ex.getMessage());
            }
        }
    }

    public boolean isBackupEnabled() {
        return backupEnabled;
    }

    public void setBackupEnabled(boolean backupEnabled) {
        this.backupEnabled = backupEnabled;
    }
}
