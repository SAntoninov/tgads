import { create } from 'zustand'

interface Ticket {
    id: number;
    subject: string;
    message: string;
    status: string;
    adminReply?: string;
    createdAt: string;
}

interface TicketState {
    tickets: Ticket[];
    isLoading: boolean;
    error: string | null;

    fetchTickets: (telegramId: number) => Promise<void>;
    createTicket: (telegramId: number, subject: string, message: string) => Promise<Ticket | null>;
}

const API_BASE = '/api';

export const useTicketStore = create<TicketState>((set) => ({
    tickets: [],
    isLoading: false,
    error: null,

    fetchTickets: async (telegramId) => {
        try {
            set({ isLoading: true });
            const response = await fetch(`${API_BASE}/tickets/my`, {
                headers: {
                    'X-Telegram-Id': telegramId.toString(),
                },
            });

            if (response.ok) {
                const tickets = await response.json();
                set({ tickets, isLoading: false });
            }
        } catch (error) {
            console.error('Fetch tickets error:', error);
            set({ error: 'Ошибка загрузки тикетов', isLoading: false });
        }
    },

    createTicket: async (telegramId, subject, message) => {
        try {
            const response = await fetch(`${API_BASE}/tickets`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Telegram-Id': telegramId.toString(),
                },
                body: JSON.stringify({ subject, message }),
            });

            if (response.ok) {
                const ticket = await response.json();
                set((state) => ({ tickets: [ticket, ...state.tickets] }));
                return ticket;
            }
            return null;
        } catch (error) {
            console.error('Create ticket error:', error);
            return null;
        }
    },
}));
