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
import java.util.List;

import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.JButton;
import java.awt.Cursor;

public class Finish extends JFrame {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static Font Title = new Font("Dialog", Font.BOLD, 28);
	private static JLabel lblTitle;
	private static JTextPane txtpnDescription;
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Finish frame = new Finish();
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
					frame.setLocation((int)(screenSize.getWidth()/2)-frame.getWidth()/2, (int)(screenSize.getHeight()/2)-frame.getHeight()/2);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}
	
	public Finish() {
		setIconImage(Toolkit.getDefaultToolkit().getImage(Finish.class.getResource("/osrxinstall/ok.png")));
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				setVisible(false);
				//OSRXMessage.display("OS/RX Setup","The OS/RX installer will open at the next reboot.", getX(), getY(), 400,100);
				System.exit(0);
			}
		});
		setAlwaysOnTop(true);
		setResizable(false);
		setTitle("OS/RX Setup");
		setBackground(BG);
		setForeground(FG);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setBounds(100, 100, 441, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setBackground(getBackground());
		contentPane.setForeground(getForeground());
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		lblTitle = new JLabel("Installation Complete!");
		lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
		lblTitle.setForeground(getForeground());
		lblTitle.setFont(Title);
		lblTitle.setBounds(12, 12, 408, 39);
		contentPane.add(lblTitle);
		
		txtpnDescription = new JTextPane();
		txtpnDescription.setText("The installation was successful. Please remove your installation media (USB, DVD, SD Card, etc) after clicking restart.");
		txtpnDescription.setEditable(false);
		txtpnDescription.setOpaque(false);
		txtpnDescription.setForeground(FG);
		txtpnDescription.setBounds(12, 53, 415, 39);
		contentPane.add(txtpnDescription);
		
		JImij lblUSB = new JImij();
		lblUSB.setBounds(12, 90, 150, 128);
		lblUSB.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/usb128.png"))));
		contentPane.add(lblUSB);
		
		JImij lblCD = new JImij();
		lblCD.setBounds(277, 108, 150, 100);
		lblCD.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/cd128.png"))));
		contentPane.add(lblCD);
		
		JImij lblSD = new JImij();
		lblSD.setBounds(12, 108, 415, 100);
		lblSD.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(ConfigUser.class.getResource("/osrxinstall/sd128.png"))));
		contentPane.add(lblSD);
		
		JPanel panel = new JPanel();
		panel.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
		panel.setBackground(BG2);
		panel.setBounds(0, 230, 439, 52);
		contentPane.add(panel);
		panel.setLayout(null);
		
		JButton btnReboot = new JButton("Restart");
		btnReboot.setBounds(339, 8, 88, 27);
		panel.add(btnReboot);
		btnReboot.setForeground(FG);
		btnReboot.setBackground(highlight.darker().darker());
		btnReboot.setFocusable(false);
		btnReboot.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				OSRXInstaller.runCommand(List.of("sudo", "reboot"));
				System.exit(0);
			}
		});
		
	}
}
