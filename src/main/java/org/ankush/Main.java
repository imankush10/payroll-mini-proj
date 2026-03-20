package org.ankush;

import org.ankush.dao.PostgresDAO;
import org.ankush.service.PayrollService;
import org.ankush.ui.ConsoleUI;
import org.ankush.util.BackupTask;
import org.ankush.util.DatabaseConnection;

public class Main {
    public static void main(String[] args) {
        DatabaseConnection.initializeSchema();
        PayrollService payrollService = new PayrollService(new PostgresDAO());

        BackupTask backupTask = new BackupTask(payrollService);
        Thread bgThread = new Thread(backupTask, "payroll-backup-thread");
        bgThread.setDaemon(true);
        bgThread.start();

        ConsoleUI consoleUI = new ConsoleUI(payrollService, bgThread, backupTask);
        consoleUI.start();
    }
}
