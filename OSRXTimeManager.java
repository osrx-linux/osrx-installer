package osrxinstall;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.TimeZone;

public class OSRXTimeManager {

    public static void setTime(int hours, int minutes, int seconds) throws IOException, InterruptedException {
        String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        executeCommand(new String[]{"sudo", "date", "-s", timeStr});
    }

    public static String[] getAvailableTimezones() {
        return TimeZone.getAvailableIDs();
    }

    public static void setTimezone(String timezoneId) throws IOException, InterruptedException {
        boolean isValid = false;
        for (String id : TimeZone.getAvailableIDs()) {
            if (id.equals(timezoneId)) {
                isValid = true;
                break;
            }
        }
        if (!isValid) {
            throw new IllegalArgumentException("Invalid timezone ID: " + timezoneId);
        }

        System.out.println("Timezone ID:" + timezoneId);
        
        String zoneInfoPath = "/usr/share/zoneinfo/" + timezoneId;
        //executeCommand(new String[]{"sudo","ln", "-sf", zoneInfoPath, "/etc/localtime"});
        executeCommand(new String[] {"sudo", "ln", "-snf", zoneInfoPath, "/etc/localtime"});
        executeCommand(new String[] {"sudo", "dpkg-reconfigure", "-f", "noninteractive", "tzdata"});
        
        
        
        System.out.println("Loaded " + zoneInfoPath);
    }
    
    public static String syncNetTime() {
    	try {
			return executeCommand(new String[]{"sudo", "ntpdate", "pool.ntp.org"});
		} catch (Exception e) {
			e.printStackTrace();
			return "failure";
		}
    }
    
    public static String getTimeZone() {
    	try {
			return executeCommand(new String[] {"cat", "/etc/timezone"});
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
    }
    
    public static void setDate(String day, String month, String year) throws IOException, InterruptedException {
        String dateStr = String.format("%s-%s-%s", year, month, day);
        executeCommand(new String[]{"sudo", "date", "-s", dateStr});
    }

    private static String executeCommand(String[] command) throws IOException, InterruptedException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.redirectErrorStream(true);
        Process process = pb.start();
        String outputBuffer = "";
        //output/errors for debugging
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                outputBuffer += line;
                System.out.println(line+"\n");
            }
        }

        int exitCode = process.waitFor();
        if (exitCode != 0) {
            throw new RuntimeException("Command failed with exit code " + exitCode + ": " + String.join(" ", command));
        }
        return outputBuffer;
    }

}