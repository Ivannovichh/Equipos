package ClasesPrincipales;

import Objetos.Jugador;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import static ClasesPrincipales.CreacionEInsercion.insertarTodosLosJugadores;

public class Main {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        int opcion;
        boolean continuar = true;

        while (continuar) {
            System.out.println("Menú:");
            System.out.println("1. Recorrer directorio para crear tablas");
            System.out.println("2. Rellenar jugadores por equipos");
            System.out.println("3. Rellenar todos los jugadores automaticamente");
            System.out.println("4. Mostrar equipo");
            System.out.println("5. Eliminar todas las tablas");
            System.out.println("6. Salir");
            System.out.print("Seleccione una opción: ");
            opcion = scanner.nextInt();
            scanner.nextLine();  // Consumir el salto de línea

            switch (opcion) {
                case 1:

                    // Recorrer directorio y crear tablas
                    String directorioRuta = "src/Equipos-1";
                    File directorio = new File(directorioRuta);

                    if (directorio.exists() && directorio.isDirectory()) {
                        File[] archivosXML = directorio.listFiles((dir, name) ->
                                name.toLowerCase().endsWith(".xml"));

                        if (archivosXML != null && archivosXML.length > 0) {
                            for (File archivo : archivosXML) {

                                String nombreArchivo = archivo.getName();
                                String nombreTabla = nombreArchivo.replace(".xml", "");
                                System.out.println("Se ha creado la tabla: " + nombreTabla);
                                CreacionEInsercion.crearTabla(nombreTabla);

                            }
                        } else {
                            System.out.println("No se encontraron archivos XML.");
                        }
                    } else {
                        System.out.println("El directorio no existe o no es válido.");
                    }
                    break;

                case 2:

                    // Rellenar datos en tablas
                    System.out.print("Ingrese el nombre del equipo (archivo XML): ");
                    String nombreEquipo = scanner.nextLine();
                    File archivoXML = new File("src/Equipos-1/" + nombreEquipo + ".xml");

                    if (archivoXML.exists()) {
                        List<Jugador> jugadores = LecturaXML.leerXML(archivoXML);  // Leer jugadores
                        CreacionEInsercion.insertarDatos(nombreEquipo, jugadores);  // Insertar en la base de dato
                    } else {
                        System.out.println("El archivo XML no existe.");
                    }
                    break;

                case 3:
                    // Insertar todos los jugadores automáticamente
                    System.out.println("Insertando todos los jugadores automáticamente...");
                    insertarTodosLosJugadores();  // Método para insertar jugadores automáticamente
                    break;

                case 4:
                    // Mostrar equipo (datos de la tabla)
                    System.out.print("Ingrese el nombre del equipo (tabla): ");
                    String equipoMostrar = scanner.nextLine();

                    try {
                        LecturaXML.obtenerJugadores(equipoMostrar);

                    } catch (SQLException e) {
                        // Capturamos el error si la tabla no existe o hay un problema de SQL
                        System.out.println("Error al mostrar el equipo: " + e.getMessage());
                    }
                    break;

                case 5:
                    // Eliminar todas las tablas
                    System.out.println("¿Está seguro de que desea eliminar todas las tablas? (Sí/No)");
                    String confirmacion = scanner.nextLine();
                    if (confirmacion.equalsIgnoreCase("Si") || confirmacion.equalsIgnoreCase("Sí")) {
                        try {
                            CreacionEInsercion.eliminarTodasLasTablas();  // Eliminar las tablas
                            System.out.println("Todas las tablas han sido eliminadas.");
                        } catch (SQLException e) {
                            System.out.println("Error al eliminar las tablas: " + e.getMessage());
                        }
                    }
                    break;

                case 6:
                    // Salir
                    continuar = false;
                    break;

                default:
                    System.out.println("Opción no válida.");
            }
        }

        scanner.close();
    }
}

