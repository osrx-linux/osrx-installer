package osrxinstall;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ConfigManager {
	public static void toFile(String content, String dir)
	{
		try {
			Files.writeString(Path.of(dir), content + "\n");
		} catch (IOException e) {}
	}
	
	public static void writeDefaultGRUBConfig()
	{
		String defaultGRUBConfig = "# If you change this file, run 'update-grub' afterwards to update\n"
				+ "# /boot/grub/grub.cfg.\n"
				+ "# For full documentation of the options in this file, see:\n"
				+ "#   info -f grub -n 'Simple configuration'\n"
				+ "\n"
				+ "GRUB_DEFAULT=0\n"
				+ "GRUB_TIMEOUT=5\n"
				+ "GRUB_DISTRIBUTOR=\"$(unset PRETTY_NAME; (. /etc/lsb-release; echo ${PRETTY_NAME:?}) 2>/dev/null || echo Debian)\"\n"
				+ "GRUB_CMDLINE_LINUX_DEFAULT=\"\"\n"
				+ "GRUB_CMDLINE_LINUX=\"\"\n"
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
				+ "GRUB_DISABLE_RECOVERY=\"true\"\n"
				+ "\n"
				+ "# Uncomment to get a beep at grub start\n"
				+ "GRUB_INIT_TUNE=\"480 440 1\"";
		
		toFile(defaultGRUBConfig, "/etc/default/grub");
	}
}
