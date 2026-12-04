const express = require('express');
const cors = require('cors');
require('dotenv').config();

const apiRoutes = require('./src/routes/apiRoutes');

const app = express();
const PORT = process.env.PORT || 5000;

app.use(cors());
app.use(express.json());

// API Routes
app.use('/api/v1', apiRoutes);

app.get('/', (req, res) => {
    res.json({
        system: "Valencia City Online Permit Management System API",
        status: "Active",
        lgu: "Valencia City, Bukidnon",
        version: "1.0.0"
    });
});

app.listen(PORT, () => {
    console.log(`Valencia Permit Backend API listening on port ${PORT}`);
});
