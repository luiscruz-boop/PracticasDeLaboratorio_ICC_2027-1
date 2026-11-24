/**
 * Programa de pruebas y simulacion para las Guias de Envios
 * Ejecuta pruebas automatizadas.
 *
 * @author Cruz Hernandez Luis Angel / 121003056
 * @version 2.0
 */
public class PruebaEnvio {

    /*
    * - Incluye las secciones guiadas para que agregues las pruebas de tu diseno
    *   de Persona (Parte 2), Envio y generacion de folios consecutivos (Parte 3),
    *   asi como la simulacion integral de envios, clones y devolucion (Parte 4).
    */

    private static int pruebasExitosas = 0;
    private static int totalPruebas = 0;

    /**
     * Metodo principal de verificacion y simulacion no interactiva.
     *
     * @param args Argumentos de linea de comandos (no utilizados).
     */
    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("  ICC 2027-1 | PRACTICA 9: AGREGACION, CLONACION Y GUIAS DE ENVIO");
        System.out.println("================================================================================\n");

        // ---------------------------------------------------------------------
        // PARTE 1: PAQUETES ESTANDARIZADOS (CONSTRUCTOR POR COPIA Y TOSTRING)
        // ---------------------------------------------------------------------
        System.out.println(">>> PARTE 1: REPRESENTACION TEXTUAL Y CLONACION DE PAQUETE");
        Paquete kitBase = new Paquete("KIT-101", 4.0, 20.0, 20.0, 20.0, 500.0, false);
        Paquete otroPaquete = new Paquete("PKG-202", 12.0, 40.0, 30.0, 30.0, 1500.0, false);

        String txtKit = kitBase.toString();
        verificar("Paquete.toString() incluye el codigo de rastreo",
                  txtKit != null && txtKit.contains("KIT-101") && !txtKit.contains("Paquete@"));

        Paquete kitClon = new Paquete(kitBase);
        double pesoOriginal = kitBase.getPeso();
        kitBase.setPeso(99.0);
        verificar("Constructor por copia de Paquete crea instancia independiente en memoria",
                  kitClon != kitBase && Math.abs(kitClon.getPeso() - pesoOriginal) < 1e-6);
        kitBase.setPeso(pesoOriginal);

        kitClon.setCodigoRastreo("KIT-102"); // Nuevo codigo para envio en serie
        verificar("Modificar el codigo del paquete clonado no altera el paquete plantilla original",
                  "KIT-101".equals(kitBase.getCodigoRastreo()) && "KIT-102".equals(kitClon.getCodigoRastreo()));

        Paquete clonNulo = new Paquete(null);
        verificar("Constructor por copia con null asigna valores predeterminados validos",
                  clonNulo.getCodigoRastreo() != null && clonNulo.getPeso() > 0.0);
        System.out.println();

        // ---------------------------------------------------------------------
        // PARTE 2: PRUEBAS DE TU DISENO DE LA CLASE PERSONA
        // ---------------------------------------------------------------------
        System.out.println(">>> PARTE 2: VERIFICACION DE LA CLASE PERSONA");

        // X y Y viven en la misma ciudad (Y escrita en minusculas a proposito);
        // Z vive en otra ciudad; copiaX tiene el mismo ID que X
        Persona personaX = new Persona("PER-01", "Ana Lopez Ruiz", "Ciudad de Mexico");
        Persona personaY = new Persona("PER-02", "Luis Perez Gomez", "ciudad de mexico");
        Persona personaZ = new Persona("PER-03", "Marta Diaz Soto", "Guadalajara");
        Persona copiaX = new Persona("PER-01", "Ana L. Ruiz", "Puebla");

        verificar("mismaUbicacionQue: X y Y estan en la misma ciudad (sin distinguir mayusculas)",
                  personaX.mismaUbicacionQue(personaY));
        verificar("mismaUbicacionQue: X y Z estan en distinta ciudad",
                  !personaX.mismaUbicacionQue(personaZ));
        verificar("mismaUbicacionQue: con null devuelve false",
                  !personaX.mismaUbicacionQue(null));

        verificar("esLaMismaPersona: X y copiaX comparten el mismo ID",
                  personaX.esLaMismaPersona(copiaX));
        verificar("esLaMismaPersona: X y Y tienen distinto ID",
                  !personaX.esLaMismaPersona(personaY));
        verificar("esLaMismaPersona: con null devuelve false",
                  !personaX.esLaMismaPersona(null));

