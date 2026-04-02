
import { useEffect, useMemo, useState } from 'react'
import {
  addToWatchList,
  getCategories,
  getMyWatchList,
  getPublishedVideos,
  removeFromWatchList,
  searchVideos,
  type VideoResult,
} from '../api/videos'
import { getStoredToken } from '../api/client'
import { getMe, type UserResult } from '../api/auth'

import kingdomPoster from '../assets/videos.png/스크린샷 2026-04-02 오후 5.08.16.png'
import translationPoster from '../assets/videos.png/translation.png'
import whyCatPoster from '../assets/videos.png/why_cat.png'

function extractYoutubeVideoId(src?: string | null): string | null {
  if (!src) return null
  const trimmed = src.trim()
  if (!trimmed) return null

  // videoId만 들어있는 경우(보통 11글자)
  if (/^[a-zA-Z0-9_-]{11}$/.test(trimmed)) return trimmed

  try {
    const url = new URL(trimmed)
    const host = url.hostname.replace('www.', '')

    // youtu.be/{id}
    if (host === 'youtu.be') {
      const id = url.pathname.split('/').filter(Boolean)[0]
      return id ?? null
    }

    // youtube.com/watch?v={id}
    const v = url.searchParams.get('v')
    if (v) return v

    const parts = url.pathname.split('/').filter(Boolean)

    // youtube.com/embed/{id}
    const embedIndex = parts.indexOf('embed')
    if (embedIndex !== -1 && parts[embedIndex + 1]) return parts[embedIndex + 1]

    // youtube.com/shorts/{id}
    const shortsIndex = parts.indexOf('shorts')
    if (shortsIndex !== -1 && parts[shortsIndex + 1]) return parts[shortsIndex + 1]
  } catch {
    // URL 파싱 실패 -> null
  }

  // Fallback: querystring만 있는 경우 등(프로토콜이 없는 문자열)
  const vMatch = trimmed.match(/[?&]v=([a-zA-Z0-9_-]{11})/)
  if (vMatch?.[1]) return vMatch[1]

  const beMatch = trimmed.match(/youtu\.be\/([a-zA-Z0-9_-]{11})/)
  if (beMatch?.[1]) return beMatch[1]

  return null
}

function toYoutubeEmbedUrl(src?: string | null): string | null {
  const id = extractYoutubeVideoId(src)
  if (!id) return null
  return `https://www.youtube.com/embed/${id}`
}

function toYoutubeAutoplayEmbedUrl(src?: string | null): string | null {
  const id = extractYoutubeVideoId(src)
  if (!id) return null
  // muted autoplay가 브라우저 차단을 덜 받습니다.
  return `https://www.youtube.com/embed/${id}?autoplay=1&mute=1&controls=0&rel=0&modestbranding=1&playsinline=1`
}

function getPosterSrc(v: VideoResult): string | null {
  // DB에 poster가 없을 때, 데모용으로 id=1(킹덤)에만 로컬 썸네일을 fallback합니다.
  if (v.poster) return v.poster
  // 데모 데이터 기준으로 poster fallback 매핑
  // id=2: translation.png
  if (v.id === 2) return translationPoster
  // id=4: why_cat.png
  if (v.id === 4) return whyCatPoster
  // 그 외: kingdomPoster(기본)
  if (v.id === 1) return kingdomPoster
  return null
}

function BellIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path
        d="M12 22c1.1 0 2-.9 2-2h-4c0 1.1.9 2 2 2Zm6-6V11c0-3.07-1.64-5.64-4.5-6.32V4a1.5 1.5 0 1 0-3 0v.68C7.64 5.36 6 7.92 6 11v5l-2 2v1h16v-1l-2-2Z"
        fill="currentColor"
      />
    </svg>
  )
}

function UserIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path
        d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4Zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4Z"
        fill="currentColor"
      />
    </svg>
  )
}

function SearchIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path
        d="M10 18a8 8 0 1 1 0-16 8 8 0 0 1 0 16Zm11 3-6-6"
        stroke="currentColor"
        strokeWidth="2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
    </svg>
  )
}

