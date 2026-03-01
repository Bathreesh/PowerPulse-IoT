/*
 * ============================================================
 *  PowerPulse — Unified ESP8266 Firmware
 *  Sends energy + temperature data to Spring Boot backend
 *  Receives LED brightness & buzzer commands
 * ============================================================
 *
 *  Wiring:
 *    - Voltage Sensor (0-25V) → A0
 *    - DS18B20 Data           → GPIO12 (D6)  + 4.7kΩ pull-up to 3.3V
 *    - LED (PWM)              → GPIO5  (D1)
 *    - Buzzer                 → GPIO4  (D2)
 *
 *  Libraries needed (install via Arduino Library Manager):
 *    - ESP8266WiFi       (built-in)
 *    - ESP8266HTTPClient (built-in)
 *    - OneWire
 *    - DallasTemperature
 *    - ArduinoJson       (v6 or v7)
 */

#include <ArduinoJson.h>
#include <DallasTemperature.h>
#include <ESP8266HTTPClient.h>
#include <ESP8266WiFi.h>
#include <OneWire.h>
#include <WiFiClient.h>


// =============== CONFIGURATION ===============
// WiFi credentials
const char *WIFI_SSID = "Toji";
const char *WIFI_PASSWORD = "22051977";

// Spring Boot server address (change to your server IP or AWS URL)
const char *SERVER_HOST = "10.49.78.34"; // e.g. your PC IP or AWS public IP
const int SERVER_PORT = 80;

// =============== PIN DEFINITIONS ===============
#define VOLTAGE_PIN A0  // Analog voltage sensor (0-25V module)
#define ONE_WIRE_BUS 12 // GPIO12 (D6) — DS18B20
#define LED_PIN 5       // GPIO5  (D1) — LED PWM
#define BUZZER_PIN 4    // GPIO4  (D2) — Buzzer

// =============== SETTINGS ===============
const float MOTOR_RESISTANCE = 8.0; // Ohms — change based on your motor
const float VOLTAGE_SENSOR_MAX =
    25.0; // Max voltage of your sensor module (adjust if needed)
const unsigned long SENSOR_INTERVAL = 2000; // Read sensors every 2 seconds
const unsigned long COMMAND_INTERVAL =
    1500; // Poll for commands every 1.5 seconds
const unsigned long HEARTBEAT_INTERVAL = 5000; // Send heartbeat every 5 seconds

// =============== OBJECTS ===============
OneWire oneWire(ONE_WIRE_BUS);
DallasTemperature tempSensors(&oneWire);
WiFiClient wifiClient;

// =============== TIMING ===============
unsigned long lastSensorTime = 0;
unsigned long lastCommandTime = 0;
unsigned long lastHeartbeatTime = 0;

// =============== STATE ===============
int currentLedBrightness = 0;
String currentBuzzerState = "OFF";

// ============================================================
//  SETUP
// ============================================================
void setup() {
  Serial.begin(115200);
  delay(100);
  Serial.println();
  Serial.println("=============================");
  Serial.println("  PowerPulse ESP8266 v1.0");
  Serial.println("=============================");

  // Pin setup
  pinMode(LED_PIN, OUTPUT);
  pinMode(BUZZER_PIN, OUTPUT);
  analogWriteRange(1023); // PWM range for ESP8266
  analogWrite(LED_PIN, 0);
  digitalWrite(BUZZER_PIN, LOW);

  // DS18B20 init
  tempSensors.begin();
  Serial.print("DS18B20 sensors found: ");
  Serial.println(tempSensors.getDeviceCount());

  // WiFi stability
  WiFi.setAutoReconnect(true);
  WiFi.persistent(true);

  // WiFi connection
  connectWiFi();
}

// ============================================================
//  MAIN LOOP
// ============================================================
void loop() {
  // Reconnect WiFi if lost
  if (WiFi.status() != WL_CONNECTED) {
    connectWiFi();
  }

  unsigned long now = millis();

  // --- Read & send sensor data ---
  if (now - lastSensorTime >= SENSOR_INTERVAL) {
    lastSensorTime = now;
    readAndSendEnergy();
    readAndSendTemperature();
  }

  // --- Poll for device commands ---
  if (now - lastCommandTime >= COMMAND_INTERVAL) {
    lastCommandTime = now;
    pollDeviceCommands();
  }

  // --- Send heartbeat ---
  if (now - lastHeartbeatTime >= HEARTBEAT_INTERVAL) {
    lastHeartbeatTime = now;
    sendHeartbeat();
  }
}

// ============================================================
//  WiFi CONNECTION
// ============================================================
void connectWiFi() {
  Serial.print("Connecting to WiFi: ");
  Serial.println(WIFI_SSID);
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);

  int attempts = 0;
  while (WiFi.status() != WL_CONNECTED && attempts < 30) {
    delay(500);
    Serial.print(".");
    attempts++;
  }

  if (WiFi.status() == WL_CONNECTED) {
    Serial.println();
    Serial.print("Connected! IP: ");
    Serial.println(WiFi.localIP());
  } else {
    Serial.println();
    Serial.println("WiFi connection failed. Will retry...");
  }
}

