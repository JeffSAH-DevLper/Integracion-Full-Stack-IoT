package ec.edu.instituto.iot;

import com.fazecast.jSerialComm.SerialPort;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;
import java.util.Map;
import java.util.Scanner;

@RestController
@RequestMapping("/api/iot")
@CrossOrigin(origins = "*")
public class IotRestController {

    private SerialPort puertoSerial;
    private double temperaturaActual = 0.0;
    private boolean ventiladorEncendido = false;

    @Value("${iot.serial.port:COM3}")
    private String puertoNombre;

    @PostConstruct
    public void conectarArduino() {
        puertoSerial = SerialPort.getCommPort(puertoNombre); // Ajustar según SO
        puertoSerial.setBaudRate(9600);
        puertoSerial.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 0, 0);

        if (puertoSerial.openPort()) {
            System.out.println(">>> Puerto Serial conectado con SimulIDE <<<");
            new Thread(() -> {
                try (Scanner lector = new Scanner(puertoSerial.getInputStream())) {
                    while (lector.hasNextLine()) {
                        String dato = lector.nextLine().trim();
                        try {
                            this.temperaturaActual = Double.parseDouble(dato);
                        } catch (NumberFormatException ignored) {
                        }
                    }
                } catch (Exception e) {
                    System.out.println(">>> Error leyendo puerto serial: " + e.getMessage() + " <<<");
                }
            }, "serial-reader").start();
        } else {
            System.out.println(">>> No se pudo abrir el puerto serial: " + puertoNombre + " <<<");
        }
    }

    // La App Móvil consulta temperatura y estado actual
    @GetMapping("/estado")
    public Map<String, Object> obtenerEstado() {
        return Map.of(
                "temperatura", temperaturaActual,
                "ventilador", ventiladorEncendido
        );
    }

    // La App Móvil ordena encender o apagar el LED en SimulIDE
    @PostMapping("/ventilador")
    public Map<String, Object> cambiarVentilador(@RequestBody Map<String, Boolean> payload) {
        boolean encender = payload.getOrDefault("encendido", false);
        try {
            if (puertoSerial != null && puertoSerial.isOpen()) {
                OutputStream salida = puertoSerial.getOutputStream();
                salida.write(encender ? '1' : '0');
                salida.flush();
                this.ventiladorEncendido = encender;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Map.of("ventilador", ventiladorEncendido);
    }
}
