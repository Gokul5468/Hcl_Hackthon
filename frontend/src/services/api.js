import axios from 'axios';

const API_URL = "http://localhost:8070/api";

export const createOrder = async (order) => {
    return axios.post(`${API_URL}/orders`, order);
};

export const startSimulation = async (count) => {
    return axios.post(`${API_URL}/simulation/start?count=${count}`);
};

export const getSimulationReport = async () => {
    return axios.get(`${API_URL}/simulation/report`);
};

export const getSimulationStats = async () => {
    return axios.get(`${API_URL}/simulation/stats`);
};

export const runBatchSimulation = async () => {
    return axios.post(`${API_URL}/simulation/run-batch`);
};

export const getBatchReport = async () => {
    return axios.get(`${API_URL}/simulation/batch-report`);
};

export const getOrders = async () => {
    return axios.get(`${API_URL}/orders`);
};

