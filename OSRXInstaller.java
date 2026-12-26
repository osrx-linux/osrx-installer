package osrxinstall;

import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

//WARNING !! this java class *can* and *will* break between Debian versions and archs. fork and debug properly for best results.

public class OSRXInstaller {

    private static JProgressBar progressBar = null;
    private static final String SUCCESS_MESSAGE = "Installation completed successfully!";
    public static boolean manualPartitions = false;

    private static final String GRUB_DEFAULT_APPEND =
            "GRUB_CMDLINE_LINUX=\"\"\n"
            + "\n"
            + "# Uncomment to enable BadRAM filtering, modify to suit your needs\n"
            + "# This works with Linux (no patch required) and with any kernel that obtains\n"
            + "# the memory map information from GRUB (GNU Mach, kernel of FreeBSD ...)\n"
            + "#GRUB_BADRAM=\"0x01234567,0xfefefefe,0x89abcdef,0xefefefef\"\n"
            + "\n"
            + "# Uncomment to disable graphical terminal (grub-pc only)\n"
            + "GRUB_TERMINAL=console\n"
            + "\n"
            + "# The resolution used on graphical terminal\n"
            + "# note that you can use only modes which your graphic card supports via VBE\n"
            + "# you can see them in real GRUB with the command `vbeinfo'\n"
            + "GRUB_GFXMODE=1024x768\n"
            + "\n"
            + "# Uncomment if you don't want GRUB to pass \"root=UUID=xxx\" parameter to Linux\n"
            + "#GRUB_DISABLE_LINUX_UUID=true\n"
            + "\n"
            + "# Uncomment to disable generation of recovery mode menu entries\n"
            + "#GRUB_DISABLE_RECOVERY=\"true\"\n"
            + "\n"
            + "# Uncomment to get a beep at grub start\n"
            + "GRUB_INIT_TUNE=\"480 440 1\"\n";

    
    public static void setProgressBar(JProgressBar pb) {
        progressBar = pb;
        if (progressBar != null) {
            SwingUtilities.invokeLater(() -> {
                progressBar.setMinimum(0);
                progressBar.setMaximum(100);
                progressBar.setValue(0);
                progressBar.setStringPainted(true);
            });
        }
    }

   
    private static void updateProgress(int percent, String message) {
        System.out.println("[PROGRESS " + percent + "%] " + message);
        if (progressBar != null) {
            SwingUtilities.invokeLater(() -> {
                progressBar.setValue(percent);
                progressBar.setString(message);

                String lower = message.toLowerCase();
                if (lower.contains("installation failure")) {
                    progressBar.setForeground(Color.red.darker().darker());
                } else if (message.contains(SUCCESS_MESSAGE)) {
                    progressBar.setForeground(Color.green.darker().darker());
                }
            });
        }
    }

    public static class DiskInfo {
        private final String name;
        private final String path;
        private final String size;

        public DiskInfo(String name, String path, String size) {
            this.name = name;
            this.path = path;
            this.size = size;
        }

        public String getPath() { return path; }
        public String getName() { return name; }
        public String getSize() { return size; }

        @Override
        public String toString() {
            return String.format("%s (%s) - %s", path, size, name);
        }
    }

    public static void preliminaryCommandsV3() {
        List<String> targets = List.of(
            "/home/demo/.cache",
            "/home/demo/.config/geany",
            "/home/demo/.config/mozilla",
            "/home/demo/.config/featherpad",
            "/home/demo/.config/MX-Linux",
            "/home/demo/.gnupg",
            "/home/demo/.dbus",
            "/home/demo/.bash_history",
            "/home/demo/.config/gtk-3.0/bookmarks"
        );
        for (String target : targets) {
            runCommand(List.of("rm", "-rf", target));
        }
    }

