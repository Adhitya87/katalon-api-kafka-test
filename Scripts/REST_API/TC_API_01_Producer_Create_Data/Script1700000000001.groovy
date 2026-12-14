import com.kms.katalon.core.configuration.RunConfiguration
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable

/**
 * TC_API_01_Producer_Create_Data
 * Peran Katalon: RESTful API PRODUCER
 * Membaca dataset CSV lokal (Data Files/api_producer_dataset.csv), mengirim payload baru
 * via HTTP POST, memvalidasi HTTP 201 + kontrak response, dan menyimpan ID terakhir.
 */

File datasetFile = new File(RunConfiguration.getProjectDir(), 'Data Files/api_producer_dataset.csv')
assert datasetFile.exists() : "Dataset CSV tidak ditemukan di ${datasetFile.absolutePath}"

List<String> lines = datasetFile.readLines('UTF-8').findAll { it.trim() }
assert lines.size() > 1 : 'Dataset CSV minimal harus memiliki 1 baris data selain header'

// Ambil baris data (lewati header)
List<Map<String, Object>> producedRecords = []
lines.tail().each { String line ->
	List<String> cols = line.split(',', 3).collect { it.trim() }
	int userId = cols[0] as int
	String title = cols[1]
	String body = cols[2]

	Map<String, Object> created = CustomKeywords.'com.qa.api.RestApiHelper.produceData'(title, body, userId)
	assert created.id != null : 'Field id wajib dikembalikan oleh API Producer'
	producedRecords.add(created)
}

GlobalVariable.LAST_CREATED_ID = producedRecords.last().id
KeywordUtil.logInfo("[TC_API_01] Total data diproduksi: ${producedRecords.size()} | LAST_CREATED_ID=${GlobalVariable.LAST_CREATED_ID}")
