import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/**
 * Smart City Parking Simulator (Kenyan Edition)
 * * Updated for KES Currency & M-Pesa
 */
public class SmartParkingApp extends JFrame {

    // Configuration
    private static final int TOTAL_SPOTS = 12;
    // UPDATED: Rate is now 50 Shillings per hour
    private static final double RATE_PER_HOUR = 50.00; 

    // Components
    private JPanel parkingGrid;
    private JTextArea logArea;
    private JLabel lblRevenue, lblOccupied;
    private ArrayList<ParkingSpotButton> spots;
    
    // Stats
    private double totalRevenue = 0.0;
    private int occupiedCount = 0;

    // Colors
    private final Color BG_DARK = new Color(30, 34, 45);
    private final Color ACCENT_BLUE = new Color(52, 152, 219);
    private final Color FREE_GREEN = new Color(46, 204, 113);
    private final Color BUSY_RED = new Color(231, 76, 60);

    public SmartParkingApp() {
        // 1. Main Frame Setup
        setTitle("Smart City Parking Hub (Nairobi Branch)");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_DARK);

        // 2. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 25, 35));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel title = new JLabel("NAIROBI PARKING SYSTEMS");
        title.setFont(new Font("Verdana", Font.BOLD, 22));
        title.setForeground(ACCENT_BLUE);
        header.add(title, BorderLayout.WEST);
        
        // Live Clock
        JLabel clockLabel = new JLabel();
        Timer timer = new Timer(1000, e -> clockLabel.setText(new SimpleDateFormat("HH:mm:ss").format(new Date())));
        timer.start();
        clockLabel.setForeground(Color.GRAY);
        clockLabel.setFont(new Font("Consolas", Font.BOLD, 20));
        header.add(clockLabel, BorderLayout.EAST);
        
        add(header, BorderLayout.NORTH);

        // 3. Left Side: Dashboard & Logs
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(320, 0)); // Made slightly wider for KES text
        sidebar.setBackground(BG_DARK);
        sidebar.setBorder(new EmptyBorder(20, 20, 20, 10));

        // Stats Panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        statsPanel.setOpaque(false);
        
        lblOccupied = createStatCard("Occupied Spots", "0 / " + TOTAL_SPOTS);
        lblRevenue = createStatCard("Total Revenue", "KES 0.00");
        
        statsPanel.add(lblOccupied);
        statsPanel.add(lblRevenue);
        sidebar.add(statsPanel, BorderLayout.NORTH);

        // Log/Receipt Area
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(40, 45, 55));
        logArea.setForeground(new Color(0, 255, 150)); 
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        logArea.setText("SYSTEM READY...\nWaiting for vehicle entry...\n--------------------------\n");
        
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(new LineBorder(new Color(60, 65, 75)));
        sidebar.add(scroll, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);

        // 4. Center: The Parking Grid
        parkingGrid = new JPanel(new GridLayout(3, 4, 15, 15)); 
        parkingGrid.setBackground(BG_DARK);
        parkingGrid.setBorder(new EmptyBorder(20, 10, 20, 20));

        spots = new ArrayList<>();
        for (int i = 1; i <= TOTAL_SPOTS; i++) {
            ParkingSpotButton btn = new ParkingSpotButton(i);
            spots.add(btn);
            parkingGrid.add(btn);
        }

        add(parkingGrid, BorderLayout.CENTER);
    }

    // Helper to create styled labels
    private JLabel createStatCard(String title, String value) {
        JLabel lbl = new JLabel("<html><div style='text-align:center;'><p style='font-size:10px; color:#bdc3c7'>" + title + "</p><h2 style='color:white'>" + value + "</h2></div></html>");
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setBorder(new LineBorder(new Color(60, 65, 75), 1, true));
        return lbl;
    }

    // --- Inner Class: The Intelligent Button ---
    private class ParkingSpotButton extends JButton {
        private int spotId;
        private boolean isOccupied;
        private String carPlate;

        public ParkingSpotButton(int id) {
            this.spotId = id;
            this.isOccupied = false;
            
            setText("SPOT " + id + "\n(Free)");
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBackground(FREE_GREEN);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorder(BorderFactory.createBevelBorder(0));

            addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleSpotClick();
                }
            });
        }

        private void handleSpotClick() {
            if (!isOccupied) {
                // PARK A CAR
                String plate = JOptionPane.showInputDialog(SmartParkingApp.this, "Enter Vehicle Plate Number:", "Vehicle Entry", JOptionPane.PLAIN_MESSAGE);
                if (plate != null && !plate.trim().isEmpty()) {
                    occupySpot(plate.toUpperCase());
                }
            } else {
                // UNPARK A CAR
                processPayment();
            }
        }

        private void occupySpot(String plate) {
            this.isOccupied = true;
            this.carPlate = plate;

            // Update GUI
            setBackground(BUSY_RED);
            setText("<html><center>SPOT " + spotId + "<br>" + plate + "</center></html>");
            
            occupiedCount++;
            updateDashboard();
            logAction("ENTRY: Vehicle " + plate + " parked at Spot " + spotId);
        }

        private void processPayment() {
            String hoursStr = JOptionPane.showInputDialog(SmartParkingApp.this, 
                "Vehicle: " + carPlate + "\nSimulate parking duration (hours):", 
                "Exit & Payment", JOptionPane.QUESTION_MESSAGE);

            try {
                double hours = Double.parseDouble(hoursStr);
                // Calculate KES
                double cost = hours * RATE_PER_HOUR;

                // Confirm Payment in KES
                int choice = JOptionPane.showConfirmDialog(SmartParkingApp.this, 
                    String.format("Bill: KES %.2f\nConfirm M-Pesa / Cash Payment?", cost), 
                    "Payment Gateway", JOptionPane.YES_NO_OPTION);

                if (choice == JOptionPane.YES_OPTION) {
                    freeSpot(cost, hours);
                }

            } catch (NumberFormatException | NullPointerException ex) {
                // Cancelled or invalid input
            }
        }

        private void freeSpot(double cost, double hours) {
            logAction(String.format("EXIT: %s paid KES %.2f (%.1f hrs)", carPlate, cost, hours));
            
            this.isOccupied = false;
            this.carPlate = null;
            
            setBackground(FREE_GREEN);
            setText("SPOT " + spotId + "\n(Free)");
            
            occupiedCount--;
            totalRevenue += cost;
            updateDashboard();
            
            JOptionPane.showMessageDialog(SmartParkingApp.this, "Payment Successful! Gate Opening...");
        }
    }

    private void updateDashboard() {
        lblOccupied.setText("<html><div style='text-align:center;'><p style='font-size:10px; color:#bdc3c7'>Occupied Spots</p><h2 style='color:white'>" + occupiedCount + " / " + TOTAL_SPOTS + "</h2></div></html>");
        // Update Revenue Label with KES
        lblRevenue.setText("<html><div style='text-align:center;'><p style='font-size:10px; color:#bdc3c7'>Total Revenue</p><h2 style='color:#2ecc71'>KES " + String.format("%.2f", totalRevenue) + "</h2></div></html>");
    }

    private void logAction(String message) {
        String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
        logArea.append("[" + timestamp + "] " + message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartParkingApp().setVisible(true));
    }
}
