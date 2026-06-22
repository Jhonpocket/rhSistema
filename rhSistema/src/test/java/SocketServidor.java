import java.io.*;
import java.net.*;

/**
 * =====================================================================
 *  SOCKET SERVIDOR - Sistema de Recursos Humanos
 * =====================================================================
 *  Este servidor escucha en el puerto 9090 y atiende peticiones de
 *  clientes. Por cada cliente crea un hilo independiente para permitir
 *  múltiples conexiones concurrentes.
 *
 *  Protocolo de mensajes (texto plano):
 *    Cliente → Servidor:  COMANDO|param1,param2,...
 *    Servidor → Cliente:  OK|mensaje   ó  ERROR|detalle
 *
 *  Comandos soportados:
 *    INSERT_PAIS        | pais_nombre
 *    INSERT_CIUDAD      | pais_ID,ciud_nombre
 *    INSERT_LOCALIZACION| ciudad_ID,direccion
 *    INSERT_DEPTO       | dpto_nombre,localiz_ID
 *    INSERT_CARGO       | cargo_nombre,sueldo_min,sueldo_max
 *    INSERT_EMPLEADO    | nombre,seg_nombre,email,fecha_nac,sueldo,
 *                         comision,cargo_ID,gerente_ID,dpto_ID
 *    SELECT_EMPLEADO    | empl_ID
 *    UPDATE_EMPLEADO    | empl_ID,nombre,seg_nombre,email,sueldo,
 *                         comision,cargo_ID,dpto_ID
 *    UPDATE_DIRECCION   | empl_ID,nueva_ciudad_ID,nueva_direccion
 *    DELETE_EMPLEADO    | empl_ID,fecha_retiro,cargo_ID,dpto_ID
 *    EXIT               | (cierra la sesión del cliente)
 * =====================================================================
 */
public class SocketServidor {

    private static final int PUERTO = 9090;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Servidor RRHH iniciando en puerto " + PUERTO + "  ║");
        System.out.println("╚══════════════════════════════════════════╝");

        // Crear el ServerSocket que escucha en el puerto indicado
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("[INFO] Servidor listo. Esperando clientes...\n");

            // Bucle infinito: el servidor siempre acepta nuevas conexiones
            while (true) {
                Socket clienteSocket = serverSocket.accept();
                System.out.println("[NUEVA CONEXIÓN] Cliente: "
                        + clienteSocket.getInetAddress().getHostAddress()
                        + ":" + clienteSocket.getPort());

                // Crear un hilo por cada cliente para atención concurrente
                Thread hiloCliente = new Thread(new ManejadorCliente(clienteSocket));
                hiloCliente.start();
            }
        } catch (IOException e) {
            System.err.println("[ERROR CRÍTICO] No se pudo iniciar el servidor: " + e.getMessage());
        }
    }

    // ================================================================
    //  Clase interna: ManejadorCliente (Runnable)
    //  Se ejecuta en un hilo separado por cada cliente conectado.
    // ================================================================
    static class ManejadorCliente implements Runnable {

        private final Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            String clienteInfo = socket.getInetAddress().getHostAddress()
                               + ":" + socket.getPort();
            try (
                // Flujos de entrada y salida del socket
                BufferedReader entrada =
                    new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter salida =
                    new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true)
            ) {
                String mensaje;
                // Leer mensajes del cliente en un bucle hasta que envíe EXIT
                while ((mensaje = entrada.readLine()) != null) {
                    System.out.println("[" + clienteInfo + "] Recibido: " + mensaje);

                    String respuesta = procesarMensaje(mensaje);

                    // Enviar respuesta al cliente
                    salida.println(respuesta);
                    System.out.println("[" + clienteInfo + "] Enviado : " + respuesta);

                    // Si el cliente pide salir, cerrar el hilo
                    if (mensaje.trim().equalsIgnoreCase("EXIT")) break;
                }
            } catch (IOException e) {
                System.err.println("[ERROR] Conexión con " + clienteInfo + ": " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ex) { /* ignorar */ }
                System.out.println("[DESCONECTADO] Cliente: " + clienteInfo);
            }
        }

        /**
         * Parsea el mensaje recibido y delega la operación a EmpleadoOperaciones.
         *
         * Formato esperado: COMANDO|param1,param2,...
         *
         * @param mensaje texto recibido del cliente
         * @return respuesta en formato OK|... o ERROR|...
         */
        private String procesarMensaje(String mensaje) {
            if (mensaje == null || mensaje.isBlank()) {
                return "ERROR|Mensaje vacío";
            }

            // Separar comando de parámetros usando el delimitador '|'
            String[] partes = mensaje.split("\\|", 2);
            String comando = partes[0].trim().toUpperCase();
            String[] params = partes.length > 1
                            ? partes[1].split(",")
                            : new String[0];

            // Despachar según el comando recibido
            switch (comando) {

                case "INSERT_PAIS":
                    return EmpleadoOperaciones.insertarPais(params);

                case "INSERT_CIUDAD":
                    return EmpleadoOperaciones.insertarCiudad(params);

                case "INSERT_LOCALIZACION":
                    return EmpleadoOperaciones.insertarLocalizacion(params);

                case "INSERT_DEPTO":
                    return EmpleadoOperaciones.insertarDepartamento(params);

                case "INSERT_CARGO":
                    return EmpleadoOperaciones.insertarCargo(params);

                case "INSERT_EMPLEADO":
                    return EmpleadoOperaciones.insertarEmpleado(params);

                case "SELECT_EMPLEADO":
                    return EmpleadoOperaciones.consultarEmpleado(params);

                case "UPDATE_EMPLEADO":
                    return EmpleadoOperaciones.actualizarEmpleado(params);

                case "UPDATE_DIRECCION":
                    return EmpleadoOperaciones.actualizarDireccion(params);

                case "DELETE_EMPLEADO":
                    return EmpleadoOperaciones.retirarEmpleado(params);

                case "EXIT":
                    return "OK|Sesión cerrada. ¡Hasta luego!";

                default:
                    return "ERROR|Comando desconocido: " + comando;
            }
        }
    }
}
