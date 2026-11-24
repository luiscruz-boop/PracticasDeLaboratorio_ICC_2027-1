/**
 * Modela una Guia de Envio postal relacionando a una Persona remitente,
 * una Persona destinatario y un objeto Paquete.
 *
 * Cada guia recibe automaticamente un folio unico al momento de crearse
 * (compuesto por caracteres aleatorios y un numero consecutivo global).
 *
 * @author Cruz Hernandez Luis Angel / 121003056
 * @version 2.0
 */
public class Envio {

    // 1. ATRIBUTOS

    /** Cargo adicional fijo en pesos para envios foraneos (entre distintas ubicaciones). */
    public static final double CARGO_FORANEO = 80.0;

    /**
     * Atributo (static): cuenta cuantas guias se han emitido en total.
     * Es uno solo para toda la clase, no uno por cada objeto Envio.
     */
    private static int totalGuias = 0;

    /** Folio unico de esta guia, con formato "GUIA-XXX-N". */
    private String folioGuia;

    /** Persona que envia el paquete (objeto agregado). */
    private Persona remitente;

    /** Persona que recibe el paquete (objeto agregado). */
    private Persona destinatario;

    /** Paquete amparado por esta guia (objeto agregado). */
    private Paquete paquete;


    // 2. CONSTRUCTORES

    /**
     * Constructor principal para emitir una nueva guia de envio.
     * Genera automaticamente el folioGuia (2 o 3 letras/digitos aleatorios + consecutivo).
     * Valida que ninguna referencia recibida sea invalida; si se envia a la misma
     * persona se permite (envio personal o mudanza).
     *
     * @param remitente Persona que envia el paquete.
     * @param destinatario Persona que recibe el paquete.
     * @param paquete Paquete fisico amparado por esta guia.
     */
    public Envio(Persona remitente, Persona destinatario, Paquete paquete) {
        // Si alguna persona es null, usamos una Persona por omision
        this.remitente = (remitente != null) ? remitente : new Persona();
        this.destinatario = (destinatario != null) ? destinatario : new Persona();

        // Si el paquete no es valido (null o con datos incoherentes), usamos uno por omision
        this.paquete = CotizadorEnvio.esPaqueteValido(paquete) ? paquete : new Paquete();

        this.folioGuia = generarFolio();
    }

    /**
     * Constructor para copiar una guia existente cuando el mismo remitente envia
     * un nuevo paquete al mismo destinatario.
     * Conserva las referencias a remitente y destinatario de guiaBase, asocia el
     * nuevoPaquete y genera un NUEVO folioGuia consecutivo para esta guia.
     *
     * @param guiaBase Guia original de la cual se toman remitente y destinatario.
     * @param nuevoPaquete El nuevo paquete que viajara bajo esta nueva guia.
     */
    public Envio(Envio guiaBase, Paquete nuevoPaquete) {
        if (guiaBase != null) {
            // Reutilizamos a las MISMAS personas (agregacion: las personas no se duplican)
            this.remitente = guiaBase.remitente;
            this.destinatario = guiaBase.destinatario;
        } else {
            this.remitente = new Persona();
            this.destinatario = new Persona();
        }

        this.paquete = CotizadorEnvio.esPaqueteValido(nuevoPaquete) ? nuevoPaquete : new Paquete();

        // Folio NUEVO: no se copia el de guiaBase
        this.folioGuia = generarFolio();
    }


    // 3. METODOS DE ACCESO (GETTERS) Y CONSULTA DE GUIAS EMITIDAS

    /** @return El folio unico generado para esta guia. */
    public String getFolioGuia() {
        return this.folioGuia;
    }

    /** @return La persona remitente de la guia. */
    public Persona getRemitente() {
        return this.remitente;
    }

    /** @return La persona destinataria de la guia. */
    public Persona getDestinatario() {
        return this.destinatario;
    }

    /** @return El paquete amparado por la guia. */
    public Paquete getPaquete() {
        return this.paquete;
    }

    /**
     * Consulta cuantas guias de envio se han emitido en total durante la ejecucion.
     * Es un metodo de CLASE (static): se puede llamar sin crear ningun Envio,
     * por ejemplo Envio.getTotalGuias().
     *
     * @return Numero total de guias emitidas (0 si aun no se crea ninguna).
     */
    public static int getTotalGuias() {
        return totalGuias;
    }

