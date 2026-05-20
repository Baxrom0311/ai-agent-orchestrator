import client from './client'
import type { AudioMetadata } from '../types'

export async function fetchAudioMetadata(bookId: number): Promise<AudioMetadata> {
  const { data } = await client.get<AudioMetadata>(`/books/${bookId}/audio`)
  return data
}

export async function uploadAudioMetadata(
  bookId: number,
  file: File,
  meta?: { duration_seconds?: number; format?: string; bitrate?: number },
): Promise<AudioMetadata> {
  const form = new FormData()
  form.append('file', file)
  if (meta?.duration_seconds != null) form.append('duration_seconds', String(meta.duration_seconds))
  if (meta?.format) form.append('format', meta.format)
  if (meta?.bitrate != null) form.append('bitrate', String(meta.bitrate))
  const { data } = await client.post<AudioMetadata>(`/books/${bookId}/audio`, form)
  return data
}

export interface AudioProgress {
  position_seconds: number
  updated_at: string | null
}

export async function fetchAudioProgress(bookId: number): Promise<AudioProgress> {
  const { data } = await client.get<AudioProgress>(`/books/${bookId}/audio/progress`)
  return data
}

export async function saveAudioProgress(
  bookId: number,
  positionSeconds: number,
): Promise<AudioProgress> {
  const { data } = await client.put<AudioProgress>(`/books/${bookId}/audio/progress`, {
    position_seconds: positionSeconds,
  })
  return data
}

/**
 * Returns the URL of the audio stream endpoint for a given book.
 *
 * NOTE: The backend `/books/{id}/audio/stream` route requires a Bearer token,
 * which a plain `<audio>` element cannot attach. Do **not** assign the result
 * directly to `audio.src` — instead fetch it through this axios `client`
 * (which carries the token) and feed a Blob URL or MediaSource into the
 * `<audio>` element. This helper exists for tooling/diagnostics and is
 * intentionally not used by the admin UI today.
 */
export function audioStreamUrl(bookId: number): string {
  return `/api/books/${bookId}/audio/stream`
}
