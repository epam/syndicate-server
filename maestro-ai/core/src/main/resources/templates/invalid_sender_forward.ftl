<#setting locale="en_US">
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
						<h2 style="margin: 0 0 12px 0; padding: 0;">${i18n["invalid.email.failed"]}</h2>
						<p style="margin: 0 0 20px 0; padding: 0;">
							${i18n["invalid.email.details"]}
						</p>

						<table role="presentation" cellpadding="0" cellspacing="0" border="0" width="100%" style="border-collapse: collapse; margin: 0 0 16px 0;">
							<tbody>
								<tr>
									<td style="padding: 4px 0; width: 120px; font-weight: bold;">${i18n["invalid.email.subject"]}</td>
									<td style="padding: 4px 0;">${originalSubject?html}</td>
								</tr>
								<tr>
									<td style="padding: 4px 0; width: 120px; font-weight: bold;">${i18n["invalid.email.from"]}</td>
									<td style="padding: 4px 0;">${originalFrom?html}</td>
								</tr>
								<tr>
									<td style="padding: 4px 0; width: 120px; font-weight: bold;">${i18n["invalid.email.reason"]}</td>
									<td style="padding: 4px 0;">${reason?html}</td>
								</tr>
							</tbody>
						</table>

						<#if details?? && details?has_content>
							<h3 style="margin: 16px 0 8px 0; padding: 0;">${i18n["invalid.email.errorlog"]}</h3>
							<pre style="background:#F2F2F2; border:1px solid #CCCCCC; padding:12px; overflow:auto; font-size: 11pt; line-height: 1.4;">
${details?html}
							</pre>
						</#if>

						<p style="margin: 16px 0 0 0; padding: 0;">
							${i18n["invalid.email.check"]}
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