import { useState } from 'react'
import { Users, ArrowLeftRight, Bot, Landmark } from 'lucide-react'
import Beneficiaries from './components/Beneficiaries'
import Transfers from './components/Transfers'
import ChatBot from './components/ChatBot'

const tabs = [
  { id: 'beneficiaries', label: 'Bénéficiaires', icon: Users },
  { id: 'transfers', label: 'Virements', icon: ArrowLeftRight },
  { id: 'chatbot', label: 'Assistant IA', icon: Bot },
]

export default function App() {
  const [active, setActive] = useState('beneficiaries')

  return (
    <div className="app">
      <header className="topbar">
        <div className="brand">
          <Landmark size={22} />
          <span>eBanking</span>
          <small>Distributed · CQRS / Event Sourcing</small>
        </div>
        <nav className="nav">
          {tabs.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              className={`nav-item ${active === id ? 'active' : ''}`}
              onClick={() => setActive(id)}
            >
              <Icon size={16} />
              {label}
            </button>
          ))}
        </nav>
      </header>

      <main className="content">
        {active === 'beneficiaries' && <Beneficiaries />}
        {active === 'transfers' && <Transfers />}
        {active === 'chatbot' && <ChatBot />}
      </main>

      <footer className="footer">
        API Gateway · http://localhost:8888
      </footer>
    </div>
  )
}
