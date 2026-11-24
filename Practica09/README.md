# Práctica 9: Agregación, Clonación de Objetos y Guías de Envío
**Introducción a las Ciencias de la Computación (Semestre 2027-1)**  
**Facultad de Ciencias, UNAM**

## Descripción de la práctica y decisiones de diseño en los métodos y clases

En esta práctica se modela un sistema postal donde una **guía de envío** (`Envio`) relaciona a dos personas (`Persona`, remitente y destinatario) con un `Paquete`. La relación es de **agregación**: `Envio` *tiene* personas y un paquete, pero estos objetos existen por sí mismos y pueden compartirse entre varias guías.

### `Paquete.java`
- **Constructor por copia** `Paquete(Paquete otro)`: copia uno por uno los siete atributos, por lo que el clon es un objeto independiente. Si `otro` es `null`, usa los mismos valores que el constructor por omisión.
- **`toString()`**: muestra código de rastreo, peso real, peso volumétrico, peso cobrable, valor declarado y si es express, con dos decimales mediante `String.format("%.2f", ...)`.

### `Persona.java` (diseño propio)
- **Atributos privados:** `id` (identificador), `nombre` y `ubicacion` (ciudad o código postal). Son atributos suficientes para identificar a la persona y decidir si un envío es local o foráneo.
- **Constructores:** uno por omisión (valores genéricos) y uno con parámetros que reemplaza cadenas `null` o vacías por valores por omisión, para que ningún atributo quede inválido.
- **Getters y setters:** los setters ignoran cadenas `null` o vacías.
- **`mismaUbicacionQue(otra)`**: `false` si `otra` es `null`; si no, compara las ubicaciones con `equalsIgnoreCase`.
- **`esLaMismaPersona(otra)`**: `false` si `otra` es `null`; si no, compara los identificadores con `equals`.
- **`toString()`**: `Persona[ID: ... | Nombre: ... | Ubicacion: ...]`.

### `Envio.java`
- **Atributos de objeto:** `folioGuia`, `remitente`, `destinatario` y `paquete`. **Atributo de clase:** `private static int totalGuias`, el contador global de guías emitidas.
- **Folio automático** (`generarFolio()`, privado y estático): incrementa `totalGuias` y arma `GUIA-XXX-N`, con tres caracteres aleatorios (letras mayúsculas o dígitos, obtenidos con `Math.random()` y `charAt`) y el consecutivo global.
- **`getTotalGuias()`** (estático): consulta cuántas guías se han emitido, incluso antes de crear la primera.
- **Constructor principal:** valida las referencias; una persona `null` se sustituye por `new Persona()` y un paquete inválido (según `CotizadorEnvio.esPaqueteValido`) por `new Paquete()`. Permite que remitente y destinatario sean la misma persona.
- **Constructor de clonación** `Envio(guiaBase, nuevoPaquete)`: reutiliza las mismas referencias de remitente y destinatario de `guiaBase`, asocia el nuevo paquete y genera un **folio nuevo**.
- **Métodos que delegan en los objetos agregados:** `esEnvioForaneo()` usa `mismaUbicacionQue`, `esAutoEnvio()` usa `esLaMismaPersona` y `calcularCostoTotal()` suma `CARGO_FORANEO` ($80.00) a la tarifa de `CotizadorEnvio` cuando el envío es foráneo (devuelve `-1.0` si el paquete es inválido).
- **`cambiarDestinatario(nuevo)`**: rechaza `null` (devuelve `false`) y en otro caso actualiza el destinatario.
- **`generarGuiaRetorno()`**: copia el paquete con el constructor por copia, le antepone `"RET-"` a su código y crea una nueva guía con los roles invertidos (el destinatario pasa a ser remitente).
- **`toString()`**: comprobante con folio, remitente, destinatario, paquete, tipo de ruta (LOCAL o FORANEO), si es envío personal y costo total.

### `PruebaEnvio.java` y `MenuPostal.java`
- **`PruebaEnvio`** agrega las pruebas de `Persona`, de `Envio` y los folios consecutivos, y la simulación X → Y, clonación de guía, envío del kit clonado a Z y devolución de Y a X, todo con `verificar(...)`.
- **`MenuPostal`** implementa `capturarPersona` y un método auxiliar por opción (2, 3 y 4 y 5, esta última con `mostrarGuiaActiva`); cada uno avisa cuando no hay guía activa. La opción 3 clona el paquete de la guía activa, le asigna un nuevo código y lo envía a otro destinatario. La guía nueva pasa a ser la guía activa.

---

## Comandos para compilar, ejecutar y documentar

