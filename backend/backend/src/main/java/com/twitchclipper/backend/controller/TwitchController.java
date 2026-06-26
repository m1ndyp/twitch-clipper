package com.twitchclipper.backend.controller;

import com.twitchclipper.backend.service.TwitchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController
@RequestMapping("/api/twitch")
@CrossOrigin(origins = "*")

public class TwitchController {

    @Autowired
    private TwitchService twitchService;

    @GetMapping("/video")
    public Map getVideo(@RequestParam String id) {
        return twitchService.getVideoInfo(id);
    }

}
