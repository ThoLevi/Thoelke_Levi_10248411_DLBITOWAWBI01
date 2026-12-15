import type { ReactNode } from 'react'
import { Link as RouterLink } from 'react-router-dom'
import { AppBar, Box, Button, Container, Toolbar, Typography } from '@mui/material'
import { roleLabel } from './api'
import { useAuth } from './App'

export default function Layout({ children }: { children: ReactNode }) {
  const { user, logout } = useAuth()
  return (
    <>
      <AppBar position="static">
        <Toolbar>
          <Typography variant="h6" sx={{ mr: 3 }}>Projektmanager -Fallstudie an der IU-</Typography>
          <Button color="inherit" component={RouterLink} to="/">Projekte</Button>
          {user?.role === 'ADMIN' && (
            <Button color="inherit" component={RouterLink} to="/users">Benutzer</Button>
          )}
          <Box sx={{ flexGrow: 1 }} />
          <Typography sx={{ mr: 2 }}>{user?.username} ({user && roleLabel[user.role]})</Typography>
          <Button color="inherit" onClick={logout}>Abmelden</Button>
        </Toolbar>
      </AppBar>
      <Container sx={{ py: 3 }}>{children}</Container>
    </>
  )
}
