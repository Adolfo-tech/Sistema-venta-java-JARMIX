
package Modelo;


public class Productos {
    private int id;
    private String codigoBarras;
    private String producto;
    private char unidadKit;// 'U' o 'K'
    private double costo;
    private double precio;
    private int departamentoId;// FK
    private String departamento;// nombre para mostrar
    private int stock;
    
    public Productos(){
        
    }

    public Productos(int id, String codigoBarras, String producto, char unidadKit, double costo, double precio, int departamentoId, String departamento, int stock) {
        this.id = id;
        this.codigoBarras = codigoBarras;
        this.producto = producto;
        this.unidadKit = unidadKit;
        this.costo = costo;
        this.precio = precio;
        this.departamentoId = departamentoId;
        this.departamento = departamento;
        this.stock = stock;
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

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public char getUnidadKit() {
        return unidadKit;
    }

    public void setUnidadKit(char unidadKit) {
        this.unidadKit = unidadKit;
    }

    public double getCosto() {
        return costo;
    }

    public void setCosto(double costo) {
        this.costo = costo;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getDepartamentoId() {
        return departamentoId;
    }

    public void setDepartamentoId(int departamentoId) {
        this.departamentoId = departamentoId;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }
    
    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }
}