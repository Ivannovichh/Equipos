package ClasesPrincipales;

import ClasesPrincipales.CreacionEInsercion;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import Objetos.Jugador;
import Conexion.ConexionMySQL;

import static ClasesPrincipales.CreacionEInsercion.insertarDatos;

public class LecturaXML {

    // Conexión a la base de datos
    public static ConexionMySQL conexion = new ConexionMySQL("root", " ", "equipos");

    public static void main(String[] args) throws Exception {
        // Ruta del directorio que contiene los archivos XML
        String directorioRuta = "src/Equipos-1"; // Cambia esta ruta por la de tu directorio

        // Creamos el objeto File para representar el directorio
        File directorio = new File(directorioRuta);

        // Verificamos si la ruta existe y es un directorio
        if (directorio.exists() && directorio.isDirectory()) {

            // Filtro para leer solo los archivos .xml
            File[] archivosXML = directorio.listFiles((dir, name) -> name.toLowerCase().endsWith(".xml"));

            // Verificamos si encontramos archivos XML
            if (archivosXML != null && archivosXML.length > 0) {
                try {
                    // Conectamos con la base de datos antes de realizar las operaciones
                    conexion.conectar();

                    // Recorremos los archivos y obtenemos el nombre de cada uno
                    for (File archivo : archivosXML) {
                        String nombreArchivo = archivo.getName(); // Obtiene el nombre del archivo con extensión
                        String nombreTabla = nombreArchivo.replace(".xml", ""); // Nombre de la tabla (sin la extensión .xml)
                        System.out.println("Archivo XML encontrado: " + nombreArchivo);
                        System.out.println("Nombre de la tabla en la base de datos: " + nombreTabla);

                        // Leer los jugadores del archivo XML usando SAX
                        List<Jugador> jugadores = leerXML(archivo);

                        // Crear la tabla en la base de datos



                        CreacionEInsercion.crearTabla(nombreTabla);

                        // Insertar los jugadores en la tabla correspondiente
                        insertarDatos(nombreTabla, jugadores);
                    }

                } catch (SQLException e) {
                    System.out.println("Error al conectar con la base de datos: " + e.getMessage());
                } finally {
                    // Desconectamos de la base de datos
                    try {
                        conexion.desconectar();
                    } catch (SQLException e) {
                        System.out.println("Error al desconectar de la base de datos: " + e.getMessage());
                    }
                }
            } else {
                System.out.println("No se encontraron archivos XML en el directorio.");
            }
        } else {
            System.out.println("La ruta proporcionada no es un directorio válido.");
        }
    }

    // Método para leer los datos de un archivo XML y extraer los jugadores usando SAX
    public static List<Jugador> leerXML(File archivoXML) throws Exception {

        // Crear una lista para almacenar los jugadores
        List<Jugador> jugadores = new ArrayList<>();

        // Crear un SAXParserFactory y un SAXParser
        SAXParserFactory factory = SAXParserFactory.newInstance();
        SAXParser parser = factory.newSAXParser();

        // Crear un manejador de eventos para SAX
        DefaultHandler handler = new DefaultHandler() {
            private Jugador jugador;
            private String currentElement;

            // Cuando encontramos el inicio de una etiqueta
            @Override
            public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
                // Asignamos el nombre del elemento actual
                currentElement = qName.toLowerCase();

                if (currentElement.equals("jugador")) {
                    jugador = new Jugador("", 0, "", "");
                }
            }

            // Cuando encontramos el final de una etiqueta
            @Override
            public void endElement(String uri, String localName, String qName) throws SAXException {
                if (qName.equalsIgnoreCase("nombre")) {

                    jugador.setNombre(currentElement);

                } else if (qName.equalsIgnoreCase("dorsal")) {

                    jugador.setDorsal(Integer.parseInt(currentElement));

                } else if (qName.equalsIgnoreCase("demarcacion")) {

                    jugador.setDemarcacion(currentElement);

                } else if (qName.equalsIgnoreCase("nacimiento")) {

                    jugador.setNacimiento(currentElement);

                } else if (qName.equalsIgnoreCase("jugador")) {
                    jugadores.add(jugador); // Añadir el jugador a la lista
                }
            }

            // Cuando encontramos el contenido de una etiqueta
            @Override
            public void characters(char[] ch, int start, int length) throws SAXException {
                // Convertimos el contenido de la etiqueta a una cadena y lo asignamos a currentElement
                currentElement = new String(ch, start, length);
            }
        };

        // Procesar el archivo XML
        parser.parse(archivoXML, handler);

        return jugadores;
    }

    public static void obtenerJugadores(String nombreTabla) throws SQLException {
        String consulta = "SELECT * FROM " + nombreTabla;
        ResultSet resultSet = null;
        boolean hayJugadores = false; // Para saber si la consulta devolvió algo

        try {
            conexion.conectar();
            resultSet = conexion.ejecutarSelect(consulta);

            System.out.println("--- Jugadores del " + nombreTabla + " ---");

            // Iteramos sobre los resultados y los IMPRIMIMOS directamente
            while (resultSet.next()) {
                hayJugadores = true; // Marcamos que hemos encontrado al menos uno
                String nombre = resultSet.getString("nombre");
                int dorsal = resultSet.getInt("dorsal");
                String demarcacion = resultSet.getString("demarcacion");
                String nacimiento = resultSet.getString("nacimiento");

                // Imprimimos en la consola en lugar de crear un objeto
                System.out.println("  - Nombre: " + nombre);
                System.out.println("    Dorsal: " + dorsal);
                System.out.println("    Posición: " + demarcacion);
                System.out.println("    Nacimiento: " + nacimiento);
                System.out.println("  ----------");
            }

            if (!hayJugadores) {
                System.out.println("No se encontraron jugadores para el equipo '" + nombreTabla + "'.");
            }

        } catch (SQLException e) {
            System.out.println("Error al leer los jugadores: " + e.getMessage());
            throw e; // Relanzamos la excepción para que Main la pueda (o deba) capturar
        } finally {
            // Asegurarse de cerrar los recursos en el orden correcto
            if (resultSet != null) {
                try {
                    resultSet.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            // Desconectar la conexión DESPUÉS de cerrar el ResultSet
            try {
                conexion.desconectar();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}

