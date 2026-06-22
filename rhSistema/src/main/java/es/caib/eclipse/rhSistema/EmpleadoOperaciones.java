package es.caib.eclipse.rhSistema;
import java.sql.*;
import java.util.StringJoiner;

/**
 * Clase que contiene toda la lógica de operaciones CRUD sobre la tabla empleados
 * y las operaciones relacionadas (países, ciudades, localizaciones, departamentos, cargos, histórico).
 *
 * Cada método recibe los parámetros separados por comas desde el cliente y
 * retorna un String con el resultado para enviarlo de vuelta al socket cliente.
 */

public class EmpleadoOperaciones {

    // INSERT DE DATOS EMPRESARIALES  

	//Verifica si ya existe un valor en un campo de una tabla.
	 
	
	private static boolean existeDuplicado(Connection con, String tabla, 
	                                        String campo, String valor) throws SQLException {
	    String sql = "SELECT COUNT(*) FROM " + tabla + " WHERE " + campo + " = ?";
	    try (PreparedStatement ps = con.prepareStatement(sql)) {
	        ps.setString(1, valor.trim());
	        ResultSet rs = ps.executeQuery();
	        rs.next();
	        return rs.getInt(1) > 0;
	    }
	}

	/** Inserta un país verificando duplicados */
	
