package Modelo;


public class Inventario {
    private int id;
    private String codigoBarras;
    private String productos;
    private int cantidadActual;
    private int AgregarCan;
    private int RestarCan;
    private String Departamento;
    
    public Inventario(){
        
    }
    
    public Inventario(int id, String codigoBarras, String productos, int cantidadActual, int AgregarCan, int RestarCan, String Departamento) {
        this.id = id;
        this.codigoBarras = codigoBarras;
        this.productos = productos;
        this.cantidadActual = cantidadActual;
        this.AgregarCan = AgregarCan;
        this.RestarCan = RestarCan;
        this.Departamento = Departamento;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getProductos() {
        return productos;
    }

    public void setProductos(String productos) {
        this.productos = productos;
    }

    public int getCantidadActual() {
        return cantidadActual;
    }

    public void setCantidadActual(int cantidadActual) {
        this.cantidadActual = cantidadActual;
    }

    public int getAgregarCan() {
        return AgregarCan;
    }

    public void setAgregarCan(int AgregarCan) {
        this.AgregarCan = AgregarCan;
    }

    public int getRestarCan() {
        return RestarCan;
    }

    public void setRestarCan(int RestarCan) {
        this.RestarCan = RestarCan;
    }

    public String getDepartamento() {
        return Departamento;
    }

    public void setDepartamento(String Departamento) {
        this.Departamento = Departamento;
    }
    
}
