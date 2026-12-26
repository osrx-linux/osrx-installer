package osrxinstall;

import javax.swing.*;
import java.awt.*;

//JImij is a class grafted from another project, which is why some of its code doesn't look like it belongs in OSRXInstallerV2

public class JImij extends JLabel {
    private Image originalImage;

    public JImij() {
        super();
    }

    public JImij(ImageIcon icon) {
        super();
        setImage(icon);
    }

    public JImij(Image image) {
        super();
        setImage(image);
    }

    public void setImage(ImageIcon icon) {
        this.originalImage = (icon != null) ? icon.getImage() : null;
        repaint();
    }

    public void setImage(Image image) {
        this.originalImage = image;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (originalImage == null) {
            return;
        }

        Graphics2D g2d = (Graphics2D) g.create();

        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int labelWidth = getWidth();
        int labelHeight = getHeight();

        int imgWidth = originalImage.getWidth(this);
        int imgHeight = originalImage.getHeight(this);

        if (imgWidth <= 0 || imgHeight <= 0) {
            g2d.dispose();
            return;
        }

        double scaleX = (double) labelWidth / imgWidth;
        double scaleY = (double) labelHeight / imgHeight;

        double scale = Math.min(scaleX, scaleY);

        int scaledWidth = (int) (imgWidth * scale);
        int scaledHeight = (int) (imgHeight * scale);

        int x = (labelWidth - scaledWidth) / 2;
        int y = (labelHeight - scaledHeight) / 2;

        g2d.drawImage(originalImage, x, y, scaledWidth, scaledHeight, this);
        g2d.dispose();
    }
}