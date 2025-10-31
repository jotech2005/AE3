package AE3;

import java.io.File;
import java.nio.file.*;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.*;

public class AE3 {
    private static final String F_ALUMNOS = "alumnos.xml";
    private static final String F_ASIGS   = "asignaturas.xml";
    private static final String F_AUS     = "ausencias.xml";

    private static final String R_ALUMNOS = "alumnos";
    private static final String R_ASIGS   = "asignaturas";
    private static final String R_AUS     = "ausencias";

    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            ensureXml(F_ALUMNOS, R_ALUMNOS);
            ensureXml(F_ASIGS,   R_ASIGS);
            ensureXml(F_AUS,     R_AUS);
        } catch (Exception e) {
            System.out.println("No se pudieron hacer ficheros: " + e.getMessage());
            return;
        }

        while (true) {
            System.out.println("\nControl asuencias");
            System.out.println("1 CRUD Alumnos");
            System.out.println("2 CRUD Asignaturas");
            System.out.println("3 CRUD Ausencias");
            System.out.println("4 Correo ausencia");
            System.out.println("0 Salir");
            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1": menuAlumnos(); break;
                    case "2": menuAsigs(); break;
                    case "3": menuAus(); break;
                    case "4": generarCorreoAusencia(); break;
                    case "0": System.out.println("Adiós"); return;
                    default: System.out.println("Opción no válida");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    private static void menuAlumnos() throws Exception {
        while (true) {
            System.out.println("\nAlumnos");
            System.out.println("1 Crear");
            System.out.println("2 Listar");
            System.out.println("3 Actualizar por id");
            System.out.println("4 Eliminar por id");
            System.out.println("0 Volver");
            
            String op = sc.nextLine().trim();
            if (op.equals("0")) return;
            switch (op) {
                case "1": crearAlumno(); break;
                case "2": listar(F_ALUMNOS, "alumno"); break;
                case "3": actualizarAlumno(); break;
                case "4": eliminarPorId(F_ALUMNOS, R_ALUMNOS, "alumno"); break;
                default: System.out.println("Opción no válida");
            }
        }
    }

    private static void menuAsigs() throws Exception {
        while (true) {
            System.out.println("\nAsignaturas");
            System.out.println("1 Crear");
            System.out.println("2 Listar");
            System.out.println("3 Actualizar por id");
            System.out.println("4 Eliminar por id");
            System.out.println("0 Volver");
            
            String op = sc.nextLine().trim();
            if (op.equals("0")) return;
            switch (op) {
                case "1": crearAsig(); break;
                case "2": listar(F_ASIGS, "asignatura"); break;
                case "3": actualizarAsig(); break;
                case "4": eliminarPorId(F_ASIGS, R_ASIGS, "asignatura"); break;
                default: System.out.println("Opción no válida");
            }
        }
    }

    private static void menuAus() throws Exception {
        while (true) {
            System.out.println("\nAusencias");
            System.out.println("1 Crear");
            System.out.println("2 Listar");
            System.out.println("3 Actualizar por id");
            System.out.println("4 Eliminar por id");
            System.out.println("0 Volver");
            
            String op = sc.nextLine().trim();
            if (op.equals("0")) return;
            switch (op) {
                case "1": crearAusencia(); break;
                case "2": listar(F_AUS, "ausencia"); break;
                case "3": actualizarAusencia(); break;
                case "4": eliminarPorId(F_AUS, R_AUS, "ausencia"); break;
                default: System.out.println("Opción no válida");
            }
        }
    }


    private static void crearAlumno() throws Exception {
        System.out.print("Nombre completo: "); String nombre = sc.nextLine();
        System.out.print("Curso: "); String curso = sc.nextLine();
        System.out.print("DNI: "); String dni = sc.nextLine();
        System.out.print("Fecha nacimiento (YYYY-MM-DD): "); String fn = sc.nextLine();
        System.out.print("Correo padres (uno): "); String correo = sc.nextLine();
        System.out.print("Nombre madre: "); String nMadre = sc.nextLine();
        System.out.print("Nombre padre: "); String nPadre = sc.nextLine();

        Document doc = load(F_ALUMNOS);
        Element root = doc.getDocumentElement();
        int id = nextId(root);
        Element a = doc.createElement("alumno");
        a.setAttribute("id", String.valueOf(id));
        addText(doc, a, "nombre", nombre);
        addText(doc, a, "curso", curso);
        addText(doc, a, "dni", dni);
        addText(doc, a, "fecha_nacimiento", fn);
        addText(doc, a, "correo_padres", correo);
        addText(doc, a, "nombre_madre", nMadre);
        addText(doc, a, "nombre_padre", nPadre);
        root.appendChild(a);
        save(doc, F_ALUMNOS);
        System.out.println("Alumno creado con id " + id);
    }

    private static void actualizarAlumno() throws Exception {
        System.out.print("Id a actualizar: "); String id = sc.nextLine();
        Document doc = load(F_ALUMNOS);
        Element el = findById(doc, "alumno", id);
        if (el == null) { System.out.println("No encontrado"); return; }
        System.out.print("Nuevo nombre (enter para mantener): "); updText(doc, el, "nombre", sc.nextLine());
        System.out.print("Nuevo curso: "); updText(doc, el, "curso", sc.nextLine());
        System.out.print("Nuevo correo padres: "); updText(doc, el, "correo_padres", sc.nextLine());
        save(doc, F_ALUMNOS);
        System.out.println("Actualizado.");
    }

    private static void crearAsig() throws Exception {
        System.out.print("Nombre asignatura: "); String nombre = sc.nextLine();
        System.out.print("Curso: "); String curso = sc.nextLine();
        System.out.print("Horas (número): "); String horas = sc.nextLine();
        System.out.print("Profe que imparte: "); String prof = sc.nextLine();

        Document doc = load(F_ASIGS);
        Element root = doc.getDocumentElement();
        int id = nextId(root);
        Element a = doc.createElement("asignatura");
        a.setAttribute("id", String.valueOf(id));
        addText(doc, a, "nombre", nombre);
        addText(doc, a, "curso", curso);
        addText(doc, a, "horas", horas);
        addText(doc, a, "prof_imparte", prof);
        root.appendChild(a);
        save(doc, F_ASIGS);
        System.out.println("Asignatura creada con id " + id);
    }

    private static void actualizarAsig() throws Exception {
        System.out.print("Id a actualizar: "); String id = sc.nextLine();
        Document doc = load(F_ASIGS);
        Element el = findById(doc, "asignatura", id);
        if (el == null) { System.out.println("No encontrado"); return; }
        System.out.print("Nuevo nombre: "); updText(doc, el, "nombre", sc.nextLine());
        System.out.print("Nuevo profe: "); updText(doc, el, "prof_imparte", sc.nextLine());
        save(doc, F_ASIGS);
        System.out.println("Actualizado.");
    }

    
    private static void crearAusencia() throws Exception {
        System.out.print("Id alumno: "); String idAlumno = sc.nextLine();
        System.out.print("Id asignatura: "); String idAsig = sc.nextLine();
        System.out.print("Curso: "); String curso = sc.nextLine();
        System.out.print("Tipo (falta, retraso, etc.): "); String tipo = sc.nextLine();
        System.out.print("Justificada? (si/no): "); String just = sc.nextLine();
        String timestamp = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

        Document doc = load(F_AUS);
        Element root = doc.getDocumentElement();
        int id = nextId(root);
        Element a = doc.createElement("ausencia");
        a.setAttribute("id", String.valueOf(id));
        addText(doc, a, "timestamp", timestamp);
        addText(doc, a, "alumno_id", idAlumno);
        addText(doc, a, "asignatura_id", idAsig);
        addText(doc, a, "curso", curso);
        addText(doc, a, "tipo", tipo);
        addText(doc, a, "justificada", just);
        root.appendChild(a);
        save(doc, F_AUS);
        System.out.println("Ausencia creada con id " + id);
    }

    private static void actualizarAusencia() throws Exception {
        System.out.print("Id a actualizar: "); String id = sc.nextLine();
        Document doc = load(F_AUS);
        Element el = findById(doc, "ausencia", id);
        if (el == null) { System.out.println("No encontrado"); return; }
        System.out.print("Nueva justificación (si/no): "); updText(doc, el, "justificada", sc.nextLine());
        System.out.print("Nuevo tipo: "); updText(doc, el, "tipo", sc.nextLine());
        save(doc, F_AUS);
        System.out.println("Actualizado.");
    }


    private static void generarCorreoAusencia() throws Exception {
        System.out.print("Id de ausencia: "); String id = sc.nextLine();
        Document docAus = load(F_AUS);
        Element aus = findById(docAus, "ausencia", id);
        if (aus == null) { System.out.println("No existe esa ausencia"); return; }

        String idAlumno = text(aus, "alumno_id");
        String idAsig   = text(aus, "asignatura_id");
        String curso    = text(aus, "curso");
        String tipo     = text(aus, "tipo");
        String just     = text(aus, "justificada");
        String ts       = text(aus, "timestamp");

        Document docAl = load(F_ALUMNOS);
        Element al = findById(docAl, "alumno", idAlumno);
        String nombreAl = al != null ? text(al, "nombre") : "(desconocido)";
        String correo   = al != null ? text(al, "correo_padres") : "(sin correo)";

        Document docAs = load(F_ASIGS);
        Element as = findById(docAs, "asignatura", idAsig);
        String nombreAs = as != null ? text(as, "nombre") : "(desconocida)";
        String prof     = as != null ? text(as, "prof_imparte") : "(desconocido)";

        System.out.println("\n================ CORREO A PADRES ================");
        System.out.println("Para: " + correo);
        System.out.println("Asunto: Aviso de ausencia – " + nombreAl);
        System.out.println("\nHola,\n\nLe informamos de la siguiente incidencia:");
        System.out.println("Alumno: " + nombreAl + " (curso " + curso + ")");
        System.out.println("Asignatura: " + nombreAs + " · Profesor/a: " + prof);
        System.out.println("Fecha/hora: " + ts);
        System.out.println("Tipo: " + tipo);
        System.out.println("Justificada: " + just);
        System.out.println("\nSi considera que existe algún error, contacte con Jefatura de Estudios.\nGracias.\n=================================================\n");
    }

    
    private static void ensureXml(String file, String rootName) throws Exception {
        if (Files.exists(Path.of(file))) return;
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();
        Element root = doc.createElement(rootName);
        doc.appendChild(root);
        save(doc, file);
    }

    private static Document load(String file) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        return db.parse(new File(file));
    }

    private static void save(Document doc, String file) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        t.transform(new DOMSource(doc), new StreamResult(new File(file)));
    }

    private static void addText(Document doc, Element parent, String tag, String value) {
        Element e = doc.createElement(tag);
        e.appendChild(doc.createTextNode(value == null ? "" : value));
        parent.appendChild(e);
    }

    private static String text(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0) return "";
        return nl.item(0).getTextContent();
    }

    private static void updText(Document doc, Element parent, String tag, String newVal) {
        if (newVal == null || newVal.isBlank()) return; 
        NodeList nl = parent.getElementsByTagName(tag);
        Element e;
        if (nl.getLength() == 0) { e = doc.createElement(tag); parent.appendChild(e); }
        else { e = (Element) nl.item(0); }
        e.setTextContent(newVal);
    }

    private static Element findById(Document doc, String tag, String id) {
        NodeList list = doc.getElementsByTagName(tag);
        for (int i = 0; i < list.getLength(); i++) {
            Element e = (Element) list.item(i);
            if (id.equals(e.getAttribute("id"))) return e;
        }
        return null;
    }

    private static int nextId(Element root) {
        int max = 0;
        NodeList children = root.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element) {
                Element e = (Element) children.item(i);
                try { max = Math.max(max, Integer.parseInt(e.getAttribute("id"))); } catch (Exception ignored) {}
            }
        }
        return max + 1;
    }

    private static void listar(String file, String tag) throws Exception {
        Document doc = load(file);
        NodeList list = doc.getElementsByTagName(tag);
        if (list.getLength() == 0) { System.out.println("(vacío)"); return; }
        for (int i = 0; i < list.getLength(); i++) {
            Element e = (Element) list.item(i);
            System.out.println("- " + tag + " id=" + e.getAttribute("id"));
            NodeList hijos = e.getChildNodes();
            for (int j = 0; j < hijos.getLength(); j++) {
                if (hijos.item(j) instanceof Element) {
                    Element h = (Element) hijos.item(j);
                    System.out.println("  " + h.getTagName() + ": " + h.getTextContent());
                }
            }
        }
    }

    private static void eliminarPorId(String file, String rootName, String tag) throws Exception {
        System.out.print("Id a eliminar: "); String id = sc.nextLine();
        Document doc = load(file);
        Element root = doc.getDocumentElement();
        Element el = findById(doc, tag, id);
        if (el == null) { System.out.println("No encontrado"); return; }
        root.removeChild(el);
        save(doc, file);
        System.out.println("Eliminado.");
    }
}
 