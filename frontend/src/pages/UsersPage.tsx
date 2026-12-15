import { useEffect, useState } from 'react'
import {
  Alert, Button, MenuItem, Paper, Select, Stack, Table, TableBody, TableCell, TableHead, TableRow,
  TextField, Typography,
} from '@mui/material'
import { api, roleLabel, type Role, type User } from '../api'

export default function UsersPage() {
  const [users, setUsers] = useState<User[]>([])
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [role, setRole] = useState<Role>('MITARBEITER')
  const [error, setError] = useState('')
  const roles = Object.keys(roleLabel) as Role[]

  const load = () => api<User[]>('/users').then(setUsers).catch((e) => setError(e.message))
  useEffect(() => { load() }, [])

  async function create() {
    try {
      await api('/users', 'POST', { username, password, role })
      setUsername(''); setPassword(''); setError('')
      load()
    } catch (e) { setError((e as Error).message) }
  }

  async function changeRole(id: number, newRole: Role) {
    try { await api(`/users/${id}/role`, 'PUT', { role: newRole }); load() } catch (e) { setError((e as Error).message) }
  }

  return (
    <Stack spacing={3}>
      <Typography variant="h4">Benutzerverwaltung</Typography>
      {error && <Alert severity="error">{error}</Alert>}

      <Paper sx={{ p: 2 }}>
        <Stack direction="row" spacing={2}>
          <TextField label="Benutzername" size="small" value={username} onChange={(e) => setUsername(e.target.value)} />
          <TextField label="Passwort (min. 4 Zeichen)" type="password" size="small" value={password}
                     onChange={(e) => setPassword(e.target.value)} />
          <Select size="small" value={role} onChange={(e) => setRole(e.target.value as Role)}>
            {roles.map((r) => <MenuItem key={r} value={r}>{roleLabel[r]}</MenuItem>)}
          </Select>
          <Button variant="contained" onClick={create} disabled={!username.trim() || password.length < 4}>
            Benutzer anlegen
          </Button>
        </Stack>
      </Paper>

      <Paper>
        <Table>
          <TableHead><TableRow><TableCell>Benutzername</TableCell><TableCell>Rolle</TableCell></TableRow></TableHead>
          <TableBody>
            {users.map((u) => (
              <TableRow key={u.id}>
                <TableCell>{u.username}</TableCell>
                <TableCell>
                  <Select size="small" value={u.role} onChange={(e) => changeRole(u.id, e.target.value as Role)}>
                    {roles.map((r) => <MenuItem key={r} value={r}>{roleLabel[r]}</MenuItem>)}
                  </Select>
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </Paper>
    </Stack>
  )
}
