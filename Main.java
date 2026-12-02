import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Main extends JFrame {
    private int currentStudentId = -1;
    private String currentStudentName = "";
    private String adminPassword = "your_admin_password";
    private boolean isAdminAuthenticated = false;

    private JLabel statusLabel;
    private JDialog studentDialog;
    private CardLayout studentCardLayout;
    private JPanel studentCardContainer;

    private JDialog adminDialog;
    private CardLayout adminCardLayout;
    private JPanel adminCardContainer;

    private static final String[] BRANCHES = {
        "All", "CSE", "Civil", "Mechanical", "Physics", "Chemistry", "Electrical", "Electronics", "Maths"
    };

    private static final String[] ADD_UPDATE_BRANCHES = {
        "CSE", "Civil", "Mechanical", "Physics", "Chemistry", "Electrical", "Electronics", "Maths"
    };

    public Main() {
        setTitle("Library Management System");
        setSize(1080, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        BackgroundPanel bgPanel = new BackgroundPanel("image/library_bg.jpg");
        bgPanel.setLayout(new BorderLayout());

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(15, 39, 68, 225));
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel titleLbl = new JLabel("LIBRARY MANAGEMENT SYSTEM");
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 20));

        statusLabel = new JLabel("Status: Not Logged In");
        statusLabel.setForeground(new Color(253, 224, 71));
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 14));

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(statusLabel, BorderLayout.EAST);
        bgPanel.add(topBar, BorderLayout.NORTH);

        // Right Side Action Buttons
        JPanel rightWrapper = new JPanel(new GridBagLayout());
        rightWrapper.setOpaque(false);
        rightWrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 40));

        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 12, 12));
        buttonPanel.setOpaque(false);

        JButton btnRegister = createMainButton("Student Registration");
        JButton btnStudentLogin = createMainButton("Student Login");
        JButton btnAdminPanel = createMainButton("Admin / Backend Panel");
        JButton btnViewAll = createMainButton("View All Books");
        JButton btnAvailable = createMainButton("Available Books");
        JButton btnExit = createMainButton("Exit Application");

        buttonPanel.add(btnRegister);
        buttonPanel.add(btnStudentLogin);
        buttonPanel.add(btnAdminPanel);
        buttonPanel.add(btnViewAll);
        buttonPanel.add(btnAvailable);
        buttonPanel.add(btnExit);

        rightWrapper.add(buttonPanel);
        bgPanel.add(rightWrapper, BorderLayout.EAST);

        btnRegister.addActionListener(e -> registerStudent());
        btnStudentLogin.addActionListener(e -> loginStudent());
        btnAdminPanel.addActionListener(e -> openAdminPanel());
        btnViewAll.addActionListener(e -> showBooksDialog(false));
        btnAvailable.addActionListener(e -> showBooksDialog(true));
        btnExit.addActionListener(e -> System.exit(0));

        setContentPane(bgPanel);
    }

    private JButton createMainButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(235, 42));
        btn.setBackground(new Color(185, 65, 45));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        return btn;
    }

    // ==================== VALIDATION RULES ====================
    private boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty() && name.trim().length() <= 20;
    }

    private boolean isValidMobile(String mobile) {
        return mobile != null && mobile.matches("\\d{10}");
    }

    private boolean isValidEmail(String email) {
        return email != null && !email.trim().isEmpty() && email.trim().length() <= 20 && email.contains("@");
    }

    private boolean isValidPassword(String pass) {
        return pass != null && !pass.isEmpty() && pass.length() <= 15;
    }

    // ==================== BRANCH -> SUBJECTS HELPER ====================
    private void populateSubjectsForBranch(String selectedBranch, JComboBox<String> subjectBox, boolean includeAll) {
        subjectBox.removeAllItems();
        if (includeAll) {
            subjectBox.addItem("All");
        }

        switch (selectedBranch) {
            case "CSE":
                subjectBox.addItem("C");
                subjectBox.addItem("C++");
                subjectBox.addItem("Python");
                subjectBox.addItem("Java");
                subjectBox.addItem("CSS");
                break;
            case "Civil":
                subjectBox.addItem("Civil");
                subjectBox.addItem("Structural Analysis");
                subjectBox.addItem("Surveying");
                break;
            case "Mechanical":
                subjectBox.addItem("Mechanical");
                subjectBox.addItem("Thermodynamics");
                subjectBox.addItem("Fluid Mechanics");
                break;
            case "Physics":
                subjectBox.addItem("Physics");
                subjectBox.addItem("Engineering Physics");
                break;
            case "Chemistry":
                subjectBox.addItem("Chemistry");
                subjectBox.addItem("Engineering Chemistry");
                break;
            case "Electrical":
                subjectBox.addItem("Electrical");
                subjectBox.addItem("Basic Electrical");
                break;
            case "Electronics":
                subjectBox.addItem("Electronics");
                subjectBox.addItem("Digital Electronics");
                subjectBox.addItem("Microprocessors");
                break;
            case "Maths":
                subjectBox.addItem("Maths");
                subjectBox.addItem("Engineering Mathematics");
                break;
            default:
                subjectBox.addItem("Maths");
                subjectBox.addItem("Python");
                subjectBox.addItem("C");
                subjectBox.addItem("C++");
                subjectBox.addItem("CSS");
                subjectBox.addItem("Java");
                subjectBox.addItem("Physics");
                subjectBox.addItem("Chemistry");
                subjectBox.addItem("Civil");
                subjectBox.addItem("Mechanical");
                break;
        }
    }

    // ==================== STUDENT REGISTRATION ====================
    private void registerStudent() {
        JTextField nameF = new JTextField(15);
        JTextField mobileF = new JTextField(15);
        JTextField emailF = new JTextField(15);
        JPasswordField passF = new JPasswordField(15);

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Name (max 20 chars):"));
        panel.add(nameF);
        panel.add(new JLabel("Mobile (10 digits):"));
        panel.add(mobileF);
        panel.add(new JLabel("Email (max 20 chars):"));
        panel.add(emailF);
        panel.add(new JLabel("Password (max 15 chars):"));
        panel.add(passF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Student Registration", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        String name = nameF.getText().trim();
        String mobile = mobileF.getText().trim();
        String email = emailF.getText().trim();
        String pass = new String(passF.getPassword());

        if (!isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Invalid Name! Non-empty and max 20 characters allowed.");
            return;
        }
        if (!isValidMobile(mobile)) {
            JOptionPane.showMessageDialog(this, "Invalid Mobile! Must be exactly 10 numeric digits.");
            return;
        }
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email! Must contain '@' and max 20 characters.");
            return;
        }
        if (!isValidPassword(pass)) {
            JOptionPane.showMessageDialog(this, "Invalid Password! Non-empty and max 15 characters allowed.");
            return;
        }

        Connection con = DBConnection.getConnection();
        if (con == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed! Check MySQL server.");
            return;
        }

        try (Connection activeCon = con) {
            PreparedStatement dupCheck = activeCon.prepareStatement(
                "SELECT student_id FROM students WHERE mobile = ? OR email = ?"
            );
            dupCheck.setString(1, mobile);
            dupCheck.setString(2, email);
            try (ResultSet rs = dupCheck.executeQuery()) {
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "Mobile Number or Email already registered!");
                    return;
                }
            }

            String sql = "INSERT INTO students (name, mobile, email, password) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = activeCon.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setString(2, mobile);
                ps.setString(3, email);
                ps.setString(4, pass);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Student Registered Successfully!");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    // ==================== STUDENT LOGIN & PORTAL ====================
    private void loginStudent() {
        if (currentStudentId != -1) {
            openStudentPortalDialog();
            return;
        }

        JTextField emailF = new JTextField(15);
        JTextField nameF = new JTextField(15);
        JTextField mobileF = new JTextField(15);
        JPasswordField passF = new JPasswordField(15);

        JPanel panel = new JPanel(new GridLayout(4, 2, 8, 8));
        panel.add(new JLabel("Email (max 20 chars):"));
        panel.add(emailF);
        panel.add(new JLabel("Name (max 20 chars):"));
        panel.add(nameF);
        panel.add(new JLabel("Mobile (10 digits):"));
        panel.add(mobileF);
        panel.add(new JLabel("Password (max 15 chars):"));
        panel.add(passF);

        int res = JOptionPane.showConfirmDialog(this, panel, "Student Login", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;

        String email = emailF.getText().trim();
        String name = nameF.getText().trim();
        String mobile = mobileF.getText().trim();
        String pass = new String(passF.getPassword());

        if (email.isEmpty() && name.isEmpty() && mobile.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Email, Name, or Mobile (10 digits) to login!");
            return;
        }

        if (!isValidPassword(pass)) {
            JOptionPane.showMessageDialog(this, "Invalid Password! Non-empty and max 15 characters allowed.");
            return;
        }

        if (!email.isEmpty() && !isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid Email! Must contain '@' and be max 20 characters.");
            return;
        }

        if (!name.isEmpty() && !isValidName(name)) {
            JOptionPane.showMessageDialog(this, "Invalid Name! Non-empty and max 20 characters allowed.");
            return;
        }

        if (!mobile.isEmpty() && !isValidMobile(mobile)) {
            JOptionPane.showMessageDialog(this, "Invalid Mobile! Must be exactly 10 numeric digits.");
            return;
        }

        Connection con = DBConnection.getConnection();
        if (con == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed! Check MySQL server.");
            return;
        }

        StringBuilder sql = new StringBuilder("SELECT student_id, name FROM students WHERE password = ?");
        if (!email.isEmpty()) sql.append(" AND email = ?");
        if (!name.isEmpty()) sql.append(" AND name = ?");
        if (!mobile.isEmpty()) sql.append(" AND mobile = ?");

        try (Connection activeCon = con;
             PreparedStatement ps = activeCon.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, pass);
            if (!email.isEmpty()) ps.setString(idx++, email);
            if (!name.isEmpty()) ps.setString(idx++, name);
            if (!mobile.isEmpty()) ps.setString(idx++, mobile);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentStudentId = rs.getInt("student_id");
                    currentStudentName = rs.getString("name");
                    statusLabel.setText("Status: Logged in as " + currentStudentName + " (ID: " + currentStudentId + ")");
                    openStudentPortalDialog();
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials or Password!");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    private void openStudentPortalDialog() {
        studentDialog = new JDialog(this, "Student Portal — " + currentStudentName, true);
        studentDialog.setSize(840, 540);
        studentDialog.setLocationRelativeTo(this);
        studentDialog.setLayout(new BorderLayout());

        studentCardLayout = new CardLayout();
        studentCardContainer = new JPanel(studentCardLayout);

        JPanel menuPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(25, 110, 25, 110));

        JButton btnViewAll = new JButton("1. View All Books");
        JButton btnSearch = new JButton("2. Search Books (Branch -> Subject / Language)");
        JButton btnIssue = new JButton("3. Issue Book (7-Day Due Date)");
        JButton btnReturn = new JButton("4. Return Book & Late Fine (Rs. 10/day)");
        JButton btnMyBooks = new JButton("5. My Issued Books & Fine Status");
        JButton btnLogout = new JButton("Logout Student");

        menuPanel.add(btnViewAll);
        menuPanel.add(btnSearch);
        menuPanel.add(btnIssue);
        menuPanel.add(btnReturn);
        menuPanel.add(btnMyBooks);
        menuPanel.add(btnLogout);

        studentCardContainer.add(menuPanel, "MENU");
        studentCardContainer.add(wrapWithBackButton("All Library Books", buildBooksTablePanel(false, "All", "All"),
                () -> studentCardLayout.show(studentCardContainer, "MENU")), "ALL");
        studentCardContainer.add(wrapWithBackButton("Search Books by Branch & Subject / Language", buildSearchPanel(),
                () -> studentCardLayout.show(studentCardContainer, "MENU")), "SEARCH");
        studentCardContainer.add(wrapWithBackButton("Issue Book (7-Day Due Period)", buildIssuePanel(),
                () -> studentCardLayout.show(studentCardContainer, "MENU")), "ISSUE");
        studentCardContainer.add(wrapWithBackButton("Return Book & Calculate Fine", buildReturnPanel(),
                () -> studentCardLayout.show(studentCardContainer, "MENU")), "RETURN");
        studentCardContainer.add(wrapWithBackButton("My Issued Books", buildMyIssuedTablePanel(),
                () -> studentCardLayout.show(studentCardContainer, "MENU")), "MY_BOOKS");

        btnViewAll.addActionListener(e -> {
            studentCardContainer.add(wrapWithBackButton("All Library Books", buildBooksTablePanel(false, "All", "All"),
                    () -> studentCardLayout.show(studentCardContainer, "MENU")), "ALL");
            studentCardLayout.show(studentCardContainer, "ALL");
        });
        btnSearch.addActionListener(e -> studentCardLayout.show(studentCardContainer, "SEARCH"));
        btnIssue.addActionListener(e -> {
            studentCardContainer.add(wrapWithBackButton("Issue Book (7-Day Due Period)", buildIssuePanel(),
                    () -> studentCardLayout.show(studentCardContainer, "MENU")), "ISSUE");
            studentCardLayout.show(studentCardContainer, "ISSUE");
        });
        btnReturn.addActionListener(e -> {
            studentCardContainer.add(wrapWithBackButton("Return Book & Calculate Fine", buildReturnPanel(),
                    () -> studentCardLayout.show(studentCardContainer, "MENU")), "RETURN");
            studentCardLayout.show(studentCardContainer, "RETURN");
        });
        btnMyBooks.addActionListener(e -> {
            studentCardContainer.add(wrapWithBackButton("My Issued Books", buildMyIssuedTablePanel(),
                    () -> studentCardLayout.show(studentCardContainer, "MENU")), "MY_BOOKS");
            studentCardLayout.show(studentCardContainer, "MY_BOOKS");
        });
        btnLogout.addActionListener(e -> {
            currentStudentId = -1;
            currentStudentName = "";
            statusLabel.setText("Status: Not Logged In");
            studentDialog.dispose();
        });

        studentDialog.add(studentCardContainer, BorderLayout.CENTER);
        studentCardLayout.show(studentCardContainer, "MENU");
        studentDialog.setVisible(true);
    }

    // ==================== ADMIN PANEL (ONLY ADMIN CAN ADD & UPDATE BOOKS) ====================
    private void openAdminPanel() {
        if (!isAdminAuthenticated) {
            JPasswordField pwdF = new JPasswordField(15);
            int res = JOptionPane.showConfirmDialog(this, pwdF, "Enter Admin Password", JOptionPane.OK_CANCEL_OPTION);
            if (res != JOptionPane.OK_OPTION) return;

            String entered = new String(pwdF.getPassword());
            if (!entered.equals(adminPassword)) {
                JOptionPane.showMessageDialog(this, "Invalid Admin Password!");
                return;
            }
            isAdminAuthenticated = true;
        }

        adminDialog = new JDialog(this, "Admin / Backend Panel", true);
        adminDialog.setSize(860, 560);
        adminDialog.setLocationRelativeTo(this);
        adminDialog.setLayout(new BorderLayout());

        adminCardLayout = new CardLayout();
        adminCardContainer = new JPanel(adminCardLayout);

        JPanel menuPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 110, 20, 110));

        JButton btnStudents = new JButton("1. View Registered Students");
        JButton btnAddBook = new JButton("2. Add New Book (Admin Only)");
        JButton btnUpdateBook = new JButton("3. Update Book (Admin Only)");
        JButton btnIssuedReport = new JButton("4. View All Issued & Overdue Books");
        JButton btnChangePwd = new JButton("5. Change Admin Password");
        JButton btnAdminLogout = new JButton("Logout Admin");

        menuPanel.add(btnStudents);
        menuPanel.add(btnAddBook);
        menuPanel.add(btnUpdateBook);
        menuPanel.add(btnIssuedReport);
        menuPanel.add(btnChangePwd);
        menuPanel.add(btnAdminLogout);

        adminCardContainer.add(menuPanel, "MENU");
        adminCardContainer.add(wrapWithBackButton("Registered Students", buildStudentsTablePanel(),
                () -> adminCardLayout.show(adminCardContainer, "MENU")), "STUDENTS");
        adminCardContainer.add(wrapWithBackButton("Add New Book (Admin)", buildAddBookPanel(),
                () -> adminCardLayout.show(adminCardContainer, "MENU")), "ADD_BOOK");
        adminCardContainer.add(wrapWithBackButton("Update Book Details & Quantity (Admin)", buildUpdateBookPanel(),
                () -> adminCardLayout.show(adminCardContainer, "MENU")), "UPDATE_BOOK");
        adminCardContainer.add(wrapWithBackButton("All Issued & Overdue Books", buildAllIssuedReportPanel(),
                () -> adminCardLayout.show(adminCardContainer, "MENU")), "ISSUED_REPORT");
        adminCardContainer.add(wrapWithBackButton("Change Admin Password", buildChangeAdminPwdPanel(),
                () -> adminCardLayout.show(adminCardContainer, "MENU")), "CHANGE_PWD");

        btnStudents.addActionListener(e -> {
            adminCardContainer.add(wrapWithBackButton("Registered Students", buildStudentsTablePanel(),
                    () -> adminCardLayout.show(adminCardContainer, "MENU")), "STUDENTS");
            adminCardLayout.show(adminCardContainer, "STUDENTS");
        });
        btnAddBook.addActionListener(e -> adminCardLayout.show(adminCardContainer, "ADD_BOOK"));
        btnUpdateBook.addActionListener(e -> adminCardLayout.show(adminCardContainer, "UPDATE_BOOK"));
        btnIssuedReport.addActionListener(e -> {
            adminCardContainer.add(wrapWithBackButton("All Issued & Overdue Books", buildAllIssuedReportPanel(),
                    () -> adminCardLayout.show(adminCardContainer, "MENU")), "ISSUED_REPORT");
            adminCardLayout.show(adminCardContainer, "ISSUED_REPORT");
        });
        btnChangePwd.addActionListener(e -> adminCardLayout.show(adminCardContainer, "CHANGE_PWD"));
        btnAdminLogout.addActionListener(e -> {
            isAdminAuthenticated = false;
            adminDialog.dispose();
        });

        adminDialog.add(adminCardContainer, BorderLayout.CENTER);
        adminCardLayout.show(adminCardContainer, "MENU");
        adminDialog.setVisible(true);
    }

    // ==================== REUSABLE "← BACK" WRAPPER ====================
    private JPanel wrapWithBackButton(String title, JComponent content, Runnable onBack) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 15, 15, 15));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton backBtn = new JButton("← Back");
        backBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        backBtn.setFocusPainted(false);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(e -> onBack.run());

        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 16));

        header.add(backBtn);
        header.add(lbl);

        panel.add(header, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    // ==================== BOOKS, SEARCH, ISSUE, RETURN & ADMIN PANELS ====================
    private void showBooksDialog(boolean onlyAvailable) {
        JDialog d = new JDialog(this, onlyAvailable ? "Available Books" : "All Books", true);
        d.setSize(760, 460);
        d.setLocationRelativeTo(this);
        d.add(wrapWithBackButton(onlyAvailable ? "Available Books" : "All Books",
                buildBooksTablePanel(onlyAvailable, "All", "All"), d::dispose));
        d.setVisible(true);
    }

    private JScrollPane buildBooksTablePanel(boolean onlyAvailable, String branchFilter, String subjectFilter) {
        String[] cols = {"Book ID", "Title", "Author", "Category", "Quantity", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Connection con = DBConnection.getConnection();
        if (con == null) {
            JOptionPane.showMessageDialog(this, "Database connection failed! Check MySQL server.");
            return new JScrollPane(new JTable(model));
        }

        StringBuilder sql = new StringBuilder("SELECT book_id, title, author, category, quantity FROM books WHERE 1=1");
        if (onlyAvailable) {
            sql.append(" AND quantity > 0");
        }
        if (branchFilter != null && !branchFilter.isEmpty() && !branchFilter.equalsIgnoreCase("All")) {
            sql.append(" AND category LIKE ?");
        }
        if (subjectFilter != null && !subjectFilter.isEmpty() && !subjectFilter.equalsIgnoreCase("All")) {
            sql.append(" AND (category LIKE ? OR title LIKE ?)");
        }

        try (Connection activeCon = con;
             PreparedStatement ps = activeCon.prepareStatement(sql.toString())) {
            int idx = 1;
            if (branchFilter != null && !branchFilter.isEmpty() && !branchFilter.equalsIgnoreCase("All")) {
                ps.setString(idx++, "%" + branchFilter + "%");
            }
            if (subjectFilter != null && !subjectFilter.isEmpty() && !subjectFilter.equalsIgnoreCase("All")) {
                ps.setString(idx++, "%" + subjectFilter + "%");
                ps.setString(idx++, "%" + subjectFilter + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;
                while (rs.next()) {
                    String cat = rs.getString("category");
                    String title = rs.getString("title");

                    if (subjectFilter != null && subjectFilter.equalsIgnoreCase("C")) {
                        boolean matchesC = (cat != null && cat.matches(".*\\bC\\b.*"))
                                || (title != null && title.matches(".*\\bC\\b.*"));
                        if (!matchesC) continue;
                    }

                    found = true;
                    int qty = rs.getInt("quantity");
                    String status = (qty > 0) ? "Available" : "Not Available";
                    model.addRow(new Object[]{
                        rs.getInt("book_id"),
                        title,
                        rs.getString("author"),
                        cat,
                        qty,
                        status
                    });
                }

                boolean hasFilter = (branchFilter != null && !branchFilter.equalsIgnoreCase("All"))
                        || (subjectFilter != null && !subjectFilter.equalsIgnoreCase("All"));
                if (!found && hasFilter) {
                    JOptionPane.showMessageDialog(this, "No matching books found!");
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + ex.getMessage());
        }

        return new JScrollPane(new JTable(model));
    }

    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));

        JComboBox<String> branchBox = new JComboBox<>(BRANCHES);
        JComboBox<String> subjectBox = new JComboBox<>();
        subjectBox.setEditable(true);

        JButton searchBtn = new JButton("Search");
        JButton resetBtn = new JButton("Reset");

        populateSubjectsForBranch("All", subjectBox, true);
        branchBox.addActionListener(e ->
            populateSubjectsForBranch(branchBox.getSelectedItem().toString(), subjectBox, true)
        );

        top.add(new JLabel("Branch:"));
        top.add(branchBox);
        top.add(new JLabel("Subject / Language:"));
        top.add(subjectBox);
        top.add(searchBtn);
        top.add(resetBtn);

        JPanel tableHolder = new JPanel(new BorderLayout());
        tableHolder.add(buildBooksTablePanel(false, "All", "All"), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> {
            String selectedBranch = branchBox.getSelectedItem().toString().trim();
            String selectedSubject = subjectBox.getSelectedItem() != null
                    ? subjectBox.getSelectedItem().toString().trim()
                    : "All";

            tableHolder.removeAll();
            tableHolder.add(buildBooksTablePanel(false, selectedBranch, selectedSubject), BorderLayout.CENTER);
            tableHolder.revalidate();
            tableHolder.repaint();
        });

        resetBtn.addActionListener(e -> {
            branchBox.setSelectedItem("All");
            populateSubjectsForBranch("All", subjectBox, true);
            subjectBox.setSelectedItem("All");
            tableHolder.removeAll();
            tableHolder.add(buildBooksTablePanel(false, "All", "All"), BorderLayout.CENTER);
            tableHolder.revalidate();
            tableHolder.repaint();
        });

        p.add(top, BorderLayout.NORTH);
        p.add(tableHolder, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildIssuePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JTextField bookIdF = new JTextField(10);
        JButton issueBtn = new JButton("Issue Book (7 Days)");

        form.add(new JLabel("Enter Book ID:"));
        form.add(bookIdF);
        form.add(issueBtn);

        JPanel activeHolder = new JPanel(new BorderLayout());
        activeHolder.setBorder(BorderFactory.createTitledBorder("Your Currently Issued Books"));
        activeHolder.add(buildActiveStudentIssuesTable(), BorderLayout.CENTER);

        issueBtn.addActionListener(e -> {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(studentDialog, "Database connection failed! Check MySQL server.");
                return;
            }
            try (Connection activeCon = con) {
                int bookId = Integer.parseInt(bookIdF.getText().trim());
                PreparedStatement check = activeCon.prepareStatement("SELECT quantity FROM books WHERE book_id = ?");
                check.setInt(1, bookId);
                ResultSet rs = check.executeQuery();
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(studentDialog, "Book ID not found!");
                    return;
                }
                int qty = rs.getInt("quantity");
                if (qty <= 0) {
                    JOptionPane.showMessageDialog(studentDialog, "Book is currently Not Available!");
                    return;
                }

                LocalDate today = LocalDate.now();
                LocalDate due = today.plusDays(7);

                PreparedStatement ins = activeCon.prepareStatement(
                    "INSERT INTO issued_books (student_id, book_id, issue_date, due_date, fine_amount) VALUES (?, ?, ?, ?, 0)"
                );
                ins.setInt(1, currentStudentId);
                ins.setInt(2, bookId);
                ins.setDate(3, Date.valueOf(today));
                ins.setDate(4, Date.valueOf(due));
                ins.executeUpdate();

                PreparedStatement upd = activeCon.prepareStatement(
                    "UPDATE books SET quantity = quantity - 1, is_available = (quantity - 1 > 0) WHERE book_id = ?"
                );
                upd.setInt(1, bookId);
                upd.executeUpdate();

                JOptionPane.showMessageDialog(studentDialog, "Book Issued! Due Date: " + due);
                bookIdF.setText("");

                activeHolder.removeAll();
                activeHolder.add(buildActiveStudentIssuesTable(), BorderLayout.CENTER);
                activeHolder.revalidate();
                activeHolder.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(studentDialog, "Error: " + ex.getMessage());
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(activeHolder, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane buildActiveStudentIssuesTable() {
        String[] cols = {"Issue ID", "Book ID", "Issue Date", "Due Date"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Connection con = DBConnection.getConnection();
        if (con == null) return new JScrollPane(new JTable(model));

        String sql = "SELECT issue_id, book_id, issue_date, due_date FROM issued_books WHERE student_id = ? AND return_date IS NULL";
        try (Connection activeCon = con;
             PreparedStatement ps = activeCon.prepareStatement(sql)) {
            ps.setInt(1, currentStudentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("issue_id"),
                    rs.getInt("book_id"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(studentDialog, "Error: " + ex.getMessage());
        }
        return new JScrollPane(new JTable(model));
    }

    private JPanel buildReturnPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JTextField issueIdF = new JTextField(10);
        JButton returnBtn = new JButton("Return Book & Calculate Fine");

        form.add(new JLabel("Enter Issue ID:"));
        form.add(issueIdF);
        form.add(returnBtn);

        JPanel activeHolder = new JPanel(new BorderLayout());
        activeHolder.setBorder(BorderFactory.createTitledBorder("Pending Books to Return (Rs. 10/day Late Fine)"));
        activeHolder.add(buildActiveStudentIssuesTable(), BorderLayout.CENTER);

        returnBtn.addActionListener(e -> {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(studentDialog, "Database connection failed! Check MySQL server.");
                return;
            }
            try (Connection activeCon = con) {
                int issueId = Integer.parseInt(issueIdF.getText().trim());
                PreparedStatement ps = activeCon.prepareStatement(
                    "SELECT book_id, due_date, return_date FROM issued_books WHERE issue_id = ? AND student_id = ?"
                );
                ps.setInt(1, issueId);
                ps.setInt(2, currentStudentId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(studentDialog, "Issue record not found for your account!");
                    return;
                }
                if (rs.getDate("return_date") != null) {
                    JOptionPane.showMessageDialog(studentDialog, "This book has already been returned!");
                    return;
                }

                int bookId = rs.getInt("book_id");
                LocalDate dueDate = rs.getDate("due_date").toLocalDate();
                LocalDate today = LocalDate.now();
                long lateDays = ChronoUnit.DAYS.between(dueDate, today);
                double fine = (lateDays > 0) ? lateDays * 10.0 : 0.0;

                PreparedStatement updIssue = activeCon.prepareStatement(
                    "UPDATE issued_books SET return_date = ?, fine_amount = ? WHERE issue_id = ?"
                );
                updIssue.setDate(1, Date.valueOf(today));
                updIssue.setDouble(2, fine);
                updIssue.setInt(3, issueId);
                updIssue.executeUpdate();

                PreparedStatement updBook = activeCon.prepareStatement(
                    "UPDATE books SET quantity = quantity + 1, is_available = TRUE WHERE book_id = ?"
                );
                updBook.setInt(1, bookId);
                updBook.executeUpdate();

                JOptionPane.showMessageDialog(studentDialog, "Book Returned! Late Fine: Rs. " + fine);
                issueIdF.setText("");

                activeHolder.removeAll();
                activeHolder.add(buildActiveStudentIssuesTable(), BorderLayout.CENTER);
                activeHolder.revalidate();
                activeHolder.repaint();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(studentDialog, "Error: " + ex.getMessage());
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(activeHolder, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane buildMyIssuedTablePanel() {
        String[] cols = {"Issue ID", "Book ID", "Issue Date", "Due Date", "Return Date", "Fine (Rs.)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Connection con = DBConnection.getConnection();
        if (con == null) {
            JOptionPane.showMessageDialog(studentDialog, "Database connection failed! Check MySQL server.");
            return new JScrollPane(new JTable(model));
        }

        String sql = "SELECT issue_id, book_id, issue_date, due_date, return_date, fine_amount FROM issued_books WHERE student_id = ?";
        try (Connection activeCon = con;
             PreparedStatement ps = activeCon.prepareStatement(sql)) {
            ps.setInt(1, currentStudentId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("issue_id"),
                    rs.getInt("book_id"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date"),
                    rs.getDouble("fine_amount")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(studentDialog, "Error: " + ex.getMessage());
        }
        return new JScrollPane(new JTable(model));
    }

    private JScrollPane buildStudentsTablePanel() {
        String[] cols = {"Student ID", "Name", "Mobile", "Email"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Connection con = DBConnection.getConnection();
        if (con == null) {
            JOptionPane.showMessageDialog(adminDialog, "Database connection failed! Check MySQL server.");
            return new JScrollPane(new JTable(model));
        }

        try (Connection activeCon = con;
             Statement st = activeCon.createStatement();
             ResultSet rs = st.executeQuery("SELECT student_id, name, mobile, email FROM students")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("mobile"),
                    rs.getString("email")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
        }
        return new JScrollPane(new JTable(model));
    }

    private JPanel buildAddBookPanel() {
        JPanel p = new JPanel(new GridLayout(6, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JTextField titleF = new JTextField();
        JTextField authorF = new JTextField();

        JComboBox<String> branchBox = new JComboBox<>(ADD_UPDATE_BRANCHES);
        JComboBox<String> subjectBox = new JComboBox<>();
        subjectBox.setEditable(true);

        populateSubjectsForBranch("CSE", subjectBox, false);
        branchBox.addActionListener(e ->
            populateSubjectsForBranch(branchBox.getSelectedItem().toString(), subjectBox, false)
        );

        JTextField qtyF = new JTextField();
        JButton saveBtn = new JButton("Save Book");

        p.add(new JLabel("Book Title:")); p.add(titleF);
        p.add(new JLabel("Author:")); p.add(authorF);
        p.add(new JLabel("Branch:")); p.add(branchBox);
        p.add(new JLabel("Subject / Language:")); p.add(subjectBox);
        p.add(new JLabel("Quantity:")); p.add(qtyF);
        p.add(new JLabel("")); p.add(saveBtn);

        saveBtn.addActionListener(e -> {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(adminDialog, "Database connection failed! Check MySQL server.");
                return;
            }
            try (Connection activeCon = con;
                 PreparedStatement ps = activeCon.prepareStatement(
                     "INSERT INTO books (title, author, category, quantity, is_available) VALUES (?, ?, ?, ?, ?)"
                 )) {
                String title = titleF.getText().trim();
                String author = authorF.getText().trim();
                String selectedBranch = branchBox.getSelectedItem().toString().trim();
                String selectedSubject = subjectBox.getSelectedItem() != null
                        ? subjectBox.getSelectedItem().toString().trim()
                        : "";
                int qty = Integer.parseInt(qtyF.getText().trim());

                if (title.isEmpty() || author.isEmpty() || selectedSubject.isEmpty() || qty < 0) {
                    JOptionPane.showMessageDialog(adminDialog, "Please fill Title, Author, Subject / Language, and Quantity (>= 0)!");
                    return;
                }

                String finalCategory = selectedBranch + " - " + selectedSubject;

                ps.setString(1, title);
                ps.setString(2, author);
                ps.setString(3, finalCategory);
                ps.setInt(4, qty);
                ps.setBoolean(5, qty > 0);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(adminDialog, "Book Added Successfully under [" + finalCategory + "]!");
                titleF.setText("");
                authorF.setText("");
                qtyF.setText("");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(adminDialog, "Quantity must be a valid number!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
            }
        });
        return p;
    }

    private JPanel buildUpdateBookPanel() {
        JPanel p = new JPanel(new GridLayout(8, 2, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 40, 15, 40));

        JTextField bookIdF = new JTextField();
        JButton loadBtn = new JButton("Load Book Details");

        JTextField titleF = new JTextField();
        JTextField authorF = new JTextField();

        JComboBox<String> branchBox = new JComboBox<>(ADD_UPDATE_BRANCHES);
        JComboBox<String> subjectBox = new JComboBox<>();
        subjectBox.setEditable(true);

        populateSubjectsForBranch("CSE", subjectBox, false);
        branchBox.addActionListener(e ->
            populateSubjectsForBranch(branchBox.getSelectedItem().toString(), subjectBox, false)
        );

        JTextField qtyF = new JTextField();
        JButton updateBtn = new JButton("Update Book");

        p.add(new JLabel("Book ID to Update:"));
        p.add(bookIdF);

        p.add(new JLabel("Fetch Existing Data:"));
        p.add(loadBtn);

        p.add(new JLabel("Book Title:"));
        p.add(titleF);

        p.add(new JLabel("Author:"));
        p.add(authorF);

        p.add(new JLabel("Branch:"));
        p.add(branchBox);

        p.add(new JLabel("Subject / Language:"));
        p.add(subjectBox);

        p.add(new JLabel("Quantity:"));
        p.add(qtyF);

        p.add(new JLabel("Update Record:"));
        p.add(updateBtn);

        loadBtn.addActionListener(e -> {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(adminDialog, "Database connection failed! Check MySQL server.");
                return;
            }
            try (Connection activeCon = con;
                 PreparedStatement ps = activeCon.prepareStatement(
                     "SELECT title, author, category, quantity FROM books WHERE book_id = ?"
                 )) {
                int bookId = Integer.parseInt(bookIdF.getText().trim());
                ps.setInt(1, bookId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        JOptionPane.showMessageDialog(adminDialog, "Book ID not found!");
                        return;
                    }
                    titleF.setText(rs.getString("title"));
                    authorF.setText(rs.getString("author"));
                    qtyF.setText(String.valueOf(rs.getInt("quantity")));

                    String cat = rs.getString("category");
                    if (cat != null && cat.contains(" - ")) {
                        String[] parts = cat.split(" - ", 2);
                        String br = parts[0].trim();
                        String sub = parts[1].trim();
                        for (String b : ADD_UPDATE_BRANCHES) {
                            if (b.equalsIgnoreCase(br)) {
                                branchBox.setSelectedItem(b);
                                populateSubjectsForBranch(b, subjectBox, false);
                                break;
                            }
                        }
                        subjectBox.setSelectedItem(sub);
                    } else if (cat != null) {
                        subjectBox.setSelectedItem(cat);
                    }
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(adminDialog, "Please enter a valid numeric Book ID!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
            }
        });

        updateBtn.addActionListener(e -> {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(adminDialog, "Database connection failed! Check MySQL server.");
                return;
            }
            try (Connection activeCon = con;
                 PreparedStatement ps = activeCon.prepareStatement(
                     "UPDATE books SET title = ?, author = ?, category = ?, quantity = ?, is_available = ? WHERE book_id = ?"
                 )) {
                int bookId = Integer.parseInt(bookIdF.getText().trim());
                String title = titleF.getText().trim();
                String author = authorF.getText().trim();
                String selectedBranch = branchBox.getSelectedItem().toString().trim();
                String selectedSubject = subjectBox.getSelectedItem() != null
                        ? subjectBox.getSelectedItem().toString().trim()
                        : "";
                int qty = Integer.parseInt(qtyF.getText().trim());

                if (title.isEmpty() || author.isEmpty() || selectedSubject.isEmpty() || qty < 0) {
                    JOptionPane.showMessageDialog(adminDialog, "Please fill valid Title, Author, Subject, and Quantity (>= 0)!");
                    return;
                }

                String finalCategory = selectedBranch + " - " + selectedSubject;

                ps.setString(1, title);
                ps.setString(2, author);
                ps.setString(3, finalCategory);
                ps.setInt(4, qty);
                ps.setBoolean(5, qty > 0);
                ps.setInt(6, bookId);

                int updated = ps.executeUpdate();
                if (updated > 0) {
                    JOptionPane.showMessageDialog(adminDialog, "Book ID " + bookId + " Updated Successfully!");
                } else {
                    JOptionPane.showMessageDialog(adminDialog, "Book ID not found!");
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(adminDialog, "Book ID and Quantity must be valid numbers!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
            }
        });

        return p;
    }

    private JScrollPane buildAllIssuedReportPanel() {
        String[] cols = {"Issue ID", "Student ID", "Book ID", "Issue Date", "Due Date", "Return Date", "Fine (Rs.)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        Connection con = DBConnection.getConnection();
        if (con == null) {
            JOptionPane.showMessageDialog(adminDialog, "Database connection failed! Check MySQL server.");
            return new JScrollPane(new JTable(model));
        }

        String sql = "SELECT issue_id, student_id, book_id, issue_date, due_date, return_date, fine_amount FROM issued_books";
        try (Connection activeCon = con;
             Statement st = activeCon.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("issue_id"),
                    rs.getInt("student_id"),
                    rs.getInt("book_id"),
                    rs.getDate("issue_date"),
                    rs.getDate("due_date"),
                    rs.getDate("return_date"),
                    rs.getDouble("fine_amount")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(adminDialog, "Error: " + ex.getMessage());
        }
        return new JScrollPane(new JTable(model));
    }

    private JPanel buildChangeAdminPwdPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);

        JPasswordField newPwdF = new JPasswordField(15);
        JButton updateBtn = new JButton("Update Password");

        gbc.gridx = 0; gbc.gridy = 0; p.add(new JLabel("New Admin Password (max 15 chars):"), gbc);
        gbc.gridx = 1; p.add(newPwdF, gbc);
        gbc.gridx = 1; gbc.gridy = 1; p.add(updateBtn, gbc);

        updateBtn.addActionListener(e -> {
            String np = new String(newPwdF.getPassword());
            if (!isValidPassword(np)) {
                JOptionPane.showMessageDialog(adminDialog, "Password must be 1 to 15 characters!");
                return;
            }
            adminPassword = np;
            JOptionPane.showMessageDialog(adminDialog, "Admin Password Updated!");
            newPwdF.setText("");
        });
        return p;
    }

    static class BackgroundPanel extends JPanel {
        private final Image bgImage;

        public BackgroundPanel(String path) {
            this.bgImage = new ImageIcon(path).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImage != null) {
                g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}