import { useEffect, useState } from 'react'
import { UserPlus, Users, RefreshCw } from 'lucide-react'
import { beneficiaryApi } from '../services/api'

const initialForm = {
  nom: '',
  prenom: '',
  rib: '',
  typePersonne: 'PHYSIQUE',
}

export default function Beneficiaries() {
  const [beneficiaries, setBeneficiaries] = useState([])
  const [form, setForm] = useState(initialForm)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadBeneficiaries = async () => {
    setLoading(true)
    setError('')
    try {
      const { data } = await beneficiaryApi.getAll()
      setBeneficiaries(Array.isArray(data) ? data : [])
    } catch (e) {
      setError('Impossible de charger les bénéficiaires.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadBeneficiaries()
  }, [])

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setSuccess('')
    if (!/^\d{24}$/.test(form.rib)) {
      setError('Le RIB doit contenir exactement 24 chiffres.')
      return
    }
    try {
      await beneficiaryApi.create(form)
      setSuccess('Bénéficiaire créé avec succès.')
      setForm(initialForm)
      loadBeneficiaries()
    } catch (e) {
      setError(
        e.response?.data?.message ||
          "Erreur lors de la création du bénéficiaire.",
      )
    }
  }

  return (
    <div className="grid-two">
      <section className="card">
        <h2 className="card-title">
          <UserPlus size={20} /> Nouveau bénéficiaire
        </h2>
        <form onSubmit={handleSubmit} className="form">
          <label>
            Nom
            <input
              name="nom"
              value={form.nom}
              onChange={handleChange}
              placeholder="El Amrani"
              required
            />
          </label>
          <label>
            Prénom
            <input
              name="prenom"
              value={form.prenom}
              onChange={handleChange}
              placeholder="Yassine"
              required
            />
          </label>
          <label>
            RIB (24 chiffres)
            <input
              name="rib"
              value={form.rib}
              onChange={handleChange}
              placeholder="012345678901234567890123"
              maxLength={24}
              required
            />
          </label>
          <label>
            Type de personne
            <select
              name="typePersonne"
              value={form.typePersonne}
              onChange={handleChange}
            >
              <option value="PHYSIQUE">Physique</option>
              <option value="MORALE">Morale</option>
            </select>
          </label>
          <button className="btn primary" type="submit">
            Créer le bénéficiaire
          </button>
          {error && <p className="alert error">{error}</p>}
          {success && <p className="alert success">{success}</p>}
        </form>
      </section>

      <section className="card">
        <h2 className="card-title">
          <Users size={20} /> Bénéficiaires
          <button className="btn ghost icon" onClick={loadBeneficiaries} title="Rafraîchir">
            <RefreshCw size={16} className={loading ? 'spin' : ''} />
          </button>
        </h2>
        <div className="table-wrapper">
          <table>
            <thead>
              <tr>
                <th>Nom</th>
                <th>Prénom</th>
                <th>RIB</th>
                <th>Type</th>
              </tr>
            </thead>
            <tbody>
              {beneficiaries.length === 0 && !loading && (
                <tr>
                  <td colSpan={4} className="empty">
                    Aucun bénéficiaire enregistré.
                  </td>
                </tr>
              )}
              {beneficiaries.map((b) => (
                <tr key={b.id}>
                  <td>{b.nom}</td>
                  <td>{b.prenom}</td>
                  <td className="mono">{b.rib}</td>
                  <td>
                    <span className={`badge ${b.typePersonne === 'MORALE' ? 'info' : 'neutral'}`}>
                      {b.typePersonne}
                    </span>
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
