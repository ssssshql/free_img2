import { ref, nextTick, onMounted, onUnmounted, watch } from 'vue'

export function useMasonry(containerRef, items, { gap = 16, minColWidth = 240 } = {}) {
  const masonryHeight = ref(0)
  let resizeObserver = null

  function getColumns(containerWidth) {
    return Math.max(1, Math.floor((containerWidth + gap) / (minColWidth + gap)))
  }

  function layout() {
    const container = containerRef.value
    if (!container) return
    const children = container.children
    if (!children.length) {
      masonryHeight.value = 0
      return
    }

    const containerWidth = container.clientWidth
    const cols = getColumns(containerWidth)
    const colW = (containerWidth - gap * (cols - 1)) / cols
    const colHeights = new Array(cols).fill(0)

    for (let i = 0; i < children.length; i++) {
      const el = children[i]
      el.style.position = 'absolute'
      el.style.width = colW + 'px'

      const shortest = colHeights.indexOf(Math.min(...colHeights))
      el.style.left = (colW + gap) * shortest + 'px'
      el.style.top = colHeights[shortest] + 'px'

      colHeights[shortest] += el.offsetHeight + gap
    }

    masonryHeight.value = Math.max(...colHeights) - gap
  }

  async function relayout() {
    await nextTick()
    layout()
  }

  onMounted(() => {
    resizeObserver = new ResizeObserver(() => relayout())
    if (containerRef.value) resizeObserver.observe(containerRef.value)
  })

  onUnmounted(() => {
    if (resizeObserver) resizeObserver.disconnect()
  })

  watch(() => items.value.length, () => relayout())

  function pause() {
    if (resizeObserver) resizeObserver.disconnect()
  }

  function resume() {
    if (resizeObserver && containerRef.value) {
      resizeObserver.observe(containerRef.value)
      relayout()
    }
  }

  return { masonryHeight, relayout, pause, resume }
}
