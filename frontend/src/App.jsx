import React, { useState, Fragment } from "react"
import {
  Container, Typography, Box, TextField,
  Slider, Chip, Button, Paper, Divider,
  Table, TableBody, TableCell, TableHead,
  TableRow, CircularProgress, Alert
} from "@mui/material"
import axios from "axios"

const API = "http://localhost:8080"

function formatTime(seconds) {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${h}h ${m}m ${s}s`
}

function formatTwitchTime(seconds) {
  const h = Math.floor(seconds / 3600)
  const m = Math.floor((seconds % 3600) / 60)
  const s = seconds % 60
  return `${h}h${m}m${s}s`
}


function App() {
  const [vodUrl, setVodUrl] = useState("")
  const [sensitivity, setSensitivity] = useState(7)
  const [keywords, setKeywords] = useState(["WW", "bb"])
  const [keywordInput, setKeywordInput] = useState("")
  const [loading, setLoading] = useState(false)
  const [job, setJob] = useState(null)
  const [spikes, setSpikes] = useState([])
  const [durations, setDurations] = useState({})
  const [generating, setGenerating] = useState(false)
  const [clips, setClips] = useState([])
  const [error, setError] = useState("")
  const [activePreview, setActivePreview] = useState(null)

  const addKeyword = (e) => {
    if (e.key === "Enter" && keywordInput.trim()) {
      setKeywords([...keywords, keywordInput.trim()])
      setKeywordInput("")
    }
  }

  const removeKeyword = (kw) => {
    setKeywords(keywords.filter(k => k !== kw))
  }

  const startAnalysis = async () => {
    if (!vodUrl.trim()) return
    setLoading(true)
    setSpikes([])
    setClips([])
    setError("")
    try {
      const res = await axios.post(`${API}/api/jobs/analyse`, {
        vodUrl,
        sensitivity,
        keywords
      })
      setJob(res.data)
      pollJob(res.data.jobId)
    } catch (err) {
      setError("Failed to connect to backend. Is Spring running?")
      setLoading(false)
    }
  }

  const pollJob = async (jobId) => {
    const interval = setInterval(async () => {
      try {
        const res = await axios.get(`${API}/api/jobs/${jobId}`)
        setJob(res.data)
        if (res.data.job.status === "Ready") {
          setSpikes(res.data.spikes)
          const defaultDurations = {}
          res.data.spikes.forEach(s => {
            defaultDurations[s.id] = s.durationSeconds || 60
          })
          setDurations(defaultDurations)
          clearInterval(interval)
          setLoading(false)
        }
        if (res.data.job.status === "FAILED") {
          clearInterval(interval)
          setLoading(false)
          setError("Analysis failed.")
        }
      } catch (err) {
        clearInterval(interval)
        setLoading(false)
      }
    }, 2000)
  }

  const generateClips = async () => {
    if (!job) return
    setGenerating(true)
    setError("")
    try {
      const jobId = job.jobId || job.job?.id
      const res = await axios.post(`${API}/api/jobs/${jobId}/generate-clips`)
      setClips(res.data.clips || [])
    } catch (err) {
      setError("Failed to generate clips.")
    }
    setGenerating(false)
  }

  const downloadClip = (clip) => {
    window.open(`${API}/api/clips/${clip.id}/download`, "_blank")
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

      {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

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
            <Chip key={kw} label={kw} onDelete={() => removeKeyword(kw)} />
          ))}
        </Box>

        <Button
          variant="contained"
          size="large"
          sx={{ mt: 3 }}
          onClick={startAnalysis}
          disabled={loading || !vodUrl.trim()}
        >
          {loading ? <CircularProgress size={24} color="inherit" /> : "Analyse VOD"}
        </Button>
      </Paper>

      {job && (
        <Paper sx={{ p: 3, mb: 3 }}>
          <Typography variant="h6">Job Status</Typography>
          <Typography color="text.secondary">
            Status: <strong>{job.job?.status || job.status}</strong>
            {" · "}Progress: <strong>{job.job?.progressPercent ?? 0}%</strong>
          </Typography>
        </Paper>
      )}

      {spikes.length > 0 && (
        <Paper sx={{ p: 3, mb: 3 }}>
          <Typography variant="h6" sx={{ mb: 2 }}>
            {spikes.length} Spikes Detected
          </Typography>
          <Table size="small">
            <TableHead>
              <TableRow>
                <TableCell>Timestamp</TableCell>
                <TableCell>Peak msg/min</TableCell>
                <TableCell>Keywords</TableCell>
                <TableCell>Duration (sec)</TableCell>
                <TableCell>Preview</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {spikes.map(spike => (
                <Fragment key={spike.id}>
                  <TableRow>
                    <TableCell>
                      {formatTime(spike.timeTampSeconds || spike.timestampSeconds)}
                    </TableCell>
                    <TableCell>{spike.peakMessagePerMinute}</TableCell>
                    <TableCell>{spike.keywordsFound}</TableCell>
                    <TableCell>
                      <TextField
                        type="number"
                        size="small"
                        value={durations[spike.id] || 60}
                        onChange={e => setDurations({
                          ...durations,
                          [spike.id]: parseInt(e.target.value)
                        })}
                        inputProps={{ min: 10, max: 300 }}
                        sx={{ width: 80 }}
                      />
                    </TableCell>
                    <TableCell>
                      <Button
                        variant="outlined"
                        size="small"
                        onClick={() => setActivePreview(activePreview === spike.id ? null : spike.id)}
                      >
                        {activePreview === spike.id ? "Close" : "Watch"}
                      </Button>
                    </TableCell>
                  </TableRow>

                  {/* The Dropdown Video Player Row */}
                  {activePreview === spike.id && (
                    <TableRow>
                      <TableCell colSpan={5} sx={{ p: 0, bgcolor: "black" }}>
                        <iframe
                          src={`https://player.twitch.tv/?video=${job.job?.vodId || job.vodId}&time=${formatTwitchTime(spike.timeTampSeconds || spike.timestampSeconds)}&parent=localhost`}
                          height="400"
                          width="100%"
                          allowFullScreen
                          style={{ border: "none", display: "block" }}
                        />
                      </TableCell>
                    </TableRow>
                  )}
                </Fragment>
              ))}
            </TableBody>
          </Table>

          <Button
            variant="contained"
            color="success"
            sx={{ mt: 3 }}
            onClick={generateClips}
            disabled={generating}
          >
            {generating
              ? <CircularProgress size={24} color="inherit" />
              : `Generate ${spikes.length} Clips`}
          </Button>
        </Paper>
      )}

