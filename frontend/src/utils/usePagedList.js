import { useCallback, useEffect, useRef, useState } from 'react'

/**
 * Loads a paginated list endpoint page by page ("load more").
 * {@code fetcher(page)} must return a PageResponse; it is called again from page 0 when it changes,
 * so wrap it in useCallback with the filters as dependencies.
 */
export function usePagedList(fetcher) {
  const [items, setItems] = useState([])
  const [page, setPage] = useState(0)
  const [last, setLast] = useState(true)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const requestId = useRef(0)

  const load = useCallback(
    async (pageToLoad) => {
      const id = ++requestId.current
      setLoading(true)
      setError('')
      try {
        const result = await fetcher(pageToLoad)
        if (id !== requestId.current) return
        setItems((prev) => (pageToLoad === 0 ? result.content : [...prev, ...result.content]))
        setPage(result.page)
        setLast(result.last)
      } catch (err) {
        if (id === requestId.current) setError(err.message)
      } finally {
        if (id === requestId.current) setLoading(false)
      }
    },
    [fetcher],
  )

  useEffect(() => {
    load(0)
  }, [load])

  return {
    items,
    loading,
    error,
    last,
    loadMore: () => load(page + 1),
    /** Reloads from the first page, e.g. after a status change. */
    reload: () => load(0),
    /** Replaces one loaded item without refetching. */
    replace: (updated) => setItems((prev) => prev.map((item) => (item.id === updated.id ? updated : item))),
  }
}
