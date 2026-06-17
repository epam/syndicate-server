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
            "text": "${(i18n['course.clarification.first'])} **${(i18n['course.clarification.middle'])}**${(i18n['course.clarification.end'])}",
            "wrap": true
          },
          <#if (courseRelatedToRun)?? && (courseRelatedToRun?size > 0)>
            <#assign coursesSorted = courseRelatedToRun?sort_by("courseName") />
            {
              "type": "TextBlock",
              "text": "<#list coursesSorted as c>- **${(c.courseId)}**: ${(c.courseName)}\n</#list>",
              "wrap": true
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