{clips.length > 0 && (
  <Paper sx={{ p: 3, mb: 3 }}>
    <Typography variant="h6" sx={{ mb: 2 }}>
      {clips.length} Clips Ready
    </Typography>
    <Divider sx={{ mb: 2 }} />
    
    {clips.map(clip => (
      <Box key={clip.id} sx={{ mb: 4 }}>
        
        {/* Header: Filename and Download Button */}
        <Box
          sx={{ display: "flex", justifyContent: "space-between", alignItems: "center", mb: 2 }}
        >
          <Box>
            <Typography variant="body1" fontWeight={600}>
              {clip.fileName || `clip_${clip.id}.mp4`}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {clip.fileSizeBytes
                ? `${(clip.fileSizeBytes / 1024 / 1024).toFixed(1)} MB`
                : ""}
              {" · "}Status: {clip.status}
            </Typography>
          </Box>
          <Button
            variant="contained"
            color="primary"
            onClick={() => downloadClip(clip)}
            disabled={clip.status !== "Ready"}
          >
            Download Clip
          </Button>
        </Box>

        {/* Video Player Preview */}
        {clip.status === "Ready" && (
          <Box sx={{ width: "100%", borderRadius: 2, overflow: "hidden", bgcolor: "black" }}>
            <video
              controls
              preload="metadata"
              style={{ width: "100%", maxHeight: "400px", display: "block" }}
              src={`${API}/api/clips/${clip.id}/stream`}
            >
              Your browser does not support the video tag.
            </video>
          </Box>
        )}
        
        <Divider sx={{ mt: 3 }} />
      </Box>
    ))}
  </Paper>
  
)}
</Container>
  )
}

export default App