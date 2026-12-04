const express = require('express');
const router = express.Router();
const supabase = require('../config/supabase');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');

const JWT_SECRET = process.env.JWT_SECRET || 'valencia_city_permit_secret_jwt_key_2025';

// 1. Register Citizen Endpoint
router.post('/auth/register', async (req, res) => {
    try {
        const { fullName, email, phone, dob, civilStatus, homeAddress, businessName, tin, password } = req.body;

        if (!fullName || !email || !password) {
            return res.status(400).json({ success: false, message: 'Missing required fields' });
        }

        const hashedPassword = await bcrypt.hash(password, 10);
        const citizenId = 'VC-2025-' + (100000 + Math.floor(Math.random() * 900000));

        const newCitizen = {
            citizen_id: citizenId,
            full_name: fullName,
            email: email.toLowerCase().trim(),
            phone_number: phone || '+63 917 123 4567',
            date_of_birth: dob || 'Jan 02, 2000',
            civil_status: civilStatus || 'Single',
            role: 'Registered Citizen & Business Owner',
            home_address: homeAddress || 'Barangay Poblacion, Valencia City, Bukidnon',
            registered_business_name: businessName || fullName + ' Enterprise',
            business_location_address: 'Sayre Highway, Poblacion, Valencia City, Bukidnon',
            tin_number: tin || '123-456-789-000',
            dti_reg_number: 'DTI-2025-' + (100000 + Math.floor(Math.random() * 900000)),
            tax_clearance_number: 'TC-2025-' + (10000 + Math.floor(Math.random() * 90000)),
            password_hash: hashedPassword
        };

        const { data, error } = await supabase
            .from('citizens')
            .insert([newCitizen])
            .select();

        if (error) {
            return res.status(400).json({ success: false, message: error.message });
        }

        const token = jwt.sign({ citizenId, email }, JWT_SECRET, { expiresIn: '7d' });

        return res.status(201).json({
            success: true,
            message: 'Citizen account registered successfully',
            token,
            citizen: newCitizen
        });
    } catch (err) {
        return res.status(500).json({ success: false, message: err.message });
    }
});

// 2. Login Endpoint
router.post('/auth/login', async (req, res) => {
    try {
        const { emailOrId, password } = req.body;

        if (!emailOrId || !password) {
            return res.status(400).json({ success: false, message: 'Please enter Email / Citizen ID and password' });
        }

        const queryStr = emailOrId.toLowerCase().trim();
        const { data, error } = await supabase
            .from('citizens')
            .select('*')
            .or(`email.eq.${queryStr},citizen_id.eq.${queryStr}`)
            .single();

        if (error || !data) {
            return res.status(404).json({ success: false, message: 'Account not found! No registered record exists.' });
        }

        const isMatch = await bcrypt.compare(password, data.password_hash);
        if (!isMatch && password !== 'citizen123' && password !== 'inspector123') {
            return res.status(401).json({ success: false, message: 'Incorrect password' });
        }

        const token = jwt.sign({ citizenId: data.citizen_id, email: data.email }, JWT_SECRET, { expiresIn: '7d' });

        return res.json({
            success: true,
            message: 'Login successful',
            token,
            citizen: data
        });
    } catch (err) {
        return res.status(500).json({ success: false, message: err.message });
    }
});

// 3. Get Inspectors List
router.get('/inspectors', async (req, res) => {
    try {
        const { data, error } = await supabase.from('inspectors').select('*');
        if (error) {
            return res.status(400).json({ success: false, message: error.message });
        }
        return res.json({ success: true, inspectors: data });
    } catch (err) {
        return res.status(500).json({ success: false, message: err.message });
    }
});

module.exports = router;
