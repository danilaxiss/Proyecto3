import api from '../api/axiosConfig';

class AuthService {
    login(username, password) {
        const formData = new FormData();
        formData.append('username', username);
        formData.append('password', password);
        
        return api.post("/auth/login", formData, {
            headers: {
                "Content-Type": "multipart/form-data"
            }
        });
    }

    register(username, email, password) {
        const formData = new FormData();
        formData.append('username', username);
        formData.append('email', email);
        formData.append('password', password);
        
        return api.post("/auth/register", formData, {
            headers: {
                "Content-Type": "multipart/form-data"
            }
        });
    }

    logout() {
        return api.post("/auth/logout");
    }

    getCurrentUser() {
        return api.get("/auth/me");
    }
}

export default new AuthService();
