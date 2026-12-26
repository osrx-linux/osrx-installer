package osrxinstall;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class OSRXNetworks {

    /**
     * Automatically detects all network adapters on the Linux machine.
     * Uses /sys/class/net/ which does not depend on systemd or NetworkManager.
     * 
     * @return String[] of adapter names (e.g., eth0, wlan0, lo).
     */
    public static String[] getNetworkAdapters() {
        File netDir = new File("/sys/class/net/");
        if (netDir.exists() && netDir.isDirectory()) {
            String[] adapters = netDir.list();
            return adapters != null ? adapters : new String[0];
        }
        return new String[0];
    }

    public static String[] getAvailableConnections(String adapter) {
        List<String> connections = new ArrayList<>();
        
        try {
            ProcessBuilder pb = new ProcessBuilder("sudo", "iw", "dev", adapter, "scan");
            Process process = pb.start();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("SSID:")) {
                        String ssid = line.substring(5).trim();
                        if (!ssid.isEmpty() && !connections.contains(ssid)) {
                            connections.add(ssid);
                        }
                    }
                }
            }
            process.waitFor();
            
            if (connections.isEmpty()) {
                ProcessBuilder pbFallback = new ProcessBuilder("sudo", "iwlist", adapter, "scan");
                Process processFallback = pbFallback.start();
                
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(processFallback.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.contains("ESSID:")) {
                            int start = line.indexOf("\"");
                            int end = line.lastIndexOf("\"");
                            if (start != -1 && end != -1 && start < end) {
                                String ssid = line.substring(start + 1, end);
                                if (!ssid.isEmpty() && !connections.contains(ssid)) {
                                    connections.add(ssid);
                                }
                            }
                        }
                    }
                }
                processFallback.waitFor();
            }
            
        } catch (Exception e) {
            System.err.println("Error scanning connections for adapter " + adapter + ": " + e.getMessage());
        }
        
        return connections.toArray(new String[0]);
    }
    
    public static boolean hasPassword(String adapter, String network) {
        try {
            ProcessBuilder pb = new ProcessBuilder("sudo", "iw", "dev", adapter, "scan");
            Process process = pb.start();
            
            boolean foundWithIw = false;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                String currentSsid = null;
                boolean currentBlockEncrypted = false;
                
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("BSS ")) {
                        if (currentSsid != null && currentSsid.equals(network)) {
                            foundWithIw = true;
                            if (currentBlockEncrypted) {
                                return true;
                            }
                        }
                        currentSsid = null;
                        currentBlockEncrypted = false;
                    } else if (line.startsWith("SSID:")) {
                        currentSsid = line.substring(5).trim();
                    } else if (line.startsWith("RSN:") || line.startsWith("WPA:") || 
                               (line.startsWith("capability:") && line.contains("Privacy"))) {
                        currentBlockEncrypted = true;
                    }
                }
                if (currentSsid != null && currentSsid.equals(network)) {
                    foundWithIw = true;
                    if (currentBlockEncrypted) {
                        return true;
                    }
                }
            }
            process.waitFor();
            
            if (foundWithIw) {
                return false; 
            }

            ProcessBuilder pbFallback = new ProcessBuilder("sudo", "iwlist", adapter, "scan");
            Process processFallback = pbFallback.start();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(processFallback.getInputStream()))) {
                String line;
                String currentEssid = null;
                boolean currentCellEncrypted = false;
                
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("Cell ")) {
                        if (currentEssid != null && currentEssid.equals(network)) {
                            return currentCellEncrypted;
                        }
                        currentEssid = null;
                        currentCellEncrypted = false;
                    } else if (line.contains("Encryption key:")) {
                        if (line.contains("on")) {
                            currentCellEncrypted = true;
                        }
                    } else if (line.contains("ESSID:")) {
                        int start = line.indexOf("\"");
                        int end = line.lastIndexOf("\"");
                        if (start != -1 && end != -1 && start < end) {
                            currentEssid = line.substring(start + 1, end);
                        }
                    }
                }
                if (currentEssid != null && currentEssid.equals(network)) {
                    return currentCellEncrypted;
                }
            }
            processFallback.waitFor();

        } catch (Exception e) {
            System.err.println("Error checking security status for network " + network + ": " + e.getMessage());
        }
        
        return false;
    }

    public static boolean connectToNetwork(String adapter, String ssid, String password) {
        Path tempConf = null;
        boolean success = false;
        
        try {
            // 1. Ensure wireless radio is unblocked
            new ProcessBuilder("sudo", "rfkill", "unblock", "wifi").start().waitFor();

            // 2. Generate wpa_supplicant configuration block using wpa_passphrase
            ProcessBuilder pbPassphrase = new ProcessBuilder("wpa_passphrase", ssid, password);
            Process p1 = pbPassphrase.start();
            
            StringBuilder confContent = new StringBuilder();
            confContent.append("ctrl_interface=/var/run/wpa_supplicant\n");
            confContent.append("update_config=1\n\n");

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(p1.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    confContent.append(line).append("\n");
                }
            }
            p1.waitFor();

            if (confContent.length() == 0) {
                System.err.println("Failed to generate wpa_passphrase configuration.");
                return false;
            }

            tempConf = Files.createTempFile("wpa_supplicant_", ".conf");
            Files.writeString(tempConf, confContent.toString());

            new ProcessBuilder("sudo", "ip", "link", "set", adapter, "down").start().waitFor();
            new ProcessBuilder("sudo", "wpa_cli", "-i", adapter, "terminate").start().waitFor();
            new ProcessBuilder("sudo", "ip", "link", "set", adapter, "up").start().waitFor();

            StringBuilder outputLog = new StringBuilder();

            ProcessBuilder pbWpa = new ProcessBuilder(
                "sudo", "wpa_supplicant", "-B", "-Dnl80211", "-i", adapter, "-c", tempConf.toAbsolutePath().toString()
            );
            pbWpa.redirectErrorStream(true);
            Process pWpa = pbWpa.start();
            
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(pWpa.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    outputLog.append(line).append("\n");
                }
            }
            int wpaExitCode = pWpa.waitFor();

            if (wpaExitCode != 0) {
                ProcessBuilder pbWpaFallback = new ProcessBuilder(
                    "sudo", "wpa_supplicant", "-B", "-i", adapter, "-c", tempConf.toAbsolutePath().toString()
                );
                pbWpaFallback.redirectErrorStream(true);
                Process pWpaFallback = pbWpaFallback.start();
                
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(pWpaFallback.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        outputLog.append(line).append("\n");
                    }
                }
                wpaExitCode = pWpaFallback.waitFor();
            }

            if (wpaExitCode != 0) {
                System.err.println("Failed to start wpa_supplicant. Details:\n" + outputLog.toString());
                return false;
            }

            boolean associated = false;
            for (int i = 0; i < 15; i++) {
                ProcessBuilder pbStatus = new ProcessBuilder("sudo", "wpa_cli", "-i", adapter, "status");
                pbStatus.redirectErrorStream(true);
                Process pStatus = pbStatus.start();
                
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(pStatus.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.contains("wpa_state=COMPLETED")) {
                            associated = true;
                            break;
                        }
                    }
                }
                pStatus.waitFor();
                if (associated) break;
                Thread.sleep(1000);
            }

            if (!associated) {
                System.err.println("Failed to associate with SSID: " + ssid + " (Timed out waiting for handshake).");
                return false;
            }

            ProcessBuilder pbDhcp = new ProcessBuilder("sudo", "udhcpc", "-i", adapter);
            Process pDhcp = pbDhcp.start();
            int dhcpExitCode = pDhcp.waitFor();

            if (dhcpExitCode != 0) {
                ProcessBuilder pbDhcpFallback = new ProcessBuilder("sudo", "dhcpcd", adapter);
                Process pDhcpFallback = pbDhcpFallback.start();
                dhcpExitCode = pDhcpFallback.waitFor();
            }

            success = (dhcpExitCode == 0);
            return success;

        } catch (Exception e) {
            System.err.println("Error connecting to network: " + e.getMessage());
            return false;
        } finally {
            if (!success) {
                try {
                    new ProcessBuilder("sudo", "wpa_cli", "-i", adapter, "terminate").start().waitFor();
                    new ProcessBuilder("sudo", "ip", "link", "set", adapter, "down").start().waitFor();
                    new ProcessBuilder("sudo", "ip", "link", "set", adapter, "up").start().waitFor();
                } catch (Exception ignored) {}
            }
            if (tempConf != null) {
                try { Files.deleteIfExists(tempConf); } catch (Exception ignored) {}
            }
        }
    }

    public static boolean disconnect(String adapter) {
        try {
            ProcessBuilder pbTerm = new ProcessBuilder("sudo", "wpa_cli", "-i", adapter, "terminate");
            pbTerm.start().waitFor();

            new ProcessBuilder("sudo", "pkill", "-f", "udhcpc").start().waitFor();
            new ProcessBuilder("sudo", "pkill", "-f", "dhcpcd").start().waitFor();

            ProcessBuilder pbDown = new ProcessBuilder("sudo", "ip", "link", "set", adapter, "down");
            pbDown.start().waitFor();

            ProcessBuilder pbUp = new ProcessBuilder("sudo", "ip", "link", "set", adapter, "up");
            Process pbUpProcess = pbUp.start();
            int exitCode = pbUpProcess.waitFor();

            return exitCode == 0;
        } catch (Exception e) {
            System.err.println("Error disconnecting adapter " + adapter + ": " + e.getMessage());
            return false;
        }
    }

    public static boolean isConnected(String adapter) {
        if (adapter == null || adapter.equals("lo")) {
            return false;
        }

        try {
            // 1. Check operational state via sysfs
            Path operstatePath = Path.of("/sys/class/net/" + adapter + "/operstate");
            if (Files.exists(operstatePath)) {
                String state = Files.readString(operstatePath).trim();
                if (!state.equalsIgnoreCase("up") && !state.equalsIgnoreCase("unknown")) {
                    return false;
                }
            }

            ProcessBuilder pbIp = new ProcessBuilder("ip", "addr", "show", "dev", adapter);
            Process pIp = pbIp.start();
            boolean hasIp = false;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(pIp.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().startsWith("inet ")) {
                        hasIp = true;
                        break;
                    }
                }
            }
            pIp.waitFor();

            if (!hasIp) {
                return false;
            }

            if (adapter.startsWith("wl")) {
                boolean isLinked = false;
                ProcessBuilder pbIw = new ProcessBuilder("sudo", "iw", "dev", adapter, "link");
                Process pIw = pbIw.start();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(pIw.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.contains("Connected to")) {
                            isLinked = true;
                            break;
                        }
                    }
                }
                pIw.waitFor();

                if (!isLinked) {
                    ProcessBuilder pbStatus = new ProcessBuilder("sudo", "wpa_cli", "-i", adapter, "status");
                    Process pStatus = pbStatus.start();
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(pStatus.getInputStream()))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            if (line.contains("wpa_state=COMPLETED")) {
                                isLinked = true;
                                break;
                            }
                        }
                    }
                    pStatus.waitFor();
                }
                return isLinked;
            }

            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isConnected() {
        boolean hasActiveAdapter = false;
        for (String adapter : getNetworkAdapters()) {
            if (isConnected(adapter)) {
                hasActiveAdapter = true;
                break;
            }
        }

        if (!hasActiveAdapter) {
            return false;
        }

        try {
            ProcessBuilder pbRoute = new ProcessBuilder("ip", "route", "show", "default");
            Process pRoute = pbRoute.start();
            boolean hasDefaultRoute = false;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(pRoute.getInputStream()))) {
                String line = reader.readLine();
                if (line != null && !line.trim().isEmpty()) {
                    hasDefaultRoute = true;
                }
            }
            pRoute.waitFor();
            return hasDefaultRoute;
        } catch (Exception e) {
            return false;
        }
    }

    //use this for debugging and not for serious real-world uses please
    public static void main(String[] args) {
        System.out.println("OSRXNETWORKMANAGER TEST");
        boolean connected = isConnected();
        System.out.println("Internet Connected: " + connected);
    }
}