Ejecuta los siguientes comandos desde la terminal ubicado en la raíz de esta carpeta (`practica09/`):

### 1. Compilación
```bash
javac -d bin src/*.java
```

### 2. Ejecución de pruebas y simulación (`PruebaEnvio`)
```bash
java -cp bin PruebaEnvio
```

### 3. Ejecución del menú interactivo (`MenuPostal`)
```bash
java -cp bin MenuPostal
```

### 4. Generación de documentación Javadoc
```bash
javadoc -d doc -author -version src/*.java
```

---

## Evidencia de ejecución

### 1. Salida de `PruebaEnvio`
Los folios (las tres letras o dígitos del medio) cambian en cada ejecución porque son aleatorios.

```text
================================================================================
  ICC 2027-1 | PRACTICA 9: AGREGACION, CLONACION Y GUIAS DE ENVIO
================================================================================

>>> PARTE 1: REPRESENTACION TEXTUAL Y CLONACION DE PAQUETE
  [OK]    Paquete.toString() incluye el codigo de rastreo
  [OK]    Constructor por copia de Paquete crea instancia independiente en memoria
  [OK]    Modificar el codigo del paquete clonado no altera el paquete plantilla original
  [OK]    Constructor por copia con null asigna valores predeterminados validos

>>> PARTE 2: VERIFICACION DE LA CLASE PERSONA
  [OK]    mismaUbicacionQue: X y Y estan en la misma ciudad (sin distinguir mayusculas)
  [OK]    mismaUbicacionQue: X y Z estan en distinta ciudad
  [OK]    mismaUbicacionQue: con null devuelve false
  [OK]    esLaMismaPersona: X y copiaX comparten el mismo ID
  [OK]    esLaMismaPersona: X y Y tienen distinto ID
  [OK]    esLaMismaPersona: con null devuelve false
  [OK]    Persona.toString() muestra ID, nombre y ubicacion
  [OK]    Constructor con parametros invalidos asigna valores por omision
  [OK]    setNombre ignora cadenas vacias

>>> PARTE 3: VERIFICACION DE ENVIO Y FOLIOS AUTOMATICOS
  [OK]    Antes de crear guias, el total emitido es 0
  [OK]    Ambas guias tienen folio no nulo
  [OK]    Los folios son distintos entre si
  [OK]    El folio tiene el formato GUIA-XXX-N
  [OK]    La primera guia termina en el consecutivo 1
  [OK]    La segunda guia termina en el consecutivo 2
  [OK]    El total de guias emitidas es 2
  [OK]    esEnvioForaneo: X -> Y (misma ciudad) es local
  [OK]    esEnvioForaneo: X -> Z (distinta ciudad) es foraneo
  [OK]    esAutoEnvio: X -> Y no es envio personal
  [OK]    calcularCostoTotal de guia local = 120.00 (sin cargo foraneo)
  [OK]    calcularCostoTotal de guia foranea = 200.00 (120 + 80 de cargo foraneo)
  [OK]    cambiarDestinatario rechaza null y conserva al destinatario anterior
  [OK]    cambiarDestinatario acepta a otra persona
  [OK]    cambiarDestinatario acepta a la misma persona (envio personal)

>>> PARTE 4: SIMULACION DE ENVIOS, CLONACION DE GUIA Y RETORNO

[a] Persona X envia 'kitBase' a Persona Y:
=== GUIA DE ENVIO GUIA-CRS-3 ===
  Remitente    : Persona[ID: PER-01 | Nombre: Ana Lopez Ruiz | Ubicacion: Ciudad de Mexico]
  Destinatario : Persona[ID: PER-02 | Nombre: Luis Perez Gomez | Ubicacion: ciudad de mexico]
  Paquete[Codigo: KIT-101 | Peso real: 4.00 kg | Peso volumetrico: 1.60 kg | Peso cobrable: 4.00 kg | Valor declarado: $500.00 | Express: NO]
  Ruta: LOCAL | Envio personal: NO
  Costo total: $120.00
==============================

[b] Persona X envia 'otroPaquete' a Y clonando la guia anterior:
=== GUIA DE ENVIO GUIA-LOP-4 ===
  Remitente    : Persona[ID: PER-01 | Nombre: Ana Lopez Ruiz | Ubicacion: Ciudad de Mexico]
  Destinatario : Persona[ID: PER-02 | Nombre: Luis Perez Gomez | Ubicacion: ciudad de mexico]
  Paquete[Codigo: PKG-202 | Peso real: 12.00 kg | Peso volumetrico: 7.20 kg | Peso cobrable: 12.00 kg | Valor declarado: $1500.00 | Express: NO]
  Ruta: LOCAL | Envio personal: NO
  Costo total: $246.00
==============================
  [OK]    Guia clonada conserva al mismo remitente
  [OK]    Guia clonada conserva al mismo destinatario
  [OK]    Guia clonada asocia el nuevo paquete (no el anterior)
  [OK]    Guia clonada tiene un folio distinto y consecutivo (4)
  [OK]    Costo de la guia clonada = 246.00 (local, 12 kg cobrables)

[c] Persona X clona el kit promocional y lo envia a Persona Z:
=== GUIA DE ENVIO GUIA-PB2-5 ===
  Remitente    : Persona[ID: PER-01 | Nombre: Ana Lopez Ruiz | Ubicacion: Ciudad de Mexico]
  Destinatario : Persona[ID: PER-03 | Nombre: Marta Diaz Soto | Ubicacion: Guadalajara]
  Paquete[Codigo: KIT-103 | Peso real: 4.00 kg | Peso volumetrico: 1.60 kg | Peso cobrable: 4.00 kg | Valor declarado: $500.00 | Express: NO]
  Ruta: FORANEO | Envio personal: NO
  Costo total: $200.00
==============================
  [OK]    El kit clonado para Z es una copia independiente con su propio codigo
  [OK]    La guia hacia Z es foranea y su folio es el consecutivo 5

[d] Persona Y solicita la devolucion del primer paquete:
=== GUIA DE ENVIO GUIA-XL1-6 ===
  Remitente    : Persona[ID: PER-02 | Nombre: Luis Perez Gomez | Ubicacion: ciudad de mexico]
  Destinatario : Persona[ID: PER-01 | Nombre: Ana Lopez Ruiz | Ubicacion: Ciudad de Mexico]
  Paquete[Codigo: RET-KIT-101 | Peso real: 4.00 kg | Peso volumetrico: 1.60 kg | Peso cobrable: 4.00 kg | Valor declarado: $500.00 | Express: NO]
  Ruta: LOCAL | Envio personal: NO
  Costo total: $120.00
==============================
  [OK]    Guia de retorno: el remitente ahora es Y
  [OK]    Guia de retorno: el destinatario ahora es X
  [OK]    Guia de retorno: el paquete es una copia independiente (no es el mismo objeto)
  [OK]    Guia de retorno: el codigo del paquete tiene el prefijo RET-
  [OK]    Guia de retorno: el paquete original conserva su codigo
  [OK]    Guia de retorno: tiene un nuevo folio consecutivo (6)

Total acumulado de guias emitidas en el sistema: 6
  [OK]    El total de guias emitidas al final de la simulacion es 6

================================================================================
  RESUMEN DE PRUEBAS: 42 / 42 pruebas superadas con exito
================================================================================
```

