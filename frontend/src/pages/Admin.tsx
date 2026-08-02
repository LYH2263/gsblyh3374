import React, { useEffect, useState } from 'react';
import { Table, Button, message, Tabs, Popconfirm, Card, Typography, Tag } from 'antd';
import { getAllUsers, deleteUser, getNews, deleteNews } from '../api';
import { Link } from 'react-router-dom';
import { DeleteOutlined, UserOutlined, FileTextOutlined } from '@ant-design/icons';

const { Title } = Typography;

const Admin: React.FC = () => {
  const [users, setUsers] = useState<any[]>([]);
  const [news, setNews] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);

  const fetchUsers = async () => {
    setLoading(true);
    try {
      const res = await getAllUsers();
      setUsers(res.data);
    } catch (error) {
      message.error('加载用户列表失败');
    } finally {
      setLoading(false);
    }
  };

  const fetchNewsList = async () => {
    setLoading(true);
    try {
      // Fetch more news for admin, or implement full pagination in admin later. 
      // For now, getting first 100 items to show recent activities.
      const res = await getNews('', 1, 100);
      setNews(res.data.data);
    } catch (error) {
      message.error('加载新闻列表失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
    fetchNewsList();
  }, []);

  const handleDeleteUser = async (id: number) => {
    try {
      await deleteUser(id);
      message.success('用户已删除');
      fetchUsers();
    } catch (error) {
      message.error('删除用户失败');
    }
  };

  const handleDeleteNews = async (id: number) => {
    try {
      await deleteNews(id);
      message.success('新闻已删除');
      fetchNewsList();
    } catch (error) {
      message.error('删除新闻失败');
    }
  };

  const userColumns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
    { title: '用户名', dataIndex: 'username', key: 'username', render: (text: string) => <span className="font-medium">{text}</span> },
    { title: '角色', dataIndex: 'role', key: 'role', render: (role: string) => <Tag color={role === 'ADMIN' ? 'red' : 'blue'}>{role}</Tag> },
    { title: '创建时间', dataIndex: 'createdAt', key: 'createdAt', render: (text: string) => <span className="text-gray-500">{new Date(text).toLocaleString()}</span> },
    {
      title: '操作',
      key: 'action',
      render: (_: any, record: any) => (
        <Popconfirm title="确定要删除吗?" onConfirm={() => handleDeleteUser(record.id)}>
          <Button danger size="small" icon={<DeleteOutlined />}>删除</Button>
        </Popconfirm>
      ),
    },
  ];

  const newsColumns = [
    { title: 'ID', dataIndex: 'id', key: 'id', width: 80 },
    { title: '标题', dataIndex: 'title', key: 'title', render: (text: string, record: any) => <Link to={`/news/${record.id}`} className="font-medium hover:text-blue-600">{text}</Link> },
    { title: '作者', dataIndex: 'authorName', key: 'authorName', render: (text: string) => <span className="text-gray-600">{text || '未知'}</span> },
    { title: '阅读数', dataIndex: 'viewCount', key: 'viewCount', width: 100, align: 'center' as const },
    { title: '创建时间', dataIndex: 'createdAt', key: 'createdAt', render: (text: string) => <span className="text-gray-500">{new Date(text).toLocaleString()}</span> },
    {
      title: '操作',
      key: 'action',
      render: (_: any, record: any) => (
        <Popconfirm title="确定要删除吗?" onConfirm={() => handleDeleteNews(record.id)}>
          <Button danger size="small" icon={<DeleteOutlined />}>删除</Button>
        </Popconfirm>
      ),
    },
  ];

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <Title level={2} className="m-0 text-gray-800">后台管理系统</Title>
      </div>
      
      <Card className="shadow-md rounded-2xl border-none">
        <Tabs 
            defaultActiveKey="1" 
            size="large"
            items={[
                {
                key: '1',
                label: <span><UserOutlined /> 用户管理</span>,
                children: <Table dataSource={users} columns={userColumns} rowKey="id" loading={loading} pagination={{ pageSize: 10 }} />
                },
                {
                key: '2',
                label: <span><FileTextOutlined /> 新闻管理</span>,
                children: <Table dataSource={news} columns={newsColumns} rowKey="id" loading={loading} pagination={{ pageSize: 10 }} />
                }
            ]} 
        />
      </Card>
    </div>
  );
};

export default Admin;
