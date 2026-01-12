import { create } from 'zustand'

interface User {
    id: number;
    telegramId: number;
    username?: string;
    firstName?: string;
    lastName?: string;
    photoUrl?: string;
    balance: number;
    isAdmin: boolean;
}

interface UserState {
    user: User | null;
    isLoading: boolean;
    error: string | null;

    authenticate: (telegramId: number, username?: string, firstName?: string) => Promise<void>;
    authenticateDev: () => Promise<void>;
    fetchUser: () => Promise<void>;
    addBalance: (amount: number) => Promise<void>;
    setUser: (user: User | null) => void;
}

const API_BASE = '/api';

export const useUserStore = create<UserState>((set, get) => ({
    user: null,
    isLoading: true,
    error: null,

    setUser: (user) => set({ user }),

    authenticate: async (telegramId, username, firstName) => {
        try {
            set({ isLoading: true, error: null });

            const response = await fetch(`${API_BASE}/auth/telegram/simple`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({ telegramId, username, firstName }),
            });

            if (!response.ok) {
                throw new Error('Authentication failed');
            }

            const user = await response.json();
            set({ user, isLoading: false });
        } catch (error) {
            console.error('Auth error:', error);
            set({ error: 'Ошибка аутентификации', isLoading: false });
        }
    },

    authenticateDev: async () => {
        const devUser: User = {
            id: 1,
            telegramId: 100, // Developer ID
            username: 'dev_user',
            firstName: 'Developer',
            balance: 10000,
            isAdmin: true
        };
        // Also try to register this user on backend silently
        try {
            await fetch(`${API_BASE}/auth/telegram/simple`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ telegramId: 100, username: 'dev_user', firstName: 'Developer' })
            });
        } catch (e) { console.error('Dev auth sync failed', e); }

        set({ user: devUser, isLoading: false });
    },

    fetchUser: async () => {
        const { user } = get();
        if (!user) return;

        try {
            const response = await fetch(`${API_BASE}/user/me`, {
                headers: {
                    'X-Telegram-Id': user.telegramId.toString(),
                },
            });

            if (response.ok) {
                const updatedUser = await response.json();
                set({ user: updatedUser });
            }
        } catch (error) {
            console.error('Fetch user error:', error);
        }
    },

    addBalance: async (amount) => {
        const { user } = get();
        if (!user) return;

        try {
            const response = await fetch(`${API_BASE}/user/balance/add`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Telegram-Id': user.telegramId.toString(),
                },
                body: JSON.stringify({ amount }),
            });

            if (response.ok) {
                const updatedUser = await response.json();
                set({ user: updatedUser });
            }
        } catch (error) {
            console.error('Add balance error:', error);
        }
    },
}));
