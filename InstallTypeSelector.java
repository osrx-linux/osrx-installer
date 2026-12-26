package osrxinstall;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Toolkit;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.border.MatteBorder;
import javax.swing.JTextPane;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class InstallTypeSelector extends JFrame {
	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	private static DiskSetup step3;
	public static String username = "demo";
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					InstallTypeSelector frame = new InstallTypeSelector();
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
	public InstallTypeSelector() {
		setAlwaysOnTop(true);
		setIconImage(Toolkit.getDefaultToolkit().getImage(InstallTypeSelector.class.getResource("/osrxinstall/packages.png")));
		setTitle("OS/RX Installation Type");
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 330);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setBackground(BG);
		setForeground(FG);
		contentPane.setBackground(BG);
		contentPane.setForeground(FG);
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel panel = new JPanel();
		panel.setBackground(highlight);
		panel.setBounds(0, 0, 448, 50);
		contentPane.add(panel);
		panel.setLayout(null);
		
		JLabel lblInstallationType = new JLabel(" Installation Type");
		lblInstallationType.setBorder(new MatteBorder(0, 0, 1, 0, (Color) new Color(0, 0, 0)));
		lblInstallationType.setForeground(FG);
		lblInstallationType.setFont(new Font("Dialog", Font.BOLD, 30));
		lblInstallationType.setBounds(0, 0, 448, 50);
		panel.add(lblInstallationType);
		
		JTextPane txtpnDescription = new JTextPane();
		txtpnDescription.setText("Please select what you wish to do with your computer so that the OS/RX Installer can automatically download and set up the necessary software.");
		txtpnDescription.setOpaque(false);
		txtpnDescription.setForeground(new Color(233, 233, 233));
		txtpnDescription.setEditable(false);
		txtpnDescription.setBounds(10, 55, 426, 40);
		contentPane.add(txtpnDescription);
		
		PanelBtn btnWrk = new PanelBtn();
		btnWrk.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				step3 = new DiskSetup();
				step3.username = username;
				step3.setLocation(getLocation());
				step3.setVisible(true);
			}
		});
		btnWrk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnWrk.setLayout(null);
		btnWrk.setBounds(12, 107, 424, 53);
		contentPane.add(btnWrk);
		
		JImij lblWrkIcon = new JImij();
		lblWrkIcon.setIcon(new ImageIcon(InstallTypeSelector.class.getResource("/osrxinstall/monitor.png")));
		lblWrkIcon.setBounds(3, 3, 48, 48);
		btnWrk.add(lblWrkIcon);
		
		JLabel lblWorkstation = new JLabel("Workstation");
		lblWorkstation.setForeground(new Color(233, 233, 233));
		lblWorkstation.setBounds(58, 3, 224, 24);
		btnWrk.add(lblWorkstation);
		
		JLabel lblDescWrk = new JLabel("Regular tasks - Web browsing, Email, office work, gaming, etc...");
		lblDescWrk.setForeground(new Color(233, 233, 233));
		lblDescWrk.setFont(new Font("Dialog", Font.PLAIN, 11));
		lblDescWrk.setBounds(58, 26, 354, 17);
		btnWrk.add(lblDescWrk);
		
		PanelBtn btnSrv = new PanelBtn();
		btnSrv.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if(btnSrv.isEnabled())
				{
					setVisible(false);
					ServerSetup srvsetup = new ServerSetup();
					srvsetup.username = username;
					srvsetup.setLocation(getLocation());
					srvsetup.setVisible(true);
				}
			}
		});
		btnSrv.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnSrv.setLayout(null);
		btnSrv.setBounds(10, 172, 426, 53);
		btnSrv.setEnabled(OSRXNetworks.isConnected());
		contentPane.add(btnSrv);
		
		JImij lblSrvIcon = new JImij();
		lblSrvIcon.setImage(new ImageIcon(btnSrv.isEnabled() ? InstallTypeSelector.class.getResource("/osrxinstall/server.png") : InstallTypeSelector.class.getResource("/osrxinstall/forbid.png")));
		lblSrvIcon.setBounds(3, 3, 48, 48);
		btnSrv.add(lblSrvIcon);
		
		JLabel lblServer = new JLabel("Server");
		lblServer.setForeground(new Color(233, 233, 233));
		lblServer.setBounds(58, 3, 224, 24);
		btnSrv.add(lblServer);
		
		JLabel lblDescSrv = new JLabel("Server tasks - Webpage hosting, databases, file hosting, etc...");
		lblDescSrv.setForeground(new Color(233, 233, 233));
		lblDescSrv.setFont(new Font("Dialog", Font.PLAIN, 11));
		lblDescSrv.setBounds(58, 26, 354, 17);
		btnSrv.add(lblDescSrv);
		
		PanelBtn btnCustom = new PanelBtn();
		btnCustom.setEnabled(false);
		btnCustom.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnCustom.setLayout(null);
		btnCustom.setBounds(10, 237, 426, 53);
		contentPane.add(btnCustom);
		
		JImij lblWrkIcon_1_1 = new JImij();
		lblWrkIcon_1_1.setImage(new ImageIcon(btnCustom.isEnabled() ? InstallTypeSelector.class.getResource("/osrxinstall/packages.png") : InstallTypeSelector.class.getResource("/osrxinstall/forbid.png")));
		lblWrkIcon_1_1.setBounds(3, 3, 48, 48);
		btnCustom.add(lblWrkIcon_1_1);
		
		JLabel lblCustom = new JLabel("Custom");
		lblCustom.setForeground(new Color(233, 233, 233));
		lblCustom.setBounds(58, 3, 224, 24);
		btnCustom.add(lblCustom);
		
		JLabel lblDescCst = new JLabel("Server-Workstation Hybrid (not available yet)");
		lblDescCst.setForeground(new Color(233, 233, 233));
		lblDescCst.setFont(new Font("Dialog", Font.PLAIN, 11));
		lblDescCst.setBounds(58, 26, 354, 17);
		btnCustom.add(lblDescCst);
	}
}
