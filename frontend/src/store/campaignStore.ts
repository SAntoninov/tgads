import { create } from 'zustand'

interface Campaign {
    id: number;
    name: string;
    totalBudget: number;
    status: string;
    createdAt: string;
    adsSets?: AdsSet[];
}

interface AdsSet {
    id: number;
    campaignId: number;
    text: string;
    imageFileId?: string;
    ctaText?: string;
    ctaUrl?: string;
    targetingAgeFrom?: number;
    targetingAgeTo?: number;
    targetingGender: string;
    interests: string[];
    status: string;
    moderatorComment?: string;
    impressions: number;
    clicks: number;
    createdAt: string;
}

interface CampaignState {
    campaigns: Campaign[];
    adsSets: AdsSet[];
    isLoading: boolean;
    error: string | null;

    fetchCampaigns: (telegramId: number) => Promise<void>;
    createCampaign: (telegramId: number, name: string, budget: number) => Promise<Campaign | null>;
    fetchAdsSets: (telegramId: number) => Promise<void>;
    createAdsSet: (campaignId: number, data: Partial<AdsSet>) => Promise<AdsSet | null>;
    submitForModeration: (adsSetId: number) => Promise<boolean>;
    updateCampaign: (id: number, data: Partial<Campaign>) => Promise<Campaign | null>;
}

const API_BASE = '/api';

export const useCampaignStore = create<CampaignState>((set, get) => ({
    campaigns: [],
    adsSets: [],
    isLoading: false,
    error: null,

    fetchCampaigns: async (telegramId) => {
        try {
            set({ isLoading: true });
            const response = await fetch(`${API_BASE}/campaigns`, {
                headers: {
                    'X-Telegram-Id': telegramId.toString(),
                },
            });

            if (response.ok) {
                const campaigns = await response.json();
                set({ campaigns, isLoading: false });
            }
        } catch (error) {
            console.error('Fetch campaigns error:', error);
            set({ error: 'Ошибка загрузки кампаний', isLoading: false });
        }
    },

    createCampaign: async (telegramId, name, totalBudget) => {
        try {
            const response = await fetch(`${API_BASE}/campaigns`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'X-Telegram-Id': telegramId.toString(),
                },
                body: JSON.stringify({ name, totalBudget }),
            });

            if (response.ok) {
                const campaign = await response.json();
                set((state) => ({ campaigns: [...state.campaigns, campaign] }));
                return campaign;
            }
            return null;
        } catch (error) {
            console.error('Create campaign error:', error);
            return null;
        }
    },

    updateCampaign: async (id, data) => {
        try {
            const response = await fetch(`${API_BASE}/campaigns/${id}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(data),
            });

            if (response.ok) {
                const updatedCampaign = await response.json();
                set((state) => ({
                    campaigns: state.campaigns.map((c) =>
                        c.id === id ? updatedCampaign : c
                    ),
                }));
                return updatedCampaign;
            }
            return null;
        } catch (error) {
            console.error('Update campaign error:', error);
            return null;
        }
    },

    fetchAdsSets: async (telegramId) => {
        try {
            set({ isLoading: true });
            const response = await fetch(`${API_BASE}/adsets/my`, {
                headers: {
                    'X-Telegram-Id': telegramId.toString(),
                },
            });

            if (response.ok) {
                const adsSets = await response.json();
                set({ adsSets, isLoading: false });
            }
        } catch (error) {
            console.error('Fetch ads sets error:', error);
            set({ error: 'Ошибка загрузки адсетов', isLoading: false });
        }
    },

    createAdsSet: async (campaignId, data) => {
        try {
            const response = await fetch(`${API_BASE}/campaigns/${campaignId}/adsets`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify(data),
            });

            if (response.ok) {
                const adsSet = await response.json();
                set((state) => ({ adsSets: [...state.adsSets, adsSet] }));
                return adsSet;
            }
            return null;
        } catch (error) {
            console.error('Create ads set error:', error);
            return null;
        }
    },

    submitForModeration: async (adsSetId) => {
        try {
            const response = await fetch(`${API_BASE}/adsets/${adsSetId}/submit`, {
                method: 'POST',
            });

            if (response.ok) {
                const updatedAdsSet = await response.json();
                set((state) => ({
                    adsSets: state.adsSets.map((a) =>
                        a.id === adsSetId ? updatedAdsSet : a
                    ),
                }));
                return true;
            }
            return false;
        } catch (error) {
            console.error('Submit for moderation error:', error);
            return false;
        }
    },
}));
