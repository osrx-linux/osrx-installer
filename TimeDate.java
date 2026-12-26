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

public class TimeDate extends JDialog {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	static Font Title = new Font("Dialog", Font.BOLD, 28);
	private static JLabel colonHM;
	private static JComboBox comboTimezones;
	private static JPanel clockPanel;
	private static JRadioButton rdbtnAutomaticTime, rdbtnManualTime;
	private static JSpinner minute,hour;
	public static boolean hasBeenConfigured = false;
	
	private void updateTime()
	{
		try {
			if(rdbtnManualTime.isSelected())
			{
				OSRXTimeManager.setDate(txDay.getText(), txMonth.getText(), txYear.getText());
				OSRXTimeManager.setTime((int) hour.getValue(), (int) minute.getValue(), 0);
				//OSRXMessage.display("Success!", "Manual time set correctly!", getX(), getY(), OSRXMessage.OK);
			} else {
				OSRXTimeManager.setTimezone(comboTimezones.getSelectedItem()+"");
				//OSRXMessage.display("Success!", "Time zone set to " + OSRXTimeManager.getTimeZone(), getX(), getY(), OSRXMessage.OK);
			}
		} catch (Exception f) {
			OSRXMessage.display("Failed to set date & time", "An error occurred while trying to set the time. Check if the time and date fields were set correctly (DD/MM/YYYY).", getX(), getY(), OSRXMessage.ERROR);
			f.printStackTrace();
		}
		
		hasBeenConfigured = true;
	}
	
	/* drawClock() grafted from another project */
	private static void drawClock()
	{
		if(hour.isEnabled())
			colonHM.setVisible(!colonHM.isVisible());
		
		if (clockPanel == null) return;
	    Graphics g = clockPanel.getGraphics();
	    if (g == null) return;

	    int width = clockPanel.getWidth();
	    int height = clockPanel.getHeight();
	    int xCenter = width / 2;
	    int yCenter = height / 2;
	    int radius = Math.min(xCenter, yCenter) - 15;

	    g.setColor(BG);
	    g.fillRect(0, 0, width, height);

	    g.setColor(Color.WHITE);
	    g.drawOval(xCenter - radius, yCenter - radius, radius * 2, radius * 2);

	    java.time.LocalTime now = java.time.LocalTime.now();
	    int hour = now.getHour() % 12;
	    int minute = now.getMinute();
	    int second = now.getSecond();

	    double secondAngle = Math.toRadians((second * 6) - 90);
	    double minuteAngle = Math.toRadians((minute * 6) + (second * 0.1) - 90);
	    double hourAngle   = Math.toRadians((hour * 30) + (minute * 0.5) - 90);

	    g.setColor(Color.WHITE);
	    int hourX = xCenter + (int) (radius * 0.5 * Math.cos(hourAngle));
	    int hourY = yCenter + (int) (radius * 0.5 * Math.sin(hourAngle));
	    g.drawLine(xCenter, yCenter, hourX, hourY);
	    g.drawLine(xCenter, yCenter, hourX+1, hourY+1);
	    g.drawLine(xCenter, yCenter, hourX-1, hourY-1);

	    int minuteX = xCenter + (int) (radius * 0.75 * Math.cos(minuteAngle));
	    int minuteY = yCenter + (int) (radius * 0.75 * Math.sin(minuteAngle));
	    g.drawLine(xCenter, yCenter, minuteX, minuteY);

	    g.setColor(Color.RED);
	    int secondX = xCenter + (int) (radius * 0.85 * Math.cos(secondAngle));
	    int secondY = yCenter + (int) (radius * 0.85 * Math.sin(secondAngle));
	    g.drawLine(xCenter, yCenter, secondX, secondY);

	    g.dispose();
	}
	