        String txtPersona = personaX.toString();
        verificar("Persona.toString() muestra ID, nombre y ubicacion",
                  txtPersona.contains("PER-01") && txtPersona.contains("Ana Lopez Ruiz")
                  && txtPersona.contains("Ciudad de Mexico") && !txtPersona.contains("Persona@"));

        Persona personaVacia = new Persona(null, "", null);
        verificar("Constructor con parametros invalidos asigna valores por omision",
                  personaVacia.getId().equals("PER-000") && !personaVacia.getNombre().equals(""));

        personaVacia.setNombre("");
        verificar("setNombre ignora cadenas vacias", !personaVacia.getNombre().equals(""));
        System.out.println();

        // ---------------------------------------------------------------------
        // PARTE 3: PRUEBAS DE AGREGACION, FOLIOS CONSECUTIVOS Y OPERACIONES EN ENVIO
        // ---------------------------------------------------------------------
        System.out.println(">>> PARTE 3: VERIFICACION DE ENVIO Y FOLIOS AUTOMATICOS");

        verificar("Antes de crear guias, el total emitido es 0", Envio.getTotalGuias() == 0);

        Envio guiaLocal = new Envio(personaX, personaY, kitBase);
        Envio guiaForanea = new Envio(personaX, personaZ, kitClon);

        verificar("Ambas guias tienen folio no nulo",
                  guiaLocal.getFolioGuia() != null && guiaForanea.getFolioGuia() != null);
        verificar("Los folios son distintos entre si",
                  !guiaLocal.getFolioGuia().equals(guiaForanea.getFolioGuia()));
        verificar("El folio tiene el formato GUIA-XXX-N",
                  guiaLocal.getFolioGuia().startsWith("GUIA-") && guiaLocal.getFolioGuia().length() == 10);
        verificar("La primera guia termina en el consecutivo 1",
                  guiaLocal.getFolioGuia().endsWith("-1"));
        verificar("La segunda guia termina en el consecutivo 2",
                  guiaForanea.getFolioGuia().endsWith("-2"));
        verificar("El total de guias emitidas es 2", Envio.getTotalGuias() == 2);

        verificar("esEnvioForaneo: X -> Y (misma ciudad) es local", !guiaLocal.esEnvioForaneo());
        verificar("esEnvioForaneo: X -> Z (distinta ciudad) es foraneo", guiaForanea.esEnvioForaneo());
        verificar("esAutoEnvio: X -> Y no es envio personal", !guiaLocal.esAutoEnvio());

        // kitBase y kitClon pesan 4 kg (cobrable 4 kg): tarifa base de 120.00
        verificar("calcularCostoTotal de guia local = 120.00 (sin cargo foraneo)",
                  Math.abs(guiaLocal.calcularCostoTotal() - 120.0) < 1e-6);
        verificar("calcularCostoTotal de guia foranea = 200.00 (120 + 80 de cargo foraneo)",
                  Math.abs(guiaForanea.calcularCostoTotal() - 200.0) < 1e-6);

        verificar("cambiarDestinatario rechaza null y conserva al destinatario anterior",
                  !guiaLocal.cambiarDestinatario(null) && guiaLocal.getDestinatario() == personaY);
        verificar("cambiarDestinatario acepta a otra persona",
                  guiaLocal.cambiarDestinatario(personaZ) && guiaLocal.getDestinatario() == personaZ);
        verificar("cambiarDestinatario acepta a la misma persona (envio personal)",
                  guiaLocal.cambiarDestinatario(personaX) && guiaLocal.esAutoEnvio());
        guiaLocal.cambiarDestinatario(personaY); // Restauramos el destinatario original
        System.out.println();

        // ---------------------------------------------------------------------
        // PARTE 4: SIMULACION INTEGRAL (CLONACION DE GUIA Y DEVOLUCION / RETORNO)
        // ---------------------------------------------------------------------
        System.out.println(">>> PARTE 4: SIMULACION DE ENVIOS, CLONACION DE GUIA Y RETORNO");

