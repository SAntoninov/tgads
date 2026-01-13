import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { useEffect } from 'react'
import Layout from './components/Layout'
import CreateCampaign from './pages/CreateCampaign'
import MyCampaigns from './pages/MyCampaigns'
import Budget from './pages/Budget'
import Support from './pages/Support'
import MyChannels from './pages/MyChannels'
import AdminDashboard from './pages/AdminDashboard'
import { useUserStore } from './store/userStore'
import { useTelegram } from './hooks/useTelegram'

function App() {
    const { tg, user: tgUser } = useTelegram()
    const { authenticate, isLoading } = useUserStore()

    useEffect(() => {
        // Initialize Telegram WebApp
        if (tg) {
            tg.ready()
            tg.expand()

            // Set theme colors
            document.documentElement.style.setProperty('--tg-theme-bg-color', tg.backgroundColor || '#1a1a2e')
            document.documentElement.style.setProperty('--tg-theme-text-color', tg.themeParams.text_color || '#ffffff')
            document.documentElement.style.setProperty('--tg-theme-button-color', tg.themeParams.button_color || '#6c5ce7')
            document.documentElement.style.setProperty('--tg-theme-secondary-bg-color', tg.themeParams.secondary_bg_color || '#16213e')
        }

        // Authenticate user
        if (tgUser) {
            authenticate(
                tgUser.id,
                tgUser.username || undefined,
                tgUser.first_name
            )
        } else {
            // If no Telegram user, use Dev/Mock user
            useUserStore.getState().authenticateDev()
        }
    }, [tg, tgUser, authenticate])

    if (isLoading) {
        return (
            <div className="loading-screen">
                <div className="spinner"></div>
                <p>Загрузка...</p>
                <button
                    onClick={() => useUserStore.setState({ isLoading: false })}
                    style={{
                        marginTop: 20,
                        padding: '10px 20px',
                        background: 'transparent',
                        border: '1px solid #666',
                        color: '#fff',
                        borderRadius: 8,
                        cursor: 'pointer'
                    }}
                >
                    Отмена загрузки (Debug)
                </button>
            </div>
        )
    }

    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<Layout />}>
                    <Route index element={<Navigate to="/campaigns/create" replace />} />
                    <Route path="campaigns/create" element={<CreateCampaign />} />
                    <Route path="campaigns" element={<MyCampaigns />} />
                    <Route path="channels" element={<MyChannels />} />
                    <Route path="budget" element={<Budget />} />
                    <Route path="support" element={<Support />} />
                    <Route path="admin" element={<AdminDashboard />} />
                </Route>
            </Routes>
        </BrowserRouter>
    )
}

export default App
