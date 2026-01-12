import { useState, useEffect } from 'react'
import { useUserStore } from '../store/userStore'
import { useTicketStore } from '../store/ticketStore'
import { useTelegram } from '../hooks/useTelegram'

export default function Support() {
    const { user } = useUserStore()
    const { tickets, isLoading, fetchTickets, createTicket } = useTicketStore()
    const { hapticFeedback, showAlert } = useTelegram()

    const [subject, setSubject] = useState('')
    const [message, setMessage] = useState('')
    const [isSubmitting, setIsSubmitting] = useState(false)
    const [showForm, setShowForm] = useState(false)

    useEffect(() => {
        if (user) {
            fetchTickets(user.telegramId)
        }
    }, [user, fetchTickets])

    const handleSubmit = async () => {
        if (!user) return

        if (!subject.trim() || !message.trim()) {
            showAlert('Заполните все поля')
            return
        }

        setIsSubmitting(true)
        const ticket = await createTicket(user.telegramId, subject.trim(), message.trim())

        if (ticket) {
            hapticFeedback('success')
            showAlert('Тикет успешно создан! Мы ответим вам в ближайшее время.')
            setSubject('')
            setMessage('')
            setShowForm(false)
        } else {
            hapticFeedback('error')
            showAlert('Ошибка создания тикета')
        }
        setIsSubmitting(false)
    }

    const getStatusLabel = (status: string) => {
        const labels: Record<string, string> = {
            open: 'Открыт',
            in_progress: 'В работе',
            resolved: 'Решён',
            closed: 'Закрыт',
        }
        return labels[status] || status
    }

    const formatDate = (dateString: string) => {
        const date = new Date(dateString)
        return date.toLocaleDateString('ru-RU', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
        })
    }

    if (isLoading) {
        return (
            <div className="loading-screen" style={{ minHeight: 'auto', padding: '48px' }}>
                <div className="spinner"></div>
                <p>Загрузка...</p>
            </div>
        )
    }

    return (
        <div className="animate-fade-in">
            <div className="page-header">
                <h1 className="page-title">💬 Поддержка</h1>
                <p className="page-subtitle">Задайте вопрос или сообщите о проблеме</p>
            </div>

            {/* Create ticket button */}
            {!showForm && (
                <button
                    className="btn btn-primary btn-block"
                    onClick={() => {
                        setShowForm(true)
                        hapticFeedback('light')
                    }}
                    style={{ marginBottom: '24px' }}
                >
                    ✉️ Создать новый тикет
                </button>
            )}

            {/* Create ticket form */}
            {showForm && (
                <div className="card animate-fade-in">
                    <h3 style={{ marginBottom: '16px' }}>Новое обращение</h3>

                    <div className="form-group">
                        <label className="form-label">Тема *</label>
                        <input
                            type="text"
                            className="form-input"
                            placeholder="Кратко опишите проблему"
                            value={subject}
                            onChange={(e) => setSubject(e.target.value)}
                        />
                    </div>

                    <div className="form-group">
                        <label className="form-label">Сообщение *</label>
                        <textarea
                            className="form-textarea"
                            placeholder="Опишите подробно вашу проблему или вопрос..."
                            value={message}
                            onChange={(e) => setMessage(e.target.value)}
                            rows={5}
                        />
                    </div>

                    <div style={{ display: 'flex', gap: '12px' }}>
                        <button
                            className="btn btn-secondary"
                            onClick={() => setShowForm(false)}
                            style={{ flex: 1 }}
                        >
                            Отмена
                        </button>
                        <button
                            className="btn btn-primary"
                            onClick={handleSubmit}
                            disabled={isSubmitting || !subject.trim() || !message.trim()}
                            style={{ flex: 2 }}
                        >
                            {isSubmitting ? 'Отправка...' : '📨 Отправить'}
                        </button>
                    </div>
                </div>
            )}

            {/* Tickets list */}
            <div style={{ marginTop: '16px' }}>
                <h3 style={{ marginBottom: '16px', color: 'var(--text-secondary)' }}>
                    Мои обращения ({tickets.length})
                </h3>

                {tickets.length === 0 ? (
                    <div className="empty-state">
                        <div className="empty-icon">📭</div>
                        <h3 className="empty-title">Нет обращений</h3>
                        <p className="empty-text">
                            У вас пока нет обращений в поддержку
                        </p>
                    </div>
                ) : (
                    tickets.map((ticket) => (
                        <div key={ticket.id} className="card" style={{ marginBottom: '12px' }}>
                            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                                <div style={{ flex: 1 }}>
                                    <h4 style={{ marginBottom: '4px' }}>{ticket.subject}</h4>
                                    <p style={{
                                        fontSize: '14px',
                                        color: 'var(--text-secondary)',
                                        marginBottom: '8px',
                                        overflow: 'hidden',
                                        textOverflow: 'ellipsis',
                                        display: '-webkit-box',
                                        WebkitLineClamp: 2,
                                        WebkitBoxOrient: 'vertical',
                                    }}>
                                        {ticket.message}
                                    </p>
                                </div>
                                <span
                                    className="status-badge"
                                    style={{
                                        background: ticket.status === 'resolved' || ticket.status === 'closed'
                                            ? 'rgba(0, 184, 148, 0.2)'
                                            : ticket.status === 'in_progress'
                                                ? 'rgba(253, 203, 110, 0.2)'
                                                : 'rgba(108, 92, 231, 0.2)',
                                        color: ticket.status === 'resolved' || ticket.status === 'closed'
                                            ? 'var(--success)'
                                            : ticket.status === 'in_progress'
                                                ? 'var(--warning)'
                                                : 'var(--primary-light)',
                                        marginLeft: '12px',
                                        flexShrink: 0,
                                    }}
                                >
                                    {getStatusLabel(ticket.status)}
                                </span>
                            </div>

                            {/* Admin reply */}
                            {ticket.adminReply && (
                                <div style={{
                                    marginTop: '12px',
                                    padding: '12px',
                                    background: 'rgba(0, 184, 148, 0.1)',
                                    borderRadius: 'var(--border-radius-sm)',
                                    borderLeft: '3px solid var(--success)',
                                }}>
                                    <p style={{ fontSize: '12px', color: 'var(--success)', marginBottom: '4px', fontWeight: 600 }}>
                                        💬 Ответ поддержки:
                                    </p>
                                    <p style={{ fontSize: '14px' }}>{ticket.adminReply}</p>
                                </div>
                            )}

                            <div style={{
                                marginTop: '12px',
                                fontSize: '12px',
                                color: 'var(--text-muted)',
                                display: 'flex',
                                justifyContent: 'space-between'
                            }}>
                                <span>#{ticket.id}</span>
                                <span>{formatDate(ticket.createdAt)}</span>
                            </div>
                        </div>
                    ))
                )}
            </div>

            {/* FAQ section */}
            <div className="card" style={{ marginTop: '24px' }}>
                <h3 style={{ marginBottom: '16px' }}>❓ Частые вопросы</h3>

                {[
                    { q: 'Как пополнить баланс?', a: 'Перейдите в раздел "Бюджет" и выберите способ оплаты.' },
                    { q: 'Сколько длится модерация?', a: 'Обычно модерация занимает от 1 до 24 часов.' },
                    { q: 'Почему мой адсет отклонён?', a: 'Проверьте комментарий модератора в разделе "Мои кампании".' },
                ].map((faq, index) => (
                    <div
                        key={index}
                        style={{
                            padding: '12px 0',
                            borderBottom: index < 2 ? '1px solid var(--border-color)' : 'none',
                        }}
                    >
                        <p style={{ fontWeight: 600, marginBottom: '4px' }}>{faq.q}</p>
                        <p style={{ fontSize: '14px', color: 'var(--text-secondary)' }}>{faq.a}</p>
                    </div>
                ))}
            </div>
        </div>
    )
}
