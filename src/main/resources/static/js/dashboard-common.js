/* ====================================================
   PowerPulse — Shared JavaScript Utilities
   ==================================================== */

// ---------- Theme Management ----------
function initTheme() {
    const saved = localStorage.getItem('pp-theme') || 'dark';
    document.documentElement.setAttribute('data-theme', saved);
}

function toggleTheme() {
    const current = document.documentElement.getAttribute('data-theme');
    const next = current === 'dark' ? 'light' : 'dark';
    document.documentElement.setAttribute('data-theme', next);
    localStorage.setItem('pp-theme', next);
}

// ---------- Data Fetching ----------
async function fetchJSON(url) {
    try {
        const res = await fetch(url);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        return await res.json();
    } catch (e) {
        console.error(`Fetch error (${url}):`, e);
        return null;
    }
}

async function postJSON(url, body) {
    try {
        const res = await fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        return await res.json();
    } catch (e) {
        console.error(`Post error (${url}):`, e);
        return null;
    }
}

// ---------- Toast Notifications ----------
function showToast(message, type = 'success') {
    let container = document.querySelector('.toast-container');
    if (!container) {
        container = document.createElement('div');
        container.className = 'toast-container';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    const icons = { success: '✅', error: '❌', warning: '⚠️' };
    toast.innerHTML = `<span>${icons[type] || '📌'}</span><span>${message}</span>`;
    container.appendChild(toast);
    setTimeout(() => {
        toast.style.animation = 'slideOutToast 0.3s forwards';
        setTimeout(() => toast.remove(), 300);
    }, 3000);
}

// ---------- Timestamp Formatting ----------
function formatTimestamp(ts) {
    if (!ts) return 'N/A';
    const d = new Date(ts);
    return d.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit', second: '2-digit' });
}

function formatDateTime(ts) {
    if (!ts) return 'N/A';
    const d = new Date(ts);
    return d.toLocaleString('en-US', {
        month: 'short', day: 'numeric',
        hour: '2-digit', minute: '2-digit', second: '2-digit'
    });
}

// ---------- Chart.js Helpers ----------
function createChartConfig(labels, datasets, yLabel) {
    const isDark = document.documentElement.getAttribute('data-theme') === 'dark';
    const gridColor = isDark ? 'rgba(255,255,255,0.05)' : 'rgba(0,0,0,0.05)';
    const textColor = isDark ? '#94a3b8' : '#6b7280';

    return {
        type: 'line',
        data: { labels, datasets },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            interaction: {
                intersect: false,
                mode: 'index'
            },
            plugins: {
                legend: {
                    labels: { color: textColor, font: { family: 'Inter', weight: '500' }, usePointStyle: true }
                },
                tooltip: {
                    backgroundColor: isDark ? '#1e1e4a' : '#fff',
                    titleColor: isDark ? '#e2e8f0' : '#1a1a2e',
                    bodyColor: isDark ? '#94a3b8' : '#6b7280',
                    borderColor: isDark ? 'rgba(255,255,255,0.1)' : 'rgba(0,0,0,0.1)',
                    borderWidth: 1,
                    cornerRadius: 8,
                    padding: 12,
                    titleFont: { family: 'Inter', weight: '600' },
                    bodyFont: { family: 'Inter' }
                }
            },
            scales: {
                x: {
                    grid: { color: gridColor },
                    ticks: { color: textColor, font: { family: 'Inter', size: 11 }, maxTicksLimit: 10 }
                },
                y: {
                    grid: { color: gridColor },
                    ticks: { color: textColor, font: { family: 'Inter', size: 11 } },
                    title: {
                        display: !!yLabel,
                        text: yLabel || '',
                        color: textColor,
                        font: { family: 'Inter', weight: '600' }
                    }
                }
            },
            elements: {
                line: { tension: 0.4, borderWidth: 2.5 },
                point: { radius: 0, hoverRadius: 5 }
            }
        }
    };
}

function makeDataset(label, color, data) {
    return {
        label,
        data,
        borderColor: color,
        backgroundColor: color + '20',
        fill: true,
        pointBackgroundColor: color
    };
}

// ---------- Trend Calculation ----------
function getTrend(current, previous) {
    if (previous == null || current == null) return { icon: '—', cls: '' };
    const diff = current - previous;
    if (Math.abs(diff) < 0.01) return { icon: '—', cls: '' };
    return diff > 0
        ? { icon: '▲', cls: 'trend-up', value: `+${diff.toFixed(1)}` }
        : { icon: '▼', cls: 'trend-down', value: diff.toFixed(1) };
}

// ---------- Init on DOM Ready ----------
document.addEventListener('DOMContentLoaded', () => {
    initTheme();
});
