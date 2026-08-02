import React from 'react';
import { Form, Input, Button, Card, message, Typography } from 'antd';
import { useNavigate } from 'react-router-dom';
import { publishNews } from '../api';
import { SendOutlined, ArrowLeftOutlined } from '@ant-design/icons';

const { Title, Text } = Typography;

const Publish: React.FC = () => {
  const navigate = useNavigate();
  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;

  const onFinish = async (values: any) => {
    if (!user) {
        message.error('请先登录');
        return;
    }
    try {
      await publishNews({ ...values, authorId: user.id });
      message.success('新闻发布成功');
      navigate('/');
    } catch (error) {
      message.error('新闻发布失败');
    }
  };

  return (
    <div className="max-w-3xl mx-auto py-8">
      <Button 
        type="text" 
        icon={<ArrowLeftOutlined />} 
        onClick={() => navigate(-1)} 
        className="mb-4 text-gray-500 hover:text-gray-800"
      >
        返回
      </Button>
      <div className="mb-8 text-center">
        <Title level={2} className="text-gray-800 m-0">发布新闻</Title>
        <Text type="secondary">分享校园里的新鲜事</Text>
      </div>
      
      <Card className="shadow-lg rounded-2xl border-none p-6">
        <Form 
            layout="vertical" 
            onFinish={onFinish}
            size="large"
        >
          <Form.Item
            name="title"
            label={<span className="font-medium text-gray-700">新闻标题</span>}
            rules={[{ required: true, message: '请输入标题!' }]}
          >
            <Input placeholder="请输入引人注目的标题..." className="rounded-lg" />
          </Form.Item>
          
          <Form.Item
            name="content"
            label={<span className="font-medium text-gray-700">正文内容</span>}
            rules={[{ required: true, message: '请输入内容!' }]}
          >
            <Input.TextArea 
                rows={12} 
                placeholder="在此输入详细内容..." 
                className="rounded-lg resize-y font-sans leading-relaxed"
                showCount
                maxLength={5000}
            />
          </Form.Item>
          
          <Form.Item className="mb-0 mt-8">
            <Button type="primary" htmlType="submit" size="large" shape="round" block icon={<SendOutlined />} className="h-12 text-lg">
              立即发布
            </Button>
          </Form.Item>
        </Form>
      </Card>
    </div>
  );
};

export default Publish;
