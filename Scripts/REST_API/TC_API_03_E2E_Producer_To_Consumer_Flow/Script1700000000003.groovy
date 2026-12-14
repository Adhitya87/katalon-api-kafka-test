import static com.kms.katalon.core.testobject.ObjectRepository.findTestObject

import com.kms.katalon.core.testobject.RequestObject
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.util.KeywordUtil
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import internal.GlobalVariable

/**
 * TC_API_03_E2E_Producer_To_Consumer_Flow
 * Alur End-to-End:
 * 1. Producer (POST)   -> membuat resource baru
 * 2. Producer (PUT)    -> memperbarui resource
 * 3. Consumer (GET)    -> mengonsumsi resource & validasi kontrak
 * 4. Producer (DELETE) -> membersihkan resource
 * 5. Consumer Negative -> memastikan ID non-existent ditolak 404
 */

// 1. Producer: Create
String uniqueTitle = "E2E Order ${System.currentTimeMillis()}"
Map<String, Object> created = CustomKeywords.'com.qa.api.RestApiHelper.produceData'(
	uniqueTitle,
	'End-to-end producer payload from Katalon Studio',
	201
)
assert created.id != null

// 2. Producer: Update (gunakan ID 1 jika target adalah mock API seperti JSONPlaceholder yang tidak persist ID baru)
int targetId = (GlobalVariable.API_BASE_URL.toString().contains('jsonplaceholder.typicode.com')) ? 1 : (created.id as int)
Map<String, Object> updated = CustomKeywords.'com.qa.api.RestApiHelper.updateData'(
	targetId,
	"${uniqueTitle} - UPDATED",
	'Updated payload body',
	201
)
assert updated.title.toString().contains('UPDATED')

// 3. Consumer: Read detail
Map<String, Object> consumed = CustomKeywords.'com.qa.api.RestApiHelper.consumeDataById'(targetId)
assert (consumed.id as int) == targetId

// 4. Producer: Delete
int deleteStatus = CustomKeywords.'com.qa.api.RestApiHelper.deleteData'(targetId)
assert deleteStatus >= 200 && deleteStatus <= 204

// 5. Negative Consumer Check: Invalid ID -> 404 Not Found
RequestObject invalidReq = findTestObject('REST_API/GET_Order_By_Id', [
	('baseUrl') : GlobalVariable.API_BASE_URL,
	('id')      : 999999999
])
ResponseObject invalidRes = WS.sendRequest(invalidReq)
WS.verifyResponseStatusCode(invalidRes, 404)

KeywordUtil.logInfo('[TC_API_03] E2E RESTful API Producer -> Consumer & Negative 404 PASSED.')
