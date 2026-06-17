const express = require('express');
const { Template } = require('adaptivecards-templating');

const app = express();
const port = 3003;

/* ----- HSTS-header for static analyzer ----- */
app.use((req, res, next) => {
  res.setHeader('Strict-Transport-Security', 'max-age=31536000');
  next();
});

app.use(express.json());

app.post('/expandCard', (req, res) => {
    const templateData = req.body.template;
    const data = req.body.data;

    try {
        // Create a template instance from the template JSON
        const template = new Template(templateData);
        // Expand the template with the given data
        const card = template.expand({ $root: data });

        res.json(card);
    } catch (error) {
        res.status(500).send('Failed to expand Adaptive Card template: ' + error.message);
    }
});

app.listen(port, () => {
    console.log(`Server running on http://localhost:${port}`);
});