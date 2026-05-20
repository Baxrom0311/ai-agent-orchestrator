import type { AxiosError } from 'axios'
import type { ApiError, FieldError } from '../types'

interface FastApiValidationItem {
  loc?: Array<string | number>
  msg?: string
  type?: string
}

/**
 * Normalize an axios error into a stable shape consumers can render.
 *
 * Handles three common shapes from FastAPI:
 *  - 422 with `{ detail: [{loc, msg, type}, ...] }` — pydantic validation errors
 *  - any status with `{ detail: "string" }` — single message
 *  - any status with `{ detail: [{...}, ...] }` — list of plain strings or items with `msg`
 *
 * Falls back to the HTTP status text or a generic message.
 */
export function toApiError(err: unknown): ApiError {
  const fallback: ApiError = {
    status: 0,
    message: 'Tarmoq xatosi yoki server javob bermadi',
    fieldErrors: [],
  }

  if (!err || typeof err !== 'object') return fallback

  const axiosErr = err as AxiosError<unknown>
  const status = axiosErr.response?.status ?? 0
  const data = axiosErr.response?.data as { detail?: unknown } | undefined
  const detail = data?.detail

  if (Array.isArray(detail)) {
    const fieldErrors: FieldError[] = []
    const messages: string[] = []
    for (const item of detail as FastApiValidationItem[] | string[]) {
      if (typeof item === 'string') {
        messages.push(item)
        continue
      }
      const msg = typeof item.msg === 'string' ? item.msg : 'Invalid value'
      const loc = Array.isArray(item.loc) ? item.loc : []
      // FastAPI loc usually starts with 'body' or 'query'; the field name is the next element.
      const field = loc.slice(1).filter((p) => p !== '__root__').join('.') || loc.join('.') || ''
      if (field) fieldErrors.push({ field, message: msg })
      messages.push(field ? `${field}: ${msg}` : msg)
    }
    return {
      status,
      message: messages[0] ?? `Tekshiruv xatosi (${status})`,
      fieldErrors,
    }
  }

  if (typeof detail === 'string' && detail.trim()) {
    return { status, message: detail, fieldErrors: [] }
  }

  if (status === 401) return { status, message: 'Avtorizatsiya talab qilinadi', fieldErrors: [] }
  if (status === 403) return { status, message: 'Ruxsat yetarli emas', fieldErrors: [] }
  if (status === 404) return { status, message: 'Topilmadi', fieldErrors: [] }
  if (status === 409) return { status, message: 'Mavjud yozuv bilan to\'qnashuv', fieldErrors: [] }
  if (status === 413) return { status, message: 'Fayl hajmi juda katta', fieldErrors: [] }
  if (status === 429) return { status, message: 'Juda ko\'p so\'rov yuborildi', fieldErrors: [] }
  if (status >= 500) return { status, message: 'Serverda xatolik yuz berdi', fieldErrors: [] }

  return { ...fallback, status }
}

/** Convenience for forms — pull a per-field message out of an ApiError. */
export function fieldErrorMessage(err: ApiError | null, field: string): string | undefined {
  return err?.fieldErrors.find((f) => f.field === field)?.message
}
