import { useState } from 'react'
import { useUserStore } from '../store/userStore'
import { useTelegram } from '../hooks/useTelegram'

export default function Budget() {
    const { user, addBalance, fetchUser } = useUserStore()
    const { hapticFeedback, showAlert, showConfirm } = useTelegram()

    const [amount, setAmount] = useState('')
    const [paymentMethod, setPaymentMethod] = useState<'fiat' | 'crypto' | null>(null)
    const [isProcessing, setIsProcessing] = useState(false)

    const presetAmounts = [500, 1000, 2500, 5000, 10000, 25000]

    const handleSelectAmount = (value: number) => {
        setAmount(value.toString())
        hapticFeedback('light')
    }

    const handleTopUp = async () => {
        const numAmount = parseFloat(amount)
        if (!numAmount || numAmount <= 0) {
            showAlert('Введите корректную сумму')
            return
        }

        if (!paymentMethod) {
            showAlert('Выберите способ оплаты')
            return
        }

        const confirmed = await showConfirm(
            `Пополнить баланс на ${numAmount.toFixed(2)} ₽ через ${paymentMethod === 'fiat' ? 'карту' : 'криптовалюту'}?`
        )

        if (!confirmed) return

        setIsProcessing(true)

        // Simulate payment processing
        await new Promise((resolve) => setTimeout(resolve, 1500))

        // For MVP: directly add balance (in production - payment gateway integration)
        await addBalance(numAmount)
        await fetchUser()

        hapticFeedback('success')
        showAlert(`Баланс успешно пополнен на ${numAmount.toFixed(2)} ₽!`)

        setAmount('')
        setPaymentMethod(null)
        setIsProcessing(false)
    }

    return (
        <div className="animate-fade-in">
            <div className="page-header">
                <h1 className="page-title">💰 Бюджет</h1>
                <p className="page-subtitle">Пополняйте баланс для запуска рекламы</p>
            </div>

            {/* Balance card */}
            <div className="card balance-card">
                <div className="balance-amount">
                    {user?.balance?.toFixed(2) || '0.00'} ₽
                </div>
                <div className="balance-label">Текущий баланс</div>
            </div>

            {/* Top up form */}
            <div className="card">
                <h3 style={{ marginBottom: '16px' }}>Пополнение баланса</h3>

                {/* Preset amounts */}
                <div className="amount-buttons">
                    {presetAmounts.map((preset) => (
                        <button
                            key={preset}
                            className={`amount-btn ${amount === preset.toString() ? 'selected' : ''}`}
                            onClick={() => handleSelectAmount(preset)}
                        >
                            {preset.toLocaleString()} ₽
                        </button>
                    ))}
                </div>

                {/* Custom amount */}
                <div className="form-group">
                    <label className="form-label">Или введите сумму</label>
                    <input
                        type="number"
                        className="form-input"
                        placeholder="Сумма в рублях"
                        value={amount}
                        onChange={(e) => setAmount(e.target.value)}
                        min="100"
                    />
                    <p className="form-helper">Минимальная сумма пополнения: 100 ₽</p>
                </div>

                {/* Payment method selection */}
                <div className="form-group">
                    <label className="form-label">Способ оплаты</label>
                    <div style={{ display: 'flex', gap: '12px' }}>
                        <button
                            className={`btn ${paymentMethod === 'fiat' ? 'btn-primary' : 'btn-secondary'}`}
                            style={{ flex: 1 }}
                            onClick={() => {
                                setPaymentMethod('fiat')
                                hapticFeedback('light')
                            }}
                        >
                            💳 Банковская карта
                        </button>
                        <button
                            className={`btn ${paymentMethod === 'crypto' ? 'btn-primary' : 'btn-secondary'}`}
                            style={{ flex: 1 }}
                            onClick={() => {
                                setPaymentMethod('crypto')
                                hapticFeedback('light')
                            }}
                        >
                            ₿ Криптовалюта
                        </button>
                    </div>
                </div>

                {/* Crypto options */}
                {paymentMethod === 'crypto' && (
                    <div className="form-group animate-fade-in">
                        <label className="form-label">Выберите криптовалюту</label>
                        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '8px' }}>
                            {['BTC', 'ETH', 'USDT', 'TON', 'SOL', 'USDC'].map((crypto) => (
                                <button
                                    key={crypto}
                                    className="btn btn-secondary"
                                    style={{ padding: '12px' }}
                                >
                                    {crypto}
                                </button>
                            ))}
                        </div>
                        <p className="form-helper" style={{ marginTop: '12px' }}>
                            ⚠️ В MVP криптоплатежи работают в демо-режиме
                        </p>
                    </div>
                )}

                {/* Submit button */}
                <button
                    className="btn btn-success btn-block"
                    onClick={handleTopUp}
                    disabled={isProcessing || !amount || parseFloat(amount) < 100 || !paymentMethod}
                    style={{ marginTop: '16px' }}
                >
                    {isProcessing ? (
                        <>
                            <div className="spinner" style={{ width: '20px', height: '20px', borderWidth: '2px' }}></div>
                            Обработка...
                        </>
                    ) : (
                        '💳 Пополнить баланс'
                    )}
                </button>
            </div>

            {/* Transaction history (placeholder) */}
            <div className="card">
                <h3 style={{ marginBottom: '16px' }}>История транзакций</h3>
                <div className="empty-state" style={{ padding: '24px' }}>
                    <div className="empty-icon" style={{ fontSize: '40px' }}>📋</div>
                    <p className="empty-text">История транзакций пока пуста</p>
                </div>
            </div>
        </div>
    )
}
