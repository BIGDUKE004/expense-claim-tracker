export type Role = 'STAFF' | 'MANAGER'

export interface Claim {
  id: number
  employeeId: number
  employeeName: string
  amount: number
  category: string
  description?: string | null
  expenseDate: string
  status: 'SUBMITTED' | 'APPROVED' | 'REJECTED'
  decisionReason?: string | null
  decidedById?: number | null
  decidedAt?: string | null
  createdAt: string
}

export interface ClaimRequest {
  amount: number
  category: string
  description?: string
  expenseDate: string
}

export interface Employee {
  id: number
  name: string
  email: string
  role: Role
  accessKey?: string
}

export interface EmployeeRequest {
  name: string
  email: string
  role: Role
}

export interface PublicEmployee {
  id: number
  name: string
}