    public static String getParentDisk(String partitionPath) {
        if (partitionPath == null) return null;
        File f = new File(partitionPath);
        String name = f.getName();
        if (name.startsWith("nvme") || name.startsWith("mmcblk")) {
            int pIdx = name.lastIndexOf('p');
            if (pIdx > 0) {
                return "/dev/" + name.substring(0, pIdx);
            }
        } else {
            String diskName = name.replaceAll("\\d+$", "");
            return "/dev/" + diskName;
        }
        return partitionPath;
    }

    public static String getLiveBootDisk() {
        String source = runCommandSTR(List.of("findmnt", "-n", "-o", "SOURCE", "/"));
        if (source != null && !source.trim().isEmpty()) {
            return getParentDisk(source.trim());
        }
        return null;
    }

    public static List<DiskInfo> getAvailableDisksV4() {
        List<DiskInfo> disks = new ArrayList<>();
        String liveBootDisk = getLiveBootDisk();
        try {
            List<String> command = List.of("lsblk", "-d", "-n", "-o", "NAME,SIZE,TYPE");
            ProcessBuilder pb = new ProcessBuilder(command);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.trim().split("\\s+");
                    if (parts.length >= 2) {
                        String name = parts[0];
                        String size = parts[1];
                        String type = (parts.length >= 3) ? parts[2] : "";

                        boolean isDiskType = type.equalsIgnoreCase("disk") || type.equalsIgnoreCase("raid");
                        boolean matchesDiskPattern = name.matches("^(sd|hd|vd|xvd|nvme[0-9]+n[0-9]+|mmcblk[0-9]+|md[0-9]+|cciss!c[0-9]d[0-9]|dasd[0-9]+)[a-z0-9]*$");

                        boolean isExcluded = type.equalsIgnoreCase("part") || type.equalsIgnoreCase("loop")
                                          || type.equalsIgnoreCase("rom") || type.equalsIgnoreCase("lvm")
                                          || type.equalsIgnoreCase("crypt");

                        if ((isDiskType || matchesDiskPattern) && !isExcluded) {
                            String path = "/dev/" + name;
                            if (liveBootDisk == null || !path.equals(liveBootDisk)) {
                                disks.add(new DiskInfo(name, path, size));
                            }
                        }
                    }
                }
            }
            process.waitFor();
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to list disks: " + e.getMessage());
        }
        return disks;
    }

    public static boolean isUefiSystem() {
        return new File("/sys/firmware/efi").exists();
    }

    public static boolean partitionDisk(String targetDisk, boolean isUefi) {
        if (isUefi) {
            updateProgress(10, "Creating GPT partition table...");
            if (!runCommand(List.of("parted", "-s", targetDisk, "mklabel", "gpt"))) return false;
            if (!runCommand(List.of("parted", "-s", targetDisk, "mkpart", "esp", "fat32", "1MiB", "512MiB"))) return false;
            if (!runCommand(List.of("parted", "-s", targetDisk, "set", "1", "esp", "on"))) return false;
            if (!runCommand(List.of("parted", "-s", targetDisk, "mkpart", "primary", "ext4", "512MiB", "100%"))) return false;
        } else {
            updateProgress(10, "Creating MBR partition table...");
            if (!runCommand(List.of("parted", "-s", targetDisk, "mklabel", "msdos"))) return false;
            if (!runCommand(List.of("parted", "-s", targetDisk, "mkpart", "primary", "ext4", "1MiB", "100%"))) return false;
        }

        runCommand(List.of("partprobe", targetDisk));
        runCommand(List.of("udevadm", "settle"));
        return true;
    }

    public static String getPartitionUuid(String partitionPath) {
        String out = runCommandSTR(List.of("blkid", "-s", "UUID", "-o", "value", partitionPath));
        return (out == null || out.isBlank()) ? null : out.trim();
    }

    public static boolean writeFstab(String targetMountPoint, String rootUuid, String efiUuid, String swapUuid, boolean isUefi) {
        try {
            updateProgress(75, "Writing target /etc/fstab...");
            List<String> lines = new ArrayList<>();
            lines.add("# /etc/fstab generated by OSRXInstaller");
            lines.add("UUID=" + rootUuid + " / ext4 noatime,errors=remount-ro 0 1");
            if (isUefi && efiUuid != null) {
                lines.add("UUID=" + efiUuid + " /boot/efi vfat umask=0077 0 2");
            }
            if (swapUuid != null) {
                lines.add("UUID=" + swapUuid + " none swap sw 0 0");
            }
            Files.write(Paths.get(targetMountPoint, "etc", "fstab"), lines,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            updateProgress(0, "Installation failure: unable to write /etc/fstab!");
            return false;
        }
    }

    private static boolean appendTargetGrubDefaults(String targetMountPoint) {
        try {
            File grubDefault = Paths.get(targetMountPoint, "etc", "default", "grub").toFile();
            if (!grubDefault.getParentFile().exists()) {
                grubDefault.getParentFile().mkdirs();
            }
            Files.writeString(grubDefault.toPath(), "\n" + GRUB_DEFAULT_APPEND,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to update target /etc/default/grub: " + e.getMessage());
            updateProgress(0, "Installation failure: unable to update target /etc/default/grub!");
            return false;
        }
    }

    private static List<String> mountChrootPseudoFs(String targetMountPoint, boolean isUefi) {
        List<String> mounted = new ArrayList<>();
        String[][] binds = {
            {"/dev", targetMountPoint + "/dev"},
            {"/dev/pts", targetMountPoint + "/dev/pts"},
            {"/proc", targetMountPoint + "/proc"},
            {"/sys", targetMountPoint + "/sys"},
            {"/run", targetMountPoint + "/run"}
        };
        for (String[] pair : binds) {
            File dst = new File(pair[1]);
            if (!dst.exists()) dst.mkdirs();
            if (runCommand(List.of("mount", "--bind", pair[0], pair[1]))) {
                mounted.add(pair[1]);
            }
        }
        if (isUefi && new File("/sys/firmware/efi/efivars").exists()) {
            File efivars = new File(targetMountPoint + "/sys/firmware/efi/efivars");
            if (!efivars.exists()) efivars.mkdirs();
            if (runCommand(List.of("mount", "--bind", "/sys/firmware/efi/efivars", efivars.getAbsolutePath()))) {
                mounted.add(efivars.getAbsolutePath());
            }
        }
        return mounted;
    }

    private static void unmountChrootPseudoFs(List<String> mounted) {
        for (int i = mounted.size() - 1; i >= 0; i--) {
            runCommand(List.of("umount", "-lf", mounted.get(i)));
        }
    }

    private static void dumpBootDiagnostics(String targetDisk, String targetMountPoint, boolean isUefi) {
        System.out.println("=== BOOT DIAGNOSTICS ===");
        System.out.println("Target disk: " + targetDisk + " | UEFI mode: " + isUefi);
        runCommand(List.of("findmnt", "-no", "SOURCE,FSTYPE,TARGET", "/", targetMountPoint));
        runCommand(List.of("blkid"));
        runCommand(List.of("ls", "-la", targetMountPoint + "/boot", targetMountPoint + "/boot/grub"));
        if (!isUefi) {
            runCommand(List.of("ls", "-la", targetMountPoint + "/boot/grub/i386-pc"));
        } else {
            runCommand(List.of("ls", "-la", targetMountPoint + "/boot/efi"));
        }
        runCommand(List.of("cat", targetMountPoint + "/etc/fstab"));
        runCommand(List.of("chroot", targetMountPoint, "grub-probe", "--target=device", "/boot/grub"));
        runCommand(List.of("grep", "-E", "menuentry|linux|initrd|UUID=", targetMountPoint + "/boot/grub/grub.cfg"));
        System.out.println("========================");
    }

    public static boolean configureBootloaderInChroot(String targetDisk, String targetMountPoint, boolean isUefi) {
        if (!new File(targetMountPoint, "boot").exists()) {
            updateProgress(0, "Installation failure: target /boot directory is missing!");
            return false;
        }
        if (!appendTargetGrubDefaults(targetMountPoint)) {
            return false;
        }

        updateProgress(85, "Updating initramfs and GRUB in chroot...");
        List<String> mounted = mountChrootPseudoFs(targetMountPoint, isUefi);
        try {
            if (new File(targetMountPoint + "/usr/sbin/update-initramfs").exists()
                    || new File(targetMountPoint + "/sbin/update-initramfs").exists()) {
                if (!runCommand(List.of("chroot", targetMountPoint, "update-initramfs", "-u", "-k", "all"))) {
                    return false;
                }
            }

            if (isUefi) {
                if (!runCommand(List.of("chroot", targetMountPoint, "grub-install",
                        "--target=x86_64-efi", "--efi-directory=/boot/efi", "--bootloader-id=OSRX", "--recheck"))) {
                    return false;
                }
            } else {
                if (!runCommand(List.of("chroot", targetMountPoint, "grub-install",
                        "--target=i386-pc", "--boot-directory=/boot", "--recheck", targetDisk))) {
                    return false;
                }
            }

            boolean grubUpdated = runCommand(List.of("chroot", targetMountPoint, "update-grub"));
            dumpBootDiagnostics(targetDisk, targetMountPoint, isUefi);
            return grubUpdated;
        } finally {
            unmountChrootPseudoFs(mounted);
        }
    }

    public static void runCommandAndWait(List<String> command) {
        try {
            ProcessBuilder processBuilder = new ProcessBuilder(command);
            Process process = processBuilder.start();
            try (BufferedReader cmdout = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = cmdout.readLine()) != null) {
                    System.out.println(line);
                }
            }
            process.waitFor();
        } catch (Exception ignored) {
        }
    }

    public static boolean runCommand(List<String> command) {
        try {
            System.out.println("[EXEC] " + String.join(" ", command));
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("  > " + line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.err.println("[ERROR] Command failed with exit code: " + exitCode);
                updateProgress(0, "Installation failure: command returned " + exitCode);
                return false;
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static String runCommandSTR(List<String> command) {
        try {
            System.out.println("[EXEC] " + String.join(" ", command));
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static List<String> runCommandLST(List<String> command) {
        String out = runCommandSTR(command);
        return out == null ? List.of() : out.lines().collect(Collectors.toList());
    }

    public static void configureAutoLogin(String targetMountPoint, String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        try {
            updateProgress(46, "Configuring automatic login for '" + username + "'...");

            File lightdmConfDir = new File(targetMountPoint + "/etc/lightdm");
            if (lightdmConfDir.exists()) {
                File lightdmConf = new File(lightdmConfDir, "lightdm.conf");
                List<String> lines = lightdmConf.exists()
                        ? Files.readAllLines(lightdmConf.toPath())
                        : new ArrayList<>();

                boolean seatFound = false;
                List<String> newLines = new ArrayList<>();
                for (String line : lines) {
                    if (line.trim().equals("[Seat:*]")) {
                        seatFound = true;
                    }
                    newLines.add(line);
                    if (seatFound && line.trim().startsWith("#autologin-user=")) {
                        newLines.set(newLines.size() - 1, "autologin-user=" + username);
                    } else if (seatFound && line.trim().startsWith("#autologin-user-timeout=")) {
                        newLines.set(newLines.size() - 1, "autologin-user-timeout=0");
                    }
                }

                if (!seatFound) {
                    newLines.add("");
                    newLines.add("[Seat:*]");
                    newLines.add("autologin-user=" + username);
                    newLines.add("autologin-user-timeout=0");
                } else if (newLines.stream().noneMatch(l -> l.startsWith("autologin-user="))) {
                    newLines.add("autologin-user=" + username);
                    newLines.add("autologin-user-timeout=0");
                }
                Files.write(lightdmConf.toPath(), newLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }

            File gdmCustomConf = new File(targetMountPoint + "/etc/gdm3/custom.conf");
            if (gdmCustomConf.exists()) {
                List<String> gdmLines = Files.readAllLines(gdmCustomConf.toPath());
                List<String> newGdmLines = new ArrayList<>();
                for (String line : gdmLines) {
                    if (line.trim().startsWith("#AutomaticLoginEnable = true")) {
                        newGdmLines.add("AutomaticLoginEnable = true");
                    } else if (line.trim().startsWith("#AutomaticLogin = user")) {
                        newGdmLines.add("AutomaticLogin = " + username);
                    } else {
                        newGdmLines.add(line);
                    }
                }
                Files.write(gdmCustomConf.toPath(), newGdmLines, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void customizeUsername(String targetMountPoint, String newUsername) {
        if (newUsername == null || newUsername.trim().isEmpty() || newUsername.equals("demo")) {
            configureAutoLogin(targetMountPoint, "demo");
            return;
        }
        File passwd = new File(targetMountPoint + "/etc/passwd");
        boolean hasDemo = false;
        try {
            if (passwd.exists()) {
                hasDemo = Files.readAllLines(passwd.toPath()).stream().anyMatch(l -> l.startsWith("demo:"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (!hasDemo) {
            configureAutoLogin(targetMountPoint, newUsername);
            return;
        }

        List<String> mounted = mountChrootPseudoFs(targetMountPoint, false);
        try {
            updateProgress(45, "Customizing username to '" + newUsername + "'...");
            if (runCommand(List.of("chroot", targetMountPoint, "usermod", "-l", newUsername, "-d", "/home/" + newUsername, "-m", "demo"))) {
                runCommand(List.of("chroot", targetMountPoint, "groupmod", "-n", newUsername, "demo"));
            }
            configureAutoLogin(targetMountPoint, newUsername);
        } finally {
            unmountChrootPseudoFs(mounted);
        }
    }

    public static boolean copyLiveFilesystem(String sourceRoot, String targetMountPoint, String newUsername) {
    	System.out.println("=== SOURCE FILESYSTEM MOUNTS ===");
    	runCommandAndWait(List.of("findmnt", "-no", "SOURCE,FSTYPE,TARGET", "/"));
    	runCommandAndWait(List.of("findmnt", "-no", "SOURCE,FSTYPE,TARGET", targetMountPoint));

    	String normalizedSource = "/".equals(sourceRoot) ? "" : sourceRoot;
    	List<String> cmd = List.of(
    	    "rsync", "-aAXx", "--info=progress2", "--no-inc-recursive",
    	    normalizedSource + "/",
    	    targetMountPoint + "/",
    	    "--exclude=/dev/*", "--exclude=/proc/*", "--exclude=/sys/*",
    	    "--exclude=/tmp/*", "--exclude=/run/*", "--exclude=/mnt/*",
    	    "--exclude=/media/*", "--exclude=/live/*", "--exclude=/cdrom/*",
    	    "--exclude=/lost+found", "--exclude=/swapfile"
    	);

        try {
            System.out.println("[EXEC] " + String.join(" ", cmd));
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            Pattern percentPattern = Pattern.compile("(\\d+)%");
            int lastOverallPercent = 40;

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("  > " + line);
                    if (line.contains("to-chk=") || line.contains("xfr#")) {
                        Matcher matcher = percentPattern.matcher(line);
                        if (matcher.find()) {
                            try {
                                int rsyncPercent = Integer.parseInt(matcher.group(1));
                                int overallPercent = 40 + (rsyncPercent * 35) / 100;
                                if (overallPercent > lastOverallPercent && overallPercent <= 75) {
                                    lastOverallPercent = overallPercent;
                                    updateProgress(overallPercent, "Copying live system files... (" + rsyncPercent + "%)");
                                }
                            } catch (NumberFormatException ignored) {}
                        }
                    }
                }
            }

            int exitCode = process.waitFor();
            if (exitCode == 24) {
                System.out.println("[INFO] rsync completed with code 24. Proceeding...");
            } else if (exitCode != 0) {
                System.err.println("[ERROR] rsync failed with exit code: " + exitCode);
                updateProgress(0, "Installation failure: rsync failed, error code " + exitCode);
                return false;
            }

            customizeUsername(targetMountPoint, newUsername);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean executeInstallationAuto(String targetDisk, String newUsername) {
        updateProgress(0, "Preparing installation...");

        String diskPath = getParentDisk(targetDisk);
        boolean isUefiSystem = isUefiSystem();
        String diskName = new File(diskPath).getName();
        boolean isNvme = diskName.startsWith("nvme") || diskName.startsWith("mmcblk");
        boolean isUefi = isUefiSystem || isNvme;

        String partitionSuffix = isNvme ? "p" : "";
        String efiPartition = isUefi ? diskPath + partitionSuffix + "1" : null;
        String rootPartition = isUefi ? diskPath + partitionSuffix + "2" : diskPath + partitionSuffix + "1";

        if (!partitionDisk(diskPath, isUefi)) return false;

        if (isUefi) {
            updateProgress(25, "Formatting EFI partition as FAT32...");
            if (!runCommand(List.of("mkfs.fat", "-F32", efiPartition))) return false;
        }
        updateProgress(30, "Formatting root partition as ext4...");
        if (!runCommand(List.of("mkfs.ext4", "-F", rootPartition))) return false;

        String mountPoint = "/mnt/target-root";
        File mountDir = new File(mountPoint);
        if (!mountDir.exists() && !mountDir.mkdirs()) return false;

        updateProgress(40, "Mounting target partitions...");
        if (!runCommand(List.of("mount", rootPartition, mountPoint))) return false;

        try {
            if (isUefi) {
                File efiDir = new File(mountPoint + "/boot/efi");
                if (!efiDir.exists() && !efiDir.mkdirs()) return false;
                if (!runCommand(List.of("mount", efiPartition, efiDir.getAbsolutePath()))) return false;
            }

            if (!copyLiveFilesystem("/", mountPoint, newUsername)) return false;

            String rootUuid = getPartitionUuid(rootPartition);
            String efiUuid = isUefi ? getPartitionUuid(efiPartition) : null;
            if (rootUuid == null || !writeFstab(mountPoint, rootUuid, efiUuid, null, isUefi)) return false;

            if (!configureBootloaderInChroot(diskPath, mountPoint, isUefi)) return false;

            updateProgress(100, SUCCESS_MESSAGE);
            return true;
        } finally {
            if (isUefi) runCommand(List.of("umount", "-lf", mountPoint + "/boot/efi"));
            runCommand(List.of("umount", "-lf", mountPoint));
        }
    }

    public static boolean executeInstallationManual(String targetExt4, String targetEfi, String targetSwap, String newUsername) {
        updateProgress(0, "Preparing manual installation...");

        if (targetExt4 == null || targetExt4.trim().isEmpty()) {
            updateProgress(0, "Installation Failure: EXT4 partition path is missing or invalid! " + targetExt4);
            return false;
        }

        boolean hasEfi = targetEfi != null && !targetEfi.trim().isEmpty();
        boolean hasSwap = targetSwap != null && !targetSwap.trim().isEmpty();
        boolean isUefi = hasEfi || isUefiSystem();

        if (hasSwap) runCommandAndWait(List.of("swapoff", targetSwap));
        runCommandAndWait(List.of("umount", "-lf", targetExt4));
        if (hasEfi) runCommandAndWait(List.of("umount", "-lf", targetEfi));

        if (hasSwap) {
            updateProgress(15, "Setting up SWAP partition (" + targetSwap + ")...");
            if (!runCommand(List.of("mkswap", targetSwap)) || !runCommand(List.of("swapon", targetSwap))) {
                return false;
            }
        }

        if (hasEfi) {
            updateProgress(25, "Formatting EFI partition as FAT32 (" + targetEfi + ")...");
            if (!runCommand(List.of("mkfs.fat", "-F32", targetEfi))) {
                if (hasSwap) runCommand(List.of("swapoff", targetSwap));
                return false;
            }
        }

        updateProgress(35, "Formatting EXT4 system partition (" + targetExt4 + ")...");
        if (!runCommand(List.of("mkfs.ext4", "-F", targetExt4))) {
            if (hasSwap) runCommand(List.of("swapoff", targetSwap));
            return false;
        }

        String mountPoint = "/mnt/target-root";
        File mountDir = new File(mountPoint);
        if (!mountDir.exists() && !mountDir.mkdirs()) {
            if (hasSwap) runCommand(List.of("swapoff", targetSwap));
            return false;
        }

        updateProgress(40, "Mounting target root partition...");
        if (!runCommand(List.of("mount", targetExt4, mountPoint))) {
            if (hasSwap) runCommand(List.of("swapoff", targetSwap));
            return false;
        }

        try {
            if (hasEfi) {
                File efiDir = new File(mountPoint + "/boot/efi");
                if (!efiDir.exists() && !efiDir.mkdirs()) return false;
                if (!runCommand(List.of("mount", targetEfi, efiDir.getAbsolutePath()))) return false;
            }

            if (!copyLiveFilesystem("/", mountPoint, newUsername)) return false;

            String rootUuid = getPartitionUuid(targetExt4);
            String efiUuid = hasEfi ? getPartitionUuid(targetEfi) : null;
            String swapUuid = hasSwap ? getPartitionUuid(targetSwap) : null;
            if (rootUuid == null || !writeFstab(mountPoint, rootUuid, efiUuid, swapUuid, isUefi)) return false;

            String targetDisk = getParentDisk(targetExt4);
            if (!configureBootloaderInChroot(targetDisk, mountPoint, isUefi)) return false;

            updateProgress(100, SUCCESS_MESSAGE);
            return true;
        } finally {
            if (hasEfi) runCommand(List.of("umount", "-lf", mountPoint + "/boot/efi"));
            runCommand(List.of("umount", "-lf", mountPoint));
            if (hasSwap) runCommand(List.of("swapoff", targetSwap));
        }
    }

    public static boolean runInstaller(String targetExt4, String targetFat, String targetSwap, String installMode, String newUsername) {
        manualPartitions = installMode == null || !installMode.toLowerCase().contains("auto");

        if (!"root".equals(System.getProperty("user.name"))) {
            System.err.println("Error: This application must be run with root privileges (sudo).");
            updateProgress(100, "Installation Failure - Not running as root!");
            return false;
        }

        List<DiskInfo> disks = getAvailableDisksV4();
        if (disks.isEmpty()) {
            System.err.println("Error: No available disks found.");
            updateProgress(100, "Installation Failure - No available disks found!");
            return false;
        }

        if (targetExt4 == null || targetExt4.trim().isEmpty()) {
            updateProgress(100, "Installation Failure - EXT4 partition path is missing or invalid!");
            return false;
        }

        if (manualPartitions) {
            return executeInstallationManual(targetExt4, targetFat, targetSwap, newUsername);
        }
        return executeInstallationAuto(targetExt4, newUsername);
    }

    public static void main(String[] args) {
        String targetExt4 = args.length > 0 ? args[0] : null;
        String targetFat = args.length > 1 ? args[1] : null;
        String targetSwap = args.length > 2 ? args[2] : null;
        String mode = args.length > 3 ? args[3] : null;
        String newUsername = args.length > 4 ? args[4] : null;

        boolean success = runInstaller(targetExt4, targetFat, targetSwap, mode, newUsername);
        System.out.println("PROGRAM EXITED WITH CODE " + (success ? 0 : 1));
    }
}