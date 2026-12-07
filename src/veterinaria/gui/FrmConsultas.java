/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package veterinaria.gui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import veterinaria.Consulta;
import veterinaria.Mascota;
import veterinaria.Veterinario;

/**
 *
 * @author Isaac Fallas
 */
public class FrmConsultas extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmConsultas.class.getName());

    private static final DateTimeFormatter FORMATO_FECHA
            = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private int filaSeleccionada = -1;
    private final ArrayList<Mascota> mascotasDisponibles = new ArrayList<>();
    private final ArrayList<Veterinario> veterinariosDisponibles = new ArrayList<>();

    /**
     * Creates new form FrmConsultas
     */
    public FrmConsultas() {
        initComponents();
        setLocationRelativeTo(null);
        spnCosto.setModel(new SpinnerNumberModel(0.0, 0.0, 1000000.0, 500.0));
        configurarTabla();
        cargarMascotas();
        cargarVeterinarios();
        cargarTabla();
        limpiarFormulario();
    }

    private void cargarMascotas() {
        mascotasDisponibles.clear();
        cmbMascota.removeAllItems();
        for (Mascota m : DatosAplicacion.MASCOTAS.obtenerTodos()) {
            mascotasDisponibles.add(m);
            String duenio = m.getDuenio() == null
                    ? "Sin dueño" : m.getDuenio().getNombre();
            cmbMascota.addItem(m.getNombre() + " (" + m.getEspecie()
                    + ") - " + duenio);
        }
        cmbMascota.setSelectedIndex(-1);
    }

    private void cargarVeterinarios() {
        veterinariosDisponibles.clear();
        cmbVeterinario.removeAllItems();
        for (Veterinario v : DatosAplicacion.VETERINARIOS.obtenerTodos()) {
            veterinariosDisponibles.add(v);
            cmbVeterinario.addItem(v.getCodigo() + " - " + v.getNombre());
        }
        cmbVeterinario.setSelectedIndex(-1);
    }

    private int buscarIndiceMascota(Mascota buscada) {
        if (buscada == null) {
            return -1;
        }
        for (int i = 0; i < mascotasDisponibles.size(); i++) {
            if (mascotasDisponibles.get(i) == buscada) {
                return i;
            }
        }
        return -1;
    }

    private int buscarIndiceVeterinario(Veterinario buscado) {
        if (buscado == null) {
            return -1;
        }
        for (int i = 0; i < veterinariosDisponibles.size(); i++) {
            if (veterinariosDisponibles.get(i) == buscado) {
                return i;
            }
        }
        return -1;
    }

    private void configurarTabla() {
        DefaultTableModel modelo = new DefaultTableModel(
                new Object[]{"Fecha", "Motivo", "Mascota", "Dueño",
                    "Veterinario", "Costo"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tblConsultas.setModel(modelo);
        tblConsultas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblConsultas.setAutoCreateRowSorter(false);
    }

    private void cargarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) tblConsultas.getModel();
        modelo.setRowCount(0);
        for (Consulta c : DatosAplicacion.CONSULTAS.obtenerTodos()) {
            Mascota m = c.getMascota();
            Veterinario v = c.getVeterinario();
            modelo.addRow(new Object[]{
                c.getFecha(),
                c.getMotivo(),
                m == null ? "Sin mascota" : m.getNombre(),
                (m == null || m.getDuenio() == null)
                ? "Sin dueño" : m.getDuenio().getNombre(),
                v == null ? "Sin veterinario" : v.getNombre(),
                String.format("¢%,.2f", c.getCosto())
            });
        }
    }

    private boolean validarCampos() {
        String fecha = txtFecha.getText().trim();
        if (fecha.isEmpty() || txtMotivo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Ingrese la fecha y el motivo de la consulta.");
            return false;
        }
        try {
            LocalDate.parse(fecha, FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "La fecha debe tener el formato dd/mm/aaaa (ej. 04/11/2026).");
            return false;
        }
        int posMascota = cmbMascota.getSelectedIndex();
        if (posMascota < 0 || posMascota >= mascotasDisponibles.size()) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione una mascota válida.");
            return false;
        }
        int posVet = cmbVeterinario.getSelectedIndex();
        if (posVet < 0 || posVet >= veterinariosDisponibles.size()) {
            JOptionPane.showMessageDialog(this,
                    "Seleccione un veterinario válido.");
            return false;
        }
        double costo = ((Number) spnCosto.getValue()).doubleValue();
        if (costo <= 0) {
            JOptionPane.showMessageDialog(this,
                    "El costo debe ser mayor a cero.");
            return false;
        }
        return true;
    }

    private Consulta obtenerDesdeControles() {
        Mascota mascota = mascotasDisponibles.get(
                cmbMascota.getSelectedIndex());
        Veterinario veterinario = veterinariosDisponibles.get(
                cmbVeterinario.getSelectedIndex());
        double costo = ((Number) spnCosto.getValue()).doubleValue();
        return new Consulta(txtFecha.getText().trim(),
                txtMotivo.getText().trim(), mascota, costo, veterinario);
    }

    private void limpiarFormulario() {
        txtFecha.setText(LocalDate.now().format(FORMATO_FECHA));
        txtMotivo.setText("");
        spnCosto.setValue(0.0);
        cmbMascota.setSelectedIndex(-1);
        cmbVeterinario.setSelectedIndex(-1);
        tblConsultas.clearSelection();
        filaSeleccionada = -1;
        txtMotivo.requestFocus();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlEncabezado = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblTitulo = new javax.swing.JLabel();
        lblConsultas = new javax.swing.JLabel();
        pnlDatosConsulta = new javax.swing.JPanel();
        lblMotivo = new javax.swing.JLabel();
        lblFecha = new javax.swing.JLabel();
        txtFecha = new java.awt.TextField();
        txtMotivo = new java.awt.TextField();
        cmbVeterinario = new javax.swing.JComboBox<>();
        spnCosto = new javax.swing.JSpinner();
        lblCosto = new javax.swing.JLabel();
        lblVeterinario = new javax.swing.JLabel();
        cmbMascota = new javax.swing.JComboBox<>();
        lblMascota = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblConsultas = new javax.swing.JTable();
        pnlAcciones = new javax.swing.JPanel();
        btnNuevo = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnActualizar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Veterinaria UAM - Consultas");
        setResizable(false);

        pnlEncabezado.setPreferredSize(new java.awt.Dimension(850, 150));

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.TRAILING);
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/image.png"))); // NOI18N
        lblLogo.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        lblLogo.setIconTextGap(8);
        lblLogo.setOpaque(true);

        lblTitulo.setFont(new java.awt.Font("Arial", 1, 22)); // NOI18N
        lblTitulo.setText("Sistema Veterinaria UAM");
        lblTitulo.setToolTipText("");

        lblConsultas.setFont(new java.awt.Font("Arial", 0, 14)); // NOI18N
        lblConsultas.setText("Consultas");

        javax.swing.GroupLayout pnlEncabezadoLayout = new javax.swing.GroupLayout(pnlEncabezado);
        pnlEncabezado.setLayout(pnlEncabezadoLayout);
        pnlEncabezadoLayout.setHorizontalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addGap(59, 59, 59)
                .addComponent(lblLogo)
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(lblTitulo))
                    .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                        .addGap(65, 65, 65)
                        .addComponent(lblConsultas)))
                .addContainerGap(378, Short.MAX_VALUE))
        );
        pnlEncabezadoLayout.setVerticalGroup(
            pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoLayout.createSequentialGroup()
                .addGroup(pnlEncabezadoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblLogo)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlEncabezadoLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblTitulo)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblConsultas)
                        .addGap(44, 44, 44)))
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pnlDatosConsulta.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos de Consulta"));
        pnlDatosConsulta.setToolTipText("");
        pnlDatosConsulta.setPreferredSize(new java.awt.Dimension(850, 200));
        pnlDatosConsulta.setRequestFocusEnabled(false);

        lblMotivo.setText("Motivo:");
        lblMotivo.setToolTipText("");

        lblFecha.setText("Fecha:");

        txtFecha.setPreferredSize(new java.awt.Dimension(260, 28));

        txtMotivo.setPreferredSize(new java.awt.Dimension(420, 28));

        cmbVeterinario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblCosto.setText("Costo:");
        lblCosto.setToolTipText("");

        lblVeterinario.setText("Veterinario:");

        cmbMascota.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblMascota.setText("Mascota:");

        javax.swing.GroupLayout pnlDatosConsultaLayout = new javax.swing.GroupLayout(pnlDatosConsulta);
        pnlDatosConsulta.setLayout(pnlDatosConsultaLayout);
        pnlDatosConsultaLayout.setHorizontalGroup(
            pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                        .addComponent(lblVeterinario)
                        .addGap(18, 18, 18)
                        .addComponent(cmbVeterinario, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                        .addComponent(lblFecha)
                        .addGap(24, 24, 24)
                        .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(52, 52, 52)
                        .addGroup(pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                                .addComponent(lblMotivo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 304, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                                .addComponent(lblCosto)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(spnCosto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                        .addComponent(lblMascota)
                        .addGap(29, 29, 29)
                        .addComponent(cmbMascota, javax.swing.GroupLayout.PREFERRED_SIZE, 442, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(128, Short.MAX_VALUE))
        );
        pnlDatosConsultaLayout.setVerticalGroup(
            pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosConsultaLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtMotivo, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFecha)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMotivo))
                .addGap(36, 36, 36)
                .addGroup(pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosConsultaLayout.createSequentialGroup()
                        .addComponent(spnCosto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlDatosConsultaLayout.createSequentialGroup()
                        .addGroup(pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblVeterinario)
                            .addComponent(cmbVeterinario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblCosto))
                        .addGap(41, 41, 41)))
                .addGroup(pnlDatosConsultaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbMascota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblMascota))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jScrollPane1.setPreferredSize(new java.awt.Dimension(850, 250));

        tblConsultas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblConsultas.setPreferredSize(new java.awt.Dimension(850, 250));
        tblConsultas.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblConsultasMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblConsultas);

        pnlAcciones.setToolTipText("");
        pnlAcciones.setRequestFocusEnabled(false);

        btnNuevo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/nuevo.png"))); // NOI18N
        btnNuevo.setText("Nuevo");
        btnNuevo.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnNuevo.setIconTextGap(8);
        btnNuevo.setPreferredSize(new java.awt.Dimension(125, 50));
        btnNuevo.addActionListener(this::btnNuevoActionPerformed);

        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/guardar.png"))); // NOI18N
        btnGuardar.setText("Guardar");
        btnGuardar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnGuardar.setIconTextGap(8);
        btnGuardar.setPreferredSize(new java.awt.Dimension(125, 50));
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);

        btnActualizar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/actualizar.png"))); // NOI18N
        btnActualizar.setText("Actualizar");
        btnActualizar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnActualizar.setIconTextGap(8);
        btnActualizar.setPreferredSize(new java.awt.Dimension(125, 50));
        btnActualizar.addActionListener(this::btnActualizarActionPerformed);

        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/eliminar.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnEliminar.setIconTextGap(8);
        btnEliminar.setPreferredSize(new java.awt.Dimension(125, 50));
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);

        btnLimpiar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/limpiar.png"))); // NOI18N
        btnLimpiar.setText("Limpiar");
        btnLimpiar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnLimpiar.setIconTextGap(8);
        btnLimpiar.setPreferredSize(new java.awt.Dimension(125, 50));
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnCerrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/veterinaria/gui/iconos/cerrar.png"))); // NOI18N
        btnCerrar.setText("Cerrar");
        btnCerrar.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnCerrar.setIconTextGap(8);
        btnCerrar.setPreferredSize(new java.awt.Dimension(125, 50));
        btnCerrar.addActionListener(this::btnCerrarActionPerformed);

        javax.swing.GroupLayout pnlAccionesLayout = new javax.swing.GroupLayout(pnlAcciones);
        pnlAcciones.setLayout(pnlAccionesLayout);
        pnlAccionesLayout.setHorizontalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccionesLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnActualizar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btnCerrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );
        pnlAccionesLayout.setVerticalGroup(
            pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccionesLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlAccionesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnActualizar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCerrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(pnlEncabezado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlAcciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlDatosConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(25, 25, 25))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(pnlEncabezado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlDatosConsulta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pnlAcciones, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void tblConsultasMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblConsultasMouseClicked
        int vista = tblConsultas.getSelectedRow();
        if (vista < 0) {
            return;
        }
        filaSeleccionada = tblConsultas.convertRowIndexToModel(vista);
        Consulta elegida = DatosAplicacion.CONSULTAS.obtener(filaSeleccionada);
        if (elegida == null) {
            return;
        }
        txtFecha.setText(elegida.getFecha());
        txtMotivo.setText(elegida.getMotivo());
        spnCosto.setValue(elegida.getCosto());
        cmbMascota.setSelectedIndex(buscarIndiceMascota(elegida.getMascota()));
        cmbVeterinario.setSelectedIndex(
                buscarIndiceVeterinario(elegida.getVeterinario()));
    }//GEN-LAST:event_tblConsultasMouseClicked

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        // Recarga los combos por si se agregaron mascotas o veterinarios
        // en otras ventanas mientras esta estaba abierta.
        cargarMascotas();
        cargarVeterinarios();
        limpiarFormulario();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        if (!validarCampos()) {
            return;
        }
        Consulta nueva = obtenerDesdeControles();
        DatosAplicacion.CONSULTAS.agregar(nueva);
        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this, "Consulta guardada");
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnActualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnActualizarActionPerformed
        if (filaSeleccionada < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una consulta de la tabla");
            return;
        }
        if (!validarCampos()) {
            return;
        }
        Consulta actual = DatosAplicacion.CONSULTAS.obtener(filaSeleccionada);
        if (actual == null) {
            cargarTabla();
            limpiarFormulario();
            return;
        }
        Consulta datos = obtenerDesdeControles();
        actual.setFecha(datos.getFecha());
        actual.setMascota(datos.getMascota());
        actual.setVeterinario(datos.getVeterinario());
        actual.actualizarCosto(datos.getCosto(), datos.getMotivo());
        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this, "Consulta actualizada");
    }//GEN-LAST:event_btnActualizarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if (filaSeleccionada < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione una consulta de la tabla");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Eliminar la consulta seleccionada?", "Confirmacion",
                JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        DatosAplicacion.CONSULTAS.eliminar(filaSeleccionada);
        cargarTabla();
        limpiarFormulario();
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed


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
        DatosAplicacion.inicializar();
        java.awt.EventQueue.invokeLater(() -> new FrmConsultas().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private java.awt.TextField txtFecha;
    private java.awt.TextField txtMotivo;
    private javax.swing.JButton btnActualizar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JComboBox<String> cmbMascota;
    private javax.swing.JComboBox<String> cmbVeterinario;
    private javax.swing.JLabel lblConsultas;
    private javax.swing.JLabel lblCosto;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMascota;
    private javax.swing.JLabel lblMotivo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblVeterinario;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JPanel pnlDatosConsulta;
    private javax.swing.JPanel pnlEncabezado;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JSpinner spnCosto;
    private javax.swing.JTable tblConsultas;
    // End of variables declaration//GEN-END:variables
}
