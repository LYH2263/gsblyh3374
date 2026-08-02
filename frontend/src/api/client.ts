import axios from 'axios';
import { message } from 'antd';

const client = axios.create({
  baseURL: '/api',
});

// Add interceptor to include token if we implement JWT later
// For now, simple auth
client.interceptors.response.use(
  (response) => {
    // Check if it's our ApiResponse structure
    const res = response.data;
    if (res && typeof res.code === 'number') {
      if (res.code === 200) {
        // Return the inner data as the axios response data
        response.data = res.data;
        return response;
      } else {
        // Handle global errors from ApiResponse
        message.error(res.message || 'Request failed');
        return Promise.reject(new Error(res.message || 'Request failed'));
      }
    }
    return response;
  },
  (error) => {
    if (error.response) {
      // 服务器返回了非 2xx 状态码，可以拿到响应体
      const { status, data } = error.response;
      console.error('HTTP Error:', status, data);
      message.error(data?.message || `Request failed with status ${status}`);
    } else if (error.request) {
      // 请求已发出但未收到响应（网络问题、超时等）
      console.error('No response received:', error.request);
      message.error('Network error or timeout');
    } else {
      // 其他错误（如设置请求时触发的错误）
      console.error('Error:', error.message);
      message.error(error.message);
    }
    return Promise.reject(error);
  }
);

export default client;
