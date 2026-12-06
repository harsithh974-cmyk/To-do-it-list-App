const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 8765;
const HOST = '127.0.0.1';
const INDEX_PATH = path.join(__dirname, 'index.html');
const DATA_PATH = path.join(__dirname, 'taskflow-data.json');

function buildDefaultData() {
    const now = Date.now();
    const todayAt = (h, m) => {
        const d = new Date(now);
        d.setHours(h, m, 0, 0);
        return d.getTime();
    };
    const addDaysAt = (days, h, m) => {
        const d = new Date(now);
        d.setDate(d.getDate() + days);
        d.setHours(h, m, 0, 0);
        return d.getTime();
    };

    return {
        nextId: 7,
        settings: {
            userName: 'Alex',
            defaultPriority: 'MEDIUM',
            defaultCategory: 'WORK',
            sortOrder: 'DUE_DATE',
            remindersEnabled: true,
            showCompletedOnDashboard: false,
            darkTheme: false
        },
        tasks: [
            {
                id: 1,
                title: 'Finalize Q3 product roadmap deck',
                description: 'Review sprint deliverables, KPI targets, and stakeholder slides before leadership sync.',
                priority: 'HIGH',
                category: 'WORK',
                dueDateMillis: todayAt(17, 30),
                reminderEnabled: true,
                completed: false,
                createdAtMillis: now - 50000,
                completedAtMillis: 0
            },
            {
                id: 2,
                title: '45-minute evening strength & mobility',
                description: 'Warm-up, kettlebell circuit, and core stretch routine.',
                priority: 'MEDIUM',
                category: 'HEALTH',
                dueDateMillis: todayAt(19, 30),
                reminderEnabled: false,
                completed: false,
                createdAtMillis: now - 40000,
                completedAtMillis: 0
            },
            {
                id: 3,
                title: 'Pay monthly cloud & domain invoices',
                description: 'Verify billing receipts and archive PDFs for accounting.',
                priority: 'HIGH',
                category: 'FINANCE',
                dueDateMillis: addDaysAt(-1, 14, 0),
                reminderEnabled: false,
                completed: false,
                createdAtMillis: now - 30000,
                completedAtMillis: 0
            },
            {
                id: 4,
                title: 'Read 2 chapters of Clean Architecture',
                description: 'Take notes on dependency inversion and repository boundaries.',
                priority: 'LOW',
                category: 'STUDY',
                dueDateMillis: addDaysAt(1, 20, 0),
                reminderEnabled: false,
                completed: false,
                createdAtMillis: now - 20000,
                completedAtMillis: 0
            },
            {
                id: 5,
                title: 'Pick up fresh coffee beans & groceries',
                description: 'Oat milk, espresso roast, avocados, and sparkling water.',
                priority: 'LOW',
                category: 'SHOPPING',
                dueDateMillis: addDaysAt(2, 18, 0),
                reminderEnabled: false,
                completed: false,
                createdAtMillis: now - 10000,
                completedAtMillis: 0
            },
            {
                id: 6,
                title: 'Morning inbox zero & calendar triage',
                description: 'Cleared priority emails and scheduled design review.',
                priority: 'MEDIUM',
                category: 'WORK',
                dueDateMillis: todayAt(10, 0),
                reminderEnabled: false,
                completed: true,
                createdAtMillis: now - 60000,
                completedAtMillis: now - 3600000
            }
        ]
    };
}

function readData() {
    try {
        if (!fs.existsSync(DATA_PATH)) {
            const initial = buildDefaultData();
            fs.writeFileSync(DATA_PATH, JSON.stringify(initial, null, 2), 'utf8');
            return initial;
        }
        return JSON.parse(fs.readFileSync(DATA_PATH, 'utf8'));
    } catch (err) {
        return buildDefaultData();
    }
}

function writeData(data) {
    fs.writeFileSync(DATA_PATH, JSON.stringify(data, null, 2), 'utf8');
}

const server = http.createServer((req, res) => {
    const urlPath = (req.url || '/').split('?')[0];

    if (req.method === 'GET' && urlPath === '/') {
        const html = fs.readFileSync(INDEX_PATH, 'utf8');
        res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
        res.end(html);
        return;
    }

    if (req.method === 'GET' && urlPath === '/api/state') {
        const data = readData();
        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify(data));
        return;
    }

    if (req.method === 'PUT' && urlPath === '/api/state') {
        let body = '';
        req.on('data', chunk => {
            body += chunk;
            if (body.length > 2 * 1024 * 1024) {
                req.destroy();
            }
        });
        req.on('end', () => {
            try {
                const parsed = JSON.parse(body);
                writeData(parsed);
                res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
                res.end(JSON.stringify({ ok: true }));
            } catch (err) {
                res.writeHead(400, { 'Content-Type': 'application/json' });
                res.end(JSON.stringify({ error: 'Invalid JSON payload' }));
            }
        });
        return;
    }

    if (req.method === 'POST' && urlPath === '/api/reset-sample') {
        const sample = buildDefaultData();
        writeData(sample);
        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
        res.end(JSON.stringify(sample));
        return;
    }

    res.writeHead(404, { 'Content-Type': 'text/plain' });
    res.end('Not Found');
});

server.listen(PORT, () => {
    console.log(`TaskFlow Preview running at http://localhost:${PORT}`);
});
