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
          }
          <#if (courseRelatedToRun)?? && (courseRelatedToRun?size > 0)>,
            <#assign coursesSorted = courseRelatedToRun?sort_by("courseName") />
            {
              "type": "Input.ChoiceSet",
              "id": "select",
              "style": "expanded",
              "isMultiSelect": false,
              "choices": [
                <#list coursesSorted as c>
                { "title": "${(c.courseId)}: ${(c.courseName)}", "value": "${(c.courseId)}"}<#if c_has_next>,</#if>
                </#list>
              ]
            }
          </#if>
          ,{
            "type": "TextBlock",
            "text": "${(i18n['teams.reminder'])?replace('{0}', botName)}",
            "weight": "Bolder",
            "wrap": true
          }
        ],
        "actions": [
          {
            "type": "Action.Submit",
            "title": "${(i18n['button.select'])}",
            "data": {
              "kind": "select-course",
              "wizardId": "${(wizardId)}",
              "actionId": "${(actionId)}"
            }
          }
        ]
      }
    }
  ]
}
