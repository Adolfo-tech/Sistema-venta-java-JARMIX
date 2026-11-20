package Vista;

import java.sql.Timestamp;
import Modelo.Conexion;
import Modelo.Departamento;
import Modelo.DepartamentoDAO;
import Modelo.DetalleVentas;
import Modelo.DetalleVentasDAO;
import Modelo.Productos;
import Modelo.ProductosDao;
import Modelo.VentaDao;
import com.itextpdf.text.Element;
import com.itextpdf.text.Paragraph;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
//import com.itextpdf.text.pdf.PdfDocument;
//import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Calendar;
//import java.text.NumberFormat;
//import java.io.PrintWriter;
import java.util.List;
import java.util.Locale;
import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
//import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
//import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
//import javax.swing.text.Document;


/*import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;*/

/*import javax.swing.JFileChooser;
import java.io.File;*/



/**
 *
 * @author Adolfo
 */
public final class Sistema extends javax.swing.JFrame {    

    private final ProductosDao proDAO = new ProductosDao(); 
    private final DepartamentoDAO depDAO = new DepartamentoDAO();   
    private final VentaDao vdao = new VentaDao();
    
    private double totalVenta = 0.00;

    public Sistema() {
        initComponents();
        setLocationRelativeTo(null);
        
        //GESTIONVEN
        // ===== configurar listeners para elegir día =====
jDateChooser1DIA.getDateEditor().addPropertyChangeListener(evt -> {
    if ("date".equals(evt.getPropertyName())) {
        java.util.Date sel = jDateChooser1DIA.getDate();
        if (sel != null) {
            cargarVentasPorDia(sel);
            // limpiar detalle y totales al cambiar día
            ((DefaultTableModel)tblDetalleVenta.getModel()).setRowCount(0);
            GANANCIA.setText("0.00"); // reemplaza por nombre real
            TOTAL.setText("0.00");    // reemplaza por nombre real
        }
    }
});


jMonthChooser1MES.addPropertyChangeListener("month", evt -> {
    int month = jMonthChooser1MES.getMonth() + 1; // 1..12
    Calendar cal = Calendar.getInstance();
    int year = cal.get(Calendar.YEAR);

    cargarVentasPorMes(year, month);

    // limpiar tabla detalle y totales
    ((DefaultTableModel) tblDetalleVenta.getModel()).setRowCount(0);
    GANANCIA.setText("0.00");  // cambia si tu JTextField se llama distinto
    TOTAL.setText("0.00");     // cambia si tu JTextField se llama distinto
});


// ===== configurar listener para elegir mes (usaremos año actual) =====
//Cambiado
/*jMonthChooser1MES.addChangeListener(e -> {
    int month = jMonthChooser1MES.getMonth() + 1; // jMonthChooser devuelve 0..11
    Calendar cal = Calendar.getInstance();
    int year = cal.get(Calendar.YEAR); // si quieres permitir seleccionar año, crea un selector de año
    cargarVentasPorMes(year, month);
    ((DefaultTableModel)tblDetalleVenta.getModel()).setRowCount(0);
    GANANCIA.setText("0.00"); // reemplaza
    TOTAL.setText("0.00");    // reemplaza
});*/

// ===== cuando el usuario selecciona una venta en la tabla de fechas, mostrar detalle =====
tblFechayhoraVenta.getSelectionModel().addListSelectionListener(ev -> {
    if (!ev.getValueIsAdjusting()) {
        int row = tblFechayhoraVenta.getSelectedRow();
        if (row >= 0) {
            Object idObj = tblFechayhoraVenta.getValueAt(row, 0); // asumo columna 0 = id
            if (idObj != null) {
                int ventaId = Integer.parseInt(idObj.toString());
                cargarDetalleVenta(ventaId);
            }
        }
    }
});
        //GESTIONVEN
        
        
        cargarComboDepartamentos();
        
        // 1) Recarga al iniciar por primera vez
        cargarReporte(0);  // 0 = “Todos”
        // 2) Agrega este listener al tabbed pane que contiene tu reporte:
        jTabbedPaneProductos.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int sel = jTabbedPaneProductos.getSelectedIndex();
                // Supongamos que tu pestaña "Reporte de inventario" es la 4:
                if (sel == 7) {
                    int idx = cbxDepReporte.getSelectedIndex();
                    int deptId = idx == 0
                        ? 0
                        : depDAO.listar().get(idx - 1).getId();
                    cargarReporte(deptId);
                }
            }
        });                
        
        // Carga el combo y la tabla desde el inicio
        cargarDepartamentos();
        cargarTablaDepartamentos();
        // Deshabilitar la edición o interacción de los controles
        txtCodigo.setEnabled(false);
        txtProducto.setEnabled(false);
        rbtnUnidad.setEnabled(false);
        rbtnKit.setEnabled(false);
        txtCosto.setEnabled(false);
        txtPrecio.setEnabled(false);
        cbxDepartamento.setEnabled(false);
        
        txtProductoEP.setEnabled(false);
        txtCostoEP.setEnabled(false);
        txtPrecioEP.setEnabled(false);
        txtUnidadEP.setEnabled(false);
        txtDepartamentoEP.setEnabled(false);
                
        txtProductoInv.setEnabled(false);
        txtCostoInv.setEnabled(false);
        txtPrecioInv.setEnabled(false);
        txtUnidadInv.setEnabled(false);
        txtDepartamentoInv.setEnabled(false);
        txtStockActual.setEnabled(false);
        
        txtTotalCosto.setEnabled(false);
        txtTotalProd.setEnabled(false);
        
        txtTotalVV.setEnabled(false);
        
        txtCodigoEP.addActionListener(e -> buscarYMostrar());
        
        // cuando el usuario presiona Enter en txtCodigoInv (o el escáner genera ENTER):
        txtCodigoInv.addActionListener(e -> cargarDetalle());
        spinnerAdd.setModel(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        spinnerSub.setModel(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        
        spinnerAdd.addChangeListener(e -> {
            if ((int)spinnerAdd.getValue() > 0) {
                spinnerSub.setValue(0);
                spinnerSub.setEnabled(false);
            } else {
                spinnerSub.setEnabled(true);
            }
        });
        spinnerSub.addChangeListener(e -> {
            if ((int)spinnerSub.getValue() > 0) {
                spinnerAdd.setValue(0);
                spinnerAdd.setEnabled(false);
            } else {
                spinnerAdd.setEnabled(true);
            }
        });                        
        
        DefaultTableModel m = new DefaultTableModel(
            new String[]{"CÓDIGO DE BARRAS", "PRODUCTO", "CANTIDAD", "PRECIO", "SUBTOTAL"},
            0
        );
        tblVenta.setModel(m);
    }
    
//GESTIONVEN
// --------------- 1) Cargar ventas por día ----------------
private void cargarVentasPorDia(java.util.Date dia) {
    DefaultTableModel m = (DefaultTableModel) tblFechayhoraVenta.getModel();
    m.setRowCount(0);
    try (Connection con = Conexion.getConnection();
         PreparedStatement ps = con.prepareStatement(
           "SELECT id, fechaHora, total FROM Ventas WHERE CAST(fechaHora AS DATE) = ? ORDER BY fechaHora")) {

        // convertir java.util.Date a java.sql.Date
        java.sql.Date sqlDate = new java.sql.Date(dia.getTime());
        ps.setDate(1, sqlDate);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                Timestamp ts = rs.getTimestamp("fechaHora");
                String fechaHora = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(ts);
                double total = rs.getDouble("total");
                m.addRow(new Object[]{ id, fechaHora, String.format(Locale.US, "%.2f", total) });
            }
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error cargando ventas por día:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

// --------------- 2) Cargar ventas por mes ----------------
private void cargarVentasPorMes(int year, int monthOneBased) {
    DefaultTableModel m = (DefaultTableModel) tblFechayhoraVenta.getModel();
    m.setRowCount(0);
    try (Connection con = Conexion.getConnection();
         PreparedStatement ps = con.prepareStatement(
           "SELECT id, fechaHora, total FROM Ventas WHERE YEAR(fechaHora) = ? AND MONTH(fechaHora) = ? ORDER BY fechaHora")) {

        ps.setInt(1, year);
        ps.setInt(2, monthOneBased);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int id = rs.getInt("id");
                Timestamp ts = rs.getTimestamp("fechaHora");
                String fechaHora = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(ts);
                double total = rs.getDouble("total");
                m.addRow(new Object[]{ id, fechaHora, String.format(Locale.US, "%.2f", total) });
            }
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error cargando ventas por mes:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

// --------------- 3) Cargar detalle (y calcular ganancia + total) ----------------
private void cargarDetalleVenta(int ventaId) {
    DefaultTableModel md = (DefaultTableModel) tblDetalleVenta.getModel();
    md.setRowCount(0);
    double total = 0;
    double ganancia = 0;
    try (Connection con = Conexion.getConnection();
         PreparedStatement ps = con.prepareStatement(
           "SELECT dv.productoId, dv.codigoBarras, dv.nombreProducto, dv.cantidad, dv.precioUnitario, dv.subtotal, p.costo " +
           "FROM DetalleVentas dv LEFT JOIN Productos p ON dv.productoId = p.id WHERE dv.ventaId = ?")) {

        ps.setInt(1, ventaId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String nombre = rs.getString("nombreProducto");
                int cantidad = rs.getInt("cantidad");
                double precio = rs.getDouble("precioUnitario");
                double subtotal = rs.getDouble("subtotal");
                double costo = rs.getDouble("costo"); // si es null en BD, se mapea a 0.0

                md.addRow(new Object[]{
                    nombre,
                    cantidad,
                    String.format(Locale.US, "%.2f", precio),
                    String.format(Locale.US, "%.2f", subtotal)
                });

                total += subtotal;
                // si costo viene como 0 o nulo, la ganancia quedará precio*cantidad - 0
                ganancia += (precio - costo) * cantidad;
            }
        }

        // actualizar campos de texto (reemplaza los nombres si tus JTextField tienen otros)
        // Asumiré variables txtGanancia y txtTotalVentas: si tus campos se llaman GANANCIA y TOTAL, ponlos aquí.
        // Ejemplo con nombres genéricos que debes ajustar:
        try {
            // Reemplaza estos nombres por los tuyos:
            this.GANANCIA.setText(String.format(Locale.US, "%.2f", ganancia));
            this.TOTAL.setText(String.format(Locale.US, "%.2f", total));
        } catch (Exception e) {
            // Si tus campos se llaman diferente, ignora y revisa el nombre
            System.err.println("Asegúrate de reemplazar GANANCIA y TOTAL por los nombres reales de tus JTextField.");
        }

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error cargando detalle de venta:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}    
//FESTIONVEN

    
//TICKET3
// campo para guardar la última venta registrada por el botón cobrar
private int ultimaVentaId = -1;

private void imprimirTicket(String textoTicket) throws Exception {

        PrintService impresora = null;

        for (PrintService ps : PrintServiceLookup.lookupPrintServices(null, null)) {
            if (ps.getName().equalsIgnoreCase("POS58 Printer")) {
                impresora = ps;
                break;
            }
        }

        if (impresora == null) {
            throw new Exception("No se encontró la impresora POS58 Printer.");
        }

        DocPrintJob job = impresora.createPrintJob();
        byte[] datos = textoTicket.getBytes(StandardCharsets.UTF_8);
        Doc doc = new SimpleDoc(datos, DocFlavor.BYTE_ARRAY.AUTOSENSE, null);

        PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
        attrs.add(new Copies(1));

        job.print(doc, attrs);
    }
//TICKET3
    
    
//TICKET1
/*
private void imprimirTicket(String textoTicket) throws Exception {

    PrintService impresora = null;

    // Buscar impresora por nombre
    for (PrintService ps : PrintServiceLookup.lookupPrintServices(null, null)) {
        if (ps.getName().equalsIgnoreCase("POS58 Printer")) {
            impresora = ps;
            break;
        }
    }

    if (impresora == null) {
        throw new Exception("No se encontró la impresora POS58 Printer.");
    }

    DocPrintJob job = impresora.createPrintJob();
    byte[] datos = textoTicket.getBytes(StandardCharsets.UTF_8);
    Doc doc = new SimpleDoc(datos, DocFlavor.BYTE_ARRAY.AUTOSENSE, null);

    PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
    attrs.add(new Copies(1));

    job.print(doc, attrs);
}
*/
//TICKET1

//TICKET2
/*
private void imprimirTicket(int ventaId) {
    try {
        PrinterJob job = PrinterJob.getPrinterJob();
        PrintService[] printers = PrintServiceLookup.lookupPrintServices(null, null);

        PrintService impresora = null;
        for (PrintService p : printers) {
            if (p.getName().equalsIgnoreCase("CLA58")) {
                impresora = p;
                break;
            }
        }

        if (impresora == null) {
            JOptionPane.showMessageDialog(this, "No se encontró la impresora CLA58");
            return;
        }

        job.setPrintService(impresora);

        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g = (Graphics2D) graphics;
            g.setFont(new Font("Monospaced", Font.PLAIN, 9));

            int y = 20;

            g.drawString("        JARMIX", 10, y); y += 15;
            g.drawString("------------------------------", 10, y); y += 15;

            g.drawString("ID Venta: " + ventaId, 10, y); y += 15;
            g.drawString("Fecha: " + LocalDate.now(), 10, y); y += 15;
            g.drawString("Hora: " + LocalTime.now().withNano(0), 10, y); y += 15;
            g.drawString("Vendedor: MARÍA", 10, y); y += 15;

            g.drawString("------------------------------", 10, y); y += 15;
            g.drawString("Prod   Cant  Precio  Subt", 10, y); y += 15;

            DetalleVentasDAO dao = new DetalleVentasDAO();
            ResultSet rs = dao.obtenerDetallesPorVenta(ventaId);

            double total = 0;

            while (rs.next()) {
                String nombre = rs.getString("nombreProducto");
                int cantidad = rs.getInt("cantidad");
                double precio = rs.getDouble("precioUnitario");
                double subtotal = rs.getDouble("subtotal");

                g.drawString(
                    String.format("%-6s %3d %7.2f %7.2f",
                        nombre.length() > 6 ? nombre.substring(0,6) : nombre,
                        cantidad, precio, subtotal),
                    10, y
                );
                y += 15;
                total += subtotal;
            }

            y += 10;
            g.drawString("------------------------------", 10, y); y += 15;
            g.drawString("Total: $" + String.format("%.2f", total), 10, y); y += 15;
            g.drawString("Efectivo: $" + txtEfectivo.getText(), 10, y); y += 15;
            g.drawString("Cambio: $" + txtCambio.getText(), 10, y); y += 20;

            g.drawString("Gracias por su compra", 10, y);

            return Printable.PAGE_EXISTS;
        });

        job.print();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error al imprimir ticket:\n" + e.getMessage());
    }
}*/
//TICKET2    

    private void cargarDepartamentos() {
            cbxDepartamento.removeAllItems();
        for (Departamento d : depDAO.listar()) {
            cbxDepartamento.addItem(d.getNombre());
        }       
    }

     private void cargarTablaDepartamentos() {    
        DefaultTableModel m = (DefaultTableModel) tblDepartamentos.getModel();
        m.setRowCount(0);
        int num = 1;
        for (Departamento d : depDAO.listar()) {
            m.addRow(new Object[]{ num++, d.getNombre() });
        }
    }  

    private void buscarYMostrar() {
        String codigo = txtCodigoEP.getText().trim();
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Escanee o ingrese un código de barras.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Llama a tu DAO para buscar el producto
        Productos p = proDAO.buscarPorCodigo(codigo);
        if (p == null) {
            JOptionPane.showMessageDialog(this,
                "El producto no existe.",
                "No encontrado", JOptionPane.ERROR_MESSAGE);
            // Limpia los campos de detalle
            txtCodigoEP.setText("");
            txtProductoEP.setText("");
            txtCostoEP.setText("$");
            txtPrecioEP.setText("$");
            txtUnidadEP.setText("");
            txtDepartamentoEP.setText("");
        } else {
            // Rellena los campos con los datos encontrados
            txtProductoEP.setText(p.getProducto());
            txtCostoEP.setText("$" + String.valueOf(p.getCosto()));
            txtPrecioEP.setText("$" + String.valueOf(p.getPrecio()));
            txtUnidadEP.setText(p.getUnidadKit()=='U' ? "Unidad" : "Kit");
            txtDepartamentoEP.setText(p.getDepartamento());
        }                    
    }
    
    
    private void cargarDetalle() {    
    String codigo = txtCodigoInv.getText().trim();    
    if (codigo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Escanee o ingrese código.", 
            "Validación", JOptionPane.WARNING_MESSAGE);
        return;
    }
    Productos p = proDAO.buscarPorCodigoConStock(codigo);
    if (p == null) {
        JOptionPane.showMessageDialog(this, "El producto no existe.",
            "No encontrado", JOptionPane.ERROR_MESSAGE);
        // vacía campos:
        txtCodigoInv.setText("");
        txtProductoInv.setText("");
        txtCostoInv.setText("$");
        txtPrecioInv.setText("$");
        txtUnidadInv.setText("");
        txtDepartamentoInv.setText("");
        txtStockActual.setText("");
    } else {
        // rellena:
        txtProductoInv.setText(p.getProducto());
        txtCostoInv.setText("$" + String.valueOf(p.getCosto()));
        txtPrecioInv.setText("$" + String.valueOf(p.getPrecio()));
        txtUnidadInv.setText(p.getUnidadKit()=='U'?"Unidad":"Kit");
        txtDepartamentoInv.setText(p.getDepartamento());
        txtStockActual.setText(String.valueOf(p.getStock()));

        
        int stock = p.getStock();
        txtStockActual.setText(String.valueOf(stock));
        
        // Ajusta el spinner para restar: como máximo stock-1 (si stock>1)
        int maxSub = Math.max(stock - 1, 0);
        spinnerSub.setModel(new SpinnerNumberModel(0, 0, maxSub, 1));

        // Si no hay al menos 2 en stock, deshabilita el substract
        spinnerSub.setEnabled(stock > 1);

        // Spinner de agregar sigue igual:
        spinnerAdd.setModel(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));
        
        /*int stock = p.getStock();
        txtStockActual.setText(String.valueOf(stock));

        // modelo de restar: mínimo=0, máximo=stock, paso=1
        spinnerSub.setModel(new SpinnerNumberModel(0, 0, stock, 1));
        // y de agregar: solo mínimo=0 (sin tope)
        spinnerAdd.setModel(new SpinnerNumberModel(0, 0, Integer.MAX_VALUE, 1));*/        
        
        // habilita spinners y botón:
        spinnerAdd.setEnabled(true);
        spinnerSub.setEnabled(true);
        //btnAgregarCantidad.setEnabled(true);
      }        
    }
    
    private void cargarComboDepartamentos() {
    cbxDepReporte.removeAllItems();
    cbxDepReporte.addItem("Todos");
    for (Departamento d : depDAO.listar()) {
        cbxDepReporte.addItem(d.getNombre());
    }
    cbxDepReporte.addActionListener(e -> {
        int idx = cbxDepReporte.getSelectedIndex();
        int deptId = idx==0 ? 0 : depDAO.listar().get(idx-1).getId();
        cargarReporte(deptId);
    });
  }
    
    
    private void cargarReporte(int deptId) {
    // 1) Llena la tabla
    DefaultTableModel m = (DefaultTableModel) tblReporte.getModel();
    m.setRowCount(0);
    double totalCosto = 0;
    int totalProd   = 0;
    List<Productos> lista = proDAO.listarPorDepartamento(deptId);
    for (Productos p : lista) {
        m.addRow(new Object[]{
            p.getCodigoBarras(),
            p.getProducto(),
            
            // <-- Se añadió Locale.US                  
            "$" + String.format(Locale.US, "%.2f", p.getCosto()),
            "$" + String.format(Locale.US, "%.2f", p.getPrecio()),

            //String.format("%.2f", p.getCosto()),
            //String.format("%.2f", p.getPrecio()),
            
            p.getUnidadKit()=='U'?"Unidad":"Kit",
            p.getDepartamento(),
            p.getStock()
        });
        totalCosto += p.getCosto() * p.getStock();
        totalProd  += p.getStock();
    }
    // 2) Actualiza los campos de totales
    // <-- También se añadió Locale.US aquí
    txtTotalCosto.setText("$" + String.format(Locale.US, "%.2f", totalCosto));    
    txtTotalProd .setText(String.valueOf(totalProd));
  }
    
    
    
    
    
    
    
    
    /** Método auxiliar para recalcular y volcar el total de la venta */
    /*private void actualizarTotal() {
        DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
        double total = 0;
        for (int r = 0; r < m.getRowCount(); r++) {
            total += (Double) m.getValueAt(r, 4);
        }
        txtTotalVV.setText("$" + String.format(Locale.US, "%.2f", total));
    }*/
    
    private void actualizarTotal() {
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    double total = 0;
    for (int i = 0; i < m.getRowCount(); i++) {
        // 1) obtenemos el texto de la celda, que viene formateado con "$" y quizá ","
        String cell = m.getValueAt(i, 4).toString();
        // 2) lo limpiamos
        String clean = cell.replace("$", "").replace(",", "");
        // 3) parseamos
        try {
            total += Double.parseDouble(clean);
        } catch (NumberFormatException ex) {
            // si por alguna razón no es un número, lo ignoramos
        }
    }
    // 4) volvemos a formatear con dos decimales y el $
    txtTotalVV.setText("$" + String.format(Locale.US,"%.2f", total));    
    }
    
    /*PROBADO
    private void actualizarTotal() {
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    double total = 0;
    for (int r = 0; r < m.getRowCount(); r++) {
        // 1) obtén el valor crudo de la celda
        String cell = m.getValueAt(r, 4).toString();
        // 2) limpia todo excepto dígitos y punto
        String clean = cell.replaceAll("[^\\d.]", "");
        // 3) parsea a double
        try {
            total += Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            // ignora errores de formato
        }
    }
    // 4) formatea de vuelta
    txtTotalVV.setText("$" + String.format(Locale.US,"$%.2f", total));
}*/
    /*PROBADO
    private void actualizarTotal() {
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    double total = 0;
    for (int r = 0; r < m.getRowCount(); r++) {
        // 1) obtén el valor crudo de la celda
        String cell = m.getValueAt(r, 4).toString();
        // 2) limpia todo excepto dígitos y punto
        String clean = cell.replaceAll("[^\\d.]", "");
        // 3) parsea a double
        try {
            total += Double.parseDouble(clean);
        } catch (NumberFormatException e) {
            // ignora errores de formato
        }
    }
    // 4) formatea de vuelta
    txtTotalVV.setText("$" + String.format(Locale.US,"$%.2f", total));
}*/
    
    /*PROBADO
    private void actualizarTotal() {
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    double totalVenta = 0;

    for (int r = 0; r < m.getRowCount(); r++) {
        // 1) obtenemos el texto bruto del Subtotal (columna 4)
        String cell = m.getValueAt(r, 4).toString();   // ej. "$1,234.56" o "1234.56"

        // 2) limpiamos símbolos: quitamos signo de moneda y separadores de miles
        cell = cell.replace("$", "")
                   .replace(",", "");                // "1234.56"

        // 3) parseamos a double
        try {
            totalVenta += Double.parseDouble(cell);
        } catch (NumberFormatException e) {
            // por si hubiera un formato inesperado, lo ignoramos
        }
    }

    // 4) formateamos el resultado con dos decimales y signo de $
    txtTotalVV.setText("$" + String.format(Locale.US,"$%.2f", totalVenta));                
}*/


private void actualizarTotalCobro() {
    // txtTotalVV ya tiene algo como "$123.45"
    String totalVV = txtTotalVV.getText().replace("$", "").trim();
    txtTotalC.setText(totalVV);
}


    







// Suponiendo que tu clase se llama VentaDao.java
/*public int insertarVenta(double total) throws SQLException {
    String sql = "INSERT INTO Ventas (total) VALUES (?)";
    try (Connection conn = Conexion.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setDouble(1, total);
        ps.executeUpdate();

        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) {
                return rs.getInt(1); // ID autogenerado
            } else {
                throw new SQLException("No se pudo obtener el ID de la venta.");
            }
        }
    }
}*/







    
   

    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        unidadKitGroup = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        btnInventario = new javax.swing.JButton();
        btnGestionVentas = new javax.swing.JButton();
        LabelVendedor = new javax.swing.JLabel();
        tipo = new javax.swing.JLabel();
        btnProductos = new javax.swing.JButton();
        btnVentas = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jTabbedPaneProductos = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblVenta = new javax.swing.JTable();
        btnCancelarP = new javax.swing.JButton();
        btnGenerarVenta = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        btnCancelarV = new javax.swing.JButton();
        txtTotalVV = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        txtCodigoVenta = new javax.swing.JTextField();
        txtCantidadVV = new javax.swing.JTextField();
        btnAgregarP = new javax.swing.JButton();
        btnRestarP = new javax.swing.JButton();
        jLabel46 = new javax.swing.JLabel();
        jPanel14 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        btnEliminarProd = new javax.swing.JButton();
        btnCancelarProd = new javax.swing.JButton();
        txtCodigoEP = new javax.swing.JTextField();
        txtProductoEP = new javax.swing.JTextField();
        txtUnidadEP = new javax.swing.JTextField();
        txtCostoEP = new javax.swing.JTextField();
        txtDepartamentoEP = new javax.swing.JTextField();
        txtPrecioEP = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jPanel16 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jLabel39 = new javax.swing.JLabel();
        jLabel40 = new javax.swing.JLabel();
        jLabel41 = new javax.swing.JLabel();
        jLabel42 = new javax.swing.JLabel();
        txtEfectivo = new javax.swing.JTextField();
        txtCambio = new javax.swing.JTextField();
        btncancelar = new javax.swing.JButton();
        btnpagar = new javax.swing.JButton();
        btncobrar = new javax.swing.JButton();
        txtTotalC = new javax.swing.JTextField();
        jPanel18 = new javax.swing.JPanel();
        jPanel19 = new javax.swing.JPanel();
        jLabel43 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        tblDetalleVenta = new javax.swing.JTable();
        jButton1DESCARGAR = new javax.swing.JButton();
        jLabel45 = new javax.swing.JLabel();
        GANANCIA = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        TOTAL = new javax.swing.JTextField();
        jScrollPane8 = new javax.swing.JScrollPane();
        tblFechayhoraVenta = new javax.swing.JTable();
        jMonthChooser1MES = new com.toedter.calendar.JMonthChooser();
        jDateChooser1DIA = new com.toedter.calendar.JDateChooser();
        jLabel48 = new javax.swing.JLabel();
        jLabel49 = new javax.swing.JLabel();
        jPanel7 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        txteliminarDep = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        btneli = new javax.swing.JButton();
        btncancel = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblDepartamentos = new javax.swing.JTable();
        jLabel14 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        btnGuardarDep = new javax.swing.JButton();
        btnCancelarDep = new javax.swing.JButton();
        txtNombreDep = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        btnNuevoDep = new javax.swing.JButton();
        btnEliminarDep = new javax.swing.JButton();
        jPanelnventario = new javax.swing.JPanel();
        BTNREPORT = new javax.swing.JButton();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        btnAgregarCantidad = new javax.swing.JButton();
        txtCodigoInv = new javax.swing.JTextField();
        txtProductoInv = new javax.swing.JTextField();
        txtStockActual = new javax.swing.JTextField();
        spinnerAdd = new javax.swing.JSpinner();
        spinnerSub = new javax.swing.JSpinner();
        txtDepartamentoInv = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        txtUnidadInv = new javax.swing.JTextField();
        jLabel35 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        txtCostoInv = new javax.swing.JTextField();
        txtPrecioInv = new javax.swing.JTextField();
        panel_Departamentos = new javax.swing.JPanel();
        jLabel31 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        cbxDepReporte = new javax.swing.JComboBox<>();
        btnDescargarRI = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblReporte = new javax.swing.JTable();
        txtTotalCosto = new javax.swing.JTextField();
        txtTotalProd = new javax.swing.JTextField();
        jPanelProductos = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jLabel22 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        txtProducto = new javax.swing.JTextField();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnDepartamentos = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnNuevo = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        txtCosto = new javax.swing.JTextField();
        lblUnokit = new javax.swing.JLabel();
        rbtnUnidad = new javax.swing.JRadioButton();
        rbtnKit = new javax.swing.JRadioButton();
        cbxDepartamento = new javax.swing.JComboBox<>();
        jLabel38 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel1.setBackground(new java.awt.Color(69, 8, 206));

        btnInventario.setBackground(new java.awt.Color(153, 153, 153));
        btnInventario.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnInventario.setForeground(new java.awt.Color(0, 0, 0));
        btnInventario.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/ayuda.png"))); // NOI18N
        btnInventario.setText("Inventario");
        btnInventario.setToolTipText("");
        btnInventario.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnInventario.setFocusable(false);
        btnInventario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInventarioActionPerformed(evt);
            }
        });

        btnGestionVentas.setBackground(new java.awt.Color(153, 153, 153));
        btnGestionVentas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGestionVentas.setForeground(new java.awt.Color(0, 0, 0));
        btnGestionVentas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/compras.png"))); // NOI18N
        btnGestionVentas.setText("Gestión de ventas");
        btnGestionVentas.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnGestionVentas.setFocusable(false);
        btnGestionVentas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGestionVentasActionPerformed(evt);
            }
        });

        LabelVendedor.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        LabelVendedor.setForeground(new java.awt.Color(255, 255, 255));
        LabelVendedor.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        LabelVendedor.setText("ADMINISTRADOR");

        tipo.setForeground(new java.awt.Color(255, 255, 255));

        btnProductos.setBackground(new java.awt.Color(153, 153, 153));
        btnProductos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnProductos.setForeground(new java.awt.Color(0, 0, 0));
        btnProductos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/producto.png"))); // NOI18N
        btnProductos.setText("Registrar productos");
        btnProductos.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnProductos.setFocusable(false);
        btnProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnProductosMouseClicked(evt);
            }
        });
        btnProductos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnProductosActionPerformed(evt);
            }
        });

        btnVentas.setBackground(new java.awt.Color(153, 153, 153));
        btnVentas.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVentas.setForeground(new java.awt.Color(0, 0, 0));
        btnVentas.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/compras.png"))); // NOI18N
        btnVentas.setText("Ventas");
        btnVentas.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        btnVentas.setFocusable(false);
        btnVentas.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVentasActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(btnInventario, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnGestionVentas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(btnProductos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(LabelVendedor, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(tipo)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
            .addComponent(btnVentas, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(130, 130, 130)
                .addComponent(LabelVendedor)
                .addGap(18, 18, 18)
                .addComponent(tipo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(btnProductos, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(70, 70, 70)
                .addComponent(btnInventario, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(70, 70, 70)
                .addComponent(btnVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(70, 70, 70)
                .addComponent(btnGestionVentas, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(96, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 200, 640));

        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/encabezado.png"))); // NOI18N
        jLabel2.setText("jjj");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 0, 950, 170));

        jTabbedPaneProductos.setBackground(new java.awt.Color(255, 255, 255));
        jTabbedPaneProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTabbedPaneProductosMouseClicked(evt);
            }
        });

        jPanel2.setBackground(new java.awt.Color(204, 204, 255));
        jPanel2.setForeground(new java.awt.Color(204, 204, 255));
        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel6.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel6.setText("VENTANA VENTA");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 10, 260, 40));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 255));
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 120, -1, -1));

        tblVenta.setBackground(new java.awt.Color(204, 204, 204));
        tblVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "CÓDIGO DE BARRAS", "NOMBRE PRODUCTO", "CANTIDAD", "PRECIO", "SUBTOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblVenta.setSelectionBackground(new java.awt.Color(153, 153, 255));
        tblVenta.setShowGrid(false);
        tblVenta.getTableHeader().setReorderingAllowed(false);
        jScrollPane1.setViewportView(tblVenta);
        if (tblVenta.getColumnModel().getColumnCount() > 0) {
            tblVenta.getColumnModel().getColumn(0).setResizable(false);
            tblVenta.getColumnModel().getColumn(0).setPreferredWidth(90);
            tblVenta.getColumnModel().getColumn(1).setResizable(false);
            tblVenta.getColumnModel().getColumn(1).setPreferredWidth(90);
            tblVenta.getColumnModel().getColumn(2).setResizable(false);
            tblVenta.getColumnModel().getColumn(2).setPreferredWidth(20);
            tblVenta.getColumnModel().getColumn(3).setResizable(false);
            tblVenta.getColumnModel().getColumn(3).setPreferredWidth(50);
            tblVenta.getColumnModel().getColumn(4).setResizable(false);
        }

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 100, 890, 270));

        btnCancelarP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancelarP.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/eliminar.png"))); // NOI18N
        btnCancelarP.setText("Cancelar Producto");
        btnCancelarP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarPActionPerformed(evt);
            }
        });
        jPanel2.add(btnCancelarP, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 380, 180, 40));

        btnGenerarVenta.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnGenerarVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/print.png"))); // NOI18N
        btnGenerarVenta.setText("Cobrar");
        btnGenerarVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarVentaActionPerformed(evt);
            }
        });
        jPanel2.add(btnGenerarVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(800, 380, -1, 45));

        jLabel10.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel10.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/money.png"))); // NOI18N
        jLabel10.setText("TOTAL:");
        jPanel2.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(600, 390, 80, 30));

        btnCancelarV.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnCancelarV.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/eliminar.png"))); // NOI18N
        btnCancelarV.setText("Cancelar Venta");
        btnCancelarV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarVActionPerformed(evt);
            }
        });
        jPanel2.add(btnCancelarV, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 380, 180, 40));

        txtTotalVV.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalVV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalVVActionPerformed(evt);
            }
        });
        jPanel2.add(txtTotalVV, new org.netbeans.lib.awtextra.AbsoluteConstraints(680, 390, 90, -1));

        jLabel18.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel18.setText("CÓDIGO DEL PRODUCTO:");
        jPanel2.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 70, -1, -1));

        txtCodigoVenta.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtCodigoVenta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoVentaActionPerformed(evt);
            }
        });
        jPanel2.add(txtCodigoVenta, new org.netbeans.lib.awtextra.AbsoluteConstraints(190, 60, 150, -1));

        txtCantidadVV.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jPanel2.add(txtCantidadVV, new org.netbeans.lib.awtextra.AbsoluteConstraints(610, 60, 90, -1));

        btnAgregarP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnAgregarP.setText("Agregar");
        btnAgregarP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarPActionPerformed(evt);
            }
        });
        jPanel2.add(btnAgregarP, new org.netbeans.lib.awtextra.AbsoluteConstraints(720, 60, -1, -1));

        btnRestarP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnRestarP.setText("Restar");
        btnRestarP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRestarPActionPerformed(evt);
            }
        });
        jPanel2.add(btnRestarP, new org.netbeans.lib.awtextra.AbsoluteConstraints(830, 60, -1, -1));

        jLabel46.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel46.setText("CANTIDAD DEL PRODUCTO:");
        jPanel2.add(jLabel46, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 70, -1, -1));

        jTabbedPaneProductos.addTab("2", jPanel2);

        jPanel14.setBackground(new java.awt.Color(204, 204, 255));

        jLabel11.setBackground(new java.awt.Color(51, 255, 51));
        jLabel11.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel11.setText("ELIMINAR PRODUCTO");

        jLabel3.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel3.setText("CÓDIGO DE BARRAS:");

        jLabel4.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel4.setText("PRODUCTO:");

        jLabel5.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel5.setText("SE VENDE POR:");

        jLabel8.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel8.setText("COSTO:");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("DEPARTAMENTO:");

        btnEliminarProd.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/eliminar.png"))); // NOI18N
        btnEliminarProd.setText("Eliminar");
        btnEliminarProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarProdActionPerformed(evt);
            }
        });

        btnCancelarProd.setText("Cancelar");
        btnCancelarProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarProdActionPerformed(evt);
            }
        });

        txtCodigoEP.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtCodigoEP.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoEPActionPerformed(evt);
            }
        });

        txtProductoEP.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtUnidadEP.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtCostoEP.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtDepartamentoEP.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtPrecioEP.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel16.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel16.setText("PRECIO:");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(280, 280, 280)
                        .addComponent(btnEliminarProd)
                        .addGap(53, 53, 53)
                        .addComponent(btnCancelarProd, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGap(156, 156, 156)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel9)
                            .addComponent(jLabel8)
                            .addComponent(jLabel4)
                            .addComponent(jLabel16)
                            .addComponent(jLabel5)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCostoEP, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPrecioEP, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtUnidadEP, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtDepartamentoEP, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(txtCodigoEP, javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(txtProductoEP, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 198, Short.MAX_VALUE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 298, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(42, 42, 42)))
                .addContainerGap(408, Short.MAX_VALUE))
        );
        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtCodigoEP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtProductoEP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtCostoEP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtPrecioEP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16))
                .addGap(18, 18, 18)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtUnidadEP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtDepartamentoEP, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEliminarProd)
                    .addComponent(btnCancelarProd, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(68, 68, 68))
        );

        jTabbedPaneProductos.addTab("8", jPanel14);

        jPanel16.setBackground(new java.awt.Color(204, 204, 255));

        jLabel26.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel26.setText("VENTANA COBRAR");

        jLabel39.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel39.setText("TOTAL A COBRAR");

        jLabel40.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel40.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/money.png"))); // NOI18N
        jLabel40.setText("TOTAL:");

        jLabel41.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel41.setText("EFECTIVO:");

        jLabel42.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel42.setText("CAMBIO:");

        txtEfectivo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtEfectivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEfectivoActionPerformed(evt);
            }
        });

        txtCambio.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        btncancelar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btncancelar.setText("Cancelar");
        btncancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btncancelarActionPerformed(evt);
            }
        });

        btnpagar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnpagar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/print.png"))); // NOI18N
        btnpagar.setText("Cobrar e imprimir ticket");
        btnpagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnpagarActionPerformed(evt);
            }
        });

        btncobrar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btncobrar.setText("Cobrar y solo registrar");
        btncobrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btncobrarActionPerformed(evt);
            }
        });

        txtTotalC.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalCActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(131, 131, 131)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel16Layout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addComponent(jLabel39))
                            .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel16Layout.createSequentialGroup()
                                    .addGap(89, 89, 89)
                                    .addComponent(txtEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel16Layout.createSequentialGroup()
                                        .addComponent(jLabel40)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtTotalC, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel16Layout.createSequentialGroup()
                                        .addGap(10, 10, 10)
                                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel42)
                                            .addComponent(jLabel41))
                                        .addGap(18, 18, 18)
                                        .addComponent(txtCambio, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(117, 117, 117)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(btnpagar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btncobrar, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btncancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGap(291, 291, 291)
                        .addComponent(jLabel26, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(249, Short.MAX_VALUE))
        );
        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addComponent(jLabel26)
                .addGap(51, 51, 51)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addComponent(btnpagar)
                        .addGap(30, 30, 30)
                        .addComponent(btncobrar, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(btncancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addComponent(jLabel39)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtTotalC, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(28, 28, 28)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel41)
                            .addComponent(txtEfectivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(16, 16, 16)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel42)
                            .addComponent(txtCambio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(0, 105, Short.MAX_VALUE))
        );

        jTabbedPaneProductos.addTab("11", jPanel16);

        jPanel19.setBackground(new java.awt.Color(204, 204, 255));

        jLabel43.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel43.setText("GESTION DE VENTAS");

        tblDetalleVenta.setBackground(new java.awt.Color(204, 204, 204));
        tblDetalleVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "PRODUCTO", "CANTIDAD", "PRECIO", "SUBTOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDetalleVenta.setSelectionBackground(new java.awt.Color(153, 153, 255));
        tblDetalleVenta.getTableHeader().setReorderingAllowed(false);
        jScrollPane7.setViewportView(tblDetalleVenta);
        if (tblDetalleVenta.getColumnModel().getColumnCount() > 0) {
            tblDetalleVenta.getColumnModel().getColumn(0).setResizable(false);
            tblDetalleVenta.getColumnModel().getColumn(0).setPreferredWidth(100);
            tblDetalleVenta.getColumnModel().getColumn(1).setResizable(false);
            tblDetalleVenta.getColumnModel().getColumn(2).setResizable(false);
            tblDetalleVenta.getColumnModel().getColumn(3).setResizable(false);
        }

        jButton1DESCARGAR.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        jButton1DESCARGAR.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/print.png"))); // NOI18N
        jButton1DESCARGAR.setText("Descargar");
        jButton1DESCARGAR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1DESCARGARActionPerformed(evt);
            }
        });

        jLabel45.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel45.setText("GANANCIA:");

        GANANCIA.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel47.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel47.setText("TOTAL:");

        TOTAL.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        tblFechayhoraVenta.setBackground(new java.awt.Color(204, 204, 204));
        tblFechayhoraVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "FECHA HORA", "TOTAL"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, true, true
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblFechayhoraVenta.setSelectionBackground(new java.awt.Color(153, 153, 255));
        tblFechayhoraVenta.getTableHeader().setReorderingAllowed(false);
        jScrollPane8.setViewportView(tblFechayhoraVenta);
        if (tblFechayhoraVenta.getColumnModel().getColumnCount() > 0) {
            tblFechayhoraVenta.getColumnModel().getColumn(0).setResizable(false);
        }

        jMonthChooser1MES.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jDateChooser1DIA.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N

        jLabel48.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel48.setText("MES:");

        jLabel49.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel49.setText("DÍA:");

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel19Layout.createSequentialGroup()
                                .addGap(320, 320, 320)
                                .addComponent(jLabel45)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(GANANCIA, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(106, 106, 106)
                                .addComponent(jLabel47)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(TOTAL, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 182, Short.MAX_VALUE))
                            .addGroup(jPanel19Layout.createSequentialGroup()
                                .addComponent(jLabel49)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jDateChooser1DIA, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(52, 52, 52)
                                .addComponent(jLabel48)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jMonthChooser1MES, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton1DESCARGAR, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(91, 91, 91))))
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 669, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel19Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel43)
                .addGap(344, 344, 344))
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel19Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel43)
                .addGap(19, 19, 19)
                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jMonthChooser1MES, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
                            .addComponent(jDateChooser1DIA, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel49, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel48, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(21, 21, 21)
                        .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel19Layout.createSequentialGroup()
                                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel47)
                                    .addComponent(TOTAL, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(GANANCIA, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel45)))
                            .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE))
                        .addGap(21, 21, 21))
                    .addGroup(jPanel19Layout.createSequentialGroup()
                        .addComponent(jButton1DESCARGAR, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        javax.swing.GroupLayout jPanel18Layout = new javax.swing.GroupLayout(jPanel18);
        jPanel18.setLayout(jPanel18Layout);
        jPanel18Layout.setHorizontalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel18Layout.setVerticalGroup(
            jPanel18Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        jTabbedPaneProductos.addTab("10", jPanel18);

        jPanel7.setBackground(new java.awt.Color(204, 204, 255));

        jLabel15.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel15.setText("ELIMINAR DEPARTAMENTO");

        txteliminarDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txteliminarDepActionPerformed(evt);
            }
        });

        jLabel17.setText("NOMBRE ");

        btneli.setText("ELIMINAR");
        btneli.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btneliActionPerformed(evt);
            }
        });

        btncancel.setText("CANCELAR");
        btncancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btncancelActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(109, 109, 109)
                        .addComponent(jLabel15))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(136, 136, 136)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGap(32, 32, 32)
                                .addComponent(btneli)
                                .addGap(29, 29, 29)
                                .addComponent(btncancel))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(jLabel17)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txteliminarDep, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(507, Short.MAX_VALUE))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(108, 108, 108)
                .addComponent(jLabel15)
                .addGap(39, 39, 39)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txteliminarDep, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17))
                .addGap(61, 61, 61)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btneli, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btncancel, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(137, Short.MAX_VALUE))
        );

        jTabbedPaneProductos.addTab("13", jPanel7);

        jPanel3.setBackground(new java.awt.Color(204, 204, 255));

        tblDepartamentos.setBackground(new java.awt.Color(204, 204, 204));
        tblDepartamentos.setForeground(new java.awt.Color(0, 0, 0));
        tblDepartamentos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Número", "Departamento"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblDepartamentos.setSelectionBackground(new java.awt.Color(153, 153, 255));
        tblDepartamentos.setSelectionForeground(new java.awt.Color(0, 0, 0));
        tblDepartamentos.getTableHeader().setReorderingAllowed(false);
        jScrollPane2.setViewportView(tblDepartamentos);
        if (tblDepartamentos.getColumnModel().getColumnCount() > 0) {
            tblDepartamentos.getColumnModel().getColumn(0).setResizable(false);
            tblDepartamentos.getColumnModel().getColumn(0).setPreferredWidth(1);
            tblDepartamentos.getColumnModel().getColumn(1).setResizable(false);
            tblDepartamentos.getColumnModel().getColumn(1).setPreferredWidth(100);
        }

        jLabel14.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel14.setText("DEPARTAMENTOS");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel12.setText("NUEVO DEPARTAMENTO");

        btnGuardarDep.setText("GUARDAR");
        btnGuardarDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarDepActionPerformed(evt);
            }
        });

        btnCancelarDep.setText("CANCELAR");
        btnCancelarDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarDepActionPerformed(evt);
            }
        });

        txtNombreDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreDepActionPerformed(evt);
            }
        });

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel13.setText("NOMBRE");

        btnNuevoDep.setText("NUEVO DEPARTAMENTO");
        btnNuevoDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoDepActionPerformed(evt);
            }
        });

        btnEliminarDep.setText("ELIMINAR");
        btnEliminarDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarDepActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 283, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(79, 79, 79)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(btnNuevoDep)
                                        .addGap(70, 70, 70)
                                        .addComponent(btnEliminarDep, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(jLabel13)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtNombreDep, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(48, 48, 48)
                                        .addComponent(jLabel12))))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(132, 132, 132)
                                .addComponent(btnGuardarDep)
                                .addGap(46, 46, 46)
                                .addComponent(btnCancelarDep))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(301, 301, 301)
                        .addComponent(jLabel14)))
                .addContainerGap(205, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(26, Short.MAX_VALUE)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 332, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(36, 36, 36))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnNuevoDep, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnEliminarDep, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(31, 31, 31)
                        .addComponent(jLabel12)
                        .addGap(32, 32, 32)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13)
                            .addComponent(txtNombreDep, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(57, 57, 57)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnCancelarDep, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnGuardarDep, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(90, 90, 90))))
        );

        jTabbedPaneProductos.addTab("12", jPanel3);

        jPanelnventario.setBackground(new java.awt.Color(204, 204, 255));

        BTNREPORT.setText("REPORTE INVENTARIO");
        BTNREPORT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BTNREPORTActionPerformed(evt);
            }
        });

        jLabel19.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel19.setText("CÓDIGO DE BARRAS:");

        jLabel20.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel20.setText("PRODUCTO:");

        jLabel21.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel21.setText("CANTIDAD ACTUAL:");

        jLabel27.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel27.setText("AGREGAR CANTIDAD:");

        jLabel28.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel28.setText("RESTAR CANTIDAD:");

        jLabel29.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel29.setText("DEPARTAMENTO:");

        jLabel30.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel30.setText("INVENTARIO");

        btnAgregarCantidad.setText("AGREGAR CANTIDAD");
        btnAgregarCantidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgregarCantidadActionPerformed(evt);
            }
        });

        txtCodigoInv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtCodigoInv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtCodigoInvActionPerformed(evt);
            }
        });

        txtProductoInv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtProductoInv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtProductoInvActionPerformed(evt);
            }
        });

        txtStockActual.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtStockActual.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtStockActualActionPerformed(evt);
            }
        });

        spinnerAdd.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        spinnerSub.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtDepartamentoInv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel33.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel33.setText("SE VENDE POR:");

        txtUnidadInv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel35.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel35.setText("COSTO:");

        jLabel37.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel37.setText("PRECIO:");

        txtCostoInv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        txtPrecioInv.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        javax.swing.GroupLayout jPanelnventarioLayout = new javax.swing.GroupLayout(jPanelnventario);
        jPanelnventario.setLayout(jPanelnventarioLayout);
        jPanelnventarioLayout.setHorizontalGroup(
            jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelnventarioLayout.createSequentialGroup()
                .addGap(75, 75, 75)
                .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel33)
                            .addComponent(jLabel37))
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanelnventarioLayout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(txtPrecioInv, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(txtUnidadInv, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanelnventarioLayout.createSequentialGroup()
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel20)
                            .addComponent(jLabel19)
                            .addComponent(jLabel35))
                        .addGap(18, 18, 18)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtCodigoInv, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtProductoInv, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtCostoInv, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(91, 91, 91)
                .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                        .addComponent(jLabel29)
                        .addGap(18, 18, 18)
                        .addComponent(txtDepartamentoInv, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel21)
                            .addComponent(jLabel27)
                            .addComponent(jLabel28))
                        .addGap(18, 18, 18)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(spinnerAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtStockActual, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(spinnerSub, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnAgregarCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(93, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                        .addComponent(BTNREPORT, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(382, 382, 382))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanelnventarioLayout.createSequentialGroup()
                        .addComponent(jLabel30)
                        .addGap(400, 400, 400))))
        );
        jPanelnventarioLayout.setVerticalGroup(
            jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanelnventarioLayout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(jLabel30)
                .addGap(36, 36, 36)
                .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanelnventarioLayout.createSequentialGroup()
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel19)
                            .addComponent(txtCodigoInv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel20)
                            .addComponent(txtProductoInv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel35)
                            .addComponent(txtCostoInv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtPrecioInv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel37))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtUnidadInv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel33)))
                    .addGroup(jPanelnventarioLayout.createSequentialGroup()
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel29)
                            .addComponent(txtDepartamentoInv, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtStockActual, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel21))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(spinnerAdd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel27))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanelnventarioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(spinnerSub, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel28, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnAgregarCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, 21, Short.MAX_VALUE)
                .addComponent(BTNREPORT, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(60, 60, 60))
        );

        jTabbedPaneProductos.addTab("14", jPanelnventario);

        panel_Departamentos.setBackground(new java.awt.Color(204, 204, 255));

        jLabel31.setFont(new java.awt.Font("Tahoma", 1, 24)); // NOI18N
        jLabel31.setText("REPORTE DE INVENTARIO");

        jLabel32.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel32.setText("COSTO DEL INVENTARIO:");

        jLabel34.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel34.setText("CANTIDAD DE PRODUCTOS:");

        jLabel36.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel36.setText("DEPARTAMENTO:");

        cbxDepReporte.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cbxDepReporte.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbxDepReporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cbxDepReporteActionPerformed(evt);
            }
        });

        btnDescargarRI.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnDescargarRI.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/print.png"))); // NOI18N
        btnDescargarRI.setText("Descargar");
        btnDescargarRI.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDescargarRIActionPerformed(evt);
            }
        });

        tblReporte.setBackground(new java.awt.Color(204, 204, 204));
        tblReporte.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblReporte.setForeground(new java.awt.Color(0, 0, 0));
        tblReporte.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "CÓDIGO DE BARRAS", "PRODUCTO", "COSTO", "PRECIO", "SE VENDE POR", "DEPARTAMENTO", "STOCK"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblReporte.setGridColor(new java.awt.Color(0, 0, 0));
        tblReporte.setSelectionBackground(new java.awt.Color(153, 153, 255));
        tblReporte.setSelectionForeground(new java.awt.Color(0, 0, 0));
        tblReporte.getTableHeader().setReorderingAllowed(false);
        jScrollPane3.setViewportView(tblReporte);
        if (tblReporte.getColumnModel().getColumnCount() > 0) {
            tblReporte.getColumnModel().getColumn(0).setResizable(false);
            tblReporte.getColumnModel().getColumn(0).setPreferredWidth(80);
            tblReporte.getColumnModel().getColumn(1).setResizable(false);
            tblReporte.getColumnModel().getColumn(1).setPreferredWidth(80);
            tblReporte.getColumnModel().getColumn(2).setResizable(false);
            tblReporte.getColumnModel().getColumn(2).setPreferredWidth(30);
            tblReporte.getColumnModel().getColumn(3).setResizable(false);
            tblReporte.getColumnModel().getColumn(3).setPreferredWidth(30);
            tblReporte.getColumnModel().getColumn(4).setResizable(false);
            tblReporte.getColumnModel().getColumn(4).setPreferredWidth(30);
            tblReporte.getColumnModel().getColumn(5).setResizable(false);
            tblReporte.getColumnModel().getColumn(5).setPreferredWidth(80);
            tblReporte.getColumnModel().getColumn(6).setResizable(false);
            tblReporte.getColumnModel().getColumn(6).setPreferredWidth(30);
        }

        txtTotalCosto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalCosto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalCostoActionPerformed(evt);
            }
        });

        txtTotalProd.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtTotalProd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtTotalProdActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout panel_DepartamentosLayout = new javax.swing.GroupLayout(panel_Departamentos);
        panel_Departamentos.setLayout(panel_DepartamentosLayout);
        panel_DepartamentosLayout.setHorizontalGroup(
            panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel_DepartamentosLayout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 869, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(panel_DepartamentosLayout.createSequentialGroup()
                        .addGroup(panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, panel_DepartamentosLayout.createSequentialGroup()
                                .addComponent(jLabel32)
                                .addGap(18, 18, 18)
                                .addComponent(txtTotalCosto, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(panel_DepartamentosLayout.createSequentialGroup()
                                .addComponent(jLabel36)
                                .addGap(18, 18, 18)
                                .addComponent(cbxDepReporte, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnDescargarRI, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel_DepartamentosLayout.createSequentialGroup()
                                .addComponent(jLabel34)
                                .addGap(18, 18, 18)
                                .addComponent(txtTotalProd, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(43, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, panel_DepartamentosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel31)
                .addGap(303, 303, 303))
        );
        panel_DepartamentosLayout.setVerticalGroup(
            panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panel_DepartamentosLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel31)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel36)
                    .addComponent(btnDescargarRI)
                    .addComponent(cbxDepReporte, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(panel_DepartamentosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel32)
                    .addComponent(jLabel34)
                    .addComponent(txtTotalCosto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTotalProd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 267, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPaneProductos.addTab("15", panel_Departamentos);

        jPanelProductos.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jPanel11.setBackground(new java.awt.Color(204, 204, 255));
        jPanel11.setBorder(javax.swing.BorderFactory.createTitledBorder("Nuevo Producto"));

        jLabel22.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel22.setText("CÓDIGO DE BARRAS:");

        txtCodigo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel23.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel23.setText("PRODUCTO:");

        txtProducto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        jLabel24.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel24.setText("DEPARTAMENTO:");

        jLabel25.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel25.setText("PRECIO:");

        txtPrecio.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        txtPrecio.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyTyped(java.awt.event.KeyEvent evt) {
                txtPrecioKeyTyped(evt);
            }
        });

        btnGuardar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnGuardar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/GuardarTodo.png"))); // NOI18N
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnDepartamentos.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnDepartamentos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/Actualizar (2).png"))); // NOI18N
        btnDepartamentos.setText("Departamentos");
        btnDepartamentos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDepartamentosActionPerformed(evt);
            }
        });

        btnEliminar.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnEliminar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/eliminar.png"))); // NOI18N
        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEliminarActionPerformed(evt);
            }
        });

        btnNuevo.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        btnNuevo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Img/nuevo.png"))); // NOI18N
        btnNuevo.setText("Nuevo");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        jLabel1.setText("COSTO:");

        txtCosto.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N

        lblUnokit.setFont(new java.awt.Font("Tahoma", 1, 12)); // NOI18N
        lblUnokit.setText("SE VENDE POR:");

        unidadKitGroup.add(rbtnUnidad);
        rbtnUnidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rbtnUnidad.setText("Unidad ");

        unidadKitGroup.add(rbtnKit);
        rbtnKit.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        rbtnKit.setText("Kit");

        cbxDepartamento.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        cbxDepartamento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGap(47, 47, 47)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel25)
                            .addComponent(jLabel24))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtCosto, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cbxDepartamento, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                                .addComponent(jLabel22)
                                .addGap(22, 22, 22))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(lblUnokit, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel23))
                                .addGap(18, 18, 18)))
                        .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel11Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(txtProducto)
                            .addGroup(jPanel11Layout.createSequentialGroup()
                                .addComponent(rbtnUnidad)
                                .addGap(18, 18, 18)
                                .addComponent(rbtnKit)
                                .addGap(9, 9, 9)))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 114, Short.MAX_VALUE)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnNuevo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnEliminar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnDepartamentos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 167, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(75, 75, 75))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel22)
                    .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(txtProducto, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbtnUnidad)
                    .addComponent(rbtnKit)
                    .addComponent(lblUnokit))
                .addGap(26, 26, 26)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtCosto))
                .addGap(26, 26, 26)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbxDepartamento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel24))
                .addGap(48, 48, 48))
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(btnNuevo)
                .addGap(65, 65, 65)
                .addComponent(btnDepartamentos)
                .addGap(65, 65, 65)
                .addComponent(btnEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnGuardar)
                .addGap(20, 20, 20))
        );

        jPanelProductos.add(jPanel11, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 690, 400));

        jTabbedPaneProductos.addTab("1", jPanelProductos);

        getContentPane().add(jTabbedPaneProductos, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 170, 950, 470));

        jLabel38.setFont(new java.awt.Font("Times New Roman", 3, 18)); // NOI18N
        getContentPane().add(jLabel38, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 70, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnInventarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInventarioActionPerformed
        // TODO add your handling code here:
        jTabbedPaneProductos.setSelectedIndex(6);
        txtCodigoInv.setText("");
        txtProductoInv.setText("");
        txtCostoInv.setText("$");
        txtPrecioInv.setText("$");
        txtUnidadInv.setText("");
        txtDepartamentoInv.setText("");
        txtStockActual.setText("");
        txtCodigoInv.requestFocus();
                
    }//GEN-LAST:event_btnInventarioActionPerformed

    private void btnProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProductosActionPerformed
        // TODO add your handling code here:        
        jTabbedPaneProductos.setSelectedIndex(8);
        btnNuevoActionPerformed(evt);  // limpia el formulario
        txtCodigo.setEnabled(false);
        txtProducto.setEnabled(false);
        rbtnUnidad.setEnabled(false);
        rbtnKit.setEnabled(false);
        txtCosto.setEnabled(false);
        txtPrecio.setEnabled(false);
        cbxDepartamento.setEnabled(false);                                   
                
    }//GEN-LAST:event_btnProductosActionPerformed

    private void btnGestionVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGestionVentasActionPerformed
        // TODO add your handling code here:
        jTabbedPaneProductos.setSelectedIndex(3);
        
    }//GEN-LAST:event_btnGestionVentasActionPerformed

    private void btnVentasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVentasActionPerformed
        // TODO add your handling code here:
        jTabbedPaneProductos.setSelectedIndex(0);        
        txtCodigoVenta.setText("");
        txtCantidadVV.setText("");
        
    }//GEN-LAST:event_btnVentasActionPerformed

    private void btnProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProductosMouseClicked
        // TODO add your handling code here:                
    }//GEN-LAST:event_btnProductosMouseClicked

    private void txtProductoInvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtProductoInvActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtProductoInvActionPerformed

    private void btnNuevoDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoDepActionPerformed
        // TODO add your handling code here:                    
    txtNombreDep.setEnabled(true);
    txtNombreDep.setText("");
    txtNombreDep.requestFocus();
    
    }//GEN-LAST:event_btnNuevoDepActionPerformed

    private void btnCancelarDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarDepActionPerformed
        // TODO add your handling code here:
        txtNombreDep.setText(""); 
        jTabbedPaneProductos.setSelectedIndex(8);
    }//GEN-LAST:event_btnCancelarDepActionPerformed

    private void btnpagarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnpagarActionPerformed
        // TODO add your handling code here:
