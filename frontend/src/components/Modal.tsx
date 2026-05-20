import { ReactNode, useEffect, useRef } from 'react'

interface ModalProps {
  open: boolean
  title: string
  children?: ReactNode
  onClose: () => void
  /** Optional explicit footer; if omitted, callers can pass children only. */
  footer?: ReactNode
  /** Used by screen readers / a11y tests. */
  ariaLabel?: string
}

/**
 * Minimal accessible modal:
 *  - traps focus on the dialog container on open
 *  - closes on Escape and on backdrop click
 *  - role=dialog with aria-modal so AT users see it as a dialog
 *
 * Intentionally framework-light to avoid pulling in a UI lib for one screen.
 */
export default function Modal({ open, title, children, onClose, footer, ariaLabel }: ModalProps) {
  const dialogRef = useRef<HTMLDivElement | null>(null)
  const previouslyFocused = useRef<HTMLElement | null>(null)

  useEffect(() => {
    if (!open) return
    previouslyFocused.current = document.activeElement as HTMLElement | null
    // Focus the dialog so Esc works without an explicit click first.
    dialogRef.current?.focus()
    function onKey(e: KeyboardEvent) {
      if (e.key === 'Escape') {
        e.preventDefault()
        onClose()
      }
    }
    document.addEventListener('keydown', onKey)
    return () => {
      document.removeEventListener('keydown', onKey)
      previouslyFocused.current?.focus?.()
    }
  }, [open, onClose])

  if (!open) return null

  return (
    <div
      className="fixed inset-0 z-40 flex items-center justify-center bg-black/40 p-4"
      onMouseDown={(e) => {
        // Only close on backdrop click, not when dragging from inside the dialog.
        if (e.target === e.currentTarget) onClose()
      }}
    >
      <div
        ref={dialogRef}
        role="dialog"
        aria-modal="true"
        aria-label={ariaLabel ?? title}
        tabIndex={-1}
        className="bg-white rounded shadow-lg max-w-md w-full p-5 outline-none"
      >
        <h2 className="text-lg font-semibold mb-3">{title}</h2>
        <div className="text-sm text-gray-700 mb-4">{children}</div>
        {footer ?? (
          <div className="flex justify-end gap-2">
            <button
              type="button"
              onClick={onClose}
              className="px-3 py-1.5 rounded border focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-500"
            >
              Yopish
            </button>
          </div>
        )}
      </div>
    </div>
  )
}

interface ConfirmDialogProps {
  open: boolean
  title: string
  message: ReactNode
  confirmLabel?: string
  cancelLabel?: string
  destructive?: boolean
  loading?: boolean
  onConfirm: () => void
  onCancel: () => void
}

/**
 * Convenience confirm dialog built on Modal. Replaces window.confirm() for
 * destructive actions like deleting a book.
 */
export function ConfirmDialog({
  open,
  title,
  message,
  confirmLabel = 'Tasdiqlash',
  cancelLabel = 'Bekor',
  destructive,
  loading,
  onConfirm,
  onCancel,
}: ConfirmDialogProps) {
  return (
    <Modal
      open={open}
      title={title}
      onClose={onCancel}
      footer={
        <div className="flex justify-end gap-2">
          <button
            type="button"
            onClick={onCancel}
            disabled={loading}
            className="px-3 py-1.5 rounded border focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-500 disabled:opacity-50"
          >
            {cancelLabel}
          </button>
          <button
            type="button"
            onClick={onConfirm}
            disabled={loading}
            className={`px-3 py-1.5 rounded text-white focus:outline-none focus-visible:ring-2 focus-visible:ring-offset-1 disabled:opacity-50 ${
              destructive
                ? 'bg-red-600 hover:bg-red-700 focus-visible:ring-red-500'
                : 'bg-blue-600 hover:bg-blue-700 focus-visible:ring-blue-500'
            }`}
          >
            {loading ? '...' : confirmLabel}
          </button>
        </div>
      }
    >
      {message}
    </Modal>
  )
}
