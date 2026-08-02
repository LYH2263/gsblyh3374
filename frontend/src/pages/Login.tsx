import React from 'react';
import { Form, Input, Button, Card, message, Typography } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { login } from '../api';

const { Title, Text } = Typography;

const Login: React.FC = () => {
  const navigate = useNavigate();

  const onFinish = async (values: any) => {
    try {
      const res = await login(values);
      if (res.data.success) {
        localStorage.setItem('user', JSON.stringify(res.data.user));
        message.success('登录成功');
        navigate('/');
      } else {
        message.error(res.data.message || '登录失败');
      }
    } catch (error) {
      message.error('登录失败');
    }
  };

  return (
    <div className="flex justify-center items-center min-h-[60vh]">
      <Card className="w-full max-w-md p-8 bg-white/60 backdrop-blur-xl border border-white/40 shadow-xl rounded-3xl">
        <div className="text-center mb-10">
            <Title level={2} className="text-gray-800 tracking-tight font-bold mb-2">欢迎回来</Title>
            <Text type="secondary" className="text-base">登录您的账号以继续</Text>
        </div>
        <Form
          name="login"
          initialValues={{ remember: true }}
          onFinish={onFinish}
          layout="vertical"
          size="large"
          className="space-y-4"
        >
          <Form.Item
            name="username"
            rules={[{ required: true, message: '请输入用户名!' }]}
          >
            <Input prefix={<UserOutlined className="text-gray-400" />} placeholder="用户名" className="rounded-xl py-3 px-4" />
          </Form.Item>
          <Form.Item
            name="password"
            rules={[{ required: true, message: '请输入密码!' }]}
          >
            <Input.Password prefix={<LockOutlined className="text-gray-400" />} placeholder="密码" className="rounded-xl py-3 px-4" />
          </Form.Item>
          <Form.Item className="mb-2">
            <Button type="primary" htmlType="submit" className="w-full h-12 text-lg font-bold rounded-full shadow-lg shadow-blue-500/30 hover:shadow-blue-500/40 transition-all">
              登 录
            </Button>
          </Form.Item>
          <div className="text-center mt-6">
            <Text type="secondary">还没有账号？ </Text>
            <Link to="/register" className="font-medium text-blue-600 hover:text-blue-700 hover:underline">立即注册</Link>
          </div>
        </Form>
      </Card>
    </div>
  );
};

export default Login;
