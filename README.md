# Conversor de Monedas (version simple)

Esta es una version reducida del proyecto original. Hace exactamente lo
mismo (consultar tasas, convertir, ver historial) pero todo el codigo
vive en **un solo archivo** (`Main.java`), para que sea mas facil de leer
y de explicar paso a paso.

## Que cambio respecto a la version original

| Original | Version simple |
|---|---|
| 8 archivos repartidos en paquetes (`model`, `api`, `service`, `util`) | 1 solo archivo: `Main.java` |
| Clases `ExchangeRateResponse`, `ConversionRecord` con getters/setters | Una clase interna `TasasResponse` con 3 campos, sin getters |
| `RetrofitClient` (singleton) separado | El cliente Retrofit se crea en un metodo de 6 lineas |
| Historial guardado en disco (`historial_conversiones.json`) + adaptador Gson para fechas | Historial en memoria (`List<String>`), se pierde al cerrar el programa |
| Anotaciones `@SerializedName` para mapear el JSON | Los campos de Java se llaman igual que las claves del JSON, asi que Gson los llena solo, sin anotaciones |

Nada de esto cambia el comportamiento para el usuario final: las 3
opciones del menu siguen funcionando igual. Lo unico que se perdio es
que el historial ya no sobrevive a cerrar y volver a abrir el programa
(si lo necesitas, es facil volver a agregarlo despues).

## Las dependencias (las mismas que ya tenias) y de donde salen

Todas se descargan automaticamente desde **Maven Central**
(https://repo.maven.apache.org/maven2/), el repositorio publico
donde Maven busca las librerias. No instalas nada a mano: pones el
`groupId`, `artifactId` y `version` en el `pom.xml`, y al ejecutar
`mvn package` Maven las descarga solas la primera vez.

1. **`com.squareup.retrofit2:retrofit`** (Square)
   Convierte una interfaz Java (ver `ApiService` en el codigo) en un
   cliente HTTP real. Nosotros solo describimos el endpoint; Retrofit
   construye la peticion.

2. **`com.squareup.retrofit2:converter-gson`** (Square)
   El "traductor" entre Retrofit y Gson. Le dice a Retrofit:
   "cuando llegue la respuesta JSON, usa Gson para convertirla en un
   objeto Java automaticamente".

3. **`com.google.code.gson:gson`** (Google)
   La libreria que realmente sabe leer y escribir JSON. El converter
   de arriba la usa por debajo.

4. **`com.squareup.okhttp3:okhttp`** (Square)
   El motor que abre la conexion a internet y envia/recibe los bytes.
   Retrofit lo usa internamente; se fija la version en el `pom.xml`
   para evitar conflictos con otras librerias.

5. **`com.squareup.okhttp3:logging-interceptor`** (Square)
   Opcional: si la conectas (agregando un interceptor al
   `OkHttpClient.Builder()`), imprime cada peticion/respuesta HTTP en
   consola. Se deja declarada en el `pom.xml` por si la quieres usar
   para depurar, aunque el codigo simple no la activa por defecto.

## API utilizada

```
https://open.er-api.com/v6/latest/{MONEDA_BASE}
```

Es publica y gratuita, no requiere API key.

## Estructura del proyecto

```
currency-converter-simple/
├── pom.xml
└── src/main/java/com/converter/
    └── Main.java   <- todo el programa esta aqui, dividido en 9 partes comentadas
```

## Como compilar y ejecutar

```bash
mvn clean package
java -jar target/currency-converter-jar-with-dependencies.jar
```

## Ejemplo de uso

```
=== CONVERSOR DE MONEDAS ===

1. Ver tasas de cambio
2. Convertir monedas
3. Ver historial
4. Salir
Elige una opcion: 2

Moneda de origen (ej. USD): USD
Moneda destino (ej. EUR): COP
Monto: 100

100.00 USD = 410050.00 COP (tasa 4100.5000)
```
