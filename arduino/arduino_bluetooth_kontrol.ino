/*
 * Arduino Bluetooth Kontrol Örnek Kodu
 * HC-05 veya HC-06 modülü ile çalışır
 *
 * Bağlantı:
 *   HC-05 TX  -> Arduino Pin 10 (SoftwareSerial RX)
 *   HC-05 RX  -> Arduino Pin 11 (SoftwareSerial TX) [3.3V için voltage divider kullan]
 *   HC-05 VCC -> 5V
 *   HC-05 GND -> GND
 *
 * Motor Sürücü (L298N):
 *   IN1 -> Pin 2
 *   IN2 -> Pin 3
 *   IN3 -> Pin 4
 *   IN4 -> Pin 5
 *   ENA -> Pin 6 (PWM)
 *   ENB -> Pin 9 (PWM)
 *
 * LED'ler:
 *   LED1 -> Pin 12
 *   LED2 -> Pin 13
 *   LED3 -> Pin A0
 *   LED4 -> Pin A1
 */

#include <SoftwareSerial.h>

SoftwareSerial bluetooth(10, 11); // RX, TX

// Motor pinleri
const int IN1 = 2, IN2 = 3, IN3 = 4, IN4 = 5;
const int ENA = 6, ENB = 9;

// LED pinleri
const int LED_PINS[] = {12, 13, A0, A1};
const int LED_COUNT = 4;

int motorSpeed = 150; // Varsayılan hız (0-255)

void setup() {
  Serial.begin(9600);
  bluetooth.begin(9600);

  // Motor pinleri çıkış
  pinMode(IN1, OUTPUT); pinMode(IN2, OUTPUT);
  pinMode(IN3, OUTPUT); pinMode(IN4, OUTPUT);
  pinMode(ENA, OUTPUT); pinMode(ENB, OUTPUT);

  // LED pinleri çıkış
  for (int i = 0; i < LED_COUNT; i++) {
    pinMode(LED_PINS[i], OUTPUT);
    digitalWrite(LED_PINS[i], LOW);
  }

  stopMotors();
  bluetooth.println("Arduino hazir!");
  Serial.println("Bluetooth bekleniyor...");
}

void loop() {
  if (bluetooth.available()) {
    String command = bluetooth.readStringUntil('\n');
    command.trim();
    handleCommand(command);
    Serial.println("Komut: " + command);
  }
}

void handleCommand(String cmd) {
  // Motor yön komutları
  if (cmd == "F") {
    moveForward();
    bluetooth.println("OK:ILERI");
  }
  else if (cmd == "B") {
    moveBackward();
    bluetooth.println("OK:GERI");
  }
  else if (cmd == "L") {
    turnLeft();
    bluetooth.println("OK:SOL");
  }
  else if (cmd == "R") {
    turnRight();
    bluetooth.println("OK:SAG");
  }
  else if (cmd == "S") {
    stopMotors();
    bluetooth.println("OK:DUR");
  }
  // LED komutları
  else if (cmd.startsWith("L") && cmd.endsWith("ON")) {
    int ledNum = cmd.substring(1, cmd.length() - 2).toInt() - 1;
    if (ledNum >= 0 && ledNum < LED_COUNT) {
      digitalWrite(LED_PINS[ledNum], HIGH);
      bluetooth.println("OK:LED" + String(ledNum + 1) + "_ON");
    }
  }
  else if (cmd.startsWith("L") && cmd.endsWith("OFF")) {
    int ledNum = cmd.substring(1, cmd.length() - 3).toInt() - 1;
    if (ledNum >= 0 && ledNum < LED_COUNT) {
      digitalWrite(LED_PINS[ledNum], LOW);
      bluetooth.println("OK:LED" + String(ledNum + 1) + "_OFF");
    }
  }
  else if (cmd == "ALLON") {
    for (int i = 0; i < LED_COUNT; i++) digitalWrite(LED_PINS[i], HIGH);
    bluetooth.println("OK:TUM_LED_ACIK");
  }
  else if (cmd == "ALLOFF") {
    for (int i = 0; i < LED_COUNT; i++) digitalWrite(LED_PINS[i], LOW);
    bluetooth.println("OK:TUM_LED_KAPALI");
  }
  // Hız komutu: V0 - V255
  else if (cmd.startsWith("V")) {
    motorSpeed = constrain(cmd.substring(1).toInt(), 0, 255);
    bluetooth.println("OK:HIZ=" + String(motorSpeed));
  }
  else {
    bluetooth.println("BILINMEYEN:" + cmd);
  }
}

void moveForward() {
  analogWrite(ENA, motorSpeed);
  analogWrite(ENB, motorSpeed);
  digitalWrite(IN1, HIGH); digitalWrite(IN2, LOW);
  digitalWrite(IN3, HIGH); digitalWrite(IN4, LOW);
}

void moveBackward() {
  analogWrite(ENA, motorSpeed);
  analogWrite(ENB, motorSpeed);
  digitalWrite(IN1, LOW); digitalWrite(IN2, HIGH);
  digitalWrite(IN3, LOW); digitalWrite(IN4, HIGH);
}

void turnLeft() {
  analogWrite(ENA, motorSpeed);
  analogWrite(ENB, motorSpeed);
  digitalWrite(IN1, LOW); digitalWrite(IN2, HIGH);
  digitalWrite(IN3, HIGH); digitalWrite(IN4, LOW);
}

void turnRight() {
  analogWrite(ENA, motorSpeed);
  analogWrite(ENB, motorSpeed);
  digitalWrite(IN1, HIGH); digitalWrite(IN2, LOW);
  digitalWrite(IN3, LOW); digitalWrite(IN4, HIGH);
}

void stopMotors() {
  analogWrite(ENA, 0);
  analogWrite(ENB, 0);
  digitalWrite(IN1, LOW); digitalWrite(IN2, LOW);
  digitalWrite(IN3, LOW); digitalWrite(IN4, LOW);
}
