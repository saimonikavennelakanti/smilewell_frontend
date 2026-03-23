const API_BASE_URL = "http://localhost:5000";

const SessionManager = {
    saveUserSession: (userId, fullName) => {
        localStorage.setItem("user_id", userId);
        localStorage.setItem("full_name", fullName);
        localStorage.setItem("is_logged_in", "true");
    },
    getUserId: () => parseInt(localStorage.getItem("user_id")) || -1,
    getFullName: () => localStorage.getItem("full_name"),
    isLoggedIn: () => localStorage.getItem("is_logged_in") === "true",
    logout: () => {
        localStorage.clear();
        window.location.href = "login.html";
    }
};

const ApiService = {
    post: async (endpoint, data) => {
        const response = await fetch(`${API_BASE_URL}/${endpoint}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        return await response.json();
    },
    postFormData: async (endpoint, formData) => {
        const response = await fetch(`${API_BASE_URL}/${endpoint}`, {
            method: 'POST',
            body: formData
        });
        return await response.json();
    },
    get: async (endpoint) => {
        const response = await fetch(`${API_BASE_URL}/${endpoint}`);
        return await response.json();
    },
    delete: async (endpoint) => {
        const response = await fetch(`${API_BASE_URL}/${endpoint}`, { method: 'DELETE' });
        return await response.json();
    }
};

// UI Helpers
const UI = {
    showToast: (message, type = 'success') => {
        const toastContainer = document.getElementById('toast-container') || UI.createToastContainer();
        const toast = document.createElement('div');
        toast.className = `toast align-items-center text-white bg-${type === 'success' ? 'teal' : 'danger'} border-0 show`;
        toast.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>
        `;
        toastContainer.appendChild(toast);
        setTimeout(() => toast.remove(), 5000);
    },
    createToastContainer: () => {
        const container = document.createElement('div');
        container.id = 'toast-container';
        container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
        document.body.appendChild(container);
        return container;
    },
    initPasswordToggles: () => {
        document.querySelectorAll('.toggle-password').forEach(btn => {
            btn.addEventListener('click', function() {
                const targetId = this.getAttribute('data-target');
                const input = document.getElementById(targetId);
                const icon = this.querySelector('i');
                
                if (input.type === 'password') {
                    input.type = 'text';
                    icon.classList.remove('fa-eye');
                    icon.classList.add('fa-eye-slash');
                } else {
                    input.type = 'password';
                    icon.classList.remove('fa-eye-slash');
                    icon.classList.add('fa-eye');
                }
            });
        });
    }
};

// Initialize common UI components
document.addEventListener('DOMContentLoaded', () => {
    UI.initPasswordToggles();
});
