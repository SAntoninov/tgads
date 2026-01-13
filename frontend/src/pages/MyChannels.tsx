import React, { useEffect, useState } from 'react';
import { useChannelStore } from '../store/channelStore';
import { useTelegram } from '../hooks/useTelegram';
import { Trash2, Plus, Info } from 'lucide-react';

const MyChannels: React.FC = () => {
    const { channels, isLoading, error, fetchChannels, addChannel, deleteChannel } = useChannelStore();
    const { showAlert } = useTelegram();

    // Local state for form
    const [username, setUsername] = useState('');
    const [isAdding, setIsAdding] = useState(false);

    useEffect(() => {
        fetchChannels();
    }, []);

    const handleAddChannel = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!username) return;

        setIsAdding(true);
        try {
            await addChannel(username);
            setUsername('');
            showAlert('Канал успешно добавлен!');
        } catch (e) {
            // Error is handled in store and displayed in UI
        } finally {
            setIsAdding(false);
        }
    };

    const handleDelete = async (id: number) => {
        if (confirm('Удалить канал?')) {
            await deleteChannel(id);
        }
    };

    return (
        <div className="page-container">
            <div className="page-header">
                <h1 className="page-title">Мои Каналы</h1>
                <p className="page-subtitle">Управление вашими каналами для монетизации</p>
            </div>

            {/* Instruction Card */}
            <div className="glass-card" style={{ padding: '16px', marginBottom: '20px' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '8px', color: 'var(--primary-light)' }}>
                    <Info size={20} />
                    <h3 style={{ fontWeight: 600 }}>Как подключить канал?</h3>
                </div>
                <ol style={{ paddingLeft: '20px', fontSize: '14px', color: 'var(--text-secondary)', lineHeight: '1.6' }}>
                    <li>Добавьте нашего бота в администраторы канала.</li>
                    <li>Дайте ему права на публикацию сообщений.</li>
                    <li>Введите юзернейм канала ниже (например @mychannel).</li>
                </ol>
            </div>

            {/* Add Channel Form */}
            <form onSubmit={handleAddChannel} className="glass-card" style={{ padding: '20px', marginBottom: '24px' }}>
                <div className="form-group">
                    <label className="form-label">Ссылка или Username канала</label>
                    <div style={{ position: 'relative' }}>
                        <span style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)', pointerEvents: 'none' }}>@</span>
                        <input
                            type="text"
                            value={username}
                            onChange={(e) => setUsername(e.target.value.replace(/^@/, ''))}
                            placeholder="username"
                            className="form-input"
                            style={{ paddingLeft: '30px' }}
                        />
                    </div>
                </div>

                {error && (
                    <div style={{ padding: '12px', background: 'rgba(214, 48, 49, 0.1)', color: 'var(--danger)', borderRadius: '8px', marginBottom: '16px', fontSize: '14px' }}>
                        {error}
                    </div>
                )}

                <button
                    type="submit"
                    disabled={isAdding || !username}
                    className="btn btn-primary btn-block"
                >
                    {isAdding ? 'Проверка...' : 'Добавить канал'}
                </button>
            </form>

            {/* Channels List */}
            <div>
                <h2 className="section-title" style={{ marginBottom: '16px', fontSize: '18px', fontWeight: '600' }}>Подключенные каналы</h2>

                {isLoading && !isAdding ? (
                    <div className="loading-state" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>Загрузка...</div>
                ) : channels.length === 0 ? (
                    <div className="glass-card empty-state">
                        <p className="empty-text">У вас пока нет подключенных каналов</p>
                    </div>
                ) : (
                    <div className="channel-list">
                        {channels.map(channel => (
                            <div key={channel.id} className="glass-card" style={{ padding: '16px', display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '12px' }}>
                                <div>
                                    <h3 style={{ fontWeight: 'bold', fontSize: '16px' }}>{channel.title}</h3>
                                    <p style={{ fontSize: '14px', color: 'var(--text-muted)' }}>@{channel.username}</p>
                                    <div style={{ marginTop: '8px' }}>
                                        <span className={`status-badge status-${channel.status}`}>
                                            {channel.status === 'active' ? 'Активен' : 'Неактивен'}
                                        </span>
                                    </div>
                                </div>
                                <button
                                    onClick={() => handleDelete(channel.id)}
                                    className="btn-icon"
                                    style={{ background: 'none', border: 'none', color: 'var(--danger)', cursor: 'pointer', padding: '8px' }}
                                >
                                    <Trash2 size={20} />
                                </button>
                            </div>
                        ))}
                    </div>
                )}
            </div>
        </div>
    );
};

export default MyChannels;
