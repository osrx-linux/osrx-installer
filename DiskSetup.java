package osrxinstall;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Toolkit;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JTextPane;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.JSeparator;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.border.LineBorder;
import javax.swing.JProgressBar;
import java.awt.event.ActionListener;
import java.util.List;
import java.awt.event.ActionEvent;

public class DiskSetup extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static String destination;
	static DiskSetup frame;
	static OSRXInstaller installer;
	static SetupAdvancedWindow advancedWindow = new SetupAdvancedWindow();
	public static String username = "demo";
	public static Finish step4 = new Finish();
	private static SetupAdvancedWindow advanced = new SetupAdvancedWindow();
	//Branding stuff
	static String OSName = OSRXBranding.SystemName;
	static String OSVersion = OSRXBranding.Version;
	
	//Swing components
	static JButton btnNext;
	static JTextPane txtpnDesc;
	static JLabel lblTitle;
	static JComboBox diskSelector;
	
	//functions inherited from V1
	private String DiskStringToPath(String selected)
	{
		boolean found=false;
		for(int i=0; i < OSRXInstaller.getAvailableDisksV4().size(); i++)
        {
        	if(selected.contains(OSRXInstaller.getAvailableDisksV4().get(i).getPath())) {
        		return OSRXInstaller.getAvailableDisksV4().get(i).getPath();
        	}
        }
		return null;
	}
	
	//thread that doesn't stop swing (avoid using normal threads when possible)
		SwingWorker<Void, Void> threadInstall = new SwingWorker<Void, Void>() {
		    @Override
		    protected Void doInBackground() throws Exception {
		    	System.out.println("Starting installer thread...");
		    	String[] args = {DiskStringToPath(diskSelector.getSelectedItem()+""), null, null, "auto", username};
		        OSRXInstaller.main(args);
		        return null;
		    }

		    @Override
		    protected void done() {
		        //runs back on the EDT once the installation finishes
		        try {
		        	
		        	lblTitle.setText("Installer has finished.");
	        		txtpnDesc.setText("");
		        	
		        	step4.setLocation(getLocation());
					step4.setVisible(true);
					
					System.out.println("Step 4 now visible.");
					setVisible(false);
		            try {
		            	get(); //deal with doInBackground() exceptions
		            } catch (Exception f) {}
		        } catch (Exception e) {
		            JOptionPane.showMessageDialog(null, "Installation failed:\n" + e.getCause().getMessage(),  "Error", JOptionPane.ERROR_MESSAGE);
		            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
					lblTitle.setText("Setup failed");
					txtpnDesc.setText("A critical has error occurred and the setup was unable to continue.");
					btnNext.setText("Close");
					btnNext.setEnabled(true);
		        }
		    }
		};
	
	public static void main(String[] args) {
		
		if (!"root".equals(System.getProperty("user.name"))) {
            System.err.println("Error: This application must be run as root (sudo).");
            System.exit(1);
        }
		
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					frame = new DiskSetup();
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
	public DiskSetup() {
		setIconImage(Toolkit.getDefaultToolkit().getImage("/usr/share/pixmaps/.osrx.png"));
		UIManager.put("Button.select", highlight);
		setTitle(OSName + " " + OSVersion + " Setup");
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		setBackground(BG);
		contentPane = new JPanel();
		contentPane.setBackground(getBackground());
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel sidePanel = new JPanel();
		sidePanel.setBorder(new MatteBorder(0, 0, 0, 1, (Color) new Color(0, 0, 0)));
		sidePanel.setBackground(BG2);
		sidePanel.setBounds(0, 0, 130, 272);
		contentPane.add(sidePanel);
		sidePanel.setLayout(null);
		
		JLabel imgLabel = new JLabel("");
		imgLabel.setBorder(new MatteBorder(0, 0, 0, 1, (Color) new Color(0, 0, 0)));
		imgLabel.setIcon(new ImageIcon(DiskSetup.class.getResource("/osrxinstall/banner_stars.png")));
		imgLabel.setBounds(0, 0, 130, 272);
		sidePanel.add(imgLabel);
		
		lblTitle = new JLabel("Install to Disk");
		lblTitle.setFont(new Font("Dialog", Font.BOLD, 24));
		lblTitle.setForeground(FG);
		lblTitle.setBounds(142, 12, 288, 43);
		contentPane.add(lblTitle);
		
		txtpnDesc = new JTextPane();
		txtpnDesc.setEnabled(false);
		txtpnDesc.setEditable(false);
		txtpnDesc.setForeground(FG);
		txtpnDesc.setDisabledTextColor(FG);
		txtpnDesc.setBackground(BG);
		txtpnDesc.setOpaque(true);
		txtpnDesc.setText("To install " + OSName + " " + OSVersion + " onto your computer please select the disk you want to use. The installer will erase the disk and install the system.");
		txtpnDesc.setBounds(140, 55, 288, 57);
		contentPane.add(txtpnDesc);
		
		//Load disks into list
		String[] items = new String[OSRXInstaller.getAvailableDisksV4().size()];
		for(int i=0; i<OSRXInstaller.getAvailableDisksV4().size(); i++)
		{
			items[i] = OSRXInstaller.getAvailableDisksV4().get(i).toString();
		}
		diskSelector = new JComboBox(new DefaultComboBoxModel<>(items));
		diskSelector.setBorder(new LineBorder(new Color(0, 0, 0)));
		diskSelector.setFocusable(false);
		diskSelector.setBackground(BG.brighter());
		diskSelector.setForeground(FG);
		diskSelector.setBounds(142, 124, 288, 26);
		contentPane.add(diskSelector);
		
		JPanel panel = new JPanel();
		panel.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
		panel.setBounds(130, 235, 318, 39);
		panel.setBackground(BG2);
		contentPane.add(panel);
		panel.setLayout(null);
		
		btnNext = new JButton("Install");
		btnNext.setFocusable(false);
		btnNext.setBounds(206, 6, 105, 27);
		panel.add(btnNext);
		btnNext.setBorder(new LineBorder(new Color(0, 0, 0)));
		btnNext.setForeground(FG);
		btnNext.setBackground(highlight.darker().darker());
		
		JButton btnAdvanced = new JButton("Advanced...");
		btnAdvanced.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				advanced.setMaster(frame);
				advanced.username = username;
				setVisible(false);
				advanced.setVisible(true);
			}
		});
		btnAdvanced.setForeground(new Color(233, 233, 233));
		btnAdvanced.setFocusable(false);
		btnAdvanced.setBorder(new LineBorder(new Color(0, 0, 0)));
		btnAdvanced.setBackground(new Color(9, 40, 77));
		btnAdvanced.setBounds(12, 6, 105, 27);
		panel.add(btnAdvanced);
		
		JProgressBar progressBar = new JProgressBar();
		progressBar.setVisible(false);
		progressBar.setBorder(new LineBorder(new Color(122, 138, 153)));
		progressBar.setBounds(142, 210, 288, 14);
		progressBar.setBackground(BG2);
		progressBar.setForeground(highlight);
		progressBar.setFont(new Font("Dialog", Font.PLAIN, 9));
		contentPane.add(progressBar);
		progressBar.setValue(20);
		OSRXInstaller.setProgressBar(progressBar);
		btnNext.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(btnNext.getText().contains("Install")) {
					setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
					lblTitle.setText("Installing " + OSName);
					txtpnDesc.setText("Please wait while the Setup installs " + OSName + " onto your computer...");
					diskSelector.setVisible(false);
					progressBar.setVisible(true);
					btnNext.setEnabled(false);
					btnAdvanced.setVisible(false);
					threadInstall.execute();
				} else if (btnNext.getText().contains("Restart")) {
					
				} else {
					System.exit(1);
				}
			}
		});
	}
}
