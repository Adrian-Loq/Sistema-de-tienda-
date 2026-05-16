/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package exa;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;
import java.util.Stack;

class Producto {
    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;

    public Producto(String codigo, String nombre, String categoria, double precio, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
    }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("Codigo: %-8s | Nombre: %-20s | Categoria: %-15s | Precio: $%-7.2f | Stock: %-5d", 
                codigo, nombre, categoria, precio, stock);
    }
}
class NodoArbol {
    Producto producto;
    NodoArbol izquierdo;
    NodoArbol derecho;

    public NodoArbol(Producto producto) {
        this.producto = producto;
        this.izquierdo = null;
        this.derecho = null;
    }
}

class ArbolBinarioBusqueda {
    private NodoArbol raiz;

    public void insertar(Producto producto) {
        raiz = insertarRecursivo(raiz, producto);
    }

    private NodoArbol insertarRecursivo(NodoArbol actual, Producto producto) {
        if (actual == null) {
            return new NodoArbol(producto);
        }
        if (producto.getCodigo().compareTo(actual.producto.getCodigo()) < 0) {
            actual.izquierdo = insertarRecursivo(actual.izquierdo, producto);
        } else if (producto.getCodigo().compareTo(actual.producto.getCodigo()) > 0) {
            actual.derecho = insertarRecursivo(actual.derecho, producto);
        }
        return actual;
    }

    public void mostrarInOrder() {
        if (raiz == null) {
            System.out.println("El arbol esta vacio.");
        } else {
            mostrarInOrderRecursivo(raiz);
        }
    }

    private void mostrarInOrderRecursivo(NodoArbol nodo) {
        if (nodo != null) {
            mostrarInOrderRecursivo(nodo.izquierdo);
            System.out.println(nodo.producto);
            mostrarInOrderRecursivo(nodo.derecho);
        }
    }

    public void vaciar() {
        this.raiz = null;
    }
}

public class Sistema{

    private static final String ARCHIVO_DATOS = "productos.txt";
    private static final String ARCHIVO_REPORTE = "reporte_productos.txt";
    
