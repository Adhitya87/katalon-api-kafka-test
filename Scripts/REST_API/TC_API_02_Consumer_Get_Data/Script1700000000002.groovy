import com.kms.katalon.core.util.KeywordUtil

/**
 * TC_API_02_Consumer_Get_Data
 * Peran Katalon: RESTful API CONSUMER
 * Mengonsumsi seluruh daftar data via HTTP GET lalu mengambil detail record tertentu by ID,
 * serta memvalidasi kelengkapan field & tipe data JSON.
 */

// 1. Consume list of resources
List<Map<String, Object>> allItems = CustomKeywords.'com.qa.api.RestApiHelper.consumeAllData'()
assert allItems.size() > 0 : 'Daftar resource dari API Consumer tidak boleh kosong'

// 2. Consume detail resource pertama berdasarkan ID dari hasil list
int targetId = allItems[0].id as int
Map<String, Object> detail = CustomKeywords.'com.qa.api.RestApiHelper.consumeDataById'(targetId)

assert (detail.id as int) == targetId : 'ID detail harus sama dengan ID dari list'
assert detail.title instanceof String && !detail.title.toString().trim().isEmpty() : 'Title tidak boleh kosong'
assert detail.body instanceof String && !detail.body.toString().trim().isEmpty() : 'Body tidak boleh kosong'

KeywordUtil.logInfo("[TC_API_02] Validasi REST API Consumer selesai untuk ID=${targetId}")
