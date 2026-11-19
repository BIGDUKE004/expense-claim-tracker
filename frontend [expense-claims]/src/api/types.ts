export type Role = 'STAFF' | 'MANAGER'

export interface Claim {
  id: number
  employeeId: number
  amount: number
  category: string
  description: string
  expenseDate: string
  status: 'SUBMITTED' | 'APPROVED' | 'REJECTED'
  decisionDate?: string
  rejectionReason?: string
}

export interface ClaimRequest {
  employeeId: number
  amount: number
  category: string
  description: string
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