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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.border.BevelBorder;
import javax.swing.JTextArea;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.JButton;
import java.awt.Cursor;

public class ConfigUser extends JFrame {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static Font Title = new Font("Dialog", Font.BOLD, 28);
	private static JButton btnNext;
	private static Color todo = new Color(255,180,180), done = new Color(180,255,180);
	private static InstallTypeSelector step3 = new InstallTypeSelector();
	private static NetworkManager step2b = new NetworkManager();
	//user data
	private static String username = "demo";
	private static Userinfo userManager = new Userinfo();
	private static TimeDate timeZoneManager = new TimeDate();
	private static Keyboard keyboardManager = new Keyboard();
	private static boolean blinker = true;
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					ConfigUser frame = new ConfigUser();
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
					frame.setLocation((int)(screenSize.getWidth()/2)-frame.getWidth()/2, (int)(screenSize.getHeight()/2)-frame.getHeight()/2);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	Timer btnBlinking = new Timer(500, new ActionListener() {

		@Override
		public void actionPerformed(ActionEvent e) {
			if(btnNext.isEnabled()) {
				btnNext.setBackground((blinker) ? highlight.darker().darker() : Color.green.darker().darker());
				blinker = !blinker;
			}
		}
		
	});
	
	public ConfigUser() {
		setIconImage(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/user.png")));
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
		setTitle("OS/RX Setup");
		setBackground(BG);
		setForeground(FG);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setBounds(100, 100, 573, 300);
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
		label.setIcon(new ImageIcon(ConfigUser.class.getResource("/osrxinstall/banner_stars.png")));
		label.setBounds(0, 0, 130, 272);
		sidePanel.add(label);
		
		JLabel lblTitle = new JLabel("User Setup");
		lblTitle.setForeground(getForeground());
		lblTitle.setFont(Title);
		lblTitle.setBounds(148, 12, 408, 39);
		contentPane.add(lblTitle);
		
		JTextPane txtpnDescription = new JTextPane();
		txtpnDescription.setText("Please select your keyboard, set your time zone and fill out your desired username to continue. The \"Next\" button will enable automatically.");
		txtpnDescription.setEditable(false);
		txtpnDescription.setOpaque(false);
		txtpnDescription.setForeground(FG);
		txtpnDescription.setBounds(145, 52, 411, 39);
		contentPane.add(txtpnDescription);
		
		JPanel btnKeyboard = new PanelBtn();
		btnKeyboard.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnKeyboard.setBounds(142, 103, 130, 113);
		contentPane.add(btnKeyboard);
		btnKeyboard.setLayout(null);
		
		JImij keybIcon = new JImij();
		keybIcon.setHorizontalAlignment(SwingConstants.CENTER);
		keybIcon.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/fullkeyboard.png"))));
		keybIcon.setBounds(13, 10, 105, 56);
		btnKeyboard.add(keybIcon);
		
		JLabel lblKeyb = new JLabel("Keyboard Layout");
		lblKeyb.setHorizontalAlignment(SwingConstants.CENTER);
		lblKeyb.setForeground(FG);
		lblKeyb.setBounds(13, 70, 105, 17);
		btnKeyboard.add(lblKeyb);
		
		JLabel keybConf = new JLabel("Not configured!");
		keybConf.setHorizontalAlignment(SwingConstants.CENTER);
		keybConf.setForeground(todo);
		keybConf.setFont(new Font("Dialog", Font.PLAIN, 11));
		keybConf.setBounds(13, 88, 105, 17);
		btnKeyboard.add(keybConf);
		
		
		
		PanelBtn btnTimezone = new PanelBtn();
		btnTimezone.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnTimezone.setLayout(null);
		btnTimezone.setBounds(284, 103, 130, 113);
		contentPane.add(btnTimezone);
		
		JImij zoneIcon = new JImij();
		zoneIcon.setHorizontalAlignment(SwingConstants.CENTER);
		zoneIcon.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/globe.png"))));
		zoneIcon.setBounds(13, 10, 105, 56);
		btnTimezone.add(zoneIcon);
		
		JLabel lblZone = new JLabel("Time Zone");
		lblZone.setHorizontalAlignment(SwingConstants.CENTER);
		lblZone.setForeground(new Color(233, 233, 233));
		lblZone.setBounds(13, 70, 105, 17);
		btnTimezone.add(lblZone);
		
		JLabel zoneConf = new JLabel("Not configured!");
		zoneConf.setHorizontalAlignment(SwingConstants.CENTER);
		zoneConf.setForeground(new Color(255, 180, 180));
		zoneConf.setFont(new Font("Dialog", Font.PLAIN, 11));
		zoneConf.setBounds(13, 88, 105, 17);
		btnTimezone.add(zoneConf);
		
		
		
		PanelBtn btnUserinfo = new PanelBtn();
		btnUserinfo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		
		btnUserinfo.setLayout(null);
		btnUserinfo.setBounds(426, 103, 130, 113);
		contentPane.add(btnUserinfo);
		
		JImij userIcon = new JImij();
		userIcon.setHorizontalAlignment(SwingConstants.CENTER);
		userIcon.setBounds(13, 10, 105, 56);
		userIcon.setIcon(new ImageIcon(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/login.png"))));
		btnUserinfo.add(userIcon);
		
		JLabel lblUser = new JLabel("Username");
		lblUser.setHorizontalAlignment(SwingConstants.CENTER);
		lblUser.setForeground(new Color(233, 233, 233));
		lblUser.setBounds(13, 70, 105, 17);
		btnUserinfo.add(lblUser);
		
		JLabel userConf = new JLabel("Not configured!");
		userConf.setHorizontalAlignment(SwingConstants.CENTER);
		userConf.setForeground(new Color(255, 180, 180));
		userConf.setFont(new Font("Dialog", Font.PLAIN, 11));
		userConf.setBounds(13, 88, 105, 17);
		btnUserinfo.add(userConf);
		
		
		
		btnNext = new JButton("Next");
		btnNext.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				btnBlinking.stop();
				setVisible(false);
				if(OSRXNetworks.isConnected()) {
					step3.setLocation(getLocation());
					step3.username = username;
					step3.setVisible(true);
				} else {
					step2b.setLocation(getLocation());
					step2b.username = username;
					step2b.setVisible(true);
				}
			}
		});
		btnNext.setBackground(highlight.DARK_GRAY);
		btnNext.setForeground(FG);
		btnNext.setEnabled(false);
		btnNext.setFocusable(false);
		btnNext.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnNext.setBounds(454, 233, 105, 27);
		contentPane.add(btnNext);
		
		btnUserinfo.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				userManager.setLocation(getLocation());
				userManager.setVisible(true);
				if(userManager.hasBeenConfigured)
				{
					username = userManager.configuredUsername;
					userConf.setForeground(done);
					userConf.setText("Configured!");
				}
				if((userConf.getForeground() == zoneConf.getForeground()) && (zoneConf.getForeground() == keybConf.getForeground()) && keybConf.getForeground() == done) {btnNext.setEnabled(true); btnNext.setBackground(Color.green.darker().darker());}
				setVisible(true);
			}
		});
		
		btnTimezone.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				timeZoneManager.setLocation(getLocation());
				timeZoneManager.setVisible(true);
				
				if(timeZoneManager.hasBeenConfigured) {
					zoneConf.setForeground(done);
					zoneConf.setText("Configured!");
				}
				setVisible(true);
			}
		});
		
		btnKeyboard.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				keyboardManager.setLocation(getLocation());
				keyboardManager.setVisible(true);
				if(keyboardManager.hasBeenConfigured) {
					keybConf.setForeground(done);
					keybConf.setText("Configured!");
				}
				setVisible(true);
			}
		});
		
		btnBlinking.start();
	}
}
