<?xml version="1.0" encoding="UTF-8"?>
<WebServiceRequestEntity>
   <description>REST API Producer - Membuat data baru melalui HTTP POST</description>
   <name>POST_Create_Order</name>
   <tag></tag>
   <elementGuidId>1001a111-1111-4111-8111-111111111101</elementGuidId>
   <selectorMethod>BASIC</selectorMethod>
   <useRalativeImagePath>false</useRalativeImagePath>
   <autoUpdateContent>false</autoUpdateContent>
   <connectionTimeout>10000</connectionTimeout>
   <followRedirects>false</followRedirects>
   <httpBody></httpBody>
   <httpBodyContent>{
  "text": "{\n  \"title\": \"${title}\",\n  \"body\": \"${body}\",\n  \"userId\": ${userId}\n}",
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
      <webElementGuid>1001b111-1111-4111-8111-111111111101</webElementGuid>
   </httpHeaderProperties>
   <httpHeaderProperties>
      <isSelected>true</isSelected>
      <matchCondition>equals</matchCondition>
      <name>Accept</name>
      <type>Main</type>
      <value>application/json</value>
      <webElementGuid>1001b112-1111-4111-8111-111111111101</webElementGuid>
   </httpHeaderProperties>
   <katalonVersion>9.7.2</katalonVersion>
   <maxResponseSize>-1</maxResponseSize>
   <migratedVersion>5.4.1</migratedVersion>
   <restRequestMethod>POST</restRequestMethod>
   <restUrl>${baseUrl}/posts</restUrl>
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
      <id>1001c111-1111-4111-8111-111111111101</id>
      <masked>false</masked>
      <name>baseUrl</name>
   </variables>
   <variables>
      <defaultValue>'Order QA Automation'</defaultValue>
      <description>Judul/nama payload yang diproduksi</description>
      <id>1001c112-1111-4111-8111-111111111101</id>
      <masked>false</masked>
      <name>title</name>
   </variables>
   <variables>
      <defaultValue>'Payload produced by Katalon Studio'</defaultValue>
      <description>Isi payload</description>
      <id>1001c113-1111-4111-8111-111111111101</id>
      <masked>false</masked>
      <name>body</name>
   </variables>
   <variables>
      <defaultValue>101</defaultValue>
      <description>ID user pengirim</description>
      <id>1001c114-1111-4111-8111-111111111101</id>
      <masked>false</masked>
      <name>userId</name>
   </variables>
   <verificationScript>import static org.assertj.core.api.Assertions.*
import com.kms.katalon.core.testobject.ResponseObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import com.kms.katalon.core.webservice.verification.WSResponseManager

ResponseObject response = WSResponseManager.getInstance().getCurrentResponse()
WS.verifyResponseStatusCode(response, 201)
</verificationScript>
   <wsdlAddress></wsdlAddress>
</WebServiceRequestEntity>
