import { useEffect } from 'react'
import { useUserStore } from '../store/userStore'
import { useCampaignStore } from '../store/campaignStore'
import { Play, Pause } from 'lucide-react'

export default function MyCampaigns() {
    const { user } = useUserStore()
    const { campaigns, adsSets, isLoading, fetchCampaigns, fetchAdsSets, updateCampaign } = useCampaignStore()

    useEffect(() => {
        if (user) {
            fetchCampaigns(user.telegramId)
            fetchAdsSets(user.telegramId)
        }
    }, [user, fetchCampaigns, fetchAdsSets])

    const getStatusLabel = (status: string) => {
        const labels: Record<string, string> = {
            draft: 'Черновик',
            on_moderation: 'На модерации',
            approved: 'Одобрен',
            rejected: 'Отклонён',
            needs_revision: 'Требует доработки',
            active: 'Активна',
            paused: 'Приостановлена',
            finished: 'Завершена',
        }
        return labels[status] || status
    }

    const getCampaignAdsSets = (campaignId: number) => {
        return adsSets.filter(a => a.campaignId === campaignId)
    }

    const getTotalStats = () => {
        return adsSets.reduce(
            (acc, ads) => ({
                impressions: acc.impressions + (ads.impressions || 0),
                clicks: acc.clicks + (ads.clicks || 0),
            }),
            { impressions: 0, clicks: 0 }
        )
    }

    const totalStats = getTotalStats()
    const ctr = totalStats.impressions > 0
        ? ((totalStats.clicks / totalStats.impressions) * 100).toFixed(2)
        : '0.00'

    if (isLoading) {
        return (
            <div className="loading-screen" style={{ minHeight: 'auto', padding: '48px' }}>
                <div className="spinner"></div>
                <p>Загрузка кампаний...</p>
            </div>
        )
    }

    return (
        <div className="animate-fade-in">
            <div className="page-header">
                <div>
                    <h1 className="page-title">📊 Мои кампании</h1>
                    <p className="page-subtitle">Отслеживайте статистику и статус рекламы</p>
                </div>
            </div>

            {/* Overall stats */}
            <div className="card" style={{ marginBottom: '24px' }}>
                <h3 style={{ marginBottom: '12px', color: 'var(--text-secondary)' }}>Общая статистика</h3>
                <div className="stats-grid">
                    <div className="stat-item">
                        <div className="stat-value">{totalStats.impressions.toLocaleString()}</div>
                        <div className="stat-label">Показов</div>
                    </div>
                    <div className="stat-item">
                        <div className="stat-value">{totalStats.clicks.toLocaleString()}</div>
                        <div className="stat-label">Кликов</div>
                    </div>
                    <div className="stat-item">
                        <div className="stat-value">{ctr}%</div>
                        <div className="stat-label">CTR</div>
                    </div>
                    <div className="stat-item">
                        <div className="stat-value">{campaigns.length}</div>
                        <div className="stat-label">Кампаний</div>
                    </div>
                </div>
            </div>

            {/* Campaigns list */}
            {campaigns.length === 0 ? (
                <div className="empty-state">
                    <div className="empty-icon">📭</div>
                    <h3 className="empty-title">Нет кампаний</h3>
                    <p className="empty-text">Создайте первую рекламную кампанию</p>
                </div>
            ) : (
                campaigns.map((campaign) => {
                    const campaignAdsSets = getCampaignAdsSets(campaign.id)
                    const campaignStats = campaignAdsSets.reduce(
                        (acc, ads) => ({
                            impressions: acc.impressions + (ads.impressions || 0),
                            clicks: acc.clicks + (ads.clicks || 0),
                        }),
                        { impressions: 0, clicks: 0 }
                    )

                    // Check if there is ANY active campaign (to disable others)
                    const activeCampaign = campaigns.find(c => c.status === 'active');
                    const isAnyActive = !!activeCampaign;
                    const isOtherActive = isAnyActive && activeCampaign?.id !== campaign.id;

                    return (
                        <div key={campaign.id} className="card">
                            <div className="card-header">
                                <div>
                                    <h3 className="card-title">{campaign.name}</h3>
                                    <p style={{ fontSize: '13px', color: 'var(--text-muted)', marginTop: '4px' }}>
                                        Бюджет: {campaign.totalBudget?.toFixed(2) || '0.00'} ₽
                                    </p>
                                </div>
                                <span className={`status-badge status-${campaign.status}`}>
                                    {getStatusLabel(campaign.status)}
                                </span>
                            </div>

                            <div style={{ display: 'flex', gap: '8px', marginTop: '12px', marginBottom: '12px' }}>
                                {(campaign.status === 'draft' || campaign.status === 'paused') && (
                                    <button
                                        className={`btn ${isOtherActive ? 'btn-disabled' : 'btn-primary'}`}
                                        onClick={() => {
                                            if (isOtherActive) {
                                                alert('Можно запустить только одну кампанию одновременно! Остановите другую, чтобы запустить эту.');
                                                return;
                                            }
                                            updateCampaign(campaign.id, { status: 'active' })
                                        }}
                                        disabled={isOtherActive}
                                        style={{
                                            padding: '8px 16px',
                                            display: 'flex',
                                            alignItems: 'center',
                                            gap: '6px',
                                            opacity: isOtherActive ? 0.5 : 1,
                                            cursor: isOtherActive ? 'not-allowed' : 'pointer'
                                        }}
                                    >
                                        <Play size={16} /> Запустить
                                    </button>
                                )}
                                {campaign.status === 'active' && (
                                    <button
                                        className="btn btn-secondary"
                                        onClick={() => updateCampaign(campaign.id, { status: 'paused' })}
                                        style={{ padding: '8px 16px', display: 'flex', alignItems: 'center', gap: '6px' }}
                                    >
                                        <Pause size={16} /> Пауза
                                    </button>
                                )}
                            </div>

                            {/* Campaign stats */}
                            <div className="stats-grid" style={{ marginTop: '12px' }}>
                                <div className="stat-item">
                                    <div className="stat-value" style={{ fontSize: '18px' }}>
                                        {campaignStats.impressions.toLocaleString()}
                                    </div>
                                    <div className="stat-label">Показов</div>
                                </div>
                                <div className="stat-item">
                                    <div className="stat-value" style={{ fontSize: '18px' }}>
                                        {campaignStats.clicks.toLocaleString()}
                                    </div>
                                    <div className="stat-label">Кликов</div>
                                </div>
                            </div>

                            {/* Ads sets */}
                            {campaignAdsSets.length > 0 && (
                                <div style={{ marginTop: '16px', paddingTop: '16px', borderTop: '1px solid var(--border-color)' }}>
                                    <p style={{ fontSize: '13px', color: 'var(--text-muted)', marginBottom: '12px' }}>
                                        Адсеты ({campaignAdsSets.length})
                                    </p>
                                    {campaignAdsSets.map((ads) => (
                                        <div
                                            key={ads.id}
                                            style={{
                                                padding: '12px',
                                                background: 'var(--bg-card)',
                                                borderRadius: 'var(--border-radius-sm)',
                                                marginBottom: '8px',
                                            }}
                                        >
                                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                                                <p style={{
                                                    fontSize: '14px',
                                                    flex: 1,
                                                    overflow: 'hidden',
                                                    textOverflow: 'ellipsis',
                                                    display: '-webkit-box',
                                                    WebkitLineClamp: 2,
                                                    WebkitBoxOrient: 'vertical',
                                                }}>
                                                    {ads.text}
                                                </p>
                                                <span className={`status-badge status-${ads.status}`} style={{ marginLeft: '12px', flexShrink: 0 }}>
                                                    {getStatusLabel(ads.status)}
                                                </span>
                                            </div>

                                            {ads.moderatorComment && (
                                                <p style={{
                                                    fontSize: '12px',
                                                    color: 'var(--warning)',
                                                    marginTop: '8px',
                                                    padding: '8px',
                                                    background: 'rgba(253, 203, 110, 0.1)',
                                                    borderRadius: '4px'
                                                }}>
                                                    💬 {ads.moderatorComment}
                                                </p>
                                            )}

                                            <div style={{
                                                display: 'flex',
                                                gap: '16px',
                                                marginTop: '8px',
                                                fontSize: '12px',
                                                color: 'var(--text-muted)'
                                            }}>
                                                <span>👁 {ads.impressions || 0}</span>
                                                <span>👆 {ads.clicks || 0}</span>
                                                <span>🎯 {ads.targetingGender === 'all' ? 'Все' : ads.targetingGender === 'male' ? 'Муж' : 'Жен'}</span>
                                                <span>📅 {ads.targetingAgeFrom}-{ads.targetingAgeTo}</span>
                                            </div>
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    )
                })
            )}
        </div>
    )
}
