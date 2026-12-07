import { useEffect, useState } from 'react'
import { Send, RefreshCw, Play, XCircle } from 'lucide-react'
import { transferApi } from '../services/api'

const initialForm = {
  sourceRib: '',
  destinationRib: '',
  amount: '',
  type: 'NORMAL',
}

const stateClass = {
  PENDING: 'warning',
  EXECUTED: 'success',
  REJECTED: 'danger',
  CANCELED: 'neutral',
}

export default function Transfers() {
  const [transfers, setTransfers] = useState([])
  const [form, setForm] = useState(initialForm)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadTransfers = async () => {
    setLoading(true)
    setError('')
    try {
      const { data } = await transferApi.getAll()
      setTransfers(Array.isArray(data) ? data : [])
    } catch (e) {
      setError('Impossible de charger les virements.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadTransfers()
  }, [])

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    const amount = Number(form.amount)
    if (!Number.isFinite(amount) || amount <= 100) {
      setError('Le montant du virement doit être strictement supérieur à 100 DH.')
      return
    }
    try {
      await transferApi.create({
        sourceRib: form.sourceRib,
        destinationRib: form.destinationRib,
        amount,
        type: form.type,
      })
      setSuccess('Virement créé avec succès.')
      setForm(initialForm)
      loadTransfers()
    } catch (e) {
      setError(
        e.response?.data?.message || 'Erreur lors de la création du virement.',
      )
    }
  }

  const changeStatus = async (id, state) => {
    setError('')
    setSuccess('')
    try {
      await transferApi.changeStatus(id, state)
      setSuccess(`Statut mis à jour : ${state}.`)
      loadTransfers()
    } catch (e) {
      setError(
        e.response?.data?.message ||
          'Transition de statut refusée par le service.',
      )
    }
  }

  return (
    <div className="grid-two">
      <section className="card">
        <h2 className="card-title">
          <Send size={20} /> Nouveau virement
        </h2>
        <form onSubmit={handleSubmit} className="form">
          <label>
            RIB source
            <input
              name="sourceRib"
              value={form.sourceRib}
              onChange={handleChange}
              placeholder="012345678901234567890123"
              required
            />
          </label>
          <label>
            RIB destination
            <input
              name="destinationRib"
              value={form.destinationRib}
              onChange={handleChange}
              placeholder="123456789012345678901234"
              required
            />
          </label>
          <label>
            Montant (DH)
            <input
              name="amount"
              type="number"
              min="100.01"
              step="0.01"
              value={form.amount}
              onChange={handleChange}
              placeholder="1500"
              required
            />
          </label>
          <label>
            Type de virement
            <select name="type" value={form.type} onChange={handleChange}>
              <option value="NORMAL">Normal</option>
              <option value="INSTANTANE">Instantané</option>
            </select>
          </label>
          <button className="btn primary" type="submit">
            Créer le virement
          </button>
          {error && <p className="alert error">{error}</p>}
          {success && <p className="alert success">{success}</p>}
        </form>
      </section>

      <section className="card">
        <h2 className="card-title">
          <RefreshCw size={20} /> Virements
          <button className="btn ghost icon" onClick={loadTransfers} title="Rafraîchir">
            <RefreshCw size={16} className={loading ? 'spin' : ''} />
          </button>
        </h2>
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Source</th>
                <th>Destination</th>
                <th>Montant</th>
                <th>Type</th>
                <th>État</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {transfers.length === 0 && !loading && (
                <tr>
                  <td colSpan={6} className="empty">
                    Aucun virement enregistré.
                  </td>
                </tr>
              )}
              {transfers.map((t) => (
                <tr key={t.id}>
                  <td className="mono">{t.sourceRib}</td>
                  <td className="mono">{t.destinationRib}</td>
                  <td>{Number(t.amount).toLocaleString('fr-MA')} DH</td>
                  <td>{t.type}</td>
                  <td>
                    <span className={`badge ${stateClass[t.state] || 'neutral'}`}>
                      {t.state}
                    </span>
                  </td>
                  <td className="actions">
                    <button
                      className="btn success tiny"
                      disabled={t.state === 'EXECUTED'}
                      onClick={() => changeStatus(t.id, 'EXECUTED')}
                    >
                      <Play size={12} /> Exécuter
                    </button>
                    <button
                      className="btn danger tiny"
                      disabled={t.state === 'CANCELED' || t.state === 'EXECUTED'}
                      onClick={() => changeStatus(t.id, 'CANCELED')}
                    >
                      <XCircle size={12} /> Annuler
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}