//TICKET3    
    try {
        // 1) Registrar la venta (usa tu código ya existente)
        btncobrarActionPerformed(evt);  // esto ejecuta la lógica de registro y setea ultimaVentaId

        // 2) Validar que se obtuvo el id
        int ventaId = this.ultimaVentaId;
        if (ventaId <= 0) {
            JOptionPane.showMessageDialog(this, "No se obtuvo ID de la venta. Imposible imprimir ticket.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3) Obtener datos de la venta y sus detalles desde la BD
        Conexion cn = new Conexion();
        String fechaStr = "";
        String horaStr  = "";
        String totalVentaStr = "";

        StringBuilder ticket = new StringBuilder();
       ticket.append("       JARMIX\n");
       ticket.append("------------------------------\n");

        try (Connection con = cn.getConnection()) {

            // 3.a) Cabecera: fecha/hora/total desde Ventas
            String sqlVenta = "SELECT fechaHora, total FROM Ventas WHERE id = ?";
            try (PreparedStatement psV = con.prepareStatement(sqlVenta)) {
                psV.setInt(1, ventaId);
                try (ResultSet rsV = psV.executeQuery()) {
                    if (rsV.next()) {
                        Timestamp ts = rsV.getTimestamp("fechaHora");
                        if (ts != null) {
                            java.util.Date d = new java.util.Date(ts.getTime());
                            fechaStr = new java.text.SimpleDateFormat("dd/MM/yyyy").format(d);
                            horaStr  = new java.text.SimpleDateFormat("HH:mm:ss").format(d);
                        } else {
                            fechaStr = new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date());
                            horaStr  = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
                        }
                        totalVentaStr = String.format(java.util.Locale.US, "%.2f", rsV.getDouble("total"));
                    }
                }
            }

            // 3.b) Detalles: obtener todas las filas de DetalleVentas para esta venta
            String sqlDetalle = "SELECT codigoBarras, nombreProducto, cantidad, precioUnitario, subtotal " +
                                "FROM DetalleVentas WHERE ventaId = ?";
            try (PreparedStatement psD = con.prepareStatement(sqlDetalle)) {
                psD.setInt(1, ventaId);
                try (ResultSet rsD = psD.executeQuery()) {

                    // header del ticket
                    ticket.append("Direccion: Col. Centro No. 8\n");
                    ticket.append("Telefono: 7574772038\n");
                    ticket.append("RFC: CAFM010101AAA\n");
                    ticket.append("ID Venta: ").append(ventaId).append("\n");
                    ticket.append("Fecha: ").append(fechaStr).append("\n");
                    ticket.append("Hora:  ").append(horaStr).append("\n");
                    ticket.append("Vendedor: MARIA\n");
                    ticket.append("------------------------------\n");
                    ticket.append(String.format("%-11s %3s %7s %7s\n", "Producto", "Cant", "Precio", "Subt"));
                    ticket.append("------------------------------\n");

                    // filas
                    while (rsD.next()) {
                        String nombreProd = rsD.getString("nombreProducto");
                        int cantidad = rsD.getInt("cantidad");
                        double precio = rsD.getDouble("precioUnitario");
                        double subtotal = rsD.getDouble("subtotal");

                        // Ajusta formato y anchura:
                        String linea = String.format(java.util.Locale.US, "%-12.12s %3d %7.2f %7.2f\n",
                                nombreProd, cantidad, precio, subtotal);
                        ticket.append(linea);
                    }
                }
            }

        } // try Connection

        // 4) Totales y datos de pago desde los campos UI (si deseas usar los de la BD usa totalVentaStr)
        String efectivo = txtEfectivo.getText().trim();
        String cambio = txtCambio.getText().trim();
        if (efectivo.isEmpty()) efectivo = "0.00";
        if (cambio.isEmpty()) cambio = "0.00";

        ticket.append("------------------------------\n");
        ticket.append("TOTAL:     $").append(totalVentaStr.isEmpty() ? txtTotalC.getText() : totalVentaStr).append("\n");
        ticket.append("EFECTIVO:  $").append(efectivo).append("\n");
        ticket.append("CAMBIO:    $").append(cambio).append("\n");
        ticket.append("\nGracias por su compra\n\n\n");

        // 5) Imprimir
        imprimirTicket(ticket.toString());

        // opcional: limpiar ultimaVentaId si ya no lo usas
        this.ultimaVentaId = -1;

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al imprimir el ticket:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
//TICKET3        


        
// TICKET2
// TICKET2

// TICKET1
/*
    try {
        // ===== 1) Reusar lógica de cobro =====
        btncobrarActionPerformed(evt); // ya guarda la venta

        // ===== 2) Obtener datos para ticket =====
        //String idVenta = txtIdVenta.getText(); // o variable ventaId
        String fecha = new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date());
        String hora  = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
        String vendedor = "MARIA";

        String total = txtTotalC.getText();
        String efectivo = txtEfectivo.getText();
        String cambio = txtCambio.getText();

        // ===== 3) Construir ticket =====
        StringBuilder ticket = new StringBuilder();

        ticket.append("       JARMIX\n");
        ticket.append("------------------------------\n");
       // ticket.append("ID Venta: ").append(idVenta).append("\n");
        ticket.append("Fecha: ").append(fecha).append("\n");
        ticket.append("Hora: ").append(hora).append("\n");
        ticket.append("Vendedor: ").append(vendedor).append("\n");
        ticket.append("------------------------------\n");
        ticket.append("Producto  Cant  Precio  Subt\n");

        DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
        for (int i = 0; i < m.getRowCount(); i++) {
            ticket.append(
                m.getValueAt(i, 0) + " " +     // Código
                m.getValueAt(i, 2) + "   " +   // Cantidad
                m.getValueAt(i, 3) + "   " +   // Precio
                m.getValueAt(i, 4) + "\n"      // Subtotal
            );
        }

        ticket.append("------------------------------\n");
        ticket.append("TOTAL:     $").append(total).append("\n");
        ticket.append("EFECTIVO:  $").append(efectivo).append("\n");
        ticket.append("CAMBIO:    $").append(cambio).append("\n");
        ticket.append("\nGracias por su compra\n\n\n");

        // ===== 4) Imprimir =====
        imprimirTicket(ticket.toString());

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al imprimir el ticket:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }
*/
// TICKET1
        
/*    try {
        // 1) Inserto la cabecera y obtengo id
        int idVenta = vdao.registrarVenta(totalVenta);

        // 2) Recorro la tabla y guardo cada detalle
        DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
        for (int r = 0; r < m.getRowCount(); r++) {
            String cod = m.getValueAt(r, 0).toString();
            int cant  = (Integer)m.getValueAt(r, 2);
            double prec= Double.parseDouble(m.getValueAt(r, 3).toString());
            double sub = Double.parseDouble(m.getValueAt(r, 4).toString());
            vdao.registrarDetalle(idVenta, cod, cant, prec, sub);
        }

        // 3) Llamo a tu método de imprimir ticket, pasándole idVenta
        generarTicket(idVenta);

        // 4) Cierro ventana y reseteo todo
        dispose(); // o setVisible(false);
        // ... refresca inventario, limpia tblVenta, txtTotalVV, etc.

    } catch (SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al grabar la venta:\n"+ex.getMessage());
    }
*/
        
    }//GEN-LAST:event_btnpagarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        // TODO add your handling code here:                
        /*txtCodigo.setText("");
        txtProducto.setText("");
        rbtnUnidad.setSelected(true);
        txtCosto.setText("");
        txtPrecio.setText("");
            if (cbxDepartamento.getItemCount()>0)
                cbxDepartamento.setSelectedIndex(0);
                txtCodigo.requestFocus();*/                
                                                                                                                         
    // Habilitar los controles para que el usuario pueda interactuar
    txtCodigo.setEnabled(true);
    txtProducto.setEnabled(true);
    rbtnUnidad.setEnabled(true);
    rbtnKit.setEnabled(true);
    txtCosto.setEnabled(true);
    txtPrecio.setEnabled(true);
    cbxDepartamento.setEnabled(true);

    // Limpia el contenido de los controles
    txtCodigo.setText("");
    txtProducto.setText("");
    rbtnUnidad.setSelected(true);    
    txtCosto.setText("");
    txtPrecio.setText("");
    if (cbxDepartamento.getItemCount() > 0) {
        cbxDepartamento.setSelectedIndex(0);
    }
    
    // Dar foco al campo que deseas que inicie el ingreso, por ejemplo, txtCodigo
    txtCodigo.requestFocus();
    
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        // TODO add your handling code here:        
        jTabbedPaneProductos.setSelectedIndex(1);
        //btnNuevoActionPerformed(evt);  // limpia el formulario
        txtCodigo.setEnabled(false);
        txtProducto.setEnabled(false);
        rbtnUnidad.setEnabled(false);
        rbtnKit.setEnabled(false);
        txtCosto.setEnabled(false);
        txtPrecio.setEnabled(false);
        cbxDepartamento.setEnabled(false);
        
        txtCodigoEP.setText("");
        txtProductoEP.setText("");
        txtCostoEP.setText("$");
        txtPrecioEP.setText("$");
        txtUnidadEP.setText("");
        txtDepartamentoEP.setText("");
        
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnDepartamentosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDepartamentosActionPerformed
        // TODO add your handling code here:       
        jTabbedPaneProductos.setSelectedIndex(5);        
        txtNombreDep.setText("");
        txtNombreDep.setEnabled(false);
        
        btnNuevoActionPerformed(evt);  // limpia el formulario
        txtCodigo.setEnabled(false);
        txtProducto.setEnabled(false);
        rbtnUnidad.setEnabled(false);
        rbtnKit.setEnabled(false);
        txtCosto.setEnabled(false);
        txtPrecio.setEnabled(false);
        cbxDepartamento.setEnabled(false); 

    }//GEN-LAST:event_btnDepartamentosActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        // TODO add your handling code here:            
    // Obtiene los valores de los campos
    String codigo = txtCodigo.getText().trim();
    String nombre = txtProducto.getText().trim();
    char unidad   = rbtnUnidad.isSelected() ? 'U' : 'K';
    String costoS = txtCosto.getText().trim();
    String precioS= txtPrecio.getText().trim();
    String nombreDep = (String) cbxDepartamento.getSelectedItem();

    // Validación de campos
    if (codigo.isEmpty() || nombre.isEmpty() ||
        costoS.isEmpty() || precioS.isEmpty() || nombreDep == null) {
        JOptionPane.showMessageDialog(this,
            "Todos los campos son obligatorios.",
            "Validación", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Busca el objeto Departamento por nombre
    Departamento dep = depDAO.listar().stream()
        .filter(d -> d.getNombre().equals(nombreDep))
        .findFirst()
        .orElse(null);
    if (dep == null) {
        JOptionPane.showMessageDialog(this,
            "Departamento inválido.",
            "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Crea la entidad Productos
    Productos p = new Productos();
    p.setCodigoBarras(codigo);
    p.setProducto(nombre);
    p.setUnidadKit(unidad);
    try {
        p.setCosto(Double.parseDouble(costoS));
        p.setPrecio(Double.parseDouble(precioS));
    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this,
            "Costo y Precio deben ser numéricos.",
            "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }
    p.setDepartamentoId(dep.getId());

    // Inserta en la BD
    if (proDAO.registrar(p)) {
        JOptionPane.showMessageDialog(this,
            "Producto guardado correctamente.",
            "Éxito", JOptionPane.INFORMATION_MESSAGE);
        
    } else {
        JOptionPane.showMessageDialog(this,
            "Error al guardar el producto.",
            "Error", JOptionPane.ERROR_MESSAGE);
    }
    btnNuevoActionPerformed(evt);  // limpia el formulario
    txtCodigo.setEnabled(false);
    txtProducto.setEnabled(false);
    rbtnUnidad.setEnabled(false);
    rbtnKit.setEnabled(false);
    txtCosto.setEnabled(false);
    txtPrecio.setEnabled(false);
    cbxDepartamento.setEnabled(false);                           
            
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void txtPrecioKeyTyped(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtPrecioKeyTyped
        // TODO add your handling code here:                                
    }//GEN-LAST:event_txtPrecioKeyTyped

    private void txtCodigoEPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoEPActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoEPActionPerformed

    private void btnGenerarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGenerarVentaActionPerformed
        // TODO add your handling code here:    
        jTabbedPaneProductos.setSelectedIndex(2);           
       
    }//GEN-LAST:event_btnGenerarVentaActionPerformed

    private void btnCancelarPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarPActionPerformed
        // TODO add your handling code here:   
        // 1) Preguntar antes de cancelar      
        DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
            // 0) Si no hay ningún producto en la venta, avisar y salir
        if (m.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No se ha registrado ningún producto.",
                "Aviso",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
                
        int[] filas = tblVenta.getSelectedRows();
        if (filas.length == 0) {
            JOptionPane.showMessageDialog(this, "Seleccionar producto a cancelar");
            return;
        }
        
                int opcion = JOptionPane.showConfirmDialog(
            this,
            "¿Estás seguro de cancelar el producto seleccionado?",
            "Confirmar cancelación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (opcion != JOptionPane.YES_OPTION) {
            // El usuario eligió NO o cerró el diálogo: no cancelar nada
            return;
        }
        
        // recorrer de atrás hacia adelante para eliminar sin desordenar índices
        for (int i = filas.length - 1; i >= 0; i--) {
            int r = filas[i];
            String cod = m.getValueAt(r, 0).toString();
            int cant = (Integer)m.getValueAt(r, 2);
            Productos p = proDAO.buscarPorCodigo(cod);
            proDAO.actualizarStock(p.getId(), p.getStock() + cant);
            m.removeRow(r);
        }


         // recalcular totalVenta limpiando símbolos
        double totalVenta = 0;
        for (int r = 0; r < m.getRowCount(); r++) {
            String cell = m.getValueAt(r, 4).toString();  // ej. "$20.00"
            cell = cell.replace("$", "").replace("", ""); // queda "20.00"
            totalVenta += Double.parseDouble(cell);
        }
        txtTotalVV.setText("$" + String.format(Locale.US,"%.2f", totalVenta));
        actualizarTotalCobro();
          
    
    
    // recalcular totalVenta
    /*totalVenta = 0;
    for (int r = 0; r < m.getRowCount(); r++) {
        totalVenta += Double.parseDouble(m.getValueAt(r, 4).toString());
    }
    txtTotalVV.setText(String.format("%.2f", totalVenta));*/
        
        
    }//GEN-LAST:event_btnCancelarPActionPerformed

    private void BTNREPORTActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BTNREPORTActionPerformed
        // TODO add your handling code here:           
        jTabbedPaneProductos.setSelectedIndex(7);
        
    }//GEN-LAST:event_BTNREPORTActionPerformed

    private void btnEliminarDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarDepActionPerformed
        // TODO add your handling code here:
        int fila = tblDepartamentos.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this,
                "Seleccione un departamento en la tabla.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombre = (String) tblDepartamentos.getValueAt(fila, 1);
        int resp = JOptionPane.showConfirmDialog(this,
            "¿Eliminar departamento \"" + nombre + "\"?",
            "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;

        if (depDAO.eliminar(nombre)) {
            JOptionPane.showMessageDialog(this,
                "Departamento eliminado.", "Éxito",
                JOptionPane.INFORMATION_MESSAGE);
            cargarTablaDepartamentos();
            cargarDepartamentos();
        } else {
            JOptionPane.showMessageDialog(this,
                "No se pudo eliminar departamento.", "Error",
                JOptionPane.ERROR_MESSAGE);
        }
        
        
        
        
        /*jTabbedPaneProductos.setSelectedIndex(4);
        txtNombreDep.setText("");
        txtNombreDep.setEnabled(false);*/
        
    }//GEN-LAST:event_btnEliminarDepActionPerformed

    private void jTabbedPaneProductosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTabbedPaneProductosMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_jTabbedPaneProductosMouseClicked

    private void btnEliminarProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarProdActionPerformed
        // TODO add your handling code here:            
    String codigo = txtCodigoEP.getText().trim();
    if (codigo.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Ingrese el código de barras a eliminar.",
            "Validación", JOptionPane.WARNING_MESSAGE);
        return;
    }
    int resp = JOptionPane.showConfirmDialog(this,
        "¿Eliminar producto con código \"" + codigo + "\"?",
        "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
    if (resp != JOptionPane.YES_OPTION) return;

    if (proDAO.eliminar(codigo)) {
        JOptionPane.showMessageDialog(this,
            "Producto eliminado.", "Éxito",
            JOptionPane.INFORMATION_MESSAGE);
        // Regresa a la pestaña registrar y limpia
        //jTabbedPaneProductos.setSelectedComponent(jTabbedPaneProductos);
        //btnNuevoActionPerformed(evt);        
    } else {
        JOptionPane.showMessageDialog(this,
            "No se pudo eliminar el producto.", "Error",
            JOptionPane.ERROR_MESSAGE);
    }
    
        txtCodigoEP.setText("");
        txtProductoEP.setText("");
        txtCostoEP.setText("$");
        txtPrecioEP.setText("$");
        txtUnidadEP.setText("");
        txtDepartamentoEP.setText("");
    
        txtCodigoEP.requestFocus();

    }//GEN-LAST:event_btnEliminarProdActionPerformed

    private void btnGuardarDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarDepActionPerformed
        // TODO add your handling code here:        
    String nombre = txtNombreDep.getText().trim();
    if (nombre.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Ingrese el nombre del departamento.",
            "Validación", JOptionPane.WARNING_MESSAGE);
        return;
    }
    if (depDAO.registrar(new Departamento(0, nombre))) {
        JOptionPane.showMessageDialog(this,
            "Departamento guardado.", "Éxito",
            JOptionPane.INFORMATION_MESSAGE);
        cargarTablaDepartamentos();
        cargarDepartamentos(); // actualiza el combo en registrar        
    } else {
        JOptionPane.showMessageDialog(this,
            "Error al guardar departamento.", "Error",
            JOptionPane.ERROR_MESSAGE);
    }
        
    txtNombreDep.setText("");
    txtNombreDep.setEnabled(false);
    
    }//GEN-LAST:event_btnGuardarDepActionPerformed

    private void btneliActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btneliActionPerformed
        // TODO add your handling code here:                
    // 1) Leer y validar el texto
    String nombreInput = txteliminarDep.getText().trim();
    txteliminarDep.requestFocus();
    if (nombreInput.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Escriba el nombre del departamento a eliminar.",
            "Validación", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // 2) Confirmar con el usuario
    int resp = JOptionPane.showConfirmDialog(this,
        "¿Eliminar departamento \"" + nombreInput + "\"?",
        "Mensaje de advertencia", JOptionPane.YES_NO_OPTION);
    if (resp != JOptionPane.YES_OPTION) {
        return;
    }

    // 3) Llamar al DAO
    boolean ok = depDAO.eliminar(nombreInput);
    if (ok) {
        JOptionPane.showMessageDialog(this,
            "Departamento eliminado.", "Éxito",
            JOptionPane.INFORMATION_MESSAGE);
        // Refrescar vistas
        cargarTablaDepartamentos();
        cargarDepartamentos();        
    } else {
        JOptionPane.showMessageDialog(this,
            "No se encontró (o no se pudo eliminar) el departamento.",
            "Error", JOptionPane.ERROR_MESSAGE);        
    }
    
    txteliminarDep.setText("");    
    txteliminarDep.requestFocus();
        
        
    
    
        
        
        
    /*int fila = tblDepartamentos.getSelectedRow();
    if (fila < 0) {
        JOptionPane.showMessageDialog(this,
            "Seleccione un departamento en la tabla.",
            "Validación", JOptionPane.WARNING_MESSAGE);
        return;
    }
    String nombre = (String) tblDepartamentos.getValueAt(fila, 1);
    int resp = JOptionPane.showConfirmDialog(this,
        "¿Eliminar departamento \"" + nombre + "\"?",
        "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
    if (resp != JOptionPane.YES_OPTION) return;

    if (depDAO.eliminar(nombre)) {
        JOptionPane.showMessageDialog(this,
            "Departamento eliminado.", "Éxito",
            JOptionPane.INFORMATION_MESSAGE);
        cargarTablaDepartamentos();
        cargarDepartamentos();
    } else {
        JOptionPane.showMessageDialog(this,
            "No se pudo eliminar departamento.", "Error",
            JOptionPane.ERROR_MESSAGE);
    }*/

    }//GEN-LAST:event_btneliActionPerformed

    private void txtNombreDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreDepActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreDepActionPerformed

    private void btncancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btncancelActionPerformed
        // TODO add your handling code here:                        
        txteliminarDep.setText("");
        jTabbedPaneProductos.setSelectedIndex(5);
    }//GEN-LAST:event_btncancelActionPerformed

    private void btnCancelarProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarProdActionPerformed
        // TODO add your handling code here:
        txtCodigoEP.setText("");
        txtProductoEP.setText("");
        txtCostoEP.setText("");
        txtPrecioEP.setText("");
        txtUnidadEP.setText("");
        txtDepartamentoEP.setText("");
        jTabbedPaneProductos.setSelectedIndex(8);                
    }//GEN-LAST:event_btnCancelarProdActionPerformed

    private void txtStockActualActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtStockActualActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtStockActualActionPerformed

    private void btnAgregarCantidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarCantidadActionPerformed
        // TODO add your handling code here:   
        String codigo = txtCodigoInv.getText().trim();        
        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero escanee un producto.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int add = (int) spinnerAdd.getValue();
        int sub = (int) spinnerSub.getValue();
        if (add == 0 && sub == 0) {
            JOptionPane.showMessageDialog(this, "Ingrese cantidad a agregar ó restar.",
                "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int delta = add - sub;  // suma positiva o negativa
        if (proDAO.actualizarStock(codigo, delta)) {
            JOptionPane.showMessageDialog(this, 
                (delta>0?"Cantidad agregada.":"Cantidad restada."),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            // refresca detalle y limpia spinners
            cargarDetalle();
            spinnerAdd.setValue(0);
            spinnerSub.setValue(0);
            
            txtCodigoInv.setText("");
            txtProductoInv.setText("");
            txtCostoInv.setText("");
            txtPrecioInv.setText("");
            txtUnidadInv.setText("");
            txtDepartamentoInv.setText("");
            txtStockActual.setText("");        
            txtCodigoInv.requestFocus();
            
        } else {
            JOptionPane.showMessageDialog(this, "Error al actualizar stock.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
        
            txtCodigoInv.setText("");
            txtProductoInv.setText("");
            txtCostoInv.setText("");
            txtPrecioInv.setText("");
            txtUnidadInv.setText("");
            txtDepartamentoInv.setText("");
            txtStockActual.setText("");        
            txtCodigoInv.requestFocus();
        
    }//GEN-LAST:event_btnAgregarCantidadActionPerformed

    private void txtCodigoInvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoInvActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigoInvActionPerformed

    private void txteliminarDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txteliminarDepActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txteliminarDepActionPerformed

    private void txtTotalProdActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalProdActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalProdActionPerformed

    private void btnDescargarRIActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDescargarRIActionPerformed
        // TODO add your handling code here:            
    JFileChooser fc = new JFileChooser();
    fc.setDialogTitle("Guardar como…");
    fc.setSelectedFile(new File("reporte_inventario.pdf"));
    FileNameExtensionFilter pdfFilter =
      new FileNameExtensionFilter("PDF (*.pdf)", "pdf");
    fc.addChoosableFileFilter(pdfFilter);
    fc.setFileFilter(pdfFilter);

    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    String path = fc.getSelectedFile().getAbsolutePath();
    if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";

    try {
        // 1) Creamos el documento iText5
        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        FileOutputStream fos = new FileOutputStream(path);
        // 2) Asociamos el writer
        com.itextpdf.text.pdf.PdfWriter.getInstance(document, fos);
        document.open();

        // 3) Añadimos contenido
        //document.add(new com.itextpdf.text.Paragraph("REPORTE DE INVENTARIO"));
        // 3) Añadimos el título centrado
        Paragraph title = new Paragraph("REPORTE DE INVENTARIO");
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);        

        // Totales
        String dep = (String)cbxDepReporte.getSelectedItem();
        document.add(new com.itextpdf.text.Paragraph("Departamento: " + dep));
        document.add(new com.itextpdf.text.Paragraph("Costo del inventario: " + txtTotalCosto.getText()));
        document.add(new com.itextpdf.text.Paragraph("Cantidad de productos: " + txtTotalProd.getText()));

        
        // 1) Definimos anchos relativos (ajusta los números a tu gusto)
        float[] columnWidths = new float[]{ 4f, 3f, 2f, 2f, 3f, 4f, 2f };
        // 2) Creamos la tabla usando esos anchos
        com.itextpdf.text.pdf.PdfPTable table =
            new com.itextpdf.text.pdf.PdfPTable(columnWidths);
        // 3) La estiramos al 100% del ancho de la página
        table.setWidthPercentage(100);
                       
        // 3bis) Dejamos un margen superior antes de la tabla (p. ej. 12 puntos)
        table.setSpacingBefore(12f);
        

        // Tabla simple
        /*com.itextpdf.text.pdf.PdfPTable table =
            new com.itextpdf.text.pdf.PdfPTable(tblReporte.getColumnCount());*/
        
        
        // Encabezados
        for (int c = 0; c < tblReporte.getColumnCount(); c++) {
            table.addCell(new com.itextpdf.text.Phrase(tblReporte.getColumnName(c)));
        }
        // Filas
        for (int r = 0; r < tblReporte.getRowCount(); r++) {
            for (int c = 0; c < tblReporte.getColumnCount(); c++) {
                table.addCell(new com.itextpdf.text.Phrase(
                    tblReporte.getValueAt(r,c).toString()
                ));
            }
        }
        document.add(table);

        document.close();
        fos.close();

        JOptionPane.showMessageDialog(this,
          "PDF generado en:\n" + path,
          "Éxito", JOptionPane.INFORMATION_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
          "Error al generar PDF:\n" + ex.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }


        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
    /*JFileChooser fc = new JFileChooser();
    fc.setDialogTitle("Guardar como…");

    // Añadimos filtros de PDF y CSV
    FileNameExtensionFilter pdfFilter = 
        new FileNameExtensionFilter("PDF (*.pdf)", "pdf");
    FileNameExtensionFilter csvFilter = 
        new FileNameExtensionFilter("CSV (*.csv)", "csv");
    fc.addChoosableFileFilter(pdfFilter);
    fc.addChoosableFileFilter(csvFilter);
    fc.setAcceptAllFileFilterUsed(true);
    fc.setFileFilter(fc.getChoosableFileFilters()[0]); // Por defecto PDF

    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

    File file = fc.getSelectedFile();
    String ext = ((FileNameExtensionFilter)fc.getFileFilter())
                   .getExtensions()[0];
    String path = file.getAbsolutePath();
    // Si el usuario NO escribió la extensión, la añadimos
    if (!path.toLowerCase().endsWith("." + ext)) {
        path += "." + ext;
    }

    try {
        if ("pdf".equals(ext)) {
            // Lógica PDF
            PdfWriter writer = new PdfWriter(path);
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);
            // … tu código para rellenar el PDF …
            doc.close();
        } else {
            // Lógica CSV
            try (PrintWriter pw = new PrintWriter(path, "UTF-8")) {
                DefaultTableModel m = (DefaultTableModel) tblReporte.getModel();
                // encabezados
                for (int c = 0; c < m.getColumnCount(); c++) {
                    pw.print(m.getColumnName(c));
                    if (c < m.getColumnCount()-1) pw.print(',');
                }
                pw.println();
                // filas
                for (int r = 0; r < m.getRowCount(); r++) {
                    for (int c = 0; c < m.getColumnCount(); c++) {
                        String cell = m.getValueAt(r,c).toString()
                            .replace("\"","\"\"");
                        pw.print("\""+cell+"\"");
                        if (c < m.getColumnCount()-1) pw.print(',');
                    }
                    pw.println();
                }
            }
        }
        JOptionPane.showMessageDialog(this, 
          "Archivo guardado:\n" + path, "Éxito",
          JOptionPane.INFORMATION_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
          "Error al guardar:\n" + ex.getMessage(),
          "Error", JOptionPane.ERROR_MESSAGE);
    }*/


        
        
        
        
        
        
        
        
        
        
        
        
    /*JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new File("reporte_inventario.pdf"));
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
        return;
    }
    String ruta = fc.getSelectedFile().getAbsolutePath();
    try {
        // Creación manual de los objetos de iText
        PdfWriter writer = new PdfWriter(ruta);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        // Título
        doc.add(new Paragraph("REPORTE DE INVENTARIO")
            .setTextAlignment(TextAlignment.CENTER));

        // Filtros y totales
        String dep = (String) cbxDepReporte.getSelectedItem();
        doc.add(new Paragraph("Departamento: " + dep));
        doc.add(new Paragraph("Costo total: " + txtTotalCosto.getText()));
        doc.add(new Paragraph("Cantidad productos: " + txtTotalProd.getText()));

        // Tabla
        Table table = new Table(new float[]{3,4,2,2,2,3,2});
        table.setWidth(UnitValue.createPercentValue(100f));
        // Encabezados
        for (String h : new String[]{
            "Código","Producto","Costo","Precio","Se vende","Departamento","Stock"
        }) {
            table.addHeaderCell(new Cell().add(new Paragraph(h)));
        }
        // Filas
        for (int i = 0; i < tblReporte.getRowCount(); i++) {
            for (int j = 0; j < tblReporte.getColumnCount(); j++) {
                table.addCell(new Cell().add(
                    new Paragraph(tblReporte.getValueAt(i,j).toString())
                ));
            }
        }
        doc.add(table);

        // Cerrar el documento (cierra también pdf y writer)
        doc.close();

        JOptionPane.showMessageDialog(this,
            "PDF generado en:\n" + ruta,
            "Éxito", JOptionPane.INFORMATION_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al generar PDF:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }*/

    
    
        
        
    /*JFileChooser fc = new JFileChooser();
    fc.setSelectedFile(new File("reporte_inventario.pdf"));
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    String ruta = fc.getSelectedFile().getAbsolutePath();
    try (PdfWriter writer = new PdfWriter(ruta);
         PdfDocument pdf = new PdfDocument(writer);
         Document doc = new Document(pdf)) {
        // Título
        doc.add(new Paragraph("REPORTE DE INVENTARIO").setTextAlignment(TextAlignment.CENTER));

        // Filtros y totales
        String dep = (String)cbxDepReporte.getSelectedItem();
        doc.add(new Paragraph("Departamento: " + dep));
        doc.add(new Paragraph("Costo total: " + txtTotalCosto.getText()));
        doc.add(new Paragraph("Cantidad productos: " + txtTotalProd.getText()));

        // Tabla
        Table table = new Table(new float[]{3,4,2,2,2,3,2});
        table.setWidth(UnitValue.createPercentValue(100));
        // Encabezados
        for (String h : new String[]{"Código","Producto","Costo","Precio","Se vende","Departamento","Stock"}) {
            table.addHeaderCell(new Cell().add(new Paragraph(h)));
        }
        // Filas
        for (int i = 0; i < tblReporte.getRowCount(); i++) {
            for (int j = 0; j < tblReporte.getColumnCount(); j++) {
                table.addCell(new Cell().add(
                  new Paragraph(tblReporte.getValueAt(i,j).toString())
                ));
            }
        }
        doc.add(table);
        JOptionPane.showMessageDialog(this, "PDF generado en:\n" + ruta);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al generar PDF:\n"+ex.getMessage());
    }*/


        
    }//GEN-LAST:event_btnDescargarRIActionPerformed

    private void txtTotalCostoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalCostoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalCostoActionPerformed

    private void btnCancelarVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarVActionPerformed
        // TODO add your handling code here:            
        DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
        // 0) Si no hay ningún producto en la venta, avisar y salir
        if (m.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "No se ha registrado ninguna venta.",
                "Aviso",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

            // 1) Preguntar antes de cancelar
        int opcion = JOptionPane.showConfirmDialog(
            this,
            "¿Estás seguro de cancelar la venta?",
            "Confirmar cancelación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (opcion != JOptionPane.YES_OPTION) {
            // El usuario eligió NO o cerró el diálogo: no cancelar nada
            return;
        }        

        // antes de limpiar, devolver stock de cada línea a Productos:
        for (int r = 0; r < m.getRowCount(); r++) {
            String cod = m.getValueAt(r, 0).toString();
            int cant = (Integer)m.getValueAt(r, 2);
            Productos p = proDAO.buscarPorCodigo(cod);
            proDAO.actualizarStock(p.getId(), p.getStock() + cant);
        }
        m.setRowCount(0);
        totalVenta = 0;
        txtTotalVV.setText("$"+"0.00");
        actualizarTotalCobro();

        
    }//GEN-LAST:event_btnCancelarVActionPerformed

    private void txtCodigoVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigoVentaActionPerformed
        // TODO add your handling code here:    
    String codigo = txtCodigoVenta.getText().trim();
    if (codigo.isEmpty()) return;

    Productos p = proDAO.buscarPorCodigo(codigo);
    if (p == null) {
        JOptionPane.showMessageDialog(this, "El producto no existe");
    } else if (p.getStock() <= 0) {
        JOptionPane.showMessageDialog(this, "No hay suficiente stock");
    } else {
        // Buscar si ya está en la tabla
        DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
        boolean hallado = false;
        for (int i = 0; i < m.getRowCount(); i++) {
            if (m.getValueAt(i, 0).equals(p.getCodigoBarras())) {
                // incrementar cantidad
                int cant = (Integer)m.getValueAt(i, 2) + 1;
                double precio = p.getPrecio();
                m.setValueAt(cant, i, 2);
                m.setValueAt("$" + String.format(Locale.US,"%.2f", cant * precio), i, 4);         
                hallado = true;
                break;
            }
        }
        if (!hallado) {
            // agregar nueva línea con cantidad = 1
            m.addRow(new Object[]{
                p.getCodigoBarras(),
                p.getProducto(),
                1,
                ("$" + String.format(Locale.US,"%.2f", p.getPrecio())),
                ("$" + String.format(Locale.US,"%.2f", p.getPrecio() * 1))         
            });
        }
        // descontar 1 del stock en memoria y en BD
        p.setStock(p.getStock() - 1);
        proDAO.actualizarStock(p.getId(), p.getStock());

        
        
        
        // recalcular totalVenta (limpiando el “$” y comas antes de parsear)
        totalVenta = 0;
        for (int r = 0; r < m.getRowCount(); r++) {
            String cell = m.getValueAt(r, 4).toString();      // ej. "$1.234,56" o "$1.00"
            // quitamos el símbolo de moneda y separadores de miles
            cell = cell.replace("$", "").replace(",", "");
            totalVenta += Double.parseDouble(cell);
        }
        txtTotalVV.setText(String.format("%.2f", totalVenta));



        // recalcular totalVenta
        /*totalVenta = 0;
        for (int r = 0; r < m.getRowCount(); r++) {
            totalVenta += Double.parseDouble(m.getValueAt(r, 4).toString());
        }*/
        
        
        
        txtTotalVV.setText("$" + String.format(Locale.US,"%.2f", totalVenta)); 
        actualizarTotalCobro();
    }
    txtCodigoVenta.setText("");
    txtCodigoVenta.requestFocus();


    }//GEN-LAST:event_txtCodigoVentaActionPerformed

    private void btnAgregarPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarPActionPerformed
        // TODO add your handling code here:      
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    int fila = tblVenta.getSelectedRow();
    if (fila < 0) {
        JOptionPane.showMessageDialog(this, "Selecciona primero el producto en la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int cantManual;
    try {
        cantManual = Integer.parseInt(txtCantidadVV.getText().trim());
        if (cantManual <= 0) throw new NumberFormatException();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // obtenemos cantidad y precio de la propia tabla
    int viejaCant = (Integer) m.getValueAt(fila, 2);
    String precioCell = m.getValueAt(fila, 3).toString().replace("$","").replace(",", "");
    double precio = Double.parseDouble(precioCell);

    int nuevaCant = viejaCant + cantManual;
    double nuevoSub = nuevaCant * precio;

    m.setValueAt(nuevaCant, fila, 2);
    m.setValueAt("$" + String.format(Locale.US,"%.2f", nuevoSub), fila, 4);                     

    actualizarTotal();
    actualizarTotalCobro();

    JOptionPane.showMessageDialog(this,
                "Cantidad agregada correctamente",
                "Mensaje de éxito",
                JOptionPane.INFORMATION_MESSAGE);
    
    txtCantidadVV.setText("");    
    
    txtCantidadVV.requestFocus();

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
        
        
        
        
        
        
        
        
        
        
        
        
        
        
        
    /*DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    String codigo = txtCodigoVenta.getText().trim();
    int cantManual;
    try {
        cantManual = Integer.parseInt(txtCantidadVV.getText().trim());
        if (cantManual <= 0) throw new NumberFormatException();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Buscar fila existente con ese código
    for (int r = 0; r < m.getRowCount(); r++) {
        if (m.getValueAt(r, 0).equals(codigo)) {
            int viejaCant = (Integer) m.getValueAt(r, 2);
            double precio   = (Double) m.getValueAt(r, 3);

            int nuevaCant = viejaCant + cantManual;
            double nuevoSub = nuevaCant * precio;

            m.setValueAt(nuevaCant, r, 2);
            m.setValueAt(nuevoSub,  r, 4);

            actualizarTotal();
            txtCantidadVV.setText("");
            txtCodigoVenta.setText("");
            return;
        }
    }

    // Si no existía en la tabla, mostramos mensaje de error
    JOptionPane.showMessageDialog(this,
        "El producto no está en la venta.", "Error", JOptionPane.ERROR_MESSAGE);*/

        
    }//GEN-LAST:event_btnAgregarPActionPerformed

    private void btnRestarPActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRestarPActionPerformed
        // TODO add your handling code here:        
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    int fila = tblVenta.getSelectedRow();
    if (fila < 0) {
        JOptionPane.showMessageDialog(this, "Selecciona primero el producto en la tabla.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int cantManual;
    try {
        cantManual = Integer.parseInt(txtCantidadVV.getText().trim());
        if (cantManual <= 0) throw new NumberFormatException();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int viejaCant = (Integer) m.getValueAt(fila, 2);
    String precioCell = m.getValueAt(fila, 3).toString().replace("$","").replace(",", "");
    double precio = Double.parseDouble(precioCell);

    if (cantManual >= viejaCant) {
        JOptionPane.showMessageDialog(this, "No puedes restar más de lo existente.", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    int nuevaCant = viejaCant - cantManual;
    double nuevoSub = nuevaCant * precio;

    m.setValueAt(nuevaCant, fila, 2);
    m.setValueAt(String.format(Locale.US,"$%.2f", nuevoSub), fila, 4);

    actualizarTotal();
    actualizarTotalCobro();
    
    JOptionPane.showMessageDialog(this,
                "Cantidad restada correctamente",
                "Mensaje de éxito",
                JOptionPane.INFORMATION_MESSAGE);

    txtCantidadVV.setText("");

    txtCantidadVV.requestFocus();
    
    
    
    
    
    
    
    
    
    
    
    
        
        
        
        
        
        
        
        
        
    /*DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    String codigo = txtCodigoVenta.getText().trim();
    int cantManual;
    try {
        cantManual = Integer.parseInt(txtCantidadVV.getText().trim());
        if (cantManual <= 0) throw new NumberFormatException();
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Cantidad inválida", "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    for (int r = 0; r < m.getRowCount(); r++) {
        if (m.getValueAt(r, 0).equals(codigo)) {
            int viejaCant = (Integer) m.getValueAt(r, 2);
            double precio   = (Double) m.getValueAt(r, 3);

            if (cantManual >= viejaCant) {
                JOptionPane.showMessageDialog(this,
                    "No puedes restar más de lo existente.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int nuevaCant = viejaCant - cantManual;
            double nuevoSub = nuevaCant * precio;

            m.setValueAt(nuevaCant, r, 2);
            m.setValueAt(nuevoSub,  r, 4);

            actualizarTotal();
            txtCantidadVV.setText("");
            txtCodigoVenta.setText("");
            return;
        }
    }

    JOptionPane.showMessageDialog(this,
        "El producto no está en la venta.", "Error", JOptionPane.ERROR_MESSAGE);*/

        
    }//GEN-LAST:event_btnRestarPActionPerformed

    private void btncobrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btncobrarActionPerformed
        // TODO add your handling code here:        
    
        //JOptionPane.showMessageDialog(null, "Se registro correctamente la venta", "Éxito", JOptionPane.INFORMATION_MESSAGE);
        //System.out.println("Se registro correctamente la venta"); MENSAJE DEL BOTON cobrar y solo registrar

//2025_GPS 3    
    Conexion cn = new Conexion();
    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    if (m.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "No hay productos en la venta.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // 1) calcular total (limpiando $ y comas)
    double total = 0;
    for (int r = 0; r < m.getRowCount(); r++) {
        String subS = m.getValueAt(r, 4).toString();
        String clean = subS.replaceAll("[^\\d.]", "");
        try {
            total += Double.parseDouble(clean);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error en formato de subtotal en la fila " + (r+1), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }

    Connection con = null;
    PreparedStatement psInsertVenta = null;
    PreparedStatement psSelectProduct = null;
    PreparedStatement psInsertDetalle = null;
    PreparedStatement psUpdateStock = null;
    ResultSet rsKeys = null;

    try {
        con = cn.getConnection();
        con.setAutoCommit(false);

        // 2) insertar cabecera venta y obtener id
        String sqlInsertVenta = "INSERT INTO Ventas(total) VALUES (?)";
        psInsertVenta = con.prepareStatement(sqlInsertVenta, java.sql.Statement.RETURN_GENERATED_KEYS);
        psInsertVenta.setDouble(1, total);
        int ins = psInsertVenta.executeUpdate();
        if (ins == 0) throw new SQLException("No se pudo insertar la venta.");
        rsKeys = psInsertVenta.getGeneratedKeys();
        if (!rsKeys.next()) throw new SQLException("No se obtuvo id de la venta.");
        int ventaId = rsKeys.getInt(1);        
        this.ultimaVentaId = ventaId; //TICKET3

        // 3) preparar statements (OBS: el orden de columnas del INSERT debe
        // coincidir exactamente con los ps.setX que vas a usar)
        String sqlSelectProduct = "SELECT id, stock, precio, producto FROM Productos WHERE codigoBarras = ?";
        psSelectProduct = con.prepareStatement(sqlSelectProduct);

        String sqlInsertDetalle = "INSERT INTO DetalleVentas(ventaId, productoId, cantidad, precioUnitario, subtotal, codigoBarras, nombreProducto) VALUES (?,?,?,?,?,?,?)";
        psInsertDetalle = con.prepareStatement(sqlInsertDetalle);

        String sqlUpdateStock = "UPDATE Productos SET stock = stock - ? WHERE codigoBarras = ?";
        psUpdateStock = con.prepareStatement(sqlUpdateStock);

        // 4) recorrer tabla y procesar cada fila
        for (int r = 0; r < m.getRowCount(); r++) {
            String codigo = m.getValueAt(r, 0).toString();
            String nombreTabla = m.getValueAt(r, 1).toString();
            int cantidad = Integer.parseInt(m.getValueAt(r, 2).toString());
            double precio = Double.parseDouble(m.getValueAt(r, 3).toString().replaceAll("[^\\d.]", ""));
            double subtotal = Double.parseDouble(m.getValueAt(r, 4).toString().replaceAll("[^\\d.]", ""));

            // 4.a) buscar producto en BD por codigoBarras
            psSelectProduct.setString(1, codigo);
            try (ResultSet rs = psSelectProduct.executeQuery()) {
                if (!rs.next()) {
                    con.rollback();
                    JOptionPane.showMessageDialog(this, "Producto con código " + codigo + " no existe.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                int productoId = rs.getInt("id");
                int stockActual = rs.getInt("stock");
                String nombreBD = rs.getString("producto");

                if (stockActual < cantidad) {
                    con.rollback();
                    JOptionPane.showMessageDialog(this, "No hay suficiente stock para " + nombreBD + " (stock: " + stockActual + ")", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 4.b) insertar detalle (OBSERVA el orden exacto)
                psInsertDetalle.setInt(1, ventaId);         // ventaId
                psInsertDetalle.setInt(2, productoId);      // productoId (INT)
                psInsertDetalle.setInt(3, cantidad);        // cantidad
                psInsertDetalle.setDouble(4, precio);       // precioUnitario
                psInsertDetalle.setDouble(5, subtotal);     // subtotal
                psInsertDetalle.setString(6, codigo);       // codigoBarras
                psInsertDetalle.setString(7, nombreBD);     // nombreProducto
                psInsertDetalle.executeUpdate();

                // 4.c) actualizar stock
                psUpdateStock.setInt(1, cantidad);
                psUpdateStock.setString(2, codigo);
                psUpdateStock.executeUpdate();
            }
        }

        // 5) commit
        con.commit();

        JOptionPane.showMessageDialog(this, "Venta registrada correctamente. ID venta: " + ventaId, "Éxito", JOptionPane.INFORMATION_MESSAGE);

        // limpiar UI
        while (m.getRowCount() > 0) m.removeRow(0);
        txtTotalVV.setText("");
        txtCodigoVenta.setText("");
        txtCantidadVV.setText("");
        txtCodigoVenta.requestFocus();

    } catch (Exception ex) {
        try { if (con != null) con.rollback(); } catch (SQLException e2) {}
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al registrar venta:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    } finally {
        try { if (rsKeys != null) rsKeys.close(); } catch (Exception e) {}
        try { if (psInsertVenta != null) psInsertVenta.close(); } catch (Exception e) {}
        try { if (psSelectProduct != null) psSelectProduct.close(); } catch (Exception e) {}
        try { if (psInsertDetalle != null) psInsertDetalle.close(); } catch (Exception e) {}
        try { if (psUpdateStock != null) psUpdateStock.close(); } catch (Exception e) {}
        try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (Exception e) {}
    }

//2025_GPS 3           
        
        
        
/*        
//2025GPS 1           

    Conexion cn = new Conexion();

    DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    if (m.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "No hay productos en la venta.", "Aviso", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // 1) Calcular total (limpiando símbolos como $)
    double total = 0;
    for (int r = 0; r < m.getRowCount(); r++) {
        String subS = m.getValueAt(r, 4).toString();
        String clean = subS.replaceAll("[^\\d.]", "");
        try {
            total += Double.parseDouble(clean);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Error en formato de subtotal en la fila " + (r+1), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
    }

    Connection con = null;
    PreparedStatement psInsertVenta = null;
    PreparedStatement psInsertDetalle = null;
    PreparedStatement psSelectProduct = null;
    PreparedStatement psUpdateStock = null;
    ResultSet rsKeys = null;

    try {
        con = cn.getConnection();
        con.setAutoCommit(false); // inicia transacción

        // 2) Insertar cabecera de venta
        String sqlInsertVenta = "INSERT INTO Ventas(total) VALUES (?)";
        psInsertVenta = con.prepareStatement(sqlInsertVenta, java.sql.Statement.RETURN_GENERATED_KEYS);
        psInsertVenta.setDouble(1, total);

        int ins = psInsertVenta.executeUpdate();
        if (ins == 0) throw new SQLException("No se pudo insertar la venta.");

        rsKeys = psInsertVenta.getGeneratedKeys();
        if (!rsKeys.next()) throw new SQLException("No se obtuvo ID de la venta.");
        int ventaId = rsKeys.getInt(1);

        // 3) Preparar statements

        // Buscar producto por código de barras
        String sqlSelectProduct = "SELECT id, stock, precio, producto FROM Productos WHERE codigoBarras = ?";
        psSelectProduct = con.prepareStatement(sqlSelectProduct);

        // Insertar detalle
        String sqlInsertDetalle = "INSERT INTO DetalleVentas(ventaId, codigoBarras, nombreProducto, productoId, cantidad, precioUnitario, subtotal) "
                                + "VALUES (?,?,?,?,?,?,?)";
        psInsertDetalle = con.prepareStatement(sqlInsertDetalle);

        // Actualizar stock
        String sqlUpdateStock = "UPDATE Productos SET stock = stock - ? WHERE codigoBarras = ?";
        psUpdateStock = con.prepareStatement(sqlUpdateStock);


        // 4) Recorrer los productos de la tabla
        for (int r = 0; r < m.getRowCount(); r++) {

            String codigoBarras = m.getValueAt(r, 0).toString();
            String nombreProducto = m.getValueAt(r, 0).toString();
            int cantidad = Integer.parseInt(m.getValueAt(r, 2).toString());

            double precioUnitario = Double.parseDouble(m.getValueAt(r, 3).toString().replaceAll("[^\\d.]", ""));
            double subtotal = Double.parseDouble(m.getValueAt(r, 4).toString().replaceAll("[^\\d.]", ""));

            // Buscar producto real en BD
            psSelectProduct.setString(1, codigoBarras);
            ResultSet rs = psSelectProduct.executeQuery();

            if (!rs.next()) {
                con.rollback();
                JOptionPane.showMessageDialog(this, "No existe el producto con código: " + codigoBarras);
                return;
            }

            int productoId = rs.getInt("id");
            int stockActual = rs.getInt("stock");
            String nombreBD = rs.getString("producto");

            // Validar stock
            if (stockActual < cantidad) {
                con.rollback();
                JOptionPane.showMessageDialog(this, "No hay stock suficiente para: " + nombreBD);
                return;
            }

            // Insertar detalle
            psInsertDetalle.setInt(1, ventaId);
            psInsertDetalle.setString(2, codigoBarras);
            psInsertDetalle.setString(3, nombreProducto);            
            psInsertDetalle.setInt(4, productoId);
            psInsertDetalle.setInt(5, cantidad);
            psInsertDetalle.setDouble(6, precioUnitario);
            psInsertDetalle.setDouble(7, subtotal);            
            psInsertDetalle.executeUpdate();

            // Actualizar stock
            psUpdateStock.setInt(1, cantidad);
            psUpdateStock.setString(2, codigoBarras);
            psUpdateStock.executeUpdate();
        }

        // 5) Confirmar transacción
        con.commit();

        JOptionPane.showMessageDialog(this, "Venta registrada correctamente. ID: " + ventaId);

        // Limpiar UI
        while (m.getRowCount() > 0) m.removeRow(0);
        txtTotalVV.setText("");
        txtCodigoVenta.setText("");
        txtCantidadVV.setText("");
        txtCodigoVenta.requestFocus();

    } catch (Exception ex) {
        try { if (con != null) con.rollback(); } catch (SQLException e2) {}
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al registrar venta:\n" + ex.getMessage());
    } finally {
        try { if (rsKeys != null) rsKeys.close(); } catch (Exception e) {}
        try { if (psInsertVenta != null) psInsertVenta.close(); } catch (Exception e) {}
        try { if (psInsertDetalle != null) psInsertDetalle.close(); } catch (Exception e) {}
        try { if (psSelectProduct != null) psSelectProduct.close(); } catch (Exception e) {}
        try { if (psUpdateStock != null) psUpdateStock.close(); } catch (Exception e) {}
        try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (Exception e) {}
    }


//2025GPS 1
*/        

        
        /*DefaultTableModel m = (DefaultTableModel) tblVenta.getModel();
    if (m.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this,
            "No hay productos en la venta.",
            "Aviso", JOptionPane.INFORMATION_MESSAGE);
        return;
    }

    try {
        // 1) Insertar cabecera de Venta y obtener su ID
        double total = Double.parseDouble(
            txtTotalC.getText().replace("$","").replace(",","").trim()
        );
        int ventaId = new VentaDao().insertarVenta(total);
        // ——————————————————————————————————————————————
        // 2) Para cada línea de la tabla, guardar DetalleVentas y descontar stock
        DetalleVentasDAO detDAO = new DetalleVentasDAO();
        for (int r = 0; r < m.getRowCount(); r++) {
            // 2.1) Código de barras desde la tabla
            String codBar = m.getValueAt(r, 0).toString().trim();
            Productos p = proDAO.buscarPorCodigo(codBar);
            int productoId = p.getId();

            // 2.2) Cantidad vendida
            int cantidad = (Integer) m.getValueAt(r, 2);

            // 2.3) Precio unitario (limpiamos símbolos)
            double unitario = Double.parseDouble(
                m.getValueAt(r, 3).toString()
                  .replace("$","").replace(",","").trim()
            );

            // 2.4) Subtotal de la línea
            double subtotal = Double.parseDouble(
                m.getValueAt(r, 4).toString()
                  .replace("$","").replace(",","").trim()
            );

            // 2.5) Crear objeto DetalleVentas (opcional)
            DetalleVentas detalle = new DetalleVentas(
                0,           // id se autogenera en BD
                ventaId,
                productoId,
                cantidad,
                unitario,
                subtotal
            );

            // 2.6) Persistir con DetalleVentasDAO
            detDAO.insertarDetalle(
                detalle.getVentaID(),
                detalle.getProductoId(),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
            );

            // 2.7) Descontar stock en Productos
            int nuevoStock = p.getStock() - cantidad;
            proDAO.actualizarStock(productoId, nuevoStock);
        }

        // 3) Mensaje de confirmación y limpieza de interfaz
        JOptionPane.showMessageDialog(this,
            "Venta registrada correctamente.",
            "Éxito", JOptionPane.INFORMATION_MESSAGE);

        m.setRowCount(0);
        txtTotalVV.setText("$0.00");
        txtTotalC.setText("0.00");
        txtEfectivo.setText("");
        txtCambio.setText("");

    } catch (SQLException ex) {
        JOptionPane.showMessageDialog(this,
            "Error al registrar la venta:\n" + ex.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
    }*/
         
    }//GEN-LAST:event_btncobrarActionPerformed

    private void cbxDepReporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbxDepReporteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbxDepReporteActionPerformed

    private void txtTotalVVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalVVActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalVVActionPerformed

    private void txtTotalCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalCActionPerformed

    private void txtEfectivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEfectivoActionPerformed
        // TODO add your handling code here:
    try {
        double total = Double.parseDouble(txtTotalC.getText());
        double efectivo = Double.parseDouble(txtEfectivo.getText());
        double cambio = efectivo - total;
        if (cambio < 0) {
            JOptionPane.showMessageDialog(this, 
                "El efectivo no puede ser menor que el total.", 
                "Error", JOptionPane.ERROR_MESSAGE);
            txtCambio.setText("");
        } else {
            txtCambio.setText(String.format(Locale.US,"%.2f", cambio));
        }
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, 
            "Introduce un importe válido en Efectivo.", 
            "Error", JOptionPane.ERROR_MESSAGE);
        txtCambio.setText("");
    }

    }//GEN-LAST:event_txtEfectivoActionPerformed

    private void btncancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btncancelarActionPerformed
        // TODO add your handling code here:
        jTabbedPaneProductos.setSelectedIndex(0);  
      //txtTotalC.setText("");
        txtEfectivo.setText("");
        txtCambio.setText("");
               
    }//GEN-LAST:event_btncancelarActionPerformed

    private void jButton1DESCARGARActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1DESCARGARActionPerformed
        // TODO add your handling code here:    
    JFileChooser fc = new JFileChooser();
    fc.setDialogTitle("Guardar como…");
    fc.setSelectedFile(new File("reporte_ventas.pdf"));
    FileNameExtensionFilter pdfFilter = new FileNameExtensionFilter("PDF (*.pdf)", "pdf");
    fc.addChoosableFileFilter(pdfFilter);
    fc.setFileFilter(pdfFilter);
    if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    String path = fc.getSelectedFile().getAbsolutePath();
    if (!path.toLowerCase().endsWith(".pdf")) path += ".pdf";

    try {
        com.itextpdf.text.Document document = new com.itextpdf.text.Document();
        FileOutputStream fos = new FileOutputStream(path);
        com.itextpdf.text.pdf.PdfWriter.getInstance(document, fos);
        document.open();

        // Título centrado
        com.itextpdf.text.Paragraph title = new com.itextpdf.text.Paragraph("REPORTE DE VENTAS");
        title.setAlignment(com.itextpdf.text.Element.ALIGN_CENTER);
        document.add(title);
        document.add(new com.itextpdf.text.Paragraph(" ")); // salto

        // Totales arriba
        document.add(new com.itextpdf.text.Paragraph("Ganancia: " + (GANANCIA.getText()))); // reemplaza nombre
        document.add(new com.itextpdf.text.Paragraph("Total: "   + (TOTAL.getText())));     // reemplaza nombre
        document.add(new com.itextpdf.text.Paragraph(" "));

        // Tabla 1: tblFechayhoraVenta
        com.itextpdf.text.pdf.PdfPTable t1 = new com.itextpdf.text.pdf.PdfPTable(tblFechayhoraVenta.getColumnCount());
        t1.setWidthPercentage(100);
        // encabezados
        for (int c = 0; c < tblFechayhoraVenta.getColumnCount(); c++) {
            t1.addCell(new com.itextpdf.text.Phrase(tblFechayhoraVenta.getColumnName(c)));
        }
        // filas
        for (int r = 0; r < tblFechayhoraVenta.getRowCount(); r++) {
            for (int c = 0; c < tblFechayhoraVenta.getColumnCount(); c++) {
                Object val = tblFechayhoraVenta.getValueAt(r, c);
                t1.addCell(new com.itextpdf.text.Phrase(val==null?"":val.toString()));
            }
        }
        document.add(t1);

        document.add(new com.itextpdf.text.Paragraph(" ")); // pequeño espacio entre tablas

        // Tabla 2: tblDetalleVenta
        com.itextpdf.text.pdf.PdfPTable t2 = new com.itextpdf.text.pdf.PdfPTable(tblDetalleVenta.getColumnCount());
        t2.setWidthPercentage(100);
        for (int c = 0; c < tblDetalleVenta.getColumnCount(); c++) {
            t2.addCell(new com.itextpdf.text.Phrase(tblDetalleVenta.getColumnName(c)));
        }
        for (int r = 0; r < tblDetalleVenta.getRowCount(); r++) {
            for (int c = 0; c < tblDetalleVenta.getColumnCount(); c++) {
                Object val = tblDetalleVenta.getValueAt(r, c);
                t2.addCell(new com.itextpdf.text.Phrase(val==null?"":val.toString()));
            }
        }
        document.add(t2);

        document.close();
        fos.close();

        JOptionPane.showMessageDialog(this, "PDF generado en:\n" + path, "Éxito", JOptionPane.INFORMATION_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al generar PDF:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    }//GEN-LAST:event_jButton1DESCARGARActionPerformed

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
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Sistema.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Sistema().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BTNREPORT;
    private javax.swing.JTextField GANANCIA;
    private javax.swing.JLabel LabelVendedor;
    private javax.swing.JTextField TOTAL;
    private javax.swing.JButton btnAgregarCantidad;
    private javax.swing.JButton btnAgregarP;
    private javax.swing.JButton btnCancelarDep;
    private javax.swing.JButton btnCancelarP;
    private javax.swing.JButton btnCancelarProd;
    private javax.swing.JButton btnCancelarV;
    private javax.swing.JButton btnDepartamentos;
    private javax.swing.JButton btnDescargarRI;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnEliminarDep;
    private javax.swing.JButton btnEliminarProd;
    private javax.swing.JButton btnGenerarVenta;
    private javax.swing.JButton btnGestionVentas;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnGuardarDep;
    private javax.swing.JButton btnInventario;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnNuevoDep;
    private javax.swing.JButton btnProductos;
    private javax.swing.JButton btnRestarP;
    private javax.swing.JButton btnVentas;
    private javax.swing.JButton btncancel;
    private javax.swing.JButton btncancelar;
    private javax.swing.JButton btncobrar;
    private javax.swing.JButton btneli;
    private javax.swing.JButton btnpagar;
    private javax.swing.JComboBox<String> cbxDepReporte;
    private javax.swing.JComboBox<String> cbxDepartamento;
    private javax.swing.JButton jButton1DESCARGAR;
    private com.toedter.calendar.JDateChooser jDateChooser1DIA;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private com.toedter.calendar.JMonthChooser jMonthChooser1MES;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanelProductos;
    private javax.swing.JPanel jPanelnventario;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JTabbedPane jTabbedPaneProductos;
    private javax.swing.JLabel lblUnokit;
    private javax.swing.JPanel panel_Departamentos;
    private javax.swing.JRadioButton rbtnKit;
    private javax.swing.JRadioButton rbtnUnidad;
    private javax.swing.JSpinner spinnerAdd;
    private javax.swing.JSpinner spinnerSub;
    private javax.swing.JTable tblDepartamentos;
    private javax.swing.JTable tblDetalleVenta;
    private javax.swing.JTable tblFechayhoraVenta;
    private javax.swing.JTable tblReporte;
    private javax.swing.JTable tblVenta;
    private javax.swing.JLabel tipo;
    private javax.swing.JTextField txtCambio;
    private javax.swing.JTextField txtCantidadVV;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtCodigoEP;
    private javax.swing.JTextField txtCodigoInv;
    private javax.swing.JTextField txtCodigoVenta;
    private javax.swing.JTextField txtCosto;
    private javax.swing.JTextField txtCostoEP;
    private javax.swing.JTextField txtCostoInv;
    private javax.swing.JTextField txtDepartamentoEP;
    private javax.swing.JTextField txtDepartamentoInv;
    private javax.swing.JTextField txtEfectivo;
    private javax.swing.JTextField txtNombreDep;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtPrecioEP;
    private javax.swing.JTextField txtPrecioInv;
    private javax.swing.JTextField txtProducto;
    private javax.swing.JTextField txtProductoEP;
    private javax.swing.JTextField txtProductoInv;
    private javax.swing.JTextField txtStockActual;
    private javax.swing.JTextField txtTotalC;
    private javax.swing.JTextField txtTotalCosto;
    private javax.swing.JTextField txtTotalProd;
    private javax.swing.JTextField txtTotalVV;
    private javax.swing.JTextField txtUnidadEP;
    private javax.swing.JTextField txtUnidadInv;
    private javax.swing.JTextField txteliminarDep;
    private javax.swing.ButtonGroup unidadKitGroup;
    // End of variables declaration//GEN-END:variables
    
}