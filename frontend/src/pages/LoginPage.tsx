import { useState, type FormEvent } from 'react'
import { Alert, Button, Paper, Stack, TextField, Typography } from '@mui/material'
import { api, credentials, type User } from '../api'
import { useAuth } from '../App'

export default function LoginPage() {
  const { setUser } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  async function login(e: FormEvent) {
    e.preventDefault()
    credentials.set(username, password)
    try {
      setUser(await api<User>('/me'))
    } catch (err) {
      credentials.clear()
      setError((err as Error).message)
    }
  }

  return (
    <Paper component="form" onSubmit={login} sx={{ maxWidth: 360, mx: 'auto', mt: 10, p: 3 }}>
      <Stack spacing={2}>
        <Typography variant="h5">Anmelden</Typography>
        {error && <Alert severity="error">{error}</Alert>}
        <TextField label="Benutzername" value={username} onChange={(e) => setUsername(e.target.value)} autoFocus />
        <TextField label="Passwort" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <Button type="submit" variant="contained">Anmelden</Button>
      </Stack>
    </Paper>
  )
}
