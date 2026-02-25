#include <WiFi.h>
#include <WebServer.h>
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#include <BLE2902.h>
#include "webpage.h"

// ================= ACCESS POINT =================
const char* ssid = "E-Bike";
const char* password = "rogerled50";

// ================= PIN DEFINITIONS =================
#define BAT_IN1 4
#define BAT_IN2 5
#define BAT_SW_LOCKED 2
#define BAT_SW_UNLOCKED 3

#define WH_IN1 6
#define WH_IN2 7
#define WH_SW_LOCKED 8
#define WH_SW_UNLOCKED 9

WebServer server(80);

// ================= PWM =================
const int pwmFreq = 1000;
const int pwmResolution = 8;

const int batCh1 = 0;
const int batCh2 = 1;
const int whCh1  = 2;
const int whCh2  = 3;

// ================= BLE UUID =================
#define SERVICE_UUID        "4fafc201-1fb5-459e-8fcc-c5c9c331914b"
#define CHARACTERISTIC_UUID "beb5483e-36e1-4688-b7f5-ea07361b26a8"

BLECharacteristic* pCharacteristic;

// =====================================================
// MOTOR CONTROL
// =====================================================

void stopBattery() {
  ledcWrite(batCh1, 0);
  ledcWrite(batCh2, 0);
}

void stopWheel() {
  ledcWrite(whCh1, 0);
  ledcWrite(whCh2, 0);
}

void batteryLock() {
  ledcWrite(batCh1, 200);
  ledcWrite(batCh2, 0);
}

void batteryUnlock() {
  ledcWrite(batCh1, 0);
  ledcWrite(batCh2, 200);
}

void wheelLock() {
  ledcWrite(whCh1, 200);
  ledcWrite(whCh2, 0);
}

void wheelUnlock() {
  ledcWrite(whCh1, 0);
  ledcWrite(whCh2, 200);
}

// =====================================================
// STATE
// =====================================================

String batteryState() {
  if (digitalRead(BAT_SW_LOCKED) == LOW) return "BLOCCATO";
  if (digitalRead(BAT_SW_UNLOCKED) == LOW) return "SBLOCCATO";
  return "IN MOVIMENTO";
}

String wheelState() {
  if (digitalRead(WH_SW_LOCKED) == LOW) return "BLOCCATO";
  if (digitalRead(WH_SW_UNLOCKED) == LOW) return "SBLOCCATO";
  return "IN MOVIMENTO";
}

String fullStatus() {
  return "BAT:" + batteryState() + " | WH:" + wheelState();
}

// =====================================================
// BLE CALLBACK
// =====================================================

class MyCallbacks : public BLECharacteristicCallbacks {
  void onWrite(BLECharacteristic *pChar) {

    String cmd = String(pChar->getValue().c_str());
    cmd.trim();

    if (cmd == "BAT_LOCK") batteryLock();
    else if (cmd == "BAT_UNLOCK") batteryUnlock();
    else if (cmd == "WH_LOCK") wheelLock();
    else if (cmd == "WH_UNLOCK") wheelUnlock();

    if (cmd == "STATUS") {
      pChar->setValue(fullStatus().c_str());
      pChar->notify();
    }
  }
};

// =====================================================
// WIFI HANDLERS
// =====================================================

void handleRoot() {
  server.send_P(200, "text/html", webpage);
}

void handleStateBattery() {
  server.send(200, "text/plain", batteryState());
}

void handleStateWheel() {
  server.send(200, "text/plain", wheelState());
}

void handleLockBattery() {
  batteryLock();
  delay(2000);
  stopBattery();
  server.send(200, "text/plain", "OK");
}

void handleUnlockBattery() {
  batteryUnlock();
  delay(2000);
  stopBattery();
  server.send(200, "text/plain", "OK");
}

void handleLockWheel() {
  wheelLock();
  delay(2000);
  stopWheel();
  server.send(200, "text/plain", "OK");
}

void handleUnlockWheel() {
  wheelUnlock();
  delay(2000);
  stopWheel();
  server.send(200, "text/plain", "OK");
}

// =====================================================
// SETUP
// =====================================================

void setup() {

  Serial.begin(115200);

  pinMode(BAT_SW_LOCKED, INPUT_PULLUP);
  pinMode(BAT_SW_UNLOCKED, INPUT_PULLUP);
  pinMode(WH_SW_LOCKED, INPUT_PULLUP);
  pinMode(WH_SW_UNLOCKED, INPUT_PULLUP);

  ledcSetup(batCh1, pwmFreq, pwmResolution);
  ledcSetup(batCh2, pwmFreq, pwmResolution);
  ledcSetup(whCh1, pwmFreq, pwmResolution);
  ledcSetup(whCh2, pwmFreq, pwmResolution);

  ledcAttachPin(BAT_IN1, batCh1);
  ledcAttachPin(BAT_IN2, batCh2);
  ledcAttachPin(WH_IN1, whCh1);
  ledcAttachPin(WH_IN2, whCh2);

  stopBattery();
  stopWheel();

  // ================= WIFI AP =================
  WiFi.softAP(ssid, password);
  Serial.println("WiFi AP avviato");
  Serial.println(WiFi.softAPIP());

  server.on("/", handleRoot);

  server.on("/lock_battery", handleLockBattery);
  server.on("/unlock_battery", handleUnlockBattery);
  server.on("/state_battery", handleStateBattery);

  server.on("/lock_wheel", handleLockWheel);
  server.on("/unlock_wheel", handleUnlockWheel);
  server.on("/state_wheel", handleStateWheel);

  server.begin();

  // ================= BLE =================
  BLEDevice::init("E-Bike");
  BLEServer *pServer = BLEDevice::createServer();

  BLEService *pService = pServer->createService(SERVICE_UUID);

  pCharacteristic = pService->createCharacteristic(
                      CHARACTERISTIC_UUID,
                      BLECharacteristic::PROPERTY_READ |
                      BLECharacteristic::PROPERTY_WRITE |
                      BLECharacteristic::PROPERTY_NOTIFY
                    );

  pCharacteristic->addDescriptor(new BLE2902());
  pCharacteristic->setCallbacks(new MyCallbacks());

  pService->start();
  BLEAdvertising *pAdvertising = BLEDevice::getAdvertising();
  pAdvertising->start();

  Serial.println("BLE avviato");
}

void loop() {
  server.handleClient();
}