/**
 * Connects to GET /notifications/stream using fetch() + ReadableStream
 * so we can attach the required Authorization: Bearer <token> header
 * (which native browser EventSource does not support).
 */
export function subscribeNotificationStream(token, { onNotification, onStatusChange }) {
  const controller = new AbortController()
  let closed = false

  async function connect() {
    if (closed) return
    onStatusChange?.('connecting')

    try {
      const response = await fetch('/notifications/stream', {
        method: 'GET',
        headers: {
          Authorization: `Bearer ${token}`,
          Accept: 'text/event-stream',
        },
        signal: controller.signal,
      })

      if (!response.ok || !response.body) {
        onStatusChange?.('disconnected')
        return
      }

      onStatusChange?.('connected')

      const reader = response.body.getReader()
      const decoder = new TextDecoder('utf-8')
      let buffer = ''

      while (!closed) {
        const { value, done } = await reader.read()
        if (done) break

        buffer += decoder.decode(value, { stream: true })
        const events = buffer.split(/\r?\n\r?\n/)
        buffer = events.pop() ?? ''

        for (const rawEvent of events) {
          const dataLines = rawEvent
            .split(/\r?\n/)
            .filter((line) => line.startsWith('data:'))
            .map((line) => line.slice(5).trim())

          if (dataLines.length === 0) continue
          const payload = dataLines.join('\n')
          if (!payload) continue

          try {
            const parsed = JSON.parse(payload)
            onNotification?.(parsed)
          } catch {
            // Ignore heartbeat or malformed chunks
          }
        }
      }

      if (!closed) {
        onStatusChange?.('disconnected')
        setTimeout(connect, 3000)
      }
    } catch (err) {
      if (err.name === 'AbortError' || closed) return
      onStatusChange?.('disconnected')
      setTimeout(connect, 3000)
    }
  }

  connect()

  return () => {
    closed = true
    controller.abort()
  }
}
