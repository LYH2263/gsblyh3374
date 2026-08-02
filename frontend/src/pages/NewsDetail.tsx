import React, { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Tag, Typography, List, Input, Button, message, Space, Popconfirm, Avatar, Skeleton } from 'antd';
import { HeartOutlined, HeartFilled, EyeOutlined, DeleteOutlined, UserOutlined, SendOutlined, ArrowLeftOutlined } from '@ant-design/icons';
import { getNewsById, getComments, addComment, checkFavorite, addFavorite, removeFavorite, deleteNews, deleteComment } from '../api';

const { Text } = Typography;

const NewsDetail: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [news, setNews] = useState<any>(null);
  const [comments, setComments] = useState<any[]>([]);
  const [isFavorite, setIsFavorite] = useState(false);
  const [commentContent, setCommentContent] = useState('');
  const [loading, setLoading] = useState(true);
  
  const userStr = localStorage.getItem('user');
  const user = userStr ? JSON.parse(userStr) : null;

  const fetchData = async () => {
    if (!id) return;
    try {
      const newsRes = await getNewsById(Number(id));
      setNews(newsRes.data);
      
      const commentsRes = await getComments(Number(id));
      setComments(commentsRes.data);
      
      if (user) {
        const favRes = await checkFavorite(user.id, Number(id));
        setIsFavorite(favRes.data);
      }
    } catch (error) {
      console.error(error);
      message.error('加载新闻失败');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, [id]);

  const handleFavorite = async () => {
    if (!user) {
      message.warning('请先登录');
      return;
    }
    try {
      if (isFavorite) {
        await removeFavorite(user.id, Number(id));
        setIsFavorite(false);
        message.success('已取消收藏');
      } else {
        await addFavorite(user.id, Number(id));
        setIsFavorite(true);
        message.success('已收藏');
      }
    } catch (error) {
      message.error('操作失败');
    }
  };

  const handleSubmitComment = async () => {
    if (!user) {
      message.warning('请先登录');
      return;
    }
    if (!commentContent.trim()) return;
    
    try {
      await addComment({
        content: commentContent,
        userId: user.id,
        newsId: Number(id)
      });
      setCommentContent('');
      message.success('评论已发布');
      fetchData(); // Reload comments
    } catch (error) {
      message.error('评论发布失败');
    }
  };

  const handleDeleteComment = async (commentId: number) => {
    try {
      await deleteComment(commentId);
      message.success('评论已删除');
      fetchData(); // Reload comments
    } catch (error) {
      message.error('删除评论失败');
    }
  };

  const handleDelete = async () => {
      try {
          await deleteNews(Number(id));
          message.success('新闻已删除');
          navigate('/');
      } catch (error) {
          message.error('删除新闻失败');
      }
  };

  if (loading) return (
      <div className="max-w-4xl mx-auto">
          <Skeleton active paragraph={{ rows: 10 }} />
      </div>
  );
  
  if (!news) return <div className="text-center py-20 text-gray-500">未找到新闻</div>;

  return (
    <div className="max-w-3xl mx-auto pb-12">
      <Button 
        type="text" 
        icon={<ArrowLeftOutlined />} 
        onClick={() => navigate(-1)} 
        className="mb-4 text-gray-500 hover:text-gray-800"
      >
        返回
      </Button>
      <div className="mb-10">
        <Space className="mb-6">
            <Tag color="blue" className="rounded-full px-3 py-0.5 border-none bg-blue-50 text-blue-600 font-medium">新闻动态</Tag>
        </Space>
        <h1 className="text-3xl md:text-5xl font-extrabold text-gray-900 mb-8 leading-tight tracking-tight">
          {news.title}
        </h1>
        
        <div className="flex items-center justify-between border-b border-gray-100 pb-8 mb-10">
            <div className="flex items-center gap-4">
                <Avatar size="large" icon={<UserOutlined />} className="bg-gradient-to-tr from-blue-400 to-blue-600" />
                <div>
                    <div className="font-medium text-gray-900 text-lg">{news.authorName || '未知作者'}</div>
                    <div className="text-sm text-gray-400 flex items-center gap-3 mt-0.5">
                        <span>{new Date(news.createdAt).toLocaleDateString()}</span>
                        <span className="w-1 h-1 rounded-full bg-gray-300"></span>
                        <span className="flex items-center gap-1"><EyeOutlined /> {news.viewCount} 阅读</span>
                    </div>
                </div>
            </div>
            <div className="flex items-center gap-3">
                 {user && (
                    <Button 
                        type={isFavorite ? 'primary' : 'default'} 
                        shape="circle" 
                        icon={isFavorite ? <HeartFilled /> : <HeartOutlined />} 
                        onClick={handleFavorite}
                        danger={isFavorite}
                        className={isFavorite ? "shadow-red-500/30" : "bg-gray-50 border-gray-200 text-gray-500 hover:text-red-500 hover:border-red-200"}
                        size="large"
                    />
                 )}
                 {user && (user.role === 'ADMIN') && (
                    <Popconfirm title="确定要删除这篇新闻吗?" onConfirm={handleDelete}>
                        <Button danger shape="circle" icon={<DeleteOutlined />} size="large" className="bg-red-50 border-red-100 text-red-500" />
                    </Popconfirm>
                 )}
            </div>
        </div>

        <div className="text-lg md:text-xl text-gray-700 leading-loose space-y-6 font-serif tracking-wide">
            {news.content.split('\n').map((paragraph: string, index: number) => (
                paragraph.trim() && <p key={index} className="mb-6">{paragraph}</p>
            ))}
        </div>
      </div>

      <div className="bg-white/60 backdrop-blur-md rounded-3xl p-6 md:p-10 shadow-sm border border-white/50">
        <div className="flex items-center justify-between mb-8">
            <h3 className="text-2xl font-bold text-gray-800">
                评论 <span className="text-gray-400 text-lg font-normal ml-2">({comments.length})</span>
            </h3>
        </div>

        {user ? (
            <div className="flex gap-4 mb-10">
                <Avatar size="large" icon={<UserOutlined />} src={user.avatar} className="hidden md:block bg-gradient-to-tr from-purple-400 to-blue-500" />
                <div className="flex-1">
                    <Input.TextArea 
                        rows={3} 
                        value={commentContent} 
                        onChange={(e) => setCommentContent(e.target.value)}
                        placeholder="写下你的想法..."
                        className="rounded-2xl border-gray-200 focus:border-blue-500 resize-none bg-gray-50/50 focus:bg-white transition-all text-base p-4 mb-3"
                    />
                    <div className="flex justify-end">
                        <Button 
                            type="primary" 
                            icon={<SendOutlined />} 
                            onClick={handleSubmitComment}
                            className="h-10 px-6 rounded-full shadow-blue-500/30 font-medium"
                        >
                            发布评论
                        </Button>
                    </div>
                </div>
            </div>
        ) : (
            <div className="text-center py-10 bg-gray-50/50 rounded-2xl border border-gray-100 border-dashed mb-10">
                <Text type="secondary" className="block mb-4 text-lg">登录后参与讨论</Text>
                <Button type="primary" shape="round" size="large" onClick={() => navigate('/login')}>立即登录</Button>
            </div>
        )}
        
        <List
            itemLayout="horizontal"
            dataSource={comments}
            split={false}
            renderItem={(item: any) => (
            <List.Item 
                className="group hover:bg-white/80 transition-all p-5 rounded-2xl mb-2"
                actions={
                    (user && (user.role === 'ADMIN')) ? [
                        <Popconfirm title="确定要删除这条评论吗?" onConfirm={() => handleDeleteComment(item.id)}>
                            <Button type="text" danger icon={<DeleteOutlined />} size="small" className="opacity-0 group-hover:opacity-100 transition-opacity">删除</Button>
                        </Popconfirm>
                    ] : []
                }
            >
                <List.Item.Meta
                avatar={<Avatar icon={<UserOutlined />} className="bg-gray-200 text-gray-500" />}
                title={
                    <div className="flex justify-between items-center mb-1">
                        <span className="font-bold text-gray-800">{item.userName || item.username || '匿名用户'}</span>
                        <span className="text-xs text-gray-400">{new Date(item.createdAt).toLocaleString()}</span>
                    </div>
                }
                description={<div className="text-gray-600 text-base leading-relaxed">{item.content}</div>}
                />
            </List.Item>
            )}
        />
      </div>
    </div>
  );
};

export default NewsDetail;