### 2. Ejemplo de ejecución interactiva (`MenuPostal`)
Se emite una guía (opción 1), se genera su guía de retorno (opción 4) y se sale (opción 0):

```text
================================================================
  SISTEMA INTERACTIVO DE GUIAS POSTALES | ICC 2027-1
================================================================

--- MENU PRINCIPAL ---
1. Emitir nueva guia de envio
2. Clonar guia activa con un nuevo paquete (mismo remitente y destinatario)
3. Clonar paquete de la guia activa para enviarlo a otro destinatario
4. Generar guia de retorno (devolucion al remitente)
5. Mostrar detalle y costo de la guia activa
0. Salir
Seleccione una opcion: 1

--- Captura de datos del REMITENTE ---
  Identificador corto (ej. PER-01): PER-01
  Nombre completo: Ana Lopez
  Ubicacion (ciudad o codigo postal): CDMX

--- Captura de datos del DESTINATARIO ---
  Identificador corto (ej. PER-01): PER-02
  Nombre completo: Luis Perez
  Ubicacion (ciudad o codigo postal): Guadalajara

--- Captura de datos del Paquete ---
  Codigo de rastreo (ej. PKG-500): PKG-500
  Peso fisico en kg (ej. 3.5): 3.5
  Alto en cm (ej. 20): 20
  Ancho en cm (ej. 20): 20
  Largo en cm (ej. 30): 30
  Valor declarado en MXN (ej. 800): 800
  ¿Es envio express? (s/n): n

Guia emitida con exito:
=== GUIA DE ENVIO GUIA-BPC-1 ===
  Remitente    : Persona[ID: PER-01 | Nombre: Ana Lopez | Ubicacion: CDMX]
  Destinatario : Persona[ID: PER-02 | Nombre: Luis Perez | Ubicacion: Guadalajara]
  Paquete[Codigo: PKG-500 | Peso real: 3.50 kg | Peso volumetrico: 2.40 kg | Peso cobrable: 3.50 kg | Valor declarado: $800.00 | Express: NO]
  Ruta: FORANEO | Envio personal: NO
  Costo total: $200.00
==============================

--- MENU PRINCIPAL ---
1. Emitir nueva guia de envio
2. Clonar guia activa con un nuevo paquete (mismo remitente y destinatario)
3. Clonar paquete de la guia activa para enviarlo a otro destinatario
4. Generar guia de retorno (devolucion al remitente)
5. Mostrar detalle y costo de la guia activa
0. Salir
Seleccione una opcion: 4

Guia de retorno generada con exito:
=== GUIA DE ENVIO GUIA-3I7-2 ===
  Remitente    : Persona[ID: PER-02 | Nombre: Luis Perez | Ubicacion: Guadalajara]
  Destinatario : Persona[ID: PER-01 | Nombre: Ana Lopez | Ubicacion: CDMX]
  Paquete[Codigo: RET-PKG-500 | Peso real: 3.50 kg | Peso volumetrico: 2.40 kg | Peso cobrable: 3.50 kg | Valor declarado: $800.00 | Express: NO]
  Ruta: FORANEO | Envio personal: NO
  Costo total: $200.00
==============================

--- MENU PRINCIPAL ---
1. Emitir nueva guia de envio
2. Clonar guia activa con un nuevo paquete (mismo remitente y destinatario)
3. Clonar paquete de la guia activa para enviarlo a otro destinatario
4. Generar guia de retorno (devolucion al remitente)
5. Mostrar detalle y costo de la guia activa
0. Salir
Seleccione una opcion: 0
Saliendo del sistema postal...
```

