import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable

/**
 * TC_KAFKA_02_Consumer_Validate_Event_Payload
 * Peran Katalon: Apache Kafka CONSUMER
 * Mencari pesan JSON spesifik pada Kafka topic berdasarkan GlobalVariable.KAFKA_EXPECTED_FIELD
 * dan GlobalVariable.KAFKA_EXPECTED_VALUE, lalu memvalidasi schema field wajib event.
 *
 * Contoh payload JSON yang diharapkan di topic:
 * {
 *   "eventId": "EVT-2026-0001",
 *   "eventType": "ORDER_CREATED",
 *   "timestamp": "2026-12-14T09:00:00Z",
 *   "data": { "orderId": "ORD-001", "amount": 15000000 }
 * }
 */

String topic = GlobalVariable.KAFKA_TOPIC as String
String expectedField = GlobalVariable.KAFKA_EXPECTED_FIELD as String
String expectedValue = GlobalVariable.KAFKA_EXPECTED_VALUE as String
int pollTimeoutSec = GlobalVariable.KAFKA_POLL_TIMEOUT_SEC as int

Map<String, Object> matchedRecord = CustomKeywords.'com.qa.kafka.KafkaConsumerHelper.consumeAndFindByField'(
	topic,
	expectedField,
	expectedValue,
	pollTimeoutSec
)

assert matchedRecord != null : "Event dengan ${expectedField}='${expectedValue}' tidak ditemukan pada topic '${topic}' dalam ${pollTimeoutSec} detik."

// Validasi struktur schema JSON wajib pada event yang ditemukan
List<String> requiredFields = ['eventId', 'eventType', 'timestamp', 'data']
Map<String, Object> payload = CustomKeywords.'com.qa.kafka.KafkaConsumerHelper.validateJsonPayload'(
	matchedRecord.rawValue as String,
	requiredFields
)

assert String.valueOf(payload[expectedField]) == expectedValue : "Nilai field ${expectedField} tidak sesuai ekspektasi."
KeywordUtil.logInfo("[TC_KAFKA_02] Event '${expectedValue}' (eventId=${payload.eventId}) tervalidasi dari partition=${matchedRecord.partition}, offset=${matchedRecord.offset}.")
