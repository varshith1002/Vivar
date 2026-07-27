const API_BASE = 'http://localhost:8080/api';

function getToken() {
    return localStorage.getItem('token');
}

function setToken(token) {
    localStorage.setItem('token', token);
}

function setUserData(data) {
    localStorage.setItem('user', JSON.stringify(data));
}

function getUserData() {
    const data = localStorage.getItem('user');
    return data ? JSON.parse(data) : null;
}

function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    window.location.href = '/index.html';
}

function isLoggedIn() {
    return getToken() !== null;
}

function getUserRole() {
    const user = getUserData();
    return user ? user.role : null;
}

async function apiCall(endpoint, method = 'GET', body = null) {
    const headers = {
        'Content-Type': 'application/json'
    };

    const token = getToken();
    if (token) {
        headers['Authorization'] = 'Bearer ' + token;
    }

    const config = {
        method: method,
        headers: headers
    };

    if (body) {
        config.body = JSON.stringify(body);
    }

    try {
        const response = await fetch(API_BASE + endpoint, config);
        const data = await response.json();
        return data;
    } catch (error) {
        console.error('API Error:', error);
        return { success: false, message: 'Network error. Please try again.' };
    }
}

function formatPrice(price) {
    if (!price) return 'Price on request';
    return '\u20B9' + Number(price).toLocaleString('en-IN');
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    return date.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}

function getPropertyTypeLabel(type) {
    const types = {
        'flat': 'Flat',
        'plot': 'Plot',
        'land': 'Land',
        'house': 'House'
    };
    return types[type] || type;
}

function getListingTypeLabel(type) {
    const types = {
        'rent': 'For Rent',
        'lease': 'For Lease',
        'purchase': 'For Sale'
    };
    return types[type] || 'For Sale';
}
