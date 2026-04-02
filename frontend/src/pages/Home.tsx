import { type FormEvent, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { getStoredToken } from '../api/client'
import { logout, validateEmail } from '../api/auth'

export default function Home() {
  const token = getStoredToken()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [message, setMessage] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  const isValidEmail = useMemo(() => {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
  }, [email])

  async function onStart(e: FormEvent) {
    e.preventDefault()
    setMessage(null)

    if (!isValidEmail) {
      setMessage('올바른 이메일 주소를 입력해주세요.')
      return
    }

    setLoading(true)
    try {
      const res = await validateEmail({ email })
      if (res.exists) {
        navigate(`/login?email=${encodeURIComponent(email)}`)
      } else {
        navigate(`/register?email=${encodeURIComponent(email)}`)
      }
    } catch {
      setMessage('서버 요청에 실패했습니다. 다시 시도해주세요.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="shell">
      <header className="top">
        <span className="brand">NETFLIX CLONE</span>
        <nav>
          {!token ? (
            <>
              <Link to="/login">로그인</Link>
              <Link to="/register" className="btn btn-primary">
                회원가입
              </Link>
            </>
          ) : (
            <button
              type="button"
              className="btn btn-ghost"
              onClick={() => {
                logout()
                window.location.assign('/')
              }}
            >
              로그아웃
            </button>
          )}
        </nav>
      </header>
      <main className="hero-main" style={{ textAlign: 'center' }}>
        <h1>영화, 시리즈 등을 무제한으로</h1>
        <p>시청할 준비가 되셨나요? 멤버십을 등록하거나 재시작하려면 이메일 주소를 입력하세요.</p>

        <form
          onSubmit={onStart}
          style={{
            display: 'flex',
            justifyContent: 'center',
            alignItems: 'center',
            gap: '0.75rem',
            marginTop: '1.5rem',
            flexWrap: 'wrap',
          }}
        >
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            placeholder="이메일 주소"
            required
            style={{
              width: 360,
              maxWidth: '90vw',
              padding: '0.75rem 0.9rem',
              borderRadius: 4,
              border: '1px solid rgba(255, 255, 255, 0.25)',
              background: '#333',
              color: '#fff',
              outline: 'none',
              fontSize: '1rem',
            }}
          />
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? '확인 중…' : '시작하기'}
          </button>
        </form>

        {message && <p className="form-error" style={{ marginTop: '0.75rem' }}>{message}</p>}
      </main>
    </div>
  )
}