	private static Timer clock = new Timer(500, new ActionListener() {

		@Override
		public void actionPerformed(ActionEvent e) {
			drawClock();
		}
		
	});
	private final ButtonGroup timeBtnGroup = new ButtonGroup();
	private JTextField txDay;
	private JTextField txMonth;
	private JTextField txYear;
	private JButton btnSync;
	
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					TimeDate frame = new TimeDate();
					Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
					frame.setLocation((int)(screenSize.getWidth()/2)-frame.getWidth()/2, (int)(screenSize.getHeight()/2)-frame.getHeight()/2);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	public TimeDate() {
		setModal(true);
		setIconImage(Toolkit.getDefaultToolkit().getImage(TimeDate.class.getResource("/osrxinstall/time.png")));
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
		setBounds(100, 100, 450, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setBackground(getBackground());
		contentPane.setForeground(getForeground());
		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblTitle = new JLabel(" Time & Date");
		lblTitle.setBounds(0, 0, 448, 51);
		lblTitle.setBorder(new MatteBorder(0, 0, 1, 0, (Color) new Color(0, 0, 0)));
		lblTitle.setOpaque(true);
		lblTitle.setBackground(highlight);
		lblTitle.setForeground(getForeground());
		lblTitle.setFont(Title);
		contentPane.add(lblTitle);
		
		clockPanel = new JPanel();
		clockPanel.setBounds(10, 63, 197, 197);
		clockPanel.setOpaque(false);
		contentPane.add(clockPanel);

		comboTimezones = new JComboBox(new DefaultComboBoxModel<>(OSRXTimeManager.getAvailableTimezones()));
		comboTimezones.setEnabled(false);
		rdbtnAutomaticTime = new JRadioButton("Automatic Timezone");
		rdbtnAutomaticTime.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(rdbtnAutomaticTime.isSelected())
				{
					comboTimezones.setEnabled(true);
					minute.setEnabled(false);
					hour.setEnabled(false);
					txDay.setEnabled(false);
					txMonth.setEnabled(false);
					txYear.setEnabled(false);
				}
			}
		});
		timeBtnGroup.add(rdbtnAutomaticTime);
		rdbtnAutomaticTime.setOpaque(false);
		rdbtnAutomaticTime.setForeground(FG);
		rdbtnAutomaticTime.setFocusable(false);
		rdbtnAutomaticTime.setBounds(215, 59, 225, 25);
		contentPane.add(rdbtnAutomaticTime);
		
		comboTimezones.setFocusable(false);
		comboTimezones.setBounds(225, 92, 134, 26);
		contentPane.add(comboTimezones);
		
		rdbtnManualTime = new JRadioButton("Manual Time & Date");
		rdbtnManualTime.setSelected(true);
		rdbtnManualTime.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if(rdbtnManualTime.isSelected()) {
					comboTimezones.setEnabled(false);
					minute.setEnabled(true);
					hour.setEnabled(true);
					txDay.setEnabled(true);
					txMonth.setEnabled(true);
					txYear.setEnabled(true);
				}
			}
		});
		timeBtnGroup.add(rdbtnManualTime);
		rdbtnManualTime.setOpaque(false);
		rdbtnManualTime.setForeground(new Color(233, 233, 233));
		rdbtnManualTime.setFocusable(false);
		rdbtnManualTime.setBounds(215, 126, 225, 25);
		contentPane.add(rdbtnManualTime);
		
		minute = new JSpinner();
		minute.setValue(LocalTime.now().getMinute());
		minute.setModel(new SpinnerNumberModel(0,0,60,1));
		minute.setBounds(294, 159, 44, 22);
		contentPane.add(minute);
		
		hour = new JSpinner();
		hour.setValue(LocalTime.now().getHour());
		hour.setBounds(225, 159, 44, 22);
		contentPane.add(hour);
		
		colonHM = new JLabel(":");
		colonHM.setHorizontalTextPosition(SwingConstants.CENTER);
		colonHM.setHorizontalAlignment(SwingConstants.CENTER);
		hour.setModel(new SpinnerNumberModel(0,0,60,1));
		colonHM.setBounds(274, 164, 14, 17);
		colonHM.setForeground(FG);
		contentPane.add(colonHM);
		
		txDay = new JTextField(""+LocalDate.now().getDayOfMonth());
		txDay.setToolTipText("Day of the month");
		txDay.setBounds(225, 196, 44, 21);
		contentPane.add(txDay);
		txDay.setColumns(10);
		
		JLabel barDM = new JLabel("/");
		barDM.setHorizontalTextPosition(SwingConstants.CENTER);
		barDM.setHorizontalAlignment(SwingConstants.CENTER);
		barDM.setForeground(new Color(233, 233, 233));
		barDM.setBounds(274, 198, 14, 17);
		contentPane.add(barDM);
		
		txMonth = new JTextField(""+LocalDate.now().getMonthValue());
		txMonth.setColumns(10);
		txMonth.setToolTipText("Month of the year");
		txMonth.setBounds(294, 196, 44, 21);
		contentPane.add(txMonth);
		
		JLabel barDM_1 = new JLabel("/");
		barDM_1.setHorizontalTextPosition(SwingConstants.CENTER);
		barDM_1.setHorizontalAlignment(SwingConstants.CENTER);
		barDM_1.setForeground(new Color(233, 233, 233));
		barDM_1.setBounds(345, 198, 14, 17);
		contentPane.add(barDM_1);
		
		txYear = new JTextField(""+LocalDate.now().getYear());
		txYear.setColumns(10);
		txYear.setBounds(366, 196, 70, 21);
		txYear.setToolTipText("Current year");
		contentPane.add(txYear);
		
		JButton btnOk = new JButton("OK");
		btnOk.setBackground(highlight.darker().darker());
		btnOk.setForeground(FG);
		btnOk.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				updateTime();
				hasBeenConfigured = true;
				dispose();
			}
		});
		btnOk.setBounds(366, 233, 70, 27);
		contentPane.add(btnOk);
		
		btnSync = new JButton("Sync");
		btnSync.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				String outcome = OSRXTimeManager.syncNetTime();
				if(outcome.contains("no eligible servers") || outcome.contains("fail") || outcome == null) {
					OSRXMessage.display("Sync Error", "Unable to sync time using the network.", getX(), getY(), OSRXMessage.WARNING);
				} else {
					OSRXMessage.display("Sync", "Network sync was successful!", getX(), getY(), OSRXMessage.OK);
				}
			}
		});
		btnSync.setForeground(new Color(233, 233, 233));
		btnSync.setBackground(new Color(9, 40, 77));
		btnSync.setBounds(366, 92, 70, 25);
		contentPane.add(btnSync);
		clock.start();
		
		hour.setValue(LocalTime.now().getHour());
		minute.setValue(LocalTime.now().getMinute());
	}
}
