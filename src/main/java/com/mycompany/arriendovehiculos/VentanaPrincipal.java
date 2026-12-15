/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.arriendovehiculos;

/**
 *
 * @author Victor Ahumada V
 */
public class VentanaPrincipal extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(VentanaPrincipal.class.getName());

    private final com.mycompany.arriendovehiculos.repository.ArriendoRepository repository
            = new com.mycompany.arriendovehiculos.repository.ArriendoRepository(
                    new com.mycompany.arriendovehiculos.dao.VehiculoDaoMySql(),
                    new com.mycompany.arriendovehiculos.dao.ClienteDaoMySql(),
                    new com.mycompany.arriendovehiculos.dao.ArriendoDaoSql()
            );
    private java.util.List<com.mycompany.arriendovehiculos.model.Arriendo> listaArriendos;
    private com.mycompany.arriendovehiculos.model.Arriendo arriendoSeleccionado = null;

    /**
     * Creates new form VentanaPrincipal
     */
    public VentanaPrincipal() {
        initComponents();
        setLocationRelativeTo(null);

        // Opciones del tipo de vehículo
        cbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"AUTO", "CAMIONETA", "MOTO"}));

        // Títulos de las columnas de cada tabla
        tblVehiculos.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"Patente", "Tipo", "Marca", "Modelo", "Año", "Valor/Día", "Disponible"}
        ));
        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"RUT", "Nombre", "Teléfono", "Licencia"}
        ));
        tblArriendos.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{},
                new String[]{"ID", "Cliente", "Vehículo", "Inicio", "Término", "Total", "Estado"}
        ));

        // Cómo se muestran Cliente y Vehículo en los ComboBox
        cbCliente.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof com.mycompany.arriendovehiculos.model.Cliente) {
                    com.mycompany.arriendovehiculos.model.Cliente c = (com.mycompany.arriendovehiculos.model.Cliente) value;
                    setText(c.getRut() + " - " + c.getNombre());
                }
                return this;
            }
        });

        cbVehiculo.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof com.mycompany.arriendovehiculos.model.Vehiculo) {
                    com.mycompany.arriendovehiculos.model.Vehiculo v = (com.mycompany.arriendovehiculos.model.Vehiculo) value;
                    setText(v.getPatente() + " - " + v.getMarca() + " " + v.getModelo());
                }
                return this;
            }
        });

        txtInicio.setText(java.time.LocalDate.now().toString());
        txtTermino.setText(java.time.LocalDate.now().plusDays(1).toString());
        cargarDatos();

        configurarFiltro(tblVehiculos, txtBuscarVehiculo);
        configurarFiltro(tblClientes, txtBuscarCliente);
        configurarFiltro(tblArriendos, txtBuscarArriendo);
    }

    private void cargarDatos() {
        java.util.List<com.mycompany.arriendovehiculos.model.Vehiculo> vehiculos = repository.listarVehiculos();
        java.util.List<com.mycompany.arriendovehiculos.model.Cliente> clientes = repository.listarClientes();
        listaArriendos = repository.listarArriendos();

        javax.swing.table.DefaultTableModel modeloVehiculos = (javax.swing.table.DefaultTableModel) tblVehiculos.getModel();
        modeloVehiculos.setRowCount(0);
        cbVehiculo.removeAllItems();
        for (com.mycompany.arriendovehiculos.model.Vehiculo v : vehiculos) {
            modeloVehiculos.addRow(new Object[]{
                v.getPatente(), v.getTipo(), v.getMarca(), v.getModelo(),
                v.getAnio(), "$" + v.getValorBaseDia(), v.isDisponible() ? "Sí" : "No"
            });
            cbVehiculo.addItem(v);
        }

        javax.swing.table.DefaultTableModel modeloClientes = (javax.swing.table.DefaultTableModel) tblClientes.getModel();
        modeloClientes.setRowCount(0);
        cbCliente.removeAllItems();
        for (com.mycompany.arriendovehiculos.model.Cliente c : clientes) {
            modeloClientes.addRow(new Object[]{
                c.getRut(), c.getNombre(), c.getTelefono(),
                c.isLicenciaVigente() ? "Vigente" : "Vencida"
            });
            cbCliente.addItem(c);
        }

        javax.swing.table.DefaultTableModel modeloArriendos = (javax.swing.table.DefaultTableModel) tblArriendos.getModel();
        modeloArriendos.setRowCount(0);
        for (com.mycompany.arriendovehiculos.model.Arriendo a : listaArriendos) {
            modeloArriendos.addRow(new Object[]{
                a.getIdArriendo(),
                a.getCliente() != null ? a.getCliente().getNombre() : "-",
                a.getVehiculo() != null ? a.getVehiculo().getPatente() : "-",
                a.getFechaInicio(),
                a.getFechaTermino(),
                "$" + a.getTotal(),
                a.isActivo() ? "Activo" : "Finalizado"
            });
        }
    }

    private void configurarFiltro(javax.swing.JTable tabla, javax.swing.JTextField campoBusqueda) {
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tabla.getModel();
        javax.swing.table.TableRowSorter<javax.swing.table.DefaultTableModel> sorter
                = new javax.swing.table.TableRowSorter<>(modelo);
        tabla.setRowSorter(sorter);

        campoBusqueda.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void filtrar() {
                String texto = campoBusqueda.getText().trim();
                if (texto.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(javax.swing.RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(texto)));
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }
        });
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        cbTipo = new javax.swing.JComboBox<>();
        txtPatente = new javax.swing.JTextField();
        txtMarca = new javax.swing.JTextField();
        txtModelo = new javax.swing.JTextField();
        txtAnio = new javax.swing.JTextField();
        txtExtra = new javax.swing.JTextField();
        txtValorDia = new javax.swing.JTextField();
        btnGuardarVehiculo = new javax.swing.JButton();
        btnEliminarVehiculo = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblVehiculos = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        txtBuscarVehiculo = new javax.swing.JTextField();
        btnActualizar = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        txtNombre = new javax.swing.JTextField();
        txtRut = new javax.swing.JTextField();
        txtTelefono = new javax.swing.JTextField();
        chkLicencia = new javax.swing.JCheckBox();
        btnGuardarCliente = new javax.swing.JButton();
        btnEliminarCliente = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblClientes = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txtBuscarCliente = new javax.swing.JTextField();
        btnActualixarCliente = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        cbCliente = new javax.swing.JComboBox<>();
        cbVehiculo = new javax.swing.JComboBox<>();
        txtInicio = new javax.swing.JTextField();
        txtTermino = new javax.swing.JTextField();
        btnRegistrarArriendo = new javax.swing.JButton();
        btnFinalizarArriendo = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblArriendos = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        txtBuscarArriendo = new javax.swing.JTextField();
        btnActualizarArriendo = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        cbTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Auto", "Camioneta", "Moto" }));
        cbTipo.addActionListener(this::cbTipoActionPerformed);

        txtMarca.addActionListener(this::txtMarcaActionPerformed);

        txtModelo.addActionListener(this::txtModeloActionPerformed);

        txtValorDia.addActionListener(this::txtValorDiaActionPerformed);

        btnGuardarVehiculo.setText("Guardar Auto");
        btnGuardarVehiculo.addActionListener(this::btnGuardarVehiculoActionPerformed);

        btnEliminarVehiculo.setText("Eliminar Auto ");
        btnEliminarVehiculo.addActionListener(this::btnEliminarVehiculoActionPerformed);

        tblVehiculos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Patente ", "Tipo", "Marca", "Modelo", "Año", "Valor/Dia", "Disponible "
            }
        ));
        tblVehiculos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblVehiculosMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(tblVehiculos);

        jLabel6.setText("Patente ");

        jLabel7.setText("Marca ");

        jLabel8.setText("Modelo");

        jLabel9.setText("Año");

        jLabel10.setText("Valor/Dia");

        jLabel11.setText("Extra ");

        jLabel14.setText("Buscar Vehiculos");

        txtBuscarVehiculo.addActionListener(this::txtBuscarVehiculoActionPerformed);

        btnActualizar.setText("Actualizar Auto");
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(btnGuardarVehiculo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnEliminarVehiculo)
                                .addGap(49, 49, 49)
                                .addComponent(txtPatente, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtAnio, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtMarca, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtValorDia, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtExtra, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(41, 41, 41)
                                .addComponent(cbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(96, 96, 96)
                        .addComponent(btnActualizar)
                        .addGap(89, 89, 89)
                        .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(46, 46, 46)
                        .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 544, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(4, 4, 4)
                                .addComponent(txtBuscarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jLabel14))))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(312, 312, 312)
                        .addComponent(jLabel6)
                        .addGap(51, 51, 51)
                        .addComponent(jLabel7)
                        .addGap(53, 53, 53)
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(52, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 246, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(5, 5, 5)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarVehiculo)
                    .addComponent(btnEliminarVehiculo)
                    .addComponent(txtPatente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMarca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11)
                    .addComponent(cbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtValorDia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtAnio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtExtra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Vehiculos ", jPanel2);

        txtTelefono.addActionListener(this::txtTelefonoActionPerformed);

        chkLicencia.setSelected(true);
        chkLicencia.setText("Licencia vigente ");
        chkLicencia.addActionListener(this::chkLicenciaActionPerformed);

        btnGuardarCliente.setText("Guardar Cliente ");
        btnGuardarCliente.addActionListener(this::btnGuardarClienteActionPerformed);

        btnEliminarCliente.setText("Eliminar Cliente ");
        btnEliminarCliente.addActionListener(this::btnEliminarClienteActionPerformed);

        tblClientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Rut", "Nombre ", "Telefono", "licencia"
            }
        ));
        tblClientes.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesMouseClicked(evt);
            }
        });
        jScrollPane3.setViewportView(tblClientes);

        jLabel1.setText("Rut ");

        jLabel2.setText("Nombre ");

        jLabel3.setText("Telefono");

        jLabel12.setText("Buscar Clientes");

        btnActualixarCliente.setText("Actualizar Cliente ");
        btnActualixarCliente.addActionListener(this::btnActualixarClienteActionPerformed);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtBuscarCliente)
                            .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(17, 17, 17)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(43, 43, 43)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(jPanel4Layout.createSequentialGroup()
                            .addComponent(btnEliminarCliente)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnGuardarCliente)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(btnActualixarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel4Layout.createSequentialGroup()
                            .addComponent(txtRut, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(chkLicencia))))
                .addContainerGap(147, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBuscarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTelefono, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtRut, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkLicencia))
                .addGap(40, 40, 40)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminarCliente)
                    .addComponent(btnGuardarCliente)
                    .addComponent(btnActualixarCliente))
                .addContainerGap(33, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Clientes ", jPanel4);

        btnRegistrarArriendo.setText("Registrar Arriendo ");
        btnRegistrarArriendo.addActionListener(this::btnRegistrarArriendoActionPerformed);

        btnFinalizarArriendo.setText("Finalizar Arriendo ");
        btnFinalizarArriendo.addActionListener(this::btnFinalizarArriendoActionPerformed);

        tblArriendos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Cliente ", "Vehiculo", "Inicio", "Termino", "Total", "Estado"
            }
        ));
        tblArriendos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblArriendosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblArriendos);

        jLabel4.setText("Fecha inicio");

        jLabel5.setText("Fecha fin");

        jLabel13.setText("buscar Arriendos");

        btnActualizarArriendo.setText("Actualizar Arriendo ");
        btnActualizarArriendo.addActionListener(this::btnActualizarArriendoActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 553, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(29, 29, 29)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtBuscarArriendo, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel13)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtTermino, javax.swing.GroupLayout.DEFAULT_SIZE, 114, Short.MAX_VALUE)
                            .addComponent(txtInicio))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 70, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnFinalizarArriendo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnRegistrarArriendo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnActualizarArriendo))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cbVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(cbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(40, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 13, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtBuscarArriendo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtInicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(btnFinalizarArriendo)
                    .addComponent(btnRegistrarArriendo)
                    .addComponent(btnActualizarArriendo))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTermino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5)
                    .addComponent(cbVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(86, 86, 86))
        );

        jTabbedPane1.addTab("Arriendos ", jPanel1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 718, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 413, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cbTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbTipoActionPerformed

    private void chkLicenciaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkLicenciaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chkLicenciaActionPerformed

    private void btnFinalizarArriendoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarArriendoActionPerformed
        int fila = tblArriendos.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un arriendo de la tabla para finalizar.");
            return;
        }
        int filaReal = tblArriendos.convertRowIndexToModel(fila);
        com.mycompany.arriendovehiculos.model.Arriendo seleccionado = listaArriendos.get(filaReal);
        if (!seleccionado.isActivo()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Ese arriendo ya está finalizado.");
            return;
        }
        repository.finalizarArriendo(seleccionado);
        cargarDatos();
        javax.swing.JOptionPane.showMessageDialog(this, "Arriendo finalizado.");        // TODO add your handling code here:
    }//GEN-LAST:event_btnFinalizarArriendoActionPerformed

    private void btnRegistrarArriendoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarArriendoActionPerformed
        try {
            com.mycompany.arriendovehiculos.model.Cliente cliente
                    = (com.mycompany.arriendovehiculos.model.Cliente) cbCliente.getSelectedItem();
            com.mycompany.arriendovehiculos.model.Vehiculo vehiculo
                    = (com.mycompany.arriendovehiculos.model.Vehiculo) cbVehiculo.getSelectedItem();
            java.time.LocalDate inicio = java.time.LocalDate.parse(txtInicio.getText().trim());
            java.time.LocalDate termino = java.time.LocalDate.parse(txtTermino.getText().trim());

            repository.registrarArriendo(cliente, vehiculo, inicio, termino);
            cargarDatos();
            javax.swing.JOptionPane.showMessageDialog(this, "Arriendo registrado correctamente.");
        } catch (com.mycompany.arriendovehiculos.exception.VehiculoNoDisponible
                | com.mycompany.arriendovehiculos.exception.LicenciaVencida
                | IllegalArgumentException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (java.time.format.DateTimeParseException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Formato de fecha inválido. Usa AAAA-MM-DD.", "Error de fecha", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al registrar arriendo: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }        // TODO add your handling code here:
    }//GEN-LAST:event_btnRegistrarArriendoActionPerformed

    private void btnGuardarVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarVehiculoActionPerformed
        try {
            String tipo = (String) cbTipo.getSelectedItem();
            String patente = txtPatente.getText().trim().toUpperCase();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            double valorDia = Double.parseDouble(txtValorDia.getText().trim());
            String extra = txtExtra.getText().trim();

            if (patente.isEmpty() || marca.isEmpty() || modelo.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Completa patente, marca y modelo.");
                return;
            }

            com.mycompany.arriendovehiculos.model.Vehiculo v;
            if ("AUTO".equals(tipo)) {
                String transmision = extra.isEmpty() ? "Mecánica" : extra;
                v = new com.mycompany.arriendovehiculos.model.Auto(patente, marca, modelo, anio, valorDia, true, 4, transmision);
            } else if ("CAMIONETA".equals(tipo)) {
                boolean traccion4x4 = Boolean.parseBoolean(extra);
                v = new com.mycompany.arriendovehiculos.model.Camioneta(patente, marca, modelo, anio, valorDia, true, 1000, traccion4x4);
            } else {
                int cilindrada = extra.isEmpty() ? 150 : Integer.parseInt(extra);
                v = new com.mycompany.arriendovehiculos.model.Motocicleta(patente, marca, modelo, anio, valorDia, true, cilindrada);
            }

            repository.registrarVehiculo(v);
            cargarDatos();
            txtPatente.setText("");
            txtMarca.setText("");
            txtModelo.setText("");
            txtAnio.setText("");
            txtValorDia.setText("");
            txtExtra.setText("");
            javax.swing.JOptionPane.showMessageDialog(this, "Vehículo guardado correctamente.");
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Año, Valor/Día (y Cilindrada si es moto) deben ser números válidos.", "Error de formato", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al guardar vehículo: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }        // TODO add your handling code here:
    }//GEN-LAST:event_btnGuardarVehiculoActionPerformed

    private void btnEliminarVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarVehiculoActionPerformed
        int fila = tblVehiculos.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        String patente = tblVehiculos.getValueAt(fila, 0).toString();
        repository.eliminarVehiculo(patente);
        cargarDatos();
        javax.swing.JOptionPane.showMessageDialog(this, "Vehículo eliminado.");        // TODO add your handling code here:
    }//GEN-LAST:event_btnEliminarVehiculoActionPerformed

    private void btnGuardarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarClienteActionPerformed
        try {
            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            boolean licencia = chkLicencia.isSelected();

            if (rut.isEmpty() || nombre.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingresa al menos el RUT y el nombre del cliente.");
                return;
            }

            com.mycompany.arriendovehiculos.model.Cliente c
                    = new com.mycompany.arriendovehiculos.model.Cliente(rut, nombre, telefono, licencia);
            repository.registrarCliente(c);
            cargarDatos();

            txtRut.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");
            chkLicencia.setSelected(true);
            javax.swing.JOptionPane.showMessageDialog(this, "Cliente guardado correctamente.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al guardar cliente: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnGuardarClienteActionPerformed

    private void btnEliminarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarClienteActionPerformed
        int fila = tblClientes.getSelectedRow();
        if (fila == -1) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            String rut = tblClientes.getValueAt(fila, 0).toString();
            repository.eliminarCliente(rut);
            cargarDatos();
            javax.swing.JOptionPane.showMessageDialog(this, "Cliente eliminado.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo eliminar", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnEliminarClienteActionPerformed

    private void txtTelefonoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTelefonoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTelefonoActionPerformed

    private void txtMarcaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMarcaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMarcaActionPerformed

    private void txtModeloActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtModeloActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtModeloActionPerformed

    private void txtValorDiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtValorDiaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtValorDiaActionPerformed

    private void txtBuscarVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtBuscarVehiculoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarVehiculoActionPerformed

    private void btnActualixarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualixarClienteActionPerformed
        try {
            String rut = txtRut.getText().trim();
            String nombre = txtNombre.getText().trim();
            String telefono = txtTelefono.getText().trim();
            boolean licencia = chkLicencia.isSelected();

            if (rut.isEmpty() || nombre.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un cliente de la tabla primero.");
                return;
            }

            com.mycompany.arriendovehiculos.model.Cliente c
                    = new com.mycompany.arriendovehiculos.model.Cliente(rut, nombre, telefono, licencia);
            repository.actualizarCliente(c);
            cargarDatos();

            txtRut.setText("");
            txtNombre.setText("");
            txtTelefono.setText("");
            chkLicencia.setSelected(true);
            txtRut.setEditable(true);
            javax.swing.JOptionPane.showMessageDialog(this, "Cliente actualizado correctamente.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al actualizar cliente: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnActualixarClienteActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed

        try {
            String patente = txtPatente.getText().trim();
            String tipo = cbTipo.getSelectedItem().toString();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            int anio = Integer.parseInt(txtAnio.getText().trim());
            double valor = Double.parseDouble(txtValorDia.getText().trim());
            int extra = txtExtra.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtExtra.getText().trim());

            if (patente.isEmpty() || marca.isEmpty() || modelo.isEmpty()) {
                javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un vehículo de la tabla primero.");
                return;
            }

            com.mycompany.arriendovehiculos.model.Vehiculo v;
            if (tipo.equalsIgnoreCase("AUTO")) {
                v = new com.mycompany.arriendovehiculos.model.Auto(patente, marca, modelo, anio, valor, true, extra, "Mecánica");
            } else if (tipo.equalsIgnoreCase("CAMIONETA")) {
                v = new com.mycompany.arriendovehiculos.model.Camioneta(patente, marca, modelo, anio, valor, true, extra, false);
            } else {
                v = new com.mycompany.arriendovehiculos.model.Motocicleta(patente, marca, modelo, anio, valor, true, extra);
            }

            repository.actualizarVehiculo(v);
            cargarDatos();

            txtPatente.setText("");
            txtMarca.setText("");
            txtModelo.setText("");
            txtAnio.setText("");
            txtValorDia.setText("");
            txtExtra.setText("");
            txtPatente.setEditable(true);
            javax.swing.JOptionPane.showMessageDialog(this, "Vehículo actualizado correctamente.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al actualizar vehículo: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnActualizarArriendoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarArriendoActionPerformed
        try {
            if (arriendoSeleccionado == null) {
                javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un arriendo de la tabla primero.");
                return;
            }

            java.time.LocalDate inicio = java.time.LocalDate.parse(txtInicio.getText().trim());
            java.time.LocalDate termino = java.time.LocalDate.parse(txtTermino.getText().trim());

            if (termino.isBefore(inicio)) {
                javax.swing.JOptionPane.showMessageDialog(this, "La fecha de término no puede ser anterior a la de inicio.");
                return;
            }

            long dias = java.time.temporal.ChronoUnit.DAYS.between(inicio, termino);
            if (dias == 0) {
                dias = 1;
            }
            double nuevoTotal = dias * arriendoSeleccionado.getVehiculo().getValorBaseDia();

            arriendoSeleccionado.setFechaInicio(inicio);
            arriendoSeleccionado.setFechaTermino(termino);
            arriendoSeleccionado.setTotal(nuevoTotal);

            repository.actualizarArriendo(arriendoSeleccionado);
            cargarDatos();
            arriendoSeleccionado = null;
            javax.swing.JOptionPane.showMessageDialog(this, "Arriendo actualizado correctamente.");
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al actualizar arriendo: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnActualizarArriendoActionPerformed

    private void tblVehiculosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblVehiculosMouseClicked
        int fila = tblVehiculos.getSelectedRow();
        if (fila >= 0) {
            int modelRow = tblVehiculos.convertRowIndexToModel(fila);
            txtPatente.setText(tblVehiculos.getModel().getValueAt(modelRow, 0).toString());
            cbTipo.setSelectedItem(tblVehiculos.getModel().getValueAt(modelRow, 1).toString());
            txtMarca.setText(tblVehiculos.getModel().getValueAt(modelRow, 2).toString());
            txtModelo.setText(tblVehiculos.getModel().getValueAt(modelRow, 3).toString());
            txtAnio.setText(tblVehiculos.getModel().getValueAt(modelRow, 4).toString());
            txtValorDia.setText(tblVehiculos.getModel().getValueAt(modelRow, 5).toString().replace("$", "").trim());
        }
    }//GEN-LAST:event_tblVehiculosMouseClicked

    private void tblClientesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesMouseClicked
        int fila = tblClientes.getSelectedRow();
        if (fila >= 0) {
            int modelRow = tblClientes.convertRowIndexToModel(fila);
            txtRut.setText(tblClientes.getModel().getValueAt(modelRow, 0).toString());
            txtNombre.setText(tblClientes.getModel().getValueAt(modelRow, 1).toString());
            txtTelefono.setText(tblClientes.getModel().getValueAt(modelRow, 2).toString());
            chkLicencia.setSelected("Vigente".equalsIgnoreCase(tblClientes.getModel().getValueAt(modelRow, 3).toString()));
        }
    }//GEN-LAST:event_tblClientesMouseClicked

    private void tblArriendosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblArriendosMouseClicked
        int fila = tblArriendos.getSelectedRow();
        if (fila >= 0) {
            int modelRow = tblArriendos.convertRowIndexToModel(fila);
            arriendoSeleccionado = listaArriendos.get(modelRow);
            txtInicio.setText(arriendoSeleccionado.getFechaInicio().toString());
            txtTermino.setText(arriendoSeleccionado.getFechaTermino().toString());
        }
    }//GEN-LAST:event_tblArriendosMouseClicked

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
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualixarCliente;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnActualizarArriendo;
    private javax.swing.JButton btnEliminarCliente;
    private javax.swing.JButton btnEliminarVehiculo;
    private javax.swing.JButton btnFinalizarArriendo;
    private javax.swing.JButton btnGuardarCliente;
    private javax.swing.JButton btnGuardarVehiculo;
    private javax.swing.JButton btnRegistrarArriendo;
    private javax.swing.JComboBox<com.mycompany.arriendovehiculos.model.Cliente> cbCliente;
    private javax.swing.JComboBox<String> cbTipo;
    private javax.swing.JComboBox<com.mycompany.arriendovehiculos.model.Vehiculo> cbVehiculo;
    private javax.swing.JCheckBox chkLicencia;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable tblArriendos;
    private javax.swing.JTable tblClientes;
    private javax.swing.JTable tblVehiculos;
    private javax.swing.JTextField txtAnio;
    private javax.swing.JTextField txtBuscarArriendo;
    private javax.swing.JTextField txtBuscarCliente;
    private javax.swing.JTextField txtBuscarVehiculo;
    private javax.swing.JTextField txtExtra;
    private javax.swing.JTextField txtInicio;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtModelo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtPatente;
    private javax.swing.JTextField txtRut;
    private javax.swing.JTextField txtTelefono;
    private javax.swing.JTextField txtTermino;
    private javax.swing.JTextField txtValorDia;
    // End of variables declaration//GEN-END:variables
}
