
package com.skillgap.skill_ai.Controller;

import com.skillgap.skill_ai.Service.CodeExecutionService;
import com.skillgap.skill_ai.dto.CodeExecutionRequest;
import com.skillgap.skill_ai.dto.CodeExecutionResponse;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/code-execution")
public class CodeExecutionController {

    private final CodeExecutionService codeExecutionService;

    public CodeExecutionController(
            CodeExecutionService codeExecutionService) {
        this.codeExecutionService = codeExecutionService;
    }

    @PostMapping("/run")
    public ResponseEntity<CodeExecutionResponse> executeCode(
            @RequestBody CodeExecutionRequest request) {

        CodeExecutionResponse response =
                codeExecutionService.executeCode(request);

        return ResponseEntity.ok(response);
    }
}
