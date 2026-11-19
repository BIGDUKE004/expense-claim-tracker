import type {
  Claim,
  ClaimRequest,
  Employee,
  EmployeeRequest,
  PublicEmployee,
} from './types'

const API_URL = import.meta.env.VITE_API_URL ?? ''

export interface Session {
  employeeId: number
  accessKey: string
  role: 'STAFF' | 'MANAGER'
  employeeName?: string
}

function headers(session?: Session, includeJson = false): HeadersInit {
  const result: Record<string, string> = {}

  if (includeJson) {
    result['Content-Type'] = 'application/json'
  }

  if (session) {
    result['X-Employee-Id'] = String(session.employeeId)
    result['X-Access-Key'] = session.accessKey
  }

  return result
}

async function request<T>(
    path: string,
    options: RequestInit = {},
    session?: Session,
): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      ...headers(session, options.body !== undefined),
      ...(options.headers || {}),
    },
  })

  if (!response.ok) {
    let message = `Request failed (${response.status})`

    try {
      const body = await response.json()
      message = body.message || body.error || message
    } catch {
      // Keep default message
    }

    throw new Error(message)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export async function listPublicEmployees(): Promise<PublicEmployee[]> {
  const response = await fetch(`${API_URL}/api/employees/public`)

  if (!response.ok) {
    throw new Error(`Failed to load employees: ${response.status}`)
  }

  return response.json()
}

export async function validateSession(
    employeeId: number,
    accessKey: string,
    employeeName?: string,
): Promise<Session> {
  const session = {
    employeeId,
    accessKey,
    employeeName,
    role: 'STAFF' as const,
  }

  await request<unknown[]>('/api/claims', { method: 'GET' }, session)

  try {
    await request<Employee[]>('/api/employees', { method: 'GET' }, session)

    return {
      employeeId,
      accessKey,
      employeeName,
      role: 'MANAGER',
    }
  } catch (error) {
    const message =
        error instanceof Error ? error.message.toLowerCase() : ''

    if (
        message.includes('manager') ||
        message.includes('unauthorized') ||
        message.includes('forbidden') ||
        message.includes('only managers')
    ) {
      return {
        employeeId,
        accessKey,
        employeeName,
        role: 'STAFF',
      }
    }

    throw error
  }
}

export function getClaims(
    session: Session,
    status?: string,
    employeeId?: number,
): Promise<Claim[]> {
  const params = new URLSearchParams()

  if (status) {
    params.set('status', status)
  }

  if (employeeId !== undefined) {
    params.set('employeeId', String(employeeId))
  }

  const query = params.toString()

  return request<Claim[]>(
      `/api/claims${query ? `?${query}` : ''}`,
      { method: 'GET' },
      session,
  )
}

export function submitClaim(
    session: Session,
    body: ClaimRequest,
): Promise<Claim> {
  return request<Claim>(
      '/api/claims',
      {
        method: 'POST',
        body: JSON.stringify(body),
      },
      session,
  )
}

export function approveClaim(
    session: Session,
    id: number,
): Promise<Claim> {
  return request<Claim>(
      `/api/claims/${id}/approve`,
      {
        method: 'POST',
      },
      session,
  )
}

export function rejectClaim(
    session: Session,
    id: number,
    reason: string,
): Promise<Claim> {
  return request<Claim>(
      `/api/claims/${id}/reject`,
      {
        method: 'POST',
        body: JSON.stringify({ reason }),
      },
      session,
  )
}

export function listEmployees(
    session: Session,
): Promise<Employee[]> {
  return request<Employee[]>(
      '/api/employees',
      { method: 'GET' },
      session,
  )
}

export function createEmployee(
    session: Session,
    body: EmployeeRequest,
): Promise<Employee> {
  return request<Employee>(
      '/api/employees',
      {
        method: 'POST',
        body: JSON.stringify(body),
      },
      session,
  )
}

export function updateEmployee(
    session: Session,
    id: number,
    body: EmployeeRequest,
): Promise<Employee> {
  return request<Employee>(
      `/api/employees/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify(body),
      },
      session,
  )
}

export function deleteEmployee(
    session: Session,
    id: number,
): Promise<void> {
  return request<void>(
      `/api/employees/${id}`,
      {
        method: 'DELETE',
      },
      session,
  )
}