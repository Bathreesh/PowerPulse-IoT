
## ⚡ PowerPulse

### Hybrid Edge–Cloud Multi-Sensor Energy Monitoring & Protection System

PowerPulse is an IoT-driven energy monitoring and protection system designed to detect unauthorized electricity usage in real time. It combines edge processing using ESP8266 with a cloud-based backend built using Spring Boot and deployed on AWS.

The system continuously monitors voltage and current, performs local edge-level analysis, and synchronizes data with a cloud dashboard for remote supervision and protection.

---

## 📌 Project Overview

Electricity theft and unmonitored power usage lead to financial loss and grid instability. Traditional monitoring systems lack real-time detection and remote accessibility.

PowerPulse addresses this by integrating:

* Multi-sensor energy monitoring
* Edge-level anomaly detection
* Cloud-based analytics
* Real-time web dashboard
* Automated protection mechanisms

This creates a scalable hybrid monitoring architecture suitable for smart grid applications.

---

## 🏗 System Architecture

PowerPulse follows a Hybrid Edge–Cloud Model.

### 1️⃣ Edge Layer – ESP8266

Hardware Components:

* ESP8266 WiFi Module
* ACS712 Current Sensor
* Voltage Sensor Module
* Relay Module
* Buzzer / LED Indicator

Responsibilities:

* Reads voltage and current values
* Calculates instantaneous power
* Performs basic threshold comparison
* Sends structured JSON data to cloud server
* Activates relay/buzzer during theft detection

Edge processing ensures quick response even before cloud confirmation.

---

### 2️⃣ Backend Layer – Spring Boot

Built using:

* Java
* Spring Boot
* Spring Data JPA
* Maven
* MySQL / H2

Responsibilities:

* Exposes REST APIs for IoT device communication
* Stores sensor readings in database
* Runs centralized theft detection logic
* Maintains historical logs
* Serves web dashboard interface

---

### 3️⃣ Cloud Deployment – AWS

Application hosted on:

* Amazon Web Services
* Amazon EC2

Deployment Features:

* Public IP-based access
* Configured security groups
* JAR-based deployment
* Remote global monitoring capability

---

## 🔄 Data Flow

Voltage & Current Sensors
→ ESP8266
→ WiFi Network
→ Internet
→ AWS EC2
→ Spring Boot REST API
→ Database
→ Web Dashboard

Users can monitor:

* Live Voltage
* Live Current
* Real-Time Power
* Theft Status
* Historical Logs

---

## 🧠 Theft Detection Logic

PowerPulse uses a hybrid detection strategy.

1. Edge-Level Detection
   The ESP8266 compares expected and measured current values.

2. Cloud-Level Validation
   The backend verifies abnormal differences using predefined thresholds.

If abnormal deviation exceeds the safe limit:

* Theft status is flagged
* Relay disconnects supply
* Buzzer activates
* Cloud dashboard updates instantly
* Event is logged in database

This layered detection increases reliability and reduces false positives.

---

## 💻 Backend Architecture

### Controller Layer

Handles REST endpoints such as:

* POST /api/energy-data
* GET /api/status

### Service Layer

Contains:

* Power calculation logic
* Threshold evaluation
* Theft detection algorithm
* Alert generation

### Repository Layer

Uses Spring Data JPA for:

* Saving readings
* Fetching historical data
* Database interaction

### Entity Layer

Represents database table fields:

* id
* voltage
* current
* power
* timestamp
* theftStatus

---

## 📦 Build & Run Instructions

### Clone Repository

```bash
git clone https://github.com/your-username/PowerPulse.git
cd PowerPulse
```

### Build Using Maven

```bash
mvn clean package
```

### Run Application

```bash
java -jar target/powerpulse.jar
```

Application runs on:

```
http://localhost:8080
```

If deployed on AWS:

```
http://<your-ec2-public-ip>
```

---

## 🔐 Security Features

* Cloud-based deployment
* Controlled REST API endpoints
* Server-side validation
* Edge-level emergency protection
* Scalable infrastructure

Optional enhancements:

* JWT authentication
* Role-based access control
* HTTPS configuration

---

## 🎯 Key Advantages

* Real-time monitoring
* Hybrid edge–cloud architecture
* Remote accessibility
* Automatic power cutoff
* Reduced manual inspection
* Scalable and cost-effective solution

---

## 🏭 Applications

* Smart grid infrastructure
* Industrial energy monitoring
* Apartment energy management
* Government utility monitoring
* Power distribution protection systems

---

## 🎓 3–4 Minute Viva Summary

PowerPulse is a hybrid edge–cloud energy monitoring and protection system. The ESP8266 collects voltage and current data from the distribution line and performs initial anomaly detection. The data is transmitted to a Spring Boot backend hosted on AWS EC2, where it is stored and analyzed. If abnormal power consumption is detected, the system flags theft, triggers relay cutoff, and updates the web dashboard in real time. This architecture ensures fast local response and centralized cloud monitoring for scalable smart grid protection.

---

## 👤 Author

Bathreesh
GitHub: [https://github.com/Bathreesh](https://github.com/Bathreesh)