// ============================================================
//  1. ENERGY — Read Voltage, Calculate Current & Power, POST
// ============================================================
void readAndSendEnergy() {
  // Read voltage from analog pin (ESP8266 A0 = 0-1V input)
  int sensorValue = analogRead(VOLTAGE_PIN);
  float voltage = sensorValue * (1.0 / 1023.0) * VOLTAGE_SENSOR_MAX;

  // Calculate current using Ohm's Law
  float current = voltage / MOTOR_RESISTANCE;

  // Calculate power
  float power = voltage * current;

  Serial.println("--- Energy ---");
  Serial.print("Voltage: ");
  Serial.print(voltage, 2);
  Serial.println(" V");
  Serial.print("Current: ");
  Serial.print(current, 2);
  Serial.println(" A");
  Serial.print("Power:   ");
  Serial.print(power, 2);
  Serial.println(" W");

  // Build JSON (fixed-size to avoid heap fragmentation)
  StaticJsonDocument<128> doc;
  doc["voltage"] = round(voltage * 100.0) / 100.0;
  doc["current"] = round(current * 100.0) / 100.0;
  doc["power"] = round(power * 100.0) / 100.0;

  String json;
  serializeJson(doc, json);

  // POST to server
  postToServer("/api/energy/data", json);
}

// ============================================================
//  2. TEMPERATURE — Read DS18B20, POST
// ============================================================
void readAndSendTemperature() {
  tempSensors.requestTemperatures();
  float temperature = tempSensors.getTempCByIndex(0);

  Serial.println("--- Temperature ---");
  if (temperature == -127.00) {
    Serial.println("DS18B20: Sensor not detected!");
    return; // Don't send invalid data
  }

  Serial.print("Temperature: ");
  Serial.print(temperature, 1);
  Serial.println(" °C");

  // Build JSON (fixed-size to avoid heap fragmentation)
  StaticJsonDocument<64> doc;
  doc["temperature"] = round(temperature * 10.0) / 10.0;

  String json;
  serializeJson(doc, json);

  // POST to server
  postToServer("/api/temperature/data", json);
}

// ============================================================
//  3. DEVICE COMMANDS — Poll server for LED & Buzzer state
// ============================================================
void pollDeviceCommands() {
  String url = "http://" + String(SERVER_HOST) + ":" + String(SERVER_PORT) +
               "/api/device/status";

  HTTPClient http;
  http.begin(wifiClient, url);
  http.setTimeout(3000); // 3s timeout to prevent blocking
  int httpCode = http.GET();

  if (httpCode == 200) {
    String payload = http.getString();

    StaticJsonDocument<256> doc;
    DeserializationError error = deserializeJson(doc, payload);

    if (!error) {
      // --- LED Brightness ---
      int brightness = doc["ledBrightness"] | 0;
      if (brightness != currentLedBrightness) {
        currentLedBrightness = brightness;
        analogWrite(LED_PIN, brightness);
        Serial.print("LED Brightness set to: ");
        Serial.println(brightness);
      }

      // --- Buzzer State ---
      String buzzer = doc["buzzerState"] | "OFF";
      if (buzzer != currentBuzzerState) {
        currentBuzzerState = buzzer;
        if (buzzer == "ON") {
          digitalWrite(BUZZER_PIN, HIGH);
          Serial.println("Buzzer ON");
        } else {
          digitalWrite(BUZZER_PIN, LOW);
          Serial.println("Buzzer OFF");
        }
      }
    }
  } else {
    Serial.print("Command poll failed. HTTP code: ");
    Serial.println(httpCode);
  }

  http.end();
}

// ============================================================
//  HEARTBEAT — Keep device "online" on server
// ============================================================
void sendHeartbeat() {
  postToServer("/api/device/heartbeat", "{}");
  Serial.println("Heartbeat sent ♥");
}

// ============================================================
//  HTTP POST Helper
// ============================================================
void postToServer(String endpoint, String jsonPayload) {
  String url =
      "http://" + String(SERVER_HOST) + ":" + String(SERVER_PORT) + endpoint;

  HTTPClient http;
  http.begin(wifiClient, url);
  http.setTimeout(3000); // 3s timeout to prevent blocking
  http.addHeader("Content-Type", "application/json");

  int httpCode = http.POST(jsonPayload);

  if (httpCode > 0) {
    Serial.print("POST ");
    Serial.print(endpoint);
    Serial.print(" → ");
    Serial.println(httpCode);
  } else {
    Serial.print("POST ");
    Serial.print(endpoint);
    Serial.print(" FAILED: ");
    Serial.println(http.errorToString(httpCode));
  }

  http.end();
}
