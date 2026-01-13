import { Outlet, NavLink, useLocation } from 'react-router-dom'
import { useUserStore } from '../store/userStore'

export default function Layout() {
    const location = useLocation()
    const { user } = useUserStore()

    const navItems = [
        { path: '/campaigns/create', icon: '➕', label: 'Создать' },
        { path: '/campaigns', icon: '📊', label: 'Кампании' },
        { path: '/channels', icon: '📢', label: 'Каналы' },
        { path: '/budget', icon: '💰', label: 'Бюджет' },
        { path: '/support', icon: '💬', label: 'Поддержка' },
    ]

    if (user?.isAdmin) {
        navItems.push({ path: '/admin', icon: '🛡️', label: 'Админ' })
    }

    return (
        <div className="layout">
            {/* Header with user info */}
            {user && (
                <header style={{
                    padding: '12px 16px',
                    display: 'flex',
                    alignItems: 'center',
                    gap: '12px',
                    borderBottom: '1px solid var(--border-color)'
                }}>
                    <div style={{
                        width: '40px',
                        height: '40px',
                        borderRadius: '50%',
                        background: 'linear-gradient(135deg, var(--primary), var(--secondary))',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        fontSize: '18px',
                        fontWeight: 'bold'
                    }}>
                        {user.firstName?.[0] || user.username?.[0] || '👤'}
                    </div>
                    <div style={{ flex: 1 }}>
                        <div style={{ fontWeight: 600, fontSize: '15px' }}>
                            {user.firstName || user.username || 'Пользователь'}
                        </div>
                        <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                            Баланс: {user.balance?.toFixed(2) || '0.00'} ₽
                        </div>
                    </div>
                </header>
            )}

            {/* Main content */}
            <main className="main-content">
                <Outlet />
            </main>

            {/* Bottom navigation */}
            <nav className="nav-bar">
                <ul className="nav-list">
                    {navItems.map((item) => (
                        <li key={item.path} className="nav-item">
                            <NavLink
                                to={item.path}
                                className={({ isActive }) =>
                                    `nav-link ${isActive ? 'active' : ''}`
                                }
                            >
                                <span className="nav-icon">{item.icon}</span>
                                <span>{item.label}</span>
                            </NavLink>
                        </li>
                    ))}
                </ul>
            </nav>
        </div>
    )
}
