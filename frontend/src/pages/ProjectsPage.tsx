import { useEffect, useState } from 'react'
import { Link as RouterLink } from 'react-router-dom'
import {
  Alert, Button, Chip, LinearProgress, Paper, Stack, Table, TableBody, TableCell, TableHead, TableRow,
  TextField, Typography,
} from '@mui/material'
import { api, type Project } from '../api'
import { useAuth } from '../App'

export default function ProjectsPage() {
  const { user } = useAuth()
  const [projects, setProjects] = useState<Project[]>([])
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [error, setError] = useState('')
  const canCreate = user?.role === 'ADMIN' || user?.role === 'PROJEKTLEITER'

  const load = () => api<Project[]>('/projects').then(setProjects).catch((e) => setError(e.message))
  useEffect(() => { load() }, [])

  async function create() {
    try {
      await api('/projects', 'POST', { name, description })
      setName(''); setDescription(''); setError('')
      load()
    } catch (e) { setError((e as Error).message) }
  }

  async function archive(id: number) {
    try { await api(`/projects/${id}/archive`, 'POST'); load() } catch (e) { setError((e as Error).message) }
  }

  return (
    <Stack spacing={3}>
      <Typography variant="h4">Projekte</Typography>
      {error && <Alert severity="error">{error}</Alert>}

      {canCreate && (
        <Paper sx={{ p: 2 }}>
          <Stack direction="row" spacing={2}>
            <TextField label="Projektname" value={name} onChange={(e) => setName(e.target.value)} size="small" />
            <TextField label="Beschreibung" value={description} onChange={(e) => setDescription(e.target.value)}
                       size="small" sx={{ flexGrow: 1 }} />
            <Button variant="contained" onClick={create} disabled={!name.trim()}>Projekt anlegen</Button>
          </Stack>
        </Paper>
      )}

      <Paper>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Name</TableCell>
              <TableCell>Fortschritt</TableCell>
              <TableCell>Status</TableCell>
              <TableCell />
            </TableRow>
          </TableHead>
          <TableBody>
            {projects.map((p) => (
              <TableRow key={p.id}>
                <TableCell>
                  <Button component={RouterLink} to={`/projects/${p.id}`}>{p.name}</Button>
                </TableCell>
                <TableCell sx={{ minWidth: 200 }}>
                  <LinearProgress variant="determinate" value={p.progressPercent} />
                  {p.doneTasks} von {p.totalTasks} Aufgaben erledigt ({p.progressPercent} %)
                </TableCell>
                <TableCell>{p.archived ? <Chip label="Archiviert" /> : <Chip label="Aktiv" color="success" />}</TableCell>
                <TableCell>
                  {p.canManage && !p.archived && (
                    <Button color="warning" onClick={() => archive(p.id)}>Archivieren</Button>
                  )}
                </TableCell>
              </TableRow>
            ))}
            {projects.length === 0 && (
              <TableRow><TableCell colSpan={4}>Keine Projekte vorhanden.</TableCell></TableRow>
            )}
          </TableBody>
        </Table>
      </Paper>
    </Stack>
  )
}
