package osrxinstall;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.JList;
import javax.swing.JOptionPane;

import java.awt.Choice;
import java.awt.TextField;
import javax.swing.JPasswordField;
import java.awt.event.ItemListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.border.MatteBorder;

public class NetworkManager extends JFrame {

	private JPanel contentPane;
	static Color BG = new Color(45,45,45);
	static Color BG2 = new Color(56,56,56);
	static Color FG = new Color(233,233,233);
	static Color OSRX = new Color(46,42,100);
	static Color highlight = new Color(21,83,158);
	private static DiskSetup step3 = new DiskSetup();
	public static String username = "demo";
	public static Timer netRefresh = new Timer(15000, new ActionListener() {

		@Override
		public void actionPerformed(ActionEvent e) {
			runLoadNetworksThread();
		}
		
	});
	
	
	private static String[] adapters = OSRXNetworks.getNetworkAdapters();
	private static String[] adapterNames = new String[adapters.length];
	private static String[] networks;
	
	
	private static Choice adapter = new Choice();
	private static JList network;
	private JTextField passwordField;
	
	public static void loadNetworks()
	{
		network.removeAll();
		System.out.println("Loading connections from adapter " + adapters[adapter.getSelectedIndex()]);
		networks = OSRXNetworks.getAvailableConnections(adapters[adapter.getSelectedIndex()]);
		network.setModel(new DefaultComboBoxModel<>(networks));
		
		
		System.out.println("Done checking networks.");
	}
	
	public static Thread loadNetworksThread;
	
