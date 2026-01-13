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
        <div className="space-y-6 pb-20">
            <h1 className="text-2xl font-bold gradient-text">Мои Каналы</h1>

            {/* Instruction Card */}
            <div className="glass-card p-4 space-y-2">
                <div className="flex items-center gap-2 text-tg-theme">
                    <Info size={20} />
                    <h3 className="font-semibold">Как подключить канал?</h3>
                </div>
                <ol className="list-decimal list-inside text-sm text-gray-400 space-y-1">
                    <li>Добавьте нашего бота в администраторы канала.</li>
                    <li>Дайте ему права на публикацию сообщений.</li>
                    <li>Введите юзернейм канала ниже (например @mychannel).</li>
                </ol>
            </div>

            {/* Add Channel Form */}
            <form onSubmit={handleAddChannel} className="glass-card p-4 space-y-4">
                <div className="space-y-2">
                    <label className="text-sm text-gray-400">Ссылка или Username канала</label>
                    <div className="relative">
                        <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-500">@</span>
                        <input
                            type="text"
                            value={username}
                            onChange={(e) => setUsername(e.target.value.replace(/^@/, ''))}
                            placeholder="username"
                            className="w-full bg-black/20 border border-white/10 rounded-xl py-3 pl-8 pr-4 focus:outline-none focus:border-tg-theme transition-colors"
                        />
                    </div>
                </div>

                {error && (
                    <div className="p-3 bg-red-500/10 border border-red-500/20 rounded-xl text-red-200 text-sm">
                        {error}
                    </div>
                )}

                <button
                    type="submit"
                    disabled={isAdding || !username}
                    className="w-full bg-tg-button text-tg-button-text py-3 rounded-xl font-medium disabled:opacity-50 flex items-center justify-center gap-2"
                >
                    {isAdding ? <div className="animate-spin rounded-full h-5 w-5 border-2 border-white border-t-transparent" /> : <Plus size={20} />}
                    {isAdding ? 'Проверка...' : 'Добавить канал'}
                </button>
            </form>

            {/* Channels List */}
            <div className="space-y-4">
                <h2 className="text-xl font-bold">Подключенные каналы</h2>

                {isLoading && !isAdding ? (
                    <div className="text-center py-8 text-gray-400">Загрузка...</div>
                ) : channels.length === 0 ? (
                    <div className="text-center py-8 glass-card rounded-xl">
                        <p className="text-gray-400">У вас пока нет подключенных каналов</p>
                    </div>
                ) : (
                    channels.map(channel => (
                        <div key={channel.id} className="glass-card p-4 flex items-center justify-between">
                            <div>
                                <h3 className="font-bold">{channel.title}</h3>
                                <p className="text-sm text-gray-400">@{channel.username}</p>
                                <div className="mt-2 text-xs">
                                    <span className={`px-2 py-1 rounded-full ${channel.status === 'active' ? 'bg-green-500/20 text-green-300' : 'bg-red-500/20 text-red-300'
                                        }`}>
                                        {channel.status === 'active' ? 'Активен' : 'Неактивен'}
                                    </span>
                                </div>
                            </div>
                            <button
                                onClick={() => handleDelete(channel.id)}
                                className="p-2 hover:bg-white/5 rounded-lg text-red-400 transition-colors"
                            >
                                <Trash2 size={20} />
                            </button>
                        </div>
                    ))
                )}
            </div>
        </div>
    );
};

export default MyChannels;
