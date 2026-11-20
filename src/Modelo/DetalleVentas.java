        package Modelo;

        public class DetalleVentas {
            private int id;
            private String codigoBarras;
            private String nombreProducto;
            private int ventaID;
            private int productoId;
            private int cantidad;
            private double precioUnitario;
            private double subtotal;

            public DetalleVentas(){

            }

            public DetalleVentas(int id, String codigoBarras, String nombreProducto, int ventaID, int productoId, int cantidad, double precioUnitario, double subtotal) {
                this.id = id;
                this.codigoBarras = codigoBarras;
                this.nombreProducto = nombreProducto;
                this.ventaID = ventaID;
                this.productoId = productoId;
                this.cantidad = cantidad;
                this.precioUnitario = precioUnitario;
                this.subtotal = subtotal;
            }

            public int getId() {
                return id;
            }

            public void setId(int id) {
                this.id = id;
            }




            public String getcodigoBarras() {
                return codigoBarras;
            }

            public void setcodigoBarras(String codigoBarras) {
                this.codigoBarras = codigoBarras;
            }





             public String getnombreProducto() {
                return nombreProducto;
            }

            public void setnombreProducto(String nombreProducto) {
                this.nombreProducto = nombreProducto;
            }







            public int getVentaID() {
                return ventaID;
            }

            public void setVentaID(int ventaID) {
                this.ventaID = ventaID;
            }

            public int getProductoId() {
                return productoId;
            }

            public void setProductoId(int productoId) {
                this.productoId = productoId;
            }

            public int getCantidad() {
                return cantidad;
            }

            public void setCantidad(int cantidad) {
                this.cantidad = cantidad;
            }

            public double getPrecioUnitario() {
                return precioUnitario;
            }

            public void setPrecioUnitario(double precioUnitario) {
                this.precioUnitario = precioUnitario;
            }

            public double getSubtotal() {
                return subtotal;
            }

            public void setSubtotal(double subtotal) {
                this.subtotal = subtotal;
            }
        }

