import { create } from 'zustand';
import axios from 'axios';
import { useUserStore } from './userStore';

interface Channel {
    id: number;
    title: string;
    username: string;
    status: string;
    createdAt: string;
}

interface ChannelState {
    channels: Channel[];
    isLoading: boolean;
    error: string | null;
    fetchChannels: () => Promise<void>;
    addChannel: (username: string) => Promise<void>;
    deleteChannel: (id: number) => Promise<void>;
}

export const useChannelStore = create<ChannelState>((set) => ({
    channels: [],
    isLoading: false,
    error: null,

    fetchChannels: async () => {
        set({ isLoading: true, error: null });
        try {
            const userId = useUserStore.getState().user?.telegramId;
            if (!userId) return;

            const response = await axios.get('/api/channels', {
                headers: { 'X-Telegram-Id': userId }
            });
            set({ channels: response.data, isLoading: false });
        } catch (error: any) {
            set({
                error: error.response?.data?.error || 'Failed to fetch channels',
                isLoading: false
            });
        }
    },

    addChannel: async (username: string) => {
        set({ isLoading: true, error: null });
        try {
            const userId = useUserStore.getState().user?.telegramId;
            if (!userId) throw new Error("User not authenticated");

            await axios.post('/api/channels/add',
                { username },
                { headers: { 'X-Telegram-Id': userId } }
            );

            // Refresh list
            await useChannelStore.getState().fetchChannels();
            set({ isLoading: false });
        } catch (error: any) {
            set({
                error: error.response?.data?.error || 'Failed to add channel. Make sure the bot is admin!',
                isLoading: false
            });
            throw error;
        }
    },

    deleteChannel: async (id: number) => {
        set({ isLoading: true, error: null });
        try {
            const userId = useUserStore.getState().user?.telegramId;
            if (!userId) return;

            await axios.delete(`/api/channels/${id}`, {
                headers: { 'X-Telegram-Id': userId }
            });

            set(state => ({
                channels: state.channels.filter(c => c.id !== id),
                isLoading: false
            }));
        } catch (error: any) {
            set({
                error: error.response?.data?.error || 'Failed to delete channel',
                isLoading: false
            });
        }
    }
}));
