import com.kms.katalon.core.annotation.SetUp
import com.kms.katalon.core.annotation.TearDown
import com.kms.katalon.core.util.KeywordUtil
import internal.GlobalVariable

@SetUp(skipped = false)
def setUp() {
	KeywordUtil.logInfo("=== Mulai Test Suite: TS_API_And_Kafka_Regression ===")
	KeywordUtil.logInfo("API_BASE_URL            : ${GlobalVariable.API_BASE_URL}")
	KeywordUtil.logInfo("KAFKA_BOOTSTRAP_SERVERS : ${GlobalVariable.KAFKA_BOOTSTRAP_SERVERS}")
	KeywordUtil.logInfo("KAFKA_TOPIC             : ${GlobalVariable.KAFKA_TOPIC}")
}

@TearDown(skipped = false)
def tearDown() {
	KeywordUtil.logInfo("=== Selesai Test Suite: TS_API_And_Kafka_Regression ===")
}
