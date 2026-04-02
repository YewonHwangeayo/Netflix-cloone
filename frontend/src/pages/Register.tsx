import { type FormEvent, useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { register, validateEmail } from '../api/auth'
import axios from 'axios'

const EMAIL_DEBOUNCE_MS = 400

export default function Register() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fullName, setFullName] = useState('')
  const [emailHint, setEmailHint] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    const emailParam = searchParams.get('email')
    if (emailParam) setEmail(emailParam)
  }, [searchParams])

  useEffect(() => {
    if (!email || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
      setEmailHint(null)
      return
    }
    const t = window.setTimeout(async () => {
      try {
        const res = await validateEmail({ email })
        if (res.exists) {
          setEmailHint('이미 가입된 이메일입니다.')
        } else {
          setEmailHint('사용 가능한 이메일입니다.')
        }
      } catch {
        setEmailHint(null)
      }
    }, EMAIL_DEBOUNCE_MS)
    return () => window.clearTimeout(t)
  }, [email])

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    setError(null)
    setLoading(true)
    try {
      await register({ email, password, fullName })
      navigate('/login')
    } catch (err) {
      if (axios.isAxiosError(err)) {
        const msg = err.response?.data?.error ?? err.message
        setError(typeof msg === 'string' ? msg : '회원가입에 실패했습니다.')
      } else {
        setError('회원가입에 실패했습니다.')
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="auth-page">
      <Link to="/" className="auth-brand">
        NETFLIX CLONE
      </Link>
      <div className="auth-card">
        <h1>회원가입</h1>
        <form onSubmit={onSubmit}>
          <label>
            이메일
            <input
              type="email"
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
            {emailHint && (
              <span className={emailHint.includes('가입된') ? 'form-hint warn' : 'form-hint ok'}>
                {emailHint}
              </span>
            )}
          </label>
          <label>
            비밀번호 (6자 이상)
            <input
              type="password"
              autoComplete="new-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              minLength={6}
              required
            />
          </label>
          <label>
            이름
            <input
              type="text"
              autoComplete="name"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              required
            />
          </label>
          {error && <p className="form-error">{error}</p>}
          <button type="submit" className="btn btn-primary btn-block" disabled={loading}>
            {loading ? '처리 중…' : '가입하기'}
          </button>
        </form>
        <p className="auth-footer">
          이미 계정이 있으신가요? <Link to="/login">로그인</Link>
        </p>
      </div>
    </div>
  )
}
