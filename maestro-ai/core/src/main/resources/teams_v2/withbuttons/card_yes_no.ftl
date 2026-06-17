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
            "spacing": "Small",
            "isSubtle": true,
            "text": "${(i18n['yesno.clarification.first'])} **${(i18n['yesno.clarification.middle'])}** ${(i18n['yesno.clarification.end'])}",
            "wrap": true
          },
          {
            "type": "TextBlock",
            "text": "${(i18n['teams.reminder'])?replace('{0}', botName)}",
            "weight": "Bolder",
            "wrap": true
          }
        ],
        "actions": [
          {
            "type": "Action.Submit",
            "title": "${(i18n['button.yes'])}",
            "data": {
              "kind": "yesno",
              "select": "yes",
              "wizardId": "${(wizardId)}",
              "actionId": "${(actionId)}"
            }
          },
          {
            "type": "Action.Submit",
            "title": "${(i18n['button.no'])}",
            "data": {
              "kind": "yesno",
              "select": "no",
              "wizardId": "${(wizardId)}",
              "actionId": "${(actionId)}"
            }
          }
        ]
      }
    }
  ]
}
