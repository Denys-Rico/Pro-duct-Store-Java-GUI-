/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Admin;
import MyPackage.Login;
import config.config;
import java.awt.Color;
import java.awt.GridLayout;
import java.sql.*;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 *
 * @author chedg
 */
public class AdminManage extends javax.swing.JFrame {

    
    DefaultTableModel model;
    /**
     * Creates new form AdminManage
     */
    public AdminManage() {

        if (config.Session.userId == 0) {
        JOptionPane.showMessageDialog(
            null,
            "You need to login first!",
            "Access Denied",
            JOptionPane.WARNING_MESSAGE
        );
        new Login().setVisible(true);
        return; 
        }   
        
        initComponents();
        loadProducts();
    }

    
    Color logout_color = new Color(188,32,32);
    Color logout_color2 = new Color(218,42,42);
    Color Users_color = new Color(255,204,51);
    Color Users_color2 = new Color(255,153,51);
    Color Home_color = new Color(255,204,51);
    Color Home_color2 = new Color(255,153,51);
    Color setting_color = new Color(255,204,51);
    Color setting_color2 = new Color(255,153,51);
    Color Manage_color = new Color(255,204,51);
    Color Manage_color2 = new Color(255,153,51);
    
    private void loadProducts() {

    model = new DefaultTableModel();
    model.setColumnIdentifiers(new String[]{
        "ID", "Code", "Name", "Category", "Price", "Stock", "Status"
    });

    utable.setModel(model);

    try (Connection con = config.connectDB();
         PreparedStatement pst = con.prepareStatement("SELECT * FROM tbl_products");
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("product_id"),
                rs.getString("product_code"),
                rs.getString("product_name"),
                rs.getString("category"),
                rs.getDouble("price"),
                rs.getInt("stock"),
                rs.getString("status")
            });
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Failed to load products.");
    }
}
    
   private void addProduct() {

    // Create fields
    JTextField codeField = new JTextField();
    JTextField nameField = new JTextField();
    JTextField categoryField = new JTextField();
    JTextField priceField = new JTextField();
    JTextField stockField = new JTextField();

    JPanel panel = new JPanel(new GridLayout(0,1));

    panel.add(new JLabel("Product Code:"));
    panel.add(codeField);

    panel.add(new JLabel("Product Name:"));
    panel.add(nameField);

    panel.add(new JLabel("Category:"));
    panel.add(categoryField);

    panel.add(new JLabel("Price:"));
    panel.add(priceField);

    panel.add(new JLabel("Stock:"));
    panel.add(stockField);

    int result = JOptionPane.showConfirmDialog(
            this,
            panel,
            "Add New Product",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
    );

    if (result == JOptionPane.OK_OPTION) {

        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        String category = categoryField.getText().trim();
        String priceText = priceField.getText().trim();
        String stockText = stockField.getText().trim();

        // Basic validation
        if (code.isEmpty() || name.isEmpty() || category.isEmpty()
                || priceText.isEmpty() || stockText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        try {
            double price = Double.parseDouble(priceText);
            int stock = Integer.parseInt(stockText);

            Connection con = config.connectDB();
            String sql = "INSERT INTO tbl_products "
                    + "(product_code, product_name, category, price, stock, status) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement pst = con.prepareStatement(sql);
            pst.setString(1, code);
            pst.setString(2, name);
            pst.setString(3, category);
            pst.setDouble(4, price);
            pst.setInt(5, stock);

            // Auto status
            pst.setString(6, stock > 0 ? "Available" : "Unavailable");

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product added successfully!");

            con.close();

            loadProducts(); // refresh table

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Price and Stock must be numbers!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error adding product: " + e.getMessage());
        }
    }
}    
   
    private void editProduct() {

    int row = utable.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select a product first.");
        return;
    }

    int id = (int) utable.getValueAt(row, 0);

    String newPrice = JOptionPane.showInputDialog("New Price:");
    String newStock = JOptionPane.showInputDialog("New Stock:");

    try {
        double price = Double.parseDouble(newPrice);
        int stock = Integer.parseInt(newStock);

        try (Connection con = config.connectDB();
             PreparedStatement pst = con.prepareStatement(
                 "UPDATE tbl_products SET price=?, stock=? WHERE product_id=?")) {

            pst.setDouble(1, price);
            pst.setInt(2, stock);
            pst.setInt(3, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Updated!");
            loadProducts();
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Invalid Input!");
    }
}
    
    private void disableProduct() {

    int row = utable.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select product first.");
        return;
    }

    int id = (int) utable.getValueAt(row, 0);

    try (Connection con = config.connectDB();
         PreparedStatement pst = con.prepareStatement(
             "UPDATE tbl_products SET status='Unavailable' WHERE product_id=?")) {

        pst.setInt(1, id);
        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Product Disabled!");
        loadProducts();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error!");
    }
}
    
    private void loadTransactions() {

    model = new DefaultTableModel();
    model.setColumnIdentifiers(new String[]{
        "Transaction ID", "Users ID", "Total", "Date"
    });

    utable.setModel(model);

    try (Connection con = config.connectDB();
         PreparedStatement pst = con.prepareStatement(
             "SELECT * FROM tbl_transactions ORDER BY transaction_date DESC");
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("transaction_id"),
                rs.getInt("cashier_id"),
                rs.getDouble("total_amount"),
                rs.getString("transaction_date")
            });
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Failed to load transactions.");
    }
}
    
    private void filterTransactions(String from, String to) {

    model = new DefaultTableModel();
    model.setColumnIdentifiers(new String[]{
        "Transaction ID", "Cashier", "Total", "Date"
    });

    utable.setModel(model);

    try (Connection con = config.connectDB();
         PreparedStatement pst = con.prepareStatement(
             "SELECT * FROM tbl_transactions WHERE date(transaction_date) BETWEEN ? AND ?")) {

        pst.setString(1, from);
        pst.setString(2, to);

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getInt("transaction_id"),
                rs.getInt("cashier_id"),
                rs.getDouble("total_amount"),
                rs.getString("transaction_date")
            });
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Filter failed.");
    }
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        utable = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        Users = new javax.swing.JPanel();
        userpanel = new javax.swing.JLabel();
        Home = new javax.swing.JPanel();
        home = new javax.swing.JLabel();
        settings = new javax.swing.JPanel();
        userpanel1 = new javax.swing.JLabel();
        Logout = new javax.swing.JPanel();
        userpanel2 = new javax.swing.JLabel();
        manage = new javax.swing.JPanel();
        Manage = new javax.swing.JLabel();
        btnViewTrans = new javax.swing.JButton();
        btnAdd = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnDisable = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(88, 158, 86));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        utable.setAutoCreateRowSorter(true);
        utable.setFont(new java.awt.Font("Yu Gothic Medium", 1, 16)); // NOI18N
        utable.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        utable.setAutoscrolls(false);
        utable.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane1.setViewportView(utable);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 180, 880, 310));

        jPanel2.setBackground(new java.awt.Color(255, 204, 51));

        jLabel5.setBackground(new java.awt.Color(255, 255, 255));
        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-x-button-40.png"))); // NOI18N
        jLabel5.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jLabel5.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jLabel5MouseClicked(evt);
            }
        });

        jLabel3.setBackground(new java.awt.Color(255, 255, 255));
        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-shopping-cart-100.png"))); // NOI18N
        jLabel3.setText("PRO-DUCT STORE");
        jLabel3.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 801, Short.MAX_VALUE)
                .addComponent(jLabel5)
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel1.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1140, 110));

        jPanel7.setBackground(new java.awt.Color(255, 153, 51));
        jPanel7.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Admin Dashboard");
        jPanel7.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 500, 173, 20));

        Users.setBackground(new java.awt.Color(255, 153, 51));
        Users.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                UsersMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                UsersMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                UsersMouseExited(evt);
            }
        });

        userpanel.setBackground(new java.awt.Color(255, 255, 255));
        userpanel.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        userpanel.setForeground(new java.awt.Color(255, 255, 255));
        userpanel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-user-48.png"))); // NOI18N
        userpanel.setText("Users");
        userpanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userpanelMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                userpanelMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                userpanelMouseExited(evt);
            }
        });

        javax.swing.GroupLayout UsersLayout = new javax.swing.GroupLayout(Users);
        Users.setLayout(UsersLayout);
        UsersLayout.setHorizontalGroup(
            UsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(UsersLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(userpanel, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(42, Short.MAX_VALUE))
        );
        UsersLayout.setVerticalGroup(
            UsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(userpanel, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(Users, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 160, 190, 70));

        Home.setBackground(new java.awt.Color(255, 153, 51));
        Home.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                HomeMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                HomeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                HomeMouseExited(evt);
            }
        });

        home.setBackground(new java.awt.Color(255, 255, 255));
        home.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        home.setForeground(new java.awt.Color(255, 255, 255));
        home.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-home-48.png"))); // NOI18N
        home.setText("Home");
        home.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                homeMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                homeMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                homeMouseExited(evt);
            }
        });

        javax.swing.GroupLayout HomeLayout = new javax.swing.GroupLayout(Home);
        Home.setLayout(HomeLayout);
        HomeLayout.setHorizontalGroup(
            HomeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HomeLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(home, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(42, Short.MAX_VALUE))
        );
        HomeLayout.setVerticalGroup(
            HomeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(home, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(Home, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 190, 70));

        settings.setBackground(new java.awt.Color(255, 153, 51));
        settings.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                settingsMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                settingsMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                settingsMouseExited(evt);
            }
        });

        userpanel1.setBackground(new java.awt.Color(255, 153, 51));
        userpanel1.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        userpanel1.setForeground(new java.awt.Color(255, 255, 255));
        userpanel1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-settings-48.png"))); // NOI18N
        userpanel1.setText("Settings");
        userpanel1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userpanel1MouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                userpanel1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                userpanel1MouseExited(evt);
            }
        });

        javax.swing.GroupLayout settingsLayout = new javax.swing.GroupLayout(settings);
        settings.setLayout(settingsLayout);
        settingsLayout.setHorizontalGroup(
            settingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(settingsLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(userpanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );
        settingsLayout.setVerticalGroup(
            settingsLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(userpanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(settings, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 420, 190, 70));

        Logout.setBackground(new java.awt.Color(188, 32, 32));
        Logout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LogoutMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                LogoutMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                LogoutMouseExited(evt);
            }
        });

        userpanel2.setBackground(new java.awt.Color(255, 255, 255));
        userpanel2.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        userpanel2.setForeground(new java.awt.Color(255, 255, 255));
        userpanel2.setText("Log out");
        userpanel2.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                userpanel2MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                userpanel2MouseExited(evt);
            }
        });

        javax.swing.GroupLayout LogoutLayout = new javax.swing.GroupLayout(Logout);
        Logout.setLayout(LogoutLayout);
        LogoutLayout.setHorizontalGroup(
            LogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LogoutLayout.createSequentialGroup()
                .addContainerGap(55, Short.MAX_VALUE)
                .addComponent(userpanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50))
        );
        LogoutLayout.setVerticalGroup(
            LogoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(userpanel2, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(Logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 340, 190, 70));

        manage.setBackground(new java.awt.Color(255, 153, 51));
        manage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                manageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                manageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                manageMouseExited(evt);
            }
        });

        Manage.setBackground(new java.awt.Color(255, 255, 255));
        Manage.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        Manage.setForeground(new java.awt.Color(255, 255, 255));
        Manage.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-product-40.png"))); // NOI18N
        Manage.setText("Manage");
        Manage.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ManageMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ManageMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                ManageMouseExited(evt);
            }
        });

        javax.swing.GroupLayout manageLayout = new javax.swing.GroupLayout(manage);
        manage.setLayout(manageLayout);
        manageLayout.setHorizontalGroup(
            manageLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(manageLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addComponent(Manage, javax.swing.GroupLayout.DEFAULT_SIZE, 137, Short.MAX_VALUE)
                .addContainerGap())
        );
        manageLayout.setVerticalGroup(
            manageLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(manageLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addComponent(Manage, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel7.add(manage, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 250, 190, 70));

        jPanel1.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 70, 190, 530));

        btnViewTrans.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        btnViewTrans.setText("TRANSACTIONS");
        btnViewTrans.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnViewTransActionPerformed(evt);
            }
        });
        jPanel1.add(btnViewTrans, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 510, 190, 70));

        btnAdd.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        btnAdd.setText("ADD");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });
        jPanel1.add(btnAdd, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 510, 90, 70));

        btnEdit.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        btnEdit.setText("EDIT");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });
        jPanel1.add(btnEdit, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 510, 120, 70));

        btnDisable.setFont(new java.awt.Font("Rockwell", 1, 18)); // NOI18N
        btnDisable.setText("DISABLE");
        btnDisable.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDisableActionPerformed(evt);
            }
        });
        jPanel1.add(btnDisable, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 510, 120, 70));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1140, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 620, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jLabel5MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jLabel5MouseClicked
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_jLabel5MouseClicked

    private void userpanelMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanelMouseEntered
        // TODO add your handling code here:

    }//GEN-LAST:event_userpanelMouseEntered

    private void userpanelMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanelMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_userpanelMouseExited

    private void UsersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersMouseEntered
        // TODO add your handling code here:
        Users.setBackground(Users_color);
    }//GEN-LAST:event_UsersMouseEntered

    private void UsersMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersMouseExited
        // TODO add your handling code here:
        Users.setBackground(Users_color2);
    }//GEN-LAST:event_UsersMouseExited

    private void homeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_homeMouseClicked
        // TODO add your handling code here:
        new AdminHome().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_homeMouseClicked

    private void homeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_homeMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_homeMouseEntered

    private void homeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_homeMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_homeMouseExited

    private void HomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_HomeMouseClicked
        // TODO add your handling code here:

        AdminHome hm = new AdminHome();
        hm.setVisible(true);
        hm.pack();
        hm.setLocationRelativeTo(null);
        hm.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.dispose();

    }//GEN-LAST:event_HomeMouseClicked

    private void HomeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_HomeMouseEntered
        // TODO add your handling code here:
        Home.setBackground(Home_color);
    }//GEN-LAST:event_HomeMouseEntered

    private void HomeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_HomeMouseExited
        // TODO add your handling code here:
        Home.setBackground(Home_color2);
    }//GEN-LAST:event_HomeMouseExited

    private void userpanel1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanel1MouseClicked
        // TODO add your handling code here:
        new AdminProfile().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userpanel1MouseClicked

    private void userpanel1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanel1MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_userpanel1MouseEntered

    private void userpanel1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanel1MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_userpanel1MouseExited

    private void settingsMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseClicked
        // TODO add your handling code here:
        new AdminProfile().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_settingsMouseClicked

    private void settingsMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseEntered
        // TODO add your handling code here:
        settings.setBackground(setting_color);
    }//GEN-LAST:event_settingsMouseEntered

    private void settingsMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_settingsMouseExited
        // TODO add your handling code here:
        settings.setBackground(setting_color2);
    }//GEN-LAST:event_settingsMouseExited

    private void userpanel2MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanel2MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_userpanel2MouseEntered

    private void userpanel2MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanel2MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_userpanel2MouseExited

    private void LogoutMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LogoutMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_LogoutMouseClicked

    private void LogoutMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LogoutMouseEntered
        // TODO add your handling code here:
        Logout.setBackground(logout_color);
    }//GEN-LAST:event_LogoutMouseEntered

    private void LogoutMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_LogoutMouseExited
        // TODO add your handling code here:
        Logout.setBackground(logout_color2);
    }//GEN-LAST:event_LogoutMouseExited

    private void ManageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManageMouseClicked
        // TODO add your handling code here:
        
        loadProducts();
    }//GEN-LAST:event_ManageMouseClicked

    private void ManageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManageMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_ManageMouseEntered

    private void ManageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_ManageMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_ManageMouseExited

    private void manageMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_manageMouseEntered
        // TODO add your handling code here:
        manage.setBackground(Manage_color);
    }//GEN-LAST:event_manageMouseEntered

    private void manageMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_manageMouseExited
        // TODO add your handling code here:
        manage.setBackground(Manage_color2);
    }//GEN-LAST:event_manageMouseExited

    private void btnViewTransActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnViewTransActionPerformed
        // TODO add your handling code here:
        loadTransactions();
    }//GEN-LAST:event_btnViewTransActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
        // TODO add your handling code here:
       addProduct();
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
        editProduct();
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnDisableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDisableActionPerformed
        // TODO add your handling code here:
        disableProduct();
    }//GEN-LAST:event_btnDisableActionPerformed

    private void UsersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersMouseClicked
        // TODO add your handling code here:
        
        new AdminDashboard().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_UsersMouseClicked

    private void userpanelMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanelMouseClicked
        // TODO add your handling code here:
        new AdminDashboard().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userpanelMouseClicked

    private void manageMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_manageMouseClicked
        // TODO add your handling code here:
        new AdminManage().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_manageMouseClicked

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AdminManage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AdminManage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AdminManage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AdminManage.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AdminManage().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Home;
    private javax.swing.JPanel Logout;
    private javax.swing.JLabel Manage;
    private javax.swing.JPanel Users;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDisable;
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnViewTrans;
    private javax.swing.JLabel home;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JPanel manage;
    private javax.swing.JPanel settings;
    private javax.swing.JLabel userpanel;
    private javax.swing.JLabel userpanel1;
    private javax.swing.JLabel userpanel2;
    private javax.swing.JTable utable;
    // End of variables declaration//GEN-END:variables
}
