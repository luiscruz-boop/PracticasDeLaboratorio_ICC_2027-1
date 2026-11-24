/**
 * Representa a una persona registrada en el sistema postal, la cual puede actuar
 * como remitente o como destinatario dentro de una guia de envio.
 *
 * @author Cruz Hernandez Luis Angel / 121003056
 * @version 2.0
 */
public class Persona {


    // ATRIBUTOS

    /** Identificador corto y ficticio de la persona (ej. "PER-01"). */
    private String id;

    /** Nombre completo de la persona. */
    private String nombre;

    /** Ubicacion de la persona: ciudad o codigo postal (ej. "Ciudad de Mexico"). */
    private String ubicacion;


    // CONSTRUCTORES

    /**
     * Constructor por omision. Crea una persona con datos genericos validos.
     */
    public Persona() {
        this.id = "PER-000";
        this.nombre = "Sin nombre";
        this.ubicacion = "Sin ubicacion";
    }

    /**
     * Constructor con parametros. Si algun texto es null o vacio,
     * se usa un valor generico en su lugar.
     *
     * @param id Identificador corto ficticio.
     * @param nombre Nombre completo.
     * @param ubicacion Ciudad o codigo postal.
     */
    public Persona(String id, String nombre, String ubicacion) {
        this.id = (id != null && !id.trim().equals("")) ? id.trim() : "PER-000";
        this.nombre = (nombre != null && !nombre.trim().equals("")) ? nombre.trim() : "Sin nombre";
        this.ubicacion = (ubicacion != null && !ubicacion.trim().equals("")) ? ubicacion.trim() : "Sin ubicacion";
    }


    // GETTERS, SETTERS Y COLABORACION

    /** @return El identificador de la persona. */
    public String getId() {
        return this.id;
    }

    /** @param id Nuevo identificador (se ignora si es null o vacio). */
    public void setId(String id) {
        if (id != null && !id.trim().equals("")) {
            this.id = id.trim();
        }
    }

    /** @return El nombre completo de la persona. */
    public String getNombre() {
        return this.nombre;
    }

    /** @param nombre Nuevo nombre (se ignora si es null o vacio). */
    public void setNombre(String nombre) {
        if (nombre != null && !nombre.trim().equals("")) {
            this.nombre = nombre.trim();
        }
    }

    /** @return La ubicacion (ciudad o codigo postal) de la persona. */
    public String getUbicacion() {
        return this.ubicacion;
    }

    /** @param ubicacion Nueva ubicacion (se ignora si es null o vacia). */
    public void setUbicacion(String ubicacion) {
        if (ubicacion != null && !ubicacion.trim().equals("")) {
            this.ubicacion = ubicacion.trim();
        }
    }

    /**
     * Determina si esta persona se encuentra en la misma ubicacion (ciudad o codigo postal)
     * que otra persona recibida como parametro, para saber si un envio entre ambas
     * es local o foraneo.
     *
     * @param otra La otra persona con quien comparar la ubicacion.
     * @return true si otra no es null y ambas comparten la misma ubicacion; false en caso contrario.
     */
    public boolean mismaUbicacionQue(Persona otra) {
        if (otra == null) {
            return false;
        }
        // equalsIgnoreCase compara los textos sin distinguir mayusculas de minusculas
        return this.ubicacion.equalsIgnoreCase(otra.ubicacion);
    }


    /**
     * Determina si este objeto Persona y el recibido como parametro representan
     * a la misma persona comparando su identificador unico.
     *
     * @param otra La otra persona a comparar.
     * @return true si otra no es null y ambas tienen el mismo identificador; false en caso contrario.
     */
    public boolean esLaMismaPersona(Persona otra) {
        if (otra == null) {
            return false;
        }
        return this.id.equals(otra.id);
    }


    // REPRESENTACION TEXTUAL

    /**
     * Devuelve una representacion legible de la persona con sus datos principales.
     *
     * @return Cadena con el identificador, nombre y ubicacion de la persona.
     */
    @Override
    public String toString() {
        return "Persona[ID: " + this.id + " | Nombre: " + this.nombre
             + " | Ubicacion: " + this.ubicacion + "]";
    }
}
