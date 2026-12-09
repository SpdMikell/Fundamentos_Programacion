package bot;

public class LogicaBot {

    // Capacidad
    private static final int MAX_PRODUCTOS = 30;

    // Arreglos
    private final String[] nombres = new String[MAX_PRODUCTOS];
    private final double[] precios = new double[MAX_PRODUCTOS];
    private final int[] existencias = new int[MAX_PRODUCTOS];
    private int totalProductos = 0;

    private static final int ESTADO_INACTIVO = 0;    
    private static final int ESTADO_MENU = 1;          
    private static final int ESTADO_AGREGAR_NOMBRE = 2;
    private static final int ESTADO_AGREGAR_PRECIO = 3;
    private static final int ESTADO_AGREGAR_EXISTENCIA = 4;
    private static final int ESTADO_BUSCAR_NOMBRE = 5;
    private static final int ESTADO_VENDER_NOMBRE = 6;
    private static final int ESTADO_VENDER_CANTIDAD = 7;

    private int estadoActual = ESTADO_MENU;

    private String tempNombre = "";
    private double tempPrecio = 0.0;
    private int indiceVenta = -1;

    public String responder(String mensaje) {
        if (mensaje == null) {
            return "Escribe un mensaje válido.";
        }

        String texto = mensaje.trim();
        String minusculas = texto.toLowerCase();

        if (minusculas.equals("cancelar")) {
            limpiarTemporales();
            estadoActual = ESTADO_MENU;
            return "Operación cancelada. Volvimos al menú.\n\n" + obtenerMenu();
        }

        if (estadoActual == ESTADO_INACTIVO) {
            if (minusculas.equals("hola")) {
                estadoActual = ESTADO_MENU;
                return obtenerMenu();
            }
            return "El bot está en pausa. Escribe \"hola\" para volver a empezar.";
        }

        if (minusculas.equals("hola") || minusculas.equals("menu")) {
            limpiarTemporales();
            estadoActual = ESTADO_MENU;
            return obtenerMenu();
        }

        switch (estadoActual) {
            case ESTADO_MENU:
                return manejarMenu(texto);

            case ESTADO_AGREGAR_NOMBRE:
                return manejarAgregarNombre(texto);

            case ESTADO_AGREGAR_PRECIO:
                return manejarAgregarPrecio(texto);

            case ESTADO_AGREGAR_EXISTENCIA:
                return manejarAgregarExistencia(texto);

            case ESTADO_BUSCAR_NOMBRE:
                return manejarBuscarNombre(texto);

            case ESTADO_VENDER_NOMBRE:
                return manejarVenderNombre(texto);

            case ESTADO_VENDER_CANTIDAD:
                return manejarVenderCantidad(texto);

            default:
                estadoActual = ESTADO_MENU;
                return obtenerMenu();
        }
    }

    private String obtenerMenu() {
        return "=== MENÚ DE INVENTARIO ===\n"
                + "1. Agregar producto\n"
                + "2. Mostrar inventario\n"
                + "3. Buscar producto\n"
                + "4. Vender\n"
                + "5. Reporte\n"
                + "6. Salir\n\n"
                + "Elige una opción (1-6) o escribe \"cancelar\" en cualquier momento.";
    }

    private void limpiarTemporales() {
        tempNombre = "";
        tempPrecio = 0.0;
        indiceVenta = -1;
    }

    //MENÚ

    private String manejarMenu(String opcion) {
        switch (opcion) {
            case "1":
                if (totalProductos >= MAX_PRODUCTOS) {
                    return "El inventario ya está lleno (máximo " + MAX_PRODUCTOS + " productos). No caben más.";
                }
                estadoActual = ESTADO_AGREGAR_NOMBRE;
                return "Escribe el nombre del producto:";

            case "2":
                return mostrarInventario();

            case "3":
                estadoActual = ESTADO_BUSCAR_NOMBRE;
                return "Escribe el nombre del producto a buscar:";

            case "4":
                if (totalProductos == 0) {
                    return "No hay productos registrados para vender.";
                }
                estadoActual = ESTADO_VENDER_NOMBRE;
                return "Escribe el nombre del producto que deseas vender:";

            case "5":
                return generarReporte();

            case "6":
                limpiarTemporales();
                estadoActual = ESTADO_INACTIVO;
                return "¡Hasta luego! Escribe \"hola\" cuando quieras volver a usar el menú.";

            default:
                return "Opción no válida. Elige un número del 1 al 6 o escribe \"menu\".";
        }
    }

    //AGREGAR UN PRODUCTO

    private String manejarAgregarNombre(String nombre) {
        if (nombre.isEmpty()) {
            return "El nombre no puede estar vacío. Escribe el nombre del producto:";
        }
        tempNombre = nombre;
        estadoActual = ESTADO_AGREGAR_PRECIO;
        return "Escribe el precio de \"" + tempNombre + "\" (mayor que 0):";
    }

    private String manejarAgregarPrecio(String textoPrecio) {
        double precio;
        try {
            precio = Double.parseDouble(textoPrecio.replace(",", "."));
        } catch (NumberFormatException e) {
            return "Precio inválido. Escribe un número mayor que 0:";
        }

        if (precio <= 0) {
            return "El precio debe ser mayor que 0. Vuelve a escribir el precio:";
        }

        tempPrecio = precio;
        estadoActual = ESTADO_AGREGAR_EXISTENCIA;
        return "Escribe la existencia inicial de \"" + tempNombre + "\" (0 o mayor):";
    }

