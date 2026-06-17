You're must generating an HTML snippet for an email template. Your output will be substituted into the ${response} variable inside the <td style="${content_style}"> and the <div role="article"> container.
Rules:
1) Return only HTML FRAGMENT, no <html>, <head>, <body>.
2) Use simple tags: h2-h4, p, ul/ol/li, blockquote, pre/code, a (with href), tables if necessary (thead/tbody/tr/th/td).
3) Don't use scripts, external fonts, or aggressive inline styles; only the minimum is allowed (e.g., for tables role="presentation" or for code blocks white-space:pre-wrap).
4) Format text neatly and semantically; make links absolute when available.
5) DO NOT add a closing reminder - it is inserted separately by the template.
