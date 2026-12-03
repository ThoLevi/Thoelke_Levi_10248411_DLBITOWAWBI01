import { useEffect, useState } from 'react'
import { Link as RouterLink, useParams } from 'react-router-dom'
import {
  Alert, Button, Checkbox, FormControlLabel, LinearProgress, MenuItem, Paper, Select, Stack, Table,
  TableBody, TableCell, TableHead, TableRow, TextField, Typography,
} from '@mui/material'
import { api, statusLabel, type Project, type Task, type TaskStatus, type User } from '../api'

export default function ProjectPage() {
  const { id } = useParams()
  const [project, setProject] = useState<Project | null>(null)
  const [tasks, setTasks] = useState<Task[]>([])
  const [allUsers, setAllUsers] = useState<User[]>([])
  const [title, setTitle] = useState('')
  const [editing, setEditing] = useState<Task | null>(null)
  const [error, setError] = useState('')
  const [edit, setEdit] = useState<{ name: string; description: string } | null>(null)

  async function load() {
    try {
      const p = await api<Project>(`/projects/${id}`)
      setProject(p)
      setTasks(await api<Task[]>(`/projects/${id}/tasks`))
      if (p.canManage) setAllUsers(await api<User[]>('/users'))
    } catch (e) { setError((e as Error).message) }
  }
  useEffect(() => { load() }, [id])

  async function run(action: () => Promise<unknown>) {
    try { await action(); setError(''); await load() } catch (e) { setError((e as Error).message) }
  }

  const addTask = () => run(async () => {
    await api(`/projects/${id}/tasks`, 'POST', { title, status: 'OPEN' })
    setTitle('')
  })

  const saveTask = (task: Task) => run(async () => {
    await api(`/tasks/${task.id}`, 'PUT', { title: task.title, description: task.description, status: task.status })
    setEditing(null)
  })

  const saveProject = () => run(async () => {
    await api(`/projects/${id}`, 'PUT', edit)
    setEdit(null)
  })

  const toggleMember = (userId: number, on: boolean) => {
    const ids = new Set(project!.members.map((m) => m.id))
    if (on) ids.add(userId); else ids.delete(userId)
    return run(() => api(`/projects/${id}/members`, 'PUT', { userIds: [...ids] }))
  }

  if (!project) return error ? <Alert severity="error">{error}</Alert> : null

  return (
    <Stack spacing={3}>
      <Button component={RouterLink} to="/" sx={{ alignSelf: 'flex-start' }}>← Zurück zu den Projekten</Button>
      {edit ? (
        <Paper sx={{ p: 2 }}>
          <Stack direction="row" spacing={2}>
            <TextField label="Projektname" size="small" value={edit.name} sx={{ flexGrow: 1 }}
                       onChange={(e) => setEdit({ ...edit, name: e.target.value })} />
            <TextField label="Beschreibung" size="small" value={edit.description} sx={{ flexGrow: 2 }}
                       onChange={(e) => setEdit({ ...edit, description: e.target.value })} />
            <Button variant="contained" onClick={saveProject} disabled={!edit.name.trim()}>Speichern</Button>
            <Button onClick={() => setEdit(null)}>Abbrechen</Button>
          </Stack>
        </Paper>
      ) : (
        <>
          <Typography variant="h4">{project.name}</Typography>
          <Typography>{project.description}</Typography>
          {project.canManage && !project.archived && (
            <Button sx={{ alignSelf: 'flex-start' }}
                    onClick={() => setEdit({ name: project.name, description: project.description ?? '' })}>
              Projekt bearbeiten
            </Button>
          )}
        </>
      )}
      {error && <Alert severity="error">{error}</Alert>}

      <Paper sx={{ p: 2 }}>
        <Typography variant="h6">Fortschritt</Typography>
        <LinearProgress variant="determinate" value={project.progressPercent} sx={{ my: 1 }} />
        {project.doneTasks} von {project.totalTasks} Aufgaben erledigt ({project.progressPercent} %)
      </Paper>

      <Paper sx={{ p: 2 }}>
        <Typography variant="h6" gutterBottom>Aufgaben</Typography>
        <Stack direction="row" spacing={2} sx={{ mb: 2 }}>
          <TextField label="Neue Aufgabe" size="small" value={title} onChange={(e) => setTitle(e.target.value)}
                     sx={{ flexGrow: 1 }} />
          <Button variant="contained" onClick={addTask} disabled={!title.trim()}>Aufgabe anlegen</Button>
        </Stack>
        <Table size="small">
          <TableHead>
            <TableRow><TableCell>Titel</TableCell><TableCell>Beschreibung</TableCell><TableCell>Status</TableCell><TableCell /></TableRow>
          </TableHead>
          <TableBody>
            {tasks.map((t) => {
              const isEditing = editing?.id === t.id
              return (
                <TableRow key={t.id}>
                  <TableCell>
                    {isEditing
                      ? <TextField size="small" value={editing.title} onChange={(e) => setEditing({ ...editing, title: e.target.value })} />
                      : t.title}
                  </TableCell>
                  <TableCell>
                    {isEditing
                      ? <TextField size="small" value={editing.description ?? ''} onChange={(e) => setEditing({ ...editing, description: e.target.value })} />
                      : t.description}
                  </TableCell>
                  <TableCell>
                    <Select size="small" value={t.status}
                            onChange={(e) => saveTask({ ...t, status: e.target.value as TaskStatus })}>
                      {(Object.keys(statusLabel) as TaskStatus[]).map((s) => (
                        <MenuItem key={s} value={s}>{statusLabel[s]}</MenuItem>
                      ))}
                    </Select>
                  </TableCell>
                  <TableCell>
                    {isEditing
                      ? <><Button onClick={() => saveTask(editing)} disabled={!editing.title.trim()}>Speichern</Button>
                          <Button onClick={() => setEditing(null)}>Abbrechen</Button></>
                      : <Button onClick={() => setEditing(t)}>Bearbeiten</Button>}
                  </TableCell>
                </TableRow>
              )
            })}
            {tasks.length === 0 && <TableRow><TableCell colSpan={4}>Noch keine Aufgaben.</TableCell></TableRow>}
          </TableBody>
        </Table>
      </Paper>

      <Paper sx={{ p: 2 }}>
        <Typography variant="h6">Mitarbeitende</Typography>
        {project.canManage
          ? allUsers.map((u) => (
              <FormControlLabel key={u.id} sx={{ display: 'block' }} label={u.username}
                control={<Checkbox checked={project.members.some((m) => m.id === u.id)}
                                   onChange={(e) => toggleMember(u.id, e.target.checked)} />} />
            ))
          : <Typography>{project.members.map((m) => m.username).join(', ')}</Typography>}
      </Paper>
    </Stack>
  )
}
