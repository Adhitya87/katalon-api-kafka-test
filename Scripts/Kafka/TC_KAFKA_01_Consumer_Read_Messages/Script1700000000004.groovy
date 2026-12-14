import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable

/**
 * TC_KAFKA_01_Consumer_Read_Messages
 * Peran Katalon: Apache Kafka CONSUMER
 * Subscribe ke GlobalVariable.KAFKA_TOPIC, melakukan polling pesan dalam batas waktu
 * GlobalVariable.KAFKA_POLL_TIMEOUT_SEC, lalu memvalidasi metadata record & isi pesan.
 */

String topic = GlobalVariable.KAFKA_TOPIC as String
int maxMessages = GlobalVariable.KAFKA_MAX_MESSAGES as int
int pollTimeoutSec = GlobalVariable.KAFKA_POLL_TIMEOUT_SEC as int

List<Map<String, Object>> messages = CustomKeywords.'com.qa.kafka.KafkaConsumerHelper.consumeMessages'(
	topic,
	maxMessages,
	pollTimeoutSec
)

assert messages != null && !messages.isEmpty() : "Tidak ada pesan yang diterima dari Kafka topic '${topic}' dalam ${pollTimeoutSec} detik. Pastikan broker '${GlobalVariable.KAFKA_BOOTSTRAP_SERVERS}' aktif dan topic memiliki pesan."

// Validasi metadata setiap pesan yang dikonsumsi
messages.each { Map<String, Object> msg ->
	assert msg.topic == topic : "Topic tidak sesuai: ${msg.topic}"
	assert msg.partition != null && (msg.partition as int) >= 0 : "Partition tidak valid: ${msg.partition}"
	assert msg.offset != null && (msg.offset as long) >= 0L : "Offset tidak valid: ${msg.offset}"
	assert msg.value != null && !msg.value.toString().trim().isEmpty() : "Value pesan pada offset ${msg.offset} kosong"
}

KeywordUtil.logInfo("[TC_KAFKA_01] Berhasil mengonsumsi & memvalidasi ${messages.size()} pesan dari topic '${topic}'.")
