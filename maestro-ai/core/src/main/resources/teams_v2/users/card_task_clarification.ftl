<#setting locale=locale>
<#assign i18n = resourceBundle("i18n.localization")>

{
  "type": "message",
  "attachments": [
    {
      "contentType": "application/vnd.microsoft.card.adaptive",
      "contentUrl": null,
      "content": {
        "$schema": "http://adaptivecards.io/schemas/adaptive-card.json",
        "type": "AdaptiveCard",
        "version": "1.6",
        "body": [
          {
            "type": "TextBlock",
            "text": "${(i18n['task.clarification.first'])} ${(i18n['task.clarification.middle'])}${(i18n['task.clarification.end'])}",
            "wrap": true
          },
          <#if (tasksGroupedByType)?? && (tasksGroupedByType?size > 0)>
          {
            "type": "Container",
            "items": [
              {
                "type": "TextBlock",
                "text": "${(i18n['task.select.label'])}",
                "wrap": true,
                "spacing": "Small"
              },
              {
                "type": "Container",
                "id": "groupsPanel",
                "isVisible": true,
                "items": [
                  <#list (tasksGroupedByType?keys?sort) as taskType>
                    <#assign tasks = (tasksGroupedByType[taskType])![] />
                    {
                      "type": "Container",
                      "items": [
                        {
                          "type": "TextBlock",
                          "text": "${i18n['task.type']} **${taskType}**",
                          "wrap": true,
                          "spacing": "Medium"
                        }
                        <#assign mdText = "">
                        <#assign isEmpty = (!tasks?? || (tasks?size == 0))>
                        <#if isEmpty>
                          <#assign mdText = i18n['task.empty']>
                        <#else>
                          <#list tasks as task>
                            <#if task??>
                              <#assign mdText = mdText + "- " + ((task.name)!("(unnamed task)")) + "\\n">
                            </#if>
                          </#list>
                        </#if>
                        ,{
                          "type": "TextBlock",
                          "text": "${mdText?trim}",
                          "wrap": true,
                          "spacing": "Small"<#if isEmpty>, "isSubtle": true</#if>
                        }
                      ]
                    }<#sep>,</#sep>
                  </#list>
                ]
              }
            ]
          },
          </#if>
          {
            "type": "TextBlock",
            "text": "${(i18n['teams.reminder'])?replace('{0}', botName)}",
            "weight": "Bolder",
            "wrap": true
          }
        ]
      }
    }
  ]
}