	public static String insertarPais(String[] params) {
	    try (Connection con = DatabaseConnection.getConnection()) {
	        // Verificar duplicado antes de insertar
	        if (existeDuplicado(con, "paises", "pais_nombre", params[0])) {
	            return "ERROR|Ya existe un país con el nombre: " + params[0].trim();
	        }
	        String sql = "INSERT INTO paises (pais_nombre) VALUES (?)";
	        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	            ps.setString(1, params[0].trim());
	            ps.executeUpdate();
	            ResultSet rs = ps.getGeneratedKeys();
	            if (rs.next()) return "OK|País insertado con ID: " + rs.getInt(1);
	        }
	        return "ERROR|No se pudo obtener el ID generado";
	    } catch (SQLException e) {
	        return "ERROR|" + e.getMessage();
	    }
	}

	/** Inserta una ciudad verificando duplicados */
	
	public static String insertarCiudad(String[] params) {
	    try (Connection con = DatabaseConnection.getConnection()) {
	        if (existeDuplicado(con, "ciudades", "ciud_nombre", params[1])) {
	            return "ERROR|Ya existe una ciudad con el nombre: " + params[1].trim();
	        }
	        String sql = "INSERT INTO ciudades (ciud_pais_ID, ciud_nombre) VALUES (?, ?)";
	        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	            ps.setInt(1, Integer.parseInt(params[0].trim()));
	            ps.setString(2, params[1].trim());
	            ps.executeUpdate();
	            ResultSet rs = ps.getGeneratedKeys();
	            if (rs.next()) return "OK|Ciudad insertada con ID: " + rs.getInt(1);
	        }
	        return "ERROR|No se pudo obtener el ID generado";
	    } catch (SQLException e) {
	        return "ERROR|" + e.getMessage();
	    }
	}

	/** Inserta una localización verificando duplicados */
	
	public static String insertarLocalizacion(String[] params) {
	    try (Connection con = DatabaseConnection.getConnection()) {
	        if (existeDuplicado(con, "localizaciones", "localiz_direccion", params[1])) {
	            return "ERROR|Ya existe una localización con la dirección: " + params[1].trim();
	        }
	        String sql = "INSERT INTO localizaciones (localiz_ciudad_ID, localiz_direccion) VALUES (?, ?)";
	        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	            ps.setInt(1, Integer.parseInt(params[0].trim()));
	            ps.setString(2, params[1].trim());
	            ps.executeUpdate();
	            ResultSet rs = ps.getGeneratedKeys();
	            if (rs.next()) return "OK|Localización insertada con ID: " + rs.getInt(1);
	        }
	        return "ERROR|No se pudo obtener el ID generado";
	    } catch (SQLException e) {
	        return "ERROR|" + e.getMessage();
	    }
	}

	/** Inserta un departamento verificando duplicados */
	
	public static String insertarDepartamento(String[] params) {
	    try (Connection con = DatabaseConnection.getConnection()) {
	        if (existeDuplicado(con, "departamentos", "dpto_nombre", params[0])) {
	            return "ERROR|Ya existe un departamento con el nombre: " + params[0].trim();
	        }
	        String sql = "INSERT INTO departamentos (dpto_nombre, localiz_ID) VALUES (?, ?)";
	        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	            ps.setString(1, params[0].trim());
	            ps.setInt(2, Integer.parseInt(params[1].trim()));
	            ps.executeUpdate();
	            ResultSet rs = ps.getGeneratedKeys();
	            if (rs.next()) return "OK|Departamento insertado con ID: " + rs.getInt(1);
	        }
	        return "ERROR|No se pudo obtener el ID generado";
	    } catch (SQLException e) {
	        return "ERROR|" + e.getMessage();
	    }
	}

	/** Inserta un cargo verificando duplicados */
	
	public static String insertarCargo(String[] params) {
	    try (Connection con = DatabaseConnection.getConnection()) {
	        if (existeDuplicado(con, "cargos", "cargo_nombre", params[0])) {
	            return "ERROR|Ya existe un cargo con el nombre: " + params[0].trim();
	        }
	        String sql = "INSERT INTO cargos (cargo_nombre, cargo_sueldo_minimo, cargo_sueldo_maximo) VALUES (?, ?, ?)";
	        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
	            ps.setString(1, params[0].trim());
	            ps.setBigDecimal(2, new java.math.BigDecimal(params[1].trim()));
	            ps.setBigDecimal(3, new java.math.BigDecimal(params[2].trim()));
	            ps.executeUpdate();
	            ResultSet rs = ps.getGeneratedKeys();
	            if (rs.next()) return "OK|Cargo insertado con ID: " + rs.getInt(1);
	        }
	        return "ERROR|No se pudo obtener el ID generado";
	    } catch (SQLException e) {
	        return "ERROR|" + e.getMessage();
	    }
	}

    
     /*  INSERT EMPLEADO
   
     * Inserta un nuevo empleado.
     * Parámetros: primer_nombre, segundo_nombre, email, fecha_nac(YYYY-MM-DD),
     *             sueldo, comision, cargo_ID, gerente_ID, dpto_ID
     */
	
    public static String insertarEmpleado(String[] params) {
        String sql = "INSERT INTO empleados "
                   + "(empl_primer_nombre, empl_segundo_nombre, empl_email, empl_fecha_nac, "
                   + " empl_sueldo, empl_comision, empl_cargo_ID, empl_Gerente_ID, empl_dpto_ID) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, params[0].trim());
            // segundo_nombre puede ser vacío
            ps.setString(2, params[1].trim().isEmpty() ? null : params[1].trim());
            ps.setString(3, params[2].trim());
            ps.setDate(4, Date.valueOf(params[3].trim()));
            ps.setBigDecimal(5, new java.math.BigDecimal(params[4].trim()));
            // comision puede ser 0
            ps.setBigDecimal(6, new java.math.BigDecimal(params[5].trim()));
            ps.setInt(7, Integer.parseInt(params[6].trim()));
            // gerente puede ser NULL
            String gerente = params[7].trim();
            if (gerente.isEmpty() || gerente.equalsIgnoreCase("null")) {
                ps.setNull(8, Types.INTEGER);
            } else {
                ps.setInt(8, Integer.parseInt(gerente));
            }
            ps.setInt(9, Integer.parseInt(params[8].trim()));

            ps.executeUpdate();
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return "OK|Empleado insertado con ID: " + rs.getInt(1);
            }
            return "ERROR|No se pudo obtener el ID generado";
        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    /* SELECT EMPLEADO

    /**
     * Consulta un empleado por su ID con todos sus datos relacionados.
     * Parámetros: empl_ID
     */
    
    public static String consultarEmpleado(String[] params) {
        String sql =
            "SELECT e.empl_ID, e.empl_primer_nombre, e.empl_segundo_nombre, e.empl_email, "
          + "       e.empl_fecha_nac, e.empl_sueldo, e.empl_comision, "
          + "       c.cargo_nombre, d.dpto_nombre, "
          + "       l.localiz_direccion, ci.ciud_nombre, p.pais_nombre "
          + "FROM empleados e "
          + "JOIN cargos c      ON e.empl_cargo_ID  = c.cargo_ID "
          + "JOIN departamentos d ON e.empl_dpto_ID = d.dpto_ID "
          + "JOIN localizaciones l ON d.localiz_ID  = l.localiz_ID "
          + "JOIN ciudades ci   ON l.localiz_ciudad_ID = ci.ciud_ID "
          + "JOIN paises p      ON ci.ciud_pais_ID = p.pais_ID "
          + "WHERE e.empl_ID = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, Integer.parseInt(params[0].trim()));
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
            	StringJoiner sj = new StringJoiner("~");
                sj.add("=== DATOS DEL EMPLEADO ===");
                sj.add("ID           : " + rs.getInt("empl_ID"));
                sj.add("Nombre       : " + rs.getString("empl_primer_nombre")
                                  + " " + (rs.getString("empl_segundo_nombre") != null
                                            ? rs.getString("empl_segundo_nombre") : ""));
                sj.add("Email        : " + rs.getString("empl_email"));
                sj.add("Fecha Nac.   : " + rs.getDate("empl_fecha_nac"));
                sj.add("Sueldo       : $" + rs.getBigDecimal("empl_sueldo"));
                sj.add("Comisión     : $" + rs.getBigDecimal("empl_comision"));
                sj.add("Cargo        : " + rs.getString("cargo_nombre"));
                sj.add("Departamento : " + rs.getString("dpto_nombre"));
                sj.add("Dirección    : " + rs.getString("localiz_direccion"));
                sj.add("Ciudad       : " + rs.getString("ciud_nombre"));
                sj.add("País         : " + rs.getString("pais_nombre"));
                return "OK|" + sj.toString();
            } else {
                return "ERROR|No se encontró el empleado con ID: " + params[0];
            }
        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    /* UPDATE EMPLEADO

    /**
     * Actualiza datos de un empleado.
     * Parámetros: empl_ID, primer_nombre, segundo_nombre, email,
     *             sueldo, comision, cargo_ID, dpto_ID
     */
    
    public static String actualizarEmpleado(String[] params) {
        String sql = "UPDATE empleados SET "
                   + "empl_primer_nombre = ?, empl_segundo_nombre = ?, empl_email = ?, "
                   + "empl_sueldo = ?, empl_comision = ?, empl_cargo_ID = ?, empl_dpto_ID = ? "
                   + "WHERE empl_ID = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, params[1].trim());
            ps.setString(2, params[2].trim().isEmpty() ? null : params[2].trim());
            ps.setString(3, params[3].trim());
            ps.setBigDecimal(4, new java.math.BigDecimal(params[4].trim()));
            ps.setBigDecimal(5, new java.math.BigDecimal(params[5].trim()));
            ps.setInt(6, Integer.parseInt(params[6].trim()));
            ps.setInt(7, Integer.parseInt(params[7].trim()));
            ps.setInt(8, Integer.parseInt(params[0].trim()));

            int filas = ps.executeUpdate();
            if (filas > 0) {
                return "OK|Empleado ID " + params[0] + " actualizado correctamente.";
            } else {
                return "ERROR|No se encontró el empleado con ID: " + params[0];
            }
        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    /**
     * Actualiza la dirección y ciudad de un empleado.
     * Para ello actualiza la localización asociada al departamento del empleado.
     * Parámetros: empl_ID, nueva_ciudad_ID, nueva_direccion
     */
    public static String actualizarDireccion(String[] params) {
        // Primero obtenemos la localización del departamento del empleado
        String sqlSelect = "SELECT d.localiz_ID FROM empleados e "
                         + "JOIN departamentos d ON e.empl_dpto_ID = d.dpto_ID "
                         + "WHERE e.empl_ID = ?";
        String sqlUpdate = "UPDATE localizaciones SET localiz_ciudad_ID = ?, localiz_direccion = ? "
                         + "WHERE localiz_ID = ?";
        try (Connection con = DatabaseConnection.getConnection()) {
            // Obtener localiz_ID
            int localizID;
            try (PreparedStatement ps = con.prepareStatement(sqlSelect)) {
                ps.setInt(1, Integer.parseInt(params[0].trim()));
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    return "ERROR|No se encontró el empleado con ID: " + params[0];
                }
                localizID = rs.getInt("localiz_ID");
            }
            // Actualizar localización
            try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                ps.setInt(1, Integer.parseInt(params[1].trim()));
                ps.setString(2, params[2].trim());
                ps.setInt(3, localizID);
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    return "OK|Dirección actualizada correctamente. Localización ID: " + localizID;
                } else {
                    return "ERROR|No se pudo actualizar la dirección";
                }
            }
        } catch (SQLException e) {
            return "ERROR|" + e.getMessage();
        }
    }

    /* DELETE EMPLEADO (pasa a histórico)

    /**
     * Retira un empleado: lo marca como inactivo y lo registra en la tabla histórico.
     * Parámetros: empl_ID, fecha_retiro(YYYY-MM-DD), cargo_ID, dpto_ID
     */
     
    
    public static String retirarEmpleado(String[] params) {
        String sqlHistorico = "INSERT INTO historico "
                            + "(emphist_ID, emphist_fecha_retiro, emphist_cargo_ID, emphist_dpto_ID) "
                            + "VALUES (?, ?, ?, ?)";
        
        // Si tienes campo empl_activo en empleados usa este UPDATE;
        // de lo contrario puedes usar DELETE FROM empleados WHERE empl_ID = ?
        
        String sqlDesactivar = "DELETE FROM empleados WHERE empl_ID = ?";

        Connection con = null;
        try {
            con = DatabaseConnection.getConnection();
            con.setAutoCommit(false); // Inicio de transacción

            // Insertar en histórico
            try (PreparedStatement ps = con.prepareStatement(sqlHistorico)) {
                ps.setInt(1, Integer.parseInt(params[0].trim()));
                ps.setDate(2, Date.valueOf(params[1].trim()));
                ps.setInt(3, Integer.parseInt(params[2].trim()));
                ps.setInt(4, Integer.parseInt(params[3].trim()));
                ps.executeUpdate();
            }

            // Marcar como inactivo
            try (PreparedStatement ps = con.prepareStatement(sqlDesactivar)) {
                ps.setInt(1, Integer.parseInt(params[0].trim()));
                ps.executeUpdate();
            }

            con.commit(); // Confirmar transacción
            return "OK|Empleado ID " + params[0] + " retirado y registrado en histórico.";

        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ex) { /* ignorar */ }
            }
            return "ERROR|Transacción revertida: " + e.getMessage();
        } finally {
            if (con != null) {
                try { con.close(); } catch (SQLException ex) { /* ignorar */ }
            }
        }
    }
}
