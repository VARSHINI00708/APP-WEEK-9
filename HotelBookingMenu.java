import javax.swing.*;
import java.sql.*;

public class HotelBookingMenu extends JFrame {
    Connection con;

    public HotelBookingMenu() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/HotelDB",
                "root",
                "varsh787"   
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB not connected");
        }

        setTitle("Hotel Booking App");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JMenuBar mb = new JMenuBar();
        JMenu menu = new JMenu("Booking Menu");
        JMenuItem insert = new JMenuItem("Insert Bookings");
        JMenuItem update = new JMenuItem("Update Bookings");
        JMenuItem display = new JMenuItem("Display Bookings");
        JMenuItem exit = new JMenuItem("Exit");

        menu.add(insert);
        menu.add(update);
        menu.add(display);
        menu.add(exit);
        mb.add(menu);
        setJMenuBar(mb);

        insert.addActionListener(e -> insertRow());
        update.addActionListener(e -> updateRow());
        display.addActionListener(e -> displayRows());
        exit.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    void insertRow() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Booking ID:"));
            String name = JOptionPane.showInputDialog("Guest Name:");
            int room = Integer.parseInt(JOptionPane.showInputDialog("Room No:"));
            String in = JOptionPane.showInputDialog("Check-In (YYYY-MM-DD):");
            String out = JOptionPane.showInputDialog("Check-Out (YYYY-MM-DD):");

            PreparedStatement ps = con.prepareStatement("insert into HotelBookings values(?,?,?,?,?)");
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setInt(3, room);
            ps.setDate(4, Date.valueOf(in));
            ps.setDate(5, Date.valueOf(out));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Row Inserted");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void updateRow() {
        try {
            int id = Integer.parseInt(JOptionPane.showInputDialog("Booking ID to update:"));
            String newOut = JOptionPane.showInputDialog("New Check-Out (YYYY-MM-DD):");

            PreparedStatement ps = con.prepareStatement("update HotelBookings set check_out=? where booking_id=?");
            ps.setDate(1, Date.valueOf(newOut));
            ps.setInt(2, id);
            int r = ps.executeUpdate();

            if (r > 0) JOptionPane.showMessageDialog(this, "Row Updated");
            else JOptionPane.showMessageDialog(this, "ID Not Found");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void displayRows() {
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("select * from HotelBookings");

            StringBuilder sb = new StringBuilder();
            while (rs.next()) {
                sb.append(rs.getInt(1)).append(" | ")
                  .append(rs.getString(2)).append(" | ")
                  .append(rs.getInt(3)).append(" | ")
                  .append(rs.getDate(4)).append(" | ")
                  .append(rs.getDate(5)).append("\n");
            }
            JTextArea ta = new JTextArea(sb.toString());
            JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Bookings", JOptionPane.PLAIN_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new HotelBookingMenu();
    }
}