---

## Preguntas de reflexión 

1. **¿En qué se diferencia clonar un `Paquete` (`new Paquete(kitBase)`) de clonar una guía de `Envio` (`new Envio(guiaBase, nuevoPaquete)`) respecto a qué objetos se comparten y cuáles se duplican en memoria?**
   > Al clonar un `Paquete` se **duplica** el objeto: `new Paquete(kitBase)` crea otro objeto en memoria con una copia de cada valor de sus atributos. Como son números, booleanos y un `String` inmutable, no queda nada compartido, y cambiar el peso o el código del clon no altera al original (lo comprueba `PruebaEnvio`).
   > Al clonar una guía solo se duplica el objeto `Envio`, que es nuevo y con su propio folio. Su remitente y su destinatario **se comparten**: el constructor copia las *referencias* de `guiaBase`, así que ambas guías apuntan a las mismas `Persona` (se verifica con `==`). El paquete tampoco se copia: la nueva guía usa el `nuevoPaquete` que se le pasó, no el de `guiaBase`. En resumen, clonar un `Paquete` duplica todo, y clonar un `Envio` duplica la guía pero comparte a las personas.

2. **Para generar el `folioGuia` con un número consecutivo global y consultar cuántas guías se han emitido en total, ¿qué modificador tuviste que utilizar en ese atributo y en su método de consulta? ¿Por qué no funcionaría si el contador fuera un atributo normal de instancia?**
   > Usé el modificador **`static`** en el atributo (`private static int totalGuias`) y en su método de consulta (`public static int getTotalGuias()`); el método que arma el folio (`generarFolio`) también es `static`. Un atributo `static` pertenece a la **clase** y hay una única copia compartida por todas las guías.
   > Si fuera de instancia, cada `Envio` tendría su propio contador, que empezaría en 0 al crearse; todas las guías serían la número 1 y no existiría un total global. Además, un método de instancia necesita un objeto para llamarse, así que no se podría consultar "cuántas guías van" cuando aún no hay ninguna. Con `static` basta `Envio.getTotalGuias()`.

3. **Si una guía `envio1` se descarta (`envio1 = null;`), ¿qué ocurre en memoria con los objetos `Persona` (remitente/destinatario) y `Paquete` que estaban asociados a ella?**
   > Asignar `null` solo quita la referencia de la variable `envio1` al objeto; no borra nada directamente. Si ninguna otra referencia apunta a ese `Envio`, queda inalcanzable y el recolector de basura de Java puede liberarlo en algún momento.
   > Las `Persona` y el `Paquete` **no se destruyen por eso**, porque en la agregación existen de forma independiente. Siguen vivos mientras alguna otra referencia los apunte, por ejemplo las variables `personaX` y `kitBase` del `main`, o una guía clonada que comparta a las mismas personas. Solo si `envio1` era lo único que los referenciaba también se vuelven elegibles para recolección.