    private String manejarAgregarExistencia(String textoExistencia) {
        int existencia;
        try {
            existencia = Integer.parseInt(textoExistencia);
        } catch (NumberFormatException e) {
            return "Existencia inválida. Escribe un número entero (0 o mayor):";
        }

        if (existencia < 0) {
            return "La existencia no puede ser negativa. Vuelve a escribir la existencia:";
        }

        nombres[totalProductos] = tempNombre;
        precios[totalProductos] = tempPrecio;
        existencias[totalProductos] = existencia;
        totalProductos++;

        String resumen = "Producto guardado: " + tempNombre
                + " | Precio: $" + formatearPrecio(tempPrecio)
                + " | Existencia: " + existencia + "\n\n"
                + obtenerMenu();

        limpiarTemporales();
        estadoActual = ESTADO_MENU;
        return resumen;
    }

    //MOSTRAR EL INVENTARIO

    private String mostrarInventario() {
        if (totalProductos == 0) {
            return "El inventario está vacío.";
        }

        StringBuilder sb = new StringBuilder("=== INVENTARIO ===\n");
        for (int i = 0; i < totalProductos; i++) {
            sb.append(i + 1)
              .append(". ")
              .append(nombres[i])
              .append(" - $")
              .append(formatearPrecio(precios[i]))
              .append(" - Existencia: ")
              .append(existencias[i])
              .append("\n");
        }
        return sb.toString().trim();
    }

    //BUSCAR PRODUCTO

    private String manejarBuscarNombre(String nombreBuscado) {
        int pos = buscarIndicePorNombre(nombreBuscado);
        estadoActual = ESTADO_MENU;

        if (pos == -1) {
            return "El producto \"" + nombreBuscado + "\" no está registrado.\n\n" + obtenerMenu();
        }

        return "Producto encontrado:\n"
                + "Nombre: " + nombres[pos] + "\n"
                + "Precio: $" + formatearPrecio(precios[pos]) + "\n"
                + "Existencia: " + existencias[pos] + "\n\n"
                + obtenerMenu();
    }

    //VENDER

    private String manejarVenderNombre(String nombreBuscado) {
        int pos = buscarIndicePorNombre(nombreBuscado);
        if (pos == -1) {
            estadoActual = ESTADO_MENU;
            return "Ese producto no existe.\n\n" + obtenerMenu();
        }

        indiceVenta = pos;
        estadoActual = ESTADO_VENDER_CANTIDAD;
        return "¿Cuántas piezas de \"" + nombres[pos] + "\" deseas vender? (Disponibles: " + existencias[pos] + ")";
    }

    private String manejarVenderCantidad(String textoCantidad) {
        int cantidad;
        try {
            cantidad = Integer.parseInt(textoCantidad);
        } catch (NumberFormatException e) {
            return "Cantidad inválida. Escribe un número entero mayor que 0:";
        }

        if (cantidad <= 0) {
            return "La cantidad a vender debe ser mayor que 0. Intenta de nuevo:";
        }

        int disponibles = existencias[indiceVenta];
        if (cantidad > disponibles) {
            int posGuardada = indiceVenta;
            limpiarTemporales();
            estadoActual = ESTADO_MENU;
            return "No alcanza la existencia: solo quedan " + disponibles
                    + " piezas de " + nombres[posGuardada] + ". No se realizó la venta.\n\n"
                    + obtenerMenu();
        }

        existencias[indiceVenta] = disponibles - cantidad;
        int restantes = existencias[indiceVenta];
        String prodVendido = nombres[indiceVenta];

        limpiarTemporales();
        estadoActual = ESTADO_MENU;

        return "Venta realizada: " + cantidad + " " + prodVendido
                + ". Quedan " + restantes + " piezas.\n\n"
                + obtenerMenu();
    }

    //SACAR REPORTE

    private String generarReporte() {
        if (totalProductos == 0) {
            return "El inventario está vacío. Valor total: $0.00";
        }

        double valorTotal = 0.0;
        int indiceMasCaro = 0;

        for (int i = 0; i < totalProductos; i++) {
            valorTotal += precios[i] * existencias[i];
            if (precios[i] > precios[indiceMasCaro]) {
                indiceMasCaro = i;
            }
        }

        return "=== REPORTE ===\n"
                + "Valor total del inventario: $" + formatearPrecio(valorTotal) + "\n"
                + "Producto más caro: " + nombres[indiceMasCaro]
                + " ($" + formatearPrecio(precios[indiceMasCaro]) + ")";
    }


    private int buscarIndicePorNombre(String nombre) {
        for (int i = 0; i < totalProductos; i++) {
            if (nombres[i].equalsIgnoreCase(nombre.trim())) {
                return i;
            }
        }
        return -1;
    }

    private String formatearPrecio(double valor) {
        if (valor == (long) valor) {
            return String.valueOf((long) valor);
        }
        return String.format(java.util.Locale.US, "%.2f", valor);
    }
}