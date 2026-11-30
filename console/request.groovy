import com.atlassian.jira.component.ComponentAccessor
import com.atlassian.jira.issue.Issue
import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import com.atlassian.sal.api.net.Request

import com.atlassian.sal.api.net.RequestFactory

def requestFactory = ComponentAccessor.getOSGiComponentInstanceOfType(RequestFactory)

def requestBody = [
	sender: "sender_id",
	receiver: "chat_id",
	message: "text",
	format: "markdown"
]

def jsonBody = JsonOutput.toJson(requestBody)

def url = "https://server.com/api/send"

Request request = requestFactory.createRequest(Request.MethodType.POST, url)

request.addHeader("Content-Type", "application/json")
request.setRequestBody(jsonBody)

def host = new URL(url).getHost()
request.addBasicAuthentication(host, username, password)

// log.warn(requestBody)

def check = 0
def okValue = false


    while(check !=8 && okValue == false) {
        check+=1
        try {
            def response = request.execute() // попытка запроса

            def json = new JsonSlurper().parseText(response)
            // log.warn(json)
            okValue = json['ok']

            check = 8
        }
        catch(Exception e) {
            }
    }

