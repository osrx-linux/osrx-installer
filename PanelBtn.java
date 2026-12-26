package osrxinstall;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;
import javax.swing.border.BevelBorder;

public class PanelBtn extends JPanel {
	public static Color back = ConfigUser.BG2;
	public static Color back_hover = back.darker();
	public static Color back_press = ConfigUser.highlight.brighter();
	public PanelBtn()
	{
		setBorder(new BevelBorder(BevelBorder.RAISED, null, null, null, null));
		setBackground(back);
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				if(isEnabled())
					setBackground(back_hover);
			}
			
			@Override
			public void mouseExited(MouseEvent e) {
				if(isEnabled())
					setBackground(back);
			}
			
			@Override
			public void mousePressed(MouseEvent e) {
				if(isEnabled()) {
					setBackground(back_press);
					setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
				}
			}
			
			@Override
			public void mouseReleased(MouseEvent e) {
				if(isEnabled()) {
					setBackground(back_hover);
					setBorder(new BevelBorder(BevelBorder.RAISED, null, null, null, null));
				}
			}
		});
	}
	
	public void setEnabled(boolean enabled)
	{
		super.setEnabled(enabled);
		if(enabled)
			setBorder(new BevelBorder(BevelBorder.RAISED, null, null, null, null));
		else
			setBorder(new BevelBorder(BevelBorder.LOWERED, null, null, null, null));
	}
}
