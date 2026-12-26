package osrxinstall;

import java.awt.Color;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JToggleButton;
import javax.swing.JLabel;
import javax.swing.JProgressBar;

public class ServerSetup extends JFrame {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	public static String username = "demo";
	private static JProgressBar progressBar;
	private static DiskSetup disks;
	private Thread
	done = new Thread() {
		public void run()
		{
			progressBar.setValue(5);
			progressBar.setString("Done!");
			try {Thread.sleep(2000);} catch (Exception e) {}
			setVisible(false);
			disks = new DiskSetup();
			disks.username = username;
			disks.setLocation(getLocation());
			disks.setVisible(true);
		}
	},
	installSMB = new Thread() {
		public void run()
		{
			try {Thread.sleep(2000);} catch (Exception e) {}
			progressBar.setValue(4);
			progressBar.setString("Downloading file hosting (SMB) software... (4/4)");
			OSRXServerSetup.installSMB();
			done.start();
		}
	},
	installFTP = new Thread() {
		public void run()
		{
			try {Thread.sleep(2000);} catch (Exception e) {}
			progressBar.setValue(3);
			progressBar.setString("Downloading file hosting (FTP) software... (3/4)");
			OSRXServerSetup.installFTP();
			installSMB.start();
		}
	},
	installDB = new Thread() {
		public void run()
		{
			try {Thread.sleep(2000);} catch (Exception e) {}
			progressBar.setValue(2);
			progressBar.setString("Downloading database hosting software... (2/4)");
			OSRXServerSetup.installFTP();
			installFTP.start();
		}
	},
	installHTTP = new Thread() {
		public void run()
		{
			try {Thread.sleep(2000);} catch (Exception e) {}
			progressBar.setValue(1);
			progressBar.setString("Downloading webpage hosting software... (1/4)");
			OSRXServerSetup.installFTP();
			installDB.start();
		}
	};
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ServerSetup frame = new ServerSetup();
					frame.setVisible(true);
					
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public ServerSetup() {
		setTitle("OS/RX Server Auto-Config");
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 90);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setBackground(BG); setForeground(FG);
		contentPane.setBackground(BG); contentPane.setForeground(FG);
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblInstallingServerSoftware = new JLabel("Setting up server software (this may take a while)");
		lblInstallingServerSoftware.setForeground(FG);
		lblInstallingServerSoftware.setBounds(12, 12, 424, 17);
		contentPane.add(lblInstallingServerSoftware);
		
		progressBar = new JProgressBar();
		progressBar.setForeground(highlight);
		progressBar.setStringPainted(true);
		progressBar.setString("Loading...");
		progressBar.setBounds(12, 31, 424, 19);
		progressBar.setMinimum(0);
		progressBar.setValue(0);
		progressBar.setMaximum(5);
		contentPane.add(progressBar);
		
		installHTTP.start();
	}
}
