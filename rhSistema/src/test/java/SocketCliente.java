import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * =====================================================================
 *  SOCKET CLIENTE - Sistema de Recursos Humanos
 * =====================================================================
 *  Se conecta al SocketServidor usando su IP y puerto.
 *  Presenta un menú interactivo para que el usuario capture la
 *  información y envía los comandos al servidor.
 *  Los resultados se muestran únicamente en este cliente.
 *
 *  Uso:
 *    java SocketCliente [ip_servidor] [puerto]
 *    Ejemplo: java SocketCliente 192.168.1.10 9090
 *    Si no se pasan argumentos usa localhost:9090
 * =====================================================================
 */
public class SocketCliente {

    // IP y puerto del servidor (pueden venir por argumentos)
    private static String HOST  = "localhost";
    private static int    PUERTO = 9090;

    // Objetos globales de comunicación con el servidor
    private static PrintWriter  salida;
    private static BufferedReader entrada;
    private static Scanner teclado = new Scanner(System.in);

    public static void main(String[] args) throws Exception {

        // Leer IP y puerto desde argumentos de línea de comandos si existen
        if (args.length >= 1) HOST   = args[0];
        if (args.length >= 2) PUERTO = Integer.parseInt(args[1]);

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   SISTEMA RRHH - Cliente de Sockets      ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("Conectando a " + HOST + ":" + PUERTO + " ...");

        // Abrir conexión con el servidor
        try (Socket socket = new Socket(HOST, PUERTO)) {
            salida  = new PrintWriter(
                        new OutputStreamWriter(socket.getOutputStream()), true);
            entrada = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

            System.out.println("[OK] Conectado al servidor.\n");
            menuPrincipal();

        } catch (ConnectException e) {
            System.err.println("[ERROR] No se pudo conectar con el servidor: " + e.getMessage());
        }
    }

