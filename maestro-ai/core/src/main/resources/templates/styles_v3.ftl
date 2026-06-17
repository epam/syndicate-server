<#-- Default Styles -->
<#assign body_style="margin: 0; padding: 0; font-family: Calibri, sans-serif; background-color: #DDDDDD; border-collapse: collapse; margin: auto;"/>
<#assign link_style="color: #008ACE; text-decoration: none;"/>

<#-- Default Header Styles -->
<#assign header_style="background-color: #303240; color: #FFFFFF; font-size: 16pt; font-weight: bold;"/>
<#assign header_title_style="text-align: left; padding: 20px 80px;"/>
<#assign header_logo_style="text-align: right; padding: 20px 80px;"/>
<#assign header_logo_image_style="width: 148px; height: 36px;"/>

<#-- Default General Content Styles -->
<#assign content_style="background-color: #FFFFFF; font-size: 12pt; color: #1D1E26; padding: 40px 80px;"/>

<#-- Default Footer Styles -->
<#assign footer_style="background-color: #303240; font-size: 10pt; color: #ACAFBF; text-align: center; padding: 20px 40px;"/>





<#-- Hackathon Theme Customization -->
<#if theme?? && theme == "hackathon">
  <#assign link_style="color: #FF5722; text-decoration: underline;" />
</#if>