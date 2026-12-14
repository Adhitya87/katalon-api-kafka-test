# Katalon Studio — RESTful API (Producer & Consumer) & Apache Kafka Consumer

Proyek otomasi pengujian menggunakan **Katalon Studio** yang memuat:
1. **Pengujian RESTful API** di mana Katalon berperan sebagai **Producer** (`POST`, `PUT`, `DELETE`) dan **Consumer** (`GET` list & detail) dengan validasi status HTTP, response time SLA, kontrak JSON, dan dataset CSV.
2. **Pengujian Apache Kafka** di mana Katalon bertindak sebagai **Consumer** menggunakan `org.apache.kafka:kafka-clients` untuk melakukan subscribe topic, polling pesan, validasi metadata (`partition`, `offset`, `timestamp`), serta validasi schema payload JSON event.

---

## Struktur Project

```text
Katalon_API_Kafka_Test/
├── Katalon_API_Kafka_Test.prj
├── build.gradle
├── Data Files/
│   └── api_producer_dataset.csv
├── Drivers/
│   └── .gitkeep                       # Output JAR dari `gradle katalonCopyDependencies`
├── Keywords/
│   └── com/qa/
│       ├── api/RestApiHelper.groovy   # Keyword REST API Producer & Consumer
│       └── kafka/KafkaConsumerHelper.groovy # Keyword Apache Kafka Consumer
├── Object Repository/
│   └── REST_API/
│       ├── POST_Create_Order.rs       # Producer: Create
│       ├── PUT_Update_Order.rs        # Producer: Update
│       ├── DELETE_Order.rs            # Producer: Delete
│       ├── GET_All_Orders.rs          # Consumer: List
│       └── GET_Order_By_Id.rs         # Consumer: Detail by ID
├── Profiles/
│   ├── default.glbl                   # Profile default (API & Kafka GlobalVariables)
│   └── staging.glbl                   # Contoh profile staging
├── Scripts/ & Test Cases/
│   ├── REST_API/
│   │   ├── TC_API_01_Producer_Create_Data
│   │   ├── TC_API_02_Consumer_Get_Data
│   │   └── TC_API_03_E2E_Producer_To_Consumer_Flow
│   └── Kafka/
│       ├── TC_KAFKA_01_Consumer_Read_Messages
│       └── TC_KAFKA_02_Consumer_Validate_Event_Payload
└── Test Suites/
    ├── TS_API_And_Kafka_Regression.ts
    └── TS_API_And_Kafka_Regression.groovy
```

---

## Prasyarat & Setup Dependency Kafka

1. **Katalon Studio** (v9.x / v10.x) dan **JDK 17** (atau JDK bawaan Katalon).
2. **Gradle** (untuk mengunduh `kafka-clients` ke folder `Drivers/`):
   ```bash
   gradle katalonCopyDependencies
   ```
   > Alternatif manual tanpa Gradle: unduh `kafka-clients-3.7.0.jar` dan `slf4j-simple-2.0.12.jar` dari Maven Central lalu salin ke folder `Drivers/`, kemudian pilih **Project → Refresh** di Katalon Studio.

---

## Konfigurasi Execution Profile (`Profiles/default.glbl`)

Seluruh parameter endpoint REST API dan broker Kafka dikelola melalui `GlobalVariable`:

| GlobalVariable | Default | Keterangan |
| --- | --- | --- |
| `API_BASE_URL` | `https://jsonplaceholder.typicode.com` | Base URL RESTful API target |
| `API_TIMEOUT_MS` | `5000` | Batas SLA response time REST API (ms) |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Alamat broker Kafka |
| `KAFKA_TOPIC` | `order-events` | Nama topic Kafka yang dikonsumsi |
| `KAFKA_GROUP_ID` | `katalon-qa-consumer-group` | Prefix consumer group ID |
| `KAFKA_AUTO_OFFSET_RESET` | `earliest` | Kebijakan offset (`earliest` / `latest`) |
| `KAFKA_POLL_TIMEOUT_SEC` | `15` | Batas waktu polling consumer (detik) |
| `KAFKA_MAX_MESSAGES` | `10` | Jumlah maksimal pesan yang dibaca per sesi |
| `KAFKA_EXPECTED_FIELD` | `eventType` | Nama field JSON untuk filter event di `TC_KAFKA_02` |
| `KAFKA_EXPECTED_VALUE` | `ORDER_CREATED` | Nilai field JSON yang diharapkan di `TC_KAFKA_02` |
| `KAFKA_SECURITY_PROTOCOL` | `PLAINTEXT` | Protokol keamanan (`PLAINTEXT` / `SASL_SSL`) |

Contoh format pesan JSON pada topic Kafka untuk `TC_KAFKA_02_Consumer_Validate_Event_Payload`:
```json
{
  "eventId": "EVT-2026-0001",
  "eventType": "ORDER_CREATED",
  "timestamp": "2026-12-14T09:00:00Z",
  "data": {
    "orderId": "ORD-2026-001",
    "amount": 15000000
  }
}
```

---

## Cara Menjalankan Pengujian

1. Buka folder `Katalon_API_Kafka_Test` di **Katalon Studio**.
2. Pilih Execution Profile (`default` atau `staging`) dan sesuaikan nilai `API_BASE_URL` / `KAFKA_BOOTSTRAP_SERVERS` / `KAFKA_TOPIC` bila perlu.
3. Jalankan masing-masing Test Case:
   - `Test Cases/REST_API/TC_API_01_Producer_Create_Data`
   - `Test Cases/REST_API/TC_API_02_Consumer_Get_Data`
   - `Test Cases/REST_API/TC_API_03_E2E_Producer_To_Consumer_Flow`
   - `Test Cases/Kafka/TC_KAFKA_01_Consumer_Read_Messages`
   - `Test Cases/Kafka/TC_KAFKA_02_Consumer_Validate_Event_Payload`
4. Atau jalankan seluruh rangkaian sekaligus melalui `Test Suites/TS_API_And_Kafka_Regression`.

---

## Cara Push ke Repository Publik (GitHub / GitLab)

```powershell
cd "Katalon_API_Kafka_Test"
git init
git branch -M main
git add .
git commit -m "feat: add Katalon REST API Producer/Consumer and Kafka Consumer test project"
git remote add origin https://github.com/<USERNAME>/<NAMA_REPO_PUBLIK>.git
git push -u origin main
```
*(Pastikan visibility repository di GitHub/GitLab disetel ke **Public** sesuai instruksi.)*
