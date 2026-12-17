/*
 * Курсова работа – Основи на програмирането
 * Тема: Автокъща – каталог на автомобили
 * Даниил Азаров, ф.н. 24180012
 */

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class CarsApp extends JFrame {

    static final String TOPIC   = "Автокъща – каталог на автомобили";
    static final String STUDENT = "Даниил Дмитриевич Азаров";
    static final String FN      = "24180012";
    static final String GROUP   = "199 / 1970";

    // връзка с базата
    static final String SERVER   = "localhost:1433";
    static final String DATABASE = "CarDealer";
    static final String USER     = "sa";
    static final String PASSWORD = "Kursova2026!";

    static String url(String db) {
        return "jdbc:sqlserver://" + SERVER + ";DatabaseName=" + db
                + ";encrypt=true;trustServerCertificate=true;user=" + USER + ";password=" + PASSWORD;
    }

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Марка", "Модел", "Година", "Цена (EUR)"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel status = new JLabel(" ");

    public CarsApp() {
        super(TOPIC + "  |  " + STUDENT + ", ф.н. " + FN);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(750, 450);
        setLocationRelativeTo(null);

        // меню
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Автомобили");
        JMenuItem showAll = new JMenuItem("Покажи всички");
        JMenuItem add     = new JMenuItem("Добави");
        JMenuItem edit    = new JMenuItem("Редактирай");
        JMenuItem delete  = new JMenuItem("Изтрий");
        JMenuItem exit    = new JMenuItem("Изход");
        menu.add(showAll); menu.add(add); menu.add(edit); menu.add(delete);
        menu.addSeparator(); menu.add(exit);
        bar.add(menu);
        JMenu help = new JMenu("Помощ");
        JMenuItem about = new JMenuItem("За програмата");
        help.add(about);
        bar.add(help);
        setJMenuBar(bar);

        showAll.addActionListener(e -> loadCars());
        add.addActionListener(e -> addCar());
        edit.addActionListener(e -> editCar());
        delete.addActionListener(e -> deleteCar());
        exit.addActionListener(e -> System.exit(0));
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Курсова работа по „Основи на програмирането“ (УНСС)\n\n"
                + "Тема: " + TOPIC + "\n"
                + "Студент: " + STUDENT + "\n"
                + "Факултетен номер: " + FN + "\n"
                + "Поток / група: " + GROUP + "\n\n"
                + "Java Swing + MS SQL Server (JDBC)\n"
                + "Функции: SELECT, INSERT, UPDATE, DELETE",
                "За програмата", JOptionPane.INFORMATION_MESSAGE));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void loadCars() {
        model.setRowCount(0);
        String sql = "SELECT Id, Brand, Model, Year, Price FROM Cars ORDER BY Id";
        try (Connection con = DriverManager.getConnection(url(DATABASE));
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("Id"), rs.getString("Brand"), rs.getString("Model"),
                        rs.getInt("Year"), rs.getDouble("Price")});
            }
            status.setText("Заредени записи: " + model.getRowCount());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void addCar() {
        Object[] data = carForm("Добавяне на автомобил", "", "", "", "");
        if (data == null) return;
        String sql = "INSERT INTO Cars (Brand, Model, Year, Price) VALUES (?, ?, ?, ?)";
        try (Connection con = DriverManager.getConnection(url(DATABASE));
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, (String) data[0]);
            ps.setString(2, (String) data[1]);
            ps.setInt(3, (Integer) data[2]);
            ps.setDouble(4, (Double) data[3]);
            ps.executeUpdate();
            loadCars();
            status.setText("Автомобилът е добавен.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void editCar() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Първо изберете ред от таблицата."); return; }
        int id = (Integer) model.getValueAt(row, 0);
        Object[] data = carForm("Редактиране на автомобил #" + id,
                model.getValueAt(row, 1).toString(), model.getValueAt(row, 2).toString(),
                model.getValueAt(row, 3).toString(), model.getValueAt(row, 4).toString());
        if (data == null) return;
        String sql = "UPDATE Cars SET Brand = ?, Model = ?, Year = ?, Price = ? WHERE Id = ?";
        try (Connection con = DriverManager.getConnection(url(DATABASE));
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, (String) data[0]);
            ps.setString(2, (String) data[1]);
            ps.setInt(3, (Integer) data[2]);
            ps.setDouble(4, (Double) data[3]);
            ps.setInt(5, id);
            ps.executeUpdate();
            loadCars();
            status.setText("Автомобил #" + id + " е редактиран.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private void deleteCar() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Първо изберете ред от таблицата."); return; }
        int id = (Integer) model.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Да изтрия ли автомобил #" + id + "?",
                "Потвърждение", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM Cars WHERE Id = ?";
        try (Connection con = DriverManager.getConnection(url(DATABASE));
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
            loadCars();
            status.setText("Автомобил #" + id + " е изтрит.");
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // форма за въвеждане на данни за автомобил
    private Object[] carForm(String title, String b, String m, String y, String p) {
        JTextField brand = new JTextField(b, 15), modelF = new JTextField(m, 15),
                   year = new JTextField(y, 15), price = new JTextField(p, 15);
        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.add(new JLabel("Марка:"));      panel.add(brand);
        panel.add(new JLabel("Модел:"));      panel.add(modelF);
        panel.add(new JLabel("Година:"));     panel.add(year);
        panel.add(new JLabel("Цена (EUR):")); panel.add(price);
        int res = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return null;
        try {
            if (brand.getText().trim().isEmpty() || modelF.getText().trim().isEmpty())
                throw new IllegalArgumentException("Марката и моделът са задължителни.");
            return new Object[]{brand.getText().trim(), modelF.getText().trim(),
                    Integer.parseInt(year.getText().trim()),
                    Double.parseDouble(price.getText().trim().replace(',', '.'))};
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Годината и цената трябва да са числа.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
        return null;
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, "Грешка при работа с базата:\n" + ex.getMessage(),
                "Грешка", JOptionPane.ERROR_MESSAGE);
    }

    // създава базата и таблицата, ако не съществуват
    static void setupDatabase() throws SQLException {
        try (Connection con = DriverManager.getConnection(url("master"));
             Statement st = con.createStatement()) {
            st.executeUpdate("IF DB_ID('" + DATABASE + "') IS NULL CREATE DATABASE " + DATABASE);
        }
        try (Connection con = DriverManager.getConnection(url(DATABASE));
             Statement st = con.createStatement()) {
            st.executeUpdate("IF OBJECT_ID('Cars') IS NULL CREATE TABLE Cars ("
                    + "Id INT IDENTITY(1,1) PRIMARY KEY, Brand NVARCHAR(50) NOT NULL, "
                    + "Model NVARCHAR(50) NOT NULL, Year INT NOT NULL, Price DECIMAL(10,2) NOT NULL)");
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Cars");
            rs.next();
            if (rs.getInt(1) == 0) {
                st.executeUpdate("INSERT INTO Cars (Brand, Model, Year, Price) VALUES "
                        + "(N'BMW', N'320d', 2019, 21500), (N'Toyota', N'Corolla', 2021, 18900), "
                        + "(N'Volkswagen', N'Golf 7', 2017, 12400)");
            }
        }
    }

    public static void main(String[] args) {
        try {
            setupDatabase();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(null,
                    "Няма връзка с базата данни.\n\n" + ex.getMessage(),
                    "Грешка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            CarsApp app = new CarsApp();
            app.setVisible(true);
            app.loadCars();
        });
    }
}