    // ================================================================
    //  MENÚ PRINCIPAL
    // ================================================================
    private static void menuPrincipal() throws IOException {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n══════════════════════════════════════");
            System.out.println("           MENÚ PRINCIPAL");
            System.out.println("══════════════════════════════════════");
            System.out.println("  1. Insertar datos maestros");
            System.out.println("  2. Insertar empleado");
            System.out.println("  3. Consultar empleado");
            System.out.println("  4. Actualizar empleado");
            System.out.println("  5. Actualizar dirección de empleado");
            System.out.println("  6. Retirar empleado (→ Histórico)");
            System.out.println("  0. Salir");
            System.out.println("══════════════════════════════════════");
            System.out.print("  Seleccione una opción: ");

            String opcion = teclado.nextLine().trim();

            switch (opcion) {
                case "1": menuDatosMaestros(); break;
                case "2": flujoInsertarEmpleado(); break;
                case "3": flujoConsultarEmpleado(); break;
                case "4": flujoActualizarEmpleado(); break;
                case "5": flujoActualizarDireccion(); break;
                case "6": flujoRetirarEmpleado(); break;
                case "0":
                    enviarYMostrar("EXIT");
                    continuar = false;
                    break;
                default:
                    System.out.println("[!] Opción inválida. Intente de nuevo.");
            }
        }
    }

    // ================================================================
    //  SUBMENÚ: DATOS MAESTROS
    // ================================================================
    private static void menuDatosMaestros() throws IOException {
        System.out.println("\n--- Datos Maestros ---");
        System.out.println("  a. Insertar País");
        System.out.println("  b. Insertar Ciudad");
        System.out.println("  c. Insertar Localización");
        System.out.println("  d. Insertar Departamento");
        System.out.println("  e. Insertar Cargo");
        System.out.print("  Opción: ");
        String op = teclado.nextLine().trim().toLowerCase();

        switch (op) {
            case "a": flujoInsertarPais(); break;
            case "b": flujoInsertarCiudad(); break;
            case "c": flujoInsertarLocalizacion(); break;
            case "d": flujoInsertarDepartamento(); break;
            case "e": flujoInsertarCargo(); break;
            default:  System.out.println("[!] Opción inválida.");
        }
    }

    // ================================================================
    //  FLUJOS DE CAPTURA Y ENVÍO
    // ================================================================

    /** Captura datos de un país y los envía al servidor */
    private static void flujoInsertarPais() throws IOException {
        System.out.println("\n-- INSERTAR PAÍS --");
        System.out.print("Nombre del país: ");
        String nombre = teclado.nextLine();

        enviarYMostrar("INSERT_PAIS|" + nombre);
    }

    /** Captura datos de una ciudad y los envía al servidor */
    private static void flujoInsertarCiudad() throws IOException {
        System.out.println("\n-- INSERTAR CIUDAD --");
        System.out.print("ID del país:      ");
        String paisID = teclado.nextLine();
        System.out.print("Nombre ciudad:    ");
        String nombre = teclado.nextLine();

        enviarYMostrar("INSERT_CIUDAD|" + paisID + "," + nombre);
    }

    /** Captura datos de una localización y los envía al servidor */
    private static void flujoInsertarLocalizacion() throws IOException {
        System.out.println("\n-- INSERTAR LOCALIZACIÓN --");
        System.out.print("ID de la ciudad:  ");
        String ciudadID = teclado.nextLine();
        System.out.print("Dirección:        ");
        String dir = teclado.nextLine();

        enviarYMostrar("INSERT_LOCALIZACION|" + ciudadID + "," + dir);
    }

    /** Captura datos de un departamento y los envía al servidor */
    private static void flujoInsertarDepartamento() throws IOException {
        System.out.println("\n-- INSERTAR DEPARTAMENTO --");
        System.out.print("Nombre departamento: ");
        String nombre = teclado.nextLine();
        System.out.print("ID localización:     ");
        String locID = teclado.nextLine();

        enviarYMostrar("INSERT_DEPTO|" + nombre + "," + locID);
    }

    /** Captura datos de un cargo y los envía al servidor */
    private static void flujoInsertarCargo() throws IOException {
        System.out.println("\n-- INSERTAR CARGO --");
        System.out.print("Nombre del cargo:  ");
        String nombre = teclado.nextLine();
        System.out.print("Sueldo mínimo:     ");
        String min = teclado.nextLine();
        System.out.print("Sueldo máximo:     ");
        String max = teclado.nextLine();

        enviarYMostrar("INSERT_CARGO|" + nombre + "," + min + "," + max);
    }

    /** Captura datos de un empleado y los envía al servidor */
    private static void flujoInsertarEmpleado() throws IOException {
        System.out.println("\n-- INSERTAR EMPLEADO --");
        System.out.print("Primer nombre:          ");
        String pNombre = teclado.nextLine();
        System.out.print("Segundo nombre (Enter si no):  ");
        String sNombre = teclado.nextLine();
        System.out.print("Email:                  ");
        String email = teclado.nextLine();
        System.out.print("Fecha nacimiento (YYYY-MM-DD): ");
        String fecha = teclado.nextLine();
        System.out.print("Sueldo:                 ");
        String sueldo = teclado.nextLine();
        System.out.print("Comisión (0 si no tiene): ");
        String comision = teclado.nextLine();
        System.out.print("ID del cargo:           ");
        String cargoID = teclado.nextLine();
        System.out.print("ID del gerente (Enter si no tiene): ");
        String gerenteID = teclado.nextLine();
        if (gerenteID.isBlank()) gerenteID = "null";
        System.out.print("ID del departamento:    ");
        String dptoID = teclado.nextLine();

        String mensaje = "INSERT_EMPLEADO|"
            + pNombre + "," + sNombre + "," + email + ","
            + fecha + "," + sueldo + "," + comision + ","
            + cargoID + "," + gerenteID + "," + dptoID;

        enviarYMostrar(mensaje);
    }

    /** Captura el ID del empleado a consultar y muestra los resultados */
    private static void flujoConsultarEmpleado() throws IOException {
        System.out.println("\n-- CONSULTAR EMPLEADO --");
        System.out.print("ID del empleado: ");
        String id = teclado.nextLine();

        enviarYMostrar("SELECT_EMPLEADO|" + id);
    }

    /** Captura los nuevos datos del empleado y los envía para actualizar */
    private static void flujoActualizarEmpleado() throws IOException {
        System.out.println("\n-- ACTUALIZAR EMPLEADO --");
        System.out.print("ID del empleado a actualizar: ");
        String id = teclado.nextLine();
        System.out.print("Nuevo primer nombre:    ");
        String pNombre = teclado.nextLine();
        System.out.print("Nuevo segundo nombre (Enter si no): ");
        String sNombre = teclado.nextLine();
        System.out.print("Nuevo email:            ");
        String email = teclado.nextLine();
        System.out.print("Nuevo sueldo:           ");
        String sueldo = teclado.nextLine();
        System.out.print("Nueva comisión:         ");
        String comision = teclado.nextLine();
        System.out.print("Nuevo ID cargo:         ");
        String cargoID = teclado.nextLine();
        System.out.print("Nuevo ID departamento:  ");
        String dptoID = teclado.nextLine();

        String mensaje = "UPDATE_EMPLEADO|"
            + id + "," + pNombre + "," + sNombre + "," + email + ","
            + sueldo + "," + comision + "," + cargoID + "," + dptoID;

        enviarYMostrar(mensaje);
    }

    /** Captura los nuevos datos de dirección para un empleado */
    private static void flujoActualizarDireccion() throws IOException {
        System.out.println("\n-- ACTUALIZAR DIRECCIÓN DEL EMPLEADO --");
        System.out.print("ID del empleado:        ");
        String id = teclado.nextLine();
        System.out.print("Nueva ciudad ID:        ");
        String ciudadID = teclado.nextLine();
        System.out.print("Nueva dirección:        ");
        String dir = teclado.nextLine();

        enviarYMostrar("UPDATE_DIRECCION|" + id + "," + ciudadID + "," + dir);

        // Consultar automáticamente el empleado para verificar el cambio
        System.out.println("\n[i] Consultando empleado para verificar el cambio...");
        enviarYMostrar("SELECT_EMPLEADO|" + id);
    }

    /** Captura los datos necesarios para retirar un empleado */
    private static void flujoRetirarEmpleado() throws IOException {
        System.out.println("\n-- RETIRAR EMPLEADO (→ HISTÓRICO) --");
        System.out.print("ID del empleado a retirar:    ");
        String id = teclado.nextLine();
        System.out.print("Fecha de retiro (YYYY-MM-DD): ");
        String fecha = teclado.nextLine();
        System.out.print("ID del cargo que tenía:       ");
        String cargoID = teclado.nextLine();
        System.out.print("ID del departamento que tenía: ");
        String dptoID = teclado.nextLine();

        enviarYMostrar("DELETE_EMPLEADO|" + id + "," + fecha + "," + cargoID + "," + dptoID);
    }

    // ================================================================
    //  MÉTODO AUXILIAR: enviar mensaje y mostrar respuesta
    // ================================================================

    /**
     * Envía una cadena al servidor y muestra la respuesta en pantalla.
     * @param mensaje el comando con sus parámetros
     */
    private static void enviarYMostrar(String mensaje) throws IOException {
        salida.println(mensaje); // Enviar al servidor

        // Leer respuesta (puede ser multilínea cuando hay SELECT)
        String linea;
        System.out.println("\n┌─ RESPUESTA DEL SERVIDOR ─────────────────");
        while ((linea = entrada.readLine()) != null) {
            // Formatear la respuesta quitando el prefijo OK| o ERROR|
            if (linea.startsWith("OK|")) {
                System.out.println("│ ✔ " + linea.substring(3));
            } else if (linea.startsWith("ERROR|")) {
                System.out.println("│ ✘ " + linea.substring(6));
            } else {
                System.out.println("│ " + linea);
            }
            // Si la respuesta fue de una sola línea salimos del while
            // (el servidor envía exactamente una línea por comando)
            break;
        }
        // Para SELECT, el servidor envía el bloque multilínea como una sola línea
        // con \n incrustados; lo reemplazamos para mostrarlo bonito
        System.out.println("└───────────────────────────────────────────");
    }
}
