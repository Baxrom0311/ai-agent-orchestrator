import { describe, expect, it } from 'vitest'
import type { AxiosError } from 'axios'
import { fieldErrorMessage, toApiError } from '../api/errors'

/**
 * Build a minimal AxiosError-like object. We only populate the fields the
 * normalizer reads (`response.status`, `response.data`); the rest of the
 * AxiosError surface is irrelevant to error mapping.
 */
function makeAxiosError<T>(status: number, data: T): AxiosError<T> {
  return {
    isAxiosError: true,
    name: 'AxiosError',
    message: 'request failed',
    config: {} as AxiosError['config'],
    response: { status, data, statusText: '', headers: {}, config: {} as never },
    toJSON: () => ({}),
  } as AxiosError<T>
}

describe('toApiError', () => {
  it('extracts a single string detail (FastAPI HTTPException shape)', () => {
    const err = makeAxiosError(409, { detail: 'Email already in use' })
    const apiErr = toApiError(err)
    expect(apiErr.status).toBe(409)
    expect(apiErr.message).toBe('Email already in use')
    expect(apiErr.fieldErrors).toEqual([])
  })

  it('extracts validation field errors from a 422 detail array', () => {
    const err = makeAxiosError(422, {
      detail: [
        { loc: ['body', 'email'], msg: 'value is not a valid email address', type: 'value_error.email' },
        { loc: ['body', 'password'], msg: 'ensure this value has at least 8 characters', type: 'value_error.any_str.min_length' },
      ],
    })
    const apiErr = toApiError(err)
    expect(apiErr.status).toBe(422)
    expect(apiErr.fieldErrors).toEqual([
      { field: 'email', message: 'value is not a valid email address' },
      { field: 'password', message: 'ensure this value has at least 8 characters' },
    ])
    expect(fieldErrorMessage(apiErr, 'password')).toBe(
      'ensure this value has at least 8 characters',
    )
    expect(fieldErrorMessage(apiErr, 'unknown')).toBeUndefined()
  })

  it('falls back to a localized message for known status codes without detail', () => {
    const err = makeAxiosError(401, {})
    expect(toApiError(err).message).toBe('Avtorizatsiya talab qilinadi')

    const err413 = makeAxiosError(413, {})
    expect(toApiError(err413).message).toBe('Fayl hajmi juda katta')

    const err500 = makeAxiosError(500, {})
    expect(toApiError(err500).message).toBe('Serverda xatolik yuz berdi')
  })

  it('returns the network-error fallback for non-Axios input', () => {
    const apiErr = toApiError(new Error('boom'))
    expect(apiErr.status).toBe(0)
    expect(apiErr.message).toMatch(/Tarmoq/i)
  })
})
