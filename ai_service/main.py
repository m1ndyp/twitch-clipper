from fastapi import FastAPI
from pydantic import BaseModel
from typing import List
import os
import json

app = FastAPI(title="Twitch Clipper AI Service")\

class AnalysisRequest(BaseModel):
    jobId: int
    chatFilePath: str
    audioFilePath: str
    sensitivity: int
    keywords: List[str]

@app.get("/")
def home():
    return {"status": "AI Microservice is running"}

@app.post("/api/analyse")
def analyse_vod_media(request: AnalysisRequest):
    print(f"Received Analysis Request for Job #{request.jobId} ---")
    print(f"Chat File: {request.chatFilePath}")
    print(f"Audio File: {request.audioFilePath}")

    if not os.path.exists(request.chatFilePath):
        return {"error": f"Chat file not found at {request.chatFilePath}"}
    
    mock_spikes = [
        {
            "jobId": request.jobId,
            "timeStampSeconds": 120,
            "peakMessagePerMinute": 45,
            "keywordsFound": "ww",
            "durationSeconds": 60,
            "selected": True
        }
    ]

    print(f"Succesfully processed analysis. Sending back {len(mock_spikes)} highlights.")
    return mock_spikes

if __name__ == "__main__":
    import uvicorn

    uvicorn.run(app, host="127.0.0.1", port=8000)