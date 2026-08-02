import React from 'react';
import { Form, Input, Button, Card, message, Typography } from 'antd';
import { UserOutlined, LockOutlined } from '@ant-design/icons';
import { Link, useNavigate } from 'react-router-dom';
import { register } from '../api';

const { Title, Text } = Typography;

const Register: React.FC = () => {
  const navigate = useNavigate();

  const onFinish = async (values: any) => {
    const { confirm, ...registerData } = values;
    try {
      const res = await register(registerData);
      if (res.data.success) {
        message.success('注册成功，请登录');
        navigate('/login');
      } else {
        message.error(res.data.message || '注册失败');
      }
    } catch (error) {
      message.error('注册失败');
    }
  };

  return (
    <div className="flex justify-center items-center min-h-[60vh]">
      <Card className="w-full max-w-md p-8 bg-white/60 backdrop-blur-xl border border-white/40 shadow-xl rounded-3xl">
        <div className="text-center mb-10">
            <Title level={2} className="text-gray-800 tracking-tight font-bold mb-2">创建账号</Title>
            <Text type="secondary" className="text-base">加入我们，开启校园新生活</Text>
        </div>
        <Form
          name="register"
          onFinish={onFinish}
          layout="vertical"
          size="large"
          className="space-y-4"
        >
          <Form.Item
            name="username"
            rules={[{ required: true, message: '请输入用户名!' }]}
          >
            <Input prefix={<UserOutlined className="text-gray-400" />} placeholder="设置用户名" className="rounded-xl py-3 px-4" />
          </Form.Item>
          <Form.Item
            name="password"
            rules={[{ required: true, message: '请输入密码!' }]}
          >
            <Input.Password prefix={<LockOutlined className="text-gray-400" />} placeholder="设置密码" className="rounded-xl py-3 px-4" />
          </Form.Item>
          <Form.Item
            name="confirm"
            dependencies={['password']}
            hasFeedback
            rules={[
              { required: true, message: '请确认您的密码!' },
              ({ getFieldValue }) => ({
                validator(_, value) {
                  if (!value || getFieldValue('password') === value) {
                    return Promise.resolve();
                  }
                  return Promise.reject(new Error('两次输入的密码不一致!'));
                },
              }),
            ]}
          >
            <Input.Password prefix={<LockOutlined className="text-gray-400" />} placeholder="确认密码" className="rounded-xl py-3 px-4" />
          </Form.Item>
          <Form.Item className="mb-2">
            <Button type="primary" htmlType="submit" className="w-full h-12 text-lg font-bold rounded-full shadow-lg shadow-blue-500/30 hover:shadow-blue-500/40 transition-all">
              注 册
            </Button>
          </Form.Item>
          <div className="text-center mt-6">
            <Text type="secondary">已有账号？ </Text>
            <Link to="/login" className="font-medium text-blue-600 hover:text-blue-700 hover:underline">直接登录</Link>
          </div>
        </Form>
      </Card>
    </div>
  );
};

export default Register;
