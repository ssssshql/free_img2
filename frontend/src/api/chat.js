const API_BASE = '/api/chat'

export function chatStream(messages, onChunk, onDone, onError, systemPrompt, signal) {
  const token = localStorage.getItem('token')

  fetch(`${API_BASE}/stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token || ''
    },
    body: JSON.stringify({ messages, systemPrompt: systemPrompt || undefined }),
    signal
  }).then(response => {
    if (!response.ok) {
      throw new Error(`HTTP ${response.status}`)
    }
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let completed = false

    function handleDataLine(line) {
      const data = line.substring(5).trim()
      if (!data) return
      try {
        const json = JSON.parse(data)
        if (json.done) {
          completed = true
          onDone()
          return
        }
        if (json.content) {
          onChunk(json.content)
        }
      } catch (e) {}
    }

    function read() {
      reader.read().then(({ done, value }) => {
        if (done) {
          if (buffer.startsWith('data:')) handleDataLine(buffer)
          if (!completed) onDone()
          return
        }

        buffer += decoder.decode(value, { stream: true })
        const lines = buffer.split(/\r?\n/)
        buffer = lines.pop() || ''

        for (const line of lines) {
          if (line.startsWith('data:')) {
            handleDataLine(line)
            if (completed) return
          }
        }
        read()
      }).catch(err => {
        if (err.name === 'AbortError') onDone()
        else onError(err)
      })
    }

    read()
  }).catch(err => {
    onError(err)
  })
}
