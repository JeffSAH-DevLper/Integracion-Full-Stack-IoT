# Tarea 4 — Integración Full-Stack IoT (Arduino + Spring Boot + React Native)

Proyecto basado en el plan de clase: **Desarrollo de Aplicaciones Móviles y Web con Arduino**.  
Arquitectura: `SimulIDE (Arduino) <-> Puerto Serial <-> Spring Boot (API REST) <-> React Native (Expo)`.

## Estructura

```
Tarea4/
├── AplicacionesMovilConArduino.pdf   # Enunciado / plan de clase
├── firmware/
│   ├── firmware.ino                  # Código C++ para Arduino UNO
│   └── circuito.sim1                 # Circuito SimulIDE (potenciómetro + LED)
├── backend/                          # API puente en Java Spring Boot
│   ├── pom.xml
│   └── src/main/java/ec/edu/instituto/iot/
│       ├── IotApplication.java
│       └── IotRestController.java
└── mobile/                           # App móvil React Native (Expo)
    ├── App.js
    ├── package.json
    └── app.json
```

## 1) Firmware (Arduino / SimulIDE)

1. Abre `firmware/circuito.sim1` en **SimulIDE** (ya incluye el circuito: potenciómetro -> `A0`, LED ventilador -> pin `13` con resistencia 220Ω a GND).
2. Compila `firmware/firmware.ino` y carga `firmware/build/firmware.ino.hex` en la placa (clic derecho en Arduino -> *Load Firmware*).
3. Configura el puerto serial en SimulIDE (ej. `COM3` en Windows). En Linux crea un par virtual con `socat`:
   ```bash
   socat -d -d pty,raw,echo=0 pty,raw,echo=0
   # usa uno de los /dev/pts/X en SimulIDE y el otro en Spring Boot
   ```
4. Inicia la simulación: el Arduino envía la temperatura (0-50 °C) cada 1s y escucha `1/0` para encender/apagar el LED.

## 2) Backend (Java Spring Boot)

Requisitos: **Java 17+** y **Maven**.

1. Configura el puerto serial en `backend/src/main/resources/application.properties`:
   ```properties
   server.port=8080
   iot.serial.port=COM3        # Windows: COM3 | Linux: /dev/pts/2
   ```
2. Ejecuta:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
3. Endpoints:
   - `GET  /api/iot/estado`     -> `{ "temperatura": 23.4, "ventilador": false }`
   - `POST /api/iot/ventilador` -> body `{ "encendido": true }`

## 3) App móvil (React Native + Expo)

Requisitos: **Node.js** y la app **Expo Go** en tu celular.

1. Edita la IP de tu PC (donde corre Spring Boot) en `mobile/App.js`:
   ```js
   const API_URL = 'http://192.168.1.15:8080/api/iot'; // <-- tu IP local
   ```
2. Instala y ejecuta:
   ```bash
   cd mobile
   npm install
   npx expo start
   ```
3. Escanea el QR con Expo Go (el celular y la PC deben estar en la misma red Wi‑Fi).

## Flujo de prueba (reto evaluativo)

- Gira el potenciómetro en SimulIDE -> la temperatura cambia en la app en tiempo real.
- Al superar **35 °C** la tarjeta muestra alerta "¡TEMPERATURA CRÍTICA!".
- Presiona el botón en la app -> el LED del pin 13 se enciende/apaga en SimulIDE.

## Notas

- El backend usa `jSerialComm` para leer/escribir el puerto serie en un hilo separado (no bloquea HTTP).
- Si el puerto no abre, el backend igual levanta la API (útil para probar la app sin hardware); revisa el nombre del puerto.
- `CrossOrigin` está abierto (`*`) para facilitar la práctica de laboratorio.
