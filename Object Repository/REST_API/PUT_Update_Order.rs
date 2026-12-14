<?xml version="1.0" encoding="UTF-8"?>
<WebServiceRequestEntity>
   <description>REST API Producer - Memperbarui data resource melalui HTTP PUT</description>
   <name>PUT_Update_Order</name>
   <tag></tag>
   <elementGuidId>1004a111-1111-4111-8111-111111111104</elementGuidId>
   <selectorMethod>BASIC</selectorMethod>
   <useRalativeImagePath>false</useRalativeImagePath>
   <autoUpdateContent>false</autoUpdateContent>
   <connectionTimeout>10000</connectionTimeout>
   <followRedirects>false</followRedirects>
   <httpBody></httpBody>
   <httpBodyContent>{
  "text": "{\n  \"id\": ${id},\n  \"title\": \"${title}\",\n  \"body\": \"${body}\",\n  \"userId\": ${userId}\n}",
  "contentType": "application/json",
  "charset": "UTF-8"
}</httpBodyContent>
   <httpBodyType>text</httpBodyType>
   <httpHeaderProperties>
      <isSelected>true</isSelected>
      <matchCondition>equals</matchCondition>
      <name>Content-Type</name>
      <type>Main</type>
      <value>application/json; charset=UTF-8</value>
      <webElementGuid>1004b111-1111-4111-8111-111111111104</webElementGuid>
   </httpHeaderProperties>
   <httpHeaderProperties>
      <isSelected>true</isSelected>
      <matchCondition>equals</matchCondition>
      <name>Accept</name>
      <type>Main</type>
      <value>application/json</value>
      <webElementGuid>1004b112-1111-4111-8111-111111111104</webElementGuid>
   </httpHeaderProperties>
   <katalonVersion>9.7.2</katalonVersion>
   <maxResponseSize>-1</maxResponseSize>
   <migratedVersion>5.4.1</migratedVersion>
   <restRequestMethod>PUT</restRequestMethod>
   <restUrl>${baseUrl}/posts/${id}</restUrl>
   <serviceType>RESTful</serviceType>
   <soapBody></soapBody>
   <soapHeader></soapHeader>
   <soapRequestMethod></soapRequestMethod>
   <soapServiceEndpoint></soapServiceEndpoint>
   <soapServiceFunction></soapServiceFunction>
   <socketTimeout>15000</socketTimeout>
   <useServiceInfoFromWsdl>true</useServiceInfoFromWsdl>
   <variables>
      <defaultValue>GlobalVariable.API_BASE_URL</defaultValue>
      <description>Base URL REST API</description>
      <id>1004c111-1111-4111-8111-111111111104</id>
      <masked>false</masked>
      <name>baseUrl</name>
   </variables>
   <variables>
      <defaultValue>1</defaultValue>
      <description>ID resource yang diperbarui</description>
      <id>1004c112-1111-4111-8111-111111111104</id>
      <masked>false</masked>
      <name>id</name>
   </variables>
   <variables>
      <defaultValue>'Updated Order Title'</defaultValue>
      <description>Judul baru</description>
      <id>1004c113-1111-4111-8111-111111111104</id>
      <masked>false</masked>
      <name>title</name>
   </variables>
   <variables>
      <defaultValue>'Updated payload by Katalon Producer'</defaultValue>
      <description>Body baru</description>
      <id>1004c114-1111-4111-8111-111111111104</id>
      <masked>false</masked>
      <name>body</name>
   </variables>
   <variables>
      <defaultValue>101</defaultValue>
      <description>User ID</description>
      <id>1004c115-1111-4111-8111-111111111104</id>
      <masked>false</masked>
      <name>userId</name>
   </variables>
   <verificationScript>import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webservice.verification.WSResponseManager

ResponseObject response = WSResponseManager.getInstance().getCurrentResponse()
WS.verifyResponseStatusCode(response, 200)
</verificationScript>
   <wsdlAddress></wsdlAddress>
</WebServiceRequestEntity>
