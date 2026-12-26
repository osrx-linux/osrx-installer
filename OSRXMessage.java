package osrxinstall;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JTextArea;
import javax.swing.JLabel;
import java.awt.Toolkit;

public class OSRXMessage extends JDialog {

	private final JPanel contentPanel = new JPanel();
	static JTextArea textArea = new JTextArea();
	private static int type = 0;
	public static final int INFO=0, WARNING=1, ERROR=2, FORBIDDEN=3, OK=4, NO=5;
	/**
	 * Launch the application.
	 */
	public static void display(String title, String args, int x, int y, int w, int h) {
		try {
			OSRXMessage dialog = new OSRXMessage(x,y,w,h);
			dialog.setTitle(title);
			textArea.setText(args);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void display(String title, String args, int x, int y, int msgType) {
		try {
			type = msgType;
			OSRXMessage dialog = new OSRXMessage(x,y,300,150);
			dialog.setTitle(title);
			textArea.setText(args);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * Create the dialog.
	 */
	public OSRXMessage(int x, int y, int w, int h) {
		setAlwaysOnTop(true);
		if(w < 300) {w = 300;};
		if(h < 150) {h = 150;};
		setBounds(x, y, 300, 150);
		setModal(true);
		setResizable(false);
		setBackground(ConfigUser.BG);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setBackground(ConfigUser.BG);
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		contentPanel.setLayout(null);
		{
			textArea.setWrapStyleWord(true);
			textArea.setLineWrap(true);
			textArea.setBounds(90, 10, 196, 62);
			textArea.setOpaque(false);
			textArea.setEditable(false);
			textArea.setForeground(ConfigUser.FG);
			contentPanel.add(textArea);
		}
		
		JImij image = new JImij();
		if(type == INFO) {image.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(OSRXMessage.class.getResource("/osrxinstall/info.png"))));}
		else if(type == WARNING) {image.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(OSRXMessage.class.getResource("/osrxinstall/warn.png"))));}
		else if(type == ERROR) {image.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(OSRXMessage.class.getResource("/osrxinstall/error.png"))));}
		else if(type == FORBIDDEN) {image.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(OSRXMessage.class.getResource("/osrxinstall/forbid.png"))));}
		else if(type == OK) {image.setImage(new ImageIcon(Toolkit.getDefaultToolkit().getImage(OSRXMessage.class.getResource("/osrxinstall/ok.png"))));}
		
		image.setBounds(12, 10, 60, 62);
		contentPanel.add(image);
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
			buttonPane.setBackground(ConfigUser.BG2);
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton okButton = new JButton("OK");
				okButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						dispose();
					}
				});
				okButton.setBackground(ConfigUser.highlight.darker().darker());
				okButton.setForeground(ConfigUser.FG);
				okButton.setActionCommand("OK");
				buttonPane.add(okButton);
				getRootPane().setDefaultButton(okButton);
			}
		}
	}
}
