// Zentrale Schicht für alle Aufrufe des Backends (HTTP Basic Auth).

export type Role = 'ADMIN' | 'PROJEKTLEITER' | 'MITARBEITER'
export type TaskStatus = 'OPEN' | 'IN_PROGRESS' | 'DONE'

export interface User { id: number; username: string; role: Role }
export interface Project {
  id: number; name: string; description: string | null; archived: boolean
  members: User[]; totalTasks: number; doneTasks: number; progressPercent: number; canManage: boolean
}
export interface Task { id: number; title: string; description: string | null; status: TaskStatus; projectId: number }

export const statusLabel: Record<TaskStatus, string> = {
  OPEN: 'Offen', IN_PROGRESS: 'In Bearbeitung', DONE: 'Erledigt',
}
export const roleLabel: Record<Role, string> = {
  ADMIN: 'Administrator', PROJEKTLEITER: 'Projektleiter', MITARBEITER: 'Mitarbeiter',
}

const KEY = 'credentials'

export const credentials = {
  get: () => sessionStorage.getItem(KEY),
  set: (username: string, password: string) => sessionStorage.setItem(KEY, btoa(`${username}:${password}`)),
  clear: () => sessionStorage.removeItem(KEY),
}

export async function api<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const response = await fetch(`/api${path}`, {
    method,
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Basic ${credentials.get() ?? ''}`,
    },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  if (!response.ok) {
    throw new Error(
      response.status === 401 ? 'Benutzername oder Passwort falsch'
        : response.status === 403 ? 'Keine Berechtigung'
        : response.status === 409 ? 'Benutzername bereits vergeben'
        : `Fehler ${response.status}`,
    )
  }
  const text = await response.text()
  return (text ? JSON.parse(text) : undefined) as T
}
