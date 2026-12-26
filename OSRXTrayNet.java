package osrxinstall;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URL;
import java.util.Vector;

import javax.swing.ImageIcon;
import javax.swing.JFrame;

public class OSRXTrayNet {

    public static void main(String[] args) {
    	//lock & tray support check
        if (!SystemTray.isSupported()) {
            System.err.println("No tray support found, exiting.");
            return;
        }
        if(!NetManager.lock()) {
        	System.err.println("Unable to use lock file, maybe another instance is running?");
        	return;
        }

        //system tray stuff
        final SystemTray tray = SystemTray.getSystemTray();
        URL imageURL = OSRXTrayNet.class.getResource("/icon.png");
        Image image = null;
        try {
        	image = new ImageIcon(OSRXTrayNet.class.getResource("/osrxnotes/notes16.png")).getImage();
        } catch (Exception noIcon) {
        	image = new java.awt.image.BufferedImage(16, 16, java.awt.image.BufferedImage.TYPE_INT_ARGB); //just make a square as a backup
        }

        //menu for the tray
        PopupMenu popup = new PopupMenu();
        MenuItem aboutItem = new MenuItem("About");
        MenuItem newNoteItem = new MenuItem("New Note");
        MenuItem exitItem = new MenuItem("Exit");

        newNoteItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
            }
        });
        
        aboutItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
            }
        });
        
        exitItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                
            }
        });
        popup.add(newNoteItem);
        popup.add(aboutItem);
        popup.addSeparator();
        popup.add(exitItem);

        TrayIcon trayIcon = new TrayIcon(image, "OS/RX Network Manager", popup);

        trayIcon.setImageAutoSize(true);

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            System.err.println("TrayIcon could not be added: " + e.getMessage());
        }
        
        
    }
}
