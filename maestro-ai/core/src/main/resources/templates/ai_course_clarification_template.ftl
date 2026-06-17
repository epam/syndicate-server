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
                <span>${i18n["course.clarification.first"]} <strong>${i18n["course.clarification.middle"]}</strong>${i18n["course.clarification.end"]}</span>
              </p>

              <h3 style="margin: 12px 0 8px 0;">${i18n["courses.available"]}</h3>

              <#assign runs = (courseRelatedToRun)![] />
              <#if runs?? && (runs?size > 0)>
                <#assign runsSorted = runs?sort_by("courseName") />
                <ul style="margin: 0 0 12px 22px; padding: 0;">
                  <#list runsSorted as c>
                    <#if c??>
                      <li>
                        <strong>${((c.courseId)!?string)?html}</strong>: ${((c.courseName)!)?html}
                      </li>
                    </#if>
                  </#list>
                </ul>
              <#else>
                <em>${i18n["courses.none"]}</em>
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