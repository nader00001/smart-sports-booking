/*
 * Occupancy & soil-moisture sensor for the field booking platform (ESP32).
 *
 * - Two PIR sensors per space (entrance / exit) count people on the field and in the gym.
 * - A capacitive sensor measures the field's soil moisture (watering / playability).
 * - Every SEND_INTERVAL_MS the values are pushed to the Spring Boot API:
 *     POST /api/terrains/updateSensorData/{id}?terrain_count=..&soilMoisture=..&gym_count=..
 *   authenticated with the X-Device-Key header.
 *
 * Fill in the configuration block below before flashing.
 */
#include <WiFi.h>
#include <HTTPClient.h>

// ---------- configuration ----------
const char* WIFI_SSID     = "YOUR_WIFI_SSID";
const char* WIFI_PASSWORD = "YOUR_WIFI_PASSWORD";
// IP of the machine running the API on the local network (not "localhost": that would be the ESP32 itself)
const char* API_BASE_URL  = "http://192.168.1.10:8080";
const char* DEVICE_KEY    = "YOUR_IOT_DEVICE_KEY";   // must match IOT_DEVICE_KEY on the server
const int   SPACE_ID      = 1;                       // id of the field / gym monitored by this device

const int TERRAIN_CAPACITY = 20;
const int GYM_CAPACITY     = 15;
const unsigned long SEND_INTERVAL_MS = 5000;

// ---------- pins ----------
#define PIR_TERRAIN_ENTRY 2
#define PIR_TERRAIN_EXIT  3
#define PIR_GYM_ENTRY     4
#define PIR_GYM_EXIT      5
#define SOIL_MOISTURE_PIN 34   // ADC1 pin (ADC2 cannot be used while Wi-Fi is on)

// ESP32 ADC is 12-bit (0..4095). Calibrate these two readings for your sensor.
const int SOIL_DRY_READING = 4095;
const int SOIL_WET_READING = 1500;

int terrainCount = 0;
int gymCount = 0;
unsigned long lastSend = 0;

// Last state of each PIR, to count a person once per detection (rising edge) instead of once per loop.
bool lastTerrainEntry = false, lastTerrainExit = false, lastGymEntry = false, lastGymExit = false;

bool risingEdge(int pin, bool &lastState) {
  bool current = digitalRead(pin) == HIGH;
  bool rising = current && !lastState;
  lastState = current;
  return rising;
}

void connectWifi() {
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD);
  Serial.print("Connexion au Wi-Fi");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println("\nConnecté, IP : " + WiFi.localIP().toString());
}

int readSoilMoisturePercent() {
  int raw = analogRead(SOIL_MOISTURE_PIN);
  return constrain(map(raw, SOIL_DRY_READING, SOIL_WET_READING, 0, 100), 0, 100);
}

void sendSensorData(int soilMoisture) {
  HTTPClient http;
  String url = String(API_BASE_URL) + "/api/terrains/updateSensorData/" + SPACE_ID
             + "?terrain_count=" + terrainCount
             + "&soilMoisture=" + soilMoisture
             + "&gym_count=" + gymCount;

  http.begin(url);
  http.addHeader("X-Device-Key", DEVICE_KEY);
  int status = http.POST("");

  if (status == 200) {
    Serial.printf("OK  terrain=%d gym=%d sol=%d%%\n", terrainCount, gymCount, soilMoisture);
  } else {
    Serial.printf("Erreur HTTP %d : %s\n", status, http.getString().c_str());
  }
  http.end();
}

void setup() {
  Serial.begin(115200);
  pinMode(PIR_TERRAIN_ENTRY, INPUT);
  pinMode(PIR_TERRAIN_EXIT, INPUT);
  pinMode(PIR_GYM_ENTRY, INPUT);
  pinMode(PIR_GYM_EXIT, INPUT);
  connectWifi();
}

void loop() {
  // Counting runs continuously; sending is non-blocking so no passage is missed while waiting.
  if (risingEdge(PIR_TERRAIN_ENTRY, lastTerrainEntry) && terrainCount < TERRAIN_CAPACITY) terrainCount++;
  if (risingEdge(PIR_TERRAIN_EXIT, lastTerrainExit) && terrainCount > 0) terrainCount--;
  if (risingEdge(PIR_GYM_ENTRY, lastGymEntry) && gymCount < GYM_CAPACITY) gymCount++;
  if (risingEdge(PIR_GYM_EXIT, lastGymExit) && gymCount > 0) gymCount--;

  if (millis() - lastSend >= SEND_INTERVAL_MS) {
    lastSend = millis();
    if (WiFi.status() == WL_CONNECTED) {
      sendSensorData(readSoilMoisturePercent());
    } else {
      Serial.println("Wi-Fi perdu, reconnexion...");
      connectWifi();
    }
  }

  delay(20);
}
