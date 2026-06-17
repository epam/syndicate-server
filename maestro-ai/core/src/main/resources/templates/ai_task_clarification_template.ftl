<#setting locale=locale>
<#assign i18n = resourceBundle("i18n.localization")>

<#include "system/shared-resources/styles_v3.ftl">
<#include "system/shared-resources/default_values_v3.ftl">

<html>
  <body style="${body_style}">
    <div align="center">
      <table border="0" cellspacing="0" cellpadding="0" width="80%">
        <tbody>
          <!-- Include Header -->
          <#include "system/shared-resources/header_v3.ftl" />

          <!-- Main Content -->
          <tr class="email-content">
            <td colspan="2" style="${content_style}">
              <#-- Optional error/notice block -->
              <#if error?? && error?has_content>
                <div style="${notice_box_style!'margin: 0 0 12px 0; padding: 8px 12px; border: 1px solid #ddd; border-radius: 6px;'}">
                  ${error?html}
                </div>
              </#if>
              <p style="margin: 0 0 12px 0;">
                <span>${i18n["task.clarification.first"]} <strong>${i18n["task.clarification.middle"]}</strong>${i18n["task.clarification.end"]}</span>
              </p>

              <#if tasksGroupedByType?? && (tasksGroupedByType?size > 0)>
                <#list (tasksGroupedByType?keys?sort) as taskType>
                  <p style="margin: 16px 0 6px 0; font-weight: bold;">
                    ${i18n["task.type"]} <strong>${taskType}</strong>
                  </p>

                  <#assign tasks = (tasksGroupedByType[taskType])![] />
                  <#if !tasks?? || (tasks?size == 0)>
                    <ul style="margin: 0 0 12px 22px; padding: 0;">
                      <li><em>${i18n["task.empty"]}</em></li>
                    </ul>
                  <#else>
                    <ul style="margin: 0 0 12px 22px; padding: 0;">
                      <#list tasks as task>
                        <#if task??>
                          <li>${(task.name)!("(unnamed task)")}</li>
                        </#if>
                      </#list>
                    </ul>
                  </#if>
                </#list>
              <#else>
                <p style="margin: 8px 0;"><em>${i18n["task.none"]}</em></p>
              </#if>
              <p style="margin: 16px 0 0 0; padding: 0;">
                <strong>${(i18n['email.reminder'])?replace('{0}', botName)}</strong>
              </p>
            </td>
          </tr>
          <!-- Include Footer -->
          <#include "system/shared-resources/footer_v3.ftl" />
        </tbody>
      </table>
    </div>
  </body>
</html>
