import React, { useState } from 'react';
import axios from 'axios';
import { useUserStore } from '../store/userStore';
import { Play, CheckCircle, AlertTriangle } from 'lucide-react';

const AdminDashboard: React.FC = () => {
    const { user } = useUserStore();
    const [isLoading, setIsLoading] = useState(false);
    const [message, setMessage] = useState<string | null>(null);

    // Mock Dispatch
    const handleDispatch = async () => {
        setIsLoading(true);
        setMessage(null);
        try {
            await axios.post('/api/admin/dispatch/run', {}, {
                headers: { 'X-Telegram-Id': user?.telegramId }
            });
            setMessage('Рассылка запущена успешно!');
        } catch (error) {
            setMessage('Ошибка запуска рассылки');
        } finally {
            setIsLoading(false);
        }
    };

    if (!user?.isAdmin) {
        return (
            <div className="page-container" style={{ textAlign: 'center', marginTop: '50px' }}>
                <AlertTriangle size={48} color="var(--warning)" style={{ marginBottom: '16px' }} />
                <h2 className="page-title">Доступ запрещен</h2>
                <p className="text-muted">Эта страница только для администраторов.</p>
            </div>
        );
    }

    return (
        <div className="page-container">
            <div className="page-header">
                <h1 className="page-title">Админ Панель</h1>
                <p className="page-subtitle">Управление платформой</p>
            </div>

            {/* Actions Card */}
            <div className="card">
                <div className="card-header">
                    <h3 className="card-title">Дистрибьюция Рекламы</h3>
                </div>
                <p style={{ marginBottom: '20px', color: 'var(--text-secondary)' }}>
                    Нажмите кнопку ниже, чтобы принудительно запустить рассылку одобренных объявлений по активным каналам.
                </p>

                <button
                    onClick={handleDispatch}
                    disabled={isLoading}
                    className="btn btn-primary btn-block"
                >
                    {isLoading ? 'Запуск...' : (
                        <>
                            <Play size={20} /> Запустить Дистрибьютор
                        </>
                    )}
                </button>

                {message && (
                    <div style={{ marginTop: '16px', display: 'flex', alignItems: 'center', gap: '8px', color: 'var(--success)' }}>
                        <CheckCircle size={18} />
                        <span>{message}</span>
                    </div>
                )}
            </div>

            {/* Links to Moderation (Mock) */}
            <div className="card">
                <div className="card-header">
                    <h3 className="card-title">Модерация</h3>
                </div>
                <p style={{ color: 'var(--text-secondary)' }}>
                    Модерация происходит через Telegram Бота.
                    <br />ID Админа: {user.telegramId}
                </p>
            </div>
        </div>
    );
};

export default AdminDashboard;
