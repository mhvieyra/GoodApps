# Ejemplo: importar archivos en Good Travel

Esta guía es un ejemplo del patrón de importación de una app hecha con GoodApps. Podés cargar un itinerario, la lista de la valija y tareas del día desde un archivo, y hasta crear un viaje entero.

## Paso a paso
1. En la app, andá a **Ajustes** y tocá **Copiar instrucciones para Claude**. (También aparece al fallar una importación, y hay un botón **Importar** discreto en Itinerario, Valija y Mis viajes.)
2. Abrí Claude, pegá las instrucciones y contale qué querés. Por ejemplo: «Armame el itinerario de 5 días en Tokio, del 1 al 5 de marzo de 2027, con la valija para clima frío».
3. Pedile que te devuelva el archivo y guardalo como `viaje.json`. Si te lo muestra en el chat, copiá el texto en un archivo con ese nombre.
4. En Good Travel tocá **Elegir archivo** (Ajustes) o **Importar** (Itinerario, Valija, Mis viajes) y elegí el archivo.
5. La app te muestra cuántas actividades, cosas de valija y tareas trae. Confirmá.

## Qué pasa al importar
- Si el archivo trae un bloque `viaje`, podés **crear un viaje nuevo** o **agregarlo al viaje actual**.
- Lo que ya está cargado no se repite: importar dos veces el mismo archivo no duplica nada.
- Las fechas fuera del viaje se saltean y se te avisa.
- Los ítems con datos incompletos (sin título, con fecha mala) se ignoran y se cuenta cuántos fueron.
- Si el viaje trae su propia valija, no se carga la sugerida.
- Si pusiste una ciudad, la app la busca por internet para tener la hora local y el clima. Sin conexión el viaje se crea igual y la ciudad se elige después al editarlo.

## Formato
```json
{
  "formato": "good-travel",
  "version": 1,
  "viaje": {
    "nombre": "Viaje a Oakland",
    "ciudad": "Oakland",
    "inicio": "2027-01-01",
    "fin": "2027-01-25",
    "zona": "America/Los_Angeles",
    "lat": 37.8044,
    "lon": -122.2712
  },
  "itinerario": [
    { "fecha": "2027-01-02", "hora": "09:30", "titulo": "Desayuno", "lugar": "Café Grumpy", "direccion": "6401 Telegraph Ave", "nota": "Reservar mesa" }
  ],
  "valija": [
    { "categoria": "Ropa", "texto": "Campera impermeable" }
  ],
  "tareas": [
    { "fecha": "2027-01-02", "texto": "Comprar entradas" }
  ]
}
```

- Todos los bloques son opcionales. `zona`, `lat` y `lon` del bloque `viaje` también (si faltan, se buscan por la ciudad).
- Fechas `AAAA-MM-DD`. Horas `HH:MM` en 24 horas, hora local del destino.
- En `itinerario` solo `fecha` y `titulo` son obligatorios. En `valija` solo `texto` (sin `categoria` queda en «Varios»). En `tareas` `fecha` y `texto`.
- Un viaje puede durar hasta 366 días y el archivo pesar hasta 2 millones de caracteres.
