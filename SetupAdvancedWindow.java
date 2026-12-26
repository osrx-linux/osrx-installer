package osrxinstall;

import java.awt.EventQueue;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import osrxinstall.OSRXPartitionManager.partdata;

import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.border.LineBorder;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.awt.event.ActionEvent;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import java.awt.Toolkit;

public class SetupAdvancedWindow extends JFrame {

	private JPanel contentPane;
	private String EXT4 = null;
	private String EFI = null;
	private String SWAP = null;
	private DiskSetup master = new DiskSetup();
	public static JButton btnInstall, btnEasySetup;
	public static SetupAdvancedWindow frame;
	public static String username = "demo";
	private static JComboBox efiCombo, ext4Combo, swapCombo;
	private static Finish finish = new Finish();
	public void setMaster(DiskSetup frame2)
	{
		this.master = frame2;
	}
	
	SwingWorker<Void, Void> threadInstall = new SwingWorker<Void, Void>() {
			    @Override
			    protected Void doInBackground() throws Exception {
			        // This runs entirely on the background thread
			    	System.out.println("Starting manual installer thread...");
			    	String[] args = {EXT4, (OSRXInstaller.isUefiSystem() ? EFI : null), SWAP, "manual"};
			        OSRXInstaller.main(args);
			        return null;
			    }

			    @Override
			    protected void done() {
			        setVisible(false);
			        finish.setVisible(true);
			    }
			};
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					frame = new SetupAdvancedWindow();
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public SetupAdvancedWindow() {
		setIconImage(Toolkit.getDefaultToolkit().getImage("/usr/share/pixmaps/.osrx.png"));
		//make the buttons like in SetupWindowV1/V2 and make the tooltips appear immediately upon hover
		UIManager.put("Button.select", DiskSetup.highlight);
		ToolTipManager.sharedInstance().setInitialDelay(0);
		setResizable(false);
		setTitle("OS/RX Advanced Setup");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBackground(DiskSetup.BG);
		setForeground(DiskSetup.FG);
		setBounds(100, 100, 450, 380);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setBackground(getBackground());
		contentPane.setForeground(getForeground());
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel topPanel = new JPanel();
		topPanel.setBorder(null);
		topPanel.setBackground(DiskSetup.highlight);
		topPanel.setBounds(0, 0, 448, 79);
		contentPane.add(topPanel);
		topPanel.setLayout(null);
		
		JLabel lblTitle = new JLabel("Advanced Setup");
		lblTitle.setVerticalAlignment(SwingConstants.BOTTOM);
		lblTitle.setBounds(12, 0, 304, 50);
		lblTitle.setForeground(getForeground());
		lblTitle.setFont(new Font("Dialog", Font.BOLD, 28));
		topPanel.add(lblTitle);
		
		JLabel lblIcn = new JLabel("");
		lblIcn.setIcon(new ImageIcon(SetupAdvancedWindow.class.getResource("/osrxinstall/cd128.png")));
		lblIcn.setBounds(318, 12, 130, 124);
		topPanel.add(lblIcn);
		
		JLabel lblNewLabel = new JLabel("Advanced setup interface for the OS/RX Installer");
		lblNewLabel.setForeground(getForeground());
		lblNewLabel.setBounds(12, 50, 304, 17);
		topPanel.add(lblNewLabel);
		
		JPanel btmPanel = new JPanel();
		btmPanel.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
		btmPanel.setBackground(DiskSetup.BG2);
		btmPanel.setBounds(0, 312, 448, 40);
		contentPane.add(btmPanel);
		btmPanel.setLayout(null);
		
		btnEasySetup = new JButton("Back...");
		btnEasySetup.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);
				master.username = username;
				master.setVisible(true);
			}
		});
		btnEasySetup.setBorder(new LineBorder(new Color(0, 0, 0)));
		btnEasySetup.setFocusable(false);
		btnEasySetup.setForeground(getForeground());
		btnEasySetup.setBackground(DiskSetup.highlight.darker());
		btnEasySetup.setBounds(12, 7, 74, 28);
		btmPanel.add(btnEasySetup);
		
		btnInstall = new JButton("Install");
		btnInstall.setForeground(new Color(233, 233, 233));
		btnInstall.setFocusable(false);
		btnInstall.setBorder(new LineBorder(new Color(0, 0, 0)));
		btnInstall.setBackground(new Color(14, 58, 110));
		btnInstall.setBounds(331, 7, 105, 28);
		btmPanel.add(btnInstall);
		
		JPanel centrePanel = new JPanel();
		centrePanel.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
		centrePanel.setBackground(getBackground());
		centrePanel.setBounds(0, 79, 448, 234);
		contentPane.add(centrePanel);
		centrePanel.setLayout(null);
		
		//load ext4, swap and fat32
		String[] EXT4Parts = new String[OSRXPartitionManager.getPartitionsByFormat("ext4").length];
		String[] SWAPParts = new String[OSRXPartitionManager.getPartitionsByFormat("swap").length];
		String[] FAT32Parts = new String[OSRXPartitionManager.getPartitionsByFormat("vfat").length];
		for(int i=0; i<OSRXPartitionManager.getPartitionsByFormat("ext4").length; i++) {EXT4Parts[i] = OSRXPartitionManager.getPartitionsByFormat("ext4")[i].getPath();}
		for(int i=0; i<OSRXPartitionManager.getPartitionsByFormat("swap").length; i++) {SWAPParts[i] = OSRXPartitionManager.getPartitionsByFormat("swap")[i].getPath();}
		for(int i=0; i<OSRXPartitionManager.getPartitionsByFormat("vfat").length; i++) {FAT32Parts[i] = OSRXPartitionManager.getPartitionsByFormat("fat")[i].getPath();}
		
		//load defaults into installer variables
		if(OSRXPartitionManager.getPartitionsByFormat("ext4").length > 0) EXT4 = OSRXPartitionManager.getPartitionsByFormat("ext4")[0].getPath();
		if(OSRXPartitionManager.getPartitionsByFormat("vfat").length > 0) EFI = OSRXPartitionManager.getPartitionsByFormat("vfat")[0].getPath();
		if(OSRXPartitionManager.getPartitionsByFormat("swap").length > 0) SWAP = OSRXPartitionManager.getPartitionsByFormat("swap")[0].getPath();
		
		ext4Combo = new JComboBox(new DefaultComboBoxModel<>(EXT4Parts));
		ext4Combo.setFocusable(false);
		ext4Combo.setForeground(DiskSetup.FG);
		ext4Combo.setFont(new Font("Dialog", Font.PLAIN, 10));
		ext4Combo.setBackground(new Color(80, 80, 80));
		ext4Combo.setBounds(135, 12, 301, 17);
		centrePanel.add(ext4Combo);
		
		JLabel lblEXT4Part = new JLabel("Ext4 Partition:");
		lblEXT4Part.setToolTipText("The Ext4 partition is where OS/RX will be installed. If you're using UEFI and/or PCIe/NVMe booting make sure to also use an EFI partition.");
		ext4Combo.setToolTipText(lblEXT4Part.getToolTipText());
		lblEXT4Part.setHorizontalAlignment(SwingConstants.LEFT);
		lblEXT4Part.setForeground(new Color(233, 233, 233));
		lblEXT4Part.setBounds(10, 12, 126, 17);
		centrePanel.add(lblEXT4Part);
		
		swapCombo = new JComboBox(new DefaultComboBoxModel<>(SWAPParts));
		swapCombo.setVisible(false);
		swapCombo.setFocusable(false);
		swapCombo.setForeground(ext4Combo.getForeground());
		swapCombo.setFont(ext4Combo.getFont());
		swapCombo.setBackground(new Color(80, 80, 80));
		swapCombo.setBounds(135, 72, 301, 17);
		centrePanel.add(swapCombo);
		
		JCheckBox chckbxSwapPart = new JCheckBox("Swap Partition:");
		chckbxSwapPart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				swapCombo.setVisible(chckbxSwapPart.isSelected());
			}
		});
		chckbxSwapPart.setToolTipText("A swap partition is used as both an extension and a safety net for your system memory.");
		swapCombo.setToolTipText(chckbxSwapPart.getToolTipText());
		chckbxSwapPart.setOpaque(false);
		chckbxSwapPart.setHorizontalAlignment(SwingConstants.LEFT);
		chckbxSwapPart.setForeground(new Color(233, 233, 233));
		chckbxSwapPart.setFocusable(false);
		chckbxSwapPart.setBounds(8, 72, 128, 17);
		centrePanel.add(chckbxSwapPart);
		
		efiCombo = new JComboBox(new DefaultComboBoxModel<>(FAT32Parts));
		efiCombo.setVisible(false);
		efiCombo.setForeground(ext4Combo.getForeground());
		efiCombo.setFont(ext4Combo.getFont());
		efiCombo.setFocusable(false);
		efiCombo.setBackground(new Color(80, 80, 80));
		efiCombo.setBounds(135, 42, 301, 17);
		centrePanel.add(efiCombo);
		
		JCheckBox chckbxEfiPart = new JCheckBox("EFI Partition:");
		chckbxEfiPart.setEnabled(OSRXInstaller.isUefiSystem());
		chckbxEfiPart.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				efiCombo.setVisible(chckbxEfiPart.isSelected());
			}
		});
		chckbxEfiPart.setToolTipText(OSRXInstaller.isUefiSystem() ? "An EFI partition (FAT32/VFAT) is used by UEFI systems to boot. [Required for PCIe/NVMe booting!]" : "This machine is not running in UEFI mode, as such you cannot use EFI!");
		chckbxEfiPart.setOpaque(false);
		chckbxEfiPart.setHorizontalAlignment(SwingConstants.LEFT);
		chckbxEfiPart.setForeground(new Color(233, 233, 233));
		chckbxEfiPart.setFocusable(false);
		chckbxEfiPart.setBounds(8, 42, 128, 17);
		centrePanel.add(chckbxEfiPart);
		efiCombo.setToolTipText(chckbxEfiPart.getToolTipText());
		
		JButton btnOpenGparted = new JButton("Open GParted");
		btnOpenGparted.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				setVisible(false);

		        OSRXInstaller.runCommandAndWait(List.of("sudo", "gparted")); //wait for gparted to close
		        
		        //reload partition lists
		        String[] EXT4Parts = new String[OSRXPartitionManager.getPartitionsByFormat("ext4").length];
				String[] SWAPParts = new String[OSRXPartitionManager.getPartitionsByFormat("swap").length];
				String[] FAT32Parts = new String[OSRXPartitionManager.getPartitionsByFormat("vfat").length];
				for(int i=0; i<OSRXPartitionManager.getPartitionsByFormat("ext4").length; i++) {EXT4Parts[i] = OSRXPartitionManager.getPartitionsByFormat("ext4")[i].getPath();}
				for(int i=0; i<OSRXPartitionManager.getPartitionsByFormat("swap").length; i++) {SWAPParts[i] = OSRXPartitionManager.getPartitionsByFormat("swap")[i].getPath();}
				for(int i=0; i<OSRXPartitionManager.getPartitionsByFormat("vfat").length; i++) {FAT32Parts[i] = OSRXPartitionManager.getPartitionsByFormat("fat")[i].getPath();}
				ext4Combo.setModel(new DefaultComboBoxModel<>(EXT4Parts));
				efiCombo.setModel(new DefaultComboBoxModel<>(FAT32Parts));
				swapCombo.setModel(new DefaultComboBoxModel<>(SWAPParts));
				setVisible(true);
			}
		});
		btnOpenGparted.setFont(new Font("Dialog", Font.PLAIN, 9));
		btnOpenGparted.setForeground(new Color(233, 233, 233));
		btnOpenGparted.setFocusable(false);
		btnOpenGparted.setBorder(new LineBorder(new Color(0, 0, 0)));
		btnOpenGparted.setBackground(new Color(14, 58, 110));
		btnOpenGparted.setBounds(331, 101, 105, 17);
		centrePanel.add(btnOpenGparted);
		
		JProgressBar progressBar = new JProgressBar();
		progressBar.setVisible(false);
		progressBar.setForeground(DiskSetup.highlight);
		progressBar.setBounds(10, 208, 426, 14);
		OSRXInstaller.setProgressBar(progressBar);
		centrePanel.add(progressBar);
		
		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setVisible(false);
		scrollPane.setBounds(10, 12, 426, 191);
		centrePanel.add(scrollPane);
		
		JTextArea termArea = new JTextArea();
		termArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
		termArea.setBackground(Color.black);
		termArea.setForeground(Color.white);
		scrollPane.setViewportView(termArea);
		
		//TermDisplay.redirectTo(termArea);
		
		
		btnInstall.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(btnInstall.getText() == "Install")
				{
					EXT4 = (ext4Combo.getSelectedItem()+"" != null) ? ext4Combo.getSelectedItem()+"" : null;
					SWAP = (swapCombo.isEnabled() && swapCombo.getSelectedItem()+"" != null) ? swapCombo.getSelectedItem()+"" : null;
					EFI = (efiCombo.isEnabled() && efiCombo.getSelectedItem()+"" != null) ? efiCombo.getSelectedItem()+"" : null;
					
					if(EXT4 == null || (OSRXInstaller.isUefiSystem() && EFI == null))
					{
						if(EXT4 == null)
							JOptionPane.showMessageDialog(null, "You must create and/or select an EXT4 partition to install OS/RX to!");
						if(EFI == null && OSRXInstaller.isUefiSystem())
							JOptionPane.showMessageDialog(null, "Your PC is using UEFI, as such you need to select/create an EFI FAT32 partition!");
					} else {
						termArea.setVisible(true);
						scrollPane.setVisible(true);
						setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
						btnInstall.setEnabled(false);
						lblEXT4Part.setVisible(false);
						btnEasySetup.setEnabled(false);
						btnEasySetup.setVisible(false);
						btnOpenGparted.setEnabled(false);
						btnOpenGparted.setVisible(false);
						chckbxEfiPart.setEnabled(false);
						chckbxEfiPart.setVisible(false);
						chckbxSwapPart.setEnabled(false);
						chckbxSwapPart.setVisible(false);
						progressBar.setVisible(true);
						swapCombo.setEnabled(false);
						swapCombo.setVisible(false);
						efiCombo.setEnabled(false);
						efiCombo.setVisible(false);
						ext4Combo.setEnabled(false);
						ext4Combo.setVisible(false);
						threadInstall.execute();
					}
				} else if(btnInstall.getText() == "Finish") {
					dispose();
					OSRXInstaller.runCommand(List.of("sudo", "reboot"));
				}
			}
		});
	}
}
