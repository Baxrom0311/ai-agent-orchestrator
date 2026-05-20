import { useState, KeyboardEvent } from 'react'

interface TagInputProps {
  value: string[]
  onChange: (next: string[]) => void
  placeholder?: string
  ariaLabel?: string
}

/**
 * Lightweight tag editor: type-and-Enter to add, Backspace at empty to remove.
 * Tags are normalized to lowercase + trimmed; duplicates are ignored.
 */
export default function TagInput({ value, onChange, placeholder, ariaLabel = 'Teglar' }: TagInputProps) {
  const [draft, setDraft] = useState('')

  function addTag(raw: string) {
    const tag = raw.trim().toLowerCase()
    if (!tag) return
    if (value.includes(tag)) return
    if (tag.length > 40) return
    onChange([...value, tag])
  }

  function removeAt(index: number) {
    onChange(value.filter((_, i) => i !== index))
  }

  function handleKey(e: KeyboardEvent<HTMLInputElement>) {
    if (e.key === 'Enter' || e.key === ',') {
      e.preventDefault()
      if (draft.trim()) {
        addTag(draft)
        setDraft('')
      }
    } else if (e.key === 'Backspace' && draft === '' && value.length > 0) {
      e.preventDefault()
      removeAt(value.length - 1)
    }
  }

  return (
    <div
      className="border rounded px-2 py-1 flex flex-wrap gap-1 focus-within:ring-2 focus-within:ring-blue-500"
      role="group"
      aria-label={ariaLabel}
    >
      {value.map((tag, i) => (
        <span
          key={`${tag}-${i}`}
          className="inline-flex items-center bg-blue-100 text-blue-800 rounded px-2 py-0.5 text-sm"
        >
          {tag}
          <button
            type="button"
            onClick={() => removeAt(i)}
            className="ml-1 text-blue-600 hover:text-blue-900 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-500 rounded"
            aria-label={`${tag} tagini olib tashlash`}
          >
            ×
          </button>
        </span>
      ))}
      <input
        type="text"
        value={draft}
        onChange={(e) => setDraft(e.target.value)}
        onKeyDown={handleKey}
        onBlur={() => {
          if (draft.trim()) {
            addTag(draft)
            setDraft('')
          }
        }}
        placeholder={placeholder ?? "Teg qo'shish (Enter bilan)"}
        className="flex-1 min-w-[8rem] px-1 py-1 outline-none text-sm"
        aria-label={ariaLabel}
      />
    </div>
  )
}
