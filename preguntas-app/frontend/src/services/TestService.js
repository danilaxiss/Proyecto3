import api from '../api/axiosConfig';

class TestService {
    getConfig() {
        return api.get("/tests/config");
    }

    startTest(config) {
        return api.post("/tests/start", config);
    }

    submitTest(payload) {
        return api.post("/tests/submit", payload);
    }

    getHistory(page = 0, size = 20) {
        return api.get(`/tests/history?page=${page}&size=${size}`);
    }
}

export default new TestService();
