import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class MainFrame extends JFrame {
    private final StudentDAO dao = new StudentDAO();
    private final StudentTableModel model = new StudentTableModel();
    private final JTable table = new JTable(model);

    private final JTextField nimField = Theme.field();
    private final JTextField nameField = Theme.field();
    private final JTextField majorField = Theme.field();
    private final JTextField gpaField = Theme.field();
    private final JTextField searchField = Theme.field();

    private final JButton saveButton = new Theme.AppButton("Save", true);
    private final JButton updateButton = new Theme.AppButton("Update", false);
    private final JButton deleteButton = new Theme.AppButton("Delete", false);
    private final JButton clearButton = new Theme.AppButton("Clear", false);
    private final JButton searchButton = new Theme.AppButton("Search / Refresh", true);

    private final Theme.Spinner spinner = new Theme.Spinner();
    private final JLabel statusLabel = Theme.label("Ready", Font.BOLD, 13, Theme.MUTED);

    private final JLabel totalValue = Theme.label("0", Font.BOLD, 28, Theme.TEXT);
    private final JLabel averageValue = Theme.label("0.00", Font.BOLD, 28, Theme.TEXT);
    private final JLabel topValue = Theme.label("0.00", Font.BOLD, 28, Theme.TEXT);

    private boolean busy;

    public MainFrame() {
        super("Student Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1040, 660));

        JPanel root = new JPanel(new BorderLayout(18, 18));
        root.setBackground(Theme.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.WEST);
        root.add(buildTableCard(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        wireEvents();
        setSize(1140, 720);
        setLocationRelativeTo(null);

        runTask("Connecting...", () -> dao.search(""), list -> showData(list, "Connected"));
    }

    private JComponent buildHeader() {
        JLabel title = Theme.label("Student Manager", Font.BOLD, 26, Theme.TEXT);

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(statCard("STUDENTS", totalValue));
        stats.add(statCard("AVERAGE GPA", averageValue));
        stats.add(statCard("TOP GPA", topValue));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JComponent statCard(String caption, JLabel value) {
        JPanel card = new Theme.Card(new BorderLayout());
        card.setPreferredSize(new Dimension(140, 86));
        card.add(Theme.label(caption, Font.BOLD, 11, Theme.MUTED), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildForm() {
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
        fields.setOpaque(false);
        fields.add(Theme.label("Student Form", Font.BOLD, 17, Theme.TEXT));
        addField(fields, "NIM", nimField);
        addField(fields, "Name", nameField);
        addField(fields, "Major", majorField);
        addField(fields, "GPA (0.00 - 4.00)", gpaField);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 10, 10));
        buttons.setOpaque(false);
        buttons.add(saveButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel card = new Theme.Card(new BorderLayout());
        card.setPreferredSize(new Dimension(300, 0));
        card.add(fields, BorderLayout.NORTH);
        card.add(buttons, BorderLayout.SOUTH);
        return card;
    }

    private void addField(JPanel panel, String caption, JTextField field) {
        panel.add(Theme.label(caption, Font.BOLD, 12, Theme.MUTED));
        panel.add(field);
    }

    private JComponent buildTableCard() {
        table.setRowHeight(36);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setBackground(Theme.WHITE);
        table.setForeground(Theme.TEXT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBackground(selected ? Theme.PASTEL_SOFT : Theme.WHITE);
                setForeground(selected ? Theme.ACCENT_TEXT : Theme.TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);

        DefaultTableCellRenderer head = new DefaultTableCellRenderer();
        head.setBackground(Theme.PASTEL_SOFT);
        head.setForeground(Theme.ACCENT_TEXT);
        head.setFont(Theme.font(Font.BOLD, 12));
        head.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        table.getTableHeader().setDefaultRenderer(head);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(Theme.PASTEL_SOFT);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.getViewport().setBackground(Theme.WHITE);

        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        searchBar.add(searchField, BorderLayout.CENTER);
        searchBar.add(searchButton, BorderLayout.EAST);

        JPanel card = new Theme.Card(new BorderLayout(0, 12));
        card.add(searchBar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(spinner);
        bar.add(statusLabel);
        return bar;
    }

    private void wireEvents() {
        saveButton.addActionListener(e -> save());
        updateButton.addActionListener(e -> update());
        deleteButton.addActionListener(e -> delete());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> search());
        searchField.addActionListener(e -> search());

        table.getSelectionModel().addListSelectionListener(e -> {
            Student s = selected();
            if (s != null) {
                nimField.setText(s.nim());
                nameField.setText(s.name());
                majorField.setText(s.major());
                gpaField.setText(String.valueOf(s.gpa()));
            }
            refreshButtons();
        });
        refreshButtons();
    }

    private void save() {
        Student s = readForm(0);
        if (s == null) return;
        String keyword = searchField.getText().trim();
        runTask("Saving...", () -> {
            dao.insert(s);
            return dao.search(keyword);
        }, list -> {
            clearForm();
            showData(list, "Saved: " + s.name());
        });
    }

    private void update() {
        Student current = selected();
        if (current == null) return;
        Student s = readForm(current.id());
        if (s == null) return;
        String keyword = searchField.getText().trim();
        runTask("Updating...", () -> {
            dao.update(s);
            return dao.search(keyword);
        }, list -> {
            clearForm();
            showData(list, "Updated: " + s.name());
        });
    }

    private void delete() {
        Student s = selected();
        if (s == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete " + s.name() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        String keyword = searchField.getText().trim();
        runTask("Deleting...", () -> {
            dao.delete(s);
            return dao.search(keyword);
        }, list -> {
            clearForm();
            showData(list, "Deleted: " + s.name());
        });
    }

    private void search() {
        if (busy) return;
        String keyword = searchField.getText().trim();
        runTask("Loading...", () -> dao.search(keyword), list -> showData(list, "Loaded"));
    }

    private void runTask(String message, DbTask.Job<List<Student>> job,
                         java.util.function.Consumer<List<Student>> onDone) {
        setBusy(true);
        setStatus(message, Theme.ACCENT_TEXT);
        DbTask.run(job, list -> {
            setBusy(false);
            onDone.accept(list);
        }, error -> {
            setBusy(false);
            showError(error);
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        spinner.setSpinning(value);
        refreshButtons();
    }

    private void refreshButtons() {
        boolean hasRow = selected() != null;
        saveButton.setEnabled(!busy);
        updateButton.setEnabled(!busy && hasRow);
        deleteButton.setEnabled(!busy && hasRow);
        clearButton.setEnabled(!busy);
        searchButton.setEnabled(!busy);
        table.setEnabled(!busy);
        for (JTextField f : new JTextField[]{nimField, nameField, majorField, gpaField, searchField}) {
            f.setEditable(!busy);
        }
    }

    private Student selected() {
        int row = table.getSelectedRow();
        return row >= 0 && row < model.getRowCount() ? model.get(row) : null;
    }

    private Student readForm(int id) {
        String nim = nimField.getText().trim();
        String name = nameField.getText().trim();
        String major = majorField.getText().trim();
        if (nim.isEmpty() || name.isEmpty() || major.isEmpty()) {
            setStatus("NIM, Name, and Major are required.", Theme.TEXT);
            return null;
        }
        if (nim.length() > 20 || name.length() > 100 || major.length() > 60) {
            setStatus("Text too long (NIM 20, Name 100, Major 60).", Theme.TEXT);
            return null;
        }
        try {
            double gpa = Double.parseDouble(gpaField.getText().trim().replace(',', '.'));
            if (!(gpa >= 0 && gpa <= 4)) throw new NumberFormatException();
            return new Student(id, nim, name, major, gpa);
        } catch (NumberFormatException e) {
            setStatus("GPA must be a number from 0.00 to 4.00.", Theme.TEXT);
            return null;
        }
    }

    private void clearForm() {
        table.clearSelection();
        nimField.setText("");
        nameField.setText("");
        majorField.setText("");
        gpaField.setText("");
        refreshButtons();
    }

    private void showData(List<Student> list, String message) {
        model.setData(list);
        totalValue.setText(String.valueOf(list.size()));
        averageValue.setText(String.format("%.2f",
                list.stream().mapToDouble(Student::gpa).average().orElse(0)));
        topValue.setText(String.format("%.2f",
                list.stream().mapToDouble(Student::gpa).max().orElse(0)));
        refreshButtons();
        setStatus(message, Theme.ACCENT_TEXT);
    }

    private void showError(Exception e) {
        String message = e instanceof SQLIntegrityConstraintViolationException
                ? "NIM is already registered." : e.getMessage();
        setStatus("Failed: " + message, Theme.TEXT);
        JOptionPane.showMessageDialog(this, "<html><body width='360'>" + escape(message),
                "Database Error", JOptionPane.PLAIN_MESSAGE);
    }

    private static String escape(String s) {
        return String.valueOf(s).replace("&", "&amp;").replace("<", "&lt;");
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText(text);
        statusLabel.setForeground(color);
    }

    private static class StudentTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"    NIM", "   NAME", "   MAJOR", "   GPA"};
        private List<Student> data = new ArrayList<>();

        void setData(List<Student> list) {
            data = list;
            fireTableDataChanged();
        }

        Student get(int row) { return data.get(row); }

        @Override public int getRowCount() { return data.size(); }
        @Override public int getColumnCount() { return COLUMNS.length; }
        @Override public String getColumnName(int col) { return COLUMNS[col]; }

        @Override
        public Object getValueAt(int row, int col) {
            Student s = data.get(row);
            return switch (col) {
                case 0 -> s.nim();
                case 1 -> s.name();
                case 2 -> s.major();
                default -> String.format("%.2f", s.gpa());
            };
        }
    }
}
