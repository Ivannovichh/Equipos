package ClasesPrincipales;

import Conexion.ConexionMySQL;
import Objetos.Jugador;
import Objetos.Jugador;

import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CreacionEInsercion {

    //Conexion
    public static ConexionMySQL conexion = new ConexionMySQL("root", " ", "equipos");

    // Método para insertar los datos de los jugadores en la tabla correspondiente
    public static void insertarDatos(String nombreTabla, List<Jugador> jugadores) throws SQLException {

        // Comprobamos si la lista de jugadores no está vacía
        if (jugadores != null && !jugadores.isEmpty()) {

            // Iteramos sobre cada jugador en la lista
            for (Jugador jugador : jugadores) {

                // Creamos la sentencia SQL para insertar cada jugador
                String sentencia = "INSERT INTO " + nombreTabla + " (nombre, dorsal, demarcacion, nacimiento) VALUES ('"
                        + jugador.getNombre() + "', "
                        + jugador.getDorsal() + ", '"
                        + jugador.getDemarcacion() + "', '"
                        + jugador.getNacimiento() + "')";
                try {
                    conexion.conectar();
                    // Ejecutamos la sentencia SQL para insertar el jugador
                    conexion.ejecutarInsertDeleteUpdate(sentencia);
                    System.out.println("Se ha insertado el jugador: " + jugador.toString());
                    conexion.desconectar();
                } catch (SQLException e) {

                    // Capturamos y mostramos cualquier error en la ejecución de la sentencia
                    System.out.println("Error al insertar jugador: " + jugador.getNombre() + " en la tabla " + nombreTabla);
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } else {
            System.out.println("No hay jugadores para insertar en la tabla " + nombreTabla);
        }
    }


    // Método para crear una tabla en MySQL
    public static void crearTabla(String nombreTabla) throws SQLException {
        conexion.conectar();
        String sentencia = "CREATE TABLE IF NOT EXISTS " + nombreTabla + " (" + "nombre VARCHAR(100), "
                + "dorsal INT, " + "demarcacion VARCHAR(50), " + "nacimiento VARCHAR(50)" + ")";
        conexion.crearTabla(sentencia);
        conexion.desconectar();
    }

    // Método para eliminar una tabla en MySQL
    public static void eliminarTabla(String nombreTabla) throws SQLException {
        conexion.conectar();
        String sentencia = "DROP TABLE IF EXISTS " + nombreTabla;
        conexion.eliminarTabla(sentencia);
        conexion.desconectar();
    }

    public static void eliminarTodasLasTablas() throws SQLException {
        conexion.conectar();
        // Obtener todas las tablas de la base de datos
        String consulta = "SHOW TABLES"; // SQL para obtener las tablas

        // Ejecutamos la consulta
        ResultSet resultSet = conexion.ejecutarSelect(consulta);

        // Iteramos sobre el conjunto de resultados (todas las tablas)
        while (resultSet.next()) {
            String nombreTabla = resultSet.getString(1); // El nombre de la tabla está en la primera columna

            // Crear la sentencia para eliminar la tabla
            String eliminarTablaSQL = "DROP TABLE IF EXISTS " + nombreTabla;

            // Ejecutamos la sentencia para eliminar la tabla
            conexion.ejecutarInsertDeleteUpdate(eliminarTablaSQL);
            System.out.println("Tabla eliminada: " + nombreTabla); // Confirmación de eliminación
        }

        // Cerrar el ResultSet
        resultSet.close();
        conexion.desconectar();
    }

    // Método para insertar automáticamente todos los jugadores en todas las tablas
    public static void insertarTodosLosJugadores() {
        String directorioRuta = "src/Equipos-1"; // Cambiar según tu ruta
        File directorio = new File(directorioRuta);

        if (directorio.exists() && directorio.isDirectory()) {
            // Filtro para leer solo los archivos .xml
            File[] archivosXML = directorio.listFiles((dir, name) ->
                    name.toLowerCase().endsWith(".xml"));

            // Verificamos si encontramos archivos XML
            if (archivosXML != null && archivosXML.length > 0) {
                for (File archivo : archivosXML) {
                    String nombreArchivo = archivo.getName(); // Obtiene el nombre del archivo con extensión
                    String nombreTabla = nombreArchivo.replace(".xml", ""); // Nombre de la tabla (sin la extensión .xml)
                    System.out.println("Procesando archivo: " + nombreArchivo);

                    try {
                        // Leer los jugadores del archivo XML usando SAX
                        List<Jugador> jugadores = LecturaXML.leerXML(archivo);

                        // Insertar los jugadores en la tabla correspondiente
                        CreacionEInsercion.insertarDatos(nombreTabla, jugadores);
                        System.out.println("Jugadores insertados en la tabla: " + nombreTabla);
                    } catch (Exception e) {
                        System.out.println("Error al procesar el archivo " + nombreArchivo + ": " + e.getMessage());
                    }
                }
            } else {
                System.out.println("No se encontraron archivos XML en el directorio.");
            }
        } else {
            System.out.println("La ruta proporcionada no es un directorio válido.");
        }
    }
}
