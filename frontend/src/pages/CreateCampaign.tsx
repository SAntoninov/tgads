import { useState, useEffect } from 'react'
import { useUserStore } from '../store/userStore'
import { useCampaignStore } from '../store/campaignStore'
import { useTelegram } from '../hooks/useTelegram'

export default function CreateCampaign() {
    const { user } = useUserStore()
    const { campaigns, createCampaign, createAdsSet, submitForModeration, fetchCampaigns } = useCampaignStore()
    const { hapticFeedback, showAlert } = useTelegram()

    // Campaign form
    const [campaignName, setCampaignName] = useState('')
    const [campaignBudget, setCampaignBudget] = useState('')
    const [selectedCampaignId, setSelectedCampaignId] = useState<number | null>(null)

    // Ads set form
    const [adText, setAdText] = useState('')
    const [ctaText, setCtaText] = useState('')
    const [ctaUrl, setCtaUrl] = useState('')
    const [ageFrom, setAgeFrom] = useState('18')
    const [ageTo, setAgeTo] = useState('65')
    const [gender, setGender] = useState('all')
    const [interests, setInterests] = useState<string[]>([])
    const [newInterest, setNewInterest] = useState('')

    const [step, setStep] = useState<'campaign' | 'adset'>('campaign')
    const [isSubmitting, setIsSubmitting] = useState(false)

    useEffect(() => {
        if (user) {
            fetchCampaigns(user.telegramId)
        }
    }, [user, fetchCampaigns])

    const handleCreateCampaign = async () => {
        if (!user || !campaignName.trim()) {
            showAlert('Введите название кампании')
            return
        }

        setIsSubmitting(true)
        const campaign = await createCampaign(
            user.telegramId,
            campaignName.trim(),
            parseFloat(campaignBudget) || 0
        )

        if (campaign) {
            hapticFeedback('success')
            setSelectedCampaignId(campaign.id)
            setStep('adset')
            setCampaignName('')
            setCampaignBudget('')
        } else {
            hapticFeedback('error')
            showAlert('Ошибка создания кампании')
        }
        setIsSubmitting(false)
    }

    const handleAddInterest = () => {
        if (newInterest.trim() && !interests.includes(newInterest.trim())) {
            setInterests([...interests, newInterest.trim()])
            setNewInterest('')
        }
    }

    const handleRemoveInterest = (interest: string) => {
        setInterests(interests.filter(i => i !== interest))
    }

    const handleCreateAdsSet = async () => {
        if (!selectedCampaignId) {
            showAlert('Сначала создайте или выберите кампанию')
            return
        }

        if (!adText.trim()) {
            showAlert('Введите текст рекламы')
            return
        }

        if (adText.length > 180) {
            showAlert('Текст должен быть не более 180 символов')
            return
        }

        const urlRegex = /^(https?|ftp):\/\/[^\s/$.?#].[^\s]*$/i;
        if (ctaUrl && !urlRegex.test(ctaUrl)) {
            showAlert('Введите корректный URL (http/https)')
            return
        }

        setIsSubmitting(true)
        const adsSet = await createAdsSet(selectedCampaignId, {
            text: adText.trim(),
            ctaText: ctaText.trim() || undefined,
            ctaUrl: ctaUrl.trim() || undefined,
            targetingAgeFrom: parseInt(ageFrom) || 18,
            targetingAgeTo: parseInt(ageTo) || 65,
            targetingGender: gender,
            interests,
        })

        if (adsSet) {
            // Submit for moderation
            const submitted = await submitForModeration(adsSet.id)

            if (submitted) {
                hapticFeedback('success')
                showAlert('Адсет создан и отправлен на модерацию!')

                // Reset form
                setAdText('')
                setCtaText('')
                setCtaUrl('')
                setAgeFrom('18')
                setAgeTo('65')
                setGender('all')
                setInterests([])
                setStep('campaign')
                setSelectedCampaignId(null)
            } else {
                showAlert('Адсет создан, но ошибка отправки на модерацию')
            }
        } else {
            hapticFeedback('error')
            showAlert('Ошибка создания адсета')
        }
        setIsSubmitting(false)
    }

    const charCountClass = adText.length > 180 ? 'error' : adText.length > 150 ? 'warning' : ''

    return (
        <div className="animate-fade-in">
            <div className="page-header">
                <h1 className="page-title">
                    {step === 'campaign' ? '🎯 Создание кампании' : '📝 Создание адсета'}
                </h1>
                <p className="page-subtitle">
                    {step === 'campaign'
                        ? 'Создайте новую рекламную кампанию'
                        : 'Настройте креатив и таргетинг'
                    }
                </p>
            </div>

            {step === 'campaign' ? (
                <div className="card">
                    <div className="form-group">
                        <label className="form-label">Название кампании *</label>
                        <input
                            type="text"
                            className="form-input"
                            placeholder="Например: Летняя акция 2024"
                            value={campaignName}
                            onChange={(e) => setCampaignName(e.target.value)}
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Бюджет (₽)</label>
                        <input
                            type="number"
                            className="form-input"
                            placeholder="1000"
                            value={campaignBudget}
                            onChange={(e) => setCampaignBudget(e.target.value)}
                        />
                        <p className="form-helper">Опционально. Можно указать позже.</p>
                    </div>

                    <button
                        className="btn btn-primary btn-block"
                        onClick={handleCreateCampaign}
                        disabled={isSubmitting || !campaignName.trim()}
                    >
                        {isSubmitting ? 'Создание...' : 'Создать кампанию →'}
                    </button>

                    {campaigns.length > 0 && (
                        <div style={{ marginTop: '24px', paddingTop: '24px', borderTop: '1px solid var(--border-color)' }}>
                            <p className="form-label">Или выберите существующую кампанию:</p>
                            {campaigns.map((campaign) => (
                                <button
                                    key={campaign.id}
                                    className="btn btn-secondary btn-block"
                                    style={{ marginTop: '8px', justifyContent: 'flex-start' }}
                                    onClick={() => {
                                        setSelectedCampaignId(campaign.id)
                                        setStep('adset')
                                    }}
                                >
                                    📁 {campaign.name}
                                </button>
                            ))}
                        </div>
                    )}
                </div>
            ) : (
                <div className="card">
                    <div className="form-group">
                        <label className="form-label">Текст рекламы * (макс. 180 символов)</label>
                        <textarea
                            className="form-textarea"
                            placeholder="Напишите привлекательный текст для вашей рекламы..."
                            value={adText}
                            onChange={(e) => setAdText(e.target.value)}
                            maxLength={180}
                        />
                        <div className={`char-counter ${charCountClass}`}>
                            {adText.length}/180
                        </div>
                    </div>

                    <div className="form-group">
                        <label className="form-label">Текст кнопки (CTA)</label>
                        <input
                            type="text"
                            className="form-input"
                            placeholder="Узнать больше"
                            value={ctaText}
                            onChange={(e) => setCtaText(e.target.value)}
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Ссылка кнопки</label>
                        <input
                            type="url"
                            className="form-input"
                            placeholder="https://example.com"
                            value={ctaUrl}
                            onChange={(e) => setCtaUrl(e.target.value)}
                        />
                    </div>

                    {/* Targeting section */}
                    <div className="targeting-section">
                        <h3 className="targeting-title">🎯 Таргетинг</h3>

                        <div className="form-group">
                            <label className="form-label">Возраст</label>
                            <div className="age-range">
                                <input
                                    type="number"
                                    className="form-input"
                                    placeholder="От"
                                    value={ageFrom}
                                    onChange={(e) => setAgeFrom(e.target.value)}
                                    min="13"
                                    max="99"
                                />
                                <span>—</span>
                                <input
                                    type="number"
                                    className="form-input"
                                    placeholder="До"
                                    value={ageTo}
                                    onChange={(e) => setAgeTo(e.target.value)}
                                    min="13"
                                    max="99"
                                />
                            </div>
                        </div>

                        <div className="form-group">
                            <label className="form-label">Пол</label>
                            <div className="gender-options">
                                {['all', 'male', 'female'].map((g) => (
                                    <div
                                        key={g}
                                        className={`gender-option ${gender === g ? 'selected' : ''}`}
                                        onClick={() => setGender(g)}
                                    >
                                        {g === 'all' ? '👥 Все' : g === 'male' ? '👨 Муж' : '👩 Жен'}
                                    </div>
                                ))}
                            </div>
                        </div>

                        <div className="form-group">
                            <label className="form-label">Интересы</label>
                            <div style={{ display: 'flex', gap: '8px' }}>
                                <input
                                    type="text"
                                    className="form-input"
                                    placeholder="Добавить интерес"
                                    value={newInterest}
                                    onChange={(e) => setNewInterest(e.target.value)}
                                    onKeyPress={(e) => e.key === 'Enter' && handleAddInterest()}
                                />
                                <button className="btn btn-secondary" onClick={handleAddInterest}>
                                    +
                                </button>
                            </div>
                            {interests.length > 0 && (
                                <div className="interests-input">
                                    {interests.map((interest) => (
                                        <span key={interest} className="interest-tag">
                                            {interest}
                                            <button onClick={() => handleRemoveInterest(interest)}>×</button>
                                        </span>
                                    ))}
                                </div>
                            )}
                        </div>
                    </div>

                    <div style={{ display: 'flex', gap: '12px', marginTop: '24px' }}>
                        <button
                            className="btn btn-secondary"
                            onClick={() => {
                                setStep('campaign')
                                setSelectedCampaignId(null)
                            }}
                            style={{ flex: 1 }}
                        >
                            ← Назад
                        </button>
                        <button
                            className="btn btn-primary"
                            onClick={handleCreateAdsSet}
                            disabled={isSubmitting || !adText.trim() || adText.length > 180}
                            style={{ flex: 2 }}
                        >
                            {isSubmitting ? 'Отправка...' : '🚀 Отправить на модерацию'}
                        </button>
                    </div>
                </div>
            )}
        </div>
    )
}
