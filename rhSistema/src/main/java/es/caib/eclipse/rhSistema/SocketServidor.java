package es.caib.eclipse.rhSistema;
import java.io.*;
import java.net.*;

public class SocketServidor {

    private static final int PUERTO = 9090;

    public static void main(String[] args) {
        System.out.println("Servidor RRHH iniciando en puerto " + PUERTO + "");

        // Crear el ServerSocket que escucha el puerto
        
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("[INFO] Servidor listo. Esperando clientes...\n");

            // Bucle para que siempre se acepten nuevos datos
            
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

    
    //  Clase interna: ManejadorCliente
    //  Se ejecuta en un hilo separado por cada cliente conectado.
   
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

                    // Si el cliente pide salir, cierra el hilo
                    if (mensaje.trim().equalsIgnoreCase("EXIT")) break;
                }
            } catch (IOException e) {
                System.err.println("[ERROR] Conexión con " + clienteInfo + ": " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ex) { /* ignorar */ }
                System.out.println("[DESCONECTADO] Cliente: " + clienteInfo);
            }
        }

        // String para procesar los datos y darles formato
        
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
