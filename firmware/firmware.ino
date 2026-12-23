const int PIN_SENSOR = A0;        // Entrada analógica (valores de 0 a 1023)
const int PIN_VENTILADOR = 13;   // Salida digital (5V o 0V)

void setup() {
  // Se ejecuta UNA vez al encender la placa
  Serial.begin(9600); // Abre el canal de comunicación con la PC
  pinMode(PIN_VENTILADOR, OUTPUT);
}

void loop() {
  // Se ejecuta continuamente en bucle infinito

  // 1. Leer potenciómetro y escalar de (0-1023) a grados Celsius (0.0 - 50.0)
  int valorCrudo = analogRead(PIN_SENSOR);
  float temperatura = (valorCrudo * 50.0) / 1023.0;

  // 2. Enviar el dato hacia el puerto serial (hacia Java)
  Serial.println(temperatura, 1);

  // 3. Revisar si Java envió una orden ('1' = encender, '0' = apagar)
  if (Serial.available() > 0) {
    char orden = Serial.read();
    if (orden == '1') {
      digitalWrite(PIN_VENTILADOR, HIGH);
    } else if (orden == '0') {
      digitalWrite(PIN_VENTILADOR, LOW);
    }
  }

  delay(1000); // Esperar 1 segundo entre lecturas
}
