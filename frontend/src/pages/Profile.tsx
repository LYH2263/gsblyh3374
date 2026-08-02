import React, { useEffect, useState } from 'react';
import { Card, Form, Input, Button, message, List, Tabs, Typography, Popconfirm, Avatar, Tag } from 'antd';
import { UserOutlined, DeleteOutlined, MessageOutlined, SafetyCertificateOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { getUser, updateUser, getCommentsByUserId, deleteComment } from '../api';

const { Title } = Typography;

const Profile: React.FC = () => {
  const [user, setUser] = useState<any>(null);
  const [myComments, setMyComments] = useState<any[]>([]);
  const userStr = localStorage.getItem('user');
  const loggedInUser = userStr ? JSON.parse(userStr) : null;

  const fetchData = async () => {
    if (loggedInUser) {
      try {
        const userRes = await getUser(loggedInUser.id);
        setUser(userRes.data);
        const commentsRes = await getCommentsByUserId(loggedInUser.id);
        setMyComments(commentsRes.data);
      } catch (error) {
        message.error('加载个人信息失败');
      }
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const onUpdate = async (values: any) => {
    try {
      await updateUser({ ...values, id: loggedInUser.id });
      message.success('个人信息已更新');
      fetchData();
    } catch (error) {
      message.error('更新失败');
    }
  };

  const handleDeleteComment = async (commentId: number) => {
    try {
        await deleteComment(commentId);
        message.success('评论已删除');
        fetchData();
    } catch (error) {
        message.error('删除失败');
    }
  };

  if (!user) return <div>加载中...</div>;

  return (
    <div className="max-w-5xl mx-auto">
      <div className="flex items-center gap-4 mb-8 p-6 bg-white rounded-2xl shadow-sm">
          <Avatar size={80} src={user.avatar} icon={<UserOutlined />} className="bg-blue-500" />
          <div>
              <Title level={2} className="m-0 mb-1">{user.username}</Title>
              <Tag color="blue">{user.role === 'ADMIN' ? '管理员' : '普通用户'}</Tag>
              <span className="text-gray-400 text-sm ml-2">注册于 {new Date(user.createdAt).toLocaleDateString()}</span>
          </div>
      </div>
      
      <Card className="shadow-md rounded-2xl border-none">
        <Tabs 
            defaultActiveKey="1" 
            size="large"
            items={[
                {
                key: '1',
                label: <span><SafetyCertificateOutlined /> 个人资料</span>,
                children: (
                    <div className="max-w-md py-4">
                        <Form
                            layout="vertical"
                            initialValues={user}
                            onFinish={onUpdate}
                        >
                            <Form.Item label="用户名" name="username">
                            <Input disabled prefix={<UserOutlined />} size="large" />
                            </Form.Item>
                            <Form.Item label="新密码" name="password" help="如果不修改密码请留空">
                            <Input.Password placeholder="设置新密码" size="large" />
                            </Form.Item>
                            <Form.Item label="头像链接" name="avatar">
                            <Input placeholder="https://..." size="large" />
                            </Form.Item>
                            <Form.Item className="mt-8">
                            <Button type="primary" htmlType="submit" size="large" block shape="round">更新资料</Button>
                            </Form.Item>
                        </Form>
                    </div>
                )
                },
                {
                key: '2',
                label: <span><MessageOutlined /> 我的评论 ({myComments.length})</span>,
                children: (
                    <List
                        dataSource={myComments}
                        renderItem={(item) => (
                        <List.Item
                            className="hover:bg-gray-50 transition-colors p-4 rounded-lg"
                            actions={loggedInUser && loggedInUser.role === 'ADMIN' ? [
                                <Popconfirm title="确定要删除吗?" onConfirm={() => handleDeleteComment(item.id)}>
                                    <Button type="text" danger icon={<DeleteOutlined />} />
                                </Popconfirm>
                            ] : []}
                        >
                            <List.Item.Meta
                            title={
                                <span>
                                    评论了 <Link to={`/news/${item.newsId}`} className="text-blue-600">{item.newsTitle}</Link>
                                </span>
                            }
                            description={
                                <div className="mt-2">
                                    <div className="text-gray-800 bg-gray-100 p-3 rounded-lg inline-block">{item.content}</div>
                                    <div className="text-xs text-gray-400 mt-2">{new Date(item.createdAt).toLocaleString()}</div>
                                </div>
                            }
                            />
                        </List.Item>
                        )}
                    />
                    )
                }
            ]} 
        />
      </Card>
    </div>
  );
};

export default Profile;
