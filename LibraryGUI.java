import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;


public class LibraryGUI extends JFrame {

    // File Paths
    private static final String DATA_FILE = "library_data.txt";
    private static final String BG_IMAGE_PATH = "wallpaperflare.com_wallpaper(2).jpg";

    // Modern Warm Classic & Translucent Palette
    private static final Color PRIMARY_DARK = new Color(30, 41, 59);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color SUCCESS_GREEN = new Color(22, 163, 74);
    private static final Color WARNING_AMBER = new Color(217, 119, 6);
    private static final Color DANGER_RED = new Color(220, 38, 38);
    private static final Color TRANSLUCENT_WHITE = new Color(255, 255, 255, 225);
    private static final Color TRANSLUCENT_HEADER = new Color(15, 23, 42, 210);

    // Data & Polymorphic Collections
    private final List<LibraryItem> allItems;
    private final List<LibraryItem> filteredItems;
    private final DefaultListModel<LibraryItem> listModel;
    private JList<LibraryItem> itemList;

    // Dashboard Stat Labels
    private JLabel totalCountLabel;
    private JLabel availableCountLabel;
    private JLabel borrowedCountLabel;

    // Search & Filter Components
    private JTextField searchField;
    private JComboBox<String> filterCombo;

    // Add Item Form Components
    private JComboBox<String> typeCombo;
    private JTextField idField;
    private JTextField titleField;
    private JTextField extraField;
    private JLabel extraLabel;

    public LibraryGUI() {
        allItems = new ArrayList<>();
        filteredItems = new ArrayList<>();
        listModel = new DefaultListModel<>();

        initFrame();
        initComponents();
        loadFromFile();
    }

    private void initFrame() {
        setTitle("Library Management System");
        setSize(950, 650);
        setMinimumSize(new Dimension(840, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set custom BackgroundPanel as the main ContentPane
        BackgroundPanel bgPanel = new BackgroundPanel(BG_IMAGE_PATH);
        bgPanel.setLayout(new BorderLayout(12, 12));
        setContentPane(bgPanel);
    }

    private void initComponents() {
        // ================= 1. HEADER & DASHBOARD STATS =================
        JPanel topContainer = new JPanel(new BorderLayout(10, 12));
        topContainer.setOpaque(false);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(TRANSLUCENT_HEADER);
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Library Management System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("Faculty of Computers & Information — Created by Abdelrahman Ramadan Galal");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(new Color(203, 213, 225));

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(titleLabel);
        titleBox.add(subtitleLabel);
        headerPanel.add(titleBox, BorderLayout.WEST);

        // Live Stats Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        statsPanel.setOpaque(false);
        totalCountLabel = createStatCard(statsPanel, "TOTAL ITEMS", "0", new Color(51, 65, 85, 220));
        availableCountLabel = createStatCard(statsPanel, "AVAILABLE", "0", new Color(20, 83, 45, 220));
        borrowedCountLabel = createStatCard(statsPanel, "BORROWED", "0", new Color(120, 53, 15, 220));
        headerPanel.add(statsPanel, BorderLayout.EAST);

        topContainer.add(headerPanel, BorderLayout.NORTH);

        // ================= 2. TRANSLUCENT ADD ITEM FORM CARD =================
        JPanel formCard = new TranslucentPanel(TRANSLUCENT_WHITE);
        formCard.setLayout(new GridBagLayout());
        formCard.setBorder(BorderFactory.createCompoundBorder(
                new EmptyBorder(0, 15, 0, 15),
                BorderFactory.createTitledBorder(
                        new LineBorder(new Color(148, 163, 184), 1, true),
                        " Add New Library Item ",
                        TitledBorder.LEFT, TitledBorder.TOP,
                        new Font("Segoe UI", Font.BOLD, 13), PRIMARY_DARK
                )
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        typeCombo = new JComboBox<>(new String[]{"Book", "Magazine"});
        idField = new JTextField(10);
        titleField = new JTextField(16);
        extraField = new JTextField(14);
        extraLabel = new JLabel("Author:");
        JButton addButton = createStyledButton("+ Add Item", ACCENT_BLUE);

        typeCombo.addActionListener(e -> {
            boolean isBook = "Book".equals(typeCombo.getSelectedItem());
            extraLabel.setText(isBook ? "Author:" : "Issue #:");
        });

        gbc.gridy = 0; gbc.weightx = 0.15;
        gbc.gridx = 0; formCard.add(createFieldLabel("Item Type:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.15; formCard.add(createFieldLabel("Item ID:"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.30; formCard.add(createFieldLabel("Title:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.25; extraLabel.setFont(new Font("Segoe UI", Font.BOLD, 12)); formCard.add(extraLabel, gbc);
        gbc.gridx = 4; gbc.weightx = 0.15; formCard.add(new JLabel(""), gbc);

        gbc.gridy = 1;
        gbc.gridx = 0; formCard.add(typeCombo, gbc);
        gbc.gridx = 1; formCard.add(idField, gbc);
        gbc.gridx = 2; formCard.add(titleField, gbc);
        gbc.gridx = 3; formCard.add(extraField, gbc);
        gbc.gridx = 4; formCard.add(addButton, gbc);

        topContainer.add(formCard, BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        // ================= 3. CENTER: SEARCH & TRANSLUCENT JLIST =================
        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(0, 15, 0, 15));

        // Search & Filter Bar
        JPanel filterBar = new TranslucentPanel(TRANSLUCENT_WHITE);
        filterBar.setLayout(new BorderLayout(10, 0));
        filterBar.setBorder(new EmptyBorder(8, 12, 8, 12));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 32));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(148, 163, 184), 1, true),
                new EmptyBorder(4, 10, 4, 10)
        ));

        JPanel searchLeft = new JPanel(new BorderLayout(8, 0));
        searchLeft.setOpaque(false);
        JLabel searchLbl = new JLabel("Search Inventory:");
        searchLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchLbl.setForeground(PRIMARY_DARK);
        searchLeft.add(searchLbl, BorderLayout.WEST);
        searchLeft.add(searchField, BorderLayout.CENTER);

        filterCombo = new JComboBox<>(new String[]{"All Items", "Available Only", "Borrowed Only", "Books Only", "Magazines Only"});
        filterCombo.setPreferredSize(new Dimension(160, 32));

        filterBar.add(searchLeft, BorderLayout.CENTER);
        filterBar.add(filterCombo, BorderLayout.EAST);
        centerPanel.add(filterBar, BorderLayout.NORTH);

        // Custom Rendered JList
        itemList = new JList<>(listModel);
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemList.setCellRenderer(new LibraryItemRenderer());
        itemList.setFixedCellHeight(44);
        itemList.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(itemList);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(new LineBorder(new Color(255, 255, 255, 180), 1, true));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // ================= 4. BOTTOM: TRANSLUCENT ACTION TOOLBAR =================
        JPanel bottomPanel = new TranslucentPanel(new Color(15, 23, 42, 215));
        bottomPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 12));

