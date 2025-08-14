package com.example.personalapi.controller;

import com.example.personalapi.dto.BaseResponse;
import com.example.personalapi.utils.AppConstants;
import com.example.personalapi.utils.ResponseUtil;
import com.example.personalapi.utils.URI;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping(URI.API + URI.V1 + URI.CONFIGS)
@Slf4j
@Tag(name = "Config", description = "System configuration endpoints")
public class ConfigController {

    @GetMapping(URI.ALL_CONFIGS)
    @Operation(summary = "Get all system configurations")
    public ResponseEntity<BaseResponse<Map<String, Object>>> getAllConfig() {
        try {
            Map<String, Object> resData = new HashMap<>();
            resData.put("baseLinks", AppConstants.BASE_LINKS);
            
            log.info("Retrieved all system configurations");
            return ResponseUtil.success(resData);
            
        } catch (Exception ex) {
            log.error("Error in get_all_config", ex);
            return ResponseUtil.internalServerError("An error occurred while retrieving configurations");
        }
    }
}