    private static ArrayList<Producto> listaProductos = new ArrayList<>();
    private static ArbolBinarioBusqueda arbolProductos = new ArbolBinarioBusqueda();
    private static Stack<String> historialVentas = new Stack<>(); 
    
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        cargarDatosDesdeArchivo();
        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opcion: ");
            switch (opcion) {
                case 1:
                    registrarProducto();
                    break;
                case 2:
                    buscarProductoPorCodigo();
                    break;
                case 3:
                    realizarVenta();
                    break;
                case 4:
                    System.out.println("\n--- PRODUCTOS ORDENADOS POR CODIGO---");
                    arbolProductos.mostrarInOrder();
                    break;
                case 5:
                    menuOrdenamientoYVisualizacion();
                    break;
                case 6:
                    calcularYMostrarTotalStock();
                    break;
                case 7:
                    guardarReporteEnArchivo();
                    break;
                case 8:
                    mostrarHistorialVentas(); 
                    break;
                case 9:
                    guardarDatosEnArchivo();
                    System.out.println("Datos guardados correctamente. Saliendo del sistema...");
                    break;
                default:
                    System.out.println("Opcion no valida. Intente de nuevo.");
            }
        } while (opcion != 9);
    }

    private static void mostrarMenu() {
        System.out.println("\n=============================================");
        System.out.println("    SISTEMA DE GESTION DE PRODUCTOS TECH      ");
        System.out.println("=============================================");
        System.out.println("1. Registrar Producto");
        System.out.println("2. Buscar Producto por Codigo");
        System.out.println("3. Realizar Venta");
        System.out.println("4. Mostrar Productos mediante Arbol");
        System.out.println("5. Mostrar Productos por Criterio");
        System.out.println("6. Calcular Suma Total de Stock");
        System.out.println("7. Generar Reporte de Texto");
        System.out.println("8. Ver Historial Reciente de Ventas");
        System.out.println("9. Guardar y Salir");
        System.out.println("=============================================");
    }

    private static void registrarProducto() {
        System.out.println("\n--- REGISTRO DE NUEVO PRODUCTO ---");
        String codigo;
        
        // Regla 1: Codigo unico
        while (true) {
            System.out.print("Ingrese codigo del producto: ");
            codigo = scanner.nextLine().trim();
            if (codigo.isEmpty()) {
                System.out.println("El codigo no puede estar vacio.");
                continue;
            }
            if (buscarPorCodigo(codigo) != null) {
                System.out.println("Error: El codigo ya existe. Ingrese uno unico.");
            } else {
                break;
            }
        }

        // Regla 2: Nombre no vacio
        String nombre;
        while (true) {
            System.out.print("Ingrese nombre del producto: ");
            nombre = scanner.nextLine().trim();
            if (nombre.isEmpty()) {
                System.out.println("Error: El nombre no puede estar vacio.");
            } else {
                break;
            }
        }

        System.out.print("Ingrese categoria del producto: ");
        String categoria = scanner.nextLine().trim();
        
        double precio;
        while (true) {
            precio = leerDouble("Ingrese precio del producto (mayor a 0): ");
            if (precio <= 0) {
                System.out.println("Error: El precio debe ser estrictamente mayor a 0.");
            } else {
                break;
            }
        }
        int stock;
        while (true) {
            stock = leerEntero("Ingrese stock inicial (no puede ser negativo): ");
            if (stock < 0) {
                System.out.println("Error: El stock no puede ser un numero negativo.");
            } else {
                break;
            }
        }

        Producto nuevo = new Producto(codigo, nombre, categoria, precio, stock);
        listaProductos.add(nuevo);
        arbolProductos.insertar(nuevo);
        System.out.println("Producto registrado con exito de manera local.");
    }

    private static void buscarProductoPorCodigo() {
        System.out.println("\n--- BUSQUEDA DE PRODUCTO ---");
        System.out.print("Ingrese el codigo a buscar: ");
        String codigo = scanner.nextLine().trim();

        Producto p = buscarPorCodigo(codigo);
        if (p != null) {
            System.out.println("\nProducto Encontrado:");
            System.out.println(p);
        } else {
            System.out.println("El producto con codigo '" + codigo + "' no existe.");
        }
    }

    private static void realizarVenta() {
        System.out.println("\n--- PROCESAR VENTA ---");
        System.out.print("Ingrese el codigo del producto a vender: ");
        String codigo = scanner.nextLine().trim();

        Producto p = buscarPorCodigo(codigo);
        if (p == null) {
            System.out.println("Error: El producto no existe.");
            return;
        }

        System.out.println("Producto seleccionado: " + p.getNombre() + " | Stock actual: " + p.getStock());
        int cantidad = leerEntero("Ingrese la cantidad a vender: ");

        if (cantidad <= 0) {
            System.out.println("Cantidad invalida para la venta.");
            return;
        }

        if (p.getStock() < cantidad) {
            System.out.println("Venta rechazada: Stock insuficiente. No se puede completar la operacion.");
        } else {
            p.setStock(p.getStock() - cantidad);
            String logVenta = "Venta: " + cantidad + " unid. de " + p.getNombre() + " [Codigo: " + p.getCodigo() + "]";
            historialVentas.push(logVenta); 
            System.out.println("Venta exitosa. Nuevo stock: " + p.getStock());
        }
    }

    private static void menuOrdenamientoYVisualizacion() {
        System.out.println("\n--- CRITERIOS DE ORDENAMIENTO ---");
        System.out.println("1. Ordenar por Nombre");
        System.out.println("2. Ordenar por Precio");
        System.out.println("3. Ordenar por Stock");
        int criterio = leerEntero("Seleccione una opcion: ");

        ArrayList<Producto> listaOrdenada = new ArrayList<>(listaProductos);

        switch (criterio) {
            case 1:
                Collections.sort(listaOrdenada, new Comparator<Producto>() {
                    @Override
                    public int compare(Producto p1, Producto p2) {
                        return p1.getNombre().compareToIgnoreCase(p2.getNombre());
                    }
                });
                break;
            case 2:
                Collections.sort(listaOrdenada, new Comparator<Producto>() {
                    @Override
                    public int compare(Producto p1, Producto p2) {
                        return Double.compare(p1.getPrecio(), p2.getPrecio());
                    }
                });
                break;
            case 3:
                Collections.sort(listaOrdenada, new Comparator<Producto>() {
                    @Override
                    public int compare(Producto p1, Producto p2) {
                        return Integer.compare(p1.getStock(), p2.getStock());
                    }
                });
                break;
            default:
                System.out.println("Opcion no valida.");
                return;
        }

        System.out.println("\n--- LISTA ORDENADA ---");
        for (Producto p : listaOrdenada) {
            System.out.println(p);
        }
    }

    private static void calcularYMostrarTotalStock() {
        int totalStock = calcularSumaStockRecursiva(listaProductos, 0);
        System.out.println("\n=============================================");
        System.out.println("Suma total del stock (Calculo Recursivo): " + totalStock);
        System.out.println("=============================================");
    }

    private static void mostrarHistorialVentas() {
        System.out.println("\n--- HISTORIAL RECIENTE DE VENTAS (Estructura Stack LIFO) ---");
        if (historialVentas.isEmpty()) {
            System.out.println("No se han realizado ventas en esta sesion.");
            return;
        }
        Stack<String> copiaHistorial = (Stack<String>) historialVentas.clone();
        while (!copiaHistorial.isEmpty()) {
            System.out.println("- " + copiaHistorial.pop());
        }
    }
    private static int calcularSumaStockRecursiva(ArrayList<Producto> lista, int indice) {
        if (indice >= lista.size()) {
            return 0;
        }
        return lista.get(indice).getStock() + calcularSumaStockRecursiva(lista, indice + 1);
    }

    private static Producto buscarPorCodigo(String codigo) {
        for (Producto p : listaProductos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

  
    private static void guardarDatosEnArchivo() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_DATOS))) {
            for (Producto p : listaProductos) {
                bw.write(p.getCodigo() + ";" +
                         p.getNombre() + ";" +
                         p.getCategoria() + ";" +
                         p.getPrecio() + ";" +
                         p.getStock());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error al guardar persistencia de datos: " + e.getMessage());
        }
    }

    private static void cargarDatosDesdeArchivo() {
        File archivo = new File(ARCHIVO_DATOS);
        if (!archivo.exists()) {
            return; 
        }

        listaProductos.clear();
        arbolProductos.vaciar();

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(";");
                if (datos.length == 5) {
                    String codigo = datos[0];
                    String nombre = datos[1];
                    String categoria = datos[2];
                    double precio = Double.parseDouble(datos[3]);
                    int stock = Integer.parseInt(datos[4]);

                    Producto p = new Producto(codigo, nombre, categoria, precio, stock);
                    listaProductos.add(p);
                    arbolProductos.insertar(p);
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Aviso: Ocurrio un inconveniente al cargar el archivo de datos.");
        }
    }

    private static void guardarReporteEnArchivo() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_REPORTE))) {
            pw.println("=================================================================================");
            pw.println("                      REPORTE COMPLETO DE PRODUCTOS TECH                         ");
            pw.println("=================================================================================");
            pw.printf("%-10s | %-25s | %-15s | %-10s | %-8s\n", "CODIGO", "NOMBRE", "CATEGORIA", "PRECIO", "STOCK");
            pw.println("---------------------------------------------------------------------------------");
            
            for (Producto p : listaProductos) {
                pw.printf("%-10s | %-25s | %-15s | $%-9.2f | %-8d\n", 
                        p.getCodigo(), p.getNombre(), p.getCategoria(), p.getPrecio(), p.getStock());
            }
            pw.println("---------------------------------------------------------------------------------");
            pw.println("Total de productos distintos registrados: " + listaProductos.size());
            pw.println("Suma agregada de unidades en stock: " + calcularSumaStockRecursiva(listaProductos, 0));
            pw.println("=================================================================================");
            
            System.out.println("Reporte estructurado generado exitosamente en: '" + ARCHIVO_REPORTE + "'");
        } catch (IOException e) {
            System.out.println("Error al escribir el archivo de reporte: " + e.getMessage());
        }
    }
    
    private static int leerEntero(String mensaje) {
        int valor;
        while (true) {
            System.out.print(mensaje);
            try {
                valor = Integer.parseInt(scanner.nextLine());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un numero entero valido.");
            }
        }
    }

    private static double leerDouble(String mensaje) {
        double valor;
        while (true) {
            System.out.print(mensaje);
            try {
                valor = Double.parseDouble(scanner.nextLine());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Error: Debe ingresar un valor numerico decimal valido.");
            }
        }
    }
}