export default function Category() {
  const token = getStoredToken()

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const [featured, setFeatured] = useState<VideoResult | null>(null)
  const [me, setMe] = useState<UserResult | null>(null)
  const [categoryNames, setCategoryNames] = useState<string[]>([])
  const [videosByCategory, setVideosByCategory] = useState<Record<string, VideoResult[]>>({})
  const [myWatchList, setMyWatchList] = useState<VideoResult[]>([])
  const [player, setPlayer] = useState<{ title: string; embedUrl: string; description: string } | null>(null)

  const [searchOpen, setSearchOpen] = useState(false)
  const [searchKeyword, setSearchKeyword] = useState('')
  const [searchLoading, setSearchLoading] = useState(false)
  const [searchResults, setSearchResults] = useState<VideoResult[]>([])

  const totalCategories = useMemo(() => categoryNames.length, [categoryNames])
  const heroAutoplayEmbedUrl = useMemo(() => {
    return featured ? toYoutubeAutoplayEmbedUrl(featured.src) : null
  }, [featured])

  function onPlay(video: VideoResult) {
    const embedUrl = toYoutubeEmbedUrl(video.src)
    if (!embedUrl) {
      setError('이 영상은 유튜브 URL 정보가 없습니다.')
      return
    }

    setError(null)
    setPlayer({ title: video.title, embedUrl, description: video.description })

    // 요청사항: 영상을 누르면(=보기 클릭) watch_list에 반영되도록 처리
    if (!video.isInWatchList && video.id) {
      void onWatch(video)
    }
  }

  async function onWatch(video: VideoResult) {
    if (!video?.id) return
    setError(null)
    try {
      await addToWatchList(video.id)
      const watchPage = await getMyWatchList({ page: 0, size: 12 })
      setMyWatchList(watchPage.content)

      // 현재 화면의 badge도 즉시 반영(새로고침 전에도)
      setFeatured((prev) => (prev && prev.id === video.id ? { ...prev, isInWatchList: true } : prev))
      setVideosByCategory((prev) => {
        const next: Record<string, VideoResult[]> = {}
        Object.entries(prev).forEach(([k, arr]) => {
          next[k] = arr.map((it) => (it.id === video.id ? { ...it, isInWatchList: true } : it))
        })
        return next
      })
    } catch {
      setError('시청목록 업데이트에 실패했습니다.')
    }
  }

  async function onUnwatch(video: VideoResult) {
    if (!video?.id) return
    setError(null)
    try {
      await removeFromWatchList(video.id)
      const watchPage = await getMyWatchList({ page: 0, size: 12 })
      setMyWatchList(watchPage.content)

      // 즉시 반영(새로고침 전에도)
      setFeatured((prev) => (prev && prev.id === video.id ? { ...prev, isInWatchList: false } : prev))
      setVideosByCategory((prev) => {
        const next: Record<string, VideoResult[]> = {}
        Object.entries(prev).forEach(([k, arr]) => {
          next[k] = arr.map((it) => (it.id === video.id ? { ...it, isInWatchList: false } : it))
        })
        return next
      })
    } catch {
      setError('시청목록에서 제거에 실패했습니다.')
    }
  }

  async function onSearch() {
    const keyword = searchKeyword.trim()
    if (!keyword) return
    setSearchLoading(true)
    setError(null)
    try {
      const page = await searchVideos(keyword, { page: 0, size: 12 })
      setSearchResults(page.content)
    } catch {
      setSearchResults([])
      setError('검색에 실패했습니다.')
    } finally {
      setSearchLoading(false)
    }
  }

  useEffect(() => {
    if (!token) return

    async function load() {
      setLoading(true)
      setError(null)
      try {
        const [featuredPage, cats, meResult, watchListPage] = await Promise.all([
          getPublishedVideos({ page: 0, size: 1 }),
          getCategories(),
          getMe(),
          getMyWatchList({ page: 0, size: 12 }),
        ])

        setFeatured(featuredPage.content[0] ?? null)
        setMe(meResult)
        setCategoryNames(cats)
        setMyWatchList(watchListPage.content)

        // 카테고리별로 대표 영상들을 가져옴
        const results = await Promise.all(
          cats.map(async (cat) => {
            const page = await getPublishedVideos({ page: 0, size: 8, category: cat })
            return [cat, page.content] as const
          }),
        )

        const map: Record<string, VideoResult[]> = {}
        results.forEach(([cat, videos]) => {
          map[cat] = videos
        })
        setVideosByCategory(map)
      } catch (e) {
        setError('데이터를 불러오지 못했습니다.')
      } finally {
        setLoading(false)
      }
    }

    load()
  }, [token])

  return (
    <div className="category-shell">
      <header className="category-top">
        <span className="category-brand">netflix-clone</span>
        <div className="category-icons">
          <button
            type="button"
            className="icon-btn"
            aria-label="search"
            onClick={() => setSearchOpen((v) => !v)}
          >
            <SearchIcon />
          </button>
          <button type="button" className="icon-btn" aria-label="notifications">
            <BellIcon />
          </button>
          <button type="button" className="icon-btn" aria-label="account">
            <UserIcon />
          </button>
        </div>
      </header>

      <main className="category-main">
        {loading && <p className="form-error">로딩 중…</p>}
        {error && <p className="form-error">{error}</p>}

        {searchOpen && (
          <section className="search-panel" aria-label="search panel">
            <form
              className="search-form"
              onSubmit={(e) => {
                e.preventDefault()
                onSearch()
              }}
            >
              <input
                className="search-input"
                value={searchKeyword}
                onChange={(e) => setSearchKeyword(e.target.value)}
                placeholder="영상 제목을 입력하세요"
              />
              <button className="btn btn-primary" type="submit" disabled={searchLoading}>
                {searchLoading ? '검색 중…' : '검색'}
              </button>
            </form>

            <div className="search-results">
              {searchResults.length === 0 && !searchLoading ? (
                <div className="search-empty">검색 결과가 없습니다.</div>
              ) : (
                searchResults.map((v) => (
                  <div key={v.id} className="search-result-card">
                    <div className="search-result-thumb">
                      {getPosterSrc(v) ? (
                        <img className="video-img" src={getPosterSrc(v) as string} alt={v.title} />
                      ) : (
                        <div className="video-img video-img--placeholder" />
                      )}
                    </div>
                    <div className="search-result-body">
                      <div className="video-title">{v.title}</div>
                      <div className="search-result-actions">
                        <button type="button" className="btn btn-ghost" onClick={() => onPlay(v)}>
                          보기
                        </button>
                      </div>
                    </div>
                  </div>
                ))
              )}
            </div>
          </section>
        )}

        {!loading && featured && (
          <section className="hero-section">
            <div className="hero-thumb">
              {heroAutoplayEmbedUrl ? (
                <iframe
                  className="hero-iframe"
                  src={heroAutoplayEmbedUrl}
                  title={featured.title}
                  allow="autoplay; encrypted-media"
                  allowFullScreen
                />
              ) : (
                <>
                  {getPosterSrc(featured) ? (
                    <img className="hero-img" src={getPosterSrc(featured) as string} alt={featured.title} />
                  ) : (
                    <div className="hero-img hero-img--placeholder" />
                  )}
                </>
              )}
            </div>

            <div className="hero-meta">
              <h2 className="hero-title">{featured.title}</h2>
              <p className="hero-desc">{featured.description}</p>
            </div>
          </section>
        )}

        {!loading && me && (
          <section className="category-section">
            <h3 className="category-section-title">{me.fullName}님이 현재 시청중인 컨텐츠 항목</h3>
            <div className="video-row" role="list">
              {(myWatchList ?? []).map((v) => (
                <div key={v.id} className="video-card" role="listitem">
                  <div className="video-thumb">
                    {getPosterSrc(v) ? (
                      <img className="video-img" src={getPosterSrc(v) as string} alt={v.title} />
                    ) : (
                      <div className="video-img video-img--placeholder" />
                    )}
                    <button
                      type="button"
                      className="video-play"
                      aria-label={`play ${v.title}`}
                      onClick={() => onPlay(v)}
                    >
                      <span className="video-play-triangle" />
                    </button>
                  </div>
                  <div className="video-info">
                    <div className="video-title">{v.title}</div>
                    <div className="watchlist-row">
                      <button
                        type="button"
                        className="watch-btn watch-btn--remove"
                        onClick={() => onUnwatch(v)}
                      >
                        제거
                      </button>
                    </div>
                  </div>
                </div>
              ))}
            </div>
            {myWatchList.length === 0 && <p className="form-error">현재 시청중인 컨텐츠가 없습니다.</p>}
          </section>
        )}

        {!loading &&
          categoryNames.map((cat) => (
            <section key={cat} className="category-section">
              <h3 className="category-section-title">{cat}</h3>
              <div className="video-row" role="list">
                {(videosByCategory[cat] ?? []).map((v) => (
                  <div key={v.id} className="video-card" role="listitem">
                    <div className="video-thumb">
                      {getPosterSrc(v) ? (
                        <img className="video-img" src={getPosterSrc(v) as string} alt={v.title} />
                      ) : (
                        <div className="video-img video-img--placeholder" />
                      )}
                      <button
                        type="button"
                        className="video-play"
                        aria-label={`play ${v.title}`}
                        onClick={() => onPlay(v)}
                      >
                        <span className="video-play-triangle" />
                      </button>
                    </div>
                    <div className="video-info">
                      <div className="video-title">{v.title}</div>
                      {v.isInWatchList ? <div className="badge">내 시청목록</div> : null}
                    </div>
                  </div>
                ))}
              </div>
            </section>
          ))}

        {!loading && categoryNames.length === 0 && (
          <p className="form-error">카테고리를 찾을 수 없습니다.</p>
        )}

        {!loading && totalCategories > 0 && categoryNames.every((c) => (videosByCategory[c] ?? []).length === 0) && (
          <p className="form-error">각 카테고리에 표시할 영상이 없습니다.</p>
        )}
      </main>

      {player && (
        <div
          className="player-modal"
          role="dialog"
          aria-modal="true"
          aria-label="video player"
          onClick={() => setPlayer(null)}
        >
          <div className="player-modal__panel" onClick={(e) => e.stopPropagation()}>
            <div className="player-modal__top">
              <div className="player-modal__title">{player.title}</div>
              <button type="button" className="player-modal__close" onClick={() => setPlayer(null)}>
                닫기
              </button>
            </div>
            <div className="player-modal__body">
              <iframe
                className="player-modal__iframe"
                src={player.embedUrl}
                title={player.title}
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                allowFullScreen
              />
              <div className="player-modal__desc">{player.description}</div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