    /**
     * Metodo auxiliar que incrementa el contador global y arma el folio
     * con el formato "GUIA-XXX-N": tres caracteres al azar (letras mayusculas
     * o digitos) y el numero consecutivo de guia.
     *
     * @return El folio nuevo para la guia que se esta creando.
     */
    private static String generarFolio() {
        totalGuias++; // Primero contamos la guia nueva: la primera sera la numero 1

        String caracteres = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"; // 36 caracteres posibles
        String azar = "";

        for (int i = 0; i < 3; i++) {
            // Math.random() da un decimal entre 0.0 y 0.999...; al multiplicarlo por 36
            // y convertirlo a int obtenemos una posicion entre 0 y 35
            int posicion = (int) (Math.random() * caracteres.length());
            azar = azar + caracteres.charAt(posicion);
        }

        return "GUIA-" + azar + "-" + totalGuias;
    }


    // 4. METODOS DE OPERACION SOBRE LOS OBJETOS AGREGADOS

    /**
     * Determina si el envio es foraneo verificando si el remitente y el destinatario
     * se encuentran en distinta ubicacion.
     *
     * @return true si viaja entre distintas ubicaciones; false si es un envio local.
     */
    public boolean esEnvioForaneo() {
        // Le preguntamos a la Persona (ella sabe comparar su ubicacion)
        return !this.remitente.mismaUbicacionQue(this.destinatario);
    }

    /**
     * Determina si el remitente y el destinatario representan a la misma persona
     * (por ejemplo, un envio personal o mudanza).
     *
     * @return true si remitente y destinatario son la misma persona; false en caso contrario.
     */
    public boolean esAutoEnvio() {
        return this.remitente.esLaMismaPersona(this.destinatario);
    }

    /**
     * Calcula el costo total del envio:
     * Obtiene la tarifa base del paquete y, si es un envio foraneo,
     * suma el cargo adicional correspondiente.
     *
     * @return El costo total de la guia en pesos (MXN), o -1.0 si el paquete es invalido.
     */
    public double calcularCostoTotal() {
        double tarifa = CotizadorEnvio.cotizarEnvio(this.paquete);

        if (tarifa < 0.0) {
            return -1.0; // El cotizador avisa que el paquete no es valido
        }

        if (esEnvioForaneo()) {
            tarifa = tarifa + CARGO_FORANEO;
        }
        return tarifa;
    }

    /**
     * Redirige el envio a un nuevo destinatario antes de su despacho.
     * Verifica unicamente que nuevoDestinatario no sea null.
     *
     * @param nuevoDestinatario Nueva persona destinataria.
     * @return true si el cambio fue valido y aplicado; false si nuevoDestinatario es null.
     */
    public boolean cambiarDestinatario(Persona nuevoDestinatario) {
        if (nuevoDestinatario == null) {
            return false;
        }
        this.destinatario = nuevoDestinatario;
        return true;
    }

    /**
     * Genera y devuelve una NUEVA guia de envio para devolver la mercancia al origen:
     * 1. Invierte los roles entre remitente y destinatario.
     * 2. Crea una copia independiente del paquete en memoria y actualiza su codigo
     *    de rastreo anteponiendo el prefijo "RET-".
     * 3. La nueva guia recibe automaticamente su propio folioGuia consecutivo.
     *
     * @return Nuevo objeto Envio configurado para el retorno al remitente original.
     */
    public Envio generarGuiaRetorno() {
        // Copia independiente del paquete (constructor por copia de la Parte 1)
        Paquete copia = new Paquete(this.paquete);
        copia.setCodigoRastreo("RET-" + this.paquete.getCodigoRastreo());

        // Roles invertidos: el destinatario ahora es quien envia
        return new Envio(this.destinatario, this.remitente, copia);
    }

    /**
     * Emite el comprobante textual de la guia de envio delegando en toString()
     * de remitente, destinatario y paquete, e indicando el folio, tipo de ruta
     * (LOCAL o FORANEO) y el costo total.
     *
     * @return Cadena con el formato completo de la guia de envio.
     */
    @Override
    public String toString() {
        String ruta = esEnvioForaneo() ? "FORANEO" : "LOCAL";
        String personal = esAutoEnvio() ? "SI" : "NO";

        return "=== GUIA DE ENVIO " + this.folioGuia + " ===\n"
             + "  Remitente    : " + this.remitente.toString() + "\n"
             + "  Destinatario : " + this.destinatario.toString() + "\n"
             + "  " + this.paquete.toString() + "\n"
             + "  Ruta: " + ruta + " | Envio personal: " + personal + "\n"
             + "  Costo total: $" + String.format("%.2f", calcularCostoTotal()) + "\n"
             + "==============================";
    }
}
