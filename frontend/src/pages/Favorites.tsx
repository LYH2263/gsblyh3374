import React, { useEffect, useState } from 'react';
import { Card, List, Button, message, Typography } from 'antd';
import { Link } from 'react-router-dom';
import { getFavorites, removeFavorite } from '../api';
import { BookOutlined, DeleteOutlined } from '@ant-design/icons';

const { Title } = Typography;

const Favorites: React.FC = () => {
  const [favorites, setFavorites] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const userStr = localStorage.getItem('user');
  const loggedInUser = userStr ? JSON.parse(userStr) : null;

  const fetchFavorites = async () => {
    if (loggedInUser) {
      try {
        setLoading(true);
        const favRes = await getFavorites(loggedInUser.id);
        setFavorites(favRes.data);
      } catch (error) {
        message.error('加载收藏列表失败');
      } finally {
        setLoading(false);
      }
    } else {
        setLoading(false);
    }
  };

  useEffect(() => {
    fetchFavorites();
  }, []);

  const handleRemoveFavorite = async (newsId: number) => {
      try {
          await removeFavorite(loggedInUser.id, newsId);
          message.success('已取消收藏');
          fetchFavorites();
      } catch (error) {
          message.error('操作失败');
      }
  };

  if (!loggedInUser) return <div className="text-center py-20 text-gray-500">请先登录查看收藏</div>;

  return (
    <div className="max-w-4xl mx-auto">
      <div className="mb-8">
          <Title level={2} className="flex items-center gap-3 m-0 text-gray-800">
            <BookOutlined className="text-blue-500" /> 我的收藏
            <span className="text-base font-normal text-gray-400">({favorites.length})</span>
          </Title>
      </div>
      
      <Card className="shadow-md rounded-2xl border-none bg-white/80 backdrop-blur-md">
        <List
            loading={loading}
            dataSource={favorites}
            renderItem={(item) => (
                <List.Item
                    className="hover:bg-gray-50 transition-colors p-4 rounded-xl mb-2 group"
                    actions={[
                        <Button 
                            type="text" 
                            danger 
                            icon={<DeleteOutlined />} 
                            onClick={() => handleRemoveFavorite(item.id)}
                            className="opacity-0 group-hover:opacity-100 transition-opacity"
                        >
                            取消收藏
                        </Button>
                    ]}
                >
                <List.Item.Meta
                    title={
                        <Link to={`/news/${item.id}`} className="text-lg font-bold text-gray-800 hover:text-blue-600 transition-colors">
                            {item.title}
                        </Link>
                    }
                    description={
                        <div className="mt-1">
                            <span className="text-gray-400 text-xs">收藏于 {new Date(item.createdAt).toLocaleString()}</span>
                            <div className="text-gray-500 mt-2 line-clamp-2 leading-relaxed">
                                {item.content}
                            </div>
                        </div>
                    }
                />
                </List.Item>
            )}
        />
        {!loading && favorites.length === 0 && (
            <div className="text-center py-12 text-gray-400">
                暂无收藏内容
            </div>
        )}
      </Card>
    </div>
  );
};

export default Favorites;
