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
          <#-- success + optional issueId interpolation -->
          <#if issueId?? && issueId?has_content>
            <#assign message = (i18n['support.issue.success'])?replace('{0}', '**' + issueId + '**')>
            <#if supportAvailable?? && !supportAvailable>
                <#assign message = message + " " + i18n["support.no.available"]>
            </#if>
            {
              "type": "TextBlock",
              "text": "${message}",
              "wrap": true
            }<#if (i18n['support.notify.status'])??>,</#if>
          </#if>
          <#if (i18n['support.notify.status'])??>
            {
              "type": "TextBlock",
              "text": "${(i18n['support.notify.status'])}",
              "wrap": true
            }<#if (i18n['support.forward.note'])??>,</#if>
          </#if>
          <#if (i18n['support.forward.note'])?? && botName?? && botName?has_content>
            {
              "type": "TextBlock",
              "spacing": "Medium",
              "text": "${(i18n['support.forward.note'])?replace('{0}', botName)}",
              "wrap": true,
              "isSubtle": true
            },
            {
              "type": "TextBlock",
              "text": "${(i18n['teams.reminder'])?replace('{0}', botName)}",
              "weight": "Bolder",
              "wrap": true
            }
          </#if>
        ]
      }
    }
  ]
}
