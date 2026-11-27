package com.mathverse.controller;

import com.mathverse.dto.SettingsDto;
import com.mathverse.service.SettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for the parent's settings:
 *   GET /api/students/{id}/settings  -> current settings
 *   PUT /api/students/{id}/settings  -> change them (PUT = replace the whole settings object)
 * Concepts: controller layer, HTTP PUT, path variables.
 * (A real app would also check that the caller really is this child's parent.)
 */
@RestController
@RequestMapping("/api/students/{id}/settings")
public class SettingsController {

    private final SettingsService settingsService;

    public SettingsController(SettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @GetMapping
    public SettingsDto get(@PathVariable Long id) {
        return settingsService.getSettings(id);
    }

    // @PutMapping = handle HTTP PUT (used to update/replace a resource).
    @PutMapping
    public SettingsDto update(@PathVariable Long id, @RequestBody SettingsDto settings) {
        return settingsService.updateSettings(id, settings);
    }
}
