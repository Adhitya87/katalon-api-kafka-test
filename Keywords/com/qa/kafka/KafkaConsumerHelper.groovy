package com.qa.kafka

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.util.KeywordUtil
import groovy.json.JsonSlurper
import internal.GlobalVariable
import java.time.Duration
import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.common.serialization.StringDeserializer

/**
 * Custom Keyword untuk pengujian Apache Kafka di mana Katalon bertindak sebagai Consumer.
 * Menggunakan org.apache.kafka:kafka-clients (dikelola melalui build.gradle -> Drivers/).
 */
class KafkaConsumerHelper {

	/**
	 * Membangun instance KafkaConsumer<String, String> berdasarkan konfigurasi Execution Profile.
	 */
	@Keyword
	KafkaConsumer<String, String> createConsumer(
		String bootstrapServers = GlobalVariable.KAFKA_BOOTSTRAP_SERVERS as String,
		String groupId = GlobalVariable.KAFKA_GROUP_ID as String,
		String autoOffsetReset = GlobalVariable.KAFKA_AUTO_OFFSET_RESET as String
	) {
		Properties props = new Properties()
		props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers)
		props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId)
		props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName())
		props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName())
		props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, autoOffsetReset)
		props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, 'true')
		props.put(ConsumerConfig.SESSION_TIMEOUT_MS_CONFIG, '15000')

		String securityProtocol = (GlobalVariable.KAFKA_SECURITY_PROTOCOL ?: 'PLAINTEXT').toString().trim()
		if (securityProtocol && securityProtocol != 'PLAINTEXT') {
			props.put('security.protocol', securityProtocol)
		}

		String saslMechanism = (GlobalVariable.KAFKA_SASL_MECHANISM ?: '').toString().trim()
		String saslJaas = (GlobalVariable.KAFKA_SASL_JAAS_CONFIG ?: '').toString().trim()
		if (saslMechanism && saslJaas) {
			props.put('sasl.mechanism', saslMechanism)
			props.put('sasl.jaas.config', saslJaas)
		}

		KeywordUtil.logInfo("[KAFKA CONSUMER] Inisialisasi consumer -> brokers='${bootstrapServers}', groupId='${groupId}', offset='${autoOffsetReset}'")
		return new KafkaConsumer<String, String>(props)
	}

	/**
	 * Mengonsumsi sejumlah pesan dari Kafka topic hingga maxMessages tercapai atau timeoutSeconds habis.
	 */
	@Keyword
	List<Map<String, Object>> consumeMessages(
		String topic = GlobalVariable.KAFKA_TOPIC as String,
		int maxMessages = (GlobalVariable.KAFKA_MAX_MESSAGES as int),
		int timeoutSeconds = (GlobalVariable.KAFKA_POLL_TIMEOUT_SEC as int)
	) {
		String uniqueGroupId = "${GlobalVariable.KAFKA_GROUP_ID}-${System.currentTimeMillis()}"
		KafkaConsumer<String, String> consumer = createConsumer(
			GlobalVariable.KAFKA_BOOTSTRAP_SERVERS as String,
			uniqueGroupId,
			GlobalVariable.KAFKA_AUTO_OFFSET_RESET as String
		)

		List<Map<String, Object>> collected = []
		long deadlineMs = System.currentTimeMillis() + (timeoutSeconds * 1000L)

		try {
			consumer.subscribe(Collections.singletonList(topic))
			KeywordUtil.logInfo("[KAFKA CONSUMER] Subscribe ke topic='${topic}' (maxMessages=${maxMessages}, timeout=${timeoutSeconds}s)")

			while (System.currentTimeMillis() < deadlineMs && collected.size() < maxMessages) {
				ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000))
				for (ConsumerRecord<String, String> rec : records) {
					Map<String, Object> item = [
						topic     : rec.topic(),
						partition : rec.partition(),
						offset    : rec.offset(),
						timestamp : rec.timestamp(),
						key       : rec.key(),
						value     : rec.value()
					]
					collected.add(item)
					KeywordUtil.logInfo("[KAFKA CONSUMER] Diterima -> partition=${rec.partition()}, offset=${rec.offset()}, key=${rec.key()}")

					if (collected.size() >= maxMessages) {
						break
					}
				}
			}
		} finally {
			consumer.close(Duration.ofSeconds(5))
			KeywordUtil.logInfo("[KAFKA CONSUMER] Consumer ditutup. Total pesan terkonsumsi: ${collected.size()}")
		}

		return collected
	}

	/**
	 * Mengonsumsi pesan JSON dari Kafka topic dan mencari pesan yang memiliki fieldName == expectedValue.
	 */
	@Keyword
	Map<String, Object> consumeAndFindByField(
		String topic,
		String fieldName,
		String expectedValue,
		int timeoutSeconds = (GlobalVariable.KAFKA_POLL_TIMEOUT_SEC as int)
	) {
		String uniqueGroupId = "${GlobalVariable.KAFKA_GROUP_ID}-filter-${System.currentTimeMillis()}"
		KafkaConsumer<String, String> consumer = createConsumer(
			GlobalVariable.KAFKA_BOOTSTRAP_SERVERS as String,
			uniqueGroupId,
			GlobalVariable.KAFKA_AUTO_OFFSET_RESET as String
		)

		JsonSlurper slurper = new JsonSlurper()
		long deadlineMs = System.currentTimeMillis() + (timeoutSeconds * 1000L)

		try {
			consumer.subscribe(Collections.singletonList(topic))
			KeywordUtil.logInfo("[KAFKA CONSUMER] Mencari event di topic='${topic}' dengan ${fieldName}='${expectedValue}' (timeout=${timeoutSeconds}s)")

			while (System.currentTimeMillis() < deadlineMs) {
				ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000))
				for (ConsumerRecord<String, String> rec : records) {
					if (!rec.value()) {
						continue
					}
					try {
						def parsed = slurper.parseText(rec.value())
						if (parsed instanceof Map && String.valueOf(parsed[fieldName]) == expectedValue) {
							KeywordUtil.logInfo("[KAFKA CONSUMER] Event cocok ditemukan pada partition=${rec.partition()}, offset=${rec.offset()}")
							return [
								topic     : rec.topic(),
								partition : rec.partition(),
								offset    : rec.offset(),
								timestamp : rec.timestamp(),
								key       : rec.key(),
								rawValue  : rec.value(),
								payload   : parsed
							]
						}
					} catch (Exception ignored) {
						// Lewati pesan non-JSON saat memfilter event JSON
					}
				}
			}
		} finally {
			consumer.close(Duration.ofSeconds(5))
		}

		return null
	}

	/**
	 * Memvalidasi bahwa payload string merupakan JSON Object yang valid dan memuat seluruh field wajib.
	 */
	@Keyword
	Map<String, Object> validateJsonPayload(String rawJsonValue, List<String> requiredFields) {
		if (!rawJsonValue || rawJsonValue.trim().isEmpty()) {
			KeywordUtil.markFailedAndStop("[KAFKA CONSUMER] Payload pesan Kafka kosong/null.")
		}

		def parsed
		try {
			parsed = new JsonSlurper().parseText(rawJsonValue)
		} catch (Exception e) {
			KeywordUtil.markFailedAndStop("[KAFKA CONSUMER] Payload bukan JSON valid: ${e.message}")
		}

		if (!(parsed instanceof Map)) {
			KeywordUtil.markFailedAndStop("[KAFKA CONSUMER] Payload JSON harus berupa Object, diterima: ${parsed?.getClass()?.simpleName}")
		}

		Map<String, Object> mapPayload = parsed as Map<String, Object>
		List<String> missing = requiredFields.findAll { f -> !mapPayload.containsKey(f) || mapPayload[f] == null }
		if (!missing.isEmpty()) {
			KeywordUtil.markFailedAndStop("[KAFKA CONSUMER] Field wajib tidak ditemukan pada payload Kafka: ${missing}")
		}

		return mapPayload
	}
}