        JButton borrowButton = createStyledButton("Borrow Selected", SUCCESS_GREEN);
        JButton returnButton = createStyledButton("Return Item", ACCENT_BLUE);
        JButton calcFeeButton = createStyledButton("Calculate Late Fee", WARNING_AMBER);
        JButton deleteButton = createStyledButton("Delete Item", DANGER_RED);

        bottomPanel.add(borrowButton);
        bottomPanel.add(returnButton);
        bottomPanel.add(calcFeeButton);
        bottomPanel.add(deleteButton);

        add(bottomPanel, BorderLayout.SOUTH);

        // ================= 5. EVENT LISTENERS =================
        addButton.addActionListener(e -> addItem());
        borrowButton.addActionListener(e -> borrowItem());
        returnButton.addActionListener(e -> returnItem());
        calcFeeButton.addActionListener(e -> calculateFeeOnly());
        deleteButton.addActionListener(e -> deleteItem());

        filterCombo.addActionListener(e -> applyFilters());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilters(); }
            public void removeUpdate(DocumentEvent e) { applyFilters(); }
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
    }

    // ================= CUSTOM BACKGROUND & TRANSLUCENT PANELS =================
    private static class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                backgroundImage = new ImageIcon(imagePath).getImage();
            } else if (getClass().getResource("/" + imagePath) != null) {
                backgroundImage = new ImageIcon(getClass().getResource("/" + imagePath)).getImage();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            if (backgroundImage != null) {
                g2d.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                // Subtle dark tint over background so cards pop cleanly
                g2d.setColor(new Color(15, 23, 42, 95));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            } else {
                // Fallback gradient if image file isn't found
                GradientPaint gp = new GradientPaint(0, 0, new Color(30, 41, 59), getWidth(), getHeight(), new Color(71, 85, 105));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
            g2d.dispose();
        }
    }

    private static class TranslucentPanel extends JPanel {
        private final Color bgColor;

        public TranslucentPanel(Color bgColor) {
            this.bgColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(bgColor);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    // ================= HELPER UI BUILDERS =================
    private JLabel createStatCard(JPanel parent, String title, String initialValue, Color bg) {
        JPanel card = new TranslucentPanel(bg);
        card.setLayout(new GridLayout(2, 1));
        card.setBorder(new EmptyBorder(6, 14, 6, 14));

        JLabel valLabel = new JLabel(initialValue, SwingConstants.CENTER);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        valLabel.setForeground(Color.WHITE);

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLbl.setForeground(new Color(226, 232, 240));

        card.add(valLabel);
        card.add(titleLbl);
        parent.add(card);
        return valLabel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 18, 8, 18));
        return btn;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(PRIMARY_DARK);
        return lbl;
    }

    // ================= CORE LOGIC & FILE PERSISTENCE =================
    private void seedSampleData() {
        allItems.add(new Book("B101", "Clean Code", "Robert C. Martin"));
        allItems.add(new Book("B102", "Effective Java", "Joshua Bloch"));
        allItems.add(new Magazine("M201", "National Geographic", 145));
        Magazine m2 = new Magazine("M202", "IEEE Spectrum", 88);
        m2.borrow("Ahmed Ali");
        allItems.add(m2);
        applyFilters();
    }

    private void saveToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            for (LibraryItem item : allItems) {
                if (item instanceof Book book) {
                    writer.println("BOOK|" + book.getId() + "|" + book.getTitle() + "|"
                            + book.getAuthor() + "|" + book.isBorrowed() + "|" + book.getBorrowerName());
                } else if (item instanceof Magazine mag) {
                    writer.println("MAGAZINE|" + mag.getId() + "|" + mag.getTitle() + "|"
                            + mag.getIssueNumber() + "|" + mag.isBorrowed() + "|" + mag.getBorrowerName());
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving data: " + e.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            seedSampleData();
            saveToFile();
            return;
        }

        allItems.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 6) continue;

                String type = parts[0];
                String id = parts[1];
                String title = parts[2];
                String extra = parts[3];
                boolean borrowed = Boolean.parseBoolean(parts[4]);
                String borrowerName = parts[5];

                LibraryItem item;
                if ("BOOK".equals(type)) {
                    item = new Book(id, title, extra);
                } else {
                    item = new Magazine(id, title, Integer.parseInt(extra));
                }

                if (borrowed) {
                    item.borrow(borrowerName);
                }
                allItems.add(item);
            }
            applyFilters();
        } catch (Exception e) {
            seedSampleData();
        }
    }

    private void applyFilters() {
        String query = searchField.getText().trim().toLowerCase();
        String filter = (String) filterCombo.getSelectedItem();

        filteredItems.clear();
        listModel.clear();

        int availableCount = 0;
        int borrowedCount = 0;

        for (LibraryItem item : allItems) {
            if (item.isBorrowed()) borrowedCount++;
            else availableCount++;

            boolean matchesFilter = switch (filter) {
                case "Available Only" -> !item.isBorrowed();
                case "Borrowed Only" -> item.isBorrowed();
                case "Books Only" -> item instanceof Book;
                case "Magazines Only" -> item instanceof Magazine;
                default -> true;
            };

            boolean matchesSearch = query.isEmpty() || item.getDetails().toLowerCase().contains(query);

            if (matchesFilter && matchesSearch) {
                filteredItems.add(item);
                listModel.addElement(item);
            }
        }

        totalCountLabel.setText(String.valueOf(allItems.size()));
        availableCountLabel.setText(String.valueOf(availableCount));
        borrowedCountLabel.setText(String.valueOf(borrowedCount));
    }

    private void addItem() {
        String type = (String) typeCombo.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String extra = extraField.getText();

        for (LibraryItem existing : allItems) {
            if (existing.getId().equalsIgnoreCase(id.trim())) {
                JOptionPane.showMessageDialog(this, "An item with ID '" + id.trim() + "' already exists!", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            LibraryItem newItem;
            if ("Book".equals(type)) {
                newItem = new Book(id, title, extra);
            } else {
                int issueNumber = Integer.parseInt(extra.trim());
                newItem = new Magazine(id, title, issueNumber);
            }

            allItems.add(newItem);
            applyFilters();
            saveToFile();

            idField.setText("");
            titleField.setText("");
            extraField.setText("");
            JOptionPane.showMessageDialog(this, type + " added to library successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Issue number must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private LibraryItem getSelectedItem() {
        LibraryItem selected = itemList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Please select an item from the list first.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
        return selected;
    }

    private void borrowItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;

        if (selected.isBorrowed()) {
            JOptionPane.showMessageDialog(this,
                    "This item is currently borrowed by: " + selected.getBorrowerName(),
                    "Item Unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String borrower = JOptionPane.showInputDialog(this,
                "Borrowing: " + selected.getTitle() + "\nEnter borrower's full name:",
                "Borrow Item", JOptionPane.QUESTION_MESSAGE);

        if (borrower != null && !borrower.trim().isEmpty()) {
            selected.borrow(borrower.trim());
            applyFilters();
            saveToFile();
            JOptionPane.showMessageDialog(this, "Item checked out to " + borrower.trim() + "!", "Checked Out", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void returnItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;

        if (!selected.isBorrowed()) {
            JOptionPane.showMessageDialog(this, "This item is already in the library (not borrowed).", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String daysStr = JOptionPane.showInputDialog(this,
                "Returning: " + selected.getTitle() + " (Borrowed by " + selected.getBorrowerName() + ")\nEnter days late (0 if returned on time):",
                "0");

        if (daysStr != null) {
            try {
                int daysLate = Integer.parseInt(daysStr.trim());
                if (daysLate < 0) {
                    JOptionPane.showMessageDialog(this, "Days late cannot be negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double fee = selected.calculateLateFee(daysLate);
                selected.giveBack();
                applyFilters();
                saveToFile();

                String msg = fee > 0
                        ? String.format("Item returned successfully!\nLate Fee Due: $%.2f (%d days late)", fee, daysLate)
                        : "Item returned on time! No late fees.";
                JOptionPane.showMessageDialog(this, msg, "Return Summary", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid whole number.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void calculateFeeOnly() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;

        String daysStr = JOptionPane.showInputDialog(this,
                "Simulate late fee for: " + selected.getTitle() + "\nEnter number of days late:",
                "Late Fee Estimator", JOptionPane.QUESTION_MESSAGE);

        if (daysStr != null) {
            try {
                int daysLate = Integer.parseInt(daysStr.trim());
                if (daysLate < 0) {
                    JOptionPane.showMessageDialog(this, "Days late cannot be negative.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double fee = selected.calculateLateFee(daysLate);
                String itemType = (selected instanceof Book) ? "Book ($2.00/day)" : "Magazine ($1.00/day)";
                JOptionPane.showMessageDialog(this,
                        String.format("Item: %s\nRate: %s\nDays Late: %d\nTotal Late Fee: $%.2f",
                                selected.getTitle(), itemType, daysLate, fee),
                        "Late Fee Calculation", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;

        if (selected.isBorrowed()) {
            JOptionPane.showMessageDialog(this,
                    "Cannot delete an item while it is borrowed! Please return it first.",
                    "Action Blocked", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently remove:\n" + selected.getDetails() + "?",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            allItems.remove(selected);
            applyFilters();
            saveToFile();
        }
    }

    // ================= CUSTOM TRANSLUCENT LIST CELL RENDERER =================
    private static class LibraryItemRenderer extends JPanel implements ListCellRenderer<LibraryItem> {
        private final JLabel detailsLabel = new JLabel();
        private final JLabel statusBadge = new JLabel();

        public LibraryItemRenderer() {
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, new Color(203, 213, 225, 160)),
                    new EmptyBorder(8, 12, 8, 12)
            ));

            detailsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            statusBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
            statusBadge.setOpaque(true);
            statusBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

            add(detailsLabel, BorderLayout.CENTER);
            add(statusBadge, BorderLayout.EAST);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(getBackground());
            g2d.fillRect(0, 0, getWidth(), getHeight());
            g2d.dispose();
            super.paintComponent(g);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends LibraryItem> list, LibraryItem item,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            String fullDetails = item.getDetails();
            int lastPipe = fullDetails.lastIndexOf("|");
            String mainText = (lastPipe != -1) ? fullDetails.substring(0, lastPipe).trim() : fullDetails;

            detailsLabel.setText(mainText);

            if (item.isBorrowed()) {
                statusBadge.setText("BORROWED (" + item.getBorrowerName() + ")");
                statusBadge.setBackground(new Color(254, 226, 226));
                statusBadge.setForeground(new Color(185, 28, 28));
            } else {
                statusBadge.setText("AVAILABLE");
                statusBadge.setBackground(new Color(220, 252, 231));
                statusBadge.setForeground(new Color(21, 128, 61));
            }

            if (isSelected) {
                setBackground(new Color(219, 234, 254, 245));
                detailsLabel.setForeground(PRIMARY_DARK);
            } else {
                setBackground(index % 2 == 0 ? new Color(255, 255, 255, 220) : new Color(248, 250, 252, 210));
                detailsLabel.setForeground(new Color(15, 23, 42));
            }

            return this;
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new LibraryGUI().setVisible(true));
    }
    
}