        // a) X envia el kit promocional a Y
        System.out.println("\n[a] Persona X envia 'kitBase' a Persona Y:");
        Envio guia1 = new Envio(personaX, personaY, kitBase);
        System.out.println(guia1);

        // b) X envia un segundo paquete a Y clonando la guia anterior
        System.out.println("\n[b] Persona X envia 'otroPaquete' a Y clonando la guia anterior:");
        Envio guia2 = new Envio(guia1, otroPaquete);
        System.out.println(guia2);
        verificar("Guia clonada conserva al mismo remitente",
                  guia2.getRemitente() == guia1.getRemitente());
        verificar("Guia clonada conserva al mismo destinatario",
                  guia2.getDestinatario() == guia1.getDestinatario());
        verificar("Guia clonada asocia el nuevo paquete (no el anterior)",
                  guia2.getPaquete() == otroPaquete && guia2.getPaquete() != guia1.getPaquete());
        verificar("Guia clonada tiene un folio distinto y consecutivo (4)",
                  !guia2.getFolioGuia().equals(guia1.getFolioGuia()) && guia2.getFolioGuia().endsWith("-4"));
        // otroPaquete: peso cobrable 12 kg -> 120 + (12 - 5) * 18 = 246.00
        verificar("Costo de la guia clonada = 246.00 (local, 12 kg cobrables)",
                  Math.abs(guia2.calcularCostoTotal() - 246.0) < 1e-6);

        // c) X clona el kit promocional y lo envia a Z (otra ciudad)
        System.out.println("\n[c] Persona X clona el kit promocional y lo envia a Persona Z:");
        Paquete kitParaZ = new Paquete(kitBase);
        kitParaZ.setCodigoRastreo("KIT-103");
        Envio guia3 = new Envio(personaX, personaZ, kitParaZ);
        System.out.println(guia3);
        verificar("El kit clonado para Z es una copia independiente con su propio codigo",
                  kitParaZ != kitBase && "KIT-103".equals(kitParaZ.getCodigoRastreo())
                  && "KIT-101".equals(kitBase.getCodigoRastreo()));
        verificar("La guia hacia Z es foranea y su folio es el consecutivo 5",
                  guia3.esEnvioForaneo() && guia3.getFolioGuia().endsWith("-5"));

        // d) Y solicita devolver el primer paquete a X
        System.out.println("\n[d] Persona Y solicita la devolucion del primer paquete:");
        Envio guiaRetorno = guia1.generarGuiaRetorno();
        System.out.println(guiaRetorno);
        verificar("Guia de retorno: el remitente ahora es Y",
                  guiaRetorno.getRemitente() == personaY);
        verificar("Guia de retorno: el destinatario ahora es X",
                  guiaRetorno.getDestinatario() == personaX);
        verificar("Guia de retorno: el paquete es una copia independiente (no es el mismo objeto)",
                  guiaRetorno.getPaquete() != kitBase);
        verificar("Guia de retorno: el codigo del paquete tiene el prefijo RET-",
                  "RET-KIT-101".equals(guiaRetorno.getPaquete().getCodigoRastreo()));
        verificar("Guia de retorno: el paquete original conserva su codigo",
                  "KIT-101".equals(kitBase.getCodigoRastreo()));
        verificar("Guia de retorno: tiene un nuevo folio consecutivo (6)",
                  guiaRetorno.getFolioGuia().endsWith("-6"));

        System.out.println("\nTotal acumulado de guias emitidas en el sistema: " + Envio.getTotalGuias());
        verificar("El total de guias emitidas al final de la simulacion es 6", Envio.getTotalGuias() == 6);

        System.out.println("\n================================================================================");
        System.out.println("  RESUMEN DE PRUEBAS: " + pruebasExitosas + " / " + totalPruebas + " pruebas superadas con exito");
        System.out.println("================================================================================");
    }

    /**
     * Evalua una condicion booleana e imprime [OK] o [FALLO].
     *
     * @param nombrePrueba Descripcion breve del caso evaluado.
     * @param condicion Resultado booleano esperado (true si paso).
     */
    private static void verificar(String nombrePrueba, boolean condicion) {
        totalPruebas++;
        if (condicion) {
            pruebasExitosas++;
            System.out.println("  [OK]    " + nombrePrueba);
        } else {
            System.out.println("  [FALLO] " + nombrePrueba);
        }
    }
}
