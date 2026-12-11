import axios from 'axios';

const request = axios.create({
  baseURL: process.env.VUE_APP_API_BASE_URL || '/api',
  timeout: 10000
});

request.interceptors.response.use(
  response => response.data,
  error => {
    const responseMessage = error.response && error.response.data && error.response.data.message;
    error.friendlyMessage = responseMessage ||
      (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '无法连接服务器，请确认后端服务已启动');
    return Promise.reject(error);
  }
);

export default request;
