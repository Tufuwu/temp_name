package com.example.chat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.workflow.Workflow;
import com.example.workflow.WorkflowService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/chat")
public class ChatController {
    private final WorkflowService workflowService;
    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    public ChatController(WorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> chat(@Valid @RequestBody ChatRequest request, HttpServletRequest servletRequest) {
        log.info("recieve:{}", request);
        String username = (String) servletRequest.getAttribute("username");
        Workflow workflow = workflowService.createAndSubmit(username, request);
        return ResponseEntity.accepted()
                .contentType(MediaType.APPLICATION_JSON)
                .body(new ChatWorkflowResponse(workflow));
    }
}
