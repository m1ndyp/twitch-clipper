import { useState } from "react"
import { Container, Typography, Box,
  TextField, Slider, Chip, Button, Paper
 } from "@mui/material"
 import axios from "axios"

 const API = "http://localhost:8000"

function App(){
  const [vodUrl, setVodUrl] = useState("")
  const [sensitivity, setSensitivity] = useState(7)
  const [keywords, setKeywords] = useState([""])
  const [keywordInput, setKeywordsInput] = useState("")
  const [loading, setLoading] = useState(false)
  const [job, setJob] = useState(null)

  const addKeyword = (e) => {
    if(e.key == "Enter" && keywordsInput.trim()) {
      setKeywords([...keywords, keywordsInput.trim()])
      setKeywordInput("")
    }
  }

  const removeKeyword = (kw) => {
    setKeywords(keywords.filter(k => k !==kw ))
  }

  const startAnalysis = async () => {
    if(!vodUrl.trim()) return
    setLoading(true)
    try {
      const res = await axios.post(`${API}/api/jobs/analyse`, {
        vodUrl,
        sensitivity,
        keywords
      })
      setJob(res.data)
      pollJob(res.data.jobId)
    } catch(err) {
      console.error(err)
      setLoading(false)
    }
  }

  const pollJob = async (jobId) => {
    const interval = setInterval(async () => {
      try {
        const res = await axios.get(`${API}/api/jobs/${jobId}`)
        setJob(res.data)
        if(res.data.job.status === "Ready" || res.data.job.status === "Failed") {
          clearInterval(interval)
          setLoading(false)
        } 
      } catch (err) {
          clearInterval(interval)
          setLoading(false)
        }
    }, 2000)
  }

   return (
    <Container maxWidth="md">
      <Box sx={{ mt: 4, mb: 2 }}>
        <Typography variant="h4" fontWeight={600}>
          Twitch Clipper
        </Typography>
        <Typography variant="body1" color="text.secondary" sx={{ mt: 1 }}>
          Paste a Twitch VOD link to detect highlights automatically
        </Typography>
      </Box>

      <Paper sx={{ p: 3, mb: 3 }}>
        <Typography variant="h6" sx={{ mb: 2 }}>VOD URL</Typography>
        <TextField
          fullWidth
          placeholder="https://www.twitch.tv/videos/2790197498"
          value={vodUrl}
          onChange={e => setVodUrl(e.target.value)}
        />

        <Typography variant="h6" sx={{ mt: 3, mb: 1 }}>
          Sensitivity: {sensitivity}
        </Typography>
        <Slider
          min={1} max={10}
          value={sensitivity}
          onChange={(e, val) => setSensitivity(val)}
          marks step={1}
        />

        <Typography variant="h6" sx={{ mt: 3, mb: 1 }}>Keywords</Typography>
        <TextField
          fullWidth
          placeholder="Type a keyword and press Enter"
          value={keywordInput}
          onChange={e => setKeywordInput(e.target.value)}
          onKeyDown={addKeyword}
        />
        <Box sx={{ mt: 1, display: "flex", gap: 1, flexWrap: "wrap" }}>
          {keywords.map(kw => (
            <Chip
              key={kw}
              label={kw}
              onDelete={() => removeKeyword(kw)}
            />
          ))}
        </Box>

        <Button
          variant="contained"
          size="large"
          sx={{ mt: 3 }}
          onClick={startAnalysis}
          disabled={loading || !vodUrl.trim()}
        >
          {loading ? "Analysing..." : "Analyse VOD"}
        </Button>
      </Paper>

      {job && (
        <Paper sx={{ p: 3 }}>
          <Typography variant="h6">Job Status</Typography>
          <Typography>ID: {job.jobId || job.job?.id}</Typography>
          <Typography>Status: {job.job?.status || job.status}</Typography>
          {job.job?.progressPercent !== null && (
            <Typography>Progress: {job.job?.progressPercent}%</Typography>
          )}
          {job.spikes?.length > 0 && (
            <Typography sx={{ mt: 1 }}>
              {job.spikes.length} spikes detected!
            </Typography>
          )}
        </Paper>
      )}
    </Container>
  )
}

export default App