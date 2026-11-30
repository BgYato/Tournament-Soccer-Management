import { ApiError } from './api'

/** Field-level validation messages from a failed mutation (backend code 1001). */
export function fieldErrors(error: unknown): Record<string, string> {
  return error instanceof ApiError && error.fields ? error.fields : {}
}