	public static void runLoadNetworksThread() {
		loadNetworksThread = new Thread() {
			public void run()
			{
				loadNetworks();
			}
		};
		
		loadNetworksThread.start();
		
	}
	
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			
			
			
			public void run() {
				try {
					
					NetworkManager frame = new NetworkManager();
					frame.setVisible(true);
					runLoadNetworksThread();
					
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public NetworkManager() {
		int EthCount = 1;
		int WCount = 1;
		
		System.out.println("Adapters: " + adapters.length);
		
		//load adapters
		for(int i=0; i < adapters.length; i++)
		{
			if(adapters[i].contains("eth")) {
				adapterNames[i] = "Ethernet " + (EthCount == 1 ? "" : EthCount) + "("+adapters[i]+")";
				EthCount++;
			} else if(adapters[i].contains("wlan")) {
				adapterNames[i] = "Wi-Fi " + (WCount == 1 ? "" : WCount) + "("+ (adapters[i]) + ")";
				WCount++;
			} else {
				adapterNames[i] = adapters[i];
			}
		}
		
		
		System.out.println("Established wireless connection? " + OSRXNetworks.isConnected("wlan0"));
		
		setTitle("Network Selection");
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 450, 330);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setBackground(BG);
		setForeground(FG);
		contentPane.setBackground(BG);
		contentPane.setForeground(FG);

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JLabel lblNetworkConnection = new JLabel(" Network Setup");
		lblNetworkConnection.setBorder(new MatteBorder(0, 0, 1, 0, (Color) new Color(0, 0, 0)));
		lblNetworkConnection.setBackground(highlight);
		lblNetworkConnection.setOpaque(true);
		lblNetworkConnection.setForeground(FG);
		lblNetworkConnection.setFont(new Font("Dialog", Font.BOLD, 24));
		lblNetworkConnection.setBounds(0, 0, 448, 43);
		contentPane.add(lblNetworkConnection);
		
		JTextArea txtrPleaseSelectAn = new JTextArea();
		txtrPleaseSelectAn.setText("Please select a network device and an available network to continue. You can skip this step if you don't require any additional software (server software, etc..)");
		txtrPleaseSelectAn.setEditable(false);
		txtrPleaseSelectAn.setForeground(FG);
		txtrPleaseSelectAn.setOpaque(false);
		txtrPleaseSelectAn.setWrapStyleWord(true);
		txtrPleaseSelectAn.setLineWrap(true);
		txtrPleaseSelectAn.setBounds(10, 51, 424, 52);
		contentPane.add(txtrPleaseSelectAn);
		
		JLabel lblAdapter = new JLabel("Device:");
		lblAdapter.setForeground(FG);
		lblAdapter.setBounds(10, 119, 60, 17);
		contentPane.add(lblAdapter);
		
		adapter.addItemListener(new ItemListener() {
			public void itemStateChanged(ItemEvent e) {
				System.out.println("Network adapter changed...");
				runLoadNetworksThread();
				
			}
		});
		for(int i=0; i < adapters.length; i++)
			adapter.add(adapterNames[i]);
		
		//set wifi as default adapter
		for(int i=0; i < adapters.length; i++) {
			if (adapters[i].contains("wlan"))
			{
				adapter.select(i);
				break;
			}
		}
		
		adapter.setBounds(77, 112, 357, 30);
		contentPane.add(adapter);
		
		JLabel lblNetwork = new JLabel("Network:");
		lblNetwork.setForeground(new Color(233, 233, 233));
		lblNetwork.setBounds(10, 148, 60, 17);
		contentPane.add(lblNetwork);
		//load available networks
		//regenNetLoader();
		//loadNetworksSMT.execute();
		
		JLabel lblPassword = new JLabel("Password:");
		lblPassword.setForeground(new Color(233, 233, 233));
		lblPassword.setBounds(10, 229, 60, 17);
		contentPane.add(lblPassword);
		
		passwordField = new JTextField();
		passwordField.setBounds(77, 227, 357, 21);
		contentPane.add(passwordField);
		
		PanelBtn btnConnect = new PanelBtn();
		btnConnect.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				System.out.println("Connecting to " + (String) network.getSelectedValue() + " using pw " + passwordField.getText());
				if(OSRXNetworks.connectToNetwork(adapters[adapter.getSelectedIndex()], (String) network.getSelectedValue(), passwordField.getText()))
				{
					OSRXMessage.display((String) network.getSelectedValue(), "Connected to " + (String) network.getSelectedValue(), getX(), getY(), OSRXMessage.OK);
					setVisible(false);
					step3.setLocation(getLocation());
					step3.username = username;
					step3.setVisible(true);
				} else {
					OSRXMessage.display((String) network.getSelectedValue(), "Unable to connect to " + (String) network.getSelectedValue(), getX(), getY(), OSRXMessage.NO);
				}
			}
		});
		btnConnect.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnConnect.setBounds(348, 260, 88, 30);
		contentPane.add(btnConnect);
		
		JLabel lblConnect = new JLabel("Connect");
		lblConnect.setForeground(FG);
		btnConnect.add(lblConnect);
		
		PanelBtn btnRescan = new PanelBtn();
		btnRescan.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				System.out.println("checking again...");
				//regenNetLoader();
				loadNetworks();
			}
		});
		btnRescan.setBounds(248, 260, 88, 30);
		contentPane.add(btnRescan);
		
		JLabel lblRescan = new JLabel("Rescan");
		lblRescan.setForeground(new Color(233, 233, 233));
		btnRescan.add(lblRescan);
		
		PanelBtn btnSkip = new PanelBtn();
		btnSkip.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				setVisible(false);
				netRefresh.stop();
				step3.setLocation(getLocation());
				step3.setVisible(true);
			}
		});
		btnSkip.setBounds(10, 260, 88, 30);
		contentPane.add(btnSkip);
		
		JLabel lblSkip = new JLabel("Skip...");
		lblSkip.setForeground(new Color(233, 233, 233));
		btnSkip.add(lblSkip);
		
		network = new JList();
		network.setBounds(77, 148, 357, 68);
		contentPane.add(network);
		
		netRefresh.setRepeats(true);
		netRefresh.start();
	}
}
