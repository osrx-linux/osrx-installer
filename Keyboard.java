package osrxinstall;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Toolkit;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.JTextPane;
import javax.swing.SpinnerModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;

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
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;

import javax.swing.JRadioButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JSpinner;
import javax.swing.SwingConstants;
import javax.swing.JTextField;
import javax.swing.JButton;

public class Keyboard extends JDialog {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static Font Title = new Font("Dialog", Font.BOLD, 28);
	private static JComboBox comboKeyboards;
	public static boolean hasBeenConfigured = false;
	
	
	private final ButtonGroup timeBtnGroup = new ButtonGroup();
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					Keyboard frame = new Keyboard();
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
					frame.setLocation((int)(screenSize.getWidth()/2)-frame.getWidth()/2, (int)(screenSize.getHeight()/2)-frame.getHeight()/2);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public Keyboard() {
		setModal(true);
		setIconImage(Toolkit.getDefaultToolkit().getImage(Keyboard.class.getResource("/osrxinstall/time.png")));
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				/*if(OSRXYesNo.display("Close Setup","Are you sure you want to exit the setup?", getX(), getY(), 300,100)) {
					setVisible(false);
					OSRXMessage.display("OS/RX Setup","The OS/RX installer will open at the next reboot.", getX(), getY(), OSRXMessage.INFO);
					System.exit(0);
				}*/
			}
		});
		setAlwaysOnTop(true);
		setResizable(false);
		setTitle("Time & Date");
		setBackground(BG);
		setForeground(FG);
		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		setBounds(100, 100, 450, 159);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setBackground(getBackground());
		contentPane.setForeground(getForeground());
		setContentPane(contentPane);
		contentPane.setLayout(null);

		comboKeyboards = new JComboBox(new DefaultComboBoxModel<>(OSRXKeyboardManager.getAvailableLayouts()));
		for(int i=0; i<comboKeyboards.getModel().getSize(); i++)
		{
			if(((comboKeyboards.getModel().getElementAt(i).toString()).contains("English (UK)")))
			{
				comboKeyboards.setSelectedIndex(i);
				break;
			}
		}
		
		comboKeyboards.setFocusable(false);
		comboKeyboards.setBounds(12, 91, 342, 26);
		contentPane.add(comboKeyboards);
		
		JButton btnOk = new JButton("OK");
		btnOk.setBackground(highlight.darker().darker());
		btnOk.setForeground(FG);
		btnOk.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				OSRXKeyboardManager.setPermanentLayout((String) comboKeyboards.getSelectedItem());
				hasBeenConfigured = true;
				dispose();
			}
		});
		btnOk.setBounds(366, 91, 70, 27);
		contentPane.add(btnOk);
		
		JPanel panel = new JPanel();
		panel.setBorder(new MatteBorder(0, 0, 1, 0, (Color) new Color(0, 0, 0)));
		panel.setBackground(highlight);
		panel.setBounds(0, 0, 448, 51);
		contentPane.add(panel);
		panel.setLayout(null);
		
		JLabel lblTitle = new JLabel(" Keyboard Layout");
		lblTitle.setBounds(0, 0, 346, 51);
		panel.add(lblTitle);
		lblTitle.setBorder(null);
		lblTitle.setBackground(highlight);
		lblTitle.setForeground(getForeground());
		lblTitle.setFont(Title);
		
		JLabel lblPleaseSelectWhat = new JLabel("Please select what keyboard layout you wish to use:");
		lblPleaseSelectWhat.setBounds(12, 63, 424, 17);
		lblPleaseSelectWhat.setForeground(FG);
		contentPane.add(lblPleaseSelectWhat);
	}
}
