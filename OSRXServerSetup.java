package osrxinstall;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class OSRXServerSetup {

	// WARNING | touch this file only if you know what you are doing!!!
    
    private static boolean executeCommand(String command) {
        System.out.println("[EXECUTING] " + command);
        try {
            ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", command);
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("  > " + line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                System.out.println("Command completed successfully.\n");
                return true;
            } else {
                System.err.println("Command failed with code: " + exitCode + "\n");
                return false;
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("[EXCEPTION] Failed to execute command: " + e.getMessage());
            Thread.currentThread().interrupt();
            return false;
        }
    }

    //samba
    public static boolean installSMB() {
        System.out.println("--- Installing Samba Server ---");
        boolean success = executeCommand("apt-get update && apt-get install -y samba");
        if (success) {
            executeCommand("update-rc.d smbd defaults");
            executeCommand("service smbd restart");
        }
        return success;
    }

    //apache2
    public static boolean installHTTP() {
        System.out.println("--- Installing Apache HTTP Server ---");
        boolean success = executeCommand("apt-get update && apt-get install -y apache2");
        if (success) {
            executeCommand("update-rc.d apache2 defaults");
            executeCommand("service apache2 restart");
        }
        return success;
    }

    //php stack
    public static boolean installDB() {
        System.out.println("--- Installing MySQL & phpMyAdmin ---");
        
        //could've been an array but it's fine like this too
        boolean preseed1 = executeCommand("echo 'phpmyadmin phpmyadmin/dbconfig-install boolean true' | debconf-set-selections");
        boolean preseed2 = executeCommand("echo 'phpmyadmin phpmyadmin/app-password-confirm password root' | debconf-set-selections");
        boolean preseed3 = executeCommand("echo 'phpmyadmin phpmyadmin/mysql/admin-pass password' | debconf-set-selections");
        boolean preseed4 = executeCommand("echo 'phpmyadmin phpmyadmin/mysql/app-db-pass password root' | debconf-set-selections");
        boolean preseed5 = executeCommand("echo 'phpmyadmin phpmyadmin/reconfigure-webserver multiselect apache2' | debconf-set-selections");

        if (!preseed1 || !preseed2 || !preseed3 || !preseed4 || !preseed5) {
            System.err.println("[WARNING] Some debconf pre-seeding steps failed, installation may prompt.");
        }

        String cmd = "DEBIAN_FRONTEND=noninteractive apt-get install -y mysql-server php php-mysql phpmyadmin libapache2-mod-php";
        boolean success = executeCommand(cmd);
        
        if (success) {
            executeCommand("update-rc.d mysql defaults");
            executeCommand("service mysql restart");
            executeCommand("service apache2 restart");
        }
        return success;
    }

    //ftp server
    public static boolean installFTP() {
        System.out.println("--- Installing FTP Server (vsftpd) ---");
        boolean success = executeCommand("apt-get update && apt-get install -y vsftpd");
        if (success) {
            executeCommand("sed -i 's/#write_enable=YES/write_enable=YES/' /etc/vsftpd.conf");
            executeCommand("update-rc.d vsftpd defaults");
            executeCommand("service vsftpd restart");
        }
        return success;
    }

    //i can install it in the live environment because it's the live environment that gets installed
    public static void main(String[] args) {
        System.out.println("Starting automated server software setup...\n");
        
        installHTTP();
        installDB();
        installSMB();
        installFTP();
        
        System.out.println("Installation(s) complete. Continuing...");
    }
}