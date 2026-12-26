package osrxinstall;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JTextArea;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class OSRXYesNo extends JDialog {

	private final JPanel contentPanel = new JPanel();
	static JTextArea textArea = new JTextArea();
	static boolean yesno = false;
	public static boolean display(String title, String args, int x, int y, int w, int h) {
		
		try {
			OSRXYesNo dialog = new OSRXYesNo(x,y,w,h);
			dialog.setTitle(title);
			textArea.setText(args);
			dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
			dialog.setVisible(true);
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return yesno;
	}

	public OSRXYesNo(int x, int y, int w, int h) {
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				yesno = false;
				dispose();
			}
		});
		setBounds(x, y, w, h);
		setModal(true);
		setResizable(false);
		setBackground(ConfigUser.BG);
		getContentPane().setLayout(new BorderLayout());
		contentPanel.setLayout(new FlowLayout());
		contentPanel.setBackground(ConfigUser.BG);
		contentPanel.setBorder(new EmptyBorder(5, 5, 5, 5));
		getContentPane().add(contentPanel, BorderLayout.CENTER);
		{
			textArea.setOpaque(false);
			textArea.setEditable(false);
			textArea.setForeground(ConfigUser.FG);
			contentPanel.add(textArea);
		}
		{
			JPanel buttonPane = new JPanel();
			buttonPane.setBorder(new MatteBorder(1, 0, 0, 0, (Color) new Color(0, 0, 0)));
			buttonPane.setBackground(ConfigUser.BG2);
			buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT));
			getContentPane().add(buttonPane, BorderLayout.SOUTH);
			{
				JButton yesButton = new JButton("Yes");
				yesButton.addActionListener(new ActionListener() {
					public void actionPerformed(ActionEvent e) {
						yesno = true;
						dispose();
					}
				});
				{
					JButton noButton = new JButton("No");
					noButton.addActionListener(new ActionListener() {
						public void actionPerformed(ActionEvent e) {
							yesno = false;
							dispose();
						}
					});
					noButton.setForeground(new Color(233, 233, 233));
					noButton.setBackground(new Color(9, 40, 77));
					noButton.setActionCommand("OK");
					buttonPane.add(noButton);
				}
				yesButton.setBackground(ConfigUser.highlight.darker().darker());
				yesButton.setForeground(ConfigUser.FG);
				yesButton.setActionCommand("OK");
				buttonPane.add(yesButton);
				getRootPane().setDefaultButton(yesButton);
			}
		}
	}

}
