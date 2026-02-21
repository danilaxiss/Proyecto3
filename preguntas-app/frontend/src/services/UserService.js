import api from '../api/axiosConfig';

class UserService {
    getAll(page = 0, size = 10) {
        return api.get(`/users?page=${page}&size=${size}`);
    }

    get(id) {
        return api.get(`/users/${id}`);
    }

    create(data) {
        const formData = new FormData();
        Object.keys(data).forEach(key => formData.append(key, data[key]));
        return api.post("/users", formData, {
            headers: {
                "Content-Type": "multipart/form-data" 
            }
        });
    }

    update(id, data) {
        const formData = new FormData();
        Object.keys(data).forEach(key => formData.append(key, data[key]));
        return api.put(`/users/${id}`, formData, {
            headers: {
                "Content-Type": "multipart/form-data"
            }
        });
    }

    delete(id) {
        return api.delete(`/users/${id}`);
    }
}

export default new UserService();
