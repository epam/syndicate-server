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
            <h2 style="margin: 0 0 12px 0; padding: 0;">${i18n["assistant.response"]}</h2>
            <p style="margin: 0 0 16px 0; padding: 0; font-size: 1.25em;">
              <strong>${i18n["tips.try"]}</strong>
            </p>

            <div role="article" style="margin: 0 0 16px 0;">
              ${unescapeJava(response)}
            </div>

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
