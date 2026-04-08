/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Customers;

import CartItems.CartItem;
import MyPackage.Login;
import config.config;
import java.awt.Color;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class CustomerProducts extends javax.swing.JFrame {

    ArrayList<CartItem> cartList = new ArrayList<>();
    DefaultTableModel cartModel;
    DefaultTableModel productModel;

    
    Color logout_color = new Color(188,32,32);
    Color logout_color2 = new Color(218,42,42);
    Color Users_color = new Color(255, 204, 51);
    Color Users_color2 = new Color(255, 153, 51);
    Color Home_color = new Color(255, 204, 51);
    Color Home_color2 = new Color(255, 153, 51);
    Color Home1_color = new Color(255, 204, 51);
    Color Home1_color2 = new Color(255, 153, 51);

    public CustomerProducts() {
        if (config.Session.userId == 0) {
            JOptionPane.showMessageDialog(null, "You need to login first!", "Access Denied", JOptionPane.WARNING_MESSAGE);
            new Login().setVisible(true);
            dispose();
            return;
        }

              initComponents();

        cartModel = (DefaultTableModel) Cart.getModel();
        cartModel.setRowCount(0);
        
        Cart.setFillsViewportHeight(false);
        Cart.setBackground(Color.WHITE);
        productModel = (DefaultTableModel) Products.getModel();

        Products.addMouseListener(new java.awt.event.MouseAdapter() {
    public void mouseClicked(java.awt.event.MouseEvent evt) {
        if (evt.getClickCount() == 2) { // Double click
            addToCart();
            
        }
    }
});
        
        loadProducts(); // Load all products from DB
    }

    // ====================== Load Products ======================
    private void loadProducts() {
    productModel.setRowCount(0);

    try (Connection con = config.connectDB();
         PreparedStatement pst = con.prepareStatement(
             "SELECT product_id, product_name, price, stock FROM tbl_products WHERE stock > 0");
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
            productModel.addRow(new Object[]{
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("price"),
                    rs.getInt("stock")
            });
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Failed to load products!");
    }
}

    // ====================== Refresh Cart Table ======================
    private void refreshCartTable() {

    cartModel.setRowCount(0);   // ✅ CLEAR TABLE FIRST

    double total = 0;

    for (CartItem item : cartList) {
        Object[] row = {
            item.getProductName(),
            item.getPrice(),
            item.getQuantity(),
            item.getSubtotal()
        };
        cartModel.addRow(row);
        total += item.getSubtotal();
    }

    jLabel1.setText("Total Amount : " + total);
}

    // ====================== Add to Cart ======================
   private void addToCart() {

    int row = Products.getSelectedRow();

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select a product first!");
        return;
    }

    int id = (int) productModel.getValueAt(row, 0);
    String name = (String) productModel.getValueAt(row, 1);
    double price = (double) productModel.getValueAt(row, 2);
    int stock = (int) productModel.getValueAt(row, 3);

    String input = JOptionPane.showInputDialog(this, "Enter quantity:");

    if (input == null) return;

    int qty;

    try {
        qty = Integer.parseInt(input);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Invalid number!");
        return;
    }

    if (qty <= 0) {
        JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!");
        return;
    }

    if (qty > stock) {
        JOptionPane.showMessageDialog(this, "Not enough stock!");
        return;
    }

    // Check if already in cart
    for (CartItem item : cartList) {
        if (item.getProductId() == id) {

            int newQty = item.getQuantity() + qty;

            if (newQty > stock) {
                JOptionPane.showMessageDialog(this, "Not enough stock!");
                return;
            }

            item.setQuantity(newQty);
            refreshCartTable();
            return;
        }
    }

    cartList.add(new CartItem(id, name, price, qty));
    refreshCartTable();
}

    
    private void removeFromCart() {

    int row = Cart.getSelectedRow();

    // Check if cart is empty
    if (cartList.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Cart is Empty!");
        return;
    }

    // Check if no row selected
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select an item to remove!");
        return;
    }

    // Extra safety check
    if (row >= cartList.size()) {
        JOptionPane.showMessageDialog(this, "Invalid selection!");
        return;
    }

    cartList.remove(row);
    refreshCartTable();

    JOptionPane.showMessageDialog(this, "Item removed from cart!");
}

    // ============= Edit ==========================
   private void editCartItem() {

    int row = Cart.getSelectedRow();

    if (cartList.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Cart is empty!");
        return;
    }

    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select an item to edit!");
        return;
    }

    CartItem item = cartList.get(row);

    String input = JOptionPane.showInputDialog(
            this,
            "Enter new quantity:",
            item.getQuantity()
    );

    if (input == null) return;

    int newQty;

    try {
        newQty = Integer.parseInt(input);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Invalid number!");
        return;
    }

    if (newQty <= 0) {
        JOptionPane.showMessageDialog(this, "Quantity must be greater than 0!");
        return;
    }

    // 🔥 Get actual stock from database
    try (Connection con = config.connectDB();
         PreparedStatement pst = con.prepareStatement(
                 "SELECT stock FROM tbl_products WHERE product_id = ?")) {

        pst.setInt(1, item.getProductId());
        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            int availableStock = rs.getInt("stock");

            if (newQty > availableStock) {
                JOptionPane.showMessageDialog(this, "Not enough stock available!");
                return;
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error checking stock!");
        return;
    }

    item.setQuantity(newQty);
    refreshCartTable();

    JOptionPane.showMessageDialog(this, "Cart updated successfully!");
}
    
    // ====================== Checkout ======================
   private void checkout() {

    if (cartList.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Cart is empty!");
        return;
    }

    Connection con = null;

    try {
        con = config.connectDB();
        con.setAutoCommit(false);

        double total = 0;
        for (CartItem item : cartList)
            total += item.getSubtotal();

        // Insert transaction
        PreparedStatement pst = con.prepareStatement(
                "INSERT INTO tbl_transactions (cashier_id, total_amount, transaction_date) VALUES (?, ?, datetime('now'))",
                Statement.RETURN_GENERATED_KEYS);

        pst.setInt(1, config.Session.userId);
        pst.setDouble(2, total);
        pst.executeUpdate();

        ResultSet rs = pst.getGeneratedKeys();
        int transactionId = 0;
        if (rs.next())
            transactionId = rs.getInt(1);

        for (CartItem item : cartList) {

            // Insert items
            PreparedStatement itemPst = con.prepareStatement(
                    "INSERT INTO tbl_transaction_items (transaction_id, product_id, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?)");

            itemPst.setInt(1, transactionId);
            itemPst.setInt(2, item.getProductId());
            itemPst.setInt(3, item.getQuantity());
            itemPst.setDouble(4, item.getPrice());
            itemPst.setDouble(5, item.getSubtotal());
            itemPst.executeUpdate();

            // Update stock
           // Update stock
            PreparedStatement stockPst = con.prepareStatement(
                    "UPDATE tbl_products SET stock = stock - ? WHERE product_id = ?");
            
          
            stockPst.setInt(1, item.getQuantity());
            stockPst.setInt(2, item.getProductId());
            stockPst.executeUpdate();

            // Set status to Unavailable if stock becomes 0
            PreparedStatement statusPst = con.prepareStatement(
                    "UPDATE tbl_products SET status = 'Unavailable' WHERE product_id = ? AND stock <= 0");
            
            statusPst.setInt(1, item.getProductId());
            statusPst.executeUpdate();
            
        }

        con.commit();

        cartList.clear();
        refreshCartTable();
        loadProducts();

        JOptionPane.showMessageDialog(this, "Checkout Successful!");

    } catch (Exception e) {
        try { if (con != null) con.rollback(); } catch (Exception ex) {}
        JOptionPane.showMessageDialog(this, "Checkout Failed!");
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
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        Users = new javax.swing.JPanel();
        userpanel = new javax.swing.JLabel();
        Home = new javax.swing.JPanel();
        home = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        Home1 = new javax.swing.JPanel();
        home1 = new javax.swing.JLabel();
        Logout = new javax.swing.JPanel();
        userpanel2 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        Cart = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        Products = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(88, 158, 86));
        jPanel1.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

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

        jLabel2.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Customer Dashboard");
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
        userpanel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-settings-48.png"))); // NOI18N
        userpanel.setText("Settings");
        userpanel.addMouseListener(new java.awt.event.MouseAdapter() {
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
                .addContainerGap()
                .addComponent(userpanel, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(27, Short.MAX_VALUE))
        );
        UsersLayout.setVerticalGroup(
            UsersLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(userpanel, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(Users, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 410, 190, 70));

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
                .addContainerGap()
                .addComponent(home, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(65, Short.MAX_VALUE))
        );
        HomeLayout.setVerticalGroup(
            HomeLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(home, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(Home, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 80, 190, 70));
        jPanel7.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 230, -1, 20));

        Home1.setBackground(new java.awt.Color(255, 153, 51));
        Home1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                Home1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                Home1MouseExited(evt);
            }
        });

        home1.setBackground(new java.awt.Color(255, 153, 51));
        home1.setFont(new java.awt.Font("Tahoma", 1, 20)); // NOI18N
        home1.setForeground(new java.awt.Color(255, 255, 255));
        home1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icon/icons8-product-40.png"))); // NOI18N
        home1.setText(" Products");
        home1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                home1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                home1MouseExited(evt);
            }
        });

        javax.swing.GroupLayout Home1Layout = new javax.swing.GroupLayout(Home1);
        Home1.setLayout(Home1Layout);
        Home1Layout.setHorizontalGroup(
            Home1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(Home1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(home1, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE)
                .addContainerGap())
        );
        Home1Layout.setVerticalGroup(
            Home1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(home1, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
        );

        jPanel7.add(Home1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 170, 190, 70));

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
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                userpanel2MouseClicked(evt);
            }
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

        jPanel7.add(Logout, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 330, -1, -1));

        jPanel1.add(jPanel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 70, 190, 530));

        Cart.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Product", "Price", "Quantity", "Subtotal"
            }
        ));
        jScrollPane1.setViewportView(Cart);

        jPanel1.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 140, 450, 330));

        jLabel1.setText("Total Amount :");
        jPanel1.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(240, 480, -1, -1));

        jButton1.setText("Checkout");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 560, -1, -1));

        jButton2.setText("Add to Cart");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 520, -1, -1));

        jButton3.setText("Clear Cart");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(210, 560, -1, -1));

        Products.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Id", "Product Name", "Price", "Stock"
            }
        ));
        jScrollPane2.setViewportView(Products);

        jPanel1.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 140, 470, 330));

        jButton4.setText("Remove Item");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });
        jPanel1.add(jButton4, new org.netbeans.lib.awtextra.AbsoluteConstraints(340, 520, -1, -1));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 1160, Short.MAX_VALUE)
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(0, 0, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 600, Short.MAX_VALUE)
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

    private void UsersMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersMouseClicked
        // TODO add your handling code here:
        new CustomerProfile().setVisible(true);
        this.dispose();

    }//GEN-LAST:event_UsersMouseClicked

    private void UsersMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersMouseEntered
        // TODO add your handling code here:
        Users.setBackground(Users_color);
    }//GEN-LAST:event_UsersMouseEntered

    private void UsersMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_UsersMouseExited
        // TODO add your handling code here:
        Users.setBackground(Users_color2);
    }//GEN-LAST:event_UsersMouseExited

    private void homeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_homeMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_homeMouseEntered

    private void homeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_homeMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_homeMouseExited

    private void HomeMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_HomeMouseEntered
        // TODO add your handling code here:
        Home.setBackground(Home_color);
    }//GEN-LAST:event_HomeMouseEntered

    private void HomeMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_HomeMouseExited
        // TODO add your handling code here:
        Home.setBackground(Home_color2);
    }//GEN-LAST:event_HomeMouseExited

    private void home1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_home1MouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_home1MouseEntered

    private void home1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_home1MouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_home1MouseExited

    private void Home1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_Home1MouseEntered
        // TODO add your handling code here:
        Home1.setBackground(Home1_color);
    }//GEN-LAST:event_Home1MouseEntered

    private void Home1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_Home1MouseExited
        // TODO add your handling code here:
        Home1.setBackground(Home1_color2);
    }//GEN-LAST:event_Home1MouseExited

    private void HomeMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_HomeMouseClicked
        // TODO add your handling code here:
        new CustomerDashboard().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_HomeMouseClicked

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        checkout();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    cartList.clear();
    refreshCartTable();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
        addToCart();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void userpanel2MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_userpanel2MouseClicked
        // TODO add your handling code here:
        new Login().setVisible(true);
        this.dispose();
    }//GEN-LAST:event_userpanel2MouseClicked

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

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
        
         removeFromCart();
    }//GEN-LAST:event_jButton4ActionPerformed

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
            java.util.logging.Logger.getLogger(CustomerProducts.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CustomerProducts.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CustomerProducts.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CustomerProducts.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CustomerProducts().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable Cart;
    private javax.swing.JPanel Home;
    private javax.swing.JPanel Home1;
    private javax.swing.JPanel Logout;
    private javax.swing.JTable Products;
    private javax.swing.JPanel Users;
    private javax.swing.JLabel home;
    private javax.swing.JLabel home1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel userpanel;
    private javax.swing.JLabel userpanel2;
    // End of variables declaration//GEN-END:variables
}
