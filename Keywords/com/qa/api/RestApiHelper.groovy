package com.qa.api

import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.annotation.Keyword
import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import groovy.json.JsonSlurper
import internal.GlobalVariable

/**
 * Custom Keyword untuk pengujian RESTful API dengan peran:
 * - Producer : memproduksi / mengirim data baru & pembaruan (POST / PUT / DELETE)
 * - Consumer : mengonsumsi & memvalidasi data dari endpoint REST (GET)
 */
class RestApiHelper {

	/**
	 * [PRODUCER] Mengirim payload baru via HTTP POST dan memvalidasi response 201 Created.
	 */
	@Keyword
	Map<String, Object> produceData(String title, String body, int userId) {
		RequestObject request = findTestObject('REST_API/POST_Create_Order', [
			('baseUrl') : GlobalVariable.API_BASE_URL,
			('title')   : title,
			('body')    : body,
			('userId')  : userId
		])

		ResponseObject response = WS.sendRequest(request)
		verifySla(response, GlobalVariable.API_TIMEOUT_MS as long)
		WS.verifyResponseStatusCode(response, 201)

		Map<String, Object> parsed = parseJsonObject(response.getResponseText())
		verifyRequiredFields(parsed, ['id', 'title', 'body', 'userId'])

		assert parsed.title == title : "Mismatch title: expected '${title}', actual '${parsed.title}'"
		assert parsed.body == body : "Mismatch body: expected '${body}', actual '${parsed.body}'"
		assert (parsed.userId as int) == userId : "Mismatch userId: expected ${userId}, actual ${parsed.userId}"

		KeywordUtil.logInfo("[REST PRODUCER] Berhasil memproduksi data ID=${parsed.id} (${response.getElapsedTime()} ms)")
		return parsed
	}

	/**
	 * [PRODUCER] Memperbarui resource berdasarkan ID via HTTP PUT.
	 */
	@Keyword
	Map<String, Object> updateData(int id, String title, String body, int userId) {
		RequestObject request = findTestObject('REST_API/PUT_Update_Order', [
			('baseUrl') : GlobalVariable.API_BASE_URL,
			('id')      : id,
			('title')   : title,
			('body')    : body,
			('userId')  : userId
		])

		ResponseObject response = WS.sendRequest(request)
		verifySla(response, GlobalVariable.API_TIMEOUT_MS as long)
		WS.verifyResponseStatusCode(response, 200)

		Map<String, Object> parsed = parseJsonObject(response.getResponseText())
		verifyRequiredFields(parsed, ['id', 'title', 'body', 'userId'])
		assert parsed.title == title : "Update title tidak sesuai: ${parsed.title}"

		KeywordUtil.logInfo("[REST PRODUCER] Berhasil memperbarui data ID=${id} (${response.getElapsedTime()} ms)")
		return parsed
	}

	/**
	 * [PRODUCER] Menghapus resource berdasarkan ID via HTTP DELETE.
	 */
	@Keyword
	int deleteData(int id) {
		RequestObject request = findTestObject('REST_API/DELETE_Order', [
			('baseUrl') : GlobalVariable.API_BASE_URL,
			('id')      : id
		])

		ResponseObject response = WS.sendRequest(request)
		verifySla(response, GlobalVariable.API_TIMEOUT_MS as long)
		WS.verifyResponseStatusCodeInRange(response, 200, 204)

		KeywordUtil.logInfo("[REST PRODUCER] Berhasil menghapus data ID=${id} (HTTP ${response.getStatusCode()})")
		return response.getStatusCode()
	}

	/**
	 * [CONSUMER] Mengonsumsi satu resource berdasarkan ID via HTTP GET.
	 */
	@Keyword
	Map<String, Object> consumeDataById(int id) {
		RequestObject request = findTestObject('REST_API/GET_Order_By_Id', [
			('baseUrl') : GlobalVariable.API_BASE_URL,
			('id')      : id
		])

		ResponseObject response = WS.sendRequest(request)
		verifySla(response, GlobalVariable.API_TIMEOUT_MS as long)
		WS.verifyResponseStatusCode(response, 200)

		Map<String, Object> parsed = parseJsonObject(response.getResponseText())
		verifyRequiredFields(parsed, ['id', 'userId', 'title', 'body'])
		assert (parsed.id as int) == id : "ID response (${parsed.id}) tidak sesuai request (${id})"

		KeywordUtil.logInfo("[REST CONSUMER] Berhasil mengonsumsi data ID=${parsed.id}, title='${parsed.title}' (${response.getElapsedTime()} ms)")
		return parsed
	}

	/**
	 * [CONSUMER] Mengonsumsi daftar resource via HTTP GET dan memvalidasi kontrak JSON.
	 */
	@Keyword
	List<Map<String, Object>> consumeAllData() {
		RequestObject request = findTestObject('REST_API/GET_All_Orders', [
			('baseUrl') : GlobalVariable.API_BASE_URL
		])

		ResponseObject response = WS.sendRequest(request)
		verifySla(response, GlobalVariable.API_TIMEOUT_MS as long)
		WS.verifyResponseStatusCode(response, 200)

		def parsed = new JsonSlurper().parseText(response.getResponseText())
		if (!(parsed instanceof List) || parsed.isEmpty()) {
			KeywordUtil.markFailedAndStop("[REST CONSUMER] Response GET list harus berupa JSON Array tidak kosong.")
		}

		List<Map<String, Object>> items = parsed as List<Map<String, Object>>
		verifyRequiredFields(items[0], ['id', 'userId', 'title', 'body'])

		KeywordUtil.logInfo("[REST CONSUMER] Berhasil mengonsumsi ${items.size()} record (${response.getElapsedTime()} ms)")
		return items
	}

	/**
	 * Validasi kelengkapan key wajib pada objek JSON.
	 */
	@Keyword
	void verifyRequiredFields(Map<String, Object> payload, List<String> requiredKeys) {
		List<String> missing = requiredKeys.findAll { key -> !payload.containsKey(key) || payload[key] == null }
		if (!missing.isEmpty()) {
			KeywordUtil.markFailedAndStop("Field wajib tidak ditemukan / null pada JSON response: ${missing}")
		}
	}

	private static Map<String, Object> parseJsonObject(String rawBody) {
		def parsed = new JsonSlurper().parseText(rawBody)
		if (!(parsed instanceof Map)) {
			KeywordUtil.markFailedAndStop("Response API bukan JSON Object yang valid: ${rawBody}")
		}
		return parsed as Map<String, Object>
	}

	private static void verifySla(ResponseObject response, long maxElapsedMs) {
		long elapsed = response.getElapsedTime()
		if (elapsed > maxElapsedMs) {
			KeywordUtil.markWarning("Response time (${elapsed} ms) melebihi batas SLA (${maxElapsedMs} ms)")
		}
	}
}
