import { useEffect, useRef, useState } from 'react'
import { Bot, Send, Sparkles } from 'lucide-react'
import { chatApi } from '../services/api'

const suggestions = [
  'Liste mes bénéficiaires',
  'Affiche mes virements',
]

export default function ChatBot() {
  const [messages, setMessages] = useState([
    {
      role: 'bot',
      text: "Bonjour ! Je suis votre assistant bancaire. Posez-moi une question sur vos bénéficiaires ou vos virements.",
    },
  ])
  const [input, setInput] = useState('')
  const [sending, setSending] = useState(false)
  const bottomRef = useRef(null)

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' })
  }, [messages, sending])

  const sendMessage = async (text) => {
    const query = (text ?? input).trim()
    if (!query || sending) return

    setMessages((prev) => [...prev, { role: 'user', text: query }])
    setInput('')
    setSending(true)

    try {
      const { data } = await chatApi.send(query)
      setMessages((prev) => [
        ...prev,
        { role: 'bot', text: data.response, tool: data.toolUsed },
      ])
    } catch (e) {
      setMessages((prev) => [
        ...prev,
        {
          role: 'bot',
          text: "Je n'arrive pas à joindre le service pour le moment. Réessayez plus tard.",
          error: true,
        },
      ])
    } finally {
      setSending(false)
    }
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    sendMessage()
  }

  return (
    <section className="card chat-card">
      <h2 className="card-title">
        <Bot size={20} /> Assistant IA
        <span className="badge info">
          <Sparkles size={12} /> Agentique
        </span>
      </h2>

      <div className="chat-window">
        {messages.map((m, index) => (
          <div key={index} className={`chat-row ${m.role}`}>
            <div className={`chat-bubble ${m.error ? 'error' : ''}`}>
              {m.text.split('\n').map((line, i) => (
                <p key={i}>{line}</p>
              ))}
              {m.tool && m.tool !== 'none' && (
                <span className="tool-tag">outil : {m.tool}</span>
              )}
            </div>
          </div>
        ))}
        {sending && (
          <div className="chat-row bot">
            <div className="chat-bubble typing">
              <span />
              <span />
              <span />
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </div>

      <div className="suggestions">
        {suggestions.map((s) => (
          <button
            key={s}
            className="chip"
            onClick={() => sendMessage(s)}
            disabled={sending}
          >
            {s}
          </button>
        ))}
      </div>

      <form className="chat-input" onSubmit={handleSubmit}>
        <input
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Écrivez votre message..."
        />
        <button className="btn primary" type="submit" disabled={sending || !input.trim()}>
          <Send size={16} /> Envoyer
        </button>
      </form>
    </section>
  )
}
