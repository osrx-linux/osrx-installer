package osrxinstall;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Toolkit;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.JTextPane;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.border.BevelBorder;
import javax.swing.JTextArea;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Start extends JFrame {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static Font Title = new Font("Dialog", Font.BOLD, 28);
	private static ConfigUser step2 = new ConfigUser();
	
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					System.out.println("Is connected at all? " + OSRXNetworks.isConnected());
					Start frame = new Start();
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
					frame.setLocation((int)(screenSize.getWidth()/2)-frame.getWidth()/2, (int)(screenSize.getHeight()/2)-frame.getHeight()/2);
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
	public Start() {
		setIconImage(Toolkit.getDefaultToolkit().getImage(Start.class.getResource("/osrxinstall/pkginstall.png")));
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				setVisible(false);
				OSRXMessage.display("OS/RX Setup","The OS/RX installer will open at the next reboot.", getX(), getY(), 400,100);
				System.exit(0);
			}
		});
		setAlwaysOnTop(true);
		setResizable(false);
		setTitle(OSRXBranding.SystemName + " Setup");
		setBackground(BG);
		setForeground(FG);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setBackground(getBackground());
		contentPane.setForeground(getForeground());
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel sidePanel = new JPanel();
		sidePanel.setBorder(new MatteBorder(0, 0, 0, 1, (Color) new Color(0, 0, 0)));
		sidePanel.setBackground(BG2);
		sidePanel.setBounds(0, 0, 130, 272);
		contentPane.add(sidePanel);
		sidePanel.setLayout(null);
		
		JLabel label = new JLabel("");
		label.setBorder(new MatteBorder(0, 0, 0, 1, (Color) new Color(0, 0, 0)));
		label.setIcon(new ImageIcon(Start.class.getResource("/osrxinstall/banner_stars.png")));
		label.setBounds(0, 0, 130, 272);
		sidePanel.add(label);
		
		JLabel lblTitle = new JLabel("Welcome to OS/RX");
		lblTitle.setForeground(getForeground());
		lblTitle.setFont(Title);
		lblTitle.setBounds(148, 12, 288, 39);
		contentPane.add(lblTitle);
		
		JTextPane txtpnDescription = new JTextPane();
		txtpnDescription.setText("Welcome to the " + OSRXBranding.SystemName + " " + OSRXBranding.Version +" Installation Wizard. Please select what you wish to do:");
		txtpnDescription.setEditable(false);
		txtpnDescription.setOpaque(false);
		txtpnDescription.setForeground(FG);
		txtpnDescription.setBounds(145, 52, 291, 53);
		contentPane.add(txtpnDescription);
		
		JPanel btnInstall = new PanelBtn();
		btnInstall.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				step2.setLocation(getLocation());
				step2.setVisible(true);
			}
		});
		btnInstall.setBounds(142, 117, 294, 53);
		contentPane.add(btnInstall);
		btnInstall.setLayout(null);
		
		JImij lblHDD = new JImij();
		lblHDD.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().getImage(Start.class.getResource("/osrxinstall/partitions.png"))));
		lblHDD.setBounds(3, 3, 48, 48);
		btnInstall.add(lblHDD);
		
		JLabel lblInstall = new JLabel("Install OS/RX to your computer");
		lblInstall.setForeground(FG);
		lblInstall.setBounds(58, 3, 224, 17);
		btnInstall.add(lblInstall);
		
		JLabel lblDesc = new JLabel("Set up and copy OS/RX to your PC.");
		lblDesc.setForeground(FG);
		lblDesc.setFont(new Font("Dialog", Font.PLAIN, 11));
		lblDesc.setBounds(58, 24, 224, 17);
		btnInstall.add(lblDesc);
		
		PanelBtn btnLive = new PanelBtn();
		btnLive.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				OSRXMessage.display("OS/RX Setup","The OS/RX installer will open at the next reboot.", getX(), getY(), 400,100);
				System.exit(0);
			}
		});
		btnLive.setLayout(null);
		btnLive.setBounds(142, 182, 294, 53);
		contentPane.add(btnLive);
		
		JImij lblDesktop = new JImij();
		lblDesktop.setBounds(3, 3, 48, 48);
		lblDesktop.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().getImage(Start.class.getResource("/osrxinstall/desktop.png"))));
		btnLive.add(lblDesktop);
		
		JLabel lblExplore = new JLabel("Explore the OS/RX Live Environment");
		lblExplore.setForeground(new Color(233, 233, 233));
		lblExplore.setBounds(58, 3, 224, 17);
		btnLive.add(lblExplore);
		
		JLabel lblYouCanUse = new JLabel("Use OS/RX without installing it to your PC.");
		lblYouCanUse.setForeground(new Color(233, 233, 233));
		lblYouCanUse.setFont(new Font("Dialog", Font.PLAIN, 11));
		lblYouCanUse.setBounds(58, 24, 224, 17);
		btnLive.add(lblYouCanUse);
	}
}
