// Telegram WebApp types
declare global {
    interface Window {
        Telegram: {
            WebApp: TelegramWebApp;
        };
    }
}

interface TelegramWebApp {
    ready: () => void;
    expand: () => void;
    close: () => void;
    initData: string;
    initDataUnsafe: {
        user?: TelegramUser;
        query_id?: string;
        auth_date?: number;
        hash?: string;
    };
    backgroundColor: string;
    themeParams: {
        bg_color?: string;
        text_color?: string;
        hint_color?: string;
        link_color?: string;
        button_color?: string;
        button_text_color?: string;
        secondary_bg_color?: string;
    };
    MainButton: {
        text: string;
        color: string;
        textColor: string;
        isVisible: boolean;
        isActive: boolean;
        show: () => void;
        hide: () => void;
        onClick: (callback: () => void) => void;
        offClick: (callback: () => void) => void;
        enable: () => void;
        disable: () => void;
        showProgress: (leaveActive?: boolean) => void;
        hideProgress: () => void;
        setText: (text: string) => void;
    };
    BackButton: {
        isVisible: boolean;
        show: () => void;
        hide: () => void;
        onClick: (callback: () => void) => void;
        offClick: (callback: () => void) => void;
    };
    showAlert: (message: string, callback?: () => void) => void;
    showConfirm: (message: string, callback?: (confirmed: boolean) => void) => void;
    showPopup: (params: {
        title?: string;
        message: string;
        buttons?: Array<{
            id: string;
            type?: 'default' | 'ok' | 'close' | 'cancel' | 'destructive';
            text: string;
        }>;
    }, callback?: (buttonId: string) => void) => void;
    HapticFeedback: {
        impactOccurred: (style: 'light' | 'medium' | 'heavy' | 'rigid' | 'soft') => void;
        notificationOccurred: (type: 'error' | 'success' | 'warning') => void;
        selectionChanged: () => void;
    };
}

interface TelegramUser {
    id: number;
    first_name: string;
    last_name?: string;
    username?: string;
    language_code?: string;
    photo_url?: string;
    is_premium?: boolean;
}

export function useTelegram() {
    const tg = window.Telegram?.WebApp;
    const user = tg?.initDataUnsafe?.user;
    const initData = tg?.initData;

    const showAlert = (message: string) => {
        if (tg) {
            tg.showAlert(message);
        } else {
            alert(message);
        }
    };

    const showConfirm = (message: string): Promise<boolean> => {
        return new Promise((resolve) => {
            if (tg) {
                tg.showConfirm(message, resolve);
            } else {
                resolve(window.confirm(message));
            }
        });
    };

    const hapticFeedback = (type: 'success' | 'error' | 'warning' | 'light' | 'medium' | 'heavy') => {
        if (tg?.HapticFeedback) {
            if (['success', 'error', 'warning'].includes(type)) {
                tg.HapticFeedback.notificationOccurred(type as 'success' | 'error' | 'warning');
            } else {
                tg.HapticFeedback.impactOccurred(type as 'light' | 'medium' | 'heavy');
            }
        }
    };

    return {
        tg,
        user,
        initData,
        showAlert,
        showConfirm,
        hapticFeedback
    };
}
