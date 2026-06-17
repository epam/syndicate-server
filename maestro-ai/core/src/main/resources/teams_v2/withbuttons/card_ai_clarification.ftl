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
            "text": "${(i18n['assistant.response'])}",
            "weight": "Bolder",
            "wrap": true
          },
          {
            "type": "TextBlock",
            "text": "${(i18n['support.clarification.message'])}",
            "wrap": true
          },
          {
             "type": "Input.Text",
             "id": "select",
             "label": "${(i18n['task.comment.label'])}",
             "placeholder": "${(i18n['task.comment.placeholder'])}",
             "isMultiline": true,
             "maxLength": 4000,
             "isRequired": true,
             "errorMessage": "${(i18n['task.comment.required'])}",
             "regex": "^[\\s\\S]{10,}$"
           }
          <#if remainder?? && remainder?has_content>,
          {
            "type": "TextBlock",
            "text": "${(i18n['teams.reminder'])?replace('{0}', botName)}",
            "weight": "Bolder",
            "wrap": true
          }
          </#if>
        ],
        "actions": [
          {
            "type": "Action.Submit",
            "title": "${(i18n['button.submit'])}",
            "data": {
              "kind": "user-input",
              "wizardId": "${(wizardId)}",
              "actionId": "${(actionId)}"
            }
          }
        ]
      }
    }
  ]
}
