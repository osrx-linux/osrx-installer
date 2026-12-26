package osrxinstall;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OSRXKeyboardManager {

    private static final String BASE_LST_PATH = "/usr/share/X11/xkb/rules/base.lst";
    private static final String XORG_CONF_DIR = "/etc/X11/xorg.conf.d";
    private static final String XORG_CONF_FILE = "00-keyboard.conf";

    private static Map<String, String> loadLayoutMap() {
        Map<String, String> map = new HashMap<>();
        File file = new File(BASE_LST_PATH);

        if (!file.exists()) {
            System.err.println("Error: " + BASE_LST_PATH + " not found. Ensure XKB data is installed.");
            return map;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean inLayoutSection = false;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.equals("! layout")) {
                    inLayoutSection = true;
                    continue;
                }

                if (inLayoutSection) {
                    if (line.startsWith("!")) {
                        break;
                    }
                    if (line.isEmpty()) {
                        continue;
                    }

                    String[] parts = line.split("\\s+", 2);
                    if (parts.length == 2) {
                        String code = parts[0].trim();
                        String description = parts[1].trim();
                        map.put(description, code);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to read keyboard layout configuration file: " + e.getMessage());
        }

        return map;
    }

    public static String[] getAvailableLayouts() {
        Map<String, String> map = loadLayoutMap();
        List<String> descriptions = new ArrayList<>(map.keySet());
        Collections.sort(descriptions);
        return descriptions.toArray(new String[0]);
    }

    public static boolean setLayout(String layoutDescription) {
        String layoutCode = resolveLayoutCode(layoutDescription);
        if (layoutCode == null) return false;

        try {
            ProcessBuilder pb = new ProcessBuilder("setxkbmap", "-layout", layoutCode);
            pb.redirectErrorStream(true);

            Process process = pb.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[setxkbmap output]: " + line);
                }
            }

            return process.waitFor() == 0;

        } catch (IOException | InterruptedException e) {
            System.err.println("Failed to execute setxkbmap command: " + e.getMessage());
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    public static boolean setPermanentLayout(String layoutDescription) {
        String layoutCode = resolveLayoutCode(layoutDescription);
        if (layoutCode == null) return false;

        File dir = new File(XORG_CONF_DIR);
        File configFile = new File(dir, XORG_CONF_FILE);

        String configContent = 
            "Section \"InputClass\"\n" +
            "    Identifier \"System Keyboard\"\n" +
            "    MatchIsKeyboard \"on\"\n" +
            "    Option \"XkbLayout\" \"" + layoutCode + "\"\n" +
            "EndSection\n";

        try {
            if (!dir.exists()) {
                if (!dir.mkdirs()) {
                    System.err.println("Error: Failed to create directory " + XORG_CONF_DIR);
                    return false;
                }
            }

            Files.writeString(configFile.toPath(), configContent);
            System.out.println("Permanent config written to: " + configFile.getAbsolutePath());

            return setLayout(layoutDescription);

        } catch (IOException e) {
            System.err.println("Failed to write permanent keyboard configuration: " + e.getMessage());
            return false;
        }
    }

    private static String resolveLayoutCode(String layoutDescription) {
        if (layoutDescription == null || layoutDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Layout description cannot be null or empty.");
        }

        String cleaned = layoutDescription.trim();
        Map<String, String> map = loadLayoutMap();
        
        String code = map.get(cleaned);
        if (code == null) {
            if (map.containsValue(cleaned)) {
                code = cleaned;
            } else {
                System.err.println("Error: Layout description '" + cleaned + "' not found.");
                return null;
            }
        }
        return code;
    }

    public static void main(String[] args) {
    	//not for real-world uses, only for debugging
    	
        OSRXKeyboardManager manager = new OSRXKeyboardManager();
        System.out.println("Fetching available keyboard layouts...");
        String[] availableLayouts = manager.getAvailableLayouts();
        System.out.println("Layouts found: " + availableLayouts.length);
        for(String layout : availableLayouts) {
        	System.out.println("- " + layout);
        }
    }
}