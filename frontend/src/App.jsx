import { useState } from "react"
import { Container, Typography, Box } from "@mui/material"

function App(){
  return (
    <Container maxWidth="md">
      <Box sx={{ mt: 4 }}>
        <Typography variant="h4" fontWeight={600}>
          Twitch Clipper
        </Typography>
        <Typography variant="body1" color="text.secondary" sx={{ mt: 1}}>
          Paste a Twitch VOD link to detect highlights automatically
        </Typography>
      </Box>
    </Container>
  )
}

